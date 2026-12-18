const ink='#182039', skin='#ffc38f', shade='#e99a70';
const esc=s=>s.replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('"','&quot;');
const path=(d,fill,stroke=ink,w=5)=>`<path d="${d}" fill="${fill}" stroke="${stroke}" stroke-width="${w}" stroke-linejoin="round" stroke-linecap="round"/>`;
const ellipse=(x,y,rx,ry,fill,stroke='none',w=3)=>`<ellipse cx="${x}" cy="${y}" rx="${rx}" ry="${ry}" fill="${fill}" stroke="${stroke}" stroke-width="${w}"/>`;
const rect=(x,y,w,h,r,fill,stroke='none',sw=3)=>`<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${fill}" stroke="${stroke}" stroke-width="${sw}"/>`;
const line=(d,c=ink,w=4)=>path(d,'none',c,w);
const text=(x,y,s,size=24,c='#fff3d4',weight=700,anchor='start')=>`<text x="${x}" y="${y}" fill="${c}" font-family="Segoe UI, Arial, sans-serif" font-size="${size}" font-weight="${weight}" text-anchor="${anchor}">${esc(s)}</text>`;
const glow=(x,y,r,c)=>ellipse(x,y,r,r,c);

function actor(x,y,scale,who,talking,phase,pose='rest') {
  const alex=who==='Alex', hair=alex?'#283253':'#bd553f', light=alex?'#47547c':'#f18a56';
  const hoodie=alex?'#3984bf':'#63a992', dark=alex?'#235486':'#397966';
  const blink=(phase%4.7)>4.47, mouth=talking?Math.floor(phase*13)%4:0;
  const tilt=(pose==='shock'?-5:pose==='cook'?3:1.6)*Math.sin(phase*3.1);
  let a='';
  a+=path('M42 295 Q8 306 4 383 L0 465 L274 465 L269 365 Q265 312 226 292 L183 277 L81 278Z',hoodie);
  a+=path('M42 295 Q12 314 5 381 L0 465 L45 465 L60 357Z',dark,'none',0);
  a+=path('M76 288 Q118 323 193 286 L214 300 Q160 358 61 311Z',dark);
  a+=path('M102 261 L102 292 Q136 318 169 288 L165 255Z',shade);
  if(alex) {
    a+=line('M88 313 L95 370 M178 311 L170 365','#d3e8ec',4);
    a+=ellipse(96,372,5,7,'#d3e8ec')+ellipse(169,368,5,7,'#d3e8ec');
    a+=path('M73 411 Q131 395 191 411 L196 440 L67 440Z',dark,'none',0);
  } else a+=line('M135 320 L135 462',dark,6);
  if(pose==='gesture') {
    a+=`<g transform="rotate(${Math.sin(phase*3)*6} 222 327)">`;
    a+=path('M219 310 Q255 313 273 350 L292 319 L318 331 L292 387 Q279 402 260 386 L221 361Z',hoodie);
    a+=path('M291 322 L294 293 Q295 282 303 284 L307 302 L315 279 Q320 271 326 278 L321 301 L335 288 Q346 282 349 291 L329 321 L316 334Z',skin,ink,4);
    a+='</g>';
  } else if(pose==='cook') {
    a+=path('M225 309 Q260 317 267 350 L305 380 L286 405 Q247 389 221 370 L206 340Z',hoodie);
    a+=path('M291 377 Q302 369 314 374 L342 384 Q352 389 345 398 L315 400 L298 408 L284 400Z',skin);
  } else {
    a+=path('M226 312 Q265 325 270 372 L283 439 L245 447 L219 375',hoodie);
    a+=path('M246 435 Q260 427 279 434 L296 449 Q298 459 286 461 L252 456Z',skin);
  }
  a+=path('M40 315 Q11 337 13 383 L26 438 L62 435 L60 367',hoodie);
  a+=path('M27 432 Q42 424 60 431 L78 445 Q81 455 69 459 L36 453Z',skin);
  a+=`<g transform="rotate(${tilt} 136 277)">`;
  a+=path('M29 123 Q14 113 12 135 Q9 157 28 174 L42 176 L45 135Z',skin);
  a+=path('M235 125 Q256 115 260 139 Q260 165 237 178 L223 168Z',skin);
  a+=path('M31 94 Q44 43 122 39 Q210 32 236 103 L236 172 Q231 228 179 267 Q156 285 132 285 Q99 284 66 255 Q31 222 29 164Z',skin);
  a+=path('M32 154 Q36 226 93 258 Q115 273 140 279 Q104 278 75 252 Q37 217 31 182Z',shade,'none',0);
  a+=path('M223 144 Q235 200 197 243 Q224 215 235 177 L236 137Z','#ffdaa5','none',0);
  const ey=blink?3:25;
  for(const [ex,flip] of [[74,1],[176,-1]]) {
    a+=`<g transform="translate(${ex} 153) scale(${flip} 1)">`;
    a+=path(`M-28 0 Q-8 -${ey+11} 20 -${ey*.65} Q35 -5 26 ${ey*.55} Q0 ${ey+14} -28 0Z`,'#fff5dc',ink,4);
    if(!blink) {
      a+=ellipse(5,0,14,22,alex?'#4099af':'#87944d',ink,3);
      a+=ellipse(6,1,7,15,'#20223b')+ellipse(0,-10,5,7,'#fff9e6')+ellipse(12,9,3,4,'#c6f4ea');
    }
    a+='</g>';
  }
  const brow=talking&&alex?-8:0;
  a+=line(`M44 ${119+brow} Q66 ${108+brow} 92 119`,hair,8);
  a+=line(`M155 118 Q177 ${107+brow} 202 ${119+brow}`,hair,8);
  a+=path('M126 156 Q121 177 115 184 Q126 191 139 182','none',shade,4);
  a+=ellipse(58,192,14,5,'#ee987e')+ellipse(199,192,14,5,'#ee987e');
  if(mouth===1||mouth===3) {
    a+=path('M100 217 Q131 205 163 215 Q155 246 132 247 Q111 245 100 217Z','#59283b',ink,3);
    a+=path('M105 216 Q132 211 157 215 L151 222 Q128 227 110 223Z','#fff2dc','none',0);
    a+=path('M119 240 Q132 230 146 240 Q133 249 119 240Z','#e87979','none',0);
  } else if(mouth===2) a+=ellipse(132,226,11,15,'#632e3c',ink,3);
  else a+=line(alex?'M105 221 Q131 232 157 218':'M107 219 Q134 226 157 217',ink,4);
  if(alex) {
    a+=path('M24 147 Q7 124 16 84 L2 67 L39 61 L27 34 L65 40 Q81 9 111 19 L133 2 L156 21 Q194 12 212 36 L246 34 L237 57 Q260 69 252 99 L236 151 L220 132 L215 88 Q192 108 166 112 L173 78 Q142 106 108 110 L121 78 Q81 105 53 102 L40 151Z',hair);
    a+=path('M40 64 Q76 40 112 39 L91 52 Q132 32 157 34 L123 50 Q183 34 214 55 Q176 47 142 62 Q104 60 74 75Z',light,'none',0);
    a+=line('M50 86 Q77 68 105 62 M134 64 Q160 53 183 56 M211 70 Q228 89 230 109',light,4);
    a+=path('M16 137 Q5 88 34 60 Q84 16 145 22 Q218 20 244 83 L247 132','none','#171d34',12);
    a+=rect(10,130,24,51,10,'#52668d',ink,4)+rect(231,130,24,51,10,'#52668d',ink,4);
    a+=line('M21 172 Q28 193 55 194',ink,5)+ellipse(58,194,8,5,'#36456a',ink,2);
  } else {
    a+=path('M22 150 Q5 117 21 79 Q36 39 87 30 Q108 1 152 22 Q197 8 226 44 Q255 63 248 116 L236 151 L222 130 L216 84 Q182 106 149 103 L158 73 Q118 100 73 97 L53 129 L42 157Z',hair);
    a+=path('M30 79 Q68 31 113 39 Q148 16 186 35 Q143 34 112 57 Q79 48 30 88Z',light,'none',0);
    a+=line('M166 48 Q203 44 227 70 M63 83 Q94 65 124 61',light,4);
    a+=`<g fill="none" stroke="#48334c" stroke-width="6"><rect x="37" y="130" width="69" height="48" rx="14"/><rect x="153" y="130" width="69" height="48" rx="14"/><path d="M106 145 Q130 137 153 145 M23 139 L37 143 M222 143 L239 137"/></g>`;
    a+=ellipse(234,177,6,9,'#f5c46b',ink,2);
  }
  a+='</g>';
  return `<g transform="translate(${x} ${y}) scale(${scale})">${a}</g>`;
}

