package com.fahricaneker.batak;

import java.util.*;
import java.io.*;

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
    final ArrayList<int[]> history=new ArrayList<>();
    ArrayList<Integer> last=new ArrayList<>(), lastSeats=new ArrayList<>();
    int lastWinner;
    static final class Trick implements Serializable {
        private static final long serialVersionUID=1;
        final ArrayList<Integer> cards,players;
        final int winner;
        Trick(Game g){
            cards=g.last;players=g.lastSeats;winner=g.lastWinner;
        }
    }
    final ArrayList<Trick> tricks=new ArrayList<>();
    ArrayList<ArrayList<Integer>> hands=new ArrayList<>();
    ArrayList<Integer> table=new ArrayList<>(), seats=new ArrayList<>(), kitty=new ArrayList<>(), selected=new ArrayList<>();
    static final String[] LEVELS={"Kolay","Normal","Zor","Çok zor"};
    int difficulty=1, direction=-1;
    Random rng=new Random();
    long seen, received;
    long[] excluded=new long[4];
    int next(int p){return (p+direction+n)%n;}
    Game(int m){
        mode=m; n=m==3?3:4; size=m==3?16:13;
        total=new int[m==0?2:n]; deal();
    }
    void deal(){
        first=turn=round==0?0:next(first); round++; received=0; seen=0; Arrays.fill(excluded,0); owner=-1; trump=mode==2?0:-1;
        bid=0; broken=false; phase=Phase.BID;
        calls=new int[n]; Arrays.fill(calls,-1); taken=new int[n];
        tricks.clear();last.clear();lastSeats.clear();hands.clear(); kitty.clear(); selected.clear(); table.clear(); seats.clear();
        for(int i=0;i<52;i++) kitty.add(i);
        Collections.shuffle(kitty,rng);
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
            turn=next(turn); if(turn==first)phase=Phase.PLAY;
            return;
        }
        if(v>0){owner=turn;bid=v;}
        int active=0;
        for(int a:calls)if(a!=0)active++;
        if(active==0||bid==size||(owner>=0&&active==1)){
            if(owner<0){owner=first;bid=minimum();}
            turn=owner;
            if(mode==3){
                for(int c:kitty)received|=1L<<c;
                hands.get(turn).addAll(kitty); kitty.clear();
                Collections.sort(hands.get(turn)); phase=Phase.BURY;
            }else phase=Phase.TRUMP;
        }else do{turn=next(turn);}while(calls[turn]==0);
    }
    void bury(){
        if(phase!=Phase.BURY||new HashSet<>(selected).size()!=4||selected.size()!=4||!hands.get(turn).containsAll(selected))throw new IllegalArgumentException();
        received=0; kitty.addAll(selected); hands.get(turn).removeAll(selected); selected.clear();phase=Phase.TRUMP;
    }
    void choose(int s){
        if(phase!=Phase.TRUMP||s<0||s>3)throw new IllegalArgumentException();
        trump=s;phase=Phase.PLAY;
    }
    int openSeat(){
        return mode==0&&owner>=0&&(phase==Phase.PLAY||phase==Phase.TRICK)?(owner+2)%4:-1;
    }
    // The winning bidder controls the exposed seat, but tricks stay with the playing seat.
    int controller(){return phase==Phase.PLAY&&turn==openSeat()?owner:turn;}
    boolean humanTurn(){return phase!=Phase.TRICK&&phase!=Phase.DONE&&controller()==0;}
    boolean partnerTurn(){return phase==Phase.PLAY&&humanTurn()&&turn==2;}
    // The timer must never choose a card for either human-controlled seat.
    boolean autoStep(){
        if(humanTurn()||phase==Phase.DONE)return false;
        step();
        return true;
    }
    boolean playFromTouch(int seat,int card){
        if(phase!=Phase.PLAY||!humanTurn()||turn!=seat||!legal().contains(card))return false;
        play(card);
        return true;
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
        if(!table.isEmpty()){
            int lead=table.get(0)/13, top=table.get(winner());
            if(card/13!=lead){
                excluded[turn]|=Bot.suit(lead);
                if(card/13!=trump)excluded[turn]|=Bot.suit(trump);
            }
            if(card/13==top/13&&card%13<top%13)
                excluded[turn]|=Bot.suit(top/13)&(-1L<<(top+1));
        }
        seen|=1L<<card;
        hands.get(turn).remove(Integer.valueOf(card)); table.add(card);seats.add(turn);
        if(card/13==trump)broken=true;
        if(table.size()==n){
            last=new ArrayList<>(table);lastSeats=new ArrayList<>(seats);
            turn=lastWinner=seats.get(winner()); taken[turn]++; tricks.add(new Trick(this));phase=Phase.TRICK;
        }else turn=next(turn);
    }
    int count(int i){return taken[i]+(mode==0?taken[i+2]:0);}
    int goal(int i){return mode==2?calls[i]:owner%total.length==i?bid:1;}
    int score(int i){
        int count=count(i),goal=goal(i);
        return count>=goal?count:-goal;
    }
    int limit=1;
    boolean complete(){return phase==Phase.DONE&&round>=limit;}
    static int rounds(int n){return n==4||n==8||n==12?n:1;}
    int onlineAction(int code){
        if(phase!=Phase.BURY)return code;
        if(code>=0&&code<52&&hands.get(0).contains(code)){
            if(!selected.remove(Integer.valueOf(code))&&selected.size()<4)selected.add(code);
        }else if(code==105&&selected.size()==4){
            int k=1;
            for(int c:selected)k=k*52+c;
            return k;
        }
        return -1;
    }
    boolean act(int p,int k){
        if(p!=controller())return false;
        try{
            if(phase==Phase.BID&&k>=300&&k<=300+size)call(k-300);
            else if(phase==Phase.BURY&&k>=7311616&&k<14623232){
                ArrayList<Integer> cards=new ArrayList<>();
                for(int i=0;i<4;i++){cards.add(k%52);k/=52;}
                if(new HashSet<>(cards).size()!=4||!hands.get(turn).containsAll(cards))return false;
                selected=cards;bury();
            }else if(phase==Phase.TRUMP&&k>=320&&k<=323)choose(k-320);
            else if(phase==Phase.PLAY&&k>=0&&k<52)play(k);
            else return false;
        }catch(IllegalArgumentException e){return false;}
        return true;
    }
    void sendList(DataOutputStream out,List<Integer> v,int shift)throws IOException{
        out.writeByte(v.size());
        for(int c:v)out.writeByte(shift<0?c:(c+n-shift)%n);
    }
    void packet(DataOutputStream out,int p,String[] names)throws IOException{
        if(mode!=0||limit!=1){
            out.writeByte(9);out.writeByte(mode);out.writeByte(limit);out.writeByte(round);
            out.writeByte(history.size());
            for(int[] row:history)for(int i=0;i<row.length;i++)out.writeByte(row[(p+i)%row.length]);
            List<Integer> fresh=new ArrayList<>();
            if(phase==Phase.BURY&&turn==p)for(int c:hands.get(p))if((received&(1L<<c))!=0)fresh.add(c);
            sendList(out,fresh,-1);
        }
        out.writeByte(phase.ordinal());out.writeByte((turn+n-p)%n);
        out.writeByte(owner<0?-1:(owner+n-p)%n);
        out.writeByte(trump);out.writeByte(bid);out.writeBoolean(broken);
        for(int i=0;i<n;i++){
            int j=(i+p)%n;
            out.writeUTF(names[j]);out.writeByte(calls[j]);out.writeByte(taken[j]);
            sendList(out,j==p||j==openSeat()?hands.get(j):Collections.emptyList(),-1);
        }
        sendList(out,table,-1);sendList(out,seats,p);
        out.writeByte(tricks.size());
        for(Trick t:tricks){
            sendList(out,t.cards,-1);sendList(out,t.players,p);out.writeByte((t.winner+n-p)%n);
        }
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
                call(Bot.bid(this,suit));break;
            case BURY:
                ArrayList<Integer> sorted=new ArrayList<>(h);
                int[] lengths=new int[4];
                for(int c:h)lengths[c/13]++;
                sorted.sort(Comparator.comparingInt(c->c%13*3+(c/13==suit?55:0)
                    +(difficulty>=2?lengths[c/13]+(c%13==12?60:0):0)));
                selected.clear();selected.addAll(sorted.subList(0,4));bury();break;
            case TRUMP:choose(suit);break;
            case PLAY:
                play(Bot.pick(this));break;
            case TRICK:
                table.clear();seats.clear();phase=h.isEmpty()?Phase.DONE:Phase.PLAY;
                if(phase==Phase.DONE){
                    int[] row=new int[total.length];
                    for(int i=0;i<total.length;i++){row[i]=score(i);total[i]+=row[i];}
                    history.add(row);
                }
                break;
            default:throw new IllegalStateException();
        }
    }
}
