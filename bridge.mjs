import {createServer} from 'node:https'
import {randomBytes,X509Certificate} from 'node:crypto'
import {execFileSync} from 'node:child_process'
import {mkdtempSync,readFileSync,rmSync} from 'node:fs'
import {tmpdir,networkInterfaces} from 'node:os'
import {join} from 'node:path'
import {league,execute} from './league.mjs'

const ip=process.argv[2] || '127.0.0.1'
if(!Object.values(networkInterfaces()).flat().some(n=>n.address===ip && n.family==='IPv4') ||
 !/^(127\.|10\.|192\.168\.|172\.(1[6-9]|2\d|3[01])\.)/.test(ip))
  throw Error('Usa la IPv4 privada de este PC')
const secret=()=>randomBytes(24).toString('hex')
const token=secret(), passphrase=secret()
const dir=mkdtempSync(join(tmpdir(),'draftlink-'))
const file=join(dir,'server.p12')
let pfx,pin
try {
  execFileSync('keytool',['-genkeypair','-alias','bridge','-keystore',file,'-storetype','PKCS12',
    '-storepass:env','STORE_PASS','-keyalg','RSA','-keysize','2048','-validity','2',
    '-dname','CN=DraftLink','-ext','SAN=ip:'+ip],{env:{...process.env,STORE_PASS:passphrase}})
  pfx=readFileSync(file)
  const cert=execFileSync('keytool',['-exportcert','-alias','bridge','-keystore',file,
    '-storepass:env','STORE_PASS'],{env:{...process.env,STORE_PASS:passphrase}})
  pin=new X509Certificate(cert).fingerprint256.replaceAll(':','')
} finally {rmSync(dir,{recursive:true,force:true})}
let busy=false
const server=createServer({pfx,passphrase},async(req,res)=>{
  function send(status,value){
    res.writeHead(status,{'Content-Type':'application/json','Cache-Control':'no-store'})
    res.end(JSON.stringify(value))
  }
  if(req.method!=='POST'||req.url!=='/'||req.headers.authorization!=='Bearer '+token)
    return send(403,{error:'Acceso denegado'})
  if(busy) return send(409,{error:'Ocupado'})
  busy=true
  try {
    let raw=''
    for await(const chunk of req){
      raw+=chunk
      if(raw.length>2048) return send(413,{error:'Solicitud demasiado larga'})
    }
    const command=JSON.parse(raw)
    const result=await execute(league,command)
    send(200,command.action==='state'?result:{ok:true})
  } catch(e) {
    send(400,{error:/^(Acción|League HTTP)/.test(e.message)?e.message:'Comprueba el cliente de League'})
  } finally {busy=false}
})
server.requestTimeout=5000
server.listen(8787,ip,()=>{

  console.log('Código privado de sesión (no compartir):',ip+' '+pin+' '+token)
})