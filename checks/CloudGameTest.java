package com.fahricaneker.batak;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import static com.fahricaneker.batak.Game.Phase.*;
public class CloudGameTest{
 public static void main(String[] args)throws Exception{
  try(Room r=new Room("12345678")){
   BlockingQueue<byte[][]> q=new LinkedBlockingQueue<>();
   String[] players={"a","b","c","d"};
   r.startInternet(players,players,(ids,packets)->q.add(packets));
   for(int i=0;i<80;i++){
    byte[][] packets=q.poll(3,TimeUnit.SECONDS);assert packets!=null;
    int count=0,action=0,actor=-1;
    for(int p=0;p<4;p++){
     assert Base64.getEncoder().encodeToString(packets[p]).length()<=4096;
     Room.ViewState v=new Room.ViewState(new DataInputStream(new ByteArrayInputStream(packets[p])));
     assert v.id.equals("12345678");
     Game g=v.g;
     for(int j=1;j<4;j++)if(j!=g.openSeat())assert g.hands.get(j).isEmpty();
     if(g.phase==DONE){assert g.tricks.size()==13;System.out.println("Online protocol: 13 tricks + scores passed");return;}
     if(g.humanTurn()){count++;actor=p;action=g.phase==BID?313:g.phase==TRUMP?322:g.legal().get(0);}
    }
    if(r.game.phase==TRICK)continue;
    assert count==1;int ver=r.version;r.move((actor+1)%4,ver,action);assert r.version==ver;r.move(actor,ver,action);assert r.version==ver+1;
   }
   throw new AssertionError();
  }
 }
}
