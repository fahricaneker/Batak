package com.fahricaneker.batak;
import java.util.*;
import static com.fahricaneker.batak.Game.Phase.*;
public class GameTest {
    public static void main(String[] args){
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
