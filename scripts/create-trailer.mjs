import { createRequire } from 'node:module';
import { mkdir, writeFile } from 'node:fs/promises';
import { resolve, join, dirname } from 'node:path';
import { spawnSync } from 'node:child_process';
import { renderMotion } from './trailer-motion.mjs';

// Install sharp and @ffmpeg-installer/win32-x64 in a separate directory.
const require = createRequire(process.env.TRAILER_TOOLS
  ? join(process.env.TRAILER_TOOLS, 'package.json') : import.meta.url);
const sharp = require('sharp');
const ffmpeg = join(dirname(require.resolve('@ffmpeg-installer/win32-x64/package.json')), 'ffmpeg.exe');
const root = resolve(import.meta.dirname, '..');
const work = join(root, 'work', 'trailer');
const out = join(root, 'docs', 'trailer', 'RemoteQueue-Trailer.mp4');
const shots = join(root, 'docs', 'screenshots');
function run(args) {
  const p = spawnSync(ffmpeg, ['-hide_banner', '-loglevel', 'error', '-y', ...args], { cwd: work, encoding: 'utf8', maxBuffer: 8e6 });
  if (p.status !== 0) throw new Error(p.stderr || String(p.error));
}
async function score(seconds) {
  const rate = 44100, count = rate * seconds, data = Buffer.alloc(44 + count*2);
  data.write('RIFF',0); data.writeUInt32LE(36+count*2,4); data.write('WAVEfmt ',8);
  data.writeUInt32LE(16,16); data.writeUInt16LE(1,20); data.writeUInt16LE(1,22);
  data.writeUInt32LE(rate,24); data.writeUInt32LE(rate*2,28); data.writeUInt16LE(2,32);
  data.writeUInt16LE(16,34); data.write('data',36); data.writeUInt32LE(count*2,40);
  const notes = [110, 130.81, 146.83, 98];
  const cuts = [0,3,5,8,11,13,15.5,18.5,20.5,23,26];
  let noiseState = 1234567;
  for (let k=0;k<count;k++) {
    const t=k/rate, beat=t%0.5, note=notes[Math.floor(t/2)%4];
    const env=Math.min(1,t/1.2,(seconds-t)/1.5);
    const bass=0.15*Math.sin(2*Math.PI*note*t)*(0.6+0.4*Math.exp(-beat*8));
    const pulse=0.23*Math.sin(2*Math.PI*(48*beat+65*(1-Math.exp(-beat*32))/32))*Math.exp(-beat*12);
    const step=t%0.25, tone=note*[2,3,4,3][Math.floor(t*4)%4];
    const arp=0.065*Math.sin(2*Math.PI*tone*step)*Math.exp(-step*17);
    const swell=0.035*Math.sin(2*Math.PI*note*2.005*t);
    noiseState = (Math.imul(noiseState,1664525)+1013904223) >>> 0;
    const noise = noiseState/2147483648-1;
    const hat = noise*0.055*Math.exp(-step*65);
    const snareTime = (t+0.0)%1;
    const snare = noise*0.12*Math.exp(-snareTime*22);
    let impact = 0;
    for (const cut of cuts) {
      const dt=t-cut;
      if (dt>=0 && dt<0.7) impact += 0.15*Math.sin(2*Math.PI*55*dt)*Math.exp(-dt*7);
    }
    data.writeInt16LE(Math.round(32767*Math.max(-1,Math.min(1,(bass+pulse+arp+swell+hat+snare+impact)*env))),44+k*2);
  }
  await writeFile(join(work,'score.wav'),data);
}
await mkdir(work,{recursive:true}); await mkdir(join(root,'docs','trailer'),{recursive:true});
await renderMotion({ sharp, run, work, shots, out, score });
console.log(out);
