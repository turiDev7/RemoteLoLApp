import { createRequire } from 'node:module';
import { mkdir, writeFile } from 'node:fs/promises';
import { join, resolve, dirname } from 'node:path';
import { spawnSync } from 'node:child_process';
import { makeScore } from './trailer-score.mjs';

const require=createRequire(process.env.TRAILER_TOOLS
  ?join(process.env.TRAILER_TOOLS,'package.json'):import.meta.url);
const sharp=require('sharp');
const ffmpeg=join(dirname(require.resolve('@ffmpeg-installer/win32-x64/package.json')),'ffmpeg.exe');
const root=resolve(import.meta.dirname,'..');
const work=join(root,'work','demo-reel');
const footage=join(root,'docs','trailer','footage');
const out=join(root,'docs','trailer','RemoteQueue-Demo-Reel.mp4');
const cuts=[
  {d:5, file:'league-flow', at:1, tag:'REMOTEQUEUE', title:['Your lobby.','In your pocket.'], sub:'Android × Windows', c:'#61e2d6', layout:'phone'},
  {d:4, file:'valorant-flow', at:1.4, tag:'01 / CONNECT', title:['Link your PC.'], sub:'Pair on your local network with QR or PIN.', c:'#61e2d6', layout:'reverse'},
  {d:5, file:'league-flow', at:9, tag:'02 / LEAGUE OF LEGENDS', title:['Choose a mode.'], sub:'From Summoner’s Rift to ARAM and Arena.', c:'#e9bf70', layout:'focus', crop:[0,170,720,1020]},
  {d:4, file:'league-flow', at:18, tag:'LEAGUE OF LEGENDS', title:['Your lobby, live.'], sub:'Set positions and manage your team.', c:'#e9bf70', layout:'phone'},
  {d:4, file:'league-flow', at:23.5, tag:'LEAGUE OF LEGENDS', title:['Match found.'], sub:'See the countdown and accept a match.', c:'#e9bf70', layout:'reverse'},
  {d:4, file:'league-draft', at:22.5, tag:'03 / CHAMP SELECT', title:['Pick. Ban.'], sub:'Follow the draft as your team locks in.', c:'#e9bf70', layout:'phone'},
  {d:4, file:'league-draft', at:26.5, tag:'LEAGUE OF LEGENDS', title:['Choose a champion.'], sub:'Browse the roster and confirm your pick.', c:'#e9bf70', layout:'focus', crop:[0,500,720,1020]},
  {d:5, file:'league-runes', at:0.4, tag:'LEAGUE OF LEGENDS', title:['Tune your runes.'], sub:'Edit your rune page from Android.', c:'#e9bf70', layout:'focus', crop:[0,0,720,1020]},
  {d:5, file:'valorant-flow', at:12.3, tag:'04 / VALORANT', title:['Explore modes.'], sub:'Core, Warm Up, Arcade and Custom.', c:'#ff7084', layout:'focus', crop:[0,100,720,1020]},
  {d:4, file:'valorant-flow', at:20, tag:'VALORANT', title:['Enter the queue.'], sub:'Follow the search from your phone.', c:'#ff7084', layout:'reverse'},
  {d:4, file:'valorant-flow', at:32, tag:'05 / AGENT SELECT', title:['Choose your agent.'], sub:'Explore the roster by role.', c:'#ff7084', layout:'phone'},
  {d:4, file:'valorant-flow', at:36, tag:'VALORANT', title:['Lock your selection.'], sub:'Confirm your agent from Android.', c:'#ff7084', layout:'focus', crop:[0,580,720,1020]},
  {d:4, file:'valorant-flow', at:49, tag:'VALORANT', title:['Your collection.'], sub:'Browse the skin collection in the app.', c:'#ff7084', layout:'reverse'},
  {d:4, tag:'ANDROID × WINDOWS', title:['RemoteQueue'], sub:'App made by turigar', c:'#61e2d6', layout:'end'}
];
const svg=(body,w=1280,h=720)=>Buffer.from(`<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}">${body}</svg>`);
const escape=s=>s.replaceAll('&','&amp;').replaceAll('<','&lt;');
const path=(name,i)=>join(work,`${name}-${i}.png`);
function run(args) {
  const p=spawnSync(ffmpeg,['-hide_banner','-loglevel','error','-y',...args],{cwd:work,encoding:'utf8',maxBuffer:8e6});
  if(p.status!==0) throw new Error(p.stderr||String(p.error));
}
await mkdir(work,{recursive:true});
for(let i=0;i<cuts.length;i++){
  const s=cuts[i], end=s.layout==='end', reverse=s.layout==='reverse', focus=s.layout==='focus';
  const cx=end?640:reverse?270:950;
  const bg=svg(`<defs>
    <radialGradient id="glow" cx="${cx/12.8}%" cy="48%" r="66%">
      <stop stop-color="${s.c}" stop-opacity=".30"/><stop offset=".48" stop-color="#132534"/><stop offset="1" stop-color="#070d16"/>
    </radialGradient>
    <linearGradient id="line"><stop stop-color="${s.c}" stop-opacity=".02"/><stop offset=".5" stop-color="${s.c}" stop-opacity=".27"/><stop offset="1" stop-color="${s.c}" stop-opacity=".02"/></linearGradient>
    </defs><rect width="1280" height="720" fill="#070d16"/><rect width="1280" height="720" fill="url(#glow)"/>
    <g transform="translate(${cx} 360) rotate(-22)" fill="none" stroke="url(#line)">
      ${[230,300,380,470,565].map(r=>`<ellipse rx="${r}" ry="${r*.72}" stroke-width="1.5"/>`).join('')}
      <ellipse rx="420" ry="302" stroke-dasharray="2 13" stroke-width="2"/>
    </g>
    <path d="M0 662 H420 l40 -40 H690" stroke="${s.c}" stroke-opacity=".24" fill="none"/>
    <path d="M720 0 L1280 470 V510 L650 0Z" fill="${s.c}" opacity=".035"/>`);
  const x=end?640:reverse?620:64;
  const text=svg(`<g font-family="Segoe UI, Arial, sans-serif" text-anchor="${end?'middle':'start'}">
    ${end?`<path d="M640 178 l25 25 -25 25 -25 -25Z" fill="none" stroke="${s.c}" stroke-width="3"/><path d="M640 190 l13 13 -13 13 -13 -13Z" fill="${s.c}"/>`
      :`<path d="M${x+11} 136 l11 11 -11 11 -11 -11Z" fill="none" stroke="${s.c}" stroke-width="2"/><path d="M${x+11} 142 l5 5 -5 5 -5 -5Z" fill="${s.c}"/>`}
    <text x="${end?640:x+35}" y="${end?270:153}" fill="${s.c}" font-size="16" font-weight="600" letter-spacing="3">${escape(s.tag)}</text>
    ${s.title.map((t,n)=>`<text x="${x}" y="${end?365:300+n*72}" fill="#f3f6fa" font-size="${end?88:s.title.length>1?68:t.length>19?48:58}" font-weight="700">${escape(t)}</text>`).join('')}
    <text x="${x}" y="${end?428:s.title.length>1?452:374}" fill="${end?s.c:'#c4d2dc'}" font-size="${end?30:23}">${escape(s.sub)}</text>
    ${end?'':`<text x="${reverse?620:64}" y="686" font-size="13" letter-spacing="2.5" fill="#8da2b0">REMOTEQUEUE  /  DEMO FOOTAGE</text>
    <text x="1215" y="686" font-size="14" text-anchor="end" fill="${s.c}">${String(i+1).padStart(2,'0')} / ${cuts.length}</text>`}
    </g>`);
  await sharp(bg).resize(1920,1080).png().toFile(path('bg',i));
  await sharp(text).resize(1920,1080).png().toFile(path('text',i));
  let args=['-framerate','30','-loop','1','-i',path('bg',i)];
  let filter='[0:v]format=rgba[b];';
  if(!end){
    const sw=focus?600:432, sh=focus?850:960, pad=8;
    const rim=svg(`<defs><linearGradient id="r" x2="1" y2="1"><stop stop-color="#b9c9d4"/><stop offset=".28" stop-color="#334959"/><stop offset=".7" stop-color="#09111a"/><stop offset="1" stop-color="${s.c}"/></linearGradient></defs>
      <rect x="1" y="1" width="${sw+2*pad-2}" height="${sh+2*pad-2}" rx="${focus?18:32}" fill="url(#r)"/>
      <rect x="4" y="4" width="${sw+2*pad-8}" height="${sh+2*pad-8}" rx="${focus?15:28}" fill="#080d15"/>`,sw+2*pad,sh+2*pad);
    const mask=svg(`<rect width="${sw}" height="${sh}" rx="${focus?12:24}" fill="white"/>`,sw,sh);
    await sharp(rim).png().toFile(path('rim',i));
    await sharp(mask).flatten({background:'black'}).greyscale().png().toFile(path('mask',i));
    args.push('-ss',String(s.at),'-i',join(footage,s.file+'.mp4'),
      '-framerate','30','-loop','1','-i',path('rim',i),
      '-framerate','30','-loop','1','-i',path('mask',i));
    const crop=s.crop?`crop=${[s.crop[2],s.crop[3],s.crop[0],s.crop[1]].join(':')},`:'';
    const x=reverse?190:focus?1100:1230, y=focus?100:52;
    filter+=`[1:v]fps=30,${crop}scale=${sw}:${sh},setsar=1,format=rgb24[v];`+
      `[3:v]format=gray[m];[v][m]alphamerge[vm];[2:v]format=rgba[r];`+
      `[r][vm]overlay=8:8:format=auto[p];`+
      `[b][p]overlay=x='${x}+65*exp(-5*t)+4*sin(1.7*t)':y='${y}+12*exp(-5*t)':format=auto[scene];`;
  } else filter+='[b]null[scene];';
  const textIndex=end?1:4;
  args.push('-framerate','30','-loop','1','-i',path('text',i));
  filter+=`[${textIndex}:v]format=rgba,fade=t=in:st=0.1:d=0.4:alpha=1[t];`+
    "[scene][t]overlay=x='-22*exp(-7*t)':y=0:format=auto,format=yuv420p";
  if(end) filter+=',fade=t=out:st=3.65:d=0.35';
  args.push('-filter_complex_threads','1','-filter_complex',filter,'-frames:v',String(Math.round(s.d*30)),
    '-c:v','libx264','-preset','veryfast','-crf','20','-threads','4',join(work,`cut-${i}.mp4`));
  run(args);
}
await writeFile(join(work,'cuts.txt'),cuts.map((_,i)=>`file 'cut-${i}.mp4'`).join('\n'));
let t=0;
const times=cuts.map(s=>{const start=t;t+=s.d;return start;});
await makeScore(work,t,times);
run(['-f','concat','-safe','0','-i','cuts.txt','-i','score.wav','-c:v','copy','-c:a','aac','-b:a','192k',
  '-shortest','-movflags','+faststart',out]);
console.log(out);
