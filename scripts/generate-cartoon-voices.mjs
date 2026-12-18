import { createRequire } from 'node:module';
import { mkdir, copyFile, access } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { dialogue } from './cartoon-dialogue.mjs';

const require=createRequire(process.env.TRAILER_TOOLS
  ?join(process.env.TRAILER_TOOLS,'package.json'):import.meta.url);
const {MsEdgeTTS,OUTPUT_FORMAT}=require('msedge-tts');
const target=resolve('docs/trailer/cartoon-voices');
const temp=resolve('work/cartoon/tts');
await mkdir(target,{recursive:true}); await mkdir(temp,{recursive:true});
for(let i=0;i<dialogue.length;i++){
  const dest=join(target,`line-${i}.mp3`);
  const line=dialogue[i];
  if(!(process.argv.includes('--refresh-sam')&&line.who==='Sam')) {
    try { await access(dest); continue; } catch {}
  }
  const voice=line.who==='Alex'?'en-US-GuyNeural':'en-US-ChristopherNeural';
  for(let attempt=0;;attempt++){
    try {
      const tts=new MsEdgeTTS({connectionTimeoutMs:15000,synthesisTimeoutMs:30000});
      await tts.setMetadata(voice,OUTPUT_FORMAT.AUDIO_24KHZ_48KBITRATE_MONO_MP3);
      const result=await tts.toFile(temp,line.text,{rate:line.who==='Alex'?1.06:0.98,
        pitch:line.who==='Alex'?'+12Hz':'-8Hz'});
      await copyFile(result.audioFilePath,dest);
      break;
    } catch(error) {
      if(attempt>=4) throw error;
      await new Promise(resolve=>setTimeout(resolve,1500));
    }
  }
  console.log(`Voice ${i+1}/${dialogue.length}`);
}
process.exit(0);
