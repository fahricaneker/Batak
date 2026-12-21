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
    boolean quick,locking,partners,away,online=true;
    int level,mode,rounds=1,revision;
    int cap(){return mode==3?3:4;}
    void chairs(DataSnapshot meta,Desk desk,int rev,int i,int n){
        if(!active()||started||revision!=rev)return;
        if(i==cap()){
            app.t.waiting=desk;app.message("");
            if(owner&&pub&&n<cap()){
                Map<String,Object> row=new HashMap<>();row.put("host",uid);row.put("hall",app.t.hall);
                row.put("quick",quick);row.put("free",cap()-n);row.put("label",app.t.club.name+" • "+n+" / "+cap());
                row.put("mode",mode);row.put("rounds",rounds);row.put("chairs",Arrays.asList(desk.seats));
                ad.setValue(row).addOnSuccessListener(v->{
                    if(active()&&!started)ad.onDisconnect().removeValue();
                }).addOnFailureListener(e->fail("Açık oda listelenemedi."));
            }
            return;
        }
        String u=str(meta.child("slots/"+i));
        if(u.isEmpty()){chairs(meta,desk,rev,i+1,n);return;}
        db.child("players/"+u+"/name").get().addOnCompleteListener(task->{
            String name=task.isSuccessful()?Room.clean(str(task.getResult()),8):"";
            desk.seats[i]=""+(u.hashCode()&3)+(name.isEmpty()?"Oyuncu":name);
            chairs(meta,desk,rev,i+1,n);
        });
    }
    final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
    final boolean[] vacant=new boolean[4];
    String signal(int code){return UUID.randomUUID()+":0:"+code+":";}
    int pos(int slot){return Room.position(slot,partners);}
    final ArrayList<Runnable> detach=new ArrayList<>();
    final String[] ids=new String[4],labels=new String[4],previous=new String[4];
    final long[] lastChat=new long[4];
    CloudLink(Social s){super(s.app);social=s;db=s.db;uid=s.uid;}
    boolean active(){return !closed&&(app.link==this||social.background==this)&&social.current(uid);}
    void fail(String reason){
        if(!active()||finished)return;
        if(away){close();return;}
        close();app.dropped(this);if(id!=null&&id.equals(app.t.returnCode))app.t.returnCode="";app.message(reason);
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
        meta.put("quick",quick);meta.put("mode",mode);meta.put("rounds",rounds);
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
            Desk settings=Social.desk(d);
            if(quick&&(!d.exists()||settings.mode!=mode||settings.rounds!=1||!Boolean.TRUE.equals(d.child("quick").getValue()))){create(true);return;}
            mode=settings.mode;rounds=settings.rounds;
            pub=Boolean.TRUE.equals(d.child("public").getValue());
            app.t.hall=mode;
            if(d.child("started").exists()&&d.child("roster").exists()){
                for(int i=1;i<cap();i++)if(uid.equals(str(d.child("roster/"+i)))){
                    seat=i;started=true;attach();return;
                }
            }

            int free=0;
            for(int i=1;i<cap();i++)if(!d.child("slots/"+i).exists()){free=i;break;}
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
            attach();
        }).addOnFailureListener(e->fail("Koltuk kaydedilemedi."));
    }
    void attach(){
        registered=true;app.t.waiting=new Desk(id,mode,rounds);
        app.t.roomInfo=id;app.t.roomLabel=pub?app.t.hallName()+" • Açık oda":"Özel oda";app.t.inviteReady=owner;
        app.message("");
        listen(table.child("meta"),this::lobby);
        listen(table.child("hands/"+uid),this::receivePacket);
        if(owner&&quick)tick(android.os.SystemClock.elapsedRealtime()+15000);
    }
    void tick(long end){
        if(!active()||started||locking)return;
        app.t.seconds=(int)Math.max(0,(end-android.os.SystemClock.elapsedRealtime()+999)/1000);
        app.message("");
        if(app.t.seconds==0)begin(true);else handler.postDelayed(()->tick(end),500);
    }
    @Override void lobbyAction(int action){
        if(!owner||!active()||started||locking||!registered)return;
        if(action==FILL){begin(true);return;}
        if(action==PAIR||action==OPPOSE)app.t.partners=action==PAIR;
        if(action>=LEVEL&&action<LEVEL+4)app.t.botLevel=action-LEVEL;
        app.message("");
    }
    void lobby(DataSnapshot meta){
        if(!meta.exists()){fail("Masa kapandı.");return;}
        if(meta.child("started").exists()){
            if(owner&&started&&host!=null&&!host.closed){
                for(int i=1;i<cap();i++){
                    int p=pos(i);
                    if(!vacant[p]&&!meta.child("slots/"+i).exists()){
                        host.automate(p,true);
                        table.child("meta/slots/"+i).setValue(ids[p]);
                    }
                }
            }
            if(!owner&&hostLost!=Boolean.TRUE.equals(meta.child("offline").getValue())){
                hostLost=!hostLost;
                handler.removeCallbacks(timeout);
                if(hostLost)handler.postDelayed(timeout,90000);
                app.message(hostLost?"Masa sahibinin bağlantısı bekleniyor…":"");
            }
            if(!owner&&!presenceSet){
                started=true;
                if(meta.child("roster").exists())presence();
            }
            return;
        }
        if(started||locking)return;
        if(!uid.equals(str(meta.child("slots/"+seat)))){fail("Koltuk bulunamadı.");return;}
        int n=0;
        for(int i=0;i<cap();i++)if(meta.child("slots/"+i).exists())n++;
        app.t.chat=n+" oyuncu   •   "+(cap()-n)+" boş koltuk";app.message("");
        chairs(meta,new Desk(id,mode,rounds),++revision,0,n);
        if(owner&&n==cap())begin(false);
    }
    boolean presenceSet,hostLost;
    final Runnable timeout=()->{
        if(active()&&hostLost&&!finished)fail("Masa sahibine ulaşılamadı.");
    };
    void presence(){
        presenceSet=true;
        if(own!=null)own.onDisconnect().cancel();
        listen(db.child(".info/connected"),d->{
            online=Boolean.TRUE.equals(d.getValue());
            if(!online){if(!away)app.message("Bağlantı bekleniyor…");return;}
            if(owner){
                DatabaseReference offline=table.child("meta/offline");
                offline.onDisconnect().setValue(true).addOnSuccessListener(v->{
                    if(active())offline.removeValue();
                });
                if(!away)app.message("");
                return;
            }
            DatabaseReference action=table.child("actions/"+seat);
            action.onDisconnect().setValue(signal(-3)).addOnSuccessListener(v->{
                if(active()&&!finished)action.setValue(signal(-4));
            });
        });
    }
    void begin(boolean fill){
        if(!owner||started||locking||!active())return;
        locking=true;partners=mode==0&&app.t.partners;level=app.t.botLevel;
        app.t.chat="Kartlar hazırlanıyor…";app.message("");
        table.child("meta").runTransaction(new Transaction.Handler(){
            public Transaction.Result doTransaction(MutableData m){
                if(!uid.equals(m.child("host").getValue())||m.child("started").getValue()!=null)return Transaction.abort();
                if(!fill&&m.child("slots").getChildrenCount()!=cap())return Transaction.abort();
                m.child("roster").setValue(m.child("slots").getValue());
                m.child("started").setValue(true);
                return Transaction.success(m);
            }
            public void onComplete(DatabaseError e,boolean committed,DataSnapshot m){
                if(!active())return;
                locking=false;
                if(e!=null||m==null){fail("Maç başlatılamadı.");return;}
                if(!committed){if(fill){fail("Oda kapandı.");return;}lobby(m);if(quick)tick(android.os.SystemClock.elapsedRealtime()+1000);return;}
                started=true;
                if(pub){ad.removeValue();ad.onDisconnect().cancel();}
                for(int i=0;i<4;i++){
                    int p=pos(i);
                    String u=i<cap()?str(m.child("roster/"+i)):"";
                    vacant[p]=u.isEmpty();
                    ids[p]=vacant[p]?"bot-"+UUID.randomUUID():u;
                    if(!vacant[p]&&!m.child("slots/"+i).exists())table.child("meta/slots/"+i).setValue(u);
                }
                presence();loadName(0);
            }
        },false);
    }
    void loadName(int i){
        if(!active())return;
        if(i==4){
            host=new Room(id);host.level=level;host.mode=mode;host.rounds=rounds;
            for(int k=0;k<4;k++)host.automate(k,vacant[k]);
            host.startInternet(ids,labels,(players,packets)->app.runOnUiThread(()->{
                if(!active())return;
                Map<String,Object> patch=new HashMap<>();
                for(int k=0;k<4;k++)if(!vacant[k])patch.put("hands/"+players[k],Base64.encodeToString(packets[k],Base64.NO_WRAP));
                table.updateChildren(patch).addOnFailureListener(e->fail("El gönderilemedi."));
            }));
            listen(table.child("actions"),this::commands);
            return;
        }
        if(vacant[i]){labels[i]="Bot "+(i+1);loadName(i+1);return;}
        db.child("players/"+ids[i]+"/name").get().addOnSuccessListener(d->{
            String name=Room.clean(str(d),7);labels[i]=name.isEmpty()?"Kişi "+(i+1):name;
            loadName(i+1);
        }).addOnFailureListener(e->fail("Oyuncu bilgisi alınamadı."));
    }
    void commands(DataSnapshot actions){
        if(host==null||host.closed)return;
        for(int i=0;i<cap();i++){
            String a=str(actions.child(""+i));
            if(a.isEmpty()||a.equals(previous[i]))continue;
            previous[i]=a;
            String[] parts=a.split(":",4);
            if(parts.length!=4)continue;
            try{
                int seq=Integer.parseInt(parts[1]),move=Integer.parseInt(parts[2]);
                int p=pos(i);
                if(vacant[p])continue;
                if(move==-3||move==-4){host.automate(p,move==-3);continue;}
                if(move==-1){
                    long now=android.os.SystemClock.elapsedRealtime();
                    if(now-lastChat[i]>850){lastChat[i]=now;host.broadcast(labels[p]+" • "+Room.clean(parts[3],22));}
                }else host.move(p,seq,move);
            }catch(NumberFormatException ignored){}
        }
    }
    void receivePacket(DataSnapshot packet){
        if(!packet.exists())return;
        try{
            byte[] raw=Base64.decode(str(packet),Base64.NO_WRAP);
            Room.ViewState v=new Room.ViewState(new DataInputStream(new ByteArrayInputStream(raw)));
            if(v.g==null||!id.equals(v.id)||v.seq<version)throw new IOException();
            if(away){
                if(v.g.complete()){finished=true;handler.postDelayed(this::close,12000);}
                return;
            }
            if(v.seq>version)social.hide();
            finished=v.g.complete();
            app.t.returnCode="";
            app.receive(this,v,"");
        }catch(IOException|IllegalArgumentException e){fail("Masa verisi okunamadı.");}
    }
    @Override void send(int action,String message){
        if(!active()||!started||finished)return;
        if(!online||hostLost){app.message("Bağlantı bekleniyor…");return;}
        String payload=UUID.randomUUID()+":"+version+":"+action+":"+Room.clean(message,22);
        table.child("actions/"+seat).setValue(payload).addOnFailureListener(e->fail("Hamle iletilemedi."));
    }
    @Override void leave(){
        if(owner&&host!=null&&!host.closed&&!finished&&!closed&&social.background==null&&
            (!vacant[1]||!vacant[2]||!vacant[3])){
            away=true;social.background=this;app.t.returnCode=id;host.automate(0,true);return;
        }
        close();
    }
    void resumeHost(){
        if(finished||host.closed){close();app.message("Maç bitti.");return;}
        app.link=this;social.background=null;away=false;version=-1;
        app.t.cloudRoom=true;app.t.roomInfo=id;app.t.roomLabel="Masaya dönülüyor";
        app.showSheet(ROOM);host.automate(0,false);
    }
    @Override public void close(){
        if(closed)return;
        if(social.background==this){social.background=null;app.t.returnCode="";}
        handler.removeCallbacksAndMessages(null);
        super.close();if(!away)social.hide();
        for(Runnable stop:detach)stop.run();
        if(!owner&&presenceSet&&started&&!finished)app.t.returnCode=id;
        if(!owner&&presenceSet){
            DatabaseReference a=table.child("actions/"+seat);
            a.setValue(signal(-3));a.onDisconnect().cancel();return;
        }
        if(own!=null){
            if(owner&&presenceSet)table.child("meta/offline").onDisconnect().cancel();
            if(owner&&pub){ad.removeValue();ad.onDisconnect().cancel();}
            own.removeValue();own.onDisconnect().cancel();
        }
    }
}
