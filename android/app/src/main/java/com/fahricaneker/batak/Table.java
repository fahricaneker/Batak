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
        default void photo(int index,float x,float y,float size){}
        default void light(float x,float y,float r,int color){}
        default void rim(float x,float y,float w,float h,float r,int color,float weight){}
    }
    static final int CREAM=0xfffff5dc,GOLD=0xffffda8b,DARK=0xff0b1c2c,RED=0xffcf173d,
        LIGHT=0xfffaf9f2,INK=0xff142033,PALE=0xffbadbd3;
    static final int[][] COLORS={{0xff159775,0xff033633},{0xff266ba6,0xff071e4b},{0xffab4262,0xff42142c}};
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
        a.rect(0,0,90,128,7,0xffffffff,0xfff4f2ee);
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
        a.push(x,y,angle,scale);
        box(1,3,58,82,5,0x69000000);box(0,0,57,80,5,CREAM);
        box(0,0,52,75,4,0xff1b3050);box(0,0,46,69,3,0xffdfb573);
        box(0,0,44,67,3,0xff213e63);txt("♦",0,0,30,GOLD);
        a.pop();
    }
    void menu(){
        float entrance=ease(age/550);
        for(int i=0;i<4;i++){
            float side=i-1.5f;
            card(new int[]{38,25,51,12}[i],250+side*56*entrance,150+Math.abs(side)*14,side*19*entrance,1.16f,true,false);
        }
        box(250,267,344,80,36,0xff0c2230);
        title("BATAK",250,267,82,0xff703a15);
        title("BATAK",250,263,82,GOLD);
        star(79,266,10);star(421,266,10);
        txt("D Ö R T   M A S A",250,331,16,CREAM);
        box(100,331,96,1,1,0xffb48952);box(400,331,96,1,1,0xffb48952);
        int[] hi={0xff247c70,0xff693b71,0xff244e91,0xff9f3e46};
        int[] lo={0xff073e39,0xff351c48,0xff102950,0xff511d33};
        for(int i=0;i<4;i++){
            float x=138+i%2*224,y=475+i/2*211;
            box(x,y+6,206,191,26,0x88010711);
            a.rect(x,y,206,191,26,hi[i],lo[i]);
            a.light(x,y-31,88,0x44ffffff);
            a.rim(x,y,204,189,26,0xffd5ad6c,1.6f);
            a.rim(x,y,194,179,21,0x44f7db95,1);
            a.push(x,y-33,-12,.81f);
            back(-18,0,-7,1.04f);a.pop();
            card(new int[]{36,50,12,25}[i],x+12,y-34,11,.64f,true,false);
            txt(LABEL[i],x,y+32,24,LIGHT);
            txt(new String[]{"Eşli • 4 kişi","Tekli • 4 kişi","Sabit koz • 4 kişi","Tekli • 3 kişi"}[i],x,y+62,16,0xffe0e9f0);
            hits.add(new Hit(x,y,206,191,0,200+i));
        }
        txt(LEVELS[difficulty]+" botlar     •     "+rounds+" dağıtım",250,836,18,PALE);
        button(93,908,134,64,"Kurallar",INFO,false);
        button(250,908,163,64,"İstatistikler",STATS,false);
        button(407,908,134,64,"Ayarlar",SETTINGS,true);
        if(age<1800&&effects)star(128+241*clamp((age-500)/1100),234,1+11*(float)Math.sin(Math.PI*clamp((age-500)/1100)));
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
        txt(NAMES[p]+(p==2&&g.mode==0?" • Eş":""),x,y+2,18,on?GOLD:LIGHT);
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
    static final int LEAVE=110,QUIT=111,PREV_PAGE=112,NEXT_PAGE=113,REVIEW=114,STATS=115;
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
        int[] c=COLORS[panel==null?theme:panel[2]];
        box(250,y+6,w,h,26,0x80000913);
        a.rect(250,y,w,h,26,c[1],0xff081628);
        a.rim(250,y,w-2,h-2,25,0xffe1b96f,2);
        a.rim(250,y,w-12,h-12,21,0x55efcc8e,1);
        if(shine<1&&effects){
            float x=250+(shine-.5f)*(w-64);
            star(x,y-h/2+2,12*(float)Math.sin(Math.PI*shine));
        }
        a.light(250,y-h/2+66,Math.min(126,w*.45f),fade(c[0],.38f));
    }
    void sheetView(){
        hits.clear();
        box(250,500,500,1000,0,0xd9030c16);
        if(sheet==LEAVE){
            frame(500,450,442);
            back(220,369,-15,.74f);card(12,263,369,11,.74f,true,false);
            title("Masadan ayrılıyor musun?",250,470,26,GOLD);
            txt("Bu maçın puanları silinecek.",250,522,19,CREAM);
            txt("Tamamlanan maçların kayıtları korunur.",250,557,16,PALE);
            button(149,642,164,64,"Ayrıl",QUIT,false);
            button(342,642,186,64,"Devam et",CLOSE_SCORES,true);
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
            String[] names={"Masa","Maç","Lider","Rekor"};
            int[] xs={134,252,326,408};
            for(int i=0;i<4;i++)txt(names[i],xs[i],311,17,PALE);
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
                txt((i+1)+". "+NAMES[p],x,375,17,win?GOLD:PALE);
                card(tr.cards.get(i),x,476,0,.94f,true,false);
                if(win)star(x,564,11);
            }
            box(250,622,335,62,25,0x99061a28);
            portrait(tr.winner,132,622,43,false);
            txt(tr.winner==0?"Eli sen aldın":NAMES[tr.winner]+" eli aldı",276,622,21,GOLD);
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
        if(sheet!=0)sheetView();
        if(showHand&&game!=null&&game.openSeat()>=0)handSheet();
    }
    void render(Game game,Art art){
        a=art;g=game;hits.clear();felt();
        if(g==null){menu();return;}
        button(80,65,100,56,"‹ Menü",MENU,false);
        button(420,65,100,56,"Ayarlar",SETTINGS,false);
        txt(LABEL[g.mode],250,52,23,CREAM);
        txt("Dağıtım "+g.round+" / "+rounds,250,80,16,PALE);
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
            txt(g.partnerTurn()?"Üstten kart seç":mine?"İlk kartı sen at":NAMES[g.controller()]+" düşünüyor…",250,443,20,CREAM);
        }
        if(g.phase==PLAY||g.phase==TRICK){
            String s=g.phase==TRICK?(g.turn==0?"Eli aldın":NAMES[g.turn]+" aldı"):g.partnerTurn()?"↑  Can’ın elini oyna":mine?"Sıra sende":g.turn!=g.controller()?NAMES[g.controller()]+" oynuyor • "+(g.turn==0?"senin elin":NAMES[g.turn]+" eli"):NAMES[g.turn]+" oynuyor";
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
        txt(g.mode==2?"Hedefin":g.owner<0?"İhale":"İhale • "+NAMES[g.owner],116,636,15,PALE);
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
            hits.add(new Hit(250+offset,y+(up?7:0),93,up?145:131,offset*.024f,enabled?c:g.openSeat()==0?OPEN_HAND:-1));
        }
    }
    void auction(){
        int min=g.minimum(),len=g.size-min+1;
        int cols=Math.min(4,len);
        int rows=(len+cols-1)/cols+(g.mode==2?0:1);
        frame(269+33*rows,263,105+66*rows);
        txt(g.mode==2?"Kaç el alırsın?":"Teklifini seç",250,254,22,GOLD);
        txt(g.mode==2?"Koz   ♠   Maça":g.owner<0?"Açılış   •   "+min+" el":NAMES[g.owner]+"   •   "+g.bid+" el",250,288,16,PALE);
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
        title(won?(g.mode==0?"Takımın lider":"Lidersin!"):end?"Maç bitti":"Dağıtım bitti",250,234,38,GOLD);
        accent(250,286,255);
        if(won){star(91,232,10);star(409,232,10);}
        int best=g.total[0];for(int t:g.total)best=Math.max(best,t);
        for(int i=0;i<g.total.length;i++){
            int y=344+i*96;
            box(250,y,430,76,15,0xdb0b2528);
            String name=g.mode==0?(i==0?"Sen + Can":"Ece + Ada"):NAMES[i];
            txt((g.total[i]==best?"★  ":"")+name,125,y,19,CREAM);
            txt((g.score(i)>0?"+":"")+g.score(i),253,y,20,g.score(i)>0?PALE:0xffff9585);
            txt("Toplam  "+g.total[i],378,y,19,GOLD);
        }
        button(250,795,316,68,end?"Yeni maç":"Sonraki dağıtım",NEXT,true);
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
    void openSettings(int count,boolean sound){
        expanded=-1;
        panel=new int[]{difficulty,direction<0?0:1,theme,fast?1:0,count/4-1,effects?1:0,sound?1:0};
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
        a.oval(250,78,60,60,COLORS[panel[2]][1]);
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
                if(i==2)a.oval(283,y,17,17,COLORS[value][0]);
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
            box(250,cy,353,58,15,selected?COLORS[panel[2]][1]:0xff0d2635);
            if(selected)a.rim(250,cy,352,57,15,0xff77d7b1,1);
            if(expanded==2)a.oval(109,cy,25,25,COLORS[j][0]);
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
        title(NAMES[p]+" • Açık el",250,287,29,GOLD);
        txt("İhaleyi alan   •   "+NAMES[g.owner],250,326,18,PALE);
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
            String name=g.mode==0?(i==0?"Sen + Can":"Ece + Ada"):NAMES[i];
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
        card(c,x,y,angle,scale*arrive,true,winning);
        if(winning&&arrive==1)sparkle(x,y,landing/530);
    }
}
