package com.fahricaneker.batak;
import java.util.*;
import static com.fahricaneker.batak.Game.Phase.*;
public class GameTest {
    static void rooms()throws Exception{
        for(int mode=0;mode<4;mode++){
            Game g=new Game(mode);g.limit=4;
            String[] names={"A","B","C","D"};
            for(int r=1;r<=g.limit;r++){
                if(r>1)g.deal();
                do{
                    for(int p=0;p<g.n;p++){
                        java.io.ByteArrayOutputStream buf=new java.io.ByteArrayOutputStream();
                        java.io.DataOutputStream out=new java.io.DataOutputStream(buf);
                        out.writeUTF("12345678");out.writeByte(4);out.writeUTF("");out.writeInt(1);
                        g.packet(out,p,names);
                        Game v=new Room.ViewState(new java.io.DataInputStream(new java.io.ByteArrayInputStream(buf.toByteArray()))).g;
                        assert v.mode==mode&&v.round==r&&v.limit==4&&v.hands.get(0).equals(g.hands.get(p));
                        assert v.received==(p==g.turn?g.received:0);
                        assert v.total[0]==g.total[p%g.total.length];
                        for(int i=1;i<v.n;i++)if(i!=v.openSeat())assert v.hands.get(i).isEmpty();
                    }
                    if(g.phase==DONE)break;
                    if(g.phase==BURY){
                        int k=1;for(int c:g.hands.get(g.turn).subList(0,4))k=k*52+c;
                        if(!g.act(g.turn,k))throw new AssertionError();
                    }else g.step();
                }while(true);
                assert g.complete()==(r==4);
            }
        }
    }
    public static void main(String[] args)throws Exception{
        rooms();
        Game bury=new Game(3);
        List<Integer> incoming=new ArrayList<>(bury.kitty);
        bury.call(16);
        assert bury.phase==BURY && Long.bitCount(bury.received)==4;
        for(int c:incoming)assert (bury.received&(1L<<c))!=0;
        bury.selected.addAll(bury.hands.get(0).subList(0,4));
        bury.bury();
        assert bury.received==0 && bury.hands.get(0).size()==16;
        for(int mode=0;mode<4;mode++){
            for(int k=0;k<250;k++){
                Game g=new Game(mode);
                for(int round=1;round<=4;round++){
                    if(round>1)g.deal();
                    Set<Integer> cards=new HashSet<>();
                    int steps=0;
                    while(g.phase!=DONE){
                        if(++steps>150)throw new AssertionError();
                        if(g.phase==TRICK)cards.addAll(g.table);
                        g.step();
                    }
                    cards.addAll(g.kitty);
                    assert cards.size()==52;
                    assert Arrays.stream(g.taken).sum()==g.size;
                    assert g.kitty.size()==(mode==3?4:0);
                }
            }
            System.out.println(Game.MODES[mode]+" OK");
        }
        Game g=new Game(3);
        for(int i=0;i<3;i++)g.call(0);
        assert g.phase==BURY&&g.hands.get(0).size()==20;
        g.step();assert g.hands.get(0).size()==16&&g.phase==TRUMP;
        g=new Game(2);g.table.add(18);g.hands.set(0,new ArrayList<>(Arrays.asList(2,7,14,21)));
        assert g.legal().equals(Arrays.asList(21));
        g.table.clear();g.table.add(29);g.table.add(5);
        assert g.legal().equals(Arrays.asList(7));
    }
}
