import { join } from 'node:path';
import { writeFile } from 'node:fs/promises';

// Coordinates use a 1280 × 720 design grid, rendered at 1920 × 1080.
export async function renderMotion({ sharp, run, work, shots, out, score }) {
  const cuts = [
    { d: 2.5, kind:'hero', title:['Your lobby.','In your pocket.'], label:'REMOTEQUEUE', sub:'Android × Windows', shot:'league-lobby', alt:'valorant-lobby', c:'#56e5dc' },
    { d: 2, kind:'pair', title:['Pair in seconds.'], label:'01 / CONNECTION', sub:'Local network · QR or PIN', shot:'start', c:'#56e5dc' },
    { d: 2.5, kind:'league', title:['League of Legends'], label:'02 / LEAGUE', sub:'Lobby to Champ Select', shot:'league-draft-sequential', alt:'league-lobby', c:'#e9bf70' },
    { d: 3.5, kind:'modes', title:['League game modes'], label:'LEAGUE OF LEGENDS', sub:'Swiftplay · Draft Pick · Ranked', shot:'league-modes', c:'#e9bf70' },
    { d: 2, kind:'macro', title:['Champ Select'], label:'PICKS / BANS / TEAM', sub:'', shot:'league-draft-sequential', c:'#e9bf70' },
    { d: 2, kind:'reverse', title:['Your rune page.'], label:'LEAGUE OF LEGENDS', sub:'Configure on Android', shot:'league-rune-editor', c:'#e9bf70' },
    { d: 2.5, kind:'league', title:['VALORANT'], label:'03 / VALORANT', sub:'Enter Agent Select', shot:'valorant-select', alt:'valorant-lobby', c:'#ff657b' },
    { d: 3.5, kind:'modes', title:['VALORANT modes'], label:'VALORANT', sub:'Core · Warm Up · Arcade · Custom', shot:'valorant-modes', c:'#ff657b' },
    { d: 2, kind:'macro', title:['Agent Select'], label:'YOUR TEAM / YOUR AGENT', sub:'', shot:'valorant-select', c:'#ff657b' },
    { d: 2, kind:'reverse', title:['Your collection.'], label:'VALORANT', sub:'Explore available cosmetics', shot:'valorant-collection', c:'#ff657b' },
    { d: 3, kind:'end', title:['RemoteQueue'], label:'ANDROID × WINDOWS', sub:'App made by turigar', c:'#56e5dc' }
  ];
  const esc = s => s.replaceAll('&','&amp;').replaceAll('<','&lt;');
  const svg = (body,w=1280,h=720) => Buffer.from(`<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}">${body}</svg>`);
  const shotPath = name => join(shots,`v084-en-${name}.png`);
  const file = (name,i) => join(work,`pro-${name}-${i}.png`);
  const mark = (x,y,size,c) => `<g transform="translate(${x} ${y}) scale(${size/48})" fill="none" stroke="${c}" stroke-width="2.5">
    <path d="M24 2 46 24 24 46 2 24Z"/><path d="M24 12 36 24 24 36 12 24Z" fill="${c}" fill-opacity=".85" stroke="none"/>
    <path d="M0 24h8 M40 24h8"/></g>`;
  async function phone(name,height,angle,c) {
    const w=Math.round(height*1080/2400), pad=12;
    const screen=await sharp(shotPath(name)).resize(w,height,{fit:'fill'}).png().toBuffer();
    const mask=svg(`<rect width="${w}" height="${height}" rx="25" fill="white"/>`,w,height);
    const rounded=await sharp(screen).ensureAlpha().composite([{input:mask,blend:'dest-in'}]).png().toBuffer();
    const rim=svg(`<defs><linearGradient id="r" x2="1" y2="1"><stop stop-color="#b2c5d2"/><stop offset=".25" stop-color="#334959"/><stop offset=".7" stop-color="#07111c"/><stop offset="1" stop-color="${c}"/></linearGradient></defs>
      <rect x="1" y="1" width="${w+pad-2}" height="${height+pad-2}" rx="31" fill="url(#r)"/>
      <rect x="4" y="4" width="${w+pad-8}" height="${height+pad-8}" rx="28" fill="#080d15"/>`,w+pad,height+pad);
    const body=await sharp(rim).composite([{input:rounded,left:6,top:6}]).png().toBuffer();
    const rotated=await sharp(body).rotate(angle,{background:{r:0,g:0,b:0,alpha:0}}).png().toBuffer();
    // Include soft shadows in the moving asset.
    const m=await sharp(rotated).metadata(), margin=42;
    const shadow=await sharp(rotated).extractChannel('alpha').blur(18).linear(.65,0).png().toBuffer();
    const dark=await sharp({create:{width:m.width,height:m.height,channels:3,background:'#00040a'}})
      .joinChannel(shadow).png().toBuffer();
    return sharp({create:{width:m.width+margin*2,height:m.height+margin*2,channels:4,background:{r:0,g:0,b:0,alpha:0}}})
      .composite([{input:dark,left:margin,top:margin+14},{input:rotated,left:margin,top:margin}]).png().toBuffer();
  }
  for (let i=0;i<cuts.length;i++) {
    const s=cuts[i], end=s.kind==='end', reverse=s.kind==='reverse', macro=s.kind==='macro', modes=s.kind==='modes';
    const warm=s.c==='#e9bf70', red=s.c==='#ff657b';
    const dark=red?'#180f1c':warm?'#151420':'#08131e';
    const bg=svg(`<defs>
      <radialGradient id="a" cx="${reverse?'23%':end?'50%':'75%'}" cy="48%" r="67%">
        <stop stop-color="${s.c}" stop-opacity=".37"/><stop offset=".48" stop-color="${dark}"/><stop offset="1" stop-color="#060b13"/>
      </radialGradient>
      <linearGradient id="beam" x1="0" x2="1" y1="0" y2="1"><stop stop-color="${s.c}" stop-opacity="0"/>
        <stop offset=".5" stop-color="${s.c}" stop-opacity=".12"/><stop offset="1" stop-color="${s.c}" stop-opacity="0"/></linearGradient>
      </defs><rect width="1280" height="720" fill="#060b13"/><rect width="1280" height="720" fill="url(#a)"/>
      <g transform="translate(${reverse?280:end?640:955} 360) rotate(-24)" fill="none" stroke="${s.c}">
      ${[240,300,370,450,535].map((r,n)=>`<ellipse rx="${r}" ry="${r*.73}" opacity="${.19-n*.025}" stroke-width="${n===1?2:1}"/>`).join('')}
      <ellipse rx="407" ry="298" stroke-dasharray="2 12" opacity=".22"/></g>
      <path d="M550 0 H810 L1280 470 V650Z" fill="url(#beam)" opacity=".7"/>
      <path d="M0 660 H430 l52 -52 H650" fill="none" stroke="${s.c}" opacity=".28"/>
      `);
    const x=reverse?670:68, anchor=end?'middle':'start';
    const text=svg(`<g font-family="Segoe UI, Arial, sans-serif" text-anchor="${anchor}">
      ${end?mark(612,178,56,s.c):mark(x,132,27,s.c)}
      <text x="${end?640:x+39}" y="${end?280:153}" font-size="16" font-weight="600" letter-spacing="3.5" fill="${s.c}">${esc(s.label)}</text>
      ${s.title.map((t,n)=>`<text x="${end?640:x}" y="${end?380:300+n*77}" font-size="${end?90:macro?56:s.title.length>1?70: s.title[0].length>15?49:62}" font-weight="700" fill="#f3f6fa">${esc(t)}</text>`).join('')}
      <text x="${end?640:x}" y="${end?438:s.title.length>1?445:374}" font-size="${end?30:25}" fill="${end?s.c:'#c4d2dc'}">${esc(s.sub)}</text>
      </g>`);
    if (macro) {
      const meta=await sharp(shotPath(s.shot)).metadata();
      const crop=await sharp(shotPath(s.shot)).extract({
        left:0,top:Math.round(meta.height*.19),width:meta.width,height:Math.round(meta.width*9/16)
      }).resize(1920,1080,{fit:'cover'}).png().toBuffer();
      const shade=svg(`<defs><linearGradient id="shade">
        <stop stop-color="#060b13" stop-opacity=".98"/><stop offset=".34" stop-color="#060b13" stop-opacity=".9"/>
        <stop offset=".65" stop-color="#060b13" stop-opacity=".12"/><stop offset="1" stop-color="#060b13" stop-opacity=".08"/>
        </linearGradient></defs><rect width="1280" height="720" fill="url(#shade)"/>
        <path d="M66 415 h90" stroke="${s.c}" stroke-width="2"/>`,1280,720);
      const overlay=await sharp(shade).resize(1920,1080).png().toBuffer();
      await sharp(crop).composite([{input:overlay}]).png().toFile(file('bg',i));
    } else await sharp(bg).resize(1920,1080).png().toFile(file('bg',i));
    await sharp(text).resize(1920,1080).png().toFile(file('text',i));
    const assets=[];
    if (modes) {
      const meta=await sharp(shotPath(s.shot)).metadata();
      const league=s.shot==='league-modes';
      const crop=await sharp(shotPath(s.shot)).extract({
        left:42, top:league?270:180, width:meta.width-84, height:league?1180:2040
      }).resize({height:880}).png().toBuffer();
      const m=await sharp(crop).metadata(), pad=6;
      const rim=svg(`<rect width="${m.width+pad*2}" height="${m.height+pad*2}" rx="15" fill="${s.c}"/>`,m.width+pad*2,m.height+pad*2);
      const panel=await sharp(rim).composite([{input:crop,left:pad,top:pad}]).png().toBuffer();
      await sharp(panel).png().toFile(file('modes',i));
      assets.push({path:file('modes',i),x:league?1110:1180,y:95});
    } else if (!end && !macro) {
      const primary=await phone(s.shot,900,reverse?4:-4,s.c);
      await sharp(primary).png().toFile(file('phone',i));
      assets.push({path:file('phone',i),x:reverse?70:1070,y:52});
      if (s.alt) {
        const secondary=await phone(s.alt,680,8,s.c);
        await sharp(secondary).png().toFile(file('second',i));
        assets.push({path:file('second',i),x:1515,y:235});
      }
    }
    const args=['-framerate','30','-loop','1','-i',file('bg',i)];
    for (const a of assets) args.push('-framerate','30','-loop','1','-i',a.path);
    args.push('-framerate','30','-loop','1','-i',file('text',i));
    let filters=macro
      ? `[0:v]scale=2020:1136,crop=1920:1080:x='100*t/${s.d}':y=28,format=rgba[b0];`
      : '[0:v]format=rgba[b0];';
    assets.forEach((a,n)=>{
      const idx=n+1, delay=n*.12;
      // Smooth easing brings each product layer into position independently.
      const progress=`min(1,max(0,(t-${delay})/0.55))`;
      const ease=`(1-pow(1-${progress},3))`;
      filters+=`[${idx}:v]format=rgba,fade=t=in:st=${delay}:d=0.25:alpha=1[p${idx}];`;
      filters+=`[b${n}][p${idx}]overlay=x='${a.x}+(${reverse?-90:90})*(1-${ease})+5*sin(2*t)':y='${a.y}+14*(1-${ease})+3*sin(2*t)':format=auto[b${idx}];`;
    });
    const ti=assets.length+1;
    filters+=`[${ti}:v]format=rgba,fade=t=in:st=0.12:d=0.35:alpha=1[t];[b${assets.length}][t]overlay=x='-24*exp(-8*t)':y=0:format=auto,format=yuv420p`;
    if (end) filters+=',fade=t=out:st=2.7:d=0.3';
    args.push('-filter_complex_threads','1','-filter_complex',filters,'-frames:v',String(Math.round(s.d*30)),
      '-c:v','libx264','-preset','veryfast','-crf','20','-threads','4',join(work,`pro-${i}.mp4`));
    run(args);
  }
  await writeFile(join(work,'pro-list.txt'),cuts.map((_,i)=>`file 'pro-${i}.mp4'`).join('\n'));
  const duration=cuts.reduce((n,s)=>n+s.d,0);
  let time=0;
  const cutTimes=cuts.map(s=>{ const start=time; time+=s.d; return start; });
  await score(duration,cutTimes);
  run(['-f','concat','-safe','0','-i','pro-list.txt','-i','score.wav','-c:v','copy','-c:a','aac','-b:a','192k','-shortest','-movflags','+faststart',out]);
}
