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

class Tray : Form {
    readonly NotifyIcon icon = new NotifyIcon();
    readonly PictureBox image = new PictureBox();
    readonly Label caption = new Label(), pin = new Label();
    readonly ComboBox networks = new ComboBox();
    Process child;
    bool exiting;
    static readonly string root = AppDomain.CurrentDomain.BaseDirectory;

    [STAThread] static void Main(){
        bool first;
        using(var mutex = new System.Threading.Mutex(true,@"Local\DraftLinkTray",out first)){
            if(!first) return;
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            using(var t=new Tray()) Application.Run();
        }
    }

    Tray(){
        Text="DraftLink";
        ClientSize=new Size(370,570);
        BackColor=Color.FromArgb(11,21,35);
        ForeColor=Color.White;
        Font=new Font("Segoe UI",10);
        StartPosition=FormStartPosition.CenterScreen;
        FormBorderStyle=FormBorderStyle.FixedSingle;
        MaximizeBox=false;
        var title=new Label {Text="D R A F T L I N K",ForeColor=Color.Turquoise,
            Font=new Font("Segoe UI",14,FontStyle.Bold),TextAlign=ContentAlignment.MiddleCenter};
        title.SetBounds(0,14,370,36);
        caption.SetBounds(12,54,346,48);
        caption.TextAlign=ContentAlignment.MiddleCenter;
        image.SetBounds(55,109,260,260);
        image.SizeMode=PictureBoxSizeMode.Zoom;
        pin.SetBounds(0,374,370,54);
        pin.Font=new Font("Consolas",25,FontStyle.Bold);
        pin.TextAlign=ContentAlignment.MiddleCenter;
        networks.SetBounds(35,435,300,30);
        networks.DropDownStyle=ComboBoxStyle.DropDownList;
        networks.SelectionChangeCommitted+=(s,e)=>StartBridge();
        var renew=new Button {Text="Desconectar y generar códigos",FlatStyle=FlatStyle.Flat,ForeColor=Color.Turquoise};
        renew.SetBounds(35,482,300,48);
        renew.Click+=(s,e)=>OpenPanel(true);
        Controls.AddRange(new Control[]{title,caption,image,pin,networks,renew});
        using(var bmp=new Bitmap(32,32)){
            using(var g=Graphics.FromImage(bmp)){
                g.Clear(BackColor);
                using(var font=new Font("Segoe UI",17,FontStyle.Bold))
                    g.DrawString("D",font,Brushes.Turquoise,3,0);
            }
            icon.Icon=Icon=Icon.FromHandle(bmp.GetHicon());
        }
        icon.Text="DraftLink · Doble clic para conectar";
        icon.MouseDoubleClick+=(s,e)=>{if(e.Button==MouseButtons.Left)OpenPanel(false);};
        var menu=new ContextMenuStrip();
        menu.Items.Add("Abrir DraftLink",null,(s,e)=>OpenPanel(false));
        menu.Items.Add("Desconectar",null,(s,e)=>{Stop();Hide();});
        menu.Items.Add("Salir",null,(s,e)=>{exiting=true;Stop();icon.Dispose();Application.Exit();});
        icon.ContextMenuStrip=menu;
        icon.Visible=true;
        FormClosing+=(s,e)=>{if(!exiting && e.CloseReason==CloseReason.UserClosing){e.Cancel=true;Hide();}};
        icon.ShowBalloonTip(3500,"DraftLink","Haz doble clic en la D para mostrar el QR y el PIN.",ToolTipIcon.Info);
    }

    void OpenPanel(bool renew){
        Show(); WindowState=FormWindowState.Normal; Activate();
        if(child!=null && !renew) return;
        var previous=networks.SelectedItem;
        networks.Items.Clear();
        foreach(var n in NetworkInterface.GetAllNetworkInterfaces()
            .Where(x=>x.OperationalStatus==OperationalStatus.Up)
            .OrderByDescending(x=>x.GetIPProperties().GatewayAddresses.Count)){
            foreach(var u in n.GetIPProperties().UnicastAddresses){
                var b=u.Address.GetAddressBytes();
                if(b.Length==4 && (b[0]==10 || b[0]==192&&b[1]==168 || b[0]==172&&b[1]>=16&&b[1]<=31))
                    networks.Items.Add(u.Address.ToString());
            }
        }
        if(networks.Items.Count==0){Stop();caption.Text="Conecta el PC a una red privada y vuelve a intentarlo.";return;}
        networks.SelectedIndex=previous!=null && networks.Items.Contains(previous)?networks.Items.IndexOf(previous):0;
        StartBridge();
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

    void StartBridge(){
        Stop();
        caption.Text="Preparando la conexión local…";
        caption.Refresh();
        try {
            string ip=networks.SelectedItem.ToString();
            string passphrase=Guid.NewGuid().ToString("N");
            string fingerprint,pfx;
            using(var rsa=new RSACryptoServiceProvider(2048)){
                rsa.PersistKeyInCsp=false;
                var req=new CertificateRequest("CN=DraftLink",rsa,HashAlgorithmName.SHA256,RSASignaturePadding.Pkcs1);
                var san=new SubjectAlternativeNameBuilder();
                san.AddIpAddress(IPAddress.Parse(ip));
                req.CertificateExtensions.Add(san.Build());
                using(var cert=req.CreateSelfSigned(DateTimeOffset.UtcNow.AddMinutes(-5),DateTimeOffset.UtcNow.AddDays(7)))
                using(var sha=SHA256.Create()){
                    fingerprint=BitConverter.ToString(sha.ComputeHash(cert.RawData)).Replace("-","");
                    pfx=Convert.ToBase64String(cert.Export(X509ContentType.Pfx,passphrase));
                }
            }
            var start=new ProcessStartInfo(Path.Combine(root,"node.exe"),"bridge.mjs"){
                WorkingDirectory=root,UseShellExecute=false,CreateNoWindow=true,
                RedirectStandardInput=true,RedirectStandardOutput=true
            };
            start.EnvironmentVariables.Remove("NODE_OPTIONS");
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
            p.StandardInput.WriteLine(new JavaScriptSerializer().Serialize(new {ip,pfx,passphrase,fingerprint}));
        } catch(Exception e){Stop();caption.Text="No se pudo iniciar: "+e.Message;}
    }

    void Receive(string line){
        ClearCodes();
        if(line=="paired"){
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
