package com.fahricaneker.batak;
import java.util.*;
import static com.fahricaneker.batak.Game.*;
import static com.fahricaneker.batak.Game.Phase.*;

final class Table {
    interface Art {
        void rect(float x,float y,float w,float h,float r,int a,int b);
        void oval(float x,float y,float w,float h,int color);
        void text(String s,float x,float y,float size,int color,boolean serif);
        void push(float x,float y,float angle,float scale);
        void pop();
        default void tilt(float x,float y,float angle){}
        default void photo(int index,float x,float y,float size){}
        default void light(float x,float y,float r,int color){}
        default void rim(float x,float y,float w,float h,float r,int color,float weight){}
    }
    static final int CREAM=0xfffff5dc,GOLD=0xffffda8b,DARK=0xff0b1c2c,RED=0xffcf173d,
        LIGHT=0xfffaf9f2,INK=0xff142033,PALE=0xffbadbd3;
    static final int[][] COLORS={{0xff159775,0xff033633},{0xff266ba6,0xff071e4b},{0xffab4262,0xff42142c},{0xffaa6c3b,0xff391b10},{0xffa78439,0xff221b10}};
    static final int MENU=100,INFO=101,SETTINGS=102,SCORE=103,NEXT=104,BURY_NOW=105,CLOSE_SCORES=106,OPEN_HAND=107;
    static final String[] LABEL={"Eşli İhaleli","İhaleli","Koz Maça","Gömmeli"};
    static final String[] DESC={"4 kişi   •   İkişerli takımlar","4 kişi   •   5’ten açılır","4 kişi   •   Sabit koz","3 kişi   •   4 kapalı kart"};
    static final class Hit {
        final float x,y,w,h,angle;final int code;
        Hit(float x,float y,float w,float h,float angle,int code){
            this.x=x;this.y=y;this.w=w;this.h=h;this.angle=angle;this.code=code;
        }
        boolean contains(float a,float b){
            double t=Math.toRadians(angle),dx=a-x,dy=b-y;
            return Math.abs(dx*Math.cos(t)+dy*Math.sin(t))<=w/2&&Math.abs(dy*Math.cos(t)-dx*Math.sin(t))<=h/2;
        }
    }
    final ArrayList<Hit> hits=new ArrayList<>();
    int hit(float x,float y){
        for(int i=hits.size()-1;i>=0;i--)if(hits.get(i).contains(x,y))return hits.get(i).code;
        return -1;
    }
    Art a;
    Game g;
    String[] names=Game.NAMES;
    int theme,rounds=4,hover=-1;
    boolean fast;
    float flight=1,arrive=1,originX,originY;
    void box(float x,float y,float w,float h,float r,int c){a.rect(x,y,w,h,r,c,c);}
    void txt(String s,float x,float y,float size,int color){a.text(s,x,y,size,color,false);}
    void title(String s,float x,float y,float size,int color){a.text(s,x,y,size,color,true);}
    float age=5000,dealAge=5000,playAge=5000,resultAge=5000;
    boolean effects=true;
    int difficulty=1,direction=-1;
    static float clamp(float x){return Math.min(1,Math.max(0,x));}
    static float ease(float x){float t=1-clamp(x);return 1-t*t*t;}
    static int fade(int c,float f){return (c&0xffffff)|((int)(clamp(f)*255)<<24);}
    void star(float x,float y,float k){
        if(!(k>0))return;
        a.light(x,y,k*2,0x99ffcc52);
        a.oval(x,y,k*2,k*.21f,0xffffefaf);a.oval(x,y,k*.21f,k*2,0xfffffada);
    }
    void accent(float x,float y,float w){
        box(x-w*.29f,y,w*.42f,1,1,0x99e8b56b);box(x+w*.29f,y,w*.42f,1,1,0x99e8b56b);
        txt("♦",x,y,18,GOLD);
    }
    void button(float x,float y,float w,float h,String s,int code,boolean accent){
        float r=Math.min(h*.47f,20);
        box(x,y+4,w,h,r,0x65020c16);
        a.rect(x,y,w,h,r,accent?0xffffedac:0xff284457,accent?0xffe29c35:0xff0b192b);
        a.rim(x,y,w-2,h-2,r,accent?0xffffe6a0:0x8ebdccca,1.3f);
        box(x,y-h/2+2,w-2*r,1,1,0x33ffffff);
        txt(s,x,y-1,code>=300&&code<400?22:18,accent?0xff432709:CREAM);
        hits.add(new Hit(x,y,w,h,0,code));
    }
    void felt(){
        int[] c=COLORS[theme];
        a.rect(250,500,500,1000,0,0xff091627,0xff06101d);
        if(g==null||g.phase==DONE){
            a.light(250,220,435,c[0]);
            a.light(485,770,350,0x4a22627f);
            for(int i=0;i<42;i++){
                float x=(i*197)%500,y=(i*i*79+11)%960;
                a.oval(x,y,3,3,0x3becc879);
            }
            return;
        }
        a.rect(250,389,526,570,162,0xff704425,0xff3d2115);
        a.rim(250,389,519,562,160,0xffe7ae5b,2);
        a.rim(250,389,512,555,157,0xffad713c,3);
        a.rect(250,389,498,541,151,0xff000f1c,c[1]);
        a.rim(250,389,498,541,151,0xffecbf77,2);
        a.rect(250,390,480,521,145,c[1],c[1]);
        a.light(250,389,242,c[0]);
        if(theme==3)for(int i=0;i<32;i++)a.rim(250,165+i*14,320+64*(float)Math.sin(i),5+i%7,8,0x28eaa358,1);
        if(theme==4)for(int i=0;i<14;i++)star(74+i*27,537+12*(i%2),4);
        a.rim(250,390,449,488,135,0x4bc8c687,1.4f);
        a.rim(250,390,439,478,130,0x20f1e2a1,1);
        for(int i=0;i<28;i++)for(int j=0;j<22;j++){
            float x=41+i*15+(j%2)*7,y=176+j*20;
            if(Math.abs(x-250)<136||Math.abs(y-390)<150)a.oval(x,y,2,2,0x0effffff);
        }
        a.light(250,830,265,0x4b164d61);
    }
    void portrait(int p,float x,float y,float d,boolean active){
        if(active)a.light(x,y,d*.92f,0xcaffb947);
        a.oval(x,y+3,d+10,d+10,0x88020914);
        a.oval(x,y,d+9,d+9,active?GOLD:0xff9caea9);
        a.oval(x,y,d+5,d+5,0xff0a1421);
        a.photo(p,x,y,d);
        if(active){
            float t=effects?clamp(age/1050):0;
            a.rim(x,y,d+11+22*t,d+11+22*t,100,fade(GOLD,.8f*(1-t)),2);
            star(x+d*.35f,y-d*.35f,8);
        }
    }
    void card(int id,float x,float y,float angle,float scale,boolean bright,boolean chosen){
        a.push(x,y,angle,scale);
        box(2,6,96,133,10,0x3a000000);
        box(1,3,94,132,8,0x6c000000);
        if(chosen)a.light(0,0,100,0xe6ffd456);
        if(chosen)box(0,0,99,137,10,0xffffc354);
        box(0,0,92,130,8,0xff918b7a);
        a.rect(0,0,90,128,7,0xffffffff,new int[]{0xfff4f2ee,0xffffe4ed,0xffdae8ff,0xffffe6ae}[club.deck]);
        int suit=id/13,rank=id%13,col=suit%2==0?INK:RED;
        String s=SUITS[suit];
        for(int i=0;i<2;i++){
            a.push(0,0,i*180,1);
            txt(RANKS[rank],-30,-48,rank==8?22:27,col);
            txt(s,-30,-24,25,col);
            a.pop();
        }
        if(rank==12){
            a.rim(0,0,49,69,25,0xffd6af65,1.4f);
            txt(s,0,0,49,col);
            txt("♦",0,-44,13,0xffad7d33);txt("♦",0,44,13,0xffad7d33);
        }
        else if(rank>=9){
            box(0,0,38,91,3,0xffc19346);
            box(0,0,35,88,2,rank==10?0xff793753:0xff203e68);
            for(int i=0;i<2;i++){
                a.push(0,0,i*180,1);
                a.oval(0,-18,29,29,0xfff3d99f);
                a.photo(rank==10?3:rank==11?2:0,0,-18,26);
                for(int z=-1;z<=1;z++)box(z*7,-35-Math.abs(z)*2,5,8,1,GOLD);
                box(0,-32,21,4,1,GOLD);
                a.pop();
            }
            a.oval(0,0,20,20,LIGHT);txt(s,0,0,17,col);
        }else{
            int num=rank+2,rows=num<=3?num:num<=5?2:num<=8?3:4;
            for(int j=0;j<rows;j++){
                float dy=(j/(float)(rows-1)-.5f)*82;
                if(num<4)txt(s,0,dy,23,col);
                else {txt(s,-11,dy,19,col);txt(s,11,dy,19,col);}
            }
            if(num>=5&&num%2==1)txt(s,0,num==7?-20:0,18,col);
            if(num==8||num==10){txt(s,0,-23,16,col);txt(s,0,23,16,col);}
        }
        if(!bright)box(0,0,91,129,7,0x5408152a);
        a.pop();
    }
    void back(float x,float y,float angle,float scale){
        deckBack(x,y,angle,scale,club.deck);
    }
    void deckBack(float x,float y,float angle,float scale,int style){
        a.push(x,y,angle,scale);
        box(1,3,58,82,5,0x69000000);box(0,0,57,80,5,CREAM);
        box(0,0,52,75,4,0xff1b3050);box(0,0,46,69,3,0xffdfb573);
        box(0,0,44,67,3,INKS[style]);
        for(int i=-1;i<=1;i++)for(int j=-2;j<=2;j++)txt("♦",i*14,j*13,11,0x55ffd091);
        txt(new String[]{"♦","♥","♠","♛"}[style],0,0,32,GOLD);
        a.pop();
    }
    Club club=new Club();
    static final int PROFILE=501,DAILY=502,STORE=503,ONLINE=504,CONTINUE=505,PHOTO=506,RENAME=507,
        GOOGLE=508,AD=509,FORMAT=510,CLAIM=520,BUY=530,EMOJI=540,SEND=550,SAVE=560,HOST=561,
        JOIN=562,RANDOM=563,RANK=564,CHAT=565,BUYVIP=566,PACK=567,ROOM=568,TR=569,PRIVATE=570,INVITE=571;
    static final int PUBLIC=572,LOBBY=573,FRIENDS=574,ADD_FRIEND=575,ASK=576,COPY_ID=577;
    String playerId="",roomLabel="";
    boolean internet,cloudRoom,inviteReady,partners;
    int seconds=-1,botLevel;
    String returnCode="";
    static final int RETURN_ROOM=617;
    static final int FILL=610,PAIR=611,OPPOSE=612,LEVEL=613;
    static final String[] FORMATS={"Klasik","Hızlı","Turnuva"};
    static final int[] INKS={0xff213e63,0xff922442,0xff131831,0xff704023};
    String note="",roomInfo="",chat="",reaction="",account="",premiumText="";
    String[] ranking={};
    int speaker;
    float reactionAge=3000;
    boolean online,connected,adsReady,loginReady;
    boolean cup(){return !online&&club.format==2;}
    String stage(){return g.round<=2?"Çeyrek final":g.round<=4?"Yarı final":"Final";}
    void service(float y,float w,String label,int code,boolean ready){
        if(ready)button(250,y,w,53,label,code,false);
        else{
            box(250,y,w,51,16,0xb8071422);
            txt(label,250,y-8,16,0xffadc4cd);
            txt("Bağlı değil",250,y+12,12,0xff9daab4);
        }
    }
    static final int GUEST=580, FACEBOOK=581, SALONS=582, HALL=590;
    static final String[] HALLS={"Eşli","İhaleli","Koz Maça","Gömmeli"};
    int hall;
    final int[] freeSeats=new int[4],openTables=new int[4];
    boolean entry,guest,facebookReady,countsLoaded;
    String hallName(){return HALLS[hall];}
    void timber(float x,float y,float w,float h){
        box(x,y+6,w,h,22,0x81050d0f);
        a.rect(x,y,w,h,22,0xffac5d2b,0xff4f2116);
        a.rim(x,y,w-2,h-2,22,0xffedb764,2);
        a.rect(x,y,w-13,h-13,17,0xff64361f,0xff301811);
        a.rim(x,y,w-14,h-14,17,0xffab6631,1);
    }
    void glowButton(float x,float y,float w,float h,String label,int code,int top,int bottom,int color){
        box(x,y+5,w,h,16,0x9207151b);
        a.rect(x,y,w,h,16,top,bottom);
        a.rim(x,y,w-2,h-2,15,0x88fff8cd,1.6f);
        txt(label,x,y,20,color);hits.add(new Hit(x,y,w,h,0,code));
    }
    void welcome(){
        a.rect(250,500,500,1000,0,0xff0d4339,0xff041b20);
        a.light(250,312,395,0xff16805f);
        for(int i=0;i<60;i++)a.oval((i*139)%500,(i*241)%1000,3,3,0x54e1c480);
        float f=ease(age/500);
        for(int i=-2;i<=2;i++)card(new int[]{24,38,12,25,51}[i+2],250+i*52*f,208+i*i*10,17*i*f,1.04f,true,false);
        timber(250,315,364,116);
        title("BATAK",250,303,62,GOLD);
        txt("D Ö R T    M A S A",250,350,15,CREAM);
        accent(250,420,264);
        glowButton(250,509,375,76,"Misafir olarak oyna",GUEST,0xffffdf88,0xffdd8a2d,0xff381b0a);
        glowButton(250,608,375,76,"Google ile giriş",GOOGLE,0xffffffff,0xffe6eeef,INK);
        glowButton(250,707,375,76,facebookReady?"Facebook ile giriş":"Facebook  •  Hazırlanıyor",FACEBOOK,0xff3869b0,0xff1a4079,LIGHT);
        txt(note,250,793,note.length()>39?15:17,GOLD);
        txt("Misafir olarak çevrimdışı da oynayabilirsin.",250,851,16,CREAM);
        txt("İlerlemen bu cihazda saklanır.",250,881,16,PALE);
        accent(250,935,190);
    }
    void menu(){
        if(entry){welcome();return;}
        a.rect(250,500,500,1000,0,0xff083128,0xff041921);
        a.light(247,461,421,0xff166445);
        timber(250,85,468,133);
        portrait(0,79,84,74,false);
        txt(club.name,203,61,20,CREAM);
        txt("★ "+club.level()+"  •  "+club.xp+" XP",203,93,15,GOLD);
        box(204,117,127,7,4,0xff271309);
        float progress=127*(club.xp%250)/250f;
        if(progress>0)box(140.5f+progress/2,117,progress,7,4,0xff79e6af);
        hits.add(new Hit(158,86,280,129,0,PROFILE));
        button(383,61,151,51,"♦ "+club.coins+"  +",STORE,true);
        txt("Profilim  ›",382,113,16,CREAM);hits.add(new Hit(383,114,151,46,0,PROFILE));
        glowButton(250,205,449,72,"Online oyna   •   Oyun seç  ›",SALONS,0xff24ac78,0xff086451,CREAM);
        for(int i=0;i<3;i++)button(99+151*i,293,143,54,FORMATS[i],FORMAT+i,club.format==i);
        txt(club.format==2?"Eleme   •   2 + 2 + 4 dağıtım   •   Çok zor":club.format==1?"Botlarla tek dağıtım   •   Hızlı":"Botlarla   •   "+rounds+" dağıtım   •   "+LEVELS[difficulty],250,350,17,CREAM);
        int[] hi={0xff22935d,0xffb85c2f,0xff317dbb,0xff8a508b};
        int[] lo={0xff0a3c31,0xff5f2514,0xff09284e,0xff3a1540};
        for(int i=0;i<4;i++){
            float x=136+i%2*228,y=469+i/2*193;
            timber(x,y,216,181);
            a.rect(x,y-20,199,124,13,hi[i],lo[i]);
            a.light(x,y-40,66,0x59ffdd7b);
            if(i==0){txt("♠",x-16,y-47,52,GOLD);txt("♠",x+15,y-47,52,GOLD);}
            else if(i==1)txt("♦",x,y-48,61,GOLD);
            else if(i==2)txt("♠",x,y-48,62,GOLD);
            else for(int j=-1;j<=1;j++)deckBack(x+j*20,y-44+Math.abs(j)*3,16*j,.64f,3);
            txt(LABEL[i],x,y+4,22,LIGHT);
            txt(new String[]{"2’ye 2   •   8’den","4 kişi   •   5’ten","4 kişi   •   Sabit koz","3 kişi   •   4 kart"}[i],x,y+27,14,CREAM);
            txt("▶   OYNA",x,y+63,17,GOLD);
            hits.add(new Hit(x,y,216,181,0,200+i));
        }
        if(club.saved!=null)button(250,797,448,58,"Devam et   •   "+LABEL[club.saved.mode],CONTINUE,true);
        else button(250,797,448,58,"Arkadaşlarım   •   Davetler",FRIENDS,false);
        button(99,877,144,56,"Ödüller",DAILY,true);
        button(250,877,141,56,"Mağaza",STORE,false);
        button(401,877,144,56,"Ayarlar",SETTINGS,false);
        button(99,947,144,54,"Kurallar",INFO,false);
        button(250,947,141,54,"Profil",PROFILE,false);
        button(401,947,144,54,"İstatistikler",STATS,false);
    }
    void profile(){
        int total=0,wins=0;
        for(int[] stat:stats){total+=stat[0];wins+=stat[1];}
        timber(250,498,463,890);
        title("PROFİL",250,115,31,CREAM);
        glowButton(427,114,58,53,"×",CLOSE_SCORES,0xffdc5b38,0xff97221a,CREAM);
        portrait(0,116,237,109,false);
        button(116,320,137,45,"Fotoğraf",PHOTO,false);
        txt(club.name,312,190,24,CREAM);
        txt("★  Seviye "+club.level()+"   •   "+club.cups+" kupa",312,232,18,GOLD);
        txt("♦ "+club.coins+" altın   •   "+club.xp+" XP",312,270,17,LIGHT);
        button(312,320,193,45,"İsim değiştir",RENAME,false);
        String[] fields={"Kazanma oranı","Kazanılan maç","Toplam maç","Sonraki seviyeye"};
        String[] vals={total==0?"—":"%"+Math.round(100.0*wins/total),""+wins,""+total,(250-club.xp%250)+" XP"};
        for(int i=0;i<4;i++){
            int y=391+56*i;
            txt(fields[i],167,y,18,GOLD);box(365,y,136,46,10,0x880f0805);txt(vals[i],365,y,21,CREAM);
        }
        txt("Ortak birincilikler galibiyet sayılır.",250,604,15,0xffe5c5a1);
        for(int i=0;i<4;i++){
            float x=150+i%2*199,y=658+i/2*57;
            boolean ok=(club.medals&(1<<i))!=0;
            box(x,y,191,48,14,ok?0xff875329:0xff2b140d);
            txt((ok?"★ ":"☆ ")+Club.MEDALS[i],x,y,16,ok?GOLD:0xffdab591);
        }
        if(!playerId.isEmpty())button(250,783,373,53,"Kodum  "+playerId+"  •  Kopyala",COPY_ID,false);
        else txt("Bu cihazdaki istatistikler",250,780,17,CREAM);
        txt(note,250,830,15,GOLD);
        button(250,880,361,57,guest||account.isEmpty()?"Google ile bağlan":"Oturumu kapat",GOOGLE,true);
    }
    static final int SETUP=700,BROWSE=701,CREATE=702,MODE_PICK=710,LIMIT_PICK=720,SIT=730,LEFT_PAGE=735,RIGHT_PAGE=736;
    static final int[] LENGTHS={1,4,8,12};
    int roomMode,roomRounds=1,roomType=PUBLIC,offset;
    static class Desk {
        String id;
        int mode,rounds;
        String[] seats={"","","",""};
        Desk(String code,int m,int r){id=code;mode=m>=0&&m<=3?m:0;rounds=Game.rounds(r);}
        int cap(){return mode==3?3:4;}
    }
    Desk waiting=new Desk("",0,1);
    ArrayList<Desk> desks=new ArrayList<>();
    boolean configure(int k){
        if(k==PUBLIC||k==PRIVATE){roomType=k;roomMode=hall;roomRounds=4;sheet=SETUP;return true;}
        if(sheet==SETUP&&k>=MODE_PICK&&k<MODE_PICK+4){roomMode=k-MODE_PICK;return true;}
        if(sheet==SETUP&&k>=LIMIT_PICK&&k<LIMIT_PICK+4){roomRounds=LENGTHS[k-LIMIT_PICK];return true;}
        if(sheet==BROWSE&&(k==LEFT_PAGE||k==RIGHT_PAGE)){offset=Math.max(0,Math.min((desks.size()-1)/2*2,offset+(k==LEFT_PAGE?-2:2)));return true;}
        if((sheet==BROWSE||sheet==SETUP)&&k==CLOSE_SCORES){sheet=ONLINE;return true;}
        return false;
    }
    void setup(){
        title(roomType==PUBLIC?"Açık masa kur":"Özel masa kur",250,139,32,GOLD);
        txt(roomType==PUBLIC?"Herkes katılabilir":"Sadece oda koduyla veya davetle",250,191,17,PALE);
        for(int i=0;i<4;i++){
            int x=148+204*(i%2),y=301+125*(i/2);
            boolean on=i==roomMode;
            a.rect(x,y,191,111,17,on?0xff267958:0xff233e51,on?0xff0b4239:0xff091725);
            a.rim(x,y,189,109,17,on?GOLD:0xff526b7d,on?3:1);
            txt(SUITS[i],x,y-29,28,on?GOLD:PALE);
            txt(LABEL[i],x,y+4,19,CREAM);
            txt(i==0?"2 × 2":i==3?"3 kişi":"4 kişi",x,y+31,15,PALE);
            hits.add(new Hit(x,y,191,111,0,MODE_PICK+i));
        }
        txt("Maç kaç dağıtım sürsün?",250,541,21,GOLD);
        for(int i=0;i<4;i++)button(103+98*i,606,88,61,""+LENGTHS[i],LIMIT_PICK+i,roomRounds==LENGTHS[i]);
        txt("Her dağıtım "+(roomMode==3?16:13)+" el   •   Toplam "+(roomRounds*(roomMode==3?16:13))+" el",250,676,18,PALE);
        button(250,773,366,72,"Masayı aç",CREATE,true);
        button(250,868,235,55,"Geri",CLOSE_SCORES,false);
    }
    void miniature(Desk d,int y){
        a.rect(250,y,323,143,71,0xffba7531,0xff492814);
        a.rim(250,y,322,141,71,GOLD,2);
        a.rect(250,y,309,130,65,0xff146c54,0xff052f2a);
        a.rim(250,y,289,114,58,0x678edcbc,1);
        txt(LABEL[d.mode],250,y-15,19,CREAM);
        txt(d.rounds+" dağıtım",250,y+11,16,GOLD);
        for(int i=0;i<d.cap();i++){
            int x=i==1?93:i==3||i==2&&d.mode==3?407:250;
            int cy=y+(i==0?53:i==2&&d.mode!=3?-85:-15);
            String seat=d.seats[i];
            if(seat.length()>1)portrait(4+(seat.charAt(0)&3),x,cy,45,false);
            else{a.oval(x,cy,50,50,0xff102735);a.rim(x,cy,48,48,24,PALE,1);txt("+",x,cy,26,PALE);}
            box(x,cy+32,104,25,9,0xff091927);
            txt(seat.length()>1?seat.substring(1,Math.min(9,seat.length())):"Boş",x,cy+32,15,seat.length()>1?GOLD:PALE);
        }
    }
    void browse(){
        title(hallName()+" • Masalar",250,115,26,GOLD);
        if(desks.isEmpty()){
            miniature(new Desk("",0,4),345);
            box(250,345,170,59,14,0xff104d40);
            txt("Masa bekleniyor",250,345,18,PALE);
            txt("Bu türde açık masa yok.",250,522,20,CREAM);
            txt("İlk masayı sen kur.",250,560,18,GOLD);
        }
        for(int k=0;k<2&&offset+k<desks.size();k++){
            Desk d=desks.get(offset+k);int y=272+k*290;
            miniature(d,y);
            txt("#"+d.id,148,y+124,17,PALE);
            button(349,y+124,176,48,"Katıl",SIT+k,true);
        }
        if(offset>0)button(95,767,90,48,"‹",LEFT_PAGE,false);
        if(offset+2<desks.size())button(405,767,90,48,"›",RIGHT_PAGE,false);
        button(250,767,192,48,"Yenile  •  "+desks.size(),LOBBY,false);
        button(141,860,174,58,"Geri",CLOSE_SCORES,false);
        button(341,860,203,58,"+ Masa kur",PUBLIC,true);
    }
    void salons(){
        a.rect(250,500,500,1000,0,0xff0c3034,0xff06111f);
        a.light(250,280,422,0x70208c72);
        a.rim(250,500,474,965,29,0x99e6bf7a,1.5f);
        txt("♦   D Ö R T   M A S A   ♦",250,64,15,GOLD);
        title("Online oyun",250,111,36,CREAM);
        accent(250,154,240);
        int[] hi={0xff167458,0xffa24035,0xff285d9c,0xff75478f};
        int[] lo={0xff07352d,0xff491622,0xff0b2146,0xff2e173f};
        String[] detail={"2 × 2   •   Takımlı","4 kişi   •   5’ten","4 kişi   •   Sabit koz","3 kişi   •   4 kapalı"};
        int[][] faces={{23,24,25},{36,37,38},{10,11,12},{49,50,51}};
        for(int i=0;i<4;i++){
            float x=141+218*(i%2),y=296+255*(i/2);
            box(x,y+6,203,239,21,0xaa020a11);
            a.rect(x,y,203,239,21,hi[i],lo[i]);
            a.rim(x,y,201,237,20,0xffe5b86a,1.8f);
            a.rim(x,y,192,228,17,0x50ffe3ab,1);
            a.light(x,y-53,85,0x71ffdb7e);
            for(int k=-1;k<=1;k++){
                if(i==3&&k<1)deckBack(x+k*28,y-56+4*k*k,k*17,.63f,3);
                else card(faces[i][k+1],x+k*28,y-56+4*k*k,k*17,.63f,true,false);
            }
            star(x-73,y-70,6);star(x+72,y-35,4);
            title(HALLS[i],x,y+15,26,CREAM);
            txt(detail[i],x,y+45,16,0xffe0ede6);
            box(x,y+83,178,42,13,0x73020918);
            String count=countsLoaded&&openTables[i]>0?openTables[i]+" masa • "+freeSeats[i]+" boş":"Masalara git";
            txt(count+"  ›",x,y+82,16,GOLD);
            hits.add(new Hit(x,y,203,239,0,HALL+i));
        }
        glowButton(250,730,415,65,"Oda koduyla katıl",INVITE,0xffffeaac,0xffe3a039,0xff442406);
        button(250,812,415,66,"Arkadaşlarım ve davetler",FRIENDS,false);
        txt(note,250,871,15,GOLD);
        button(250,918,217,53,"‹  Menüye dön",CLOSE_SCORES,false);
    }
    void hub(){
        hits.clear();box(250,500,500,1000,0,0xdb020913);
        if(sheet==PROFILE){profile();return;}
        if(sheet==SALONS){salons();return;}
        frame(500,467,874);
        if(sheet==SETUP){setup();return;}
        if(sheet==BROWSE){browse();return;}
        String title=sheet==PROFILE?"Oyuncu profili":sheet==DAILY?"Günlük ödüller":sheet==STORE?"Mağaza":sheet==ONLINE?hallName()+" Masaları":sheet==ROOM?cloudRoom?roomLabel:"Wi-Fi masası":sheet==TR?"Türkiye sıralaması":"Masa sohbeti";
        title(title,250,134,31,GOLD);accent(250,181,320);
        if(sheet==DAILY){
            txt("Bakiyen   ♦ "+club.coins+" altın",250,228,22,GOLD);
            for(int i=0;i<3;i++){
                int y=321+i*125;
                box(250,y,400,109,19,0xcc081928);
                txt(Club.TASKS[i],168,y-18,18,CREAM);
                boolean got=(club.claimed&(1<<i))!=0,ready=club.progress[i]>=Club.GOALS[i];
                txt("♦ +"+Club.PAY[i]+" altın",168,y+19,17,GOLD);
                if(!got&&ready)button(365,y,119,58,"Al",CLAIM+i,true);
                else txt(got?"✓ Alındı":club.progress[i]+" / "+Club.GOALS[i],365,y,19,PALE);
            }
            service(711,365,"Ödüllü reklam   •   +50 altın",AD,adsReady);
        }else if(sheet==STORE){
            txt("Desteler ve masalar    •    ♦ "+club.coins,250,215,18,CREAM);
            for(int i=0;i<6;i++){
                float x=150+i%2*200,y=308+i/2*137;
                box(x,y,191,127,18,0xc107192a);
                if(i<4)deckBack(x-57,y-24,-8,.61f,i);
                else a.rect(x-57,y-24,45,45,16,COLORS[i-1][0],COLORS[i-1][1]);
                txt(Club.ITEMS[i],x+22,y-24,17,GOLD);
                boolean active=i<4?club.deck==i:theme==i-1;
                button(x,y+29,161,46,active?"✓ Seçili":club.has(i)?"Kullan":"♦ "+Club.PRICE[i],BUY+i,!club.has(i)&&club.coins>=Club.PRICE[i]);
            }
            service(698,390,"Reklamsız Premium",BUYVIP,connected);
            service(760,390,"Saray destesi + VIP masa",PACK,connected);
        }else if(sheet==ONLINE){
            if(internet){
                if(account.isEmpty())button(250,235,367,60,"Google ile giriş yap",GOOGLE,true);
                else if(!playerId.isEmpty())button(250,235,366,55,"Kodum   "+playerId+"   •   Kopyala",COPY_ID,false);
                else txt("Oyuncu kodu alınıyor…",250,233,17,PALE);
                txt("Hızlı eşleşme   •   1 dağıtım",250,303,18,PALE);
                button(250,366,392,70,"Hemen eşleş",RANDOM,true);
                button(250,451,392,67,"Açık odaları gör",LOBBY,false);
                button(149,536,189,66,"Açık oda kur",PUBLIC,false);
                button(351,536,189,66,"Özel oda kur",PRIVATE,false);
                button(149,618,189,66,"Kodla katıl",INVITE,false);
                button(351,618,189,66,"Arkadaşlarım",FRIENDS,false);
                if(returnCode.isEmpty())accent(250,687,265);
                else button(250,684,377,52,"Masaya dön   •   "+returnCode,RETURN_ROOM,true);
            }else txt("Yerel ağda eşli oyun",250,351,24,GOLD);
            if(!internet||hall==0){button(149,743,189,53,"Wi-Fi kur",HOST,false);
            button(351,743,189,53,"Wi-Fi katıl",JOIN,false);}else txt(DESC[hall],250,744,18,GOLD);
        }else if(sheet==ROOM){
            if(cloudRoom&&roomInfo.matches("[0-9]{8}")){
                button(250,244,377,63,"Oda   "+roomInfo+"   •   Kopyala",COPY_ID,false);
                miniature(waiting,401);
                txt(chat,250,533,16,PALE);
                if(inviteReady){
                    if(waiting.mode==0){
                        txt("İlk katılan",111,585,16,GOLD);
                        button(233,585,116,46,"Eşim",PAIR,partners);
                        button(368,585,133,46,"Rakibim",OPPOSE,!partners);
                    }else txt("Herkes kendi adına oynar",250,584,17,GOLD);
                    txt("Bot zorluğu",250,628,15,GOLD);
                    for(int i=0;i<4;i++)button(103+i*98,666,93,45,LEVELS[i],LEVEL+i,botLevel==i);
                    button(250,730,375,55,"Bot ekle ve başlat",FILL,true);
                    button(250,791,344,46,"Arkadaş davet et",ASK,false);
                }else txt("Masa sahibi bot ekleyebilir.",250,662,18,CREAM);
                txt(seconds>=0?"Botlar "+seconds+" sn içinde katılacak":waiting.cap()+" oyuncuyla otomatik başlar",250,834,15,GOLD);
            }else{
                for(int i=0;i<4;i++)back(160+i*60,312,(i-1.5f)*13,.94f);
                txt(roomInfo,250,448,20,GOLD);
                txt(chat,250,532,18,PALE);
                txt("Dört kişi olunca maç başlar.",250,605,19,CREAM);
            }
        }else if(sheet==TR){
            for(int i=0;i<ranking.length&&i<10;i++)txt((i+1)+".   "+ranking[i],250,244+i*54,20,i<3?GOLD:CREAM);
        }else{
            txt(chat,250,245,chat.length()>26?14:17,PALE);
            for(int i=0;i<6;i++){
                int x=127+i%3*123,y=357+i/3*120;
                box(x,y,100,94,21,0xdd102333);txt(Club.EMOTES[i],x,y,41,CREAM);
                hits.add(new Hit(x,y,100,94,0,SEND+i));
            }
            if(online)button(250,617,310,67,"Mesaj yaz",CHAT,true);
            else txt("Tepkini seç",250,618,19,PALE);
        }
        txt(note,250,810,note.length()>35?14:16,GOLD);
        button(250,875,260,61,sheet==ROOM?"Masadan ayrıl":sheet==ONLINE?"Oyun türlerine dön":g==null?"Menüye dön":"Masaya dön",CLOSE_SCORES,false);
    }
    float seatX(int p){return p==0||p==2&&g.n==4?250:p==1?61:439;}
    float seatY(int p){return p==0?800:p==2&&g.n==4?171:p==g.openSeat()?255:g.partnerTurn()&&g.hands.get(2).size()>7?429:382;}
    void seat(int p){
        float x=seatX(p),y=seatY(p);
        boolean on=p==(g.phase==TRICK?g.turn:g.controller());
        boolean small=p!=2&&p==g.openSeat();
        portrait(p,x,y-(small?35:40),small?54:73,on);
        box(x,y+13,104,53,18,0xff09192a);
        a.rim(x,y+13,102,51,18,on?GOLD:0xff557284,on?2:1);
        txt(names[p]+(p==2&&g.mode==0&&!online?" • Eş":""),x,y+2,18,on?GOLD:LIGHT);
        String info=g.phase==BID?(g.calls[p]<0?"—":g.calls[p]==0?"Pas":""+g.calls[p]):g.taken[p]+" el"+(g.mode==2?" / "+g.calls[p]:"");
        txt(info,x,y+24,16,PALE);
    }
    float exposedX,exposedY;
    void openCard(int c,float x,float y,float w,float h,boolean active,boolean allowed){
        boolean up=active&&allowed&&hover==c;
        float cy=up?y-6:y;
        if(up)a.light(x,y,52,0x99ffd566);
        box(x,cy+2,w,h,6,0x88020a16);
        if(active&&allowed)box(x,cy,w+3,h+3,8,up?GOLD:0xff66f4be);
        a.rect(x,cy,w,h,6,0xffffffff,0xffe8ebe7);
        int color=c/13%2==0?INK:RED;
        int size=w<36?19:w<50?20:23;
        txt(RANKS[c%13],x,cy-h*.22f,c%13==8?size-2:size,color);
        txt(SUITS[c/13],x,cy+h*.21f,size+2,color);
        if(active&&!allowed)box(x,cy,w,h,6,0x82041323);
        if(active)hits.add(new Hit(x,y,w+4,h+3,0,allowed?c:-1));
    }
    void publicCards(){
        int p=g.openSeat();
        if(p<0)return;
        List<Integer> h=g.hands.get(p);
        int count=h.size();
        if(p==0){
            exposedX=250;exposedY=825;
            a.rim(250,837,479,298,23,0xffefc178,2);
            hits.add(new Hit(250,835,478,292,0,OPEN_HAND));
            return;
        }
        if(p==2){
            boolean playing=g.partnerTurn();
            int cols=playing?7:13;
            boolean two=count>cols;
            float cy=two?279:252;
            float high=two?132:76;
            exposedX=250;exposedY=cy;
            box(250,cy,474,high,17,0xeb081926);
            a.rim(250,cy,472,high-2,17,playing?GOLD:0xff87bca8,1.5f);
            if(!playing)hits.add(new Hit(250,cy,474,high,0,OPEN_HAND));
            else hits.add(new Hit(250,180,106,58,0,OPEN_HAND));
            List<Integer> legal=playing?g.legal():Collections.emptyList();
            for(int i=0;i<count;i++){
                int row=i/cols,len=Math.min(cols,count-row*cols);
                float dx=Math.min(64,458f/len);
                float x=250+(i%cols-(len-1)*.5f)*dx;
                float y=cy+(two?(row==0?-31:31):0);
                openCard(h.get(i),x,y,dx-(playing?7:3),two?55:60,playing,legal.contains(h.get(i)));
            }
            if(h.isEmpty())txt("Can’ın kartı kalmadı",250,cy,16,PALE);
            return;
        }
        float x=seatX(p);
        int rows=Math.max(1,(count+1)/2);
        float height=rows*40+34;
        exposedX=x;exposedY=299+height/2;
        box(x,exposedY,101,height,16,0xed081926);
        a.rim(x,exposedY,100,height-1,16,0xffcda467,1.4f);
        txt("AÇIK EL",x,314,13,GOLD);
        for(int i=0;i<count;i++){
            float cx=x+((count%2==1&&i==count-1)?0:(i%2==0?-23:23));
            openCard(h.get(i),cx,345+40*(i/2),42,37,false,true);
        }
        hits.add(new Hit(x,exposedY,103,height,0,OPEN_HAND));
    }
    static boolean leading(Game game){
        for(int score:game.total)if(score>game.total[0])return false;
        return true;
    }
    void sparkle(float x,float y,float progress){
        if(progress<=0||progress>=1)return;
        for(int i=0;i<12;i++){
            double angle=i*Math.PI/6+.2;
            float d=47+progress*(26+i%4*6);
            star(x+(float)Math.cos(angle)*d,y+(float)Math.sin(angle)*d*1.2f,
                (float)Math.sin(Math.PI*progress)*(4+i%3));
        }
    }
    void confetti(){
        if(resultAge>=2500||!effects)return;
        int[] palette={GOLD,0xffff8d7f,0xff7affd5,0xff94b9ff,LIGHT};
        for(int i=0;i<85;i++){
            float f=(resultAge-(i*97)%700)/(1250f+i%6*95);
            if(f<=0||f>=1)continue;
            float x=(137*i)%500+(float)Math.sin(f*9+i)*28;
            a.push(x,-10+1025*f*f,(i*70+f*512),1);
            box(0,0,3+i%4,11,1,palette[i%5]);a.pop();
        }
    }
    static final int REPLACE=116,LEAVE=110,QUIT=111,PREV_PAGE=112,NEXT_PAGE=113,REVIEW=114,STATS=115;
    int sheet,page;
    float shine=1;
    final int[][] stats=new int[4][3];
    void record(Game game){
        int[] row=stats[game.mode];
        if(row[0]++==0||row[2]<game.total[0])row[2]=game.total[0];
        if(leading(game))row[1]++;
    }
    static final String[][] GUIDE={
        {"Kart oynama","Kart seçimi","Parmağını kartların üzerinde gezdir.","Oynamak için kartın üstünde bırak.","Vazgeçmek için boş alana kaydır.",
        "Renk ve koz","İlk atılan renge uy. Yoksa koz at.","Mümkünse yerdeki kartı geç.","Koz kırılmadan başka rengin varsa","kozla başlayamazsın."},
        {"Eşli ihale","Sen ve Can","İhale 8’den açılır. Koz seçilince","kazananın ortağı elini açar.","İki eli de ihaleyi alan yönetir.",
        "Açık kartlar","Sen kazandıysan Can’ın sırası gelince","üstteki aydınlık kartlardan birini seç.","Can kazandıysa senin elini o oynar.","Rakibin açık eli kendi önünde kalır."},
        {"Tekli masalar","İhaleli ve Gömmeli","İhaleli 5’ten, Gömmeli 8’den açılır.","Herkes pas derse ilk oyuncu alır.","Gömmeli’de 4 kart al, 4 kart göm.",
        "Koz Maça","Herkes kendi hedefini belirler.","Koz her zaman maçadır.","İhale ve pas yoktur.","İlk hedefi söyleyen oyuna başlar."},
        {"Puanlama","Hedefini tuttur","Hedefe ulaşırsan aldığın el kadar","puan kazanırsın. Batarsan hedefin","kadar puan kaybedersin.",
        "Masayı takip et","İhaleyi alamayanın hedefi 1 eldir.","Eşli masada takımın elleri toplanır.","El geçmişinden kartları incele.","Skor tablosunda toplamları gör."}
    };
    int pages(){return sheet==RULES?GUIDE.length:sheet==REVIEW?g.tricks.size():1;}
    void frame(float y,float w,float h){
        int[] c=COLORS[panel==null?theme:themeIndex(panel[2])];
        box(250,y+6,w,h,26,0x80000913);
        a.rect(250,y,w,h,26,c[1],0xff081628);
        a.rim(250,y,w-2,h-2,25,0xffe1b96f,2);
        a.rim(250,y,w-12,h-12,21,0x55efcc8e,1);
        if(shine>0&&shine<1&&effects){
            float x=250+(shine-.5f)*(w-64);
            star(x,y-h/2+2,12*(float)Math.sin(Math.PI*shine));
        }
        a.light(250,y-h/2+66,Math.min(126,w*.45f),fade(c[0],.38f));
    }
    void sheetView(){
        hits.clear();
        box(250,500,500,1000,0,0xd9030c16);
        if(sheet==LEAVE||sheet==REPLACE){
            frame(500,450,442);
            back(220,369,-15,.74f);card(12,263,369,11,.74f,true,false);
            title(sheet==REPLACE?"Yeni maça geçilsin mi?":"Masadan ayrılıyor musun?",250,470,26,GOLD);
            txt(sheet==REPLACE?"Kayıtlı maç silinecek.":"Ayrılırsan maç sona erer.",250,522,19,CREAM);

            if(!online&&sheet==LEAVE)button(250,579,289,49,"Kaydet ve menüye dön",SAVE,false);
            button(149,655,164,58,sheet==REPLACE?"Yeni maç":"Ayrıl",QUIT,false);
            button(342,655,186,64,sheet==REPLACE?"İptal":"Devam et",CLOSE_SCORES,true);
            return;
        }
        frame(500,466,790);
        txt(sheet==STATS?"KİŞİSEL KAYITLAR":sheet==RULES?"MASA KURALLARI":LABEL[g.mode],250,164,16,PALE);
        title(sheet==RULES?GUIDE[page][0]:sheet==STATS?"İstatistikler":"El geçmişi",250,215,34,GOLD);
        accent(250,259,310);
        if(sheet==RULES){
            String[] lines=GUIDE[page];
            for(int k=0;k<2;k++){
                int y=285+k*196;
                box(250,y+91,410,182,19,0xa3061625);
                txt(lines[1+k*4],250,y+30,21,GOLD);
                for(int j=0;j<3+k;j++)txt(lines[2+k*4+j],250,y+67+29*j,17,CREAM);
            }
        }else if(sheet==STATS){
            String[] headers={"Masa","Maç","Lider","Rekor"};
            int[] xs={134,252,326,408};
            for(int i=0;i<4;i++)txt(headers[i],xs[i],311,17,PALE);
            int total=0,wins=0;
            for(int i=0;i<4;i++){
                int y=378+i*73;
                box(250,y,413,63,15,0xb4071729);
                txt(LABEL[i],xs[0],y,18,CREAM);
                for(int j=0;j<3;j++)txt(j==2&&stats[i][0]==0?"—":""+stats[i][j],xs[j+1],y,20,j==2?GOLD:LIGHT);
                total+=stats[i][0];wins+=stats[i][1];
            }
            txt(total==0?"İlk maçını bitir, rekorunu gör.":total+" maç   •   "+wins+" liderlik",250,688,21,GOLD);
            txt("Ortak birincilikler liderliğe dahildir.",250,732,16,PALE);
        }else{
            Game.Trick tr=g.tricks.get(page);
            txt("Dağıtım "+g.round+"     •     Koz  "+SUITS[g.trump],250,309,21,CREAM);
            for(int i=0;i<g.n;i++){
                int p=tr.players.get(i);
                float x=250+(i-(g.n-1)*.5f)*104;
                boolean win=p==tr.winner;
                if(win){a.light(x,476,86,0x88ffd275);a.rim(x,476,98,141,13,GOLD,3);}
                txt((i+1)+". "+names[p],x,375,17,win?GOLD:PALE);
                card(tr.cards.get(i),x,476,0,.94f,true,false);
                if(win)star(x,564,11);
            }
            box(250,622,335,62,25,0x99061a28);
            portrait(tr.winner,132,622,43,false);
            txt(tr.winner==0?"Eli sen aldın":names[tr.winner]+" eli aldı",276,622,21,GOLD);
        }
        if(sheet!=STATS){
            if(page>0)button(112,729,124,56,"‹ Önceki",PREV_PAGE,false);
            txt((page+1)+" / "+pages(),250,729,20,GOLD);
            if(page+1<pages())button(388,729,124,56,"Sonraki ›",NEXT_PAGE,false);
        }
        button(250,826,284,62,panel!=null?"Ayarlara dön":g==null?"Menüye dön":g.phase==DONE?"Sonuca dön":"Masaya dön",CLOSE_SCORES,true);
    }
    void draw(Game game,Art art){
        render(game,art);
        if(panel!=null)settingsPanel();
        if(showScores&&game!=null)scoreBoard();
        if(sheet>=PROFILE)hub();else if(sheet!=0)sheetView();
        if(game!=null&&game.phase!=DONE&&sheet==0&&panel==null&&!showScores&&!showHand){
            box(250,649,112,64,12,0x00000000);
            hits.add(new Hit(348,649,65,66,0,EMOJI));
            box(359,671,24,21,9,DARK);txt("☺",359,671,19,GOLD);
            if(reactionAge<2450){
                float y=539-(effects?15*(float)Math.sin(reactionAge/450):0);
                box(250,y,332,42,19,0xf0091623);txt(reaction,250,y,reaction.length()>26?13:17,CREAM);
            }
        }
        if(showHand&&game!=null&&game.openSeat()>=0)handSheet();
    }
    void render(Game game,Art art){
        a=art;g=game;hits.clear();felt();
        if(g==null){menu();return;}
        button(80,65,100,56,"‹ Menü",MENU,false);
        button(420,65,100,56,"Ayarlar",SETTINGS,false);
        txt(LABEL[g.mode],250,52,23,CREAM);
        txt((cup()?stage()+"   ":"Dağıtım ")+g.round+" / "+rounds,250,80,16,PALE);
        if(g.phase==DONE){results();return;}
        for(int p=1;p<g.n;p++)seat(p);
        if(g.n==3)accent(250,168,110);
        publicCards();
        box(84,155,128,59,20,0xe70b2030);
        a.rim(84,155,127,58,20,0xff617677,1);
        if(!g.tricks.isEmpty())button(84,155,141,56,"El geçmişi",REVIEW,false);
        else{
            txt(g.mode==0?"Takım puanı":"Puanın",84,143,15,PALE);
            txt(""+g.total[0],84,167,22,GOLD);
        }
        button(408,155,151,56,"Skor tablosu",SCORE,false);
        boolean mine=g.humanTurn();
        if(!g.table.isEmpty()){
            for(int i=0;i<g.table.size();i++){
                int p=g.seats.get(i);
                float x=250+(p==1?-79:p==3||p==2&&g.n==3?79:0);
                float y=p==0?493:p==2&&g.n==4?(g.openSeat()==2?347:328):413;
                drawPlayed(i,p,x,y);
            }
        }
        if(mine&&g.phase==BID)auction();
        else if(mine&&g.phase==TRUMP){
            frame(415,258,332);
            txt("Kozunu seç",250,292,25,GOLD);
            txt("İhale   •   "+g.bid+" el",250,326,17,PALE);
            for(int i=0;i<4;i++){
                int x=203+i%2*94,y=396+i/2*97;
                a.rect(x,y,81,86,13,LIGHT,0xffeadfc8);
                txt(SUITS[i],x,y-11,43,i%2==1?RED:INK);
                txt(new String[]{"Maça","Kupa","Sinek","Karo"}[i],x,y+24,15,INK);
                hits.add(new Hit(x,y,81,86,0,320+i));
            }
        }else if(mine&&g.phase==BURY){
            frame(416,259,284);
            txt("Dört kart göm",250,320,24,GOLD);
            for(int i=0;i<4;i++){
                int x=169+i*54;
                if(i<g.selected.size())openCard(g.selected.get(i),x,398,48,66,false,true);
                else a.rim(x,398,48,66,8,0x77d4ded5,2);
            }
            if(g.selected.size()==4)button(250,492,214,57,"Kartları göm",BURY_NOW,true);
            else txt((4-g.selected.size())+" kart seç",250,492,21,PALE);
        }else if(g.table.isEmpty()){
            title(LABEL[g.mode],250,385,30,0x88ffffff);
            txt(g.partnerTurn()?"Üstten kart seç":mine?"İlk kartı sen at":names[g.controller()]+" düşünüyor…",250,443,20,CREAM);
        }
        if(g.phase==PLAY||g.phase==TRICK){
            String s=g.phase==TRICK?(g.turn==0?"Eli aldın":names[g.turn]+" aldı"):g.partnerTurn()?"↑  Ortağının elini oyna":mine?"Sıra sende":g.turn!=g.controller()?names[g.controller()]+" oynuyor • "+(g.turn==0?"senin elin":names[g.turn]+" eli"):names[g.turn]+" oynuyor";
            boolean gold=mine||g.phase==TRICK;
            if(gold)a.light(250,585,87,0x48ffca55);
            a.rect(250,586,258,41,21,gold?0xffffedb4:0xff1e3942,gold?0xfff1b14b:DARK);
            txt(s,250,586,s.length()>20?16:19,gold?INK:CREAM);
            if(gold&&g.openSeat()!=1)star(109,586,7);
            if(gold&&g.openSeat()!=3)star(391,586,7);
        }
        a.rect(250,649,449,69,21,0xff20374a,0xff091526);
        a.rim(250,649,447,67,21,0xffad8c59,1.4f);
        portrait(0,342,649,40,g.humanTurn());
        box(190,649,1,37,1,0x66ffffff);box(307,649,1,37,1,0x66ffffff);
        int target=g.mode==2?g.calls[0]:g.bid;
        txt(g.mode==2?"Hedefin":g.owner<0?"İhale":"İhale • "+names[g.owner],116,636,15,PALE);
        txt(target<=0?"—":""+target,116,661,22,GOLD);
        if(g.trump>=0){box(250,649,45,46,7,LIGHT);txt(SUITS[g.trump],250,649,35,g.trump%2==1?RED:INK);}
        else txt("Koz  —",250,649,17,PALE);
        if(g.phase==PLAY||g.phase==TRICK){
            int count=g.count(0),goal=g.goal(0);
            txt((g.mode==0?"Biz":"Sen")+"  "+count+" / "+goal,416,634,16,CREAM);
            box(416,651,92,6,3,0xff3b5364);
            float w=92*clamp((float)count/goal);
            if(w>0)box(370+w/2,651,w,6,3,count>=goal?0xff72edbc:GOLD);
            txt(count>=goal?"Hedef tamam":goal-count+" el kaldı",416,667,13,count>=goal?0xff72edbc:GOLD);
        }else{
            txt("Sen",416,636,16,CREAM);txt(LEVELS[g.difficulty],416,661,15,GOLD);
        }
        hand(mine&&!g.partnerTurn());
    }
    void hand(boolean mine){
        List<Integer> h=g.hands.get(0),legal=mine&&g.phase==PLAY?g.legal():Collections.emptyList();
        int split=h.size()>7?(h.size()+1)/2:h.size();
        for(int i=0;i<h.size();i++){
            int c=h.get(i),count=i<split?split:h.size()-split;
            float step=Math.min(74,363f/Math.max(1,count-1));
            float offset=((i%split)-(count-1)*.5f)*step;
            boolean up=g.selected.contains(c)||hover==c;
            float y=(h.size()<=7?841:i<split?761:897)+offset*offset*.00027f-(up?14:0);
            boolean enabled=legal.contains(c)||mine&&g.phase==BURY;
            float f=ease((dealAge-i*24)/315f);
            if(f<=0)continue;
            float cx=250+offset*f,cy=410+(y-410)*f;
            if(f<.62f)back(cx,cy,-48*(1-f),.55f+f);
            else card(c,cx,cy,offset*.024f-48*(1-f),.5f+.51f*f,enabled||g.phase!=PLAY||g.partnerTurn()||g.openSeat()==0,up);
            if(f<.95f)continue;
            if(mine&&g.phase==BURY&&(g.received&(1L<<c))!=0){
                a.push(cx,cy,offset*.024f-48*(1-f),.5f+.51f*f);
                a.light(-25,-59,52,0x88ffc341);
                a.rim(0,0,90,128,7,0xbff5b634,2.4f);
                a.pop();
            }
            hits.add(new Hit(250+offset,y+(up?7:0),93,up?145:131,offset*.024f,enabled?c:g.openSeat()==0?OPEN_HAND:-1));
        }
    }
    void auction(){
        int min=g.minimum(),len=g.size-min+1;
        int cols=Math.min(4,len);
        int rows=(len+cols-1)/cols+(g.mode==2?0:1);
        frame(269+33*rows,263,105+66*rows);
        txt(g.mode==2?"Kaç el alırsın?":"Teklifini seç",250,254,22,GOLD);
        txt(g.mode==2?"Koz   ♠   Maça":g.owner<0?"Açılış   •   "+min+" el":names[g.owner]+"   •   "+g.bid+" el",250,288,16,PALE);
        for(int i=0;i<len;i++){
            int row=i/cols, count=Math.min(cols,len-row*cols);
            float x=250+(i%cols-(count-1)*.5f)*62;
            button(x,341+row*66,56,56,""+(min+i),300+min+i,false);
        }
        if(g.mode!=2)button(250,341+((len+cols-1)/cols)*66,170,53,"Pas",300,true);
    }
    void results(){
        boolean end=g.round>=rounds;
        boolean won=end&&leading(g);
        title(cup()&&end?(won?"Kupa senin!":"Elendin"):won?(g.mode==0?"Takımın lider":"Lidersin!"):end?"Maç bitti":"Dağıtım bitti",250,234,38,GOLD);
        accent(250,286,255);
        if(won){star(91,232,10);star(409,232,10);}
        int best=g.total[0];for(int t:g.total)best=Math.max(best,t);
        for(int i=0;i<g.total.length;i++){
            int y=344+i*96;
            box(250,y,430,76,15,0xdb0b2528);
            String name=g.mode==0?(i==0?"Biz":"Rakip"):names[i];
            txt((g.total[i]==best?"★  ":"")+name,125,y,19,CREAM);
            txt((g.score(i)>0?"+":"")+g.score(i),253,y,20,g.score(i)>0?PALE:0xffff9585);
            txt("Toplam  "+g.total[i],378,y,19,GOLD);
        }
        if(cup()&&!end&&g.round<4)txt("2. ve 4. dağıtımda liderler ilerler",250,681,16,PALE);
        if(!online)txt("+"+club.grant+" XP    •    +"+club.earned+" altın",250,716,22,GOLD);
        if(online&&!end){txt("Yeni dağıtım birazdan başlıyor…",250,795,20,GOLD);return;}
        button(250,795,316,68,online?"Menüye dön":end?"Rövanş":cup()&&g.round==2?"Yarı finale geç":cup()&&g.round==4?"Finale geç":"Sonraki dağıtım",NEXT,true);
        if(won){
            a.light(250,149,78,0x70f6ad21);
            for(int k:new int[]{-1,1})a.rim(250+k*30,141,32,34,15,GOLD,5);
            a.rect(250,142,55,50,20,0xffffeda9,0xffcb8029);
            box(250,170,10,24,4,GOLD);box(250,184,51,8,4,GOLD);txt("★",250,142,24,INK);
        }
        button(143,897,195,59,"Skor tablosu",SCORE,false);
        if(!g.tricks.isEmpty())button(357,897,195,59,"El geçmişi",REVIEW,false);
        if(won)confetti();
    }

