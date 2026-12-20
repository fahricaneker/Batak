package com.fahricaneker.batak;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.*;
import com.google.firebase.cloud.FirestoreClient;
import com.google.cloud.firestore.*;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import javax.net.ssl.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.time.*;

public final class Relay {
    static final Map<String,Room> tables=new HashMap<>();
    static final ExecutorService workers=new ThreadPoolExecutor(4,32,60,TimeUnit.SECONDS,new ArrayBlockingQueue<>(64));
    static final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(7)).build();
    static Firestore db;
    static Room queue;
    static void award(String[] ids,String[] names,int winner){
        WriteBatch batch=db.batch();
        for(int i=winner;i<4;i+=2)batch.set(db.collection("trWins").document(ids[i]),
            Map.of("name",names[i],"wins",FieldValue.increment(1)),SetOptions.merge());
        try{batch.commit().get(10,TimeUnit.SECONDS);}catch(Exception e){System.err.println("Ranking update failed");}
    }
    static synchronized void seat(Socket s,int op,String code,String name,String uid)throws IOException{
        tables.values().removeIf(r->r.closed);
        Room room=null;
        if(op==571)room=tables.get(code);
        else if(op==563&&queue!=null&&!queue.closed&&queue.count<4)room=queue;
        else if((op==570||op==563)&&tables.size()<200){
            String key;do{key=Room.pin();}while(tables.containsKey(key));
            room=new Room(key);tables.put(key,room);
            if(op==563){queue=room;room.result=Relay::award;}
        }
        if(room==null||op==571&&room.result!=null)throw new IOException();
        for(Room other:tables.values())if(!other.closed&&Arrays.asList(other.users).contains(uid))throw new IOException();
        room.join(s,name,uid);
    }
    static boolean verified(String uid,int type,String token)throws Exception{
        if(!token.matches("[a-zA-Z0-9._~-]{10,4096}"))return false;
        boolean sub=type==566;
        String id=sub?"batak_premium":"batak_saray";
        String path=sub?"subscriptionsv2/tokens/":"products/"+id+"/tokens/";
        GoogleCredentials cred=GoogleCredentials.getApplicationDefault().createScoped("https://www.googleapis.com/auth/androidpublisher");
        String bearer=cred.refreshAccessToken().getTokenValue();
        var req=HttpRequest.newBuilder(URI.create("https://androidpublisher.googleapis.com/androidpublisher/v3/applications/com.fahricaneker.batak/purchases/"+path+token))
            .timeout(Duration.ofSeconds(8)).header("Authorization","Bearer "+bearer).GET().build();
        var res=http.send(req,HttpResponse.BodyHandlers.ofString());
        if(res.statusCode()!=200)return false;
        JsonObject data=JsonParser.parseString(res.body()).getAsJsonObject();
        String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(uid.getBytes(StandardCharsets.UTF_8)));
        if(!sub)return data.get("purchaseState").getAsInt()==0&&data.get("obfuscatedExternalAccountId").getAsString().equals(hash);
        if(!hash.equals(data.getAsJsonObject("externalAccountIdentifiers").get("obfuscatedExternalAccountId").getAsString()))return false;
        if(!Set.of("SUBSCRIPTION_STATE_ACTIVE","SUBSCRIPTION_STATE_IN_GRACE_PERIOD","SUBSCRIPTION_STATE_CANCELED").contains(data.get("subscriptionState").getAsString()))return false;
        for(JsonElement line:data.getAsJsonArray("lineItems")){
            JsonObject item=line.getAsJsonObject();
            if(id.equals(item.get("productId").getAsString())&&Instant.parse(item.get("expiryTime").getAsString()).isAfter(Instant.now()))return true;
        }
        return false;
    }
    static void handle(Socket s){
        boolean kept=false;
        try{
            s.setSoTimeout(12000);
            var in=new DataInputStream(s.getInputStream());var out=new DataOutputStream(s.getOutputStream());
            String uid=FirebaseAuth.getInstance().verifyIdToken(in.readUTF(),true).getUid();
            int op=in.readInt();String value=in.readUTF(),name=in.readUTF();
            if(op==564){
                var rows=db.collection("trWins").orderBy("wins",Query.Direction.DESCENDING).limit(10).get().get(7,TimeUnit.SECONDS).getDocuments();
                out.writeByte(rows.size());
                for(var row:rows)out.writeUTF(row.getString("name")+"  •  "+row.getLong("wins")+" galibiyet");
            }else if(op==566||op==567)out.writeBoolean(verified(uid,op,value));
            else{seat(s,op,value,name,uid);kept=true;}
        }catch(Exception ignored){}finally{if(!kept)try{s.close();}catch(IOException ignored){}}
    }
    public static void main(String[] args)throws Exception{
        FirebaseApp.initializeApp();db=FirestoreClient.getFirestore();
        try(ServerSocket server=SSLServerSocketFactory.getDefault().createServerSocket(Room.PORT)){
            while(true){
                Socket s=server.accept();
                try{workers.execute(()->handle(s));}catch(RejectedExecutionException e){s.close();}
            }
        }
    }
}
