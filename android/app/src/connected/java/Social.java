package com.fahricaneker.batak;

import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.*;
import com.google.firebase.database.*;
import com.google.firebase.auth.FirebaseAuth;
import java.util.*;
import static com.fahricaneker.batak.Table.*;

final class Social {
    final MainActivity app;
    final FirebaseAuth auth;
    final DatabaseReference db;
    Dialog dialog;
    LinearLayout pane;
    String uid;
    CloudLink background;
    Social(MainActivity a,FirebaseAuth auth,String project){
        app=a;this.auth=auth;
        db=FirebaseDatabase.getInstance("https://"+project+"-default-rtdb.europe-west1.firebasedatabase.app").getReference();
        a.t.internet=true;
    }
    static String str(DataSnapshot d){return d.getValue() instanceof String?(String)d.getValue():"";}
    boolean current(String id){return id!=null&&id.equals(auth.getUid())&&id.equals(uid)&&!app.isDestroyed();}
    void account(){
        if(background!=null&&!background.uid.equals(auth.getUid()))background.close();
        uid=auth.getUid();app.t.playerId="";
        if(uid==null)return;
        String id=uid;
        db.child("players/"+id+"/code").get().addOnSuccessListener(d->{
            if(!current(id))return;
            if(d.exists()){app.t.playerId=str(d);rename();app.message("");}
            else reserve(id,0);
        }).addOnFailureListener(e->app.message("Kod alınamadı. Bağlantıyı kontrol et."));
    }
    void rename(){
        if(current(uid)&&!app.t.playerId.isEmpty())db.child("players/"+uid+"/name").setValue(app.t.club.name);
    }
    void reserve(String id,int attempt){
        if(!current(id))return;
        if(attempt>=4){app.message("Oyuncu kodu alınamadı.");return;}
        String code=""+(1+Room.RNG.nextInt(9))+(100000000+Room.RNG.nextInt(900000000));
        db.child("codes/"+code).setValue(id).addOnCompleteListener(t->{
            if(!current(id))return;
            if(!t.isSuccessful()){reserve(id,attempt+1);return;}
            Map<String,Object> row=new HashMap<>();row.put("code",code);row.put("name",app.t.club.name);
            db.child("players/"+id).setValue(row).addOnSuccessListener(v->{
                if(current(id)){app.t.playerId=code;app.message("");}
            }).addOnFailureListener(e->app.message("Oyuncu profili kaydedilemedi."));
        });
    }
    void hide(){if(dialog!=null)dialog.dismiss();dialog=null;}
    int dp(int n){return (int)(n*app.getResources().getDisplayMetrics().density);}
    void text(String label,int color,int size){
        TextView v=new TextView(app);v.setText(label);v.setTextColor(color);v.setTextSize(size);
        v.setPadding(dp(5),dp(8),dp(5),dp(8));v.setGravity(Gravity.CENTER);pane.addView(v);
    }
    void button(String label,Runnable go){
        Button b=new Button(app);b.setText(label);b.setAllCaps(false);b.setTextColor(CREAM);b.setTextSize(16);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff245265));b.setOnClickListener(v->{hide();go.run();});pane.addView(b);
    }
    Dialog panel(String title){
        hide();dialog=new Dialog(app);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ScrollView scroll=new ScrollView(app);
        pane=new LinearLayout(app);pane.setOrientation(LinearLayout.VERTICAL);
        pane.setPadding(dp(15),dp(18),dp(15),dp(18));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{COLORS[app.t.theme][1],DARK});
        bg.setStroke(dp(2),GOLD);bg.setCornerRadius(dp(19));scroll.setBackground(bg);scroll.addView(pane);
        dialog.setContentView(scroll);dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();dialog.getWindow().setLayout((int)(app.getResources().getDisplayMetrics().widthPixels*.9),-2);
        text(title,GOLD,22);button("‹ Geri",()->{});return dialog;
    }
    static int number(DataSnapshot row,String key){
        Object o=row.child(key).getValue();return o instanceof Number?((Number)o).intValue():0;
    }
    static Desk desk(DataSnapshot row){
        Desk d=new Desk(row.getKey(),number(row,"mode"),number(row,"rounds"));
        for(int i=0;i<d.cap();i++)d.seats[i]=Room.clean(str(row.child("chairs/"+i)),10);
        if(d.seats[0].isEmpty()){
            String name=str(row.child("label")).split("•")[0];
            d.seats[0]=""+(str(row.child("host")).hashCode()&3)+Room.clean(name,8);
            for(int i=1;i<d.cap()-number(row,"free");i++)d.seats[i]="1Oyuncu";
        }
        return d;
    }
    void friend(String peer,String name,String info){
        LinearLayout line=new LinearLayout(app);line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(dp(6),dp(12),dp(6),dp(6));
        android.graphics.Bitmap img=app.portraits();
        if(img!=null){
            int i=peer.hashCode()&3,n=img.getWidth()/2;
            ImageView face=new ImageView(app);
            face.setImageBitmap(android.graphics.Bitmap.createBitmap(img,i%2*n,i/2*n,n,n));
            GradientDrawable circle=new GradientDrawable();circle.setShape(GradientDrawable.OVAL);circle.setColor(GOLD);
            face.setBackground(circle);face.setClipToOutline(true);
            line.addView(face,dp(52),dp(52));
        }
        LinearLayout detail=new LinearLayout(app);detail.setOrientation(LinearLayout.VERTICAL);
        detail.setPadding(dp(13),0,0,0);
        for(String value:new String[]{name,info}){
            TextView label=new TextView(app);label.setText(value);label.setTextSize(value==name?19:14);
            label.setTextColor(value==name?GOLD:PALE);detail.addView(label);
        }
        line.addView(detail);pane.addView(line);
    }
    int hall(DataSnapshot row){
        Long h=row.child("hall").getValue() instanceof Long?(Long)row.child("hall").getValue():null;
        return h==null||h<0||h>=HALLS.length?0:h.intValue();
    }
    void halls(){
        app.t.countsLoaded=false;
        if(!current(uid))return;
        db.child("open").limitToLast(100).get().addOnSuccessListener(d->{
            if(!current(uid))return;
            Arrays.fill(app.t.openTables,0);Arrays.fill(app.t.freeSeats,0);
            for(DataSnapshot r:d.getChildren()){
                int i=hall(r);Object slots=r.child("free").getValue();
                app.t.openTables[i]++;
                if(slots instanceof Long)app.t.freeSeats[i]+=Math.max(0,Math.min(3,((Long)slots).intValue()));
                else{
                    String label=str(r.child("label"));
                    for(int n=1;n<4;n++)if(label.endsWith(n+" / 4"))app.t.freeSeats[i]+=4-n;
                }
            }
            app.t.countsLoaded=true;
            if(app.t.sheet==SALONS)app.message("");
        }).addOnFailureListener(e->{if(app.t.sheet==SALONS)app.message("Salon bilgileri alınamadı.");});
    }
    void action(int type,String value){
        if(!current(uid)){app.message("Bağlantı bekleniyor. Tekrar dene.");return;}
        if(app.t.playerId.isEmpty()){account();app.message("Kodun hazırlanıyor, tekrar dene.");return;}
        if(type==ADD_FRIEND){add(value);return;}
        if(type==FRIENDS||type==ASK){friends(type==ASK);return;}
        if(app.link!=null)return;
        if(type==PRIVATE||type==PUBLIC){start("",type==PUBLIC);return;}
        if(type==INVITE){start(value.trim(),false);return;}
        if(type==LOBBY||type==RANDOM){
            app.message("Açık odalar aranıyor…");
            db.child("open").limitToLast(100).get().addOnSuccessListener(d->{
                if(app.t.sheet!=ONLINE||app.link!=null||!current(uid))return;
                app.message("");
                List<DataSnapshot> rooms=new ArrayList<>();
                for(DataSnapshot row:d.getChildren())if(hall(row)==app.t.hall&&!str(row.child("host")).equals(uid)&&row.getKey().matches("[0-9]{8}"))rooms.add(row);
                if(type==RANDOM){
                    rooms.removeIf(r->!Boolean.TRUE.equals(r.child("quick").getValue()));
                    Collections.shuffle(rooms);
                    start(rooms.isEmpty()?"":rooms.get(0).getKey(),true,true);return;
                }
                app.t.desks.clear();app.t.offset=0;
                for(DataSnapshot row:rooms)app.t.desks.add(desk(row));
                app.showSheet(BROWSE);
            }).addOnFailureListener(e->app.message("Oda listesi alınamadı."));
        }
    }
    void start(String code,boolean pub){start(code,pub,false);}
    void start(String code,boolean pub,boolean fast){
        if(!current(uid)||app.link!=null||(app.t.sheet!=ONLINE&&app.t.sheet!=SALONS))return;
        if(!code.isEmpty()&&!code.matches("[0-9]{8}")){app.message("8 haneli oda kodunu gir.");return;}
        if(background!=null){
            if(code.equals(background.id))background.resumeHost();
            else app.message("Devam eden masa  •  "+background.id);
            return;
        }
        CloudLink link=new CloudLink(this);app.link=link;link.quick=fast;link.mode=fast?0:app.t.roomMode;link.rounds=fast?1:app.t.roomRounds;
        app.t.seconds=-1;app.t.botLevel=app.t.difficulty;app.t.partners=true;app.t.inviteReady=false;
        app.t.cloudRoom=true;app.t.roomLabel="Online masa";app.t.roomInfo="Bağlanıyor…";app.t.chat="";
        app.showSheet(ROOM);
        if(code.isEmpty())link.create(pub);else link.join(code,pub);
    }
    void add(String code){
        if(!code.matches("[0-9]{10}")||code.equals(app.t.playerId)){app.message("Başka bir oyuncunun kodunu gir.");return;}
        db.child("codes/"+code).get().addOnSuccessListener(d->{
            String peer=str(d);
            if(peer.isEmpty()||peer.equals(uid)){app.message("Oyuncu bulunamadı.");return;}
            db.child("contacts/"+uid+"/"+peer).get().addOnSuccessListener(r->{
                if(r.exists()){friends(false);return;}
                db.child("contacts/"+peer+"/"+uid).setValue("request")
                    .addOnSuccessListener(v->app.message("Arkadaşlık isteği gönderildi."))
                    .addOnFailureListener(e->app.message("İstek zaten var veya gönderilemedi."));
            });
        }).addOnFailureListener(e->app.message("Oyuncu bulunamadı."));
    }
    void change(String peer,boolean accept){
        Map<String,Object> patch=new HashMap<>();
        patch.put("contacts/"+uid+"/"+peer,accept?"friend":null);
        patch.put("contacts/"+peer+"/"+uid,accept?"friend":null);
        patch.put("invites/"+uid+"/"+peer,null);patch.put("invites/"+peer+"/"+uid,null);
        db.updateChildren(patch).addOnSuccessListener(v->app.message(accept?"Arkadaş eklendi.":"Listeden kaldırıldı."))
            .addOnFailureListener(e->app.message("İşlem tamamlanamadı."));
    }
    void friends(boolean invite){
        Dialog active=panel(invite?"Odaya davet et":"Arkadaşlarım");
        text("Kodum  •  "+app.t.playerId,CREAM,17);
        if(!invite)button("＋ Kodla arkadaş ekle",()->app.prompt(ADD_FRIEND,"Oyuncu kodu","10 haneli kod"));
        button("Listeyi yenile",()->friends(invite));
        if(!invite)db.child("invites/"+uid).get().addOnSuccessListener(rows->{
            if(active!=dialog)return;
            for(DataSnapshot r:rows.getChildren()){
                String code=str(r);
                db.child("players/"+r.getKey()+"/name").get().addOnSuccessListener(n->{
                    if(active!=dialog)return;
                    friend(r.getKey(),str(n),"Masa daveti");button("Davete katıl  #"+code,()->{r.getRef().removeValue();start(code,false);});
                    button("Daveti sil",()->r.getRef().removeValue());
                });
            }
        });
        db.child("contacts/"+uid).get().addOnSuccessListener(rows->{
            if(active!=dialog)return;
            if(!rows.exists())text("Henüz arkadaşın yok.",PALE,16);
            for(DataSnapshot r:rows.getChildren()){
                String peer=r.getKey();boolean friend=str(r).equals("friend");
                if(invite&&!friend)continue;
                db.child("players/"+peer).get().addOnSuccessListener(n->{
                    if(active!=dialog)return;
                    String label=str(n.child("name"))+"   •   "+str(n.child("code"));
                    friend(peer,str(n.child("name")),(friend?"Arkadaş • ":"İstek • ")+str(n.child("code")));
                    if(invite){
                        button("Davet et",()->{
                            if(app.link instanceof CloudLink&&app.t.sheet==ROOM)
                                db.child("invites/"+peer+"/"+uid).setValue(app.t.roomInfo)
                                .addOnSuccessListener(v->app.message("Davet gönderildi."))
                                .addOnFailureListener(e->app.message("Davet gönderilemedi."));
                        });
                    }else{

                        if(!friend)button("Kabul et",()->change(peer,true));
                        button(friend?"Arkadaşlıktan çıkar":"Reddet",()->{
                            if(!friend){change(peer,false);return;}
                            panel("Arkadaşlıktan çıkarılsın mı?");
                            text(label,CREAM,17);button("Çıkar",()->change(peer,false));
                        });
                    }
                });
            }
        }).addOnFailureListener(e->{if(dialog==active)text("Liste alınamadı.",PALE,16);});
    }
}
