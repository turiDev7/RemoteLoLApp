import { join } from 'node:path';

// Each cut is timed in seconds. Detail shots move through the real screenshots.
export async function renderMotion({ sharp, run, work, shots, out, score }) {
  const cuts = [
    { d: 3, title: 'Your lobby.', line: 'In your pocket.', shot: 'league-lobby', alt: 'valorant-lobby', c: '#5ce4de', mode: 'hero' },
    { d: 2, title: 'Connect', line: 'QR / PIN', shot: 'start', c: '#5ce4de', mode: 'detail' },
    { d: 3, title: 'Link to your PC.', line: 'Pair over your local network.', shot: 'start', c: '#5ce4de', mode: 'hero' },
    { d: 3, title: 'League of Legends', line: 'From lobby to Champ Select.', shot: 'league-lobby', alt: 'league-draft-sequential', c: '#eac477', mode: 'hero' },
    { d: 2, title: 'Champ Select', line: 'Picks / Bans / Team', shot: 'league-draft-sequential', c: '#eac477', mode: 'detail' },
    { d: 2.5, title: 'Your runes.', line: 'Configure your page.', shot: 'league-rune-editor', c: '#eac477', mode: 'hero' },
    { d: 3, title: 'VALORANT', line: 'Enter Agent Select.', shot: 'valorant-select', alt: 'valorant-lobby', c: '#ff647b', mode: 'hero' },
    { d: 2, title: 'Agent Select', line: 'Your team / Your agent', shot: 'valorant-select', c: '#ff647b', mode: 'detail' },
    { d: 2.5, title: 'Your collection.', line: 'Explore available cosmetics.', shot: 'valorant-collection', c: '#ff647b', mode: 'hero' },
    { d: 3, title: 'RemoteQueue', line: 'Android + Windows', shot: 'league-draft-sequential', alt: 'valorant-select', c: '#5ce4de', mode: 'hero' },
    { d: 4, title: 'RemoteQueue', line: 'App made by turigar', c: '#5ce4de', mode: 'credit' }
  ];
  const escape = s => s.replaceAll('&','&amp;').replaceAll('<','&lt;');
  const svg = (body, w=1280, h=720) => Buffer.from(`<svg width="${w}" height="${h}" xmlns="http://www.w3.org/2000/svg">${body}</svg>`);
  const transparent = () => sharp({create:{width:1280,height:720,channels:4,background:{r:0,g:0,b:0,alpha:0}}});
  const imagePath = name => join(shots, `v084-en-${name}.png`);
  async function phone(name, height, angle, color) {
    const width = Math.round(height * 1080/2400);
    const shot = await sharp(imagePath(name)).resize(width,height,{fit:'fill'}).png().toBuffer();
    const mask = svg(`<rect width="${width}" height="${height}" rx="18" fill="white"/>`,width,height);
    const rounded = await sharp(shot).ensureAlpha().composite([{input:mask,blend:'dest-in'}]).png().toBuffer();
    const rim = svg(`<rect x="1" y="1" width="${width+10}" height="${height+10}" rx="23" fill="#08111c" stroke="${color}" stroke-width="2"/>`,width+12,height+12);
    const card = await sharp(rim).composite([{input:rounded,left:6,top:6}]).png().toBuffer();
    return sharp(card).rotate(angle,{background:{r:0,g:0,b:0,alpha:0}}).png().toBuffer();
  }
  for (let i=0;i<cuts.length;i++) {
    const s=cuts[i], detail=s.mode==='detail', credit=s.mode==='credit';
    const lines = Array.from({length:24},(_,n)=>{
      const x=(n*173+i*67)%1450-80, y=(n*97+i*43)%720;
      return `<path d="M${x} ${y} l${15+n%5*9} -${8+n%4*4}" opacity="${.12+n%4*.06}"/>`;
    }).join('');
    const bg = svg(`<defs>
      <radialGradient id="light" cx="${credit?'50%':'75%'}" cy="48%" r="70%"><stop stop-color="${s.c}" stop-opacity=".4"/><stop offset=".5" stop-color="#142637"/><stop offset="1" stop-color="#070d18"/></radialGradient>
      <linearGradient id="edge"><stop stop-color="#070d18"/><stop offset=".55" stop-color="#070d18" stop-opacity=".12"/><stop offset="1" stop-color="#070d18" stop-opacity=".4"/></linearGradient>
      </defs><rect width="1280" height="720" fill="#080e18"/><rect width="1280" height="720" fill="url(#light)"/>
      <g fill="none" stroke="${s.c}"><g stroke-width="2">${lines}</g>
      <g opacity=".17" stroke-width="1.5" transform="rotate(-16 920 360)">
      <ellipse cx="920" cy="360" rx="340" ry="265"/><ellipse cx="920" cy="360" rx="395" ry="300"/>
      <ellipse cx="920" cy="360" rx="450" ry="335" stroke-dasharray="4 14"/></g></g>
      <rect width="1280" height="720" fill="url(#edge)"/> `);
    const layers=[];
    let backdrop=await sharp(bg).png().toBuffer();
    if (detail) {
      const blur = await sharp(imagePath(s.shot)).resize(1280,720,{fit:'cover',position:'centre'}).blur(28).modulate({brightness:.45}).png().toBuffer();
      backdrop=await sharp(backdrop).composite([{input:blur,blend:'screen'}]).png().toBuffer();
      const meta=await sharp(imagePath(s.shot)).metadata();
      const crop=await sharp(imagePath(s.shot)).extract({left:35,top:Math.round(meta.height*.13),width:meta.width-70,height:Math.round(meta.height*.42)}).resize(800,510,{fit:'cover'}).png().toBuffer();
      layers.push({input:crop,left:445,top:92});
      layers.push({input:svg(`<rect x="444" y="91" width="802" height="512" fill="none" stroke="${s.c}" stroke-width="2"/>`),left:0,top:0});
      layers.push({input:svg('<rect width="410" height="720" fill="#0b1521" fill-opacity=".92"/>'),left:0,top:0});
    } else if (!credit) {
      if (s.alt) {
        const second=await phone(s.alt,440,9,s.c);
        const m=await sharp(second).metadata();
        layers.push({input:second,left:Math.min(1270-m.width,1000),top:175});
      }
      const primary=await phone(s.shot,570,-5,s.c);
      layers.push({input:primary,left:s.alt?730:850,top:55});
    }
    const base=await sharp(backdrop).composite(layers).png().toBuffer();
    const x=credit?640:detail?42:66, anchor=credit?'middle':'start';
    const size=credit?82:detail?42:s.title.length>15?49:66;
    const lineSize=credit?32:detail?20:27;
    const type=svg(`<g font-family="Segoe UI, Arial, sans-serif" text-anchor="${anchor}">
      <text x="${x}" y="${credit?260:220}" font-size="16" font-weight="600" letter-spacing="3" fill="${s.c}">${credit?'CREDITS':'REMOTEQUEUE'}</text>
      <path d="M${credit?600:x} ${credit?278:240} h80" stroke="${s.c}" stroke-width="3"/>
      <text x="${x}" y="${credit?365:detail?310:325}" font-size="${size}" font-weight="700" fill="#f3f6fa">${escape(s.title)}</text>
      <text x="${x}" y="${credit?424:detail?355:382}" font-size="${lineSize}" fill="${s.c}">${escape(s.line)}</text>
      </g>`);
    const motes = svg(`<defs><linearGradient id="streak"><stop stop-color="${s.c}" stop-opacity="0"/>
      <stop offset=".8" stop-color="${s.c}" stop-opacity=".48"/><stop offset="1" stop-color="#fff" stop-opacity=".55"/>
      </linearGradient></defs>` + Array.from({length:34},(_,n)=>{
      const x=520+(n*137+i*71)%1080, y=(n*89+i*53)%800, len=8+n%5*7;
      return `<path d="M${x} ${y} l${len} -${len*.36}" stroke="url(#streak)" stroke-width="${n%3===0?2:1}"/>`;
    }).join(''),1600,800);
    await sharp(base).png().toFile(join(work,`motion-bg-${i}.png`));
    await transparent().composite([{input:type}]).png().toFile(join(work,`motion-type-${i}.png`));
    await sharp(motes).png().toFile(join(work,`motion-motes-${i}.png`));
    const frames=Math.round(s.d*24);
    const reverse=detail || i%3===2;
    const zoom=reverse?`1.11-0.09*on/${frames}`:`1.015+0.10*on/${frames}`;
    // The camera moves through each cut while titles arrive independently.
    run(['-framerate','24','-loop','1','-i',join(work,`motion-bg-${i}.png`),
      '-framerate','24','-loop','1','-i',join(work,`motion-type-${i}.png`),
      '-framerate','24','-loop','1','-i',join(work,`motion-motes-${i}.png`),
      '-filter_complex_threads','1','-filter_complex',
      `[0:v]scale=2560:1440,zoompan=z='${zoom}':x='iw/2-iw/zoom/2':y='ih/2-ih/zoom/2':d=1:s=1280x720:fps=24,format=yuv420p[b];`+
      "[1:v]format=rgba,fade=t=in:st=0.08:d=0.35:alpha=1[t];"+
      "[b][2:v]overlay=x='-80-48*t':y='-40+6*sin(2*t)'[lit];"+
      "[lit][t]overlay=x='-38*exp(-7*t)':y=0,format=yuv420p"+
      (i===0?',fade=t=in:st=0:d=0.2':'')+
      (credit?`,fade=t=out:st=${s.d-.4}:d=0.4`:''),
      '-frames:v',String(frames),'-c:v','libx264','-preset','veryfast','-crf','19','-threads','3',join(work,`motion-${i}.mp4`)]);
  }
  await import('node:fs/promises').then(fs=>fs.writeFile(join(work,'motion.txt'),cuts.map((_,i)=>`file 'motion-${i}.mp4'`).join('\n')));
  const duration=cuts.reduce((n,s)=>n+s.d,0);
  await score(duration);
  run(['-f','concat','-safe','0','-i','motion.txt','-i','score.wav','-c:v','copy','-c:a','aac','-b:a','192k','-shortest','-movflags','+faststart',out]);
}
