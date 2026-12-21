package com.fahricaneker.batak;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import javax.net.ssl.*;
import static com.fahricaneker.batak.Table.*;

class Link implements Closeable {
    final MainActivity app;
    volatile Room host;
    volatile Socket socket;
    volatile boolean closed;
    DataOutputStream out;
    int version=-1;
    final ScheduledExecutorService writes=Executors.newSingleThreadScheduledExecutor();
    Link(MainActivity a){app=a;}
    static String address()throws IOException{
        for(NetworkInterface n:Collections.list(NetworkInterface.getNetworkInterfaces()))
            for(InetAddress ip:Collections.list(n.getInetAddresses()))
                if(ip instanceof Inet4Address&&ip.isSiteLocalAddress())return ip.getHostAddress();
        throw new IOException();
    }
    void connect(int type,String value,String token,String domain){
        String name=app.t.club.name;
        new Thread(()->{
            try{
                String place="";
                Socket s;
                if(type==HOST||type==JOIN){
                    String ip,pin;
                    if(type==HOST){
                        place=address();ip="127.0.0.1";pin=Room.pin();
                        host=new Room(pin);host.host();
                    }else{
                        String[] pair=value.trim().split("[ #:/]+");
                        if(pair.length!=2||!pair[0].matches("[0-9.]{7,15}")||!InetAddress.getByName(pair[0]).isSiteLocalAddress()||!pair[1].matches("[0-9]{6}"))throw new IOException();
                        place=ip=pair[0];pin=pair[1];
                    }
                    socket=s=new Socket();
                    s.connect(new InetSocketAddress(ip,Room.PORT),5000);
                    out=new DataOutputStream(s.getOutputStream());out.writeUTF(pin);out.writeUTF(name);
                }else{
                    SSLSocket tls=(SSLSocket)SSLSocketFactory.getDefault().createSocket();
                    socket=s=tls;
                    tls.connect(new InetSocketAddress(domain,Room.PORT),6000);tls.setSoTimeout(10000);
                    SSLParameters params=tls.getSSLParameters();params.setEndpointIdentificationAlgorithm("HTTPS");
                    tls.setSSLParameters(params);tls.startHandshake();
                    out=new DataOutputStream(s.getOutputStream());out.writeUTF(token);out.writeInt(type);out.writeUTF(value);out.writeUTF(name);
                }
                if(closed)return;
                DataInputStream in=new DataInputStream(new BufferedInputStream(s.getInputStream()));
                s.setSoTimeout(185000);
                if(type==RANK){
                    String[] rows=new String[Room.number(in,0,10)];
                    for(int i=0;i<rows.length;i++)rows[i]=Room.clean(in.readUTF(),28);
                    app.runOnUiThread(()->app.ranks(this,rows));return;
                }
                String location=place;
                writes.scheduleAtFixedRate(()->write(-2,"",0),40,40,TimeUnit.SECONDS);
                while(!closed){
                    Room.ViewState v=new Room.ViewState(in);
                    app.runOnUiThread(()->app.receive(this,v,location));
                    if(v.g!=null&&v.g.phase==Game.Phase.DONE)return;
                }
            }catch(Exception ex){
                if(!closed)app.runOnUiThread(()->app.dropped(this));
            }finally{close();}
        }).start();
    }
    void leave(){close();}
    void lobbyAction(int code){}
    void send(int action,String text){
        int seq=version;
        if(!closed)try{writes.execute(()->write(action,text,seq));}catch(RejectedExecutionException ignored){}
    }
    void write(int action,String text,int seq){
        try{
            out.writeInt(seq);out.writeInt(action);if(action==-1)out.writeUTF(text);out.flush();
        }catch(IOException e){app.runOnUiThread(()->app.dropped(this));close();}
    }
    public void close(){
        closed=true;writes.shutdownNow();
        if(socket!=null)try{socket.close();}catch(IOException ignored){}
        if(host!=null)host.close();
    }
}
