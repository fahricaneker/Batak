package com.fahricaneker.batak;
import java.io.*;
import java.net.*;
import static com.fahricaneker.batak.Game.Phase.*;
public class RoomTest {
    public static void main(String[] args)throws Exception{
        Club c=new Club();c.today(1);assert c.claim(0)&&!c.claim(0);
        assert c.buy(1)&&c.coins==90&&!c.buy(3);
        c.today(2);assert c.claim(0);c.saved=new Game(0);c.saved.call(8);
        ByteArrayOutputStream b=new ByteArrayOutputStream();c.save(b);
        Club copy=Club.load(new ByteArrayInputStream(b.toByteArray()));
        assert copy.saved.bid==8&&copy.coins==130&&copy.has(1);
        try(Room r=new Room(Room.pin())){
            r.host();
            DataInputStream[] ins=new DataInputStream[4];
            DataOutputStream[] outs=new DataOutputStream[4];
            Socket[] socket=new Socket[4];
            for(int i=0;i<4;i++){
                Socket s=socket[i]=new Socket("127.0.0.1",Room.PORT);s.setSoTimeout(5000);
                outs[i]=new DataOutputStream(s.getOutputStream());
                ins[i]=new DataInputStream(s.getInputStream());
                outs[i].writeUTF(r.code);outs[i].writeUTF("Test"+i);
                if(i<3)for(int j=0;j<=i;j++)assert new Room.ViewState(ins[j]).count==i+1;
            }
            boolean chat=false;
            for(int iteration=0;iteration<85;iteration++){
                Room.ViewState[] views=new Room.ViewState[4];
                for(int i=0;i<4;i++){
                    Room.ViewState v=views[i]=new Room.ViewState(ins[i]);
                    assert v.names[0].equals("Test"+i);
                    for(int seat=1;seat<4;seat++)if(seat!=v.g.openSeat())assert v.g.hands.get(seat).isEmpty();
                    if(iteration==1)assert v.msg.contains("Selam");
                }
                Game g=views[0].g;
                if(g.phase==DONE){
                    assert g.tricks.size()==13;
                    for(Socket s:socket)s.close();
                    System.out.println("Four clients, chat, privacy, partner turns, score and saved progress passed");return;
                }
                if(g.phase==TRICK)continue;
                int p=g.controller();Game local=views[p].g;
                assert local.humanTurn();
                int action=local.phase==BID?313:local.phase==TRUMP?320:local.legal().get(0);
                DataOutputStream out=outs[p];
                out.writeInt(views[p].seq);
                if(!chat){out.writeInt(-1);out.writeUTF("Selam");chat=true;}
                else{out.writeInt(action);out.writeInt(views[p].seq);out.writeInt(action);}
                out.flush();
            }
            throw new AssertionError();
        }
    }
}
