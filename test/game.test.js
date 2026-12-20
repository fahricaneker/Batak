const {test}=require('node:test'),a=require('node:assert/strict')
const {deal,bot,legal,play,bid,bury,scores}=require('../public/engine')
for(const m of [0,1,2,3])test(['Eşli','İhale','Maça','Gömmeli'][m],()=>{
 for(let k=0;k<250;k++){
  const x=deal(m,k%(m===3?3:4))
  let turns=0,played=[]
  while(x.phase!=='done'){
   a.ok(++turns<150)
   if(x.phase==='trick')played.push(...x.table.map(t=>t.c))
   bot(x)
  }
  a.equal(new Set([...played,...x.kitty]).size,52)
  a.equal(x.taken.reduce((a,b)=>a+b),x.size)
  a.ok(scores(x).every(Number.isInteger))
 }
})
test('Gömmeli pas ve seçim',()=>{
 let x=deal(3);for(let i=0;i<3;i++)bid(x,0)
 a.equal(x.h[0].length,20);a.throws(()=>bury(x,Array(4).fill(x.h[0][0])))
 bury(x,x.h[0].slice(0,4));a.equal(x.h[0].length,16);a.equal(x.kitty.length,4)
})
test('Yükseltme ve koz',()=>{
 let x=deal(2);x.phase='play';x.h[0]=[2,7,14,21];x.table=[{p:3,c:18}]
 a.deepEqual(legal(x),[21]);a.throws(()=>play(x,2))
 x.table=[{p:2,c:29},{p:3,c:5}];a.deepEqual(legal(x),[7])
})
