import { createRequire } from 'node:module';
import { mkdir, writeFile } from 'node:fs/promises';
import { resolve, join, dirname } from 'node:path';
import { spawnSync } from 'node:child_process';

// Install sharp and @ffmpeg-installer/win32-x64 in a separate directory.
const require = createRequire(process.env.TRAILER_TOOLS
  ? join(process.env.TRAILER_TOOLS, 'package.json') : import.meta.url);
const sharp = require('sharp');
const ffmpeg = join(dirname(require.resolve('@ffmpeg-installer/win32-x64/package.json')), 'ffmpeg.exe');
const root = resolve(import.meta.dirname, '..');
const work = join(root, 'work', 'trailer');
const out = join(root, 'docs', 'trailer', 'RemoteQueue-Trailer.mp4');
const shots = join(root, 'docs', 'screenshots');
const scenes = [
  { tag: 'INTRODUCTION', title: ['Your lobby.', 'In your pocket.'], sub: ['RemoteQueue for Android + Windows'], shots: ['league-lobby', 'valorant-lobby'], color: '#58e0e0' },
  { tag: '01 / CONNECT', title: ['Link your phone', 'to your PC.'], sub: ['Pair over your local network', 'with a QR code or PIN.'], shots: ['start'], color: '#58e0e0' },
  { tag: '02 / LEAGUE OF LEGENDS', title: ['From lobby', 'to Champ Select.'], sub: ['Manage the queue, picks, bans', 'and team requests.'], shots: ['league-draft-sequential', 'league-lobby'], color: '#e5bc70' },
  { tag: '03 / LEAGUE OF LEGENDS', title: ['Make it', 'your build.'], sub: ['Explore champions and configure', 'runes from your phone.'], shots: ['league-runes', 'league-rune-editor'], color: '#e5bc70' },
  { tag: '04 / VALORANT', title: ['Enter Agent Select.'], sub: ['Manage your lobby and choose', 'an agent from Android.'], shots: ['valorant-select', 'valorant-lobby'], color: '#ff647b' },
  { tag: '05 / VALORANT', title: ['Explore your', 'collection.'], sub: ['Browse agents and view', 'available cosmetics.'], shots: ['valorant-collection'], color: '#ff647b' },
  { tag: 'REMOTEQUEUE', title: ['Your lobby.', 'Your mobile control.'], sub: ['League of Legends  /  VALORANT'], shots: ['league-lobby', 'valorant-select'], color: '#58e0e0' },
  { tag: 'CREDITS', title: ['RemoteQueue'], sub: ['App made by turigar'], shots: [], color: '#58e0e0' }
];
const esc = s => s.replaceAll('&', '&amp;').replaceAll('<', '&lt;');
function run(args) {
  const p = spawnSync(ffmpeg, ['-hide_banner', '-loglevel', 'error', '-y', ...args], { cwd: work, encoding: 'utf8', maxBuffer: 8e6 });
  if (p.status !== 0) throw new Error(p.stderr || String(p.error));
}
function background(s, i, typography = false) {
  let grid = '';
  for (let x = -700; x < 1700; x += 64) grid += `<path d="M${x} 720 l720 -720"/>`;
  for (let y = 0; y < 720; y += 64) grid += `<path d="M0 ${y} H1280"/>`;
  const credit = i === 7;
  const x = credit ? 640 : 72;
  const align = credit ? 'middle' : 'start';
  const title = s.title.map((t, n) => `<text x="${x}" y="${300 + n * 79}" font-size="${i === 4 ? 51 : credit ? 88 : 66}" font-weight="700" fill="#f3f5f7">${esc(t)}</text>`).join('');
  const sub = s.sub.map((t,n) => `<text x="${x}" y="${(credit ? 376 : 450) + n * 34}" font-size="${credit ? 32 : 25}" fill="${credit ? s.color : '#b8c8d3'}">${esc(t)}</text>`).join('');
  return Buffer.from(`<svg width="1280" height="720" xmlns="http://www.w3.org/2000/svg">
  <defs><radialGradient id="g" cx="${credit ? '50%' : '78%'}" cy="48%" r="74%"><stop stop-color="${s.color}" stop-opacity=".25"/><stop offset=".58" stop-color="#142635"/><stop offset="1" stop-color="#080f1b"/></radialGradient></defs>
  ${typography ? '' : `<rect width="1280" height="720" fill="#080f1b"/><rect width="1280" height="720" fill="url(#g)"/>
  <g stroke="${s.color}" stroke-width="1" opacity=".075" fill="none">${grid}</g>
  <path d="M0 620 L460 620 545 535 1280 535" stroke="${s.color}" opacity=".22" fill="none"/>`}
  ${typography ? `
  <g font-family="Segoe UI, Arial, sans-serif" text-anchor="${align}">
  <text x="${x}" y="190" font-size="17" font-weight="600" letter-spacing="3" fill="${s.color}">${s.tag}</text>
  <path d="M${credit ? 598 : 72} 210 h84" stroke="${s.color}" stroke-width="3"/>
  ${title}${sub}</g>
  <text x="72" y="672" font-family="Segoe UI, Arial" font-size="14" letter-spacing="3" fill="#8298a7">REMOTEQUEUE  /  PRODUCT FILM</text>
  <text x="1208" y="672" text-anchor="end" font-family="Arial" font-size="15" fill="${s.color}">0${i+1} / 08</text>` : ''}
  </svg>`);
}
async function frame(s, i) {
  const layers = [];
  for (let n = 0; n < s.shots.length; n++) {
    const height = s.shots.length === 1 ? 540 : (n === 0 ? 552 : 438);
    const width = Math.round(height * 1080 / 2400);
    const left = s.shots.length === 1 ? 864 : (n === 0 ? 765 : 1014);
    const top = n === 0 ? 67 : 143;
    const shot = await sharp(join(shots, `v084-en-${s.shots[n]}.png`)).resize(width, height, {fit:'fill'}).png().toBuffer();
    const mask = Buffer.from(`<svg width="${width}" height="${height}"><rect width="${width}" height="${height}" rx="16" fill="white"/></svg>`);
    const rounded = await sharp(shot).ensureAlpha().composite([{input:mask, blend:'dest-in'}]).png().toBuffer();
    const border = Buffer.from(`<svg width="${width+12}" height="${height+12}"><rect width="100%" height="100%" rx="22" fill="#080f18" stroke="${s.color}" stroke-width="2"/></svg>`);
    layers.push({input:border, left:left-6, top:top-6}, {input:rounded,left,top});
  }
  await sharp(background(s,i)).png().toFile(join(work, `scene-${i}.png`));
  await sharp(background(s,i,true)).png().toFile(join(work, `type-${i}.png`));
  await sharp({create:{width:1280,height:720,channels:4,background:{r:0,g:0,b:0,alpha:0}}})
    .composite(layers).png().toFile(join(work, `phones-${i}.png`));
}
async function score(seconds) {
  const rate = 44100, count = rate * seconds, data = Buffer.alloc(44 + count*2);
  data.write('RIFF',0); data.writeUInt32LE(36+count*2,4); data.write('WAVEfmt ',8);
  data.writeUInt32LE(16,16); data.writeUInt16LE(1,20); data.writeUInt16LE(1,22);
  data.writeUInt32LE(rate,24); data.writeUInt32LE(rate*2,28); data.writeUInt16LE(2,32);
  data.writeUInt16LE(16,34); data.write('data',36); data.writeUInt32LE(count*2,40);
  const notes = [110, 130.81, 146.83, 98];
  for (let k=0;k<count;k++) {
    const t=k/rate, beat=t%0.5, note=notes[Math.floor(t/2)%4];
    const env=Math.min(1,t/1.2,(seconds-t)/1.5);
    const bass=0.15*Math.sin(2*Math.PI*note*t)*(0.6+0.4*Math.exp(-beat*8));
    const pulse=0.16*Math.sin(2*Math.PI*(48*beat+35*(1-Math.exp(-beat*25))/25))*Math.exp(-beat*13);
    const step=t%0.25, tone=note*[2,3,4,3][Math.floor(t*4)%4];
    const arp=0.065*Math.sin(2*Math.PI*tone*step)*Math.exp(-step*17);
    const swell=0.035*Math.sin(2*Math.PI*note*2.005*t);
    data.writeInt16LE(Math.round(32767*Math.max(-1,Math.min(1,(bass+pulse+arp+swell)*env))),44+k*2);
  }
  await writeFile(join(work,'score.wav'),data);
}
await mkdir(work,{recursive:true}); await mkdir(join(root,'docs','trailer'),{recursive:true});
for (let i=0;i<scenes.length;i++) {
  await frame(scenes[i],i);
  const frames=120;
  run(['-framerate','24','-loop','1','-i',join(work,`scene-${i}.png`),
    '-framerate','24','-loop','1','-i',join(work,`type-${i}.png`),
    '-framerate','24','-loop','1','-i',join(work,`phones-${i}.png`),'-filter_complex_threads','1','-filter_complex',
    "scale=2560:1440,zoompan=z='1.015+0.00055*on':x='iw/2-iw/zoom/2':y='ih/2-ih/zoom/2':d=1:s=1280x720:fps=24,format=yuv420p[bg];"+
    "[1:v]format=rgba,fade=t=in:st=0.08:d=0.6:alpha=1[ty];"+
    "[2:v]format=rgba,fade=t=in:st=0.2:d=0.7:alpha=1[ph];"+
    "[bg][ty]overlay=x='-32*exp(-4*t)':y=0[bt];"+
    "[bt][ph]overlay=x='90*exp(-4*t)':y=0,fade=t=in:st=0:d=0.2,fade=t=out:st=4.75:d=0.25,format=yuv420p",
    '-frames:v',String(frames),'-c:v','libx264','-preset','veryfast','-crf','20','-threads','3',join(work,`clip-${i}.mp4`)]);
}
await writeFile(join(work,'clips.txt'),scenes.map((_,i)=>`file 'clip-${i}.mp4'`).join('\n'));
await score(40);
run(['-f','concat','-safe','0','-i','clips.txt','-i','score.wav',
  '-c:v','copy','-c:a','aac','-b:a','160k','-shortest','-movflags','+faststart',out]);
console.log(out);
