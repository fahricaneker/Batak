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
    }
    static final int CREAM=0xfffff5dc,GOLD=0xffffd58c,DARK=0xff10212a,RED=0xffbe2237,
        LIGHT=0xfffaf9f2,INK=0xff142235,PALE=0xffbadbd3;
    static final int[][] COLORS={{0xff197958,0xff06392f},{0xff27618b,0xff0c294d},{0xff923c52,0xff3c192f}};
    static final int MENU=100,INFO=101,SETTINGS=102,SCORE=103,NEXT=104,BURY_NOW=105,LAST=106;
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
    int theme,rounds=4,hover=-1;
    boolean fast;
    float flight=1,arrive=1,originX,originY;
    void box(float x,float y,float w,float h,float r,int c){a.rect(x,y,w,h,r,c,c);}
    void txt(String s,float x,float y,float size,int color){a.text(s,x,y,size,color,false);}
    void title(String s,float x,float y,float size,int color){a.text(s,x,y,size,color,true);}
    void button(float x,float y,float w,float h,String s,int code,boolean accent){
        box(x,y+3,w,h,12,0x58000000);
        box(x,y,w,h,12,accent?0xff985423:0x907bb6a2);
        a.rect(x,y-1,w-2,h-3,11,accent?0xffffe4a2:0xff203c43,accent?0xffe5a449:0xff0b2229);
        txt(s,x,y-1,18,accent?0xff44260e:CREAM);
        hits.add(new Hit(x,y,w,h,0,code));
    }
    void felt(){
        a.rect(500,250,1000,500,0,0xff372116,0xff180f0d);
        for(int i=0;i<12;i++)box(500,250,994-i*4,498-i*3,150-i*2,i%2==0?0xff79432a:0xff64331f);
        box(500,250,956,471,134,0xffd4a96a);
        box(500,250,952,467,132,0xff241812);
        int[] col=COLORS[theme];
        box(500,250,937,454,130,col[1]);
        a.rect(500,250,925,442,125,col[0],col[1]);
        for(int j=0;j<16;j++)for(int i=0;i<33;i++){
            float x=90+25*i+(j%2)*12,y=68+24*j;
            if((x>150&&x<850)||(y>120&&y<385))a.oval(x,y,2,2,0x19ffffff);
        }
    }
    void portrait(int p,float x,float y,float scale){
        a.push(x,y,0,scale);
        int hair=new int[]{0xff3c2523,0xff612d1c,0xff272130,0xffd58540}[p];
        int skin=p==2?0xffcf885e:0xffffc795;
        a.oval(0,0,64,64,GOLD);
        a.oval(0,0,60,60,new int[]{0xff478e97,0xffd68265,0xff5979a3,0xff9d728f}[p]);
        a.oval(0,p%2==1?-1:-7,40,p%2==1?48:36,hair);
        a.oval(0,19,39,18,p%2==1?0xff502d4b:0xff17384a);
        box(0,13,12,11,4,skin);
        a.oval(0,-1,31,35,skin);
        a.oval(-5,-15,29,12,hair);
        a.oval(10,-13,13,12,hair);
        for(int i:new int[]{-1,1}){
            a.oval(i*6,-1,3,4,INK);a.oval(i*6,-6,7,2,hair);
        }
        a.oval(0,7,10,4,0xff984333);a.oval(0,6,8,2,LIGHT);
        if(p==2){a.oval(-4,5,10,4,hair);a.oval(4,5,10,4,hair);}
        a.pop();
    }
    void card(int id,float x,float y,float angle,float scale,boolean bright,boolean chosen){
        a.push(x,y,angle,scale);
        box(1,4,94,132,8,0x4c000000);
        if(chosen)box(0,0,99,137,10,0xffffc354);
        box(0,0,92,130,8,0xff918b7a);
        a.rect(0,0,90,128,7,0xffffffff,0xffefece2);
        int suit=id/13,rank=id%13,col=suit%2==0?INK:RED;
        String s=SUITS[suit];
        for(int i=0;i<2;i++){
            a.push(0,0,i*180,1);
            txt(RANKS[rank],-30,-48,rank==8?21:25,col);
            txt(s,-30,-24,25,col);
            a.pop();
        }
        if(rank==12)txt(s,1,0,53,col);
        else if(rank>=9){
            box(0,0,38,91,3,0xffc19346);
            box(0,0,35,88,2,rank==10?0xff793753:0xff203e68);
            for(int i=0;i<2;i++){
                a.push(0,0,i*180,1);
                portrait(rank==10?3:rank==11?2:0,0,-18,.49f);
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
        if(!bright)box(0,0,91,129,7,0x640b1620);
        a.pop();
    }
    void back(float x,float y,float angle,float scale){
        a.push(x,y,angle,scale);
        box(1,3,58,82,5,0x69000000);box(0,0,57,80,5,CREAM);
        box(0,0,52,75,4,0xff1b3050);box(0,0,46,69,3,0xffdfb573);
        box(0,0,44,67,3,0xff213e63);txt("♦",0,0,30,GOLD);
        a.pop();
    }
    void menu(){
        for(int i=0;i<4;i++)card(new int[]{38,25,51,12}[i],151+i*63,138+Math.abs(i-1.5f)*15,(i-1.5f)*16,1.13f,true,false);
        title("BATAK",245,288,87,0xff292014);title("BATAK",245,283,87,GOLD);
        txt("♦     D Ö R T   M A S A     ♦",245,343,16,CREAM);
        button(165,411,138,48,"Kurallar",INFO,false);
        button(322,411,138,48,"Ayarlar",SETTINGS,false);
        for(int i=0;i<4;i++){
            int y=106+i*96;
            box(687,y+5,441,82,20,0x66000000);
            box(687,y,441,82,19,0xffcea363);
            a.rect(687,y,437,78,17,0xff254547,0xff0d232b);
            a.oval(520,y,53,53,0xfff4deb2);
            txt(new String[]{"♣","♦","♠","♥"}[i],520,y,34,i%2==1?RED:DARK);
            txt(LABEL[i],691,y-12,25,CREAM);txt(DESC[i],691,y+16,15,PALE);
            txt("›",868,y-1,37,GOLD);
            hits.add(new Hit(687,y,441,82,0,200+i));
        }
    }
    float seatX(int p){return p==0||p==2&&g.n==4?500:p==1?111:889;}
    float seatY(int p){return p==0?430:p==2&&g.n==4?55:211;}
    void seat(int p){
        float x=seatX(p),y=seatY(p);
        if(p==2&&g.n==4){
            for(int i=0;i<Math.min(13,g.hands.get(p).size());i++)back(436+10*i,4,0,.64f);
        }else{
            float edge=p==1?33:967;
            for(int i=0;i<Math.min(13,g.hands.get(p).size());i++)back(edge,144+11*i,90,.66f);
        }
        boolean on=p==g.turn;
        box(x,y,131,69,21,on?GOLD:0xff438674);box(x,y,127,65,19,DARK);
        if(p==2&&g.n==4)portrait(p,x-83,y,.91f);else portrait(p,x,y-39,.86f);
        txt(NAMES[p]+(p==2&&g.mode==0?"  • Eş":""),x,y,18,on?GOLD:LIGHT);
        String info=g.phase==BID?(g.calls[p]<0?"—":g.calls[p]==0?"Pas":""+g.calls[p]):g.taken[p]+" el"+(g.mode==2?" / "+g.calls[p]:"");
        txt(info,x,y+21,15,PALE);
    }
    void draw(Game game,Art art){
        a=art;g=game;hits.clear();felt();
        if(g==null){menu();return;}
        button(85,42,113,48,"‹  Menü",MENU,false);
        button(918,42,108,48,"Ayarlar",SETTINGS,false);
        button(208,42,116,48,"Puanlar",SCORE,false);
        button(794,42,118,48,"Son el",LAST,false);
        if(g.phase==DONE){results();return;}
        for(int p=1;p<g.n;p++)seat(p);
        if(g.n==3)txt("G Ö M M E L İ",500,54,19,GOLD);
        box(112,304,157,82,16,0xc20b2128);
        txt(g.mode==2?"Hedefin":g.owner<0?"İhale":"İhale • "+NAMES[g.owner],112,283,16,CREAM);
        int target=g.mode==2?g.calls[0]:g.bid;
        txt(target<=0?"—":""+target,g.trump<0?112:85,321,30,GOLD);
        if(g.trump>=0){box(139,320,38,39,6,LIGHT);txt(SUITS[g.trump],139,320,29,g.trump%2==1?RED:INK);}
        box(888,304,157,82,16,0xc20b2128);
        txt("Dağıtım  "+g.round+" / "+rounds,888,283,16,CREAM);
        txt("Sen   "+g.taken[0]+" el",888,320,20,GOLD);
        boolean mine=g.turn==0&&g.phase!=TRICK;
        if(!g.table.isEmpty()){
            for(int i=0;i<g.table.size();i++){
                int p=g.seats.get(i);
                float x=500+(p==1?-90:p==3||p==2&&g.n==3?90:0);
                float y=p==0?268:p==2&&g.n==4?148:210;
                if(i==g.table.size()-1){
                    x+=(originX-x)*(1-flight); y+=(originY-y)*(1-flight);
                }
                if(arrive<1){x+=(seatX(g.turn)-x)*(1-arrive);y+=(seatY(g.turn)-y)*(1-arrive);}
                card(g.table.get(i),x,y,(p%2==1?p==1?-8:8:p==0?3:-3),.87f*arrive,true,g.phase==TRICK&&g.winner()==i);
            }
        }
        if(mine&&g.phase==BID)auction();
        else if(mine&&g.phase==TRUMP){
            txt("Kozunu seç",500,154,26,CREAM);
            for(int i=0;i<4;i++){
                int x=347+i*102;
                box(x,226,89,83,13,CREAM);txt(SUITS[i],x,225,49,i%2==1?RED:INK);
                hits.add(new Hit(x,226,89,83,0,320+i));
            }
        }else if(mine&&g.phase==BURY){
            txt("Gömeceğin dört kartı seç",500,161,24,CREAM);
            button(500,235,245,60,"Göm   "+g.selected.size()+" / 4",BURY_NOW,g.selected.size()==4);
        }else if(g.table.isEmpty()){
            title(LABEL[g.mode],500,181,38,0x66ffffff);
            txt(mine?"İlk kartı sen at":NAMES[g.turn]+" düşünüyor…",500,234,21,CREAM);
        }
        if(g.phase==PLAY||g.phase==TRICK){
            String s=g.phase==TRICK?(g.turn==0?"Eli aldın":NAMES[g.turn]+" aldı"):mine?"Sıra sende":NAMES[g.turn]+" oynuyor";
            box(500,349,203,35,18,mine?GOLD:DARK);txt(s,500,349,17,mine?INK:CREAM);
        }
        hand(mine);
    }
    void hand(boolean mine){
        List<Integer> h=g.hands.get(0),legal=mine&&g.phase==PLAY?g.legal():Collections.emptyList();
        float step=Math.min(67,780f/Math.max(1,h.size()-1));
        for(int i=0;i<h.size();i++){
            int c=h.get(i);
            float offset=(i-(h.size()-1)*.5f)*step;
            boolean up=g.selected.contains(c)||hover==c;
            float y=444+offset*offset*.00016f-(up?26:0);
            boolean enabled=legal.contains(c)||mine&&g.phase==BURY;
            card(c,500+offset,y,offset*.024f,1.11f,enabled||g.phase!=PLAY&&g.phase!=TRICK,up);
            hits.add(new Hit(500+offset,y+(up?13:0),102,up?170:144,offset*.024f,enabled?c:-1));
        }
    }
    void auction(){
        int min=g.minimum(),len=g.size-min+1;
        txt(g.mode==2?"Kaç el alırsın?":"İhale sende",500,132,25,CREAM);
        int cols=(len<=7?len:(len+1)/2);
        for(int i=0;i<len;i++){
            int row=i/cols, count=Math.min(cols,len-row*cols);
            float x=500+(i%cols-(count-1)*.5f)*74;
            button(x,195+row*62,66,54,""+(min+i),300+min+i,false);
        }
        if(g.mode!=2)button(500,len>7?321:266,170,47,"Pas",300,true);
    }
    void results(){
        boolean end=g.round>=rounds;
        title(end?"Maç bitti":"Dağıtım bitti",500,73,36,GOLD);
        int best=g.total[0];for(int t:g.total)best=Math.max(best,t);
        for(int i=0;i<g.total.length;i++){
            int y=148+i*59;
            box(500,y,540,51,15,0xdb0b2528);
            String name=g.mode==0?(i==0?"Sen + Can":"Ece + Ada"):NAMES[i];
            txt((g.total[i]==best?"★   ":"")+name,354,y,20,CREAM);
            txt((g.score(i)>0?"+":"")+g.score(i),524,y,20,g.score(i)>0?PALE:0xffff9585);
            txt("Toplam  "+g.total[i],676,y,19,GOLD);
        }
        button(500,416,316,60,end?"Yeni maç":"Sonraki dağıtım",NEXT,true);
    }
}
