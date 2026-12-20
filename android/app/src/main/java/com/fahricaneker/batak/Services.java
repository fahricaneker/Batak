package com.fahricaneker.batak;
class Services {
    final MainActivity app;
    static Services create(MainActivity a){
        try{return (Services)Class.forName("com.fahricaneker.batak.PlayServices").getConstructor(MainActivity.class).newInstance(a);}
        catch(ClassNotFoundException e){return new Services(a);}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    Services(MainActivity a){app=a;}
    void action(int code){app.message(code==Table.GOOGLE?"Google girişi henüz bağlı değil.":code==Table.AD?"Reklam servisi henüz bağlı değil.":"Play mağazası henüz bağlı değil.");}
    void connect(int type,String value){app.message("İnternet sunucusu henüz bağlı değil.");}
    void renamed(){}
    void close(){}
}