    static final int CANCEL=410, APPLY=411, RULES=412, COLLAPSE=413, FIELD=420, PICK=440;
    static final String[] FIELDS={"Bot zorluğu","Oyun yönü","Masa rengi","Oyun hızı","Dağıtım","Görsel efektler","Oyun sesleri"};
    static final String[][] CHOICES={LEVELS,{"Soldan sağa","Sağdan sola"},{"Zümrüt","Gece mavisi","Bordo"},
        {"Normal","Hızlı"},{"4 dağıtım","8 dağıtım","12 dağıtım"},{"Kapalı","Açık"},{"Kapalı","Açık"}};
    static final int[] POS={248,318,458,528,388,649,722};
    int[] panel;
    int expanded=-1;
    int themeIndex(int v){return v==3&&!club.has(4)?4:v;}
    void openSettings(int count,boolean sound){
        expanded=-1;
        CHOICES[2]=club.has(4)&&club.has(5)?new String[]{"Zümrüt","Gece mavisi","Bordo","Ceviz","VIP Altın"}:club.has(4)?new String[]{"Zümrüt","Gece mavisi","Bordo","Ceviz"}:club.has(5)?new String[]{"Zümrüt","Gece mavisi","Bordo","VIP Altın"}:new String[]{"Zümrüt","Gece mavisi","Bordo"};
        panel=new int[]{difficulty,direction<0?0:1,theme==4&&!club.has(4)?3:theme,fast?1:0,count/4-1,effects?1:0,sound?1:0};
    }
    void editOption(int code){
        if(code==COLLAPSE){expanded=-1;return;}
        if(code>=FIELD&&code<FIELD+FIELDS.length){
            int index=code-FIELD;
            if(index>=5)panel[index]=1-panel[index];else expanded=index;
        }else if(expanded>=0&&code>=PICK&&code<PICK+CHOICES[expanded].length){
            panel[expanded]=code-PICK;expanded=-1;
        }
    }
    void subhead(String text,int y){
        txt(text,250,y,15,GOLD);
        box(104,y,79,1,0,0x70edbd71);box(396,y,79,1,0,0x70edbd71);
    }
    void settingsPanel(){
        hits.clear();
        box(250,500,500,1000,0,0xc4040b13);
        frame(500,454,868);
        a.oval(250,78,76,76,0xff05151e);
        a.oval(250,78,68,68,GOLD);
        a.oval(250,78,60,60,COLORS[themeIndex(panel[2])][1]);
        txt("♠",250,76,40,GOLD);star(275,56,9);
        title("Masa ayarları",250,148,33,CREAM);
        subhead("O Y U N",193);subhead("S E S   V E   E F E K T",595);
        for(int i=0;i<FIELDS.length;i++){
            int y=POS[i],value=panel[i];
            box(250,y,391,62,16,0xff0a2130);
            a.rim(250,y,390,61,16,0xff30515c,1);
            a.oval(79,y,8,8,(i%2==0)?GOLD:0xff74d9bd);
            a.text(FIELDS[i]+(g!=null&&(i==1||i==4)?" *":""),165,y,17,CREAM,false);
            if(i<5){
                a.rect(351,y,176,51,13,0xff234958,0xff142e3f);
                if(i==2)a.oval(283,y,17,17,COLORS[themeIndex(value)][0]);
                txt(CHOICES[i][value],i==2?350:340,y,17,LIGHT);
                txt("▾",419,y,20,GOLD);
            }else{
                box(392,y,77,37,19,value==1?0xff168769:0xff394e5e);
                a.oval(value==1?412:372,y,29,29,value==1?0xffffdf94:0xffc6d0d3);
                txt(CHOICES[i][value],309,y,16,value==1?0xff9fecd3:PALE);
            }
            hits.add(new Hit(250,y,391,66,0,FIELD+i));
        }
        if(g!=null)txt("* Sonraki maçta uygulanır",250,784,16,PALE);
        else accent(250,786,197);
        button(116,864,122,62,"Kurallar",RULES,false);
        button(241,864,104,62,"İptal",CANCEL,false);
        button(375,864,143,62,"Uygula",APPLY,true);
        if(expanded<0)return;
        hits.clear();hits.add(new Hit(250,500,500,1000,0,COLLAPSE));
        box(250,500,500,1000,0,0x99040b12);
        int count=CHOICES[expanded].length;
        float h=count*67+96,y=POS[expanded]+31;
        frame(y+h/2,390,h);
        txt(FIELDS[expanded],250,y+39,23,GOLD);
        for(int j=0;j<count;j++){
            float cy=y+101+j*67;
            boolean selected=panel[expanded]==j;
            box(250,cy,353,58,15,selected?COLORS[themeIndex(panel[2])][1]:0xff0d2635);
            if(selected)a.rim(250,cy,352,57,15,0xff77d7b1,1);
            if(expanded==2)a.oval(109,cy,25,25,COLORS[themeIndex(j)][0]);
            txt(CHOICES[expanded][j],250,cy,20,LIGHT);
            if(selected)txt("✓",394,cy,24,GOLD);
            hits.add(new Hit(250,cy,353,62,0,PICK+j));
        }
    }

