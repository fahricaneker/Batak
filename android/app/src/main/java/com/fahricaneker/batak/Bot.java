package com.fahricaneker.batak;

import java.util.*;

final class Bot {
    static long suit(int s){return 8191L<<(s*13);}
    static long bit(int c){return 1L<<c;}
    static long mask(List<Integer> cards){
        long r=0;for(int c:cards)r|=bit(c);return r;
    }
    static int bid(Game g,int trump){
        List<Integer> h=g.hands.get(g.turn);
        int[] len=new int[4];for(int c:h)len[c/13]++;
        double value=g.mode==0?3.25:g.mode==3?2.1:0;
        for(int c:h){
            int r=c%13,s=c/13;
            if(r==12)value+=.95;
            if(r==11)value+=len[s]>=2?.62:.28;
            if(r==10)value+=len[s]>=3?.34:.12;
            if(r==9&&len[s]>=4)value+=.16;
            if(s==trump)value+=r>=11?.12:.30;
        }
        value+=Math.max(0,len[trump]-(g.n==3?5:4))*.48;
        for(int s=0;s<4;s++)if(s!=trump&&len[s]<2&&len[trump]>=4)value+=.28;
        value+=(g.rng.nextDouble()-.5)*new double[]{3.2,1.6,.9,.55}[g.difficulty];
        if(g.mode==2)return Math.max(1,Math.min(g.size,(int)Math.floor(value-.12)));
        if(g.mode==0&&g.owner>=0&&g.owner%2==g.turn%2)return 0;
        // Ece avoids marginal contracts. Ada occasionally pushes a borderline hand.
        if(g.turn==1)value-=.32;
        if(g.turn==3&&value>=g.minimum()-1.3&&g.rng.nextDouble()<.24)value+=1.1;
        if(value<g.minimum()-.42)return 0;
        if(value<g.minimum()+.45&&g.rng.nextDouble()<.24)return 0;
        // A raise reveals little about the final ceiling of the hand.
        int raise=value>=g.minimum()+1.8&&g.rng.nextDouble()<.23?1:0;
        return Math.min(g.size,g.minimum()+raise);
    }
    static int pick(Game g){
        List<Integer> moves=g.legal();
        if(moves.size()==1)return moves.get(0);
        if(g.difficulty==0&&g.rng.nextDouble()<.72)return moves.get(g.rng.nextInt(moves.size()));
        int low=moves.get(0),high=low;
        for(int c:moves){
            if(c%13<low%13)low=c;
            if(c%13>high%13)high=c;
        }
        if(g.difficulty<2){
            if(g.table.isEmpty()&&g.turn==1&&high%13<11)return low;
            if(g.table.isEmpty()&&g.turn==3)for(int c:moves)if(c/13==g.trump)return c;
            return g.table.isEmpty()?high:low;
        }
        return new Bot(g).search(moves,low);
    }

