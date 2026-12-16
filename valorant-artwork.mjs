import {mkdir,writeFile} from 'node:fs/promises'
import {fileURLToPath} from 'node:url'
import {join} from 'node:path'

// Refresh the bundled, offline demonstration catalog and its small images.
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
const skins=[]
for(const weapon of await catalog('weapons')){
  const base=weapon.skins.find(s=>s.displayName===weapon.displayName)
  const examples=[base,...weapon.skins.filter(s=>s!==base).slice(0,2)].filter(Boolean)
  const withChromas=weapon.skins.find(s=>(s.chromas || []).length>1 && !examples.includes(s))
  if(withChromas)examples.push(withChromas)
  for(const [index,skin] of examples.entries())for(const [variant,chroma] of (skin.chromas || []).slice(0,2).entries()){
    skins.push({weapon:weapon.uuid,weaponName:weapon.displayName,skin:skin.uuid,chroma:chroma.uuid,
      name:chroma.displayName || skin.displayName,available:(index<2 && variant===0) || index===3,
      equipped:index===0 && variant===0,image:image('skin-'+chroma.uuid,chroma.displayIcon || skin.displayIcon)})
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
await writeFile(join(root,'catalog.json'),JSON.stringify({agents,skins}))
console.log('Valorant demo catalog ready:',agents.length,'agents,',skins.length,'skin variants')
