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
        t.openSettings(4,true);
        for(int i=0;i<7;i++){
            t.draw(null,art);
            check(t,Table.FIELD+i);
            t.editOption(Table.FIELD+i);
            if(i<5){
                t.draw(null,art);
                int option=Table.CHOICES[i].length-1;
                check(t,Table.PICK+option);
                t.editOption(Table.PICK+option);
                assert t.panel[i]==option;
            }else assert t.panel[i]==0;
        }
        t.draw(null,art);check(t,Table.APPLY);check(t,Table.CANCEL);
        t.panel=null;
        for(int dir:new int[]{-1,1})for(int bidder=0;bidder<4;bidder++){
            Game game=new Game(0);game.direction=dir;
            while(game.turn!=bidder)game.call(0);
            game.call(13);
            assert game.openSeat()==-1;
            game.choose(1);
            int exposed=(bidder+2)%4;
            int humanPlays=0;
            while(game.phase!=DONE){
                assert game.openSeat()==exposed;
                t.draw(game,art);check(t,Table.OPEN_HAND);
                t.showHand=true;t.draw(game,art);check(t,Table.CLOSE_SCORES);
                assert t.hits.size()==1;
                t.showHand=false;t.draw(game,art);
                if(exposed==1)assert t.exposedX<120;
                if(exposed==3)assert t.exposedX>380;
                if(exposed==2)assert t.exposedY<350;
                if(exposed==0)assert t.exposedY>680;
                int before=game.hands.get(exposed).size();
                if(game.phase==PLAY){
                    int controller=game.turn==exposed?bidder:game.turn;
                    assert game.controller()==controller;
                    assert game.humanTurn()==(controller==0);
                    if(game.humanTurn()){
                        humanPlays++;
                        for(int c:game.legal())check(t,c);
                        assert game.partnerTurn()==(game.turn==2);
                        assert !game.autoStep();
                        for(Table.Hit hit:t.hits)if(hit.code>=0&&hit.code<52){
                            assert game.turn==2?hit.y<350:hit.y>680;
                            assert t.hit(hit.x-10,hit.y)==hit.code||game.turn==0;
                        }
                    }
                    for(Table.Hit hit:t.hits)if(hit.code>=0&&hit.code<52){
                        assert game.humanTurn()&&game.legal().contains(hit.code);
                    }
                    Bot bot=new Bot(game);
                    assert bot.sample();
                    assert bot.deal[controller]==Bot.mask(game.hands.get(controller));
                    assert bot.deal[exposed]==Bot.mask(game.hands.get(exposed));
                    if(game.turn==exposed)before--;
                }
                if(game.humanTurn()){
                    int card=game.legal().get(0),seat=game.turn;
                    assert !game.playFromTouch((seat+2)%4,card);
                    if(!game.playFromTouch(seat,card))throw new AssertionError();
                }else if(!game.autoStep())throw new AssertionError();
                assert before==game.hands.get(exposed).size();
            }
            assert game.openSeat()==-1;
            assert humanPlays==(bidder==0?26:bidder==2?0:13);
        }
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
                    if(m!=0)assert g.openSeat()==-1;
                    if(g.phase==PLAY&&g.humanTurn())for(int c:g.legal())check(t,c);
                    if(g.phase==TRICK)assert g.last.size()==g.n&&g.lastWinner==g.turn;
                    g.step();
                }
                t.draw(g,art);check(t,Table.NEXT);
            }
        }
        for(int m=0;m<4;m++)for(int rounds:new int[]{4,8,12}){
            Game g=new Game(m);
            t.rounds=rounds;
            int[] totals=new int[g.total.length];
            for(int k=0;k<rounds;k++){
                if(k>0)g.deal();
                assert g.history.size()==k;
                t.draw(g,art);check(t,Table.SCORE);
                while(g.phase!=DONE){
                    g.step();
                    if(g.phase==TRICK){
                        for(boolean fast:new boolean[]{false,true})for(float ms:new float[]{0,110,230,340,520}){
                            t.fast=fast;t.playAge=ms;t.flight=Table.travel(ms,fast);
                            assert t.flight>=0&&t.flight<=1;
                            t.draw(g,art);
                        }
                    }
                }
                assert g.history.size()==k+1;
                for(int p=0;p<totals.length;p++){
                    assert g.history.get(k)[p]==g.score(p);
                    totals[p]+=g.score(p);
                    assert totals[p]==g.total[p];
                }
                t.draw(g,art);check(t,Table.SCORE);
                t.showScores=true;t.draw(g,art);check(t,Table.CLOSE_SCORES);
                assert t.hits.size()==1;
                t.showScores=false;
            }
        }
        System.out.println("Table interaction and score checks passed");
    }
}
