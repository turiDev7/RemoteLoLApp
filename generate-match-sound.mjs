import {mkdirSync,writeFileSync} from 'node:fs'
// Original three-note match notification.
const rate=44100, duration=1.15, count=Math.floor(rate*duration)
const wav=Buffer.alloc(44+count*2)
wav.write('RIFF');wav.writeUInt32LE(36+count*2,4);wav.write('WAVE',8)
wav.write('fmt ',12);wav.writeUInt32LE(16,16);wav.writeUInt16LE(1,20)
wav.writeUInt16LE(1,22);wav.writeUInt32LE(rate,24);wav.writeUInt32LE(rate*2,28)
wav.writeUInt16LE(2,32);wav.writeUInt16LE(16,34);wav.write('data',36);wav.writeUInt32LE(count*2,40)
for(let i=0;i<count;i++){
  const t=i/rate
  let sample=0
  for(const [start,f] of [[0,440],[.16,659.25],[.33,880]]){
    const x=t-start
    if(x>=0)sample+=Math.min(1,x*100)*Math.exp(-4.8*x)*
      (Math.sin(2*Math.PI*f*x)+.22*Math.sin(4*Math.PI*f*x))
  }
  wav.writeInt16LE(Math.round(Math.max(-1,Math.min(1,sample*.29))*32767),44+i*2)
}
mkdirSync('app/src/main/res/raw',{recursive:true})
writeFileSync('app/src/main/res/raw/match_found.wav',wav)
