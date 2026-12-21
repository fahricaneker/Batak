package com.fahricaneker.batak;
import org.teavm.jso.*;
import java.util.*;
import java.io.*;
import static com.fahricaneker.batak.Table.*;
import static com.fahricaneker.batak.Game.Phase.*;

public class Web implements Table.Art {
 @JSFunctor public interface Handler extends JSObject {int apply(int op,int a,int b,String value);}
 @JSBody(params="h",script="window.bindGame(h);") static native void bind(Handler h);
 @JSBody(params={"k","a","b","c","d","e","f","g","s"},script="window.art(k,a,b,c,d,e,f,g,s);")
 static native void art(int k,float a,float b,float c,float d,float e,int f,int g,String s);
 @JSBody(params={"n","i","s"},script="window.webEvent(n,i,s);") static native void event(int n,int i,String s);
 public void rect(float x,float y,float w,float h,float r,int a,int b){art(0,x,y,w,h,r,a,b,"");}
 public void oval(float x,float y,float w,float h,int c){art(1,x,y,w,h,0,c,0,"");}
 public void text(String s,float x,float y,float z,int c,boolean serif){art(2,x,y,z,0,0,c,serif?1:0,s);}
 public void push(float x,float y,float angle,float scale){art(3,x,y,angle,scale,0,0,0,"");}
 public void pop(){art(4,0,0,0,0,0,0,0,"");}
 public void tilt(float x,float y,float a){art(5,x,y,a,0,0,0,0,"");}
 public void photo(int i,float x,float y,float d){art(6,x,y,d,0,0,i,0,"");}
 public void light(float x,float y,float r,int c){if(r>0)art(7,x,y,r,0,0,c,0,"");}
 public void rim(float x,float y,float w,float h,float r,int c,float weight){art(8,x,y,w,h,r,c,(int)(weight*100),"");}
 public static void main(String[] args){Web w=new Web();bind(w::handle);}
 final Table t=new Table();
 final Club c=t.club;
 Game game;
 int rounds=4,level=1,pending,day;
 boolean fast,sound=true;
 void audio(int n){if(sound)event(1,n,"");}
 void save(){
  StringBuilder s=new StringBuilder();
  for(int n:new int[]{c.coins,c.xp,c.deck,c.owned,c.medals,c.wonModes,c.cups,c.day,c.claimed,c.format,t.theme,rounds,level,fast?1:0,sound?1:0,t.effects?1:0,t.direction})s.append(n).append(',');
  for(int n:c.progress)s.append(n).append(',');
  for(int[] row:t.stats)for(int n:row)s.append(n).append(',');
  event(2,0,s.append(c.name).toString());
 }
 void restore(String data){
  if(!data.isEmpty()){
   String[] a=data.split(",",33);
   if(a.length==33){
    int[] v=new int[32];for(int i=0;i<32;i++)v[i]=Integer.parseInt(a[i]);
    c.coins=v[0];c.xp=v[1];c.deck=v[2];c.owned=v[3];c.medals=v[4];c.wonModes=v[5];c.cups=v[6];c.day=v[7];c.claimed=v[8];c.format=v[9];t.theme=v[10];rounds=v[11];level=v[12];fast=v[13]==1;sound=v[14]==1;t.effects=v[15]==1;t.direction=v[16];
    for(int i=0;i<3;i++)c.progress[i]=v[17+i];
    for(int j=0;j<12;j++)t.stats[j/3][j%3]=v[20+j];c.name=a[32];
   }
  }
  t.internet=true;t.guest=true;t.account="Misafir";c.today(day);menu();
 }
 void close(){t.sheet=0;t.showHand=t.showScores=false;t.note="";}
 void sheet(int id){t.sheet=id;t.note="";t.page=id==REVIEW?game.tricks.size()-1:0;event(3,1,"");}
 void menu(){
  if(t.online||t.sheet==ROOM)event(6,0,"");
  close();t.online=false;t.panel=null;t.names=Game.NAMES;t.rounds=rounds;t.difficulty=level;t.fast=fast;t.reaction="";t.chat="";game=null;
 }
 void start(int m){
  close();t.rounds=c.format==1?1:c.format==2?8:rounds;t.fast=fast||c.format==1;t.difficulty=t.cup()?3:level;
  game=new Game(m);game.direction=t.direction;game.difficulty=t.difficulty;deal();
 }
 void deal(){audio(1);event(3,2,"");}
 void animate(float x,float y){t.originX=x;t.originY=y;event(3,3,"");audio(2);}
 void finish(){
  if(t.cup()&&(game.round==2||game.round==4)&&!leading(game))t.rounds=game.round;
  if(!t.online)c.finish(game,t.rounds);
  if(game.round==t.rounds){t.record(game);if(leading(game))audio(4);}
  event(3,4,"");save();
 }
 void step(){
  if(game==null||t.online||game.humanTurn()||game.phase==DONE||paused())return;
  if(game.phase==PLAY){
   if(game.openSeat()==game.turn)animate(t.exposedX,t.exposedY);
   else animate(t.seatX(game.turn),t.seatY(game.turn));
  }
  game.autoStep();
  if(game.phase==DONE)finish();
 }
 boolean paused(){return t.sheet!=0||t.panel!=null||t.showScores||t.showHand;}
 void tap(int code,int x,int y){
  if(code<0)return;
  if(code>=100)audio(0);
  if(t.entry){if(code==GUEST){t.entry=false;event(9,0,"");}else t.note="Web testinde misafir girişi açık.";return;}
  if(t.sheet==REPLACE){if(code==QUIT){c.saved=null;start(pending);}else close();return;}
  if(t.sheet>=PROFILE){club(code);return;}
  if(t.sheet!=0){
   if(code==SAVE&&t.sheet==LEAVE&&!t.online){c.saved=game;c.savedFormat=c.format;c.savedRounds=t.rounds;menu();}
   else if(code==QUIT&&t.sheet==LEAVE){if(!t.online)c.saved=null;menu();}
   else if(code==CLOSE_SCORES)close();
   else if(code==PREV_PAGE||code==NEXT_PAGE)t.page=Math.max(0,Math.min(t.pages()-1,t.page+(code==PREV_PAGE?-1:1)));
   return;
  }
  if(t.showScores||t.showHand){if(code==CLOSE_SCORES)close();return;}
  if(t.panel!=null){
   if(code==RULES){sheet(RULES);return;}
   if(code!=APPLY&&code!=CANCEL){t.editOption(code);event(3,1,"");return;}
   if(code==APPLY){
    int[] v=t.panel;level=t.difficulty=v[0];t.direction=v[1]==0?-1:1;t.theme=t.themeIndex(v[2]);fast=t.fast=v[3]==1;sound=v[6]==1;t.effects=v[5]==1;rounds=(v[4]+1)*4;
    if(game==null)t.rounds=rounds;else game.difficulty=t.cup()?3:level;
    save();
   }
   t.panel=null;t.expanded=-1;return;
  }
  if(code==SALONS||code==FRIENDS){sheet(SALONS);event(5,code,"");return;}
  if(code==PROFILE||code==DAILY||code==STORE||code==EMOJI||code==STATS||code==REVIEW){sheet(code);return;}
  if(code>=FORMAT&&code<FORMAT+3){c.format=code-FORMAT;save();return;}
  if(code==CONTINUE&&c.saved!=null){game=c.saved;c.format=c.savedFormat;t.rounds=c.savedRounds;t.difficulty=game.difficulty;t.fast=fast||c.format==1;return;}
  if(code==SETTINGS){t.openSettings(rounds,sound);event(3,1,"");return;}
  if(code==INFO){sheet(RULES);return;}
  if(code==MENU){if(game.phase==DONE&&game.round==t.rounds)menu();else sheet(LEAVE);return;}
  if(code>=200&&code<=203){pending=code-200;if(c.saved!=null)sheet(REPLACE);else start(pending);return;}
  if(game==null)return;
  if(code==SCORE||code==OPEN_HAND){t.showScores=code==SCORE;t.showHand=code==OPEN_HAND;event(3,1,"");return;}
  if(t.online){if(code==NEXT&&game.phase==DONE)menu();else if(game.humanTurn()){int action=game.onlineAction(code);if(action>=0)event(4,action,"");}return;}
  if(code==NEXT&&game.phase==DONE){if(game.round>=t.rounds)start(game.mode);else{game.deal();deal();}return;}
  if(!game.humanTurn())return;
  if(code>=320&&game.phase==TRUMP)game.choose(code-320);
  else if(code>=300&&game.phase==BID)game.call(code-300);
  else if(code==BURY_NOW&&game.phase==BURY&&game.selected.size()==4)game.bury();
  else if(code<52&&game.phase==BURY){if(!game.selected.remove(Integer.valueOf(code))&&game.selected.size()<4)game.selected.add(code);}
  else if(code<52&&game.phase==PLAY&&game.playFromTouch(y<600?2:0,code))animate(x,y);
 }

