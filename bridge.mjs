import {createServer} from 'node:https'
import {createSocket} from 'node:dgram'
import {randomBytes,randomInt} from 'node:crypto'
import {createInterface} from 'node:readline'
import {league,execute} from './league.mjs'
import {pairing} from './pairing.mjs'

const input=createInterface({input:process.stdin})
input.on('close',()=>process.exit())
input.once('line',line=>{
  const {ip,pfx,passphrase,fingerprint}=JSON.parse(line)
  const secret=()=>randomBytes(24).toString('hex')
  const pin=String(randomInt(100000000)).padStart(8,'0')
  const qr=secret(), token=secret()
  let paired=false, busy=false, idle
  function heartbeat(){
    clearTimeout(idle)
    idle=setTimeout(()=>process.exit(),15*60*1000)
    idle.unref()
  }
  const expires=Date.now()+180000
  const pair=pairing(pin,fingerprint)
  const discovery=createSocket('udp4')
  const active=()=>!paired && Date.now()<expires
  discovery.on('message',(msg,peer)=>{
    if(active() && msg.toString()==='DRAFTLINK/2' &&
       /^(10\.|192\.168\.|172\.(1[6-9]|2\d|3[01])\.)/.test(peer.address))
      discovery.send('DL2 '+ip+' '+fingerprint,peer.port,peer.address)
  })
  discovery.bind(8788,'0.0.0.0')
  function claim(){
    heartbeat()
    paired=true
    discovery.close()
    console.log('paired')
    return {token}
  }
  const server=createServer({pfx:Buffer.from(pfx,'base64'),passphrase,minVersion:'TLSv1.2'},async(req,res)=>{
    function send(status,value){
      res.writeHead(status,{'Content-Type':'application/json','Cache-Control':'no-store'})
      res.end(JSON.stringify(value))
    }
    const denied=()=>send(403,{error:'Código incorrecto, agotado o caducado'})
    if(req.method!=='POST'||req.url!=='/') return denied()
    const auth=req.headers.authorization
    if(!active() && (!paired || auth!=='Bearer '+token)) return denied()
    let locked=false
    try {
      let raw=''
      req.setEncoding('utf8')
      for await(const chunk of req){
        raw+=chunk
        if(raw.length>4096) return send(413,{error:'Solicitud demasiado larga'})
      }
      const command=JSON.parse(raw)
      if(active() && auth==='Bearer '+qr && command.action==='claim') return send(200,claim())
      if(active() && command.action==='pair'){
        const result=pair(command.a)
        return result ? send(200,result===true?claim():result) : denied()
      }
      if(!paired || auth!=='Bearer '+token) return denied()
      heartbeat()
      if(command.action==='disconnect'){
        res.on('finish',()=>setTimeout(()=>process.exit(),100))
        return send(200,{ok:true})
      }
      if(busy) return send(409,{error:'Ocupado'})
      busy=locked=true
      const result=await execute(league,command)
      send(200,['state','readyStatus','catalog','friends','pages','skins'].includes(command.action)?result:{ok:true})
    } catch(e) {
      send(400,{error:/^(Acción|League HTTP|Página)/.test(e.message)?e.message:'Abre League y comprueba la sesión del PC'})
    } finally {if(locked) busy=false}
  })
  server.requestTimeout=5000
  server.maxConnections=12
  server.setTimeout(8000,s=>s.destroy())
  server.listen(8787,ip,()=>{
    console.log([ip,fingerprint,qr,pin].join(' '))
    setTimeout(()=>{if(!paired) process.exit()},180000).unref()
  })
})
