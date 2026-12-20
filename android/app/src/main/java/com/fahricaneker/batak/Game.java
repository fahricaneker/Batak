package com.fahricaneker.batak;

import java.util.*;
import java.io.Serializable;

final class Game implements Serializable {
    private static final long serialVersionUID=1;
    static final String[] MODES={"Eşli İhaleli","İhaleli","Koz Maça","Gömmeli"};
    static final String[] NAMES={"Sen","Ece","Can","Ada"};
    static final String[] SUITS={"♠","♥","♣","♦"};
    static final String[] RANKS={"2","3","4","5","6","7","8","9","10","J","Q","K","A"};
    enum Phase { BID, BURY, TRUMP, PLAY, TRICK, DONE }
    Phase phase;
    int mode,n,size,first,turn,owner,trump,bid,round;
    boolean broken;
    int[] calls,taken,total;
    ArrayList<Integer> last=new ArrayList<>(), lastSeats=new ArrayList<>();
    int lastWinner;
    ArrayList<ArrayList<Integer>> hands=new ArrayList<>();
    ArrayList<Integer> table=new ArrayList<>(), seats=new ArrayList<>(), kitty=new ArrayList<>(), selected=new ArrayList<>();
    Game(int m){
        mode=m; n=m==3?3:4; size=m==3?16:13;
        total=new int[m==0?2:n]; deal();
    }
    void deal(){
        first=turn=round++%n; owner=-1; trump=mode==2?0:-1;
        bid=0; broken=false; phase=Phase.BID;
        calls=new int[n]; Arrays.fill(calls,-1); taken=new int[n];
        last.clear();lastSeats.clear();hands.clear(); kitty.clear(); selected.clear(); table.clear(); seats.clear();
        for(int i=0;i<52;i++) kitty.add(i);
        Collections.shuffle(kitty);
        for(int p=0;p<n;p++){
            ArrayList<Integer> h=new ArrayList<>();
            for(int i=0;i<size;i++)h.add(kitty.remove(kitty.size()-1));
            Collections.sort(h); hands.add(h);
        }
    }
    int minimum(){return Math.max(bid+1,new int[]{8,5,1,8}[mode]);}
    void call(int v){
        if(phase!=Phase.BID||v>size||((mode==2||v!=0)&&v<minimum()))throw new IllegalArgumentException();
        calls[turn]=v;
        if(mode==2){
            turn=(turn+1)%n; if(turn==first)phase=Phase.PLAY;
            return;
        }
        if(v>0){owner=turn;bid=v;}
        int active=0;
        for(int a:calls)if(a!=0)active++;
        if(active==0||bid==size||(owner>=0&&active==1)){
            if(owner<0){owner=first;bid=minimum();}
            turn=owner;
            if(mode==3){
                hands.get(turn).addAll(kitty); kitty.clear();
                Collections.sort(hands.get(turn)); phase=Phase.BURY;
            }else phase=Phase.TRUMP;
        }else do{turn=(turn+1)%n;}while(calls[turn]==0);
    }
    void bury(){
        if(phase!=Phase.BURY||new HashSet<>(selected).size()!=4||selected.size()!=4||!hands.get(turn).containsAll(selected))throw new IllegalArgumentException();
        kitty.addAll(selected); hands.get(turn).removeAll(selected); selected.clear();phase=Phase.TRUMP;
    }
    void choose(int s){
        if(phase!=Phase.TRUMP||s<0||s>3)throw new IllegalArgumentException();
        trump=s;phase=Phase.PLAY;
    }
    int power(int c){return c%13+(c/13==trump?30:c/13==table.get(0)/13?15:0);}
    int winner(){
        int w=0;
        for(int i=1;i<table.size();i++)if(power(table.get(i))>power(table.get(w)))w=i;
        return w;
    }
    List<Integer> legal(){
        ArrayList<Integer> h=hands.get(turn),follow=new ArrayList<>(),cut=new ArrayList<>(),better=new ArrayList<>();
        if(table.isEmpty()){
            for(int c:h)if(c/13!=trump)follow.add(c);
            return broken||follow.isEmpty()?h:follow;
        }
        for(int c:h){
            if(c/13==table.get(0)/13)follow.add(c);
            if(c/13==trump)cut.add(c);
        }
        if(follow.isEmpty())follow=cut;
        if(follow.isEmpty())return h;
        int top=power(table.get(winner()));
        for(int c:follow)if(power(c)>top)better.add(c);
        return better.isEmpty()?follow:better;
    }
    void play(int card){
        if(phase!=Phase.PLAY||!legal().contains(card))throw new IllegalArgumentException();
        hands.get(turn).remove(Integer.valueOf(card)); table.add(card);seats.add(turn);
        if(card/13==trump)broken=true;
        if(table.size()==n){
            last=new ArrayList<>(table);lastSeats=new ArrayList<>(seats);
            turn=lastWinner=seats.get(winner()); taken[turn]++; phase=Phase.TRICK;
        }else turn=(turn+1)%n;
    }
    int score(int i){
        int count=taken[i]+(mode==0?taken[i+2]:0);
        int goal=mode==2?calls[i]:owner%total.length==i?bid:1;
        return count>=goal?count:-goal;
    }
    int preferred(){
        int[] weight=new int[4]; int best=0;
        for(int c:hands.get(turn))weight[c/13]+=14+c%13;
        for(int s=1;s<4;s++)if(weight[s]>weight[best])best=s;
        return best;
    }
    void step(){
        List<Integer> h=hands.get(turn);
        int suit=mode==2?0:preferred();
        switch(phase){
            case BID:
                double strength=mode==0?3:mode==3?2:0;
                for(int c:h)strength+=Math.max(0,c%13-8)*0.23+(c/13==suit?0.45:0);
                int v=Math.max(1,Math.min(size,(int)Math.round(strength)));
                call(v>=minimum()?v:0);break;
            case BURY:
                ArrayList<Integer> sorted=new ArrayList<>(h);
                sorted.sort(Comparator.comparingInt(c->c%13+(c/13==suit?14:0)));
                selected.clear();selected.addAll(sorted.subList(0,4));bury();break;
            case TRUMP:choose(suit);break;
            case PLAY:
                ArrayList<Integer> a=new ArrayList<>(legal());
                a.sort(Comparator.comparingInt(c->c%13));
                int pick=a.get(0);
                if(table.isEmpty())pick=a.get(a.size()-1);
                else if(mode!=0||seats.get(winner())%2!=turn%2){
                    for(int c:a)if(power(c)>power(table.get(winner()))){pick=c;break;}
                }
                play(pick);break;
            case TRICK:
                table.clear();seats.clear();phase=h.isEmpty()?Phase.DONE:Phase.PLAY;
                if(phase==Phase.DONE)for(int i=0;i<total.length;i++)total[i]+=score(i);
                break;
            default:throw new IllegalStateException();
        }
    }
}
