const assets='/lol-game-data/assets/v1/'
const pages='/lol-perks/v1/pages'
const read=(api,key)=>api('GET',assets+key+'.json')
const named=({id,name})=>({id,name})

export async function catalog(api,queue){
  const [champs,spells,raw,perks]=await Promise.all(
    ['champion-summary','summoner-spells','perkstyles','perks'].map(key=>read(api,key)))
  const styles=raw.styles.map(({id,name,slots})=>({id,name,slots:slots.map(s=>s.perks)}))
  return {
    champions:champs.filter(c=>queue===4310 ? c.id>=60000 : c.id>0 && c.id<1000).map(named).sort((a,b)=>a.name.localeCompare(b.name)),
    spells:spells.filter(s=>s.gameModes.some(m=>(queue===4310?['JADE']:queue===1750?['CHERRY']:['CLASSIC','ARAM','PRACTICETOOL']).includes(m))).map(named),
    styles,perks:perks.map(named)
  }
}

export function validBuild(styles,build){
  const {primaryStyleId,subStyleId,selectedPerkIds:ids}=build||{}
  const p=styles.find(s=>s.id===primaryStyleId)
  const s=styles.find(s=>s.id===subStyleId)
  if(!p || !s || p===s || !Array.isArray(ids) || ids.length!==9) return false
  const rows=ids.slice(4,6).map(id=>s.slots.slice(1,4).findIndex(slot=>slot.includes(id)))
  return rows.every(i=>i>=0) && rows[0]!==rows[1] &&
    p.slots.length===7 && p.slots.every((slot,i)=>slot.includes(ids[i<4?i:i+2]))
}

export function freePageSlots(inventory,list){
  const owned=inventory?.ownedPageCount ?? inventory?.OwnedPageCount
  if(!Number.isSafeInteger(owned) || owned<0 || !Array.isArray(list))return null
  return Math.max(0,owned-list.filter(p=>p.isEditable).length)
}

export async function loadPages(api){
  const [list,inventory]=await Promise.all([api('GET',pages),
    api('GET','/lol-perks/v1/inventory').catch(()=>null)])
  const freeSlots=freePageSlots(inventory,list)
  return {canCreate:freeSlots!==0,freeSlots,pages:list.map(p=>({...named(p),editable:!!p.isEditable,
    primaryStyleId:p.primaryStyleId,subStyleId:p.subStyleId,selectedPerkIds:p.selectedPerkIds}))}
}

export async function savePage(api,id,build){
  const page=(await api('GET',pages)).find(p=>p.id===id && p.isEditable)
  if(!page || !validBuild((await catalog(api)).styles,build))
    throw Error('Página no editable o combinación no válida')
  const {primaryStyleId,subStyleId,selectedPerkIds}=build
  await api('PUT',pages+'/'+id,{...page,primaryStyleId,subStyleId,selectedPerkIds})
  return {ok:true}
}

export async function createPage(api,name,build){
  if(typeof name!=='string' || !name.trim() || name.trim().length>32 ||
    !validBuild((await catalog(api)).styles,build))
    throw Error('Nombre o combinación de runas no válidos')
  const [list,inventory]=await Promise.all([api('GET',pages),
    api('GET','/lol-perks/v1/inventory').catch(()=>null)])
  if(freePageSlots(inventory,list)===0)throw Error('Página sin espacios disponibles')
  const {primaryStyleId,subStyleId,selectedPerkIds}=build
  const page=await api('POST',pages,{name:name.trim(),primaryStyleId,subStyleId,selectedPerkIds,current:true})
  if(!page || !Number.isInteger(page.id))throw Error('El cliente no confirmó la creación de la página')
  return page
}

export async function friends(api){
  const [list,groups]=await Promise.all([api('GET','/lol-chat/v1/friends'),
    Promise.resolve().then(()=>api('GET','/lol-chat/v1/friend-groups')).catch(()=>[])])
  const folders=new Map((Array.isArray(groups)?groups:[]).map(g=>[String(g.id),g.name]))
  const folderName=name=>!name || /^\**\s*default\s*$/i.test(name.trim()) ? 'General' : name
  const online=p=>Boolean(p.availability && !['offline','offline_mobile'].includes(p.availability))
  return {folders:[...new Set([...folders.values()].map(folderName))],friends:list.filter(p=>p.summonerId>0 || p.puuid).map(p=>{
    const name=p.gameName||p.game_name||p.name||'Invocador'
    const tag=p.gameTag||p.game_tag
    return {icon:p.icon||p.profileIconId,online:online(p),folder:folderName(folders.get(String(p.groupId??p.group)) || p.displayGroup || (typeof p.group==='string' && !/^\d+$/.test(p.group) ? p.group : '')),id:String(p.summonerId>0?p.summonerId:p.puuid),name:tag?name+'#'+tag:name}
  }).sort((a,b)=>Number(b.online)-Number(a.online) || a.folder.localeCompare(b.folder) || a.name.localeCompare(b.name))}
}
