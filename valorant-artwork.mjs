import {mkdir,writeFile,access} from 'node:fs/promises'
import {fileURLToPath} from 'node:url'
import {join,resolve} from 'node:path'
import {execFile} from 'node:child_process'
import {promisify} from 'node:util'

// Refresh the bundled, offline demonstration catalog and its small images.
process.chdir(fileURLToPath(new URL('.',import.meta.url)))
const root=join(fileURLToPath(new URL('.',import.meta.url)),'app/src/main/assets/valorant')
await mkdir(root,{recursive:true})
async function fetchBytes(url){
  if(!url.startsWith('https://valorant-api.com/') && !url.startsWith('https://media.valorant-api.com/'))
    throw Error('Unexpected artwork host')
  const response=await fetch(url,{signal:AbortSignal.timeout(20000),redirect:'error'})
  if(!response.ok)throw Error('Artwork HTTP '+response.status)
  return Buffer.from(await response.arrayBuffer())
}
async function catalog(kind){
  return JSON.parse(await fetchBytes('https://valorant-api.com/v1/'+kind+'?language=es-ES')).data
}
const files=new Map()
function image(key,url){
  if(!url)return ''
  const name=key+'.png'
  files.set(name,url)
  return 'valorant/'+name
}
const agents=(await catalog('agents')).filter(a=>a.isPlayableCharacter).map(a=>({
  id:a.uuid,name:a.displayName,available:a.isBaseContent || ['Jett','Sage','Sova','Omen','Phoenix'].includes(a.displayName),
  image:image('agent-'+a.uuid,a.displayIcon)
}))
const skins=[],weapons=[],thumbnails=[]
for(const weapon of await catalog('weapons')){
  const base=weapon.skins.find(s=>s.displayName===weapon.displayName)
  const ordered=[base,...weapon.skins.filter(s=>s!==base)].filter(Boolean)
  weapons.push({weapon:weapon.uuid,weaponName:weapon.displayName,category:weapon.shopData?.category || 'Melee'})
  for(const [index,skin] of ordered.entries())for(const [variant,chroma] of (skin.chromas || []).entries()){
    const tile=thumbnails.length%96,sheet=Math.floor(thumbnails.length/96)
    const url=chroma.displayIcon || (variant===0 ? skin.displayIcon : chroma.fullRender) || skin.displayIcon || chroma.fullRender
    if(!url)continue
    thumbnails.push({id:chroma.uuid,url})
    skins.push({weapon:weapon.uuid,weaponName:weapon.displayName,skin:skin.uuid,chroma:chroma.uuid,
      name:chroma.displayName || skin.displayName,available:index===0 || (index<=2 && variant<2),
      equipped:index===(weapons.length%2===0?1:0) && variant===0,
      image:'valorant/collection-'+String(sheet).padStart(2,'0')+'.jpg',tile})
  }
}
const downloads=[...files]
await Promise.all(Array.from({length:6},async()=>{
  while(downloads.length){
    const [name,url]=downloads.pop()
    const bytes=await fetchBytes(url)
    if(bytes.readUInt32BE(0)!==0x89504e47)throw Error('Expected PNG: '+name)
    await writeFile(join(root,name),bytes)
  }
}))
const work=resolve('build/valorant-thumbnails')
await mkdir(work,{recursive:true})
const pending=[...new Map(thumbnails.map(x=>[x.id,x])).values()]
await Promise.all(Array.from({length:12},async()=>{
  while(pending.length){
    const {id,url}=pending.pop(),path=join(work,id+'.png')
    try{await access(path);continue}catch{}
    let bytes
    for(let attempt=0;attempt<3;attempt++){
      try{bytes=await fetchBytes(url);break}catch(e){if(attempt===2)throw e}
    }
    if(bytes.readUInt32BE(0)!==0x89504e47)throw Error('Expected PNG: '+id)
    await writeFile(path,bytes)
  }
}))
const manifest=join(work,'manifest.json')
await writeFile(manifest,JSON.stringify(thumbnails.map(x=>x.id)))
await promisify(execFile)('powershell',['-NoProfile','-ExecutionPolicy','Bypass','-File','valorant-atlas.ps1',
  '-InputDirectory',work,'-Manifest',manifest,'-OutputDirectory',root],{maxBuffer:4000000})
await writeFile(join(root,'catalog.json'),JSON.stringify({agents,weapons,skins}))
console.log('Valorant demo catalog ready:',agents.length,'agents,',skins.length,'skin variants')
