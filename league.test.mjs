import test from 'node:test'
import assert from 'node:assert/strict'
import {execute} from './league.mjs'
function fake(phase){
  return async(method,path,body)=>{
    if(method!=='GET') return {method,path,body}
    if(path.endsWith('phase')) return phase
    return {localPlayerCellId:2,actions:[[1,2].map(id=>({id,actorCellId:id,type:'pick',isInProgress:true}))]}
  }
}
test('only lock the local turn',async()=>{
  const api=fake('ChampSelect')
  const pick={action:'pick',a:22,b:2}
  assert.deepEqual(await execute(api,pick),{method:'PATCH',path:'/lol-champ-select/v1/session/actions/2',body:{championId:22,completed:true}})
  await assert.rejects(execute(api,{...pick,b:1}))
  await assert.rejects(execute(api,{...pick,action:'ban'}))
})
test('reject invalid lobby and ready check commands',async()=>{
  await assert.rejects(execute(fake('Lobby'),{action:'accept'}))
  await assert.rejects(execute(fake('Lobby'),{action:'roles',a:'TOP',b:'TOP'}))
  assert.equal((await execute(fake('ReadyCheck'),{action:'accept'})).method,'POST')
})