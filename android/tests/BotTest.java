package com.fahricaneker.batak;

import static com.fahricaneker.batak.Game.Phase.*;

public class BotTest {
    public static void main(String[] args){
        for(int mode=0;mode<4;mode++)for(int dir:new int[]{-1,1}){
            Game g=new Game(mode);
            assert g.direction==-1;
            g.direction=dir;
            for(int level=0;level<4;level++){
                g.difficulty=level;
                for(int i=0;i<8;i++){
                    g.rng.setSeed(177713L*i+mode);
                    g.deal();
                    int start=g.first;
                    assert g.next(0)==(dir<0?g.n-1:1);
                    int steps=0;
                    while(g.phase!=DONE){
                        if(++steps>160)throw new AssertionError();
                        int p=g.turn;
                        Game.Phase before=g.phase;
                        if(before==PLAY&&level==3){
                            Bot bot=new Bot(g);
                            assert bot.sample();
                            for(int j=0;j<g.n;j++){
                                assert Long.bitCount(bot.deal[j])==g.hands.get(j).size();
                                assert (bot.deal[j]&g.excluded[j])==0;
                            }
                        }
                        g.step();
                        if(before==PLAY&&g.phase==PLAY)assert g.turn==(p+dir+g.n)%g.n;
                        if(before==BID&&g.phase==BID){
                            int expected=(p+dir+g.n)%g.n;
                            while(g.calls[expected]==0)expected=(expected+dir+g.n)%g.n;
                            assert g.turn==expected;
                        }
                        if(before==TRICK)assert g.turn==g.lastWinner;
                    }
                    assert g.first==start;
                    assert Long.bitCount(g.seen)==g.size*g.n;
                }
            }
        }
        Game g=new Game(0);
        g.difficulty=3;
        int pass=0,raise=0;
        for(int i=0;i<200;i++){
            g.rng.setSeed(1234L+i*727L);g.deal();
            int v=Bot.bid(g,g.preferred());if(v==0)pass++;else raise++;
        }
        assert pass>0&&raise>0;
        System.out.println("Turn, bidding and decision checks passed");
    }
}
