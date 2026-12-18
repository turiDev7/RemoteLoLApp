import { writeFile } from 'node:fs/promises';
import { join } from 'node:path';

// Original stereo synthesis, with impacts and swells aligned to the edit.
export async function makeScore(work, seconds, cuts) {
  const rate=48000, samples=Math.round(rate*seconds), channels=2;
  const wav=Buffer.alloc(44+samples*channels*2);
  wav.write('RIFF',0); wav.writeUInt32LE(wav.length-8,4); wav.write('WAVEfmt ',8);
  wav.writeUInt32LE(16,16); wav.writeUInt16LE(1,20); wav.writeUInt16LE(channels,22);
  wav.writeUInt32LE(rate,24); wav.writeUInt32LE(rate*4,28); wav.writeUInt16LE(4,32);
  wav.writeUInt16LE(16,34); wav.write('data',36); wav.writeUInt32LE(samples*4,40);
  const chords=[[110,164.81,220,261.63],[87.31,130.81,174.61,220],[98,146.83,196,246.94],[82.41,123.47,164.81,196]];
  const tau=Math.PI*2;
  let seed=87321, lowNoise=0;
  for (let k=0;k<samples;k++) {
    const t=k/rate, beat=t%0.5, eighth=t%0.25, bar=Math.floor(t/2);
    const chord=chords[bar%4], root=chord[0];
    seed=(Math.imul(seed,1664525)+1013904223)>>>0;
    const noise=seed/2147483648-1;
    lowNoise=.92*lowNoise+.08*noise;
    const kick=.31*Math.sin(tau*(48*beat+2.6*(1-Math.exp(-beat*34))))*Math.exp(-beat*11);
    const sn=t%1, snare=.16*(noise-lowNoise)*Math.exp(-sn*19)*(Math.floor(t)%2===1?1:0);
    const hat=.055*(noise-lowNoise)*Math.exp(-eighth*68);
    const bass=.14*Math.sin(tau*root*t)*(.65+.35*Math.exp(-beat*8));
    const step=Math.floor(t*4)%8, arpNote=chord[[1,2,3,2,1,3,2,1][step]]*2;
    const pluck=.075*Math.sin(tau*arpNote*eighth)*Math.exp(-eighth*13);
    const padL=.023*(Math.sin(tau*chord[2]*t)+Math.sin(tau*chord[3]*1.001*t));
    const padR=.023*(Math.sin(tau*chord[2]*1.001*t)+Math.sin(tau*chord[3]*t));
    let impact=0, sweep=0;
    for (const cut of cuts) {
      const dt=t-cut;
      if (dt>=0 && dt<.8) impact+=.19*Math.sin(tau*54*dt)*Math.exp(-dt*7)+.07*noise*Math.exp(-dt*23);
      if (dt<0 && dt>-.45) sweep+=.08*(noise-lowNoise)*Math.pow(1+dt/.45,2);
    }
    const fade=Math.max(0,Math.min(1,t/.12,(seconds-t)/.55));
    const common=kick+snare+hat+bass+pluck+impact+sweep;
    for (let c=0;c<2;c++) {
      const sample=Math.tanh((common+(c?padR:padL))*1.15)*fade*.9;
      wav.writeInt16LE(Math.round(sample*32767),44+k*4+c*2);
    }
  }
  await writeFile(join(work,'score.wav'),wav);
}
