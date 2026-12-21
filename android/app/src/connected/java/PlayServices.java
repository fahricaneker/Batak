package com.fahricaneker.batak;

import androidx.credentials.*;
import androidx.credentials.exceptions.GetCredentialException;
import com.google.android.libraries.identity.googleid.*;
import com.google.firebase.*;
import com.google.firebase.auth.*;
import com.google.android.gms.ads.*;
import com.google.android.gms.ads.rewarded.*;
import com.google.android.ump.*;
import com.android.billingclient.api.*;
import java.io.*;
import javax.net.ssl.*;
import java.net.InetSocketAddress;
import java.util.*;
import static com.fahricaneker.batak.Table.*;

public final class PlayServices extends Services {
    FirebaseAuth auth;
    Social social;
    BillingClient billing;
    boolean premium,loading;
    String domain,webClient;
    public PlayServices(MainActivity a){
        super(a);
        domain=a.getString(R.string.relay_host);
        a.t.adsReady=!a.getString(R.string.reward_unit).isEmpty();
        webClient=a.getString(R.string.web_client);
        String key=a.getString(R.string.fb_key),project=a.getString(R.string.fb_project),appId=a.getString(R.string.fb_app);
        // Locally signed packages may include their public Firebase client config after CI.
        if(webClient.isEmpty()){
            try(InputStream in=a.getAssets().open("firebase-client.properties")){
                Properties cfg=new Properties();cfg.load(in);
                webClient=cfg.getProperty("web","");
                key=cfg.getProperty("key","");
                project=cfg.getProperty("project","");
                appId=cfg.getProperty("app","");
            }catch(IOException ignored){return;}
        }
        if(webClient.isEmpty()||key.isEmpty()||project.isEmpty()||appId.isEmpty())return;
        a.t.loginReady=true;
        a.t.connected=!domain.isEmpty();
        if(FirebaseApp.getApps(a).isEmpty())FirebaseApp.initializeApp(a,new FirebaseOptions.Builder()
            .setApiKey(key).setProjectId(project).setApplicationId(appId).build());
        auth=FirebaseAuth.getInstance();social=new Social(a,auth,project);account();
        if(domain.isEmpty())return;
        billing=BillingClient.newBuilder(a).setListener((r,items)->{
            if(items!=null)for(Purchase p:items)verify(p);
        }).enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .enableAutoServiceReconnection().build();
        billing.startConnection(new BillingClientStateListener(){
            public void onBillingServiceDisconnected(){}
            public void onBillingSetupFinished(BillingResult r){restore();}
        });
    }
    void account(){
        FirebaseUser u=auth.getCurrentUser();
        app.t.guest=u!=null&&u.isAnonymous();
        app.t.account=u==null?"":app.t.guest?"Misafir":"Google hesabı bağlı";
        app.message("");social.account();
    }
    boolean pending;
    void guest(){
        if(auth.getCurrentUser()!=null||pending)return;
        pending=true;
        auth.signInAnonymously().addOnCompleteListener(app,t->{
            pending=false;
            if(t.isSuccessful()){account();if(app.t.sheet==SALONS)halls();}
            else app.message("Misafir bağlantısı yok. Tekli oyun açık.");
        });
    }
    void signedIn(){
        pending=false;
        if(app.isDestroyed())return;
        app.t.entry=false;account();restore();
        if(app.t.sheet==PROFILE)app.closeOverlay();
        if(app.t.sheet==SALONS)halls();
    }
    void login(){
        if(auth.getCurrentUser()!=null&&!auth.getCurrentUser().isAnonymous()){
            auth.signOut();premium=false;account();app.t.entry=true;app.closeOverlay();return;
        }
        GetGoogleIdOption option=new GetGoogleIdOption.Builder().setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClient).build();
        CredentialManager.create(app).getCredentialAsync(app,new GetCredentialRequest.Builder().addCredentialOption(option).build(),
            null,app::runOnUiThread,new CredentialManagerCallback<GetCredentialResponse,GetCredentialException>(){
                public void onError(GetCredentialException e){app.message("Google oturumu açılmadı.");}
                public void onResult(GetCredentialResponse result){
                    try{
                        String id=GoogleIdTokenCredential.createFrom(result.getCredential().getData()).getIdToken();
                        AuthCredential credential=GoogleAuthProvider.getCredential(id,null);
                        FirebaseUser current=auth.getCurrentUser();
                        if(current!=null&&current.isAnonymous()){
                            current.linkWithCredential(credential).addOnSuccessListener(app,r->signedIn())
                                .addOnFailureListener(app,e->{
                                    if(e instanceof FirebaseAuthUserCollisionException)signIn(credential);
                                    else app.message("Hesap bağlanamadı. Tekrar dene.");
                                });
                        }else signIn(credential);
                    }catch(Exception e){app.message("Hesap doğrulanamadı.");}
                }
            });
    }
    void signIn(AuthCredential credential){
        auth.signInWithCredential(credential).addOnSuccessListener(app,r->signedIn())
            .addOnFailureListener(app,e->app.message("Giriş başarısız. Tekrar dene."));
    }
    @Override void halls(){
        if(social==null)return;
        if(auth.getCurrentUser()==null)guest();else social.halls();
    }
    interface Token {void use(String token);}
    void token(Token callback){
        if(auth==null||domain.isEmpty()){app.message("Sunucu bağlantısı ayarlanmamış.");return;}
        FirebaseUser u=auth.getCurrentUser();
        if(u==null){app.message("Önce profilden Google ile giriş yap.");return;}
        u.getIdToken(false).addOnSuccessListener(t->callback.use(t.getToken()))
            .addOnFailureListener(e->app.message("Oturumu yenile."));
    }
    @Override void renamed(){if(social!=null)social.rename();}
    @Override void connect(int type,String value){
        if(social!=null&&type!=RANK)social.action(type,value);
        else token(id->app.startLink(type,value,id,domain));
    }
    @Override void action(int code){
        if(code==FACEBOOK){super.action(code);return;}
        if(code==GUEST){if(auth!=null)guest();return;}
        if(code==AD){reward();return;}
        if(auth==null){super.action(code);return;}
        if(code==GOOGLE){try{login();}catch(RuntimeException e){app.message("Google girişi açılamadı.");}return;}
        token(id->purchase(code));
    }
    void reward(){
        if(premium){app.message("Premium üyelikte reklam kapalı.");return;}
        if(loading)return;
        String unit=app.getString(R.string.reward_unit);
        if(unit.isEmpty()){super.action(AD);return;}
        loading=true;app.message("Reklam yükleniyor…");
        ConsentInformation info=UserMessagingPlatform.getConsentInformation(app);
        info.requestConsentInfoUpdate(app,new ConsentRequestParameters.Builder().build(),
            ()->UserMessagingPlatform.loadAndShowConsentFormIfRequired(app,err->{
                if(!info.canRequestAds()){loading=false;app.message("Reklam izni yok.");return;}
                MobileAds.initialize(app,status->app.runOnUiThread(()->RewardedAd.load(app,unit,new AdRequest.Builder().build(),new RewardedAdLoadCallback(){
                    public void onAdFailedToLoad(LoadAdError e){loading=false;app.message("Reklam bulunamadı.");}
                    public void onAdLoaded(RewardedAd ad){
                        loading=false;app.message("");
                        if(!app.isFinishing()&&!app.isDestroyed()&&app.t.sheet==DAILY)ad.show(app,item->{
                            app.t.club.coins+=50;app.persist();app.message("+50 altın kazandın.");
                        });
                    }
                })));
            }),e->{loading=false;app.message("İzin bilgisi alınamadı.");});
    }
    void restore(){
        if(billing==null||!billing.isReady()||auth.getCurrentUser()==null)return;
        for(String type:new String[]{"subs","inapp"})billing.queryPurchasesAsync(QueryPurchasesParams.newBuilder()
            .setProductType(type).build(),(r,list)->{for(Purchase p:list)verify(p);});
    }
    String hash(){
        try{
            byte[] d=java.security.MessageDigest.getInstance("SHA-256").digest(auth.getUid().getBytes("UTF-8"));
            StringBuilder b=new StringBuilder();for(byte v:d)b.append(String.format(Locale.ROOT,"%02x",v&255));return b.toString();
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    void purchase(int code){
        if(!billing.isReady()){app.message("Play bağlantısı hazır değil.");return;}
        boolean sub=code==BUYVIP;
        QueryProductDetailsParams.Product p=QueryProductDetailsParams.Product.newBuilder()
            .setProductId(sub?"batak_premium":"batak_saray").setProductType(sub?"subs":"inapp").build();
        billing.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(Collections.singletonList(p)).build(),(r,details)->app.runOnUiThread(()->{
            if(details.getProductDetailsList().isEmpty()||auth.getCurrentUser()==null){app.message("Ürün kullanılamıyor.");return;}
            ProductDetails item=details.getProductDetailsList().get(0);
            BillingFlowParams.ProductDetailsParams.Builder b=BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(item);
            if(sub){
                if(item.getSubscriptionOfferDetails()==null||item.getSubscriptionOfferDetails().isEmpty())return;
                b.setOfferToken(item.getSubscriptionOfferDetails().get(0).getOfferToken());
            }
            billing.launchBillingFlow(app,BillingFlowParams.newBuilder().setObfuscatedAccountId(hash())
                .setProductDetailsParamsList(Collections.singletonList(b.build())).build());
        }));
    }
    void verify(Purchase p){
        if(p.getPurchaseState()!=Purchase.PurchaseState.PURCHASED||auth.getCurrentUser()==null)return;
        boolean sub=p.getProducts().contains("batak_premium");
        if(!sub&&!p.getProducts().contains("batak_saray"))return;
        String uid=auth.getUid();
        token(id->new Thread(()->{
            try(SSLSocket socket=(SSLSocket)SSLSocketFactory.getDefault().createSocket()){
                socket.connect(new InetSocketAddress(domain,Room.PORT),7000);socket.setSoTimeout(15000);
                SSLParameters opts=socket.getSSLParameters();opts.setEndpointIdentificationAlgorithm("HTTPS");socket.setSSLParameters(opts);
                socket.startHandshake();DataOutputStream out=new DataOutputStream(socket.getOutputStream());
                out.writeUTF(id);out.writeInt(sub?BUYVIP:PACK);out.writeUTF(p.getPurchaseToken());out.writeUTF("");out.flush();
                if(!new DataInputStream(socket.getInputStream()).readBoolean())return;
                app.runOnUiThread(()->{
                    if(!uid.equals(auth.getUid()))return;
                    if(sub)premium=true;else{app.t.club.owned|=(1<<3)|(1<<5);app.persist();}
                    app.message(sub?"Premium aktif.":"Saray paketi açıldı.");
                    if(!p.isAcknowledged())billing.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(p.getPurchaseToken()).build(),r->{});
                });
            }catch(Exception e){app.runOnUiThread(()->app.message("Satın alma doğrulaması bekliyor."));}
        }).start());
    }
    @Override void close(){if(social!=null){social.hide();if(social.background!=null)social.background.close();}if(billing!=null)billing.endConnection();}
}
