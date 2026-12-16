import test from 'node:test'
import assert from 'node:assert/strict'
import {readFile} from 'node:fs/promises'

const assets=new URL('./app/src/main/assets/',import.meta.url)
test('offline Valorant demo has local images and selectable and locked content',async()=>{
  const {agents,skins}=JSON.parse(await readFile(new URL('valorant/catalog.json',assets),'utf8'))
  assert.ok(agents.length>=20)
  assert.ok(new Set(skins.map(s=>s.weapon)).size>=10)
  for(const list of [agents,skins]){
    assert.ok(list.some(x=>x.available))
    assert.ok(list.some(x=>!x.available))
    for(const item of list){
      assert.match(item.image,/^valorant\/[a-z0-9-]+\.png$/)
      const bytes=await readFile(new URL(item.image,assets))
      assert.equal(bytes.readUInt32BE(0),0x89504e47)
    }
  }
  assert.ok(skins.some(a=>a.available && skins.some(b=>b.skin===a.skin && b.chroma!==a.chroma && b.available)))
})
