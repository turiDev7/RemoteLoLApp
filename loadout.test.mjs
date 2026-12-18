import {readFileSync} from 'node:fs'
import test from 'node:test'
import assert from 'node:assert/strict'
import {execute} from './league.mjs'
import {validBuild,savePage,createPage,friends,freePageSlots,loadPages} from './loadout.mjs'
import {pairing} from './pairing.mjs'

const styles=[1,2].map(id=>({id,slots:[[10],[11],[12],[13],[14],[15],[16]].map(perks=>({perks}))}))
const build={primaryStyleId:1,subStyleId:2,selectedPerkIds:[10,11,12,13,11,12,14,15,16]}
test('only offer new rune pages when owned slots are available',async()=>{
  const list=[{id:1,isEditable:true},{id:2,isEditable:false}]
  assert.equal(freePageSlots({ownedPageCount:2},list),1)
  assert.equal(freePageSlots({OwnedPageCount:1},list),0)
  assert.equal(freePageSlots(null,list),null)
  const api=async(_,path)=>path.endsWith('/inventory')?{ownedPageCount:1}:list
  const result=await loadPages(api)
  assert.equal(result.canCreate,false)
  assert.equal(result.freeSlots,0)
})
test('reject creation when all owned rune page slots are filled',async()=>{
  let posted=false
  const api=async(method,path)=>{
    if(method==='POST'){posted=true;return {id:3}}
    if(path.endsWith('/inventory'))return {ownedPageCount:1}
    if(path.endsWith('/pages'))return [{id:1,isEditable:true}]
    return path.endsWith('perkstyles.json')?{styles}:[]
  }
  await assert.rejects(createPage(api,'Test',build),/Página sin espacios/)
  assert.equal(posted,false)
})
test('create an active rune page with a validated name and build',async()=>{
  const writes=[]
  const api=async(method,path,body)=>{
    if(method==='POST'){writes.push([path,body]);return {id:42}}
    return path.endsWith('perkstyles.json')?{styles}:[]
  }
  await assert.rejects(createPage(api,' ',build))
  await assert.rejects(createPage(api,'Test',{...build,subStyleId:1}))
  assert.deepEqual(await createPage(api,' Mid ',build),{id:42})
  assert.deepEqual(writes,[['/lol-perks/v1/pages',{name:'Mid',...build,current:true}]])
})
test('require different secondary rows, all shards and two trees',()=>{
  const trees=styles.map(s=>({...s,slots:s.slots.map(x=>x.perks)}))
  assert.ok(validBuild(trees,build))
  assert.ok(!validBuild(trees,{...build,subStyleId:1}))
  for(const ids of [[10,11,12,13,11,11,14,15,16],build.selectedPerkIds.slice(1)])
    assert.ok(!validBuild(trees,{...build,selectedPerkIds:ids}))
})
test('preserve the page name, reject locked pages and only activate after saving',async()=>{
  const writes=[]
  const api=async(method,path,body)=>{
    if(method!=='GET')return writes.push([method,path,body])
    if(path.endsWith('/pages'))return [{id:8,isEditable:true,name:'Mid'},{id:9,isEditable:false}]
    return path.endsWith('perkstyles.json')?{styles}:[]
  }
  await assert.rejects(savePage(api,9,build))
  assert.equal(writes.length,0)
  await savePage(api,8,{...build,name:'Unexpected'})
  assert.equal(writes[0][2].name,'Mid')
  assert.equal(writes.length,1)
  assert.equal(writes[0][1],'/lol-perks/v1/pages/8')
})
test('invite the selected friend using their summoner ID',async()=>{
  const api=async(method,path,body)=>{
    if(method==='POST')return body
    if(path.endsWith('phase'))return 'Lobby'
    return [{gameName:'Mago',gameTag:'EUW',summonerId:77}]
  }
  const {friends}=await execute(api,{action:'friends'})
  assert.equal(friends[0].name,'Mago#EUW')
  assert.deepEqual(await execute(api,{action:'invite',a:friends[0].id}),[{toSummonerId:77}])
  await assert.rejects(execute(api,{action:'invite',a:'78'}))
})
test('show General for default folders and preserve custom folders',async()=>{
  const api=async(_,path)=>path.endsWith('friend-groups')
    ? [{id:'0',name:'**Default'},{id:'1',name:'Equipo'}]
    : [{summonerId:1,gameName:'Uno',groupId:'0'},{summonerId:2,gameName:'Dos',groupId:'1'},
       {summonerId:3,gameName:'Tres'}]
  const result=await friends(api)
  assert.deepEqual(result.folders,['General','Equipo'])
  assert.deepEqual(Object.fromEntries(result.friends.map(f=>[f.name,f.folder])),
    {Uno:'General',Dos:'Equipo',Tres:'General'})
})
test('bound pairing attempts and consume each challenge once',()=>{
  const start=pairing('12345678','test')
  assert.equal(start({A:'0'.repeat(512)}),null)
  const A='2'.padStart(512,'0')
  for(let i=0;i<6;i++){
    const {id}=start({A})
    assert.ok(id)
    assert.equal(start({id,proof:'0'.repeat(64)}),null)
    assert.equal(start({id,proof:'0'.repeat(64)}),null)
  }
  assert.equal(start({A}),null)
})
test('all 26.24 rune rows are selectable in every two-tree combination',()=>{
  const data=JSON.parse(readFileSync(new URL('./app/src/main/assets/demo.json',import.meta.url)))
  assert.equal(data.styles.length,5)
  const ids=new Set(data.styles.flatMap(tree=>tree.slots.slice(0,4).flat()))
  assert.equal(ids.size,62)
  assert.equal(new Set(data.styles.flatMap(tree=>tree.slots.slice(4).flat())).size,7)
  for(const tree of data.styles)for(const second of data.styles){
    if(tree.id===second.id)continue
    for(const [row,options] of tree.slots.entries())for(const id of options){
      const picks=tree.slots.map(slot=>slot[0])
      picks[row]=id
      picks.splice(4,0,second.slots[1][0],second.slots[2][0])
      assert.ok(validBuild(data.styles,{primaryStyleId:tree.id,subStyleId:second.id,selectedPerkIds:picks}))
    }
  }
})