function room(kitchen,t) {
  let s=rect(0,0,1280,720,0,kitchen?'url(#kWall)':'url(#wall)');
  if(!kitchen) {
    s+=rect(52,36,340,235,18,'#39456b',ink,7)+rect(64,48,316,210,8,'url(#sky)',ink,3);
    for(let i=0;i<11;i++) {
      const h=35+(i*37)%95,x=65+i*29;
      s+=rect(x,256-h,25,h,2,'#303a61');
      for(let j=0;j<3;j++) s+=rect(x+5,266-h+j*15,4,7,1,'#eeb784');
    }
    s+=line('M220 49 L220 257 M65 157 L378 157','#3b4465',7);
    s+=rect(921,44,260,145,8,'#765c78',ink,6)+rect(933,56,236,121,3,'#e6a47f');
    s+=path('M942 157 L1015 86 L1060 131 L1100 92 L1160 157Z','#756389','none',0);
    s+=rect(451,45,158,186,8,'#495071',ink,5)+rect(463,57,134,162,4,'#e8b880');
    s+=path('M475 187 L520 92 L555 153 L587 120 L587 206 L475 206Z','#846e90','none',0);
    s+=rect(0,303,1280,14,0,'#61486a');
  } else {
    s+=rect(0,258,1280,245,0,'#e1ac90');
    for(let y=268;y<500;y+=39) for(let x=(y%2?0:-38);x<1280;x+=77)
      s+=rect(x,y,75,37,2,'#f4cba3','#d6a084',2);
    for(let x=18;x<1280;x+=245) {
      s+=rect(x,12,228,214,11,'#cc795c',ink,5)+rect(x+11,23,206,191,8,'#e6976d','#b86c54',3);
      s+=rect(x+89,190,53,9,4,'#764c59');
    }
    s+=rect(0,502,1280,218,0,'#b76a50');
  }
  return s;
}

