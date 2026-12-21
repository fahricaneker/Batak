package com.fahricaneker.batak;

import java.io.*;
import static com.fahricaneker.batak.Game.Phase.*;

public class MixedRoomTest {
    public static void main(String[] args)throws Exception{
        for(boolean partners:new boolean[]{true,false}){
            assert Room.position(1,partners)==(partners?2:1);
            for(int n=1;n<=4;n++)for(int level=0;level<4;level++)run(n,level,partners);
        }
        System.out.println("32 mixed tables passed including takeover, partner control and return");
    }
    static void run(int n,int level,boolean partners)throws Exception{
        try(Room room=new Room("12345678")){
            String[] ids={"A","B","C","D"};
            room.botDelay=2;room.trickDelay=1;room.level=level;
            for(int i=n;i<4;i++)room.automate(Room.position(i,partners),true);
            final int[] last={-1};
            room.startInternet(ids,ids,(users,packets)->{
                try{
                    for(int i=0;i<4;i++){
                        Room.ViewState v=new Room.ViewState(new DataInputStream(new ByteArrayInputStream(packets[i])));
                        assert v.seq>=last[0];last[0]=v.seq;
                        for(int j=1;j<4;j++)if(j!=v.g.openSeat())assert v.g.hands.get(j).isEmpty();
                    }
                }catch(IOException e){throw new AssertionError(e);}
            });
            long end=System.nanoTime()+6000000000L;
            boolean checked=false;
            while(!room.closed&&System.nanoTime()<end){
                synchronized(room){
                    Game g=room.game;
                    int p=g.controller();
                    if(g.phase!=DONE&&g.phase!=TRICK&&!room.bots[p]){
                        if(!checked){
                            room.automate(p,true);
                            int seq=room.version;
                            room.move(p,seq,313);assert room.version==seq;
                            room.automate(p,false);assert room.names[p].equals(ids[p]);
                            checked=true;
                        }
                        int action=g.phase==BID?313:g.phase==TRUMP?320:g.legal().get(0);
                        room.move(p,room.version,action);
                    }
                }
                Thread.sleep(1);
            }
            assert checked&&room.closed&&room.game.phase==DONE&&room.game.tricks.size()==13;
            assert room.version==last[0]&&room.game.difficulty==level;
        }
    }
}
