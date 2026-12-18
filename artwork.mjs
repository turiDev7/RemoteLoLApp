import {mkdir,writeFile,readFile} from 'node:fs/promises'
import {execFile} from 'node:child_process'
import {promisify} from 'node:util'
import {fileURLToPath} from 'node:url'
process.chdir(fileURLToPath(new URL('.',import.meta.url)))
const curl=promisify(execFile)
const root='app/src/main/assets/art'
const cdn='https://ddragon.leagueoflegends.com/cdn/16.24.1/'
await mkdir(root,{recursive:true})
async function get(url){
  return (await curl('curl',['-fsSL','--retry','2','--max-time','20',url],{encoding:'buffer',maxBuffer:4000000})).stdout
}
const full=JSON.parse(await get(cdn+'data/es_ES/championFull.json')).data
const english=JSON.parse(await get(cdn+'data/en_US/championFull.json')).data
const englishSkins=new Map(Object.values(english).flatMap(c=>c.skins.map(s=>[Number(s.id),s.num?s.name:c.name+' · Original'])))
const skins=Object.fromEntries(Object.values(full).map(c=>[c.key,c.skins.filter(s=>s.parentSkin==null).map(s=>({
  id:Number(s.id),name:s.num?s.name:c.name+' · Original',nameEn:englishSkins.get(Number(s.id)),art:c.id+'_'+s.num
}))]))
await writeFile(root+'/skins.json',JSON.stringify(skins))
const files=[]
for(const type of ['champion','summoner']){
  const rows=Object.values(JSON.parse(await get(cdn+'data/es_ES/'+type+'.json')).data)
  for(const row of rows)files.push([type+row.key,cdn+'img/'+(type==='champion'?'champion':'spell')+'/'+row.image.full])
}
const runes=JSON.parse(await get(cdn+'data/es_ES/runesReforged.json'))
for(const tree of runes)for(const item of [tree,...tree.slots.flatMap(s=>s.runes)])
  files.push(['rune'+item.id,'https://ddragon.leagueoflegends.com/cdn/img/'+item.icon])
for(const [id,name] of Object.entries({5011:'healthscaling',5013:'tenacity',5008:'adaptiveforce',5001:'healthplus',5007:'cdrscaling',5005:'attackspeed',5010:'movementspeed'}))
  files.push(['rune'+id,'https://raw.communitydragon.org/latest/plugins/rcp-be-lol-game-data/global/default/v1/perk-images/statmods/statmods'+name+'icon.png'])
const failed=[]
await Promise.all(Array.from({length:6},async()=>{
  while(files.length){
    const [key,url]=files.pop()
    try{
      const path=root+'/'+key+'.png'
      const bytes=await readFile(path).catch(()=>get(url))
      if(bytes.readUInt32BE(0)!==0x89504e47)throw Error(key)
      await writeFile(path,bytes)
    }catch{failed.push(key)}
  }
}))
if(failed.length)throw Error(failed.join(','))
console.log('Artwork ready')