function desk(t,active) {
  let s=room(false,t);
  s+=rect(209,300,225,230,48,'#394a73',ink,6)+rect(805,300,225,230,48,'#3b5f67',ink,6);
  s+=actor(175,133,1.12,'Alex',active==='Alex',t,'rest');
  s+=actor(819,142,1.04,'Sam',active==='Sam',t+.7,active==='Sam'?'gesture':'rest');
  s+=path('M0 535 Q400 520 660 535 L1280 523 L1280 720 L0 720Z','#a66955');
  s+=path('M0 551 Q412 542 680 552 L1280 539 L1280 570 Q700 586 0 579Z','#d58e63',ink,4);
  s+=path('M51 330 L241 355 L236 508 L45 477Z','#273451',ink,7);
  s+=path('M61 346 L228 368 L224 487 L59 465Z','url(#monitor)',ink,4);
  s+=path('M73 441 L110 403 L138 429 L166 394 L214 451 L214 477 L73 458Z','#5ca1b2','none',0);
  s+=path('M72 363 L215 383 L212 419 L70 400Z','#233754','none',0);
  s+=text(78,385,'QUEUE',13,'#c7eee4',800);
  s+=text(146,396,'24:38',13,'#ffe0a2',700);
  s+=path('M124 491 L153 496 L150 529 L175 539 L94 540 L124 526Z','#344464',ink,5);
  s+=path('M227 575 L415 574 L453 605 L243 611Z','#344460',ink,4);
  for(let i=0;i<12;i++) s+=line(`M${244+i*15} 583 l8 13`,'#8293ac',3);
  s+=ellipse(700,581,36,10,'#744e50')+rect(673,527,50,51,8,'#ffb56f',ink,4);
  s+=path('M723 538 Q749 535 746 551 Q743 565 723 564','none',ink,5);
  return s;
}