    // Public information only. Only the exposed partner and the acting bot have known hands.
    final Game g;
    final int me,n,trump;
    final long[] deal=new long[5],sim=new long[4];
    final int[] remaining=new int[5],pool=new int[52],counts=new int[4];
    int length,budget;
    Bot(Game game){
        g=game;me=g.turn;n=g.n;trump=g.trump;
        deal[me]=mask(g.hands.get(me));
        long known=g.seen|deal[me];
        int controller=g.controller();
        if(controller!=me){deal[controller]=mask(g.hands.get(controller));known|=deal[controller];}
        int open=g.openSeat();
        if(open>=0){deal[open]=mask(g.hands.get(open));known|=deal[open];}
        if(g.mode==3&&me==g.owner)known|=mask(g.kitty);
        for(int c=0;c<52;c++)if((known&bit(c))==0)pool[length++]=c;
    }
    boolean sample(){
        for(int p=0;p<n;p++)if(p!=me&&p!=g.openSeat()&&p!=g.controller()){deal[p]=0;remaining[p]=g.hands.get(p).size();}
        remaining[4]=g.mode==3&&me!=g.owner?4:0;
        deal[4]=0;
        for(int i=length-1;i>0;i--){
            int j=g.rng.nextInt(i+1),tmp=pool[i];pool[i]=pool[j];pool[j]=tmp;
        }
        // Allocate cards with fewer possible owners first.
        int offset=0;
        for(int k=n-1;k>=1;k--)for(int i=offset;i<length;i++){
            int excluded=0;
            for(int p=0;p<n;p++)if(p!=me&&(g.excluded[p]&bit(pool[i]))!=0)excluded++;
            if(excluded==k){int tmp=pool[offset];pool[offset++]=pool[i];pool[i]=tmp;}
        }
        budget=180;
        return assign(0);
    }
    boolean assign(int index){
        if(index==length)return true;
        if(--budget<0)return false;
        long b=bit(pool[index]);
        int choices=0,total=0;
        for(int p=0;p<5;p++)if(remaining[p]>0&&(p==4||(g.excluded[p]&b)==0)){
            choices|=1<<p;total+=remaining[p];
        }
        while(total>0&&budget>0){
            int pos=g.rng.nextInt(total),p=0;
            while((choices&(1<<p))==0||(pos-=remaining[p])>=0)p++;
            total-=remaining[p];choices^=1<<p;
            remaining[p]--;deal[p]|=b;
            if(assign(index+1))return true;
            remaining[p]++;deal[p]^=b;
        }
        return false;
    }
    int strength(int c,int lead){return c%13+(c/13==trump?30:c/13==lead?15:0);}
    int choice(int p,int num,int lead,int best,int leader,boolean broken,long seen){
        long h=sim[p],moves=h;
        if(num==0){
            if(!broken&&(h&~suit(trump))!=0)moves&=~suit(trump);
        }else{
            if((h&suit(lead))!=0)moves=h&suit(lead);
            else if((h&suit(trump))!=0)moves=h&suit(trump);
            long higher=moves&suit(best/13)&(-1L<<(best+1));
            if(higher!=0)moves=higher;
        }
        int pick=-1,score=Integer.MIN_VALUE;
        while(moves!=0){
            int c=Long.numberOfTrailingZeros(moves),s=c/13,r=c%13;
            moves&=moves-1;
            boolean master=(suit(s)&(-1L<<(c+1))&~(h|seen))==0;
            int v=-r;
            if(num==0){
                v+=master?35:0;
                if(s==trump&&g.owner==p&&Long.bitCount(h&suit(s))>=3)v+=14;
                if(Long.bitCount(h&suit(s))==1&&s!=trump)v+=6;
            }else if(strength(c,lead)>strength(best,lead)){
                if(num<n-1&&!(g.mode==0&&p%2==leader%2)&&master)v+=17;
            }else if(master||s==trump)v-=18;
            if(v>score){score=v;pick=c;}
        }
        return pick;
    }
    double rollout(int first){
        System.arraycopy(deal,0,sim,0,n);System.arraycopy(g.taken,0,counts,0,n);
        int p=me,num=g.table.size(),lead=num==0?-1:g.table.get(0)/13;
        int w=num==0?-1:g.winner(),best=w<0?-1:g.table.get(w),leader=w<0?-1:g.seats.get(w);
        boolean broken=g.broken;
        long seen=g.seen;
        int c=first;
        while(true){
            sim[p]^=bit(c);seen|=bit(c);
            if(c/13==trump)broken=true;
            if(num==0)lead=c/13;
            if(num==0||strength(c,lead)>strength(best,lead)){best=c;leader=p;}
            if(++num==n){
                counts[leader]++;p=leader;num=0;
                if(sim[p]==0)break;
            }else p=g.next(p);
            c=choice(p,num,lead,best,leader,broken,seen);
        }
        int mine=counts[me]+(g.mode==0?counts[(me+2)%4]:0);
        int own=g.mode==0?g.owner%2:g.owner;
        boolean bidder=g.mode==0?own==me%2:own==me;
        int goal=g.mode==2?g.calls[me]:bidder?g.bid:1;
        double value=mine+(mine>=goal?goal*.75:0);
        if(!bidder&&g.mode!=2){
            int opp=g.mode==0?g.size-mine:counts[g.owner];
            if(opp<g.bid)value+=g.bid*.52;
        }
        return value;
    }
    int search(List<Integer> moves,int fallback){
        double[] score=new double[52];
        int runs=g.difficulty==3?56:9,good=0;
        for(int i=0;i<runs;i++)if(sample()){
            good++;
            for(int c:moves)score[c]+=rollout(c);
        }
        if(good==0)return fallback;
        double best=-Double.MAX_VALUE;int pick=fallback;
        for(int c:moves){
            double v=score[c]/good-.002*(c%13)+g.rng.nextDouble()*(g.difficulty==3?.013:.19);
            if(v>best){best=v;pick=c;}
        }
        return pick;
    }
}
