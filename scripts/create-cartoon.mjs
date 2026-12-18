import { createRequire } from 'node:module';
import { mkdir, writeFile } from 'node:fs/promises';
import { join, resolve, dirname } from 'node:path';
import { spawnSync } from 'node:child_process';
import { dialogue } from './cartoon-dialogue.mjs';
import { cartoonFrame } from './cartoon-art.mjs';

const require=createRequire(process.env.TRAILER_TOOLS
  ?join(process.env.TRAILER_TOOLS,'package.json'):import.meta.url);
const sharp=require('sharp');
const ffmpeg=join(dirname(require.resolve('@ffmpeg-installer/win32-x64/package.json')),'ffmpeg.exe');
const root=resolve(import.meta.dirname,'..'), work=join(root,'work','cartoon','render');
const voices=join(root,'docs','trailer','cartoon-voices');
const out=join(root,'docs','trailer','RemoteQueue-Cartoon.mp4');
const rate=48000, fps=12;
await mkdir(work,{recursive:true});
function run(args,binary=false) {
  const p=spawnSync(ffmpeg,['-hide_banner','-loglevel','error','-y',...args],{
    cwd:work,encoding:binary?undefined:'utf8',maxBuffer:40e6
  });
  if(p.status!==0) throw new Error(String(p.stderr||p.error));
  return p.stdout;
}
const clips=[];
for(let i=0;i<dialogue.length;i++){
  const raw=run(['-i',join(voices,`line-${i}.mp3`),'-ac','1','-ar',String(rate),'-f','f32le','pipe:1'],true);
  const pcm=new Float32Array(raw.buffer,raw.byteOffset,Math.floor(raw.byteLength/4));
  let first=0,last=pcm.length-1,peak=0;
  for(let n=0;n<pcm.length;n++) peak=Math.max(peak,Math.abs(pcm[n]));
  const threshold=peak*.025;
  while(first<last&&Math.abs(pcm[first])<threshold)first++;
  while(last>first&&Math.abs(pcm[last])<threshold)last--;
  first=Math.max(0,first-Math.round(rate*.06));
  last=Math.min(pcm.length-1,last+Math.round(rate*.12));
  const audio=Float32Array.from(pcm.subarray(first,last+1),v=>v*.82/Math.max(peak,.001));
  clips.push({audio,d:audio.length/rate,...dialogue[i]});
}
const scenes=[];
let cursor=0;
for(const name of ['desk','kitchen','phone','toast','end']){
  const lines=clips.filter(c=>c.scene===name);
  const start=cursor;
  cursor+=name==='desk'?.6:name==='end'?2.8:.35;
  for(const c of lines){c.start=cursor;cursor+=c.d+.24;}
  if(name!=='end')cursor+=name==='toast'?1.1:.35;
  // Align cuts to whole animation frames.
  cursor=Math.ceil(cursor*fps)/fps;
  scenes.push({name,start,end:cursor,lines});
}
const samples=Math.ceil(cursor*rate), left=new Float32Array(samples), right=new Float32Array(samples);
for(const c of clips) {
  const offset=Math.round(c.start*rate);
  for(let n=0;n<c.audio.length;n++) {left[offset+n]+=c.audio[n];right[offset+n]+=c.audio[n];}
}
const tau=Math.PI*2;
const notes=[261.63,329.63,392,523.25,293.66,349.23,440,587.33];
let seed=4321;
const phoneScene=scenes.find(s=>s.name==='phone'), toastScene=scenes.find(s=>s.name==='toast');
const effects=[
  [phoneScene.start+.05,'ping'],[phoneScene.start+(phoneScene.end-phoneScene.start)*.57,'tap'],
  [phoneScene.start+(phoneScene.end-phoneScene.start)*.88,'tap'],[toastScene.start+.04,'ding']
];
for(let n=0;n<samples;n++){
  const t=n/rate, beat=t%0.42, step=Math.floor(t/.21), pluck=t%.21;
  const note=notes[[0,2,1,3,4,6,5,7][step%8]];
  const fade=Math.max(0,Math.min(1,t/.5,(cursor-t)/.8));
  const music=(.042*Math.sin(tau*note*pluck)*Math.exp(-pluck*16)
    +.032*Math.sin(tau*(step%8<4?130.81:146.83)*t)*Math.exp(-beat*5))*fade;
  seed=(Math.imul(seed,1664525)+1013904223)>>>0;
  const noise=seed/2147483648-1;
  let fx=0;
  for(const [at,type] of effects) {
    const dt=t-at;
    if(dt<0||dt>1.3)continue;
    if(type==='tap')fx+=.13*noise*Math.exp(-dt*75);
    else {
      const f=type==='ding'?880:660;
      fx+=.18*(Math.sin(tau*f*dt)+.35*Math.sin(tau*f*2.01*dt))*Math.exp(-dt*4);
    }
  }
  left[n]=Math.tanh(left[n]+music+fx);
  right[n]=Math.tanh(right[n]+music*.85+fx);
}
const wav=Buffer.alloc(44+samples*4);
wav.write('RIFF',0);wav.writeUInt32LE(wav.length-8,4);wav.write('WAVEfmt ',8);
wav.writeUInt32LE(16,16);wav.writeUInt16LE(1,20);wav.writeUInt16LE(2,22);
wav.writeUInt32LE(rate,24);wav.writeUInt32LE(rate*4,28);wav.writeUInt16LE(4,32);
wav.writeUInt16LE(16,34);wav.write('data',36);wav.writeUInt32LE(samples*4,40);
for(let n=0;n<samples;n++){wav.writeInt16LE(Math.round(left[n]*32767),44+n*4);wav.writeInt16LE(Math.round(right[n]*32767),46+n*4);}
await writeFile(join(work,'mix.wav'),wav);
const frames=Math.round(cursor*fps);
for(let batch=0;batch<frames;batch+=6){
  await Promise.all(Array.from({length:Math.min(6,frames-batch)},async(_,j)=>{
    const f=batch+j,t=f/fps, scene=scenes.find(s=>t>=s.start&&t<s.end)||scenes.at(-1);
    const line=scene.lines.find(c=>t>=c.start&&t<c.start+c.d);
    let active='';
    if(line){
      const pos=Math.floor((t-line.start)*rate);
      let energy=0;
      for(let k=0;k<700&&pos+k<line.audio.length;k++)energy+=line.audio[pos+k]**2;
      if(Math.sqrt(energy/700)>.013)active=line.who;
    }
    const progress=(t-scene.start)/(scene.end-scene.start);
    const svg=cartoonFrame(scene.name,t-scene.start,active,line?.text||'',progress);
    await sharp(Buffer.from(svg)).resize(1280,720).png().toFile(join(work,`frame-${String(f).padStart(4,'0')}.png`));
  }));
}
run(['-framerate',String(fps),'-i','frame-%04d.png','-i','mix.wav','-vf','scale=1920:1080:flags=lanczos,fps=24',
  '-c:v','libx264','-preset','veryfast','-crf','19','-threads','4','-pix_fmt','yuv420p',
  '-c:a','aac','-b:a','192k','-shortest','-movflags','+faststart',out]);
console.log(`${out} (${cursor.toFixed(1)}s)`);