function toaster(t,burnt=false,empty=false) {
  const lift=burnt?37:0;
  let s=ellipse(943,556,128,20,'#98634e');
  s+=`<g transform="translate(0 ${-lift})">`;
  if(!empty) {
    s+=path('M870 463 L869 418 Q846 404 859 387 Q875 373 907 384 Q940 373 952 389 Q967 409 946 422 L947 465Z',burnt?'#61402f':'#e5a450',ink,5);
    s+=path('M879 451 L879 416 Q864 401 877 394 Q892 388 906 398 Q933 386 940 399 Q947 410 935 420 L936 451Z',burnt?'#49332c':'#f7cf80','#a66c3b',3);
  }
  s+='</g>';
  s+=path('M844 461 Q849 448 871 448 L1012 448 Q1038 453 1045 477 L1054 535 Q1055 551 1037 555 L859 555 Q839 551 840 535Z','url(#toaster)',ink,6);
  s+=path('M862 459 Q886 452 926 457 L949 460 L941 468 L869 467Z','#453f48',ink,3);
  s+=ellipse(1020,513,10,10,'#e8715d',ink,3)+line('M1001 477 L1027 480','#86585a',4);
  if(burnt) {
    for(let i=0;i<5;i++){
      const xx=885+i*14, yy=360-((t*36+i*26)%125);
      s+=ellipse(xx+Math.sin(t*2+i)*10,yy,11+i*2,16+i*2,'#685a69','none',0).replace('<ellipse ','<ellipse opacity=".36" ');
    }
  }
  return s;
}
function kitchen(t,active,burnt=false) {
  let s=room(true,t);
  s+=actor(244,120,1.18,'Alex',active==='Alex',t,burnt?'shock':'cook');
  if(burnt) s+=actor(952,150,.9,'Sam',active==='Sam',t+.5);
  s+=path('M0 531 Q530 517 1280 528 L1280 720 L0 720Z','#c27a53');
  s+=path('M0 535 Q540 525 1280 533 L1280 564 Q650 562 0 576Z','#f0af78',ink,5);
  if(!burnt) {
    const u=Math.min(1,Math.max(0,t/2.5)), ease=u*u*(3-2*u);
    const bx=635+235*ease, by=492-102*Math.sin(Math.PI*ease)+80*Math.max(0,Math.min(1,(t-2.5)/.65));
    if(t<3.2) {
      s+=`<g transform="translate(${bx} ${by})">`;
      s+=path('M0 64 L0 21 Q-20 8 -6 -5 Q9 -17 34 -7 Q60 -17 73 -4 Q86 11 67 24 L68 64Z','#e7a653',ink,4);
      s+=path('M9 55 L9 20 Q-4 9 8 2 Q20 -5 34 3 Q58 -7 64 4 Q71 14 57 23 L58 55Z','#f7cf80','#ae7345',3);
      s+='</g>';
    }
    s+=toaster(t,false,t<3.2);
    const back=Math.max(0,Math.min(1,(t-3.1)/1.4));
    const hx=bx+8-235*back,hy=by+20+35*back;
    s+=path(`M515 467 Q550 465 576 493 L${hx-18} ${hy+12} L${hx-22} ${hy+36} Q565 539 529 514Z`,'#3984bf',ink,5);
    s+=path(`M${hx-22} ${hy+12} Q${hx-7} ${hy-8} ${hx+8} ${hy-5} L${hx+24} ${hy+5} Q${hx+31} ${hy+13} ${hx+21} ${hy+19} L${hx+3} ${hy+15} L${hx-19} ${hy+34}Z`,skin,ink,4);
  } else s+=toaster(t,true);
  s+=path('M60 581 L207 569 L244 605 L94 622Z','#eab579',ink,4);
  s+=path('M98 581 Q89 566 105 557 Q123 548 140 562 L166 568 Q184 576 168 588 L119 596Z','#f3c477','#9e5e3d',4);
  if(burnt && t<5) {
    const r=1+Math.sin(t*8)*.04;
    s+=`<g transform="translate(908 353) scale(${r})">`;
    s+=path('M-87 -24 L-52 -34 L-65 -66 L-27 -49 L-12 -82 L8 -47 L44 -65 L42 -31 L89 -21 L52 3 L72 32 L34 24 L16 52 L-8 29 L-48 45 L-43 12 L-91 8Z','#ffe08c','#ab5653',4);
    s+=text(0,0,'DING!',30,'#a64348',900,'middle')+'</g>';
  }
  return s;
}
function phone(t,second,progress) {
  let s=room(true,t);
  s+=actor(-68,99,1.42,'Alex',true,t,'shock');
  s+=path('M389 593 Q489 545 584 509 L678 437 Q705 421 726 443 L741 494 Q733 534 697 557 L575 662 L411 706Z','#3984bf',ink,7);
  s+=path('M580 516 Q614 474 648 450 L677 420 Q690 407 704 419 L718 450 L730 477 Q721 503 698 518 L654 551Z',skin,ink,5);
  s+=`<g transform="translate(659 43) rotate(5 185 310)">`;
  s+=rect(-12,10,387,654,38,'#3e5478',ink,7)+rect(0,0,365,651,34,'#111a2b',ink,6);
  s+=rect(14,19,337,610,23,'url(#phoneBg)','#798bb0',2)+rect(133,28,102,13,7,'#101827');
  s+=text(36,82,'◆  RemoteQueue',22,'#f9d496');
  const locked=second&&progress>.90, pick=second&&progress>.65;
  if(locked) {
    s+=ellipse(183,283,82,82,'#1c645e','#72ebc6',5)+line('M145 283 l26 27 52 -59','#a3f4ca',12);
    s+=text(183,403,'LOCKED IN',29,'#a4f3cf',800,'middle');
  } else if(pick) {
    s+=text(36,128,'Champ Select',26,'#eac48b');
    s+=rect(38,153,290,305,15,'#263b5b','#dfb471',3);
    s+=ellipse(184,272,74,83,'#b179a7',ink,4);
    s+=path('M112 244 L88 180 L155 206 Q185 190 211 207 L278 179 L251 250 L234 294 L132 294Z','#7c4c89',ink,4);
    s+=ellipse(159,259,10,14,'#5c315d')+ellipse(208,259,10,14,'#5c315d');
    s+=text(183,427,'AHRI',27,'#f3d9a1',800,'middle');
    s+=rect(43,514,281,66,14,'#277c77','#8ce4c5',3)+text(184,557,'LOCK IN',25,'#efffea',800,'middle');
  } else {
    s+=text(183,160,'MATCH FOUND',26,'#ffe0a2',800,'middle');
    s+=ellipse(183,290,79,79,'#193b50','#61dfd6',5);
    s+=text(183,302,'10s',38,'#99f1de',800,'middle');
    s+=rect(43,514,281,66,14,'#277c77','#8ce4c5',3)+text(184,557,'ACCEPT',25,'#efffea',800,'middle');
  }
  s+='</g>';
  const tap=Math.abs(progress-.57)<.06||Math.abs(progress-.88)<.06;
  const fx=974+Math.sin(t*4)*7, fy=550+Math.cos(t*3)*7;
  if(tap) for(let i=0;i<3;i++) s+=ellipse(fx,fy,17+i*13,17+i*13,'none','#a1fff1',3-i*.5);
  s+=path(`M1120 719 L1075 646 Q1063 612 1043 597 L${fx+13} ${fy+2} Q${fx-2} ${fy-13} ${fx-12} ${fy+2} Q${fx-18} ${fy+12} ${fx-5} ${fy+26} L1014 598 Q1003 582 990 591 Q978 600 994 625 Q1003 650 1016 669 L1045 720Z`,skin,ink,6);
  return s;
}