 void club(int k){
  if(t.configure(k))return;
  if(k==CREATE){sheet(ONLINE);event(5,t.roomType,"");return;}
  if(k==SIT||k==SIT+1){String id=t.desks.get(t.offset+k-SIT).id;sheet(ONLINE);event(5,SIT,id);return;}
  if(k==LOBBY)sheet(ONLINE);
  if(k==CLOSE_SCORES){if(t.sheet==ROOM)menu();else if(t.sheet==ONLINE)sheet(SALONS);else close();return;}
  if(k>=HALL&&k<HALL+3){t.hall=k-HALL;sheet(ONLINE);return;}
  if(k>=CLAIM&&k<CLAIM+3){if(c.claim(k-CLAIM)){audio(3);t.note="Ödül hesabına eklendi.";}save();return;}
  if(k>=BUY&&k<BUY+6){
   int i=k-BUY;
   if(!c.buy(i))t.note="Bu ürün için altın yetersiz.";
   else{if(i>=4)t.theme=i-1;t.note=Club.ITEMS[i]+" seçildi.";audio(3);save();}
   return;
  }
  if(k>=SEND&&k<SEND+6){
   String m=Club.EMOTES[k-SEND];close();
   if(t.online)event(4,-1,m);else react(c.name+"  "+m);return;
  }
  if(k==FILL||k==PAIR||k==OPPOSE||k>=LEVEL&&k<LEVEL+4){
    if(k==FILL)event(5,k,(t.partners?"1":"0")+t.botLevel);
    else if(k>=LEVEL)t.botLevel=k-LEVEL;else t.partners=k==PAIR;
    return;
  }
  event(5,k,k==COPY_ID?(t.sheet==ROOM?t.roomInfo:t.playerId):k==RENAME?c.name:""+t.hall);
 }
 void react(String msg){t.chat=t.reaction=msg;event(3,5,"");}
 static class Read{
  String s;int i;
  Read(String v){s=v;}
  int n(){int b=s.charAt(i++);return b==255?-1:b;}
  String text(){int end=n()*256+n()+i;StringBuilder b=new StringBuilder();while(i<end){int v=n();if(v>=224)v=(v&15)<<12|(n()&63)<<6|(n()&63);else if(v>=192)v=(v&31)<<6|(n()&63);b.append((char)v);}return b.toString();}
  ArrayList<Integer> list(){ArrayList<Integer> a=new ArrayList<>();for(int z=n();z>0;z--)a.add(n());return a;}
 }
 void packet(String raw,boolean fresh){
  Read r=new Read(raw);t.roomInfo=r.text();r.n();String m=r.text();if(!m.isEmpty())react(m);r.i+=4;
  int phase=r.n();boolean extended=phase==9;
  Game g=new Game(extended?r.n():0);
  if(extended){
   g.limit=r.n();g.round=r.n();
   for(int z=r.n();z>0;z--){
    int[] row=new int[g.total.length];
    for(int j=0;j<row.length;j++){int v=r.n();row[j]=v>127?v-256:v;g.total[j]+=row[j];}
    g.history.add(row);
   }
   for(int c:r.list())g.received|=1L<<c;
   phase=r.n();
  }
  g.phase=Game.Phase.values()[phase];g.turn=r.n();g.owner=r.n();g.trump=r.n();g.bid=r.n();g.broken=r.n()==1;
  t.names=new String[4];
  for(int i=0;i<g.n;i++){t.names[i]=r.text();g.calls[i]=r.n();g.taken[i]=r.n();g.hands.set(i,r.list());}
  g.table=r.list();g.seats=r.list();
  for(int k=r.n();k>0;k--){g.last=r.list();g.lastSeats=r.list();g.lastWinner=r.n();g.tricks.add(new Game.Trick(g));}
  if(!extended&&g.phase==DONE){g.total=new int[]{g.score(0),g.score(1)};g.history.add(g.total.clone());}
  if(!fresh&&game!=null&&game.phase==BURY)g.selected=game.selected;
  if(!t.online||game==null||game.round!=g.round){close();t.online=true;t.rounds=g.limit;deal();}
  if(fresh&&g.table.size()>0&&(game==null||game.table.size()<g.table.size())){
   int p=g.seats.get(g.seats.size()-1);animate(p==1?61:p==3?439:250,p==0?823:p==2?234:380);
  }
  game=g;
  if(t.showHand&&g.openSeat()<0)t.showHand=false;
  if(g.phase==DONE){g.total=new int[]{g.score(0),g.score(1)};g.history.add(g.total.clone());if(fresh)finish();}
 }
 int handle(int op,int a,int b,String s){
  switch(op){
   case 0:day=a;restore(s);t.entry=b==1;break;
   case 1:t.age=t.effects?a:5000;t.dealAge=t.effects?b:5000;t.flight=Table.travel(t.playAge,t.fast);t.draw(game,this);break;
   case 2:t.playAge=t.effects?a:5000;t.resultAge=t.effects?b:5000;break;
   case 3:t.arrive=t.effects?Math.max(.04f,1-a/285f):1;t.shine=paused()&&t.effects?Table.clamp(b/520f):1;break;
   case 4:t.reactionAge=a;break;
   case 5:return t.hit(a,b);
   case 6:t.hover=a;break;
   case 7:tap(Integer.parseInt(s),a,b);break;
   case 8:step();break;
   case 9:return game==null||paused()||t.online||game.phase==DONE||game.humanTurn()?0:game.phase==TRICK?(t.fast?830:1380):t.fast?395:780;
   case 10:packet(s,a==1);break;
   case 11:t.note=s;break;
   case 12:if(!s.isEmpty()){c.name=s;save();}break;
   case 13:t.playerId=s;break;
   case 14:if(t.hall>=0){t.openTables[a]=b;t.freeSeats[a]=Integer.parseInt(s);t.countsLoaded=true;}break;
   case 15:t.inviteReady=a==1;t.partners=true;t.botLevel=level;t.cloudRoom=true;t.roomInfo=s;t.roomLabel=b==1?t.hallName()+" • Açık oda":"Özel oda";sheet(ROOM);break;
   case 16:t.chat=s;t.seconds=a;break;
   case 17:close();t.online=false;game=null;menu();sheet(ONLINE);t.note=s;break;
   case 18:return t.effects?1:0;
   case 19:audio(3);break;
   case 20:return t.online?1:0;
   case 21:return t.sheet;
   case 22:c.today(a);break;
   case 23:close();react(s);break;
   case 24:return t.theme;
   case 25:return c.coins;
   case 26:return c.owned;
   case 27:return c.deck;
   case 28:return t.inviteReady?1:0;
   case 29:return t.partners?1:0;
   case 30:return t.botLevel;
   case 31:host=new Host(b%10,Game.rounds(b/10));host.game.difficulty=a;break;
   case 32:return host.action(a,b);
   case 33:host.publish(a,s);break;
   case 34:return host.game.phase==DONE?(host.game.complete()?-2:-3):host.game.phase==TRICK?-1:host.game.controller();
   case 35:return game==null?-1:game.phase.ordinal();
   case 36:return t.fast?1:0;
   case 37:t.returnCode=s;break;
   case 38:return t.hall;
   case 39:if(t.sheet==ROOM)t.inviteReady=false;break;
   case 40:if(t.sheet==ROOM)t.inviteReady=true;break;
   case 42:return t.roomMode;
   case 43:return t.roomRounds;
   case 44:t.desks.clear();t.offset=0;sheet(BROWSE);break;
   case 45:case 46:{
    String[] pieces=s.split("\n",6);
    Desk desk=new Desk(pieces[0],a,b);
    for(int i=1;i<pieces.length&&i<=4;i++)desk.seats[i-1]=pieces[i];
    if(op==45)t.desks.add(desk);else t.waiting=desk;
    break;
   }
   case 41:if(t.sheet==ROOM)close();break;
  }
  return 0;
 }

 Host host;
 static final class Host {
  Game game;String[] names={"","","",""};
  Host(int mode,int rounds){game=new Game(mode);game.limit=rounds;}
  int action(int p,int code){
   if(game.complete())return 0;
   if(p==-1){if(game.phase==DONE)game.deal();else game.step();return 1;}
   return game.act(p,code)?1:0;
  }
  void publish(int version,String data){
   String[] a=data.split("\n",6);
   for(int j=0;j<4;j++)names[j]=a[j+1];
   for(int i=0;i<game.n;i++)try{
    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
    DataOutputStream out=new DataOutputStream(bytes);
    out.writeUTF(a[0]);out.writeByte(4);out.writeUTF(a[5]);out.writeInt(version);
    game.packet(out,i,names);out.flush();
    StringBuilder b=new StringBuilder();
    for(byte v:bytes.toByteArray())b.append((char)(v&255));
    event(10,i,b.toString());
   }catch(IOException ignored){}
  }
 }
}
