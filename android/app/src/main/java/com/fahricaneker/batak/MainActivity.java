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

import static com.fahricaneker.batak.Game.*;
import static com.fahricaneker.batak.Game.Phase.*;
import static com.fahricaneker.batak.Table.*;

public class MainActivity extends Activity {
    private Game game;
    Bitmap portraits(){return board.players;}
    private Board board;
    final Table t=new Table();
    Link link;
    Bitmap avatar;
    long reacted;
    Services services;
    private void today(){
        java.util.Calendar c=java.util.Calendar.getInstance();
        t.club.today(c.get(java.util.Calendar.YEAR)*1000+c.get(java.util.Calendar.DAY_OF_YEAR));
    }
    void persist(){
        android.util.AtomicFile file=new android.util.AtomicFile(new java.io.File(getFilesDir(),"club9"));
        java.io.FileOutputStream f=null;
        try{
            java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
            t.club.save(bytes);f=file.startWrite();f.write(bytes.toByteArray());file.finishWrite(f);
        }catch(IOException e){file.failWrite(f);t.note="Kayıt yapılamadı";}
    }
    private void snapshot(){
        if(!t.online&&game!=null){
            t.club.saved=game.phase==DONE&&game.round>=t.rounds?null:game;
            t.club.savedFormat=t.club.format;t.club.savedRounds=t.rounds;
        }
        persist();
    }
    private void menu(){
        if(link!=null){link.leave();link=null;}
        t.cloudRoom=false;t.inviteReady=false;t.online=false;t.names=Game.NAMES;t.chat="";t.reaction="";
        game=null;t.sheet=0;t.panel=null;t.showScores=t.showHand=false;paused=false;
        t.fast=prefs.getBoolean("fast",false);t.difficulty=prefs.getInt("difficulty",1);
        persist();refresh();
    }
    private void recordMatch(){
        t.record(game);
        SharedPreferences.Editor e=prefs.edit();
        for(int j=0;j<3;j++)e.putInt("stat"+game.mode+j,t.stats[game.mode][j]);
        e.apply();
    }
    private void react(String s){t.reaction=s;reacted=SystemClock.uptimeMillis();board.invalidate();}
    void message(String text){t.note=text;board.invalidate();}
    void prompt(int action,String title,String hint){
        Dialog d=new Dialog(this);d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        android.widget.LinearLayout pane=new android.widget.LinearLayout(this);
        pane.setOrientation(1);int unit=(int)(16*getResources().getDisplayMetrics().density);
        pane.setPadding(unit,unit,unit,unit);
        android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
        bg.setColor(COLORS[t.theme][1]);bg.setCornerRadius(unit);bg.setStroke(3,GOLD);pane.setBackground(bg);
        android.widget.TextView label=new android.widget.TextView(this);label.setText(title);label.setTextSize(20);label.setTextColor(GOLD);pane.addView(label);
        android.widget.EditText edit=new android.widget.EditText(this);edit.setSingleLine();edit.setTextColor(CREAM);edit.setHintTextColor(PALE);
        edit.setHint(hint);edit.setTextSize(16);edit.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(32)});pane.addView(edit);
        android.widget.Button ok=new android.widget.Button(this);ok.setText("Tamam");ok.setTextColor(INK);ok.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GOLD));pane.addView(ok);
        ok.setOnClickListener(v->{
            String s=Room.clean(edit.getText().toString(),action==RENAME?10:action==CHAT?22:32);if(s.isEmpty())return;
            d.dismiss();
            if(action==RENAME){t.club.name=s;services.renamed();persist();board.invalidate();}
            else if(action==CHAT){if(link!=null)link.send(-1,s);closeOverlay();}
            else connect(action,s);
        });
        d.setContentView(pane);d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);d.show();
        d.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*.87f),-2);
    }
    @Override protected void onActivityResult(int req,int status,Intent data){
        super.onActivityResult(req,status,data);
        if(req!=PHOTO||status!=RESULT_OK||data==null||data.getData()==null)return;
        try{
            BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
            try(InputStream in=getContentResolver().openInputStream(data.getData())){BitmapFactory.decodeStream(in,null,o);}
            if(o.outWidth<=0||o.outHeight<=0)throw new IOException();
            while(Math.max(o.outWidth,o.outHeight)/Math.max(1,o.inSampleSize)>1024)o.inSampleSize=Math.max(1,o.inSampleSize)*2;
            o.inJustDecodeBounds=false;
            try(InputStream in=getContentResolver().openInputStream(data.getData());java.io.OutputStream dst=openFileOutput("avatar.jpg",0)){
                Bitmap b=BitmapFactory.decodeStream(in,null,o);if(b==null)throw new IOException();
                int n=Math.min(b.getWidth(),b.getHeight());
                avatar=Bitmap.createScaledBitmap(Bitmap.createBitmap(b,(b.getWidth()-n)/2,(b.getHeight()-n)/2,n,n),256,256,true);
                avatar.compress(Bitmap.CompressFormat.JPEG,92,dst);board.invalidate();
            }
        }catch(Exception e){message("Fotoğraf okunamadı.");}
    }
    void connect(int type,String value){
        if(type==HOST||type==JOIN)startLink(type,value,"","");
        else services.connect(type,value);
    }
    void startLink(int type,String value,String token,String domain){
        if(t.sheet!=ONLINE&&t.sheet!=SALONS)return;
        t.roomInfo="Bağlanıyor…";t.chat="";showSheet(ROOM);
        link=new Link(this);link.connect(type,value,token,domain);
    }
    void ranks(Link source,String[] rows){
        if(link!=source)return;
        link=null;t.ranking=rows;showSheet(TR);
        if(rows.length==0)message("Henüz kayıt yok.");
    }
    void dropped(Link source){
        if(source!=link)return;
        menu();showSheet(ONLINE);message("Bağlantı kesildi. Masayı kontrol et.");
    }
    void receive(Link source,Room.ViewState v,String ip){
        if(source!=link)return;
        if(v.g==null){t.roomInfo=ip+"   #"+v.id;t.chat=v.count+" / 4 oyuncu";board.invalidate();return;}
        if(!v.msg.isEmpty()){t.chat=v.msg;react(v.msg);}
        if(source.version>=v.seq){if(source.version==v.seq){t.names=v.names;board.invalidate();}return;}
        t.hover=down=-1;
        source.version=v.seq;
        if(!t.online||game==null||game.round!=v.g.round){t.sheet=0;paused=false;t.online=true;t.rounds=v.g.limit;beginDeal();t.chat="";}
        if(v.g.table.size()>0&&(game==null||game.table.size()<v.g.table.size())){
            int p=v.g.seats.get(v.g.seats.size()-1);
            animate(p==1?61:p==3?439:250,p==0?823:p==2?234:380);
        }
        t.names=v.names;game=v.g;
        if(t.showHand&&game.openSeat()<0){t.showHand=false;paused=false;}
        if(game.complete()){recordMatch();result=SystemClock.uptimeMillis();if(Table.leading(game))playClip(4);}
        refresh();
    }
    private void clubAction(int code){
        if(t.configure(code)){board.invalidate();return;}
        if(code==CREATE){showSheet(ONLINE);connect(t.roomType,"");return;}
        if(code==LOBBY){showSheet(ONLINE);connect(code,"");return;}
        if(code==SIT||code==SIT+1){String id=t.desks.get(t.offset+code-SIT).id;showSheet(ONLINE);connect(INVITE,id);return;}
        Club c=t.club;
        if(code==CLOSE_SCORES){if(t.sheet==ROOM)menu();else if(t.sheet==ONLINE)showSheet(SALONS);else closeOverlay();return;}
        if(code>=HALL&&code<HALL+4){t.hall=code-HALL;showSheet(ONLINE);return;}
        if(t.sheet==ROOM&&code>=FILL&&code<=LEVEL+3&&link!=null){link.lobbyAction(code);return;}
        if(code==RETURN_ROOM){connect(INVITE,t.returnCode);return;}
        if(code==PHOTO){
            Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
            try{startActivityForResult(pick,PHOTO);}catch(ActivityNotFoundException e){message("Dosya seçici bulunamadı.");}return;
        }
        if(code==RENAME){prompt(code,"Oyuncu adı","En fazla 10 karakter");return;}
        if(code==JOIN){prompt(code,"Wi-Fi adresi ve kod","192.168.1.5 #123456");return;}
        if(code==INVITE){prompt(code,"Oda kodu","8 haneli kod");return;}
        if(code==ADD_FRIEND){prompt(code,"Oyuncu kodu","10 haneli kod");return;}
        if(code==COPY_ID){
            String copy=t.sheet==ROOM?t.roomInfo:t.playerId;
            ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("Batak",copy));
            message("Kod kopyalandı.");return;
        }
        if(code==PUBLIC||code==LOBBY||code==FRIENDS||code==ASK){connect(code,"");return;}
        if(code==CHAT){prompt(code,"Masaya mesaj","En fazla 22 karakter");return;}
        if(code==HOST||code==RANDOM||code==RANK||code==PRIVATE){connect(code,"");return;}
        if(code==GOOGLE||code==AD||code==BUYVIP||code==PACK){services.action(code);return;}
        if(code>=SEND&&code<SEND+6){
            String emoji=Club.EMOTES[code-SEND];
            if(link!=null)link.send(-1,emoji);else react(c.name+"  "+emoji);
            closeOverlay();return;
        }
        t.note="";
        if(code>=CLAIM&&code<CLAIM+3){today();if(c.claim(code-CLAIM)){playClip(3);t.note="Ödül hesabına eklendi.";}}
        if(code>=BUY&&code<BUY+6){
            int item=code-BUY;
            if(!c.buy(item))t.note="Bu ürün için altın yetersiz.";
            else{
                if(item>=4){t.theme=item-1;prefs.edit().putInt("felt",t.theme).apply();}
                t.note=Club.ITEMS[item]+" seçildi.";playClip(3);
            }
        }
        persist();board.invalidate();
    }

    private final Handler clock=new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private boolean running,paused,sound;
    private long opened,dealt,collect,change,shuffle,result;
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
        if(link!=null)link.close();services.close();stopClock();if(sounds!=null)sounds.release();sounds=null;super.onDestroy();
    }
    private int down=-1,pendingMode;
    private final Runnable step=()->{
        if(!running||paused||game==null||t.online)return;
        if(game.phase==TRICK){
            collect=SystemClock.uptimeMillis();
            board.invalidate();
            clock.postDelayed(()->{
                int winner=game.turn;game.autoStep();collect=0;
                if(winner>0&&game.phase!=DONE&&game.rng.nextInt(4)==0)react(NAMES[winner]+"  "+Club.EMOTES[game.rng.nextInt(6)]);
                if(game.phase==DONE){
                    today();
                    if(t.cup()&&(game.round==2||game.round==4)&&!Table.leading(game))t.rounds=game.round;
                    t.club.finish(game,t.rounds);snapshot();
                    result=SystemClock.uptimeMillis();
                    if(game.round==t.rounds){
                        recordMatch();
                        if(Table.leading(game))playClip(4);
                    }
                }
                refresh();
            },t.effects?285:70);
        }else{
            if(game.humanTurn())return;
            if(game.phase==PLAY){
                if(game.openSeat()==game.turn)animate(t.exposedX,t.exposedY);
                else animate(t.seatX(game.turn),t.seatY(game.turn));
            }
            game.autoStep();refresh();
        }
    };
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("table",MODE_PRIVATE);
        try{t.club=Club.load(new android.util.AtomicFile(new java.io.File(getFilesDir(),"club9")).openRead());}catch(Exception ignored){}
        avatar=BitmapFactory.decodeFile(getFileStreamPath("avatar.jpg").getPath());
        for(int i=0;i<4;i++)for(int j=0;j<3;j++)t.stats[i][j]=prefs.getInt("stat"+i+j,0);
        t.theme=prefs.getInt("felt",0);t.fast=prefs.getBoolean("fast",false);
        sound=prefs.getBoolean("sound",true);t.rounds=prefs.getInt("rounds",4);
        t.difficulty=prefs.getInt("difficulty",1);
        t.direction=prefs.getInt("direction",-1);
        if(t.theme>=3&&!t.club.has(t.theme+1))t.theme=0;
        if(b!=null){game=(Game)b.getSerializable("match");t.rounds=b.getInt("currentRounds",t.rounds);}
        t.effects=prefs.getBoolean("effects",true);loadSounds();
        board=new Board();setContentView(board);
        t.entry=game==null;services=Services.create(this);
        if(!t.account.isEmpty()||b!=null&&b.getBoolean("inside"))t.entry=false;
        immersive();
    }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused)immersive();}
    @Override public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putBoolean("inside",!t.entry);b.putInt("currentRounds",t.rounds);if(!t.online)b.putSerializable("match",game);}
    @Override public void onResume(){super.onResume();running=true;today();refresh();}
    @Override public void onPause(){running=false;snapshot();if(sounds!=null)sounds.autoPause();stopClock();super.onPause();}
    private void stopClock(){clock.removeCallbacksAndMessages(null);collect=0;t.hover=down=-1;}
    private void refresh(){
        change=SystemClock.uptimeMillis();stopClock();if(game==null)t.rounds=prefs.getInt("rounds",4);board.invalidate();
        if(!running||paused||game==null||game.phase==DONE||t.online)return;
        if(game.phase==TRICK){
            if((game.turn==0||game.mode==0&&game.turn==2)&&SystemClock.uptimeMillis()-dealt<150)
                clock.postDelayed(()->playClip(3),t.fast?235:315);
            clock.postDelayed(step,t.fast?830:1380);
        }
        else if(!game.humanTurn())clock.postDelayed(step,Math.max(t.fast?395:780,t.effects?shuffle+835-SystemClock.uptimeMillis():0));
    }
    private void animate(float x,float y){
        t.originX=x;t.originY=y;dealt=SystemClock.uptimeMillis();
        playClip(2);
    }
    void showSheet(int sheet){
        stopClock();paused=true;opened=SystemClock.uptimeMillis();t.sheet=sheet;
        t.note="";if(sheet==SALONS)services.halls();t.page=sheet==REVIEW?game.tricks.size()-1:0;
        board.invalidate();
    }
    @Override public void onBackPressed(){
        if(t.sheet==SETUP||t.sheet==BROWSE){showSheet(ONLINE);return;}
        if(t.sheet==ROOM){menu();return;}
        if(t.sheet==ONLINE){showSheet(SALONS);return;}
        if(t.sheet!=0||t.showScores||t.showHand){closeOverlay();return;}
        if(t.panel!=null){settingAction(t.expanded>=0?COLLAPSE:CANCEL);return;}
        if(game==null){super.onBackPressed();return;}
        if(game.phase==DONE&&game.round==t.rounds){menu();return;}
        showSheet(LEAVE);
    }
    private Game newMatch(int mode){
        t.rounds=prefs.getInt("rounds",4);
        t.fast=t.club.format==1||prefs.getBoolean("fast",false);
        t.difficulty=t.club.format==2?3:prefs.getInt("difficulty",1);
        if(t.club.format==1)t.rounds=1;
        if(t.club.format==2)t.rounds=8;
        Game result=new Game(mode);
        result.direction=t.direction;result.difficulty=t.difficulty;
        return result;
    }
    private void settings(){
        stopClock();paused=true;opened=SystemClock.uptimeMillis();
        t.openSettings(prefs.getInt("rounds",4),sound);board.invalidate();
    }
    private void settingAction(int code){
        if(code<0)return;
        if(code==RULES){
            rules();return;
        }
        if(code!=APPLY&&code!=CANCEL){
            t.editOption(code);if(t.expanded>=0)opened=SystemClock.uptimeMillis();playClip(0);board.invalidate();return;
        }
        if(code==APPLY){
            int[] v=t.panel;
            t.difficulty=v[0];t.direction=v[1]==0?-1:1;
            t.theme=t.themeIndex(v[2]);t.fast=v[3]==1;sound=v[6]==1;t.effects=v[5]==1;
            int count=(v[4]+1)*4;
            if(game==null)t.rounds=count;else game.difficulty=t.cup()?3:t.difficulty;
            prefs.edit().putBoolean("effects",t.effects).putInt("difficulty",t.difficulty).putInt("direction",t.direction)
                .putInt("felt",t.theme).putBoolean("fast",t.fast).putBoolean("sound",sound)
                .putInt("rounds",count).apply();
        }
        if(game!=null&&t.cup())t.difficulty=3;
        if(game!=null&&!t.online&&t.club.format==1)t.fast=true;
        t.panel=null;t.expanded=-1;paused=false;playClip(0);refresh();
    }
    private void rules(){showSheet(RULES);}
    void closeOverlay(){
        t.sheet=0;t.showScores=t.showHand=false;paused=t.panel!=null;playClip(0);refresh();
    }
    private void act(int code,float x,float y){
        if(t.entry&&game==null){
            if(code==GUEST){t.entry=false;t.note="";services.action(GUEST);refresh();}
            else if(code==GOOGLE||code==FACEBOOK)services.action(code);
            return;
        }
        if(t.sheet==REPLACE){
            if(code==QUIT){t.club.saved=null;game=newMatch(pendingMode);beginDeal();closeOverlay();}
            else if(code==CLOSE_SCORES)closeOverlay();
            return;
        }
        if(t.sheet>=PROFILE){if(code>=0)clubAction(code);return;}
        if(t.sheet!=0){
            if(code==SAVE&&t.sheet==LEAVE&&!t.online){snapshot();menu();}
            else if(code==QUIT&&t.sheet==LEAVE){if(!t.online)t.club.saved=null;menu();}
            else if(code==CLOSE_SCORES)closeOverlay();
            else if(code==PREV_PAGE||code==NEXT_PAGE){
                t.page=Math.max(0,Math.min(t.pages()-1,t.page+(code==PREV_PAGE?-1:1)));
                playClip(0);board.invalidate();
            }
            return;
        }
        if(t.showScores||t.showHand){if(code==CLOSE_SCORES)closeOverlay();return;}
        if(t.panel!=null){settingAction(code);return;}
        if(code<0||paused)return;
        if(code>=100)playClip(0);
        if(code==SALONS){showSheet(SALONS);return;}
        if(code==FRIENDS){showSheet(SALONS);connect(FRIENDS,"");return;}
        if(code==PROFILE||code==STORE||code==DAILY||code==ONLINE||code==EMOJI){today();showSheet(code);return;}
        if(code>=FORMAT&&code<FORMAT+3){t.club.format=code-FORMAT;board.invalidate();return;}
        if(code==CONTINUE&&t.club.saved!=null){
            game=t.club.saved;t.club.format=t.club.savedFormat;t.rounds=t.club.savedRounds;
            t.difficulty=game.difficulty;t.fast=t.club.format==1||prefs.getBoolean("fast",false);
            refresh();return;
        }
        if(code==INFO){rules();return;}
        if(code==STATS){showSheet(STATS);return;}
        if(code==REVIEW&&game!=null&&!game.tricks.isEmpty()){showSheet(REVIEW);return;}
        if(code==SETTINGS){settings();return;}
        if(code==MENU){onBackPressed();return;}
        if(code>=200&&code<=203){if(t.club.saved!=null){showSheet(REPLACE);pendingMode=code-200;return;}game=newMatch(code-200);beginDeal();refresh();return;}
        Game g=game;
        if(g==null)return;
        if(code==OPEN_HAND&&g.openSeat()>=0){
            stopClock();paused=true;opened=SystemClock.uptimeMillis();t.showHand=true;board.invalidate();return;
        }
        if(code==SCORE){
            stopClock();paused=true;opened=SystemClock.uptimeMillis();t.showScores=true;board.invalidate();return;
        }
        if(t.online){
            if(code==NEXT&&g.phase==DONE)menu();
            else if(g.humanTurn()&&link!=null){int k=g.onlineAction(code);if(k>=0)link.send(k,"");board.invalidate();}
            return;
        }
        if(code==NEXT&&g.phase==DONE){if(g.round>=t.rounds)game=newMatch(g.mode);else g.deal();beginDeal();}
        else if(!g.humanTurn())return;
        else if(code>=320&&g.phase==TRUMP)g.choose(code-320);
        else if(code>=300&&g.phase==BID)g.call(code-300);
        else if(code==BURY_NOW&&g.phase==BURY){
            if(g.selected.size()!=4)return;
            g.bury();
        }else if(code<52&&g.phase==BURY){
            if(!g.selected.remove(Integer.valueOf(code))&&g.selected.size()<4)g.selected.add(code);
        }else if(code<52&&g.phase==PLAY){
            int seat=y<600?2:0;
            if(!g.playFromTouch(seat,code))return;
            animate(x,y);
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
        public void tilt(float x,float y,float angle){
            android.graphics.Camera camera=new android.graphics.Camera();Matrix m=new Matrix();
            camera.rotateX(angle);camera.rotateY(-angle*.45f);camera.getMatrix(m);
            m.preTranslate(-x,-y);m.postTranslate(x,y);canvas.concat(m);
        }
        public void photo(int i,float x,float y,float d){
            if(i==0&&avatar!=null){
                rect.set(x-d/2,y-d/2,x+d/2,y+d/2);
                clip.reset();clip.addCircle(x,y,d/2,Path.Direction.CW);
                canvas.save();canvas.clipPath(clip);paint.setColor(Color.WHITE);canvas.drawBitmap(avatar,null,rect,paint);canvas.restore();return;
            }
            i%=4;
            if(players==null){text(NAMES[i].substring(0,1),x,y,d*.5f,CREAM,false);return;}
            int n=players.getWidth()/2,l=i%2*n,top=i/2*n;
            source.set(l,top,l+n,top+n);rect.set(x-d/2,y-d/2,x+d/2,y+d/2);
            clip.reset();clip.addCircle(x,y,d/2,Path.Direction.CW);
            canvas.save();canvas.clipPath(clip);paint.setColor(Color.WHITE);paint.setFilterBitmap(true);
            canvas.drawBitmap(players,source,rect,paint);canvas.restore();
        }
        public void light(float x,float y,float r,int color){
            if(!(r>0)||!Float.isFinite(r))return;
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
            t.flight=Table.travel(t.playAge,t.fast);
            t.arrive=collect==0||!t.effects?1:Math.max(.04f,1-(now-collect)/285f);
            t.shine=paused&&t.effects?Table.clamp((now-opened)/520f):1;
            t.reactionAge=t.reaction.isEmpty()?5000:now-reacted;t.draw(game,this);c.restore();
            if(running&&t.reactionAge<2500)postInvalidateOnAnimation();
            else if(running&&t.effects&&(paused?t.shine<1:t.age<(game==null?1850:1100)||collect!=0||t.resultAge<2600))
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
