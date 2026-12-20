package com.fahricaneker.batak;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import static com.fahricaneker.batak.Game.*;
import static com.fahricaneker.batak.Game.Phase.*;
import static com.fahricaneker.batak.Table.*;

public class MainActivity extends Activity {
    private Game game;
    private Board board;
    private final Table t=new Table();
    private final Handler clock=new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private boolean running,paused,sound;
    private long dealt,collect;
    private int down=-1;
    private final Runnable step=()->{
        if(!running||paused||game==null)return;
        if(game.phase==TRICK){
            collect=SystemClock.uptimeMillis();
            board.invalidate();
            clock.postDelayed(()->{game.step();collect=0;refresh();},200);
        }else{
            if(game.phase==PLAY)animate(t.seatX(game.turn),t.seatY(game.turn));
            game.step();refresh();
        }
    };
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("table",MODE_PRIVATE);
        t.theme=prefs.getInt("felt",0);t.fast=prefs.getBoolean("fast",false);
        sound=prefs.getBoolean("sound",true);t.rounds=prefs.getInt("rounds",4);
        if(b!=null)game=(Game)b.getSerializable("match");
        board=new Board();setContentView(board);immersive();
    }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused)immersive();}
    @Override public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putSerializable("match",game);}
    @Override public void onResume(){super.onResume();running=true;refresh();}
    @Override public void onPause(){running=false;stopClock();super.onPause();}
    private void stopClock(){clock.removeCallbacksAndMessages(null);collect=0;t.hover=down=-1;}
    private void refresh(){
        stopClock();board.invalidate();
        if(!running||paused||game==null||game.phase==DONE)return;
        if(game.phase==TRICK)clock.postDelayed(step,t.fast?760:1360);
        else if(game.turn!=0)clock.postDelayed(step,t.fast?360:725);
    }
    private void animate(float x,float y){
        t.originX=x;t.originY=y;dealt=SystemClock.uptimeMillis();
        if(sound)board.playSoundEffect(SoundEffectConstants.CLICK);
    }
    private void popup(AlertDialog.Builder b){
        stopClock();paused=true;
        b.setOnDismissListener(d->{paused=false;refresh();});b.show();
    }
    private void message(String title,String body){
        popup(new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("Tamam",null));
    }
    @Override public void onBackPressed(){
        if(game==null){super.onBackPressed();return;}
        if(game.phase==DONE&&game.round==t.rounds){game=null;refresh();return;}
        popup(new AlertDialog.Builder(this).setTitle("Masadan ayrılmak istiyor musun?")
            .setMessage("Bu maçın puanları silinecek.").setNegativeButton("Devam et",null)
            .setPositiveButton("Ayrıl",(d,i)->game=null));
    }
    private void settings(){
        String[] themes={"Zümrüt","Gece mavisi","Bordo"};
        String[] opts={"Masa rengi     •     "+themes[t.theme],"Oyun hızı     •     "+(t.fast?"Hızlı":"Normal"),
          "Dokunma sesi     •     "+(sound?"Açık":"Kapalı"),"Dağıtım sayısı     •     "+t.rounds+(game!=null?"  (maç sürüyor)":""),"Oyun kuralları"};
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle("Masa ayarları").setItems(opts,null)
            .setPositiveButton("Tamam",null).create();
        paused=true;stopClock();dlg.setOnDismissListener(d->{paused=false;refresh();});dlg.show();
        dlg.getListView().setOnItemClickListener((parent,v,i,id)->{
            if(i==0){t.theme=(t.theme+1)%3;opts[0]="Masa rengi     •     "+themes[t.theme];}
            if(i==1){t.fast=!t.fast;opts[1]="Oyun hızı     •     "+(t.fast?"Hızlı":"Normal");}
            if(i==2){sound=!sound;opts[2]="Dokunma sesi     •     "+(sound?"Açık":"Kapalı");}
            if(i==3&&game==null){t.rounds=t.rounds==4?8:t.rounds==8?12:4;opts[3]="Dağıtım sayısı     •     "+t.rounds;}
            if(i==4){dlg.dismiss();board.post(this::rules);return;}
            prefs.edit().putInt("felt",t.theme).putBoolean("fast",t.fast).putBoolean("sound",sound).putInt("rounds",t.rounds).apply();
            ((BaseAdapter)parent.getAdapter()).notifyDataSetChanged();board.invalidate();
        });
    }
    private void rules(){
        message("Masa kuralları","Kartları parmağınla gezip seçtiğin kartın üzerinde bırak. Vazgeçmek için elinin üstüne doğru masaya kaydır.\n\nEşli İhaleli ve Gömmeli 8, İhaleli 5 ile açılır. Herkes pas geçerse ilk oyuncu taban sayıyı alır. Eşli’de Can ortağın. Gömmeli’de ihaleyi alan 4 kapalı kartı alır, 4 kart gömer ve kozu seçer. Koz Maça’da herkes hedefini belirler.\n\nİlk renge uy. Yoksa koz at. Mümkünse yerdeki en güçlü kartı geç. Koz kırılmadan yalnızca elinde başka renk kalmadıysa kozla başlayabilirsin.\n\nHedefini tutturursan aldığın el kadar puan kazanırsın. Aksi halde hedefin kadar kaybedersin. İhaleyi alamayanların hedefi 1 eldir. Eşli’de takımın aldığı eller toplanır.");
    }
    private void act(int code,float x,float y){
        if(code<0||paused)return;
        if(code>=100&&sound)board.playSoundEffect(SoundEffectConstants.CLICK);
        if(code==INFO){rules();return;}
        if(code==SETTINGS){settings();return;}
        if(code==MENU){onBackPressed();return;}
        if(code>=200&&code<=203){game=new Game(code-200);refresh();return;}
        Game g=game;
        if(g==null)return;
        if(code==LAST){
            if(g.last.isEmpty()){message("Son el","Henüz tamamlanan el yok.");return;}
            String s="";
            for(int i=0;i<g.last.size();i++){
                int c=g.last.get(i);s+=NAMES[g.lastSeats.get(i)]+"     "+RANKS[c%13]+SUITS[c/13]+(g.lastSeats.get(i)==g.lastWinner?"     ★":"")+"\n";
            }
            message("Son el",s);return;
        }
        if(code==SCORE){
            String s="";
            for(int i=0;i<g.total.length;i++)s+=(g.mode==0?(i==0?"Sen + Can":"Ece + Ada"):NAMES[i])+"     "+g.total[i]+" puan\n";
            message("Puanlar  •  "+LABEL[g.mode],s);return;
        }
        if(code==NEXT&&g.phase==DONE){if(g.round>=t.rounds)game=new Game(g.mode);else g.deal();}
        else if(g.turn!=0)return;
        else if(code>=320&&g.phase==TRUMP)g.choose(code-320);
        else if(code>=300&&g.phase==BID)g.call(code-300);
        else if(code==BURY_NOW&&g.phase==BURY){
            if(g.selected.size()!=4){Toast.makeText(this,"Dört kart seç",Toast.LENGTH_SHORT).show();return;}
            g.bury();
        }else if(code<52&&g.phase==BURY){
            if(!g.selected.remove(Integer.valueOf(code))&&g.selected.size()<4)g.selected.add(code);
        }else if(code<52&&g.phase==PLAY&&g.legal().contains(code)){
            animate(x,y);g.play(code);
        }
        refresh();
    }
    final class Board extends View implements Art {
        Canvas canvas;
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF rect=new RectF();
        Typeface serif=Typeface.create(Typeface.SERIF,Typeface.BOLD);
        Board(){super(MainActivity.this);setBackgroundColor(0xff180f0d);setClickable(true);}
        public void rect(float x,float y,float w,float h,float r,int start,int end){
            rect.set(x-w/2,y-h/2,x+w/2,y+h/2);
            paint.setColor(start);
            if(start!=end)paint.setShader(new LinearGradient(x,rect.top,x,rect.bottom,start,end,Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect,r,r,paint);paint.setShader(null);
        }
        public void oval(float x,float y,float w,float h,int color){
            paint.setColor(color);canvas.drawOval(x-w/2,y-h/2,x+w/2,y+h/2,paint);
        }
        public void text(String s,float x,float y,float size,int color,boolean heading){
            paint.setColor(color);paint.setTypeface(heading?serif:Typeface.DEFAULT_BOLD);
            paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(size);
            canvas.drawText(s,x,y-(paint.ascent()+paint.descent())/2,paint);
        }
        public void push(float x,float y,float angle,float scale){
            canvas.save();canvas.translate(x,y);canvas.rotate(angle);canvas.scale(scale,scale);
        }
        public void pop(){canvas.restore();}
        @Override protected void onDraw(Canvas c){
            canvas=c;c.save();c.scale(getWidth()/1000f,getHeight()/500f);
            long now=SystemClock.uptimeMillis();
            float f=Math.min(1,(now-dealt)/210f);
            t.flight=1-(1-f)*(1-f);
            t.arrive=collect==0?1:Math.max(.04f,1-(now-collect)/200f);
            t.draw(game,this);c.restore();
            if(f<1||collect!=0)postInvalidateOnAnimation();
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            float x=e.getX()*1000/getWidth(),y=e.getY()*500/getHeight();
            int code=t.hit(x,y);
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:down=code;
                    if(code>=0&&code<52){t.hover=code;invalidate();}break;
                case MotionEvent.ACTION_MOVE:
                    if(down>=0&&down<52){t.hover=code>=0&&code<52?code:-1;invalidate();}break;
                case MotionEvent.ACTION_UP:
                    int start=down;t.hover=down=-1;invalidate();
                    if(start>=0&&(start==code||start<52&&code>=0&&code<52))act(code,x,y);break;
                case MotionEvent.ACTION_CANCEL:down=t.hover=-1;invalidate();break;
                default:break;
            }
            return true;
        }
    }
}
