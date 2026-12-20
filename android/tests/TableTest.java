package com.fahricaneker.batak;

import static com.fahricaneker.batak.Game.Phase.*;

public class TableTest implements Table.Art {
    public void rect(float x,float y,float w,float h,float r,int a,int b){}
    public void oval(float x,float y,float w,float h,int c){}
    public void text(String s,float x,float y,float size,int c,boolean title){}
    public void push(float x,float y,float angle,float scale){}
    public void pop(){}
    static void check(Table t, int expected){
        for(Table.Hit h:t.hits){
            if(h.code!=expected)continue;
            for(int x=-40;x<=40;x+=4)
                if(t.hit(h.x+x,h.y)==expected)return;
        }
        throw new AssertionError("Missing target "+expected);
    }
    public static void main(String[] args){
        Table t=new Table();
        TableTest art=new TableTest();
        for(int m=0;m<4;m++){
            t.draw(null,art);check(t,200+m);
            for(int k=0;k<15;k++){
                Game g=new Game(m);
                t.draw(g,art);check(t,300+g.size);g.call(g.size);
                if(m==3){
                    t.draw(g,art);
                    for(int c:g.hands.get(0))check(t,c);
                    check(t,Table.BURY_NOW);g.step();
                }
                if(m!=2){
                    t.draw(g,art);for(int s=0;s<4;s++)check(t,320+s);
                    g.choose(k%4);
                }
                while(g.phase!=DONE){
                    t.draw(g,art);
                    if(g.phase==PLAY&&g.turn==0)for(int c:g.legal())check(t,c);
                    if(g.phase==TRICK)assert g.last.size()==g.n&&g.lastWinner==g.turn;
                    g.step();
                }
                t.draw(g,art);check(t,Table.NEXT);
            }
        }
        System.out.println("Table interaction checks passed");
    }
}
