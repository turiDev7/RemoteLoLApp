using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Net;
using System.Security.Cryptography;
using System.Text;
using System.Web.Script.Serialization;
using System.Windows.Forms;

[assembly: System.Reflection.AssemblyVersion("0.7.10.0")]
[assembly: System.Reflection.AssemblyFileVersion("0.7.10.0")]

static class Updates {
    public const string Version = "0.7.10";
    const string Api = "https://api.github.com/repos/turiDev7/RemoteLoLApp/releases/latest";
    const string Prefix = "https://github.com/turiDev7/RemoteLoLApp/releases/download/";
    static readonly string[] Files = {"DraftLink.exe","node.exe","QRCoder.dll","bridge.mjs",
        "league.mjs","loadout.mjs","pairing.mjs","LICENSE-node.txt","LICENSE-QR.txt"};
    public class Release {
        public string Tag, Url, Hash;
        public long Size;
    }
    static Version Parse(string value){
        if(value.StartsWith("v"))value=value.Substring(1);
        var parts=value.Split('.');
        if(parts.Length<2 || parts.Length>3)throw new IOException("Versión no válida");
        foreach(var part in parts)if(part.Length==0 || !System.Text.RegularExpressions.Regex.IsMatch(part,@"^\d+$"))
            throw new IOException("Versión no válida");
        return new Version(Int32.Parse(parts[0]),Int32.Parse(parts[1]),parts.Length==3?Int32.Parse(parts[2]):0);
    }
    static HttpWebResponse Open(string address){
        ServicePointManager.SecurityProtocol=SecurityProtocolType.Tls12;
        for(int i=0;i<6;i++){
            var uri=new Uri(address);
            if(uri.Scheme!="https" || !(uri.Host=="api.github.com" || uri.Host=="github.com" ||
                uri.Host=="release-assets.githubusercontent.com" || uri.Host=="objects.githubusercontent.com" ||
                uri.Host=="github-releases.githubusercontent.com"))throw new IOException("Destino no permitido");
            var req=(HttpWebRequest)WebRequest.Create(uri);
            req.UserAgent="DraftLink";req.AllowAutoRedirect=false;req.Timeout=15000;req.ReadWriteTimeout=30000;
            HttpWebResponse res;
            try {res=(HttpWebResponse)req.GetResponse();}
            catch(WebException e){
                var response=e.Response as HttpWebResponse;
                if(address==Api && response!=null && response.StatusCode==HttpStatusCode.NotFound){response.Close();return null;}
                throw;
            }
            int status=(int)res.StatusCode;
            if(status>=300 && status<400){
                string next=res.Headers["Location"];res.Close();
                if(next==null)throw new IOException("Redirección inválida");
                address=new Uri(uri,next).AbsoluteUri;continue;
            }
            if(status!=200){res.Close();throw new IOException("GitHub: HTTP "+status);}
            return res;
        }
        throw new IOException("Demasiadas redirecciones");
    }
    public static Release Latest(){
        using(var response=Open(Api)){
            if(response==null)return null;
            string json;
            using(var reader=new StreamReader(response.GetResponseStream())){
                var buffer=new char[8192];var text=new StringBuilder();int n;
                while((n=reader.Read(buffer,0,buffer.Length))>0){
                    if(text.Length+n>1024*1024)throw new IOException("Respuesta demasiado grande");
                    text.Append(buffer,0,n);
                }
                json=text.ToString();
            }
            var data=(Dictionary<string,object>)new JavaScriptSerializer().DeserializeObject(json);
            string tag=(string)data["tag_name"];
            if((bool)data["draft"] || (bool)data["prerelease"] || Parse(tag).CompareTo(Parse(Version))<=0)return null;
            foreach(var item in (object[])data["assets"]){
                var asset=(Dictionary<string,object>)item;
                if((string)asset["name"]!="DraftLink-Windows.zip")continue;
                string url=(string)asset["browser_download_url"],digest=asset.ContainsKey("digest")?asset["digest"] as string:null;
                long size=Convert.ToInt64(asset["size"]);
                if(!url.StartsWith(Prefix,StringComparison.Ordinal) || digest==null ||
                    !System.Text.RegularExpressions.Regex.IsMatch(digest,@"^sha256:[0-9a-fA-F]{64}$") ||
                    size<=0 || size>200000000)throw new IOException("El ZIP no tiene una verificación válida");
                return new Release{Tag=tag,Url=url,Hash=digest.Substring(7),Size=size};
            }
            throw new IOException("La release no contiene DraftLink-Windows.zip");
        }
    }
    static string UpdatesRoot(){
        return Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"DraftLink","updates");
    }
    public static void Prepare(Release release){
        string stage=Path.Combine(UpdatesRoot(),Guid.NewGuid().ToString("N"));
        string payload=Path.Combine(stage,"payload");
        Directory.CreateDirectory(payload);
        string zip=Path.Combine(stage,"update.zip");
        using(var response=Open(release.Url))
        using(var input=response.GetResponseStream())
        using(var output=File.Create(zip)){
            var buf=new byte[16384];int n;long total=0;
            while((n=input.Read(buf,0,buf.Length))>0){
                total+=n;if(total>release.Size)throw new IOException("Tamaño incorrecto");
                output.Write(buf,0,n);
            }
            if(total!=release.Size)throw new IOException("Descarga incompleta");
        }
        using(var sha=SHA256.Create())
        using(var input=File.OpenRead(zip)){
            string hash=BitConverter.ToString(sha.ComputeHash(input)).Replace("-","");
            if(!hash.Equals(release.Hash,StringComparison.OrdinalIgnoreCase))throw new IOException("Verificación SHA-256 fallida");
        }
        using(var archive=ZipFile.OpenRead(zip)){
            var seen=new HashSet<string>(StringComparer.OrdinalIgnoreCase);
            long total=0;
            foreach(var entry in archive.Entries){
                string name=entry.FullName.Replace('\\','/');
                if(name=="Windows/" && entry.Length==0)continue;
                if(!name.StartsWith("Windows/",StringComparison.Ordinal))throw new IOException("Ruta inválida");
                string file=name.Substring(8);
                if(Array.IndexOf(Files,file)<0 || !seen.Add(file))throw new IOException("Archivo inesperado");
                total+=entry.Length;
                if(total>220000000)throw new IOException("ZIP demasiado grande");
                using(var input=entry.Open())
                using(var output=File.Create(Path.Combine(payload,file))){
                    var buf=new byte[16384];int n;long written=0;
                    while((n=input.Read(buf,0,buf.Length))>0){
                        written+=n;if(written>entry.Length)throw new IOException("Tamaño incorrecto");
                        output.Write(buf,0,n);
                    }
                    if(written!=entry.Length)throw new IOException("Archivo incompleto");
                }
            }
            if(seen.Count!=Files.Length)throw new IOException("ZIP incompleto");
        }
        string exe=Path.Combine(payload,"DraftLink.exe");
        string version=FileVersionInfo.GetVersionInfo(exe).FileVersion;
        if(Parse(String.Join(".",version.Split('.'),0,3)).CompareTo(Parse(release.Tag))!=0)
            throw new IOException("La versión del ejecutable no coincide");
        File.Copy(Application.ExecutablePath,Path.Combine(stage,"updater.exe"));
        File.Copy(Path.Combine(payload,"QRCoder.dll"),Path.Combine(stage,"QRCoder.dll"));
        var start=new ProcessStartInfo(Path.Combine(stage,"updater.exe"),
            "--apply-update "+Process.GetCurrentProcess().Id+" \""+stage+"\" \""+AppDomain.CurrentDomain.BaseDirectory.TrimEnd('\\')+"\"");
        start.UseShellExecute=false;
        Process.Start(start);
    }
    public static void Apply(string[] args){
        try{
            if(args.Length!=4)throw new IOException("Solicitud inválida");
            string stage=Path.GetFullPath(args[2]),root=Path.GetFullPath(args[3]);
            if(!stage.StartsWith(Path.GetFullPath(UpdatesRoot())+Path.DirectorySeparatorChar,StringComparison.OrdinalIgnoreCase) ||
                !File.Exists(Path.Combine(root,"DraftLink.exe")))throw new IOException("Ruta inválida");
            try {using(var parent=Process.GetProcessById(Int32.Parse(args[1])))if(!parent.WaitForExit(30000))throw new IOException("DraftLink sigue abierto");}
            catch(ArgumentException){}
            string backup=Path.Combine(stage,"backup"),payload=Path.Combine(stage,"payload");
            Directory.CreateDirectory(backup);
            foreach(string file in Files)File.Copy(Path.Combine(root,file),Path.Combine(backup,file));
            var changed=new List<string>();
            try{
                foreach(string file in Files){
                    changed.Add(file);
                    File.Copy(Path.Combine(payload,file),Path.Combine(root,file),true);
                }
            }catch{
                foreach(string file in changed)File.Copy(Path.Combine(backup,file),Path.Combine(root,file),true);
                throw;
            }
            Process.Start(Path.Combine(root,"DraftLink.exe"));
        }catch(Exception e){
            MessageBox.Show("No se pudo completar la actualización: "+e.Message,"DraftLink",MessageBoxButtons.OK,MessageBoxIcon.Error);
        }
    }
}
