package com.fahricaneker.batak;

import android.util.Base64;
import com.google.firebase.database.*;
import java.io.*;
import java.util.*;
import static com.fahricaneker.batak.Table.*;
import static com.fahricaneker.batak.Social.str;

final class CloudLink extends Link {
    final Social social;
    final String uid;
    final DatabaseReference db;
    DatabaseReference table,ad,own;
    String id;
    boolean owner,pub,started,finished,registered;
    int seat;
    final ArrayList<Runnable> detach=new ArrayList<>();
    final String[] ids=new String[4],labels=new String[4],previous=new String[4];
    final long[] lastChat=new long[4];
    CloudLink(Social s){super(s.app);social=s;db=s.db;uid=s.uid;}
    boolean active(){return !closed&&app.link==this&&social.current(uid);}
    void fail(String reason){
        if(!active()||finished)return;
        app.dropped(this);app.message(reason);
    }
    interface Watch{void update(DataSnapshot s);}
    void listen(DatabaseReference ref,Watch watch){
        ValueEventListener event=new ValueEventListener(){
            public void onDataChange(DataSnapshot data){if(active()&&!finished)watch.update(data);}
            public void onCancelled(DatabaseError e){fail("Bağlantı kesildi.");}
        };
        detach.add(()->ref.removeEventListener(event));ref.addValueEventListener(event);
    }
    void refs(String code){
        id=code;table=db.child("tables/"+id);ad=db.child("open/"+id);
    }
    void create(boolean visible){
        owner=true;pub=visible;seat=0;
        refs(""+(10000000+Room.RNG.nextInt(90000000)));
        Map<String,Object> meta=new HashMap<>();meta.put("host",uid);meta.put("public",pub);meta.put("hall",app.t.hall);
        meta.put("slots",Collections.singletonMap("0",uid));
        table.child("meta").get().addOnSuccessListener(existing->{
            if(!active())return;
            if(existing.exists()){create(pub);return;}
            table.setValue(Collections.singletonMap("meta",meta)).addOnCompleteListener(task->{
                if(!task.isSuccessful()){fail("Oda kurulamadı.");return;}
                if(!active()){table.removeValue();return;}
                own=table;ready();
            });
        }).addOnFailureListener(e->fail("Firebase bağlantısı kurulamadı."));
    }
    void join(String code,boolean quick){
        refs(code);take(quick,0);
    }
    void take(boolean quick,int attempts){
        table.child("meta").get().addOnSuccessListener(d->{
            if(!active())return;
            pub=Boolean.TRUE.equals(d.child("public").getValue());
            if(pub)app.t.hall=social.hall(d);
            int free=0;
            for(int i=1;i<4;i++)if(!d.child("slots/"+i).exists()){free=i;break;}
            if(!d.exists()||d.child("started").exists()||free==0||attempts>3||quick&&!pub){
                if(quick)create(true);else fail("Oda kapalı, dolu veya kod yanlış.");
                return;
            }
            seat=free;
            DatabaseReference slot=table.child("meta/slots/"+seat);
            slot.setValue(uid).addOnCompleteListener(t->{
                if(!t.isSuccessful()){if(active())take(quick,attempts+1);return;}
                if(!active()){slot.removeValue();return;}
                own=slot;ready();
            });
        }).addOnFailureListener(e->fail("Odaya erişilemedi."));
    }
    void ready(){
        own.onDisconnect().removeValue().addOnSuccessListener(v->{
            if(!active()){own.onDisconnect().cancel();return;}
            registered=true;
            app.t.roomInfo=id;app.t.roomLabel=pub?app.t.hallName()+" • Açık oda":"Özel oda";app.t.inviteReady=owner;
            app.message("");
            listen(table.child("meta"),this::lobby);
            listen(table.child("hands/"+uid),this::receivePacket);
        }).addOnFailureListener(e->fail("Koltuk kaydedilemedi."));
    }
    void lobby(DataSnapshot meta){
        if(!meta.exists()||!uid.equals(str(meta.child("slots/"+seat)))){fail("Masa kapandı.");return;}
        int n=0;
        for(int i=0;i<4;i++){
            String u=str(meta.child("slots/"+i));
            if(started&&!u.equals(ids[i])){fail("Oyuncu ayrıldı. Masa kapandı.");return;}
            ids[i]=u;if(!u.isEmpty())n++;
        }
        if(started)return;
        app.t.chat=n+" / 4 oyuncu";app.message("");
        if(owner&&pub){
            if(n<4){
                Map<String,Object> row=new HashMap<>();row.put("host",uid);row.put("hall",app.t.hall);row.put("free",4-n);row.put("label",app.t.club.name+"   •   "+n+" / 4");
                ad.setValue(row).addOnSuccessListener(v->{
                    if(active()&&!started)ad.onDisconnect().removeValue();
                }).addOnFailureListener(e->fail("Açık oda listelenemedi."));
            }else ad.removeValue();
        }
        if(n!=4)return;
        if(!owner){started=meta.child("started").exists();return;}
        started=true;
        table.child("meta/started").setValue(true).addOnSuccessListener(v->{
            if(active())loadName(0);
        }).addOnFailureListener(e->fail("Oyun başlatılamadı."));
    }
    void loadName(int i){
        if(!active())return;
        if(i==4){
            host=new Room(id);
            host.startInternet(ids,labels,(players,packets)->app.runOnUiThread(()->{
                if(!active())return;
                Map<String,Object> patch=new HashMap<>();
                for(int k=0;k<4;k++)patch.put("hands/"+players[k],Base64.encodeToString(packets[k],Base64.NO_WRAP));
                table.updateChildren(patch).addOnFailureListener(e->fail("El gönderilemedi."));
            }));
            listen(table.child("actions"),this::commands);
            return;
        }
        db.child("players/"+ids[i]+"/name").get().addOnSuccessListener(d->{
            String name=Room.clean(str(d),7);labels[i]=name.isEmpty()?"Kişi "+(i+1):name;
            loadName(i+1);
        }).addOnFailureListener(e->fail("Oyuncu bilgisi alınamadı."));
    }
    void commands(DataSnapshot actions){
        if(host==null||host.closed)return;
        for(int i=0;i<4;i++){
            String a=str(actions.child(""+i));
            if(a.isEmpty()||a.equals(previous[i]))continue;
            previous[i]=a;
            String[] parts=a.split(":",4);
            if(parts.length!=4)continue;
            try{
                int seq=Integer.parseInt(parts[1]),move=Integer.parseInt(parts[2]);
                if(move==-1){
                    long now=android.os.SystemClock.elapsedRealtime();
                    if(now-lastChat[i]>850){lastChat[i]=now;host.broadcast(labels[i]+" • "+Room.clean(parts[3],22));}
                }else host.move(i,seq,move);
            }catch(NumberFormatException ignored){}
        }
    }
    void receivePacket(DataSnapshot packet){
        if(!packet.exists())return;
        try{
            byte[] raw=Base64.decode(str(packet),Base64.NO_WRAP);
            Room.ViewState v=new Room.ViewState(new DataInputStream(new ByteArrayInputStream(raw)));
            if(v.g==null||!id.equals(v.id)||v.seq<version)throw new IOException();
            if(v.seq>version)social.hide();
            finished=v.g.phase==Game.Phase.DONE;
            app.receive(this,v,"");
        }catch(IOException|IllegalArgumentException e){fail("Masa verisi okunamadı.");}
    }
    @Override void send(int action,String message){
        if(!active()||!started||finished)return;
        String payload=UUID.randomUUID()+":"+version+":"+action+":"+Room.clean(message,22);
        table.child("actions/"+seat).setValue(payload).addOnFailureListener(e->fail("Hamle iletilemedi."));
    }
    @Override public void close(){
        if(closed)return;
        super.close();social.hide();
        for(Runnable stop:detach)stop.run();
        if(own!=null){
            if(owner&&pub){ad.removeValue();ad.onDisconnect().cancel();}
            own.removeValue();own.onDisconnect().cancel();
        }
    }
}
