const modes=['Eşli İhaleli','İhaleli','Koz Maça','Gömmeli']
const suit=c=>Math.floor(c/13),rank=c=>c%13
const suits=['♠','♥','♣','♦'],names=['Sen','Ece','Can','Ada']
function deal(m,first=0){
 const n=m===3?3:4, deck=Array.from({length:52},(_,i)=>i)
 for(let i=51;i;i--){const j=Math.floor(Math.random()*(i+1));[deck[i],deck[j]]=[deck[j],deck[i]]}
 const size=m===3?16:13,h=Array.from({length:n},()=>deck.splice(0,size).sort((a,b)=>a-b))
 return {m,n,h,size,first,turn:first,kitty:deck,taken:Array(n).fill(0),table:[],trump:m===2?0:null,broken:false,bid:0,owner:-1,min:[8,5,1,8][m],pass:[],calls:Array(n).fill(null),phase:'bid'}
}
function preferred(h){
 return [0,1,2,3].map(s=>h.reduce((a,c)=>a+(suit(c)===s?1+rank(c)/14:0),0)).reduce((b,v,i,a)=>v>a[b]?i:b,0)
}
function estimate(x,p){
 const h=x.h[p],s=x.m===2?0:preferred(h)
 return Math.max(1,Math.min(x.size,Math.round(h.reduce((v,c)=>v+Math.max(0,rank(c)-8)*.23+(suit(c)===s?.45:0),0)+(x.m===0?3:x.m===3?2:0))))
}
function bid(x,v){
 const p=x.turn
 if(x.phase!=='bid'||!Number.isInteger(v)||v>x.size||((v||x.m===2)&&v<Math.max(x.min,x.bid+1)))throw Error('Geçersiz ihale')
 x.calls[p]=v
 if(x.m===2){x.turn=(p+1)%x.n;if(x.turn===x.first)x.phase='play';return}
 if(v){x.owner=p;x.bid=v}else x.pass.push(p)
 if(x.pass.length===x.n||v===x.size||(x.owner>=0&&x.pass.length===x.n-1)){
  if(x.owner<0){x.owner=x.first;x.bid=x.min}
  x.turn=x.owner
  if(x.m===3){x.h[x.owner].push(...x.kitty);x.kitty=[];x.h[x.owner].sort((a,b)=>a-b);x.phase='bury'}
  else x.phase='trump'
 }else do{x.turn=(x.turn+1)%x.n}while(x.pass.includes(x.turn))
}
function bury(x,cards){
 const h=x.h[x.owner]
 if(x.phase!=='bury'||cards.length!==4||new Set(cards).size!==4||!cards.every(c=>h.includes(c)))throw Error('Dört kart seç')
 x.kitty=cards.slice();x.h[x.owner]=h.filter(c=>!cards.includes(c));x.phase='trump'
}
function trump(x,s){
 if(x.phase!=='trump'||![0,1,2,3].includes(s))throw Error('Geçersiz koz')
 x.trump=s;x.phase='play'
}
function power(x,c){return rank(c)+(suit(c)===x.trump?30:suit(c)===suit(x.table[0].c)?15:0)}
function winning(x){return x.table.reduce((a,b)=>power(x,b.c)>power(x,a.c)?b:a)}
function legal(x){
 const h=x.h[x.turn],of=s=>h.filter(c=>suit(c)===s)
 if(!x.table.length){const a=h.filter(c=>suit(c)!==x.trump);return x.broken||!a.length?h:a}
 let a=of(suit(x.table[0].c))
 if(!a.length)a=of(x.trump)
 if(!a.length)return h
 const top=winning(x).c,better=a.filter(c=>power(x,c)>power(x,top))
 return better.length?better:a
}
function play(x,c){
 if(x.phase!=='play'||!legal(x).includes(c))throw Error('Geçersiz kart')
 const p=x.turn
 x.h[p].splice(x.h[p].indexOf(c),1);x.table.push({p,c})
 if(suit(c)===x.trump)x.broken=true
 if(x.table.length===x.n){x.turn=winning(x).p;x.taken[x.turn]++;x.phase='trick'}
 else x.turn=(p+1)%x.n
}
function bot(x){
 const h=x.h[x.turn]
 if(x.phase==='trick'){x.table=[];x.phase=h.length?'play':'done';return}
 if(x.phase==='bid'){const v=estimate(x,x.turn);bid(x,x.m===2?v:v>=Math.max(x.min,x.bid+1)?v:0);return}
 if(x.phase==='bury'){const s=preferred(h),value=c=>rank(c)+(suit(c)===s?14:0);bury(x,[...h].sort((a,b)=>value(a)-value(b)).slice(0,4));return}
 if(x.phase==='trump'){trump(x,preferred(h));return}
 let a=[...legal(x)].sort((a,b)=>rank(a)-rank(b))
 if(!x.table.length)play(x,a.at(-1))
 else {const w=winning(x);play(x,(x.m===0&&w.p%2===x.turn%2?null:a.find(c=>power(x,c)>power(x,w.c)))??a[0])}
}
function scores(x){
 const counts=x.m===0?[x.taken[0]+x.taken[2],x.taken[1]+x.taken[3]]:x.taken
 return counts.map((v,i)=>{let target=x.m===2?x.calls[i]:i===x.owner%counts.length?x.bid:1;return v>=target?v:-target})
}
if(typeof module!=='undefined')module.exports={deal,bot,legal,play,bid,bury,scores}
