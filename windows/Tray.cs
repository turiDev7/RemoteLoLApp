using System;
using System.IO;
using System.Net;
using System.Net.NetworkInformation;
using System.Linq;
using System.Drawing;
using System.Windows.Forms;
using System.Diagnostics;
using System.Security.Cryptography;
using System.Security.Cryptography.X509Certificates;
using System.Web.Script.Serialization;
using QRCoder;
using Microsoft.Win32;

class Tray : Form {
    static readonly bool devMode=Environment.GetEnvironmentVariable("DRAFTLINK_DEV")=="1";
    readonly NotifyIcon icon = new NotifyIcon();
    readonly PictureBox image = new PictureBox();
    readonly Label caption = new Label(), pin = new Label();
    string localIp;
    Process child;
    bool exiting;
    bool paired;
    DateTime codesStarted;
    readonly System.Windows.Forms.Timer startupRetry=new System.Windows.Forms.Timer();
    static readonly string root = AppDomain.CurrentDomain.BaseDirectory;

    [STAThread] static void Main(string[] args){
        if(args.Length>0 && args[0]=="--apply-update"){Updates.Apply(args);return;}
        bool first;
        using(var mutex = new System.Threading.Mutex(true,@"Local\DraftLinkTray",out first)){
            if(!first) return;
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            using(var t=new Tray()){
                if(devMode)t.WatchDevShutdown();
                Application.Run();
            }
        }
    }

    void WatchDevShutdown(){
        var thread=new System.Threading.Thread(()=>{
            using(var signal=new System.Threading.EventWaitHandle(false,System.Threading.EventResetMode.AutoReset,@"Local\DraftLinkDevStop")){
                signal.WaitOne();
                if(!IsDisposed)BeginInvoke((Action)(()=>{
                    exiting=true;Stop();icon.Dispose();Application.Exit();
                }));
            }
        });
        thread.IsBackground=true;
        thread.Start();
    }

