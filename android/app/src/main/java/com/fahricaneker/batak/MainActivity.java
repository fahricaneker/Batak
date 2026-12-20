package com.fahricaneker.batak;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.media.*;
import android.content.res.AssetFileDescriptor;
import java.io.IOException;
import java.io.InputStream;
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
    private long dealt,collect,change,shuffle,result;
    private SoundPool sounds;
    private final int[] clips=new int[5];
    private void loadSounds(){
        sounds=new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        String[] names={"tap","shuffle","slide","point","victory"};
        for(int i=0;i<names.length;i++){
            try(AssetFileDescriptor fd=getAssets().openFd(names[i]+".wav")){
                clips[i]=sounds.load(fd,1);
            }catch(IOException ignored){}
        }
    }
    private void playClip(int i){
        if(sound&&running&&sounds!=null&&clips[i]!=0)sounds.play(clips[i],.63f,.63f,1,0,1);
    }
    private void beginDeal(){
        shuffle=SystemClock.uptimeMillis();dealt=result=0;playClip(1);
    }
    @Override public void onDestroy(){
        stopClock();if(sounds!=null)sounds.release();sounds=null;super.onDestroy();
    }
    private int down=-1;
    private final Runnable step=()->{
        if(!running||paused||game==null)return;
        if(game.phase==TRICK){
            collect=SystemClock.uptimeMillis();
            board.invalidate();
            clock.postDelayed(()->{
                game.step();collect=0;
                if(game.phase==DONE){
                    result=SystemClock.uptimeMillis();
                    if(game.round==t.rounds&&Table.leading(game))playClip(4);
                }
                refresh();
            },t.effects?285:70);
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
        t.difficulty=prefs.getInt("difficulty",1);
        t.direction=prefs.getInt("direction",-1);
        if(b!=null){game=(Game)b.getSerializable("match");t.rounds=b.getInt("currentRounds",t.rounds);}
        t.effects=prefs.getBoolean("effects",true);loadSounds();
        board=new Board();setContentView(board);immersive();
    }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused)immersive();}
    @Override public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("currentRounds",t.rounds);b.putSerializable("match",game);}
    @Override public void onResume(){super.onResume();running=true;refresh();}
    @Override public void onPause(){running=false;if(sounds!=null)sounds.autoPause();stopClock();super.onPause();}
    private void stopClock(){clock.removeCallbacksAndMessages(null);collect=0;t.hover=down=-1;}
    private void refresh(){
        change=SystemClock.uptimeMillis();stopClock();if(game==null)t.rounds=prefs.getInt("rounds",4);board.invalidate();
        if(!running||paused||game==null||game.phase==DONE)return;
        if(game.phase==TRICK){
            if((game.turn==0||game.mode==0&&game.turn==2)&&SystemClock.uptimeMillis()-dealt<150)
                clock.postDelayed(()->playClip(3),245);
            clock.postDelayed(step,t.fast?830:1380);
        }
        else if(game.turn!=0)clock.postDelayed(step,Math.max(t.fast?395:780,t.effects?shuffle+835-SystemClock.uptimeMillis():0));
    }
    private void animate(float x,float y){
        t.originX=x;t.originY=y;dealt=SystemClock.uptimeMillis();
        playClip(2);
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
    private Game newMatch(int mode){
        t.rounds=prefs.getInt("rounds",4);
        Game result=new Game(mode);
        result.direction=t.direction;result.difficulty=t.difficulty;
        return result;
    }
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private Spinner option(LinearLayout root,String title,String[] items,int choice){
        TextView caption=new TextView(this);
        caption.setText(title);caption.setTextColor(0xffffd58c);caption.setTextSize(14);
        caption.setPadding(0,dp(10),0,0);root.addView(caption);
        Spinner spinner=new Spinner(this,Spinner.MODE_DROPDOWN);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);spinner.setSelection(choice);spinner.setContentDescription(title);
        root.addView(spinner,new LinearLayout.LayoutParams(-1,dp(48)));
        return spinner;
    }
    private void settings(){
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22),dp(4),dp(22),dp(8));scroll.addView(root);
        Spinner level=option(root,"Bot zorluğu",LEVELS,t.difficulty);
        Spinner direction=option(root,game==null?"Oyun yönü":"Oyun yönü • Sonraki maçta geçerli",
            new String[]{"Soldan sağa  ·  Sen → Sağ","Sağdan sola  ·  Sen → Sol"},t.direction<0?0:1);
        Spinner theme=option(root,"Masa rengi",new String[]{"Zümrüt","Gece mavisi","Bordo"},t.theme);
        Spinner speed=option(root,"Oyun hızı",new String[]{"Normal","Hızlı"},t.fast?1:0);
        Spinner rounds=option(root,game==null?"Dağıtım sayısı":"Dağıtım sayısı • Sonraki maçta geçerli",
            new String[]{"4","8","12"},prefs.getInt("rounds",4)/4-1);
        Spinner fx=option(root,"Görsel efektler",new String[]{"Kapalı","Açık"},t.effects?1:0);
        Spinner audio=option(root,"Oyun sesleri",new String[]{"Kapalı","Açık"},sound?1:0);
        popup(new AlertDialog.Builder(this).setTitle("Masa ayarları").setView(scroll)
            .setNeutralButton("Kurallar",(d,i)->board.post(this::rules))
            .setNegativeButton("İptal",null).setPositiveButton("Uygula",(d,i)->{
                t.difficulty=level.getSelectedItemPosition();
                t.direction=direction.getSelectedItemPosition()==0?-1:1;
                t.theme=theme.getSelectedItemPosition();
                t.fast=speed.getSelectedItemPosition()==1;
                sound=audio.getSelectedItemPosition()==1;t.effects=fx.getSelectedItemPosition()==1;
                int count=(rounds.getSelectedItemPosition()+1)*4;
                if(game==null)t.rounds=count;else game.difficulty=t.difficulty;
                prefs.edit().putBoolean("effects",t.effects).putInt("difficulty",t.difficulty).putInt("direction",t.direction)
                    .putInt("felt",t.theme).putBoolean("fast",t.fast).putBoolean("sound",sound)
                    .putInt("rounds",count).apply();
            }));
    }
    private void rules(){
        message("Masa kuralları","Kartları parmağınla gezip seçtiğin kartın üzerinde bırak. Vazgeçmek için elinin üstüne doğru masaya kaydır.\n\nEşli İhaleli ve Gömmeli 8, İhaleli 5 ile açılır. Herkes pas geçerse ilk oyuncu taban sayıyı alır. Eşli’de Can ortağın. Koz seçilince ihaleyi alanın ortağının eli herkese açılır. Açık kartlara dokunarak büyütebilirsin. Herkes kendi elini oynar. Gömmeli’de ihaleyi alan 4 kapalı kartı alır, 4 kart gömer ve kozu seçer. Koz Maça’da herkes hedefini belirler.\n\nİlk renge uy. Yoksa koz at. Mümkünse yerdeki en güçlü kartı geç. Koz kırılmadan yalnızca elinde başka renk kalmadıysa kozla başlayabilirsin.\n\nHedefini tutturursan aldığın el kadar puan kazanırsın. Aksi halde hedefin kadar kaybedersin. İhaleyi alamayanların hedefi 1 eldir. Eşli’de takımın aldığı eller toplanır.");
    }
    private void act(int code,float x,float y){
        if(code<0||paused)return;
        if(code>=100)playClip(0);
        if(code==INFO){rules();return;}
        if(code==SETTINGS){settings();return;}
        if(code==MENU){onBackPressed();return;}
        if(code>=200&&code<=203){game=newMatch(code-200);beginDeal();refresh();return;}
        Game g=game;
        if(g==null)return;
        if(code==OPEN_HAND&&g.openSeat()>=0){
            int player=g.openSeat();
            LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
            for(int suit=0;suit<4;suit++){
                StringBuilder ranks=new StringBuilder();
                for(int c:g.hands.get(player))if(c/13==suit)ranks.append(RANKS[c%13]).append("  ");
                TextView row=new TextView(this);row.setTextSize(20);row.setTypeface(Typeface.DEFAULT_BOLD);
                row.setPadding(dp(22),dp(13),dp(14),dp(13));
                row.setTextColor(suit%2==0?0xfff5f7ff:0xffff8699);
                row.setText(SUITS[suit]+"    "+(ranks.length()==0?"—":ranks.toString()));list.addView(row);
            }
            popup(new AlertDialog.Builder(this).setTitle(NAMES[player]+" • Açık el").setView(list)
                .setPositiveButton("Masaya dön",null));return;
        }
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
        if(code==NEXT&&g.phase==DONE){if(g.round>=t.rounds)game=newMatch(g.mode);else g.deal();beginDeal();}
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
        Bitmap players;
        final Path clip=new Path();
        final Rect source=new Rect();
        Board(){
            super(MainActivity.this);setBackgroundColor(0xff081421);setClickable(true);
            try(InputStream input=getAssets().open("players.jpg")){
                BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=2;
                players=BitmapFactory.decodeStream(input,null,opts);
            }catch(IOException ignored){}
        }
        public void photo(int i,float x,float y,float d){
            if(players==null){text(NAMES[i].substring(0,1),x,y,d*.5f,CREAM,false);return;}
            int n=players.getWidth()/2,l=i%2*n,top=i/2*n;
            source.set(l,top,l+n,top+n);rect.set(x-d/2,y-d/2,x+d/2,y+d/2);
            clip.reset();clip.addCircle(x,y,d/2,Path.Direction.CW);
            canvas.save();canvas.clipPath(clip);paint.setColor(Color.WHITE);paint.setFilterBitmap(true);
            canvas.drawBitmap(players,source,rect,paint);canvas.restore();
        }
        public void light(float x,float y,float r,int color){
            paint.setColor(Color.WHITE);
            paint.setShader(new RadialGradient(x,y,r,color,color&0xffffff,Shader.TileMode.CLAMP));
            canvas.drawCircle(x,y,r,paint);paint.setShader(null);
        }
        public void rim(float x,float y,float w,float h,float r,int color,float weight){
            paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(weight);
            rect.set(x-w/2,y-h/2,x+w/2,y+h/2);canvas.drawRoundRect(rect,r,r,paint);paint.setStyle(Paint.Style.FILL);
        }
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
            canvas=c;c.save();c.scale(getWidth()/500f,getHeight()/1000f);
            long now=SystemClock.uptimeMillis();
            t.age=t.effects?now-change:5000;t.dealAge=t.effects?now-shuffle:5000;
            t.playAge=t.effects?now-dealt:5000;t.resultAge=t.effects?now-result:5000;
            float f=Math.min(1,t.playAge/245f);
            t.flight=1-(1-f)*(1-f);
            t.arrive=collect==0||!t.effects?1:Math.max(.04f,1-(now-collect)/285f);
            t.draw(game,this);c.restore();
            if(running&&!paused&&t.effects&&(t.age<(game==null?1850:1100)||collect!=0||t.resultAge<2600))
                postInvalidateOnAnimation();
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            float x=e.getX()*500/getWidth(),y=e.getY()*1000/getHeight();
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

