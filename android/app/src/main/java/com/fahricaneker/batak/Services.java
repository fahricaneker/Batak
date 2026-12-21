package com.fahricaneker.batak;
class Services {
    final MainActivity app;
    static Services create(MainActivity a){
        try{return (Services)Class.forName("com.fahricaneker.batak.PlayServices").getConstructor(MainActivity.class).newInstance(a);}
        catch(ClassNotFoundException e){return new Services(a);}
        catch(Exception|LinkageError e){
            android.util.Log.e("Batak","Online initialization failed",e);
            a.t.loginReady=a.t.internet=a.t.connected=false;
            a.t.account="";a.t.note="Çevrimdışı misafir olarak oynayabilirsin.";
            return new Services(a);
        }
    }
    Services(MainActivity a){app=a;}
    void action(int code){if(code==Table.GUEST)return;if(code==Table.FACEBOOK){app.message("Facebook bağlantısı henüz hazır değil.");return;}app.message(code==Table.GOOGLE?"Google girişi henüz bağlı değil.":code==Table.AD?"Reklam servisi henüz bağlı değil.":"Play mağazası henüz bağlı değil.");}
    void connect(int type,String value){app.message("İnternet sunucusu henüz bağlı değil.");}
    void halls(){}
    void renamed(){}
    void close(){}
}