    Tray(){
        Text=devMode?"RemoteQueue Dev":"RemoteQueue";
        ClientSize=new Size(370,585);
        BackColor=Color.FromArgb(11,21,35);
        ForeColor=Color.White;
        Font=new Font("Segoe UI",10);
        StartPosition=FormStartPosition.CenterScreen;
        FormBorderStyle=FormBorderStyle.FixedSingle;
        MaximizeBox=false;
        var title=new Label {Text="R E M O T E Q U E U E",ForeColor=Color.Turquoise,
            Font=new Font("Segoe UI",14,FontStyle.Bold),TextAlign=ContentAlignment.MiddleCenter};
        title.SetBounds(0,14,370,36);
        caption.SetBounds(12,54,346,48);
        caption.TextAlign=ContentAlignment.MiddleCenter;
        image.SetBounds(55,109,260,260);
        image.SizeMode=PictureBoxSizeMode.Zoom;
        pin.SetBounds(0,374,370,54);
        pin.Font=new Font("Consolas",25,FontStyle.Bold);
        pin.TextAlign=ContentAlignment.MiddleCenter;
        var renew=new Button {Text="Desconectar y generar códigos",FlatStyle=FlatStyle.Flat,ForeColor=Color.Turquoise};
        renew.SetBounds(35,444,300,48);
        renew.Click+=(s,e)=>OpenPanel(true);
        search.SetBounds(35,502,300,44);
        search.Text="Buscar actualizaciones";
        search.FlatStyle=FlatStyle.Flat;
        search.BackColor=Color.FromArgb(22,52,68);
        search.ForeColor=Color.White;
        search.FlatAppearance.BorderColor=Color.Turquoise;
        search.Click+=(s,e)=>CheckUpdates(true);
        updateStatus.SetBounds(12,549,346,26);
        updateStatus.TextAlign=ContentAlignment.MiddleCenter;
        updateStatus.ForeColor=Color.White;
        updateStatus.Text="Versión "+Updates.Version;
        Controls.AddRange(new Control[]{title,caption,image,pin,renew,search,updateStatus});
        using(var bmp=new Bitmap(32,32)){
            using(var g=Graphics.FromImage(bmp)){
                g.Clear(BackColor);
                using(var font=new Font("Segoe UI",17,FontStyle.Bold))
                    g.DrawString("D",font,Brushes.Turquoise,3,0);
            }
            icon.Icon=Icon=Icon.FromHandle(bmp.GetHicon());
        }
        icon.Text=devMode?"RemoteQueue Dev · Doble clic para conectar":"RemoteQueue · Doble clic para conectar";
        icon.MouseDoubleClick+=(s,e)=>{if(e.Button==MouseButtons.Left)OpenPanel(false);};
        var menu=new ContextMenuStrip();
        menu.Items.Add("Abrir RemoteQueue",null,(s,e)=>OpenPanel(false));
        var startup=new ToolStripMenuItem("Iniciar con Windows");
        var automatic=new ToolStripMenuItem("Actualización automática");
        startup.Checked=StartupEnabled();
        automatic.Checked=AutoUpdateEnabled();
        startup.Click+=(s,e)=>{
            try{
                using(var key=Registry.CurrentUser.CreateSubKey(@"Software\Microsoft\Windows\CurrentVersion\Run")){
                    if(startup.Checked)key.DeleteValue("DraftLink",false);
                    else key.SetValue("DraftLink","\""+Application.ExecutablePath+"\"");
                }
                startup.Checked=!startup.Checked;
            }catch(Exception error){MessageBox.Show(error.Message,"Inicio de Windows");}
        };
        automatic.Click+=(s,e)=>{
            try{
                using(var key=Registry.CurrentUser.CreateSubKey(@"Software\DraftLink"))
                    key.SetValue("AutoUpdate",automatic.Checked?0:1,RegistryValueKind.DWord);
                automatic.Checked=!automatic.Checked;
                if(automatic.Checked)CheckUpdates(false,true);
            }catch(Exception error){MessageBox.Show(error.Message,"Actualizaciones");}
        };
        if(!devMode){
            menu.Items.Add(startup);
            menu.Items.Add(automatic);
        }
        menu.Items.Add("Buscar actualizaciones",null,(s,e)=>{
            Show();Activate();CheckUpdates(true);
        });
        menu.Items.Add(new ToolStripSeparator());
        menu.Items.Add("Desconectar",null,(s,e)=>{Stop();Hide();});
        menu.Items.Add("Salir",null,(s,e)=>{exiting=true;Stop();icon.Dispose();Application.Exit();});
        icon.ContextMenuStrip=menu;
        icon.Visible=true;
        var handle=Handle;
        autoTimer.Interval=6*60*60*1000;
        autoTimer.Tick+=(s,e)=>{if(AutoUpdateEnabled())CheckUpdates(false,true);};
        autoTimer.Start();
        if(automatic.Checked)BeginInvoke((Action)(()=>CheckUpdates(false,true)));
        BeginInvoke((Action)(()=>OpenBridgeInBackground()));
        startupRetry.Interval=15000;
        startupRetry.Tick+=(s,e)=>{if(child==null)OpenBridgeInBackground();else startupRetry.Stop();};
        startupRetry.Start();
        FormClosing+=(s,e)=>{if(!exiting && e.CloseReason==CloseReason.UserClosing){e.Cancel=true;Hide();}};
        icon.ShowBalloonTip(3500,"RemoteQueue","Haz doble clic en la D para mostrar el QR y el PIN.",ToolTipIcon.Info);
    }

    readonly Button search=new Button();
    readonly System.Windows.Forms.Timer autoTimer=new System.Windows.Forms.Timer();
    readonly Label updateStatus=new Label();
    Updates.Release available;
    bool checking,preparing,checkedOnce;

