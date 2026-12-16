import test from 'node:test'
import assert from 'node:assert/strict'
import {pairing,pairingLimiter} from './pairing.mjs'

test('pairing requests are limited per address and expire',()=>{
  let time=0
  const allow=pairingLimiter(()=>time)
  for(let i=0;i<6;i++)assert.equal(allow('one'),true)
  assert.equal(allow('one'),false)
  assert.equal(allow('two'),true)
  time=60000
  assert.equal(allow('one'),true)
})

test('pairing rejects invalid public keys and consumes failed challenges',()=>{
  const pair=pairing('12345678','A'.repeat(64))
  assert.equal(pair({A:'0'.repeat(512)}),null)
  assert.equal(pair({A:'not-a-key'}),null)
  const challenge=pair({A:'2'.padStart(512,'0')})
  assert.ok(challenge?.id)
  assert.equal(pair({id:challenge.id,proof:'0'.repeat(64)}),null)
  assert.equal(pair({id:challenge.id,proof:'0'.repeat(64)}),null)
})
