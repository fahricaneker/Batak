package com.fahricaneker.batak;

import android.app.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static com.fahricaneker.batak.Game.*;
import static com.fahricaneker.batak.Game.Phase.*;

public class MainActivity extends Activity {
    private static final int INK=0xff092622, GREEN=0xff12483d, LIGHT=0xfff9f4e5,
        GOLD=0xffffd488, MUTE=0xffb3d6c8, RED=0xffb82f43, LINE=0xff396958;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Game game;
    private LinearLayout page;
    private ScrollView scroll;
    private boolean running,dialog;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable tile(int color,int radius,int edge){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color);bg.setCornerRadius(dp(radius));
        if(edge!=0)bg.setStroke(dp(1),edge);
        return bg;
    }
    private LinearLayout box(boolean horizontal){
        LinearLayout b=new LinearLayout(this);
        b.setOrientation(horizontal?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        b.setGravity(Gravity.CENTER);return b;
    }
    private void attach(LinearLayout parent,View v,int height,int gap){
        boolean row=parent.getOrientation()==LinearLayout.HORIZONTAL;
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(row?0:-1,height<0?-2:dp(height),row?1:0);
        int m=dp(gap);params.setMargins(m,m,m,m);parent.addView(v,params);
    }
    private LinearLayout row(LinearLayout parent){
        LinearLayout r=box(true);attach(parent,r,-1,0);return r;
    }
    private TextView label(LinearLayout p,String s,int size,int color,int height){
        TextView t=new TextView(this);
        t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT_BOLD);t.setIncludeFontPadding(false);
        attach(p,t,height,2);return t;
    }
    private TextView button(LinearLayout p,String s,boolean primary,Runnable action){
        TextView v=label(p,s,15,primary?INK:LIGHT,46);
        v.setBackground(tile(primary?GOLD:GREEN,12,primary?0:LINE));
        tap(v,action);return v;
    }
    private void tap(View v,Runnable action){
        v.setFocusable(true);v.setOnClickListener(view->{view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);action.run();});
    }
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        if(saved!=null)game=(Game)saved.getSerializable("match");
        scroll=new ScrollView(this);scroll.setFillViewport(true);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff104438,INK,0xff051916}));
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,in)->{
            Insets i=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(i.left,i.top,i.right,i.bottom);return in;
        });
        page=box(false);page.setPadding(dp(12),dp(10),dp(12),dp(16));
        scroll.addView(page);setContentView(scroll);
    }
    @Override public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putSerializable("match",game);}
    @Override public void onResume(){super.onResume();running=true;render();}
    @Override public void onPause(){running=false;stopTimer();super.onPause();}
    private void stopTimer(){handler.removeCallbacksAndMessages(null);}
    @Override public void onBackPressed(){if(game==null)super.onBackPressed();else leave();}
    private void leave(){
        if(game.phase==DONE&&game.round==4){game=null;render();return;}
        popup("Masadan ayrılmak istiyor musun?","Bu maçın puanları silinecek.",true);
    }
    private void popup(String title,String text,boolean quit){
        stopTimer();dialog=true;
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(title).setMessage(text);
        if(quit)b.setPositiveButton("Ayrıl",(d,i)->game=null);
        b.setNegativeButton(quit?"Devam et":"Tamam",null);
        b.setOnDismissListener(d->{dialog=false;if(running)render();});b.show();
    }
    private void help(){
        popup("Nasıl oynanır?","Her maç 4 dağıtım sürer. Eşli İhaleli ve Gömmeli 8, İhaleli 5 ile açılır. Herkes pas geçerse ilk oyuncu taban sayıyı alır. Eşli’de Can ortağındır. Gömmeli’de 4 kapalı kartı al, 4 kart göm ve kozu seç. Koz Maça’da herkes hedefini söyler.\n\nİlk renge uy. Yoksa koz at. Elindeki kartlarla mümkünse yerdeki en güçlü kartı geç. Koz kırılmadan sadece elinde başka renk kalmadıysa kozla başlayabilirsin.\n\nHedefini tutturursan aldığın el kadar puan kazanırsın. Aksi halde hedefin kadar kaybedersin. İhaleye girmeyenlerin hedefi 1 eldir. Eşli’de takımın aldığı eller toplanır.",false);
    }
    private void home(){
        label(page,"♠   ♥   ♣   ♦",29,GOLD,55);
        TextView title=label(page,"BATAK",46,LIGHT,63);
        title.setTypeface(Typeface.SERIF,Typeface.BOLD);title.setLetterSpacing(.13f);
        label(page,"D Ö R T    M A S A",12,GOLD,35);
        String[] hints={"4 kişi   •   Can ile ortaksın","4 kişi   •   Tek başına yarış","4 kişi   •   Koz daima maça","3 kişi   •   4 kapalı kart"};
        for(int i=0;i<4;i++){
            int mode=i;
            LinearLayout r=box(true);attach(page,r,81,5);
            r.setBackground(tile(GREEN,18,i==3?GOLD:LINE));
            TextView icon=label(r,new String[]{"♣","♥","♠","♦"}[i],32,GOLD,60);
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(62),dp(60)));
            LinearLayout words=box(false);attach(r,words,-1,1);
            label(words,MODES[i],19,LIGHT,28).setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            label(words,hints[i],12,MUTE,22).setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            label(r,"›",24,GOLD,40).setLayoutParams(new LinearLayout.LayoutParams(dp(40),dp(40)));
            tap(r,()->{game=new Game(mode);render();});
        }
        button(page,"Nasıl oynanır?",false,this::help);
        label(page,"Botlarla çevrimdışı oyun   •   4 dağıtım",12,MUTE,32);
    }
    private void render(){
        stopTimer();page.removeAllViews();
        if(game==null){home();return;}
        Game g=game;
        LinearLayout nav=row(page);
        button(nav,"‹ Menü",false,this::leave);
        label(nav,MODES[g.mode]+"\n"+g.round+" / 4",13,GOLD,45);
        button(nav,"Kurallar",false,this::help);
        if(g.phase==DONE){results();return;}
        LinearLayout players=row(page);
        for(int p=0;p<g.n;p++){
            String info=g.phase==BID?(g.calls[p]<0?"—":g.calls[p]==0?"Pas":""+g.calls[p]):g.taken[p]+" el"+(g.mode==2?" / "+g.calls[p]:"");
            label(players,NAMES[p]+(g.mode==0&&p==2?" ✦":"")+"\n"+info,13,g.turn==p?GOLD:MUTE,50)
                .setBackground(tile(INK,12,g.turn==p?GOLD:LINE));
        }
        LinearLayout felt=box(true);attach(page,felt,128,4);
        felt.setBackground(tile(0xff196047,32,0xffa38d5b));felt.setPadding(dp(13),0,dp(13),0);
        if(g.table.isEmpty()){
            label(felt,g.trump>=0?SUITS[g.trump]:(g.mode==3&&g.phase==BID?"4 kapalı kart":"♠  ♥  ♣  ♦"),g.trump>=0?40:19,GOLD,64);
        }else for(int i=0;i<g.table.size();i++){
            LinearLayout slot=box(false);attach(felt,slot,-1,2);
            face(slot,g.table.get(i),true,false);
            label(slot,NAMES[g.seats.get(i)],12,i==g.winner()?GOLD:LIGHT,20);
        }
        LinearLayout summary=row(page);
        label(summary,g.owner<0?"Puanım  "+g.total[0]:"İhale  "+NAMES[g.owner]+" · "+g.bid,13,MUTE,29);
        label(summary,"Koz  "+(g.trump<0?"—":SUITS[g.trump]),16,GOLD,29);
        boolean mine=g.turn==0&&g.phase!=TRICK;
        String status=NAMES[g.turn]+" düşünüyor…";
        if(g.phase==TRICK)status=g.turn==0?"Eli aldın!":NAMES[g.turn]+" eli aldı";
        else if(mine)switch(g.phase){
            case BID:status=g.mode==2?"Kaç el alırsın?":"İhaleye gir veya pas geç";break;
            case BURY:status="Gömeceğin kartları seç   "+g.selected.size()+" / 4";break;
            case TRUMP:status="Kozunu seç";break;
            case PLAY:status="Sıra sende";break;
            default:break;
        }
        label(page,status,16,LIGHT,38);
        if(mine)actions();
        List<Integer> allowed=mine&&g.phase==PLAY?g.legal():Collections.emptyList();
        int cols=getResources().getConfiguration().screenWidthDp<355?6:7;
        LinearLayout r=null;
        int i=0;
        for(int c:g.hands.get(0)){
            if(i++%cols==0)r=row(page);
            boolean enabled=allowed.contains(c)||(mine&&g.phase==BURY);
            TextView v=face(r,c,enabled||g.phase!=PLAY&&g.phase!=TRICK,g.selected.contains(c));
            if(enabled)tap(v,()->{
                if(g.phase==PLAY)g.play(c);
                else if(!g.selected.remove(Integer.valueOf(c))&&g.selected.size()<4)g.selected.add(c);
                render();
            });
        }
        while(i++%cols!=0)attach(r,new View(this),1,2);
        if(!mine&&running&&!dialog)handler.postDelayed(()->{g.step();render();},g.phase==TRICK?1200:620);
    }
    private TextView face(LinearLayout r,int c,boolean bright,boolean selected){
        TextView v=label(r,RANKS[c%13]+"\n"+SUITS[c/13],18,(c/13)%2==1?RED:INK,63);
        v.setBackground(tile(selected?GOLD:LIGHT,7,selected?0xffffaf32:0));
        v.setAlpha(bright?1f:.38f);v.setElevation(dp(2));return v;
    }
    private void actions(){
        Game g=game;
        if(g.phase==BID){
            int count=0;LinearLayout r=row(page);
            if(g.mode!=2){button(r,"Pas",false,()->{g.call(0);render();});count++;}
            for(int i=g.minimum();i<=g.size;i++){
                int v=i;if(count++==6){r=row(page);count=1;}
                button(r,""+v,false,()->{g.call(v);render();});
            }
        }else if(g.phase==TRUMP){
            LinearLayout r=row(page);
            for(int i=0;i<4;i++){
                int s=i;button(r,SUITS[s],true,()->{g.choose(s);render();}).setTextSize(23);
            }
        }else if(g.phase==BURY){
            boolean ready=g.selected.size()==4;
            TextView v=button(page,"4 kartı göm",ready,()->{g.bury();render();});
            v.setEnabled(ready);v.setAlpha(ready?1f:.55f);
        }
    }
    private void results(){
        Game g=game;
        label(page,g.round==4?"Maç bitti":"Dağıtım bitti",27,GOLD,78);
        int best=g.total[0];
        for(int t:g.total)best=Math.max(best,t);
        for(int i=0;i<g.total.length;i++){
            String name=g.mode==0?(i==0?"Sen + Can":"Ece + Ada"):NAMES[i];
            label(page,(g.total[i]==best?"★  ":"")+name+"     "+(g.score(i)>0?"+":"")+g.score(i)+"     Toplam "+g.total[i],16,g.total[i]==best?GOLD:LIGHT,60).setBackground(tile(GREEN,14,LINE));
        }
        button(page,g.round==4?"Yeni maç":"Sonraki dağıtım",true,()->{
            if(g.round==4)game=new Game(g.mode);else g.deal();render();
        });
    }
}