    static bool StartupEnabled(){
        using(var key=Registry.CurrentUser.OpenSubKey(@"Software\Microsoft\Windows\CurrentVersion\Run"))
            return key!=null && key.GetValue("DraftLink")!=null;
    }
    static bool AutoUpdateEnabled(){
        using(var key=Registry.CurrentUser.OpenSubKey(@"Software\DraftLink"))
            return key!=null && Convert.ToInt32(key.GetValue("AutoUpdate",0))==1;
    }
    void CheckUpdates(bool manual,bool automatic=false){
        if(devMode){
            updateStatus.Text="Modo desarrollo · actualización local";
            if(manual)MessageBox.Show(this,"Actualiza desde el script local de desarrollo.","RemoteQueue");
            return;
        }
        if(checking || preparing)return;
        checking=true;search.Enabled=false;updateStatus.Text="Buscando actualizaciones…";
        System.Threading.ThreadPool.QueueUserWorkItem(_=>{
            Updates.Release release=null;Exception error=null;
            try{release=Updates.Latest();}catch(Exception e){error=e;}
            try {BeginInvoke((Action)(()=>{
                checking=false;search.Enabled=true;available=release;
                updateStatus.Text=error!=null?"No se pudo consultar GitHub":
                    release!=null?"Nueva versión disponible: "+release.Tag:"Tienes la última versión";
                if(automatic){
                    if(error==null && release!=null && AutoUpdateEnabled())InstallUpdate();
                    return;
                }
                if(error!=null)MessageBox.Show(this,error.Message,"Actualizaciones",MessageBoxButtons.OK,MessageBoxIcon.Warning);
                else if(release==null)MessageBox.Show(this,"No hay una versión publicada más reciente.","Actualizaciones");
                else if(ConfirmUpdate(release.Tag))InstallUpdate();
            }));}catch(InvalidOperationException){}
        });
    }

    bool ConfirmUpdate(string version){
        using(var dialog=new Form()){
            dialog.Text="Actualizaciones";
            dialog.ClientSize=new Size(340,150);
            dialog.BackColor=BackColor;
            dialog.ForeColor=Color.White;
            dialog.StartPosition=FormStartPosition.CenterParent;
            dialog.FormBorderStyle=FormBorderStyle.FixedDialog;
            dialog.MaximizeBox=false;dialog.MinimizeBox=false;
            var message=new Label {Text="Hay una nueva versión disponible · "+version,
                ForeColor=Color.White,TextAlign=ContentAlignment.MiddleCenter};
            message.SetBounds(12,12,316,68);
            var accept=new Button {Text="Actualizar",DialogResult=DialogResult.OK};
            var cancel=new Button {Text="Cancelar",DialogResult=DialogResult.Cancel};
            foreach(var button in new[]{accept,cancel}){
                button.FlatStyle=FlatStyle.Flat;
                button.BackColor=Color.FromArgb(22,52,68);
                button.ForeColor=Color.White;
                button.FlatAppearance.BorderColor=Color.Turquoise;
            }
            accept.SetBounds(20,94,144,40);cancel.SetBounds(176,94,144,40);
            dialog.Controls.AddRange(new Control[]{message,accept,cancel});
            dialog.AcceptButton=accept;dialog.CancelButton=cancel;
            return dialog.ShowDialog(this)==DialogResult.OK;
        }
    }

    void InstallUpdate(){
        if(available==null || preparing)return;
        var release=available;
        preparing=true;search.Enabled=false;
        updateStatus.Text="Descargando y verificando…";
        System.Threading.ThreadPool.QueueUserWorkItem(_=>{
            Exception error=null;
            try{Updates.Prepare(release);}catch(Exception e){error=e;}
            try {BeginInvoke((Action)(()=>{
                if(error!=null){
                    preparing=false;search.Enabled=true;
                    updateStatus.Text="No se pudo actualizar";
                    MessageBox.Show(this,error.Message,"Actualizaciones",MessageBoxButtons.OK,MessageBoxIcon.Warning);
                    return;
                }
                exiting=true;Stop();icon.Dispose();Application.Exit();
            }));}catch(InvalidOperationException){}
        });
    }