export function cartoonFrame(scene,t,active,caption,progress=0) {
  let art='';
  if(scene==='desk') art=desk(t,active);
  if(scene==='kitchen') art=kitchen(t,active);
  if(scene==='phone') art=phone(t,progress>.52,progress);
  if(scene==='toast') art=kitchen(t+4,active,true);
  if(scene==='end') {
    art=rect(0,0,1280,720,0,'url(#endBg)');
    for(let i=0;i<8;i++) art+=ellipse(640,350,120+i*65,80+i*41,'none','#476e83',1);
    art+=path('M640 178 l37 37 -37 37 -37 -37Z','none','#76e5d1',6)+path('M640 197 l18 18 -18 18 -18 -18Z','#76e5d1','none',0);
    art+=text(640,365,'RemoteQueue',78,'#f4e3b1',800,'middle')+text(640,422,'Your lobby in your pocket.',30,'#8de7d7',600,'middle');
    art+=text(640,529,'App made by turigar',23,'#d4c4a2',600,'middle');
  }
  const zoom=scene==='toast'?1+Math.min(.045,progress*.06):1.012+Math.sin(t*.7)*.006;
  const subtitle=caption?rect(112,615,1056,69,18,'#11182c','#3d536c',2)
    +text(640,657,caption,25,'#fff4dd',600,'middle'):'';
  return `<svg xmlns="http://www.w3.org/2000/svg" width="1920" height="1080" viewBox="0 0 1280 720">
  <defs>
    <linearGradient id="wall" x2=".8" y2="1"><stop stop-color="#655b86"/><stop offset="1" stop-color="#b77983"/></linearGradient>
    <linearGradient id="kWall" x2="1" y2="1"><stop stop-color="#f2bc86"/><stop offset="1" stop-color="#bd766e"/></linearGradient>
    <linearGradient id="sky" x2="0" y2="1"><stop stop-color="#756a99"/><stop offset=".6" stop-color="#f5a982"/><stop offset="1" stop-color="#ffd49a"/></linearGradient>
    <linearGradient id="monitor" x2="1" y2="1"><stop stop-color="#3d547b"/><stop offset="1" stop-color="#7a9fae"/></linearGradient>
    <linearGradient id="toaster" x2=".3" y2="1"><stop stop-color="#f4b27a"/><stop offset="1" stop-color="#c57359"/></linearGradient>
    <linearGradient id="phoneBg" x2="1" y2="1"><stop stop-color="#183448"/><stop offset="1" stop-color="#101c31"/></linearGradient>
    <radialGradient id="endBg"><stop stop-color="#24536a"/><stop offset="1" stop-color="#0b1528"/></radialGradient>
    <radialGradient id="vignette"><stop offset=".55" stop-color="#141832" stop-opacity="0"/><stop offset="1" stop-color="#141832" stop-opacity=".24"/></radialGradient>
  </defs>
  <g transform="translate(640 360) scale(${zoom}) translate(-640 -360)">${art}</g>
  ${rect(0,0,1280,720,0,'url(#vignette)')}${subtitle}
  </svg>`;
}
