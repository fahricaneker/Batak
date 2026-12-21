package com.fahricaneker.batak;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.security.SecureRandom;
import static com.fahricaneker.batak.Game.Phase.*;

// One authoritative, single-deal Eşli table. Never receive serialized Java objects.
final class Room implements Closeable {
    static final int PORT=24891;
    static final SecureRandom RNG=new SecureRandom();
    static String pin(){return Integer.toString(100000+RNG.nextInt(900000));}
    interface Result {void award(String[] users,String[] names,int side);}
    final String code;
    final String[] names=new String[4],users=new String[4];
    final Socket[] clients=new Socket[4];
    final DataOutputStream[] streams=new DataOutputStream[4];
    volatile boolean closed;
    volatile int count;int version;
    volatile Game game;
    ServerSocket server;
    Result result;
    final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor();
    Room(String id){code=id;timer.schedule(()->{if(game==null)close();},10,TimeUnit.MINUTES);}
    void host()throws IOException{
        server=new ServerSocket(PORT,5);
        new Thread(()->{
            while(!closed)try{
                Socket s=server.accept();
                try{
                    s.setSoTimeout(4000);
                    DataInputStream in=new DataInputStream(s.getInputStream());
                    if(!in.readUTF().equals(code)){s.close();continue;}
                    join(s,in.readUTF(),pin());
                }catch(IOException ex){s.close();}
            }catch(IOException ex){break;}
        }).start();
    }
    static String clean(String s,int n){
        String v=s.replaceAll("[\\p{Cc}\\p{Cf}]","").trim();
        return v.substring(0,v.offsetByCodePoints(0,Math.min(n,v.codePointCount(0,v.length()))));
    }
    synchronized void join(Socket s,String name,String uid)throws IOException{
        if(closed||count==4||Arrays.asList(users).contains(uid)){s.close();return;}
        s.setSoTimeout(180000);s.setTcpNoDelay(true);
        int p=count;
        streams[p]=new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
        clients[p]=s;users[p]=uid;names[p]=clean(name,7);
        if(names[p].isEmpty())names[p]="Oyuncu";
        count++;
        if(count==4){game=new Game(0);game.rng=RNG;game.round=0;game.deal();}
        broadcast("");
        new Thread(()->{
            try{
                DataInputStream in=new DataInputStream(s.getInputStream());
                long last=0;
                while(!closed){
                    int seq=in.readInt(),action=in.readInt();
                    if(action==-1){
                        String msg=clean(in.readUTF(),22);
                        long now=System.nanoTime();
                        if(!msg.isEmpty()&&now-last>900000000L){last=now;broadcast(names[p]+" • "+msg);}
                    }else if(action!=-2)move(p,seq,action);
                }
            }catch(IOException ignored){}finally{close();}
        }).start();
    }
    synchronized void move(int p,int seq,int action){
        if(closed||seq!=version||game==null||bots[p]||game.controller()!=p||game.phase==TRICK||game.phase==DONE)return;
        try{
            if(game.phase==BID&&action>=300&&action<=313)game.call(action-300);
            else if(game.phase==TRUMP&&action>=320&&action<=323)game.choose(action-320);
            else if(game.phase==PLAY&&action>=0&&action<52)game.play(action);
            else return;
        }catch(IllegalArgumentException ignore){return;}
        advanced();
    }
    final boolean[] bots=new boolean[4];
    final String[] original=new String[4];
    ScheduledFuture<?> pending;
    int botDelay=860,trickDelay=1450;
    static int position(int slot,boolean partners){
        return partners&&(slot==1||slot==2)?3-slot:slot;
    }
    synchronized void automate(int p,boolean on){
        if(closed||bots[p]==on)return;
        bots[p]=on;
        if(game==null)return;
        names[p]=on?"Bot "+(p+1):original[p];
        broadcast(on?original[p]+" yerine bot":original[p]+" döndü");
        if(game.phase!=TRICK&&game.phase!=DONE&&game.controller()==p)schedule();
    }
    private void advanced(){
        version++;broadcast("");
        if(game.phase==DONE){
            if(result!=null)result.award(users,names,game.total[0]>game.total[1]?0:1);
            close();
        }else schedule();
    }
    private void schedule(){
        if(pending!=null)pending.cancel(false);
        if(closed||game.phase==DONE)return;
        boolean collect=game.phase==TRICK;
        if(!collect&&!bots[game.controller()])return;
        int seq=version;
        pending=timer.schedule(()->{
            synchronized(this){
                if(closed||seq!=version||!collect&&!bots[game.controller()])return;
                game.step();advanced();
            }
        },collect?trickDelay:botDelay,TimeUnit.MILLISECONDS);
    }
    int level=1;
    interface Network { void publish(String[] recipients,byte[][] packets); }
    Network network;
    synchronized void startInternet(String[] ids,String[] labels,Network transport){
        if(closed||game!=null||ids.length!=4||new HashSet<>(Arrays.asList(ids)).size()!=4)throw new IllegalStateException();
        System.arraycopy(ids,0,users,0,4);System.arraycopy(labels,0,names,0,4);
        count=4;network=transport;
        System.arraycopy(labels,0,original,0,4);
        for(int i=0;i<4;i++)if(bots[i])names[i]="Bot "+(i+1);
        game=new Game(0);game.rng=RNG;game.round=0;game.difficulty=level;game.deal();broadcast("");schedule();
    }
    synchronized void broadcast(String chat){
        if(closed)return;
        try{
            byte[][] packets=new byte[4][];
            for(int p=0;p<count;p++){
                ByteArrayOutputStream bytes=network==null?null:new ByteArrayOutputStream();
                DataOutputStream out=bytes==null?streams[p]:new DataOutputStream(bytes);
                out.writeUTF(code);out.writeByte(count);out.writeUTF(chat);out.writeInt(version);
                if(game!=null)write(out,p);
                out.flush();
                if(bytes!=null)packets[p]=bytes.toByteArray();
            }
            if(network!=null)network.publish(users.clone(),packets);
        }catch(IOException e){close();}
    }
    static void list(DataOutputStream out,List<Integer> v,int shift)throws IOException{
        out.writeByte(v.size());
        for(int c:v)out.writeByte(shift<0?c:(c+4-shift)%4);
    }
    void write(DataOutputStream out,int p)throws IOException{
        Game g=game;
        out.writeByte(g.phase.ordinal());out.writeByte((g.turn+4-p)%4);
        out.writeByte(g.owner<0?-1:(g.owner+4-p)%4);
        out.writeByte(g.trump);out.writeByte(g.bid);out.writeBoolean(g.broken);
        for(int i=0;i<4;i++){
            int j=(i+p)%4;
            out.writeUTF(names[j]);out.writeByte(g.calls[j]);out.writeByte(g.taken[j]);
            list(out,j==p||j==g.openSeat()?g.hands.get(j):Collections.emptyList(),-1);
        }
        list(out,g.table,-1);list(out,g.seats,p);
        out.writeByte(g.tricks.size());
        for(Game.Trick t:g.tricks){
            list(out,t.cards,-1);list(out,t.players,p);out.writeByte((t.winner+4-p)%4);
        }
    }
    static int number(DataInputStream in,int min,int max)throws IOException{
        int x=in.readByte();if(x<min||x>max)throw new IOException();return x;
    }
    static ArrayList<Integer> read(DataInputStream in,int n,int max)throws IOException{
        ArrayList<Integer> h=new ArrayList<>();
        for(int i=number(in,0,n);i>0;i--)h.add(number(in,0,max));
        return h;
    }
    static final class ViewState {
        Game g;String id,msg;int count,seq;String[] names=new String[4];
        ViewState(DataInputStream in)throws IOException{
            id=clean(in.readUTF(),8);count=number(in,1,4);msg=clean(in.readUTF(),34);seq=in.readInt();
            if(count<4)return;
            g=new Game(0);
            g.phase=Game.Phase.values()[number(in,0,5)];
            g.turn=number(in,0,3);g.owner=number(in,-1,3);g.trump=number(in,-1,3);
            g.bid=number(in,0,13);g.broken=in.readBoolean();
            for(int i=0;i<4;i++){
                names[i]=clean(in.readUTF(),7);g.calls[i]=number(in,-1,13);g.taken[i]=number(in,0,13);
                g.hands.set(i,read(in,13,51));
            }
            g.table=read(in,4,51);g.seats=read(in,4,3);
            if(g.table.size()!=g.seats.size()||g.phase==TRICK&&g.table.size()!=4)throw new IOException();
            for(int i=number(in,0,13);i>0;i--){
                g.last=read(in,4,51);g.lastSeats=read(in,4,3);g.lastWinner=number(in,0,3);
                if(g.last.size()!=4||g.lastSeats.size()!=4)throw new IOException();
                g.tricks.add(new Game.Trick(g));
            }
            if(g.phase==BURY||g.phase==BID&&g.bid>=13||g.phase!=BID&&g.owner<0||
               (g.phase==PLAY||g.phase==TRICK||g.phase==DONE)&&g.trump<0)throw new IOException();
            if(g.phase==DONE){g.total=new int[]{g.score(0),g.score(1)};g.history.add(g.total.clone());}
        }
    }
    public synchronized void close(){
        if(closed)return;
        closed=true;
        timer.shutdownNow();
        for(Socket s:clients)if(s!=null)try{s.close();}catch(IOException ignored){}
        for(DataOutputStream stream:streams)if(stream!=null)try{stream.close();}catch(IOException ignored){}
        if(server!=null)try{server.close();}catch(IOException ignored){}
    }
}