    void OpenPanel(bool renew,bool background=false){
        if(!background){Show(); WindowState=FormWindowState.Normal; Activate();}
        if(!background && !checkedOnce){checkedOnce=true;if(!AutoUpdateEnabled())CheckUpdates(false);}
        if(child!=null && !renew && (background || paired || DateTime.UtcNow-codesStarted<TimeSpan.FromMinutes(3))) return;
        localIp=null;
        int bestScore=Int32.MinValue;
        foreach(var n in NetworkInterface.GetAllNetworkInterfaces()
            .Where(x=>x.OperationalStatus==OperationalStatus.Up &&
                x.NetworkInterfaceType!=NetworkInterfaceType.Loopback &&
                x.NetworkInterfaceType!=NetworkInterfaceType.Tunnel)){
            var type=n.NetworkInterfaceType;
            bool lan=type==NetworkInterfaceType.Ethernet || type==NetworkInterfaceType.GigabitEthernet ||
                type==NetworkInterfaceType.Wireless80211;
            string description=(n.Name+" "+n.Description).ToLowerInvariant();
            bool virtualAdapter=new[]{"virtual","vEthernet","vmware","vpn","tailscale","zerotier","hyper-v"}
                .Any(word=>description.Contains(word.ToLowerInvariant()));
            int score=(lan?20:0)+(n.GetIPProperties().GatewayAddresses.Count>0?10:0)-(virtualAdapter?40:0);
            foreach(var u in n.GetIPProperties().UnicastAddresses){
                var b=u.Address.GetAddressBytes();
                if(b.Length==4 && (b[0]==10 || b[0]==192&&b[1]==168 || b[0]==172&&b[1]>=16&&b[1]<=31) && score>bestScore){
                    localIp=u.Address.ToString();bestScore=score;
                }
            }
        }
        if(localIp==null){Stop();caption.Text="Conecta el PC a una red privada y vuelve a intentarlo.";return;}
        StartBridge(renew);
    }

    void OpenBridgeInBackground(){
        if(child!=null)return;
        OpenPanel(false,true);
    }

    void ClearCodes(){
        var old=image.Image;
        image.Image=null;
        if(old!=null) old.Dispose();
        pin.Text="";
    }

    void Stop(){
        ClearCodes();
        var p=child;
        child=null;
        if(p!=null){
            try {p.StandardInput.Close();if(!p.WaitForExit(600)) p.Kill();} catch {}
            p.Dispose();
        }
    }