    boolean showScores,showHand;
    void handSheet(){
        hits.clear();
        int p=g.openSeat();
        List<Integer> cards=g.hands.get(p);
        box(250,500,500,1000,0,0xd0030d18);
        frame(500,466,696);
        portrait(p,250,216,78,false);
        title(names[p]+" • Açık el",250,287,29,GOLD);
        txt("İhaleyi alan   •   "+names[g.owner],250,326,18,PALE);
        int rows=(cards.size()+4)/5;
        for(int i=0;i<cards.size();i++){
            int row=i/5,len=Math.min(5,cards.size()-row*5);
            card(cards.get(i),250+(i%5-(len-1)*.5f)*85,544+(row-(rows-1)*.5f)*124,0,.81f,true,false);
        }
        if(cards.isEmpty())txt("Kart kalmadı",250,544,21,CREAM);
        button(250,784,275,60,"Masaya dön",CLOSE_SCORES,true);
    }
    void scoreBoard(){
        hits.clear();
        box(250,500,500,1000,0,0xd0030d18);
        int n=g.total.length,done=g.history.size();
        float rowH=rounds==12?37:rounds==8?49:65;
        float height=rounds*rowH+399,top=(1000-height)/2;
        frame(500,466,height);
        title("Skor tablosu",250,top+56,34,GOLD);
        txt(LABEL[g.mode]+"    •    "+done+" / "+rounds+" dağıtım",250,top+100,17,CREAM);
        float cell=351f/n,first=109+cell/2,y=top+155;
        box(250,y,426,48,13,0xff0b1c30);
        txt("Tur",73,y,17,PALE);
        int best=g.total[0];for(int pts:g.total)best=Math.max(best,pts);
        for(int i=0;i<n;i++){
            String name=g.mode==0?(i==0?"Biz":"Rakip"):names[i];
            txt(name,first+i*cell,y,18,i==0?GOLD:LIGHT);
        }
        for(int k=0;k<rounds;k++){
            float cy=y+29+rowH*(k+.5f);
            boolean current=k==done&&g.phase!=DONE;
            box(250,cy,424,rowH-3,9,current?0xff135e53:k%2==0?0x74061929:0x22295465);
            if(current)a.rim(250,cy,423,rowH-4,9,0xff48be9f,1);
            txt(""+(k+1),73,cy,17,current?GOLD:PALE);
            for(int j=0;j<n;j++){
                float cx=first+j*cell;
                if(k<done){
                    int v=g.history.get(k)[j];
                    txt((v>0?"+":"")+v,cx,cy,19,v<0?0xffff9287:0xff9cf3d2);
                }else if(current){
                    int count=g.taken[j]+(g.mode==0?g.taken[j+2]:0);
                    txt(count+" el",cx,cy,17,CREAM);
                }else txt("—",cx,cy,16,0xff688292);
            }
        }
        float foot=top+height-175;
        box(250,foot,425,57,14,0xff091326);
        txt("Toplam",74,foot,15,GOLD);
        for(int i=0;i<n;i++){
            float cx=first+i*cell;
            boolean lead=done>0&&g.total[i]==best;
            if(lead)box(cx,foot,cell-7,47,11,0xff594729);
            txt((lead?"★ ":"")+g.total[i],cx,foot,19,lead?GOLD:LIGHT);
        }
        txt(done==rounds?"Maç tamamlandı":g.phase==DONE?"Dağıtım puanları toplama eklendi.":"Yeşil satırdaki eller henüz puana eklenmedi.",250,foot+56,15,PALE);
        button(250,foot+114,275,60,g.phase==DONE?"Sonuca dön":"Masaya dön",CLOSE_SCORES,true);
    }
    static float travel(float ms,boolean fast){
        float f=clamp(ms/(fast?218f:310f));
        return 1-(1-f)*(1-f)*(1+.7f*f);
    }
    float curveX(float f,float x,float sign){
        return originX+(x-originX)*f+sign*4*f*(1-f);
    }
    float curveY(float f,float y,float lift){
        return originY+(y-originY)*f-lift*4*f*(1-f);
    }
    void drawPlayed(int i,int seat,float x,float y){
        int c=g.table.get(i);
        boolean last=i==g.table.size()-1;
        boolean trump=c/13==g.trump;
        float base=seat==1?-6:x>250?6:seat==0?3:-3;
        boolean winning=g.phase==TRICK&&g.winner()==i&&flight>=.99f;
        float angle=base,scale=winning?.87f:.83f;
        float landing=playAge-(fast?218:310);
        int hue=trump?0xffffcc57:c/13%2==1?0xffffa297:0xff8befff;
        if(last&&flight<1&&effects){
            float side=(seat==1||seat==0?-1:1);
            float bend=side*(trump?53:32),lift=seat==2&&g.n==4?8:seat==0?30:53;
            float rise=4*flight*(1-flight);
            float px=curveX(flight,x,bend),py=curveY(flight,y,lift);
            for(int j=13;j>=1;j--){
                float u=Math.max(0,flight-j*.032f);
                if(u==0)continue;
                float power=rise*(1-j/15f);
                float tx=curveX(u,x,bend),ty=curveY(u,y,lift);
                a.light(tx,ty,22,fade(hue,power*.4f));
                a.oval(tx,ty,3+power*8,3+power*8,fade(hue,power*.93f));
                if(j%3==0&&power>.08f)star(tx+side*j*1.8f,ty+j*1.3f,power*10);
            }
            x=px;y=py;
            angle+=side*((trump?34:18)*rise-16*(1-flight));
            scale+=rise*(trump?.25f:.17f);
            a.oval(x+5,y+25*rise,78,44,0x49000812);
        }else if(last&&effects&&landing>=0&&landing<260){
            float t=landing/260,amp=(1-t)*(1-t);
            float size=60+t*(trump?109:77);
            a.rim(x,y,size,size,100,fade(hue,amp*.88f),1+amp*3);
            scale-=.065f*amp*(float)Math.sin(t*3*Math.PI);
            angle+=amp*4*(float)Math.sin(t*2*Math.PI);
            if(trump)sparkle(x,y,t);
        }
        if(arrive<1){
            float progress=1-arrive;
            x+=(seatX(g.turn)-x)*progress+24*(i-1.5f)*progress*arrive;
            y+=(seatY(g.turn)-y)*progress-68*progress*arrive;
            angle+=(i-1.5f)*49*progress;
        }
        if(winning)a.light(x,y,95,0xd6ffb331);
        float tilt=effects?(last?38*4*flight*(1-flight):0)+50*(1-arrive):0;
        if(tilt>0){a.push(0,0,0,1);a.tilt(x,y,tilt);}
        card(c,x,y,angle,scale*arrive,true,winning);
        if(tilt>0)a.pop();
        if(winning&&arrive==1)sparkle(x,y,landing/530);
    }
}
