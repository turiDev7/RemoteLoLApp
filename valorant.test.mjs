import test from 'node:test'
import assert from 'node:assert/strict'
import {executeValorant,ownedSkinOptions} from './valorant.mjs'

const id='11111111-1111-1111-1111-111111111111'
const partyId='22222222-2222-2222-2222-222222222222'
test('reads lobby and joins only the current party queue',async()=>{
  const calls=[]
  const session=async()=>({id,local:async()=>({}),remote:async(host,path,method='GET',body)=>{
    calls.push({host,path,method,body})
    if(path.startsWith('/pregame/'))throw Error('Valorant HTTP 404')
    if(path==='/parties/v1/players/'+id)return {CurrentPartyID:partyId}
    if(path==='/parties/v1/parties/'+partyId)return {ID:partyId,State:'DEFAULT',
      Members:[{Subject:id,IsOwner:true,IsReady:true}],EligibleQueues:['unrated'],
      MatchmakingData:{QueueID:'unrated'}}
    return {}
  }})
  const state=await executeValorant({action:'valState'},session)
  assert.equal(state.phase,'lobby')
  assert.equal(state.owner,true)
  await executeValorant({action:'valQueue'},session)
  assert.equal(calls.at(-1).path,'/parties/v1/parties/'+partyId+'/matchmaking/join')
  assert.equal(calls.at(-1).method,'POST')
  await assert.rejects(executeValorant({action:'valQueueType',a:'unknown'},session))
})
test('only exposes owned cosmetic variants and marks the equipped one',()=>{
  const weapons=[{uuid:'item',displayName:'Item',skins:[
    {uuid:'base',displayName:'Item',levels:[{uuid:'baseLevel'}],chromas:[{uuid:'baseColor'}]},
    {uuid:'paid',displayName:'Paid',levels:[{uuid:'paidLevel'}],chromas:[
      {uuid:'defaultColor'},{uuid:'extraColor'},{uuid:'lockedColor'}]},
    {uuid:'locked',displayName:'Locked',levels:[{uuid:'lockedLevel'}],chromas:[{uuid:'other'}]}]}]
  const options=ownedSkinOptions(weapons,[{ItemID:'paidLevel'}],[{ItemID:'extraColor'}],
    {Guns:[{ID:'item',SkinID:'paid',ChromaID:'extraColor'}]})
  assert.deepEqual(options.map(x=>x.chroma),['baseColor','defaultColor','extraColor'])
  assert.equal(options.at(-1).equipped,true)
})
test('rejects invalid agent and invite identifiers',async()=>{
  const session=async()=>({id,local:async()=>({}),remote:async()=>{throw Error('Unexpected request')}})
  await assert.rejects(executeValorant({action:'valSelect',a:'../bad'},session),/Agente inválido/)
  await assert.rejects(executeValorant({action:'valInvite',a:'../bad'},session),/Amigo inválido/)
})