    void StartBridge(bool renew){
        Stop();
        paired=false;
        codesStarted=DateTime.UtcNow;
        caption.Text="Preparando la conexión local…";
        caption.Refresh();
        try {
            string ip=localIp;
            string passphrase,fingerprint,pfx,token;
            var serializer=new JavaScriptSerializer();
            string store=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                devMode?"DraftLink-Dev":"DraftLink","pairing.dat");
            System.Collections.Generic.Dictionary<string,string> saved=null;
            if(!renew && File.Exists(store)){
                try{
                    var bytes=ProtectedData.Unprotect(File.ReadAllBytes(store),null,DataProtectionScope.CurrentUser);
                    saved=serializer.Deserialize<System.Collections.Generic.Dictionary<string,string>>(System.Text.Encoding.UTF8.GetString(bytes));
                }catch{}
            }
            if(saved!=null && saved.ContainsKey("token") && saved.ContainsKey("pfx")){
                passphrase=saved["passphrase"];fingerprint=saved["fingerprint"];pfx=saved["pfx"];token=saved["token"];
            }else{
            passphrase=Guid.NewGuid().ToString("N");
            token=Guid.NewGuid().ToString("N")+Guid.NewGuid().ToString("N");
            using(var rsa=new RSACryptoServiceProvider(2048)){
                rsa.PersistKeyInCsp=false;
                var req=new CertificateRequest("CN=DraftLink",rsa,HashAlgorithmName.SHA256,RSASignaturePadding.Pkcs1);
                var san=new SubjectAlternativeNameBuilder();
                san.AddIpAddress(IPAddress.Parse(ip));
                req.CertificateExtensions.Add(san.Build());
                using(var cert=req.CreateSelfSigned(DateTimeOffset.UtcNow.AddMinutes(-5),DateTimeOffset.UtcNow.AddDays(730)))
                using(var sha=SHA256.Create()){
                    fingerprint=BitConverter.ToString(sha.ComputeHash(cert.RawData)).Replace("-","");
                    pfx=Convert.ToBase64String(cert.Export(X509ContentType.Pfx,passphrase));
                }
            }
            Directory.CreateDirectory(Path.GetDirectoryName(store));
            var data=System.Text.Encoding.UTF8.GetBytes(serializer.Serialize(new {passphrase,fingerprint,pfx,token}));
            File.WriteAllBytes(store,ProtectedData.Protect(data,null,DataProtectionScope.CurrentUser));
            }
            var start=new ProcessStartInfo(Path.Combine(root,"node.exe"),"bridge.mjs"){
                WorkingDirectory=root,UseShellExecute=false,CreateNoWindow=true,
                RedirectStandardInput=true,RedirectStandardOutput=true
            };
            start.EnvironmentVariables.Remove("NODE_OPTIONS");
            start.EnvironmentVariables.Remove("NODE_TLS_REJECT_UNAUTHORIZED");
            start.EnvironmentVariables.Remove("NODE_EXTRA_CA_CERTS");
            if(!File.Exists(@"C:\Riot Games\League of Legends\lockfile") && !start.EnvironmentVariables.ContainsKey("LEAGUE_LOCKFILE")){
                foreach(var proc in Process.GetProcessesByName("LeagueClientUx")){
                    try {start.EnvironmentVariables["LEAGUE_LOCKFILE"]=Path.Combine(Path.GetDirectoryName(proc.MainModule.FileName),"lockfile");} catch {}
                    proc.Dispose();
                }
            }
            var p=child=new Process{StartInfo=start,EnableRaisingEvents=true};
            p.OutputDataReceived+=(s,e)=>{
                if(e.Data!=null && !exiting) BeginInvoke((Action)(()=>{if(child==p) Receive(e.Data);}));
            };
            p.Exited+=(s,e)=>{if(!exiting) BeginInvoke((Action)(()=>{
                if(child!=p)return;
                Stop();caption.Text="Sesión cerrada o puerto ocupado. Genera nuevos códigos.";
            }));};
            p.Start();
            p.BeginOutputReadLine();
            p.StandardInput.WriteLine(serializer.Serialize(new {ip,pfx,passphrase,fingerprint,token}));
        } catch(Exception e){Stop();caption.Text="No se pudo iniciar: "+e.Message;}
    }

    void Receive(string line){
        ClearCodes();
        if(line=="disconnected"){
            paired=false;
            OpenPanel(true,true);
            return;
        }
        if(line=="paired"){
            paired=true;
            caption.Text="Móvil conectado. Puedes cerrar esta ventana.";
            var mark=new Bitmap(260,260);
            using(var g=Graphics.FromImage(mark))
            using(var pen=new Pen(Color.Turquoise,8)){
                g.SmoothingMode=System.Drawing.Drawing2D.SmoothingMode.AntiAlias;
                g.DrawEllipse(pen,46,46,168,168);
                g.DrawLines(pen,new Point[]{new Point(86,130),new Point(118,162),new Point(176,100)});
            }
            image.Image=mark;
            pin.Text="Conectado";
            return;
        }
        string[] fields=line.Split(' ');
        if(fields.Length!=4) return;
        using(var gen=new QRCodeGenerator())
        using(var data=gen.CreateQrCode(String.Join(" ",fields,0,3),QRCodeGenerator.ECCLevel.M))
        using(var qr=new QRCode(data)) image.Image=qr.GetGraphic(5);
        pin.Text=fields[3].Insert(4," ");
        caption.Text="Escanea el QR o introduce el PIN en la misma red. Válidos durante 3 minutos.";
    }
}
