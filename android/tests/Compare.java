package com.fahricaneker.batak;
import java.util.*;
public class Compare {
 public static void main(String[] args){
 for(int m=0;m<4;m++){
 int[] tricks=new int[2],score=new int[2],pass=new int[2],bids=new int[2];
 for(int i=0;i<500;i++){
 Game g=new Game(m);int seat=i%g.n;
 for(int trial=0;trial<2;trial++){
 Arrays.fill(g.total,0);g.round=0;g.rng=new Random(2243L+i);g.deal();
 while(g.phase!=Game.Phase.DONE){
 int p=g.turn; boolean b=g.phase==Game.Phase.BID;
 boolean target=p==seat||m==0&&p%2==seat%2;
 g.difficulty=target&&trial==1?3:1;
 g.rng.setSeed(82L*i+1021L*p+g.bid);g.step();
 if(b&&target){if(g.calls[p]==0)pass[trial]++;else bids[trial]++;}
 }
 tricks[trial]+=g.taken[seat]+(m==0?g.taken[(seat+2)%4]:0);score[trial]+=g.total[seat%g.total.length];
 }
 }
 System.out.println(Game.MODES[m]+" tricks "+Arrays.toString(tricks)+" score "+Arrays.toString(score)+" pass "+Arrays.toString(pass)+" bid "+Arrays.toString(bids));
 }
 }
}
