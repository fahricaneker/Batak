package com.fahricaneker.batak;
import java.io.*;

final class Club implements Serializable {
    private static final long serialVersionUID=1;
    static final String[] ITEMS={"Klasik","Yakut","Gece ası","Saray","Ceviz","VIP Altın"};
    static final int[] PRICE={0,100,200,400,150,500};
    static final String[] MEDALS={"İlk galibiyet","Dört masa","Kupa ustası","Bin puan"};
    static final int[] GOALS={1,8,3},PAY={40,70,100};
    static final String[] TASKS={"Günlük giriş","8 el kazan","3 dağıtım bitir"};
    static final String[] EMOTES={"👏","😎","🔥","😅","🤔","❤️"};
    String name="Oyuncu";
    int coins=150,xp,deck,owned=1,medals,wonModes,cups,day,claimed,format;
    int[] progress={1,0,0};
    Game saved;
    int savedRounds,savedFormat;
    int level(){return 1+xp/250;}
    int grant,earned;
    void today(int d){
        if(day<d){day=d;claimed=0;progress=new int[]{1,0,0};}
    }
    boolean claim(int i){
        if(progress[i]<GOALS[i]||(claimed&(1<<i))!=0)return false;
        claimed|=1<<i;coins+=PAY[i];return true;
    }
    boolean has(int i){return (owned&(1<<i))!=0;}
    boolean buy(int i){
        if(!has(i)){
            if(coins<PRICE[i])return false;
            coins-=PRICE[i];owned|=1<<i;
        }
        if(i<4)deck=i;
        return true;
    }
    void finish(Game g,int rounds){
        int hands=g.count(0);
        progress[1]+=hands;progress[2]++;
        boolean win=g.round==rounds&&Table.leading(g);
        grant=10+hands*3+(win?40:0);
        earned=5+hands+(win?15:0);
        if(win){
            medals|=1;wonModes|=1<<g.mode;
            if(wonModes==15)medals|=2;
            if(format==2){cups++;medals|=4;grant+=100;earned+=60;}
        }
        xp+=grant;coins+=earned;
        if(xp>=1000)medals|=8;
    }
    void save(OutputStream stream)throws IOException{
        try(ObjectOutputStream out=new ObjectOutputStream(stream)){out.writeObject(this);}
    }
    static Club load(InputStream stream)throws IOException,ClassNotFoundException{
        try(ObjectInputStream in=new ObjectInputStream(stream)){return (Club)in.readObject();}
    }
}
