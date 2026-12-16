import test from 'node:test'
import assert from 'node:assert/strict'
import {readFile} from 'node:fs/promises'

const assets=new URL('./app/src/main/assets/',import.meta.url)
test('offline Valorant demo has local images and selectable and locked content',async()=>{
  const {agents,weapons,skins}=JSON.parse(await readFile(new URL('valorant/catalog.json',assets),'utf8'))
  assert.ok(agents.length>=20)
  assert.ok(weapons.length>=20)
  assert.ok(skins.length>1000)
  for(const list of [agents,skins]){
    assert.ok(list.some(x=>x.available))
    assert.ok(list.some(x=>!x.available))
  }
  for(const item of agents){
    assert.match(item.image,/^valorant\/[a-z0-9-]+\.png$/)
    assert.equal((await readFile(new URL(item.image,assets))).readUInt32BE(0),0x89504e47)
  }
  const sheets=new Set()
  const tiles=new Set()
  for(const skin of skins){
    assert.match(skin.image,/^valorant\/collection-[0-9]+\.jpg$/)
    assert.ok(Number.isInteger(skin.tile) && skin.tile>=0 && skin.tile<96)
    sheets.add(skin.image)
    const tile=skin.image+'#'+skin.tile
    assert.ok(!tiles.has(tile));tiles.add(tile)
  }
  for(const sheet of sheets)assert.equal((await readFile(new URL(sheet,assets))).readUInt16BE(0),0xffd8)
  for(const weapon of weapons)
    assert.equal(skins.filter(s=>s.weapon===weapon.weapon && s.equipped).length,1)
  assert.ok(skins.some(a=>a.available && skins.some(b=>b.skin===a.skin && b.chroma!==a.chroma && b.available)))
})
