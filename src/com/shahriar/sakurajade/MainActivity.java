package com.shahriar.sakurajade;
import android.app.*;import android.content.*;import android.graphics.*;import android.media.*;
import android.net.Uri;import android.media.projection.*;import android.hardware.display.*;import android.content.res.AssetFileDescriptor;import android.opengl.*;import android.os.*;import android.provider.MediaStore;
import android.view.*;import android.widget.FrameLayout;
import java.io.*;import java.net.*;import java.nio.*;import java.util.*;
import javax.microedition.khronos.egl.EGLConfig;import javax.microedition.khronos.opengles.GL10;

public class MainActivity extends Activity {
  static final String VERSION="3.0.0";
  static final String REPO="hasan092-sudo/SakuraJade";
  // screens
  static final int S_TITLE=0,S_MODES=1,S_GAME=2,S_MAP=3,S_STORY=4,S_MISSIONS=5,S_GARAGE=6,S_SETTINGS=7,S_HELP=8,S_PAUSE=9,S_DIALOG=10,S_DIAGRAM=11,S_PHONE=12,S_ACT=13,S_WEAPON=14,S_REC=15,S_NET=16,S_AUDIT=17,S_LOADING=18,S_CREDITS=19;
  int screen=S_TITLE, prevScreen=S_TITLE;
  // save state
  SharedPreferences prefs; int money=2500,xp=0,mode=0,carIdx=0,tune=0,paint=0;
  int[] chapter=new int[2]; Set<Integer> done=new HashSet<>(); Set<Integer> owned=new HashSet<>(Arrays.asList(0));
  Set<Integer> unlocked=new HashSet<>(); // region fast travel mode*100+region
  boolean musicOn=true,sfxOn=true,invertY=false; int quality=1; float sens=1f; //0 low1 med2 high
  // player (metres)
  double px=6400,pz=5600,pyaw=0,pitch=0.18,speed=0; boolean driving=false,thirdPerson=false,running=false;
  double carX=6420,carZ=5620,carYaw=0; int vehicle=0; //0 foot/car 1 train 2 boat
  double timeOfDay=16.6; int weather=0; // golden hour default; 0 clear1 rain2 snow3 fog
  WorldData.Mission activeMission=null; double missionTimer=0; String toast=""; long toastUntil=0;
  String dialogTitle="",dialogBody=""; List<String[]> dialogBtns=new ArrayList<>();
  String updateTag="",updateUrl="",updateNotes=""; boolean updateShown=false;
  List<WorldData.Mission> allMissions=WorldData.missions();
  MediaPlayer music; ToneGenerator tones;
  GLView gl; Overlay overlay; Renderer renderer;
  // input state
  float joyX=0,joyY=0; boolean gas=false,brake=false,steerL=false,steerR=false;
  int missionScroll=0,storyScroll=0,phoneScroll=0,actScroll=0;
  boolean photoMode=false, capturePhoto=false;
  double playerY=0,velY=0; int damage=0;
  boolean inside=false; String interiorType="House"; double inX,inZ,entryX,entryZ; int inFloor=0,inFloors=1; long inSeed=0;
  int wanted=0; double wantedTimer=0,policeX=0,policeZ=0; boolean policeActive=false;
  int season=0; double alt=0,flightSpeed=0,bikeYaw=0; boolean onBike=false; double bikeX=6435,bikeZ=5585;
  boolean drone=false,droneFollow=true; double droneX,droneZ,droneAlt=25,droneYaw=0,droneBattery=100; int droneVideo=0;
  Set<Integer> properties=new HashSet<>(); int bank=0;
  int lead=0,relationship=1,karma=0; boolean holdHands=false,partnerCall=false;
  double partnerX=6428,partnerZ=5592; Set<Integer> speciesSeen=new HashSet<>();
  double fuel=72,engineHealth=100; int outfit=0; boolean cover=false,slowMo=false,aiming=false;
  String weapon="Fists"; int ammo=0; boolean longGun=false;
  int fitness=50,hunger=70,energy=80,body=50; boolean petDog=false; int radio=0;
  String activity=""; double actX,actZ; int restorePct=0;
  int recRes=1080,recFps=60; boolean recording=false; String lastVideoPath="";
  android.media.projection.MediaProjection projection;
  android.hardware.display.VirtualDisplay vDisplay; MediaRecorder recorder;
  // multiplayer
  boolean netHost=false,netJoined=false,voiceChat=false; String netStatus="Offline",myIp="",roomCodeStr="";
  java.util.Map<String,double[]> peers=new java.util.concurrent.ConcurrentHashMap<>();
  java.util.Map<String,String> peerNames=new java.util.concurrent.ConcurrentHashMap<>();
  java.util.List<java.io.PrintWriter> netWriters=Collections.synchronizedList(new ArrayList<>());
  java.io.PrintWriter netOut; java.net.ServerSocket serverSock; Thread netThread; long lastNetSend=0;
  String lastChat=""; Set<Integer> brokenProps=new HashSet<>();
  // water system: sea/river/lake/pond/pool everywhere
  double waterDepth=0,swimY=0,breath=100,wetTimer=0,strokePhase=0; boolean diving=false,wasInWater=false;
  String waterName=""; double jetX=0,jetZ=0,jetYaw=0; boolean treasureFound=false;
  // detail-audit systems: image quality, selfie, skydive, ferris, fishing
  int renderScale=100,framePacing=60,reflQuality=1,auditScroll=0; boolean sharpen=true,hdrColour=true;
  boolean selfie=false,skydiving=false,chute=false; double skyY=0,skyVel=0,ferrisT=0;
  int fishState=0; long fishAt=0; int fishCaught=0;
  int gameDay=1,passportState=0,passportExpiry=0,visaJP=0,visaCN=0,stamps=0;
  int taxDue=0,finesDue=0,banUntil=0; boolean caseOpen=false,contraband=false,partnerPassport=false;
  int voyageRoute=-1; double voyageP=0; boolean voyageIsland=false; int ticketRoute=-1;
  Set<Integer> secretsFound=new HashSet<>(),secretDone=new HashSet<>(); int collectibles=0;
  SoundPool sfxPool; java.util.Map<String,Integer> sfxIds=new HashMap<>(); long lastAmbient=0;
  // v3 graphics: 4K / 120fps modes, dynamic resolution, live honest values
  int gfxMode=GameLogic.GFX_AUTO,resTarget=1440,fpsTarget=90; boolean dynRes=true,showFps=true,vsyncOn=true;
  volatile double dynScale=1.0,actualFps=0,frameMsAvg=0; volatile int actualRenderW=0,actualRenderH=0;
  volatile int thermalStatus=0; long lastThermalNotice=0; int settingsPage=0;
  final float[] frameGraph=new float[90]; volatile int frameGraphIdx=0;
  // v3 asset packs
  final java.util.Map<String,String> packStatus=new java.util.concurrent.ConcurrentHashMap<>();
  volatile String packDownloading=""; volatile int packPct=0;
  MediaPlayer ambientPlayer; String ambientName=""; long lastAmbientCheck=0;
  long loadingUntil=0; String loadingTip=""; String achText=""; long achUntil=0;
  static final String[] TIPS={
    "Tip: Download the asset packs in Settings for 4K textures, models and ambient audio.",
    "Tip: Graphics mode 4K + 120fps is selectable — actual fps/resolution is shown live.",
    "Tip: Japan and China are ~800 km apart by sea. Take a ferry, cruise, cargo ship or flight.",
    "Tip: You need a passport + visa to cross countries. Unpaid tax or an open case = refusal.",
    "Tip: Secret places are unmarked. Phone -> Secrets shows clues.",
    "Tip: Swim, dive and climb out anywhere — sea, rivers, lakes, ponds and pools.",
    "Tip: Host a server and play with friends on the same Wi-Fi.",
    "Tip: Drone view follows your car. Record up to 4K120 (honest encoder clamp)."};
  void achievement(String t){achText=t;achUntil=System.currentTimeMillis()+4200;
    beep(ToneGenerator.TONE_PROP_ACK);}

  public void onCreate(Bundle b){super.onCreate(b);
    prefs=getSharedPreferences("sakurajade",MODE_PRIVATE);loadSave();
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    FrameLayout root=new FrameLayout(this);
    renderer=new Renderer(); gl=new GLView(this); gl.setEGLContextClientVersion(3);
    gl.setRenderer(renderer); gl.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    overlay=new Overlay(this); root.addView(gl); root.addView(overlay);
    setContentView(root); hideBars();
    if(Build.VERSION.SDK_INT>=33)try{requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},5);}catch(Exception ignored){}
    tones=new ToneGenerator(AudioManager.STREAM_MUSIC,60);
    startMusic(); initSfx(); checkUpdate(false);
    toast("Welcome to Sakura & Jade — real size: 1 unit = 1 metre");
  }
  void hideBars(){getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);}
  protected void onResume(){super.onResume();gl.onResume();hideBars();if(musicOn&&music!=null)music.start();}
  protected void onPause(){super.onPause();gl.onPause();save();if(music!=null)music.pause();}
  public void onBackPressed(){ if(screen==S_GAME){screen=S_PAUSE;} else if(screen!=S_TITLE){screen=(screen==S_PAUSE?S_GAME:S_TITLE);} overlay.invalidate(); }
  void startMusic(){try{if(music!=null){music.release();}
    AssetFileDescriptor afd=getAssets().openFd("music.wav");music=new MediaPlayer();
    music.setDataSource(afd.getFileDescriptor(),afd.getStartOffset(),afd.getLength());music.setLooping(true);
    music.setVolume(0.35f,0.35f);music.prepare();if(musicOn)music.start();}catch(Exception ignored){}}
  void initSfx(){try{sfxPool=new SoundPool.Builder().setMaxStreams(6).build();
    for(String n:new String[]{"bird","cat","dog","rain","engine","train","boat","cafe","jump","splash"}){
      AssetFileDescriptor afd=getAssets().openFd(n+".wav");
      sfxIds.put(n,sfxPool.load(afd,1));}}catch(Exception ignored){}}
  void playSfx(String n){if(!sfxOn||sfxPool==null)return;Integer id=sfxIds.get(n);
    if(id!=null)sfxPool.play(id,0.7f,0.7f,1,0,1f);}
  void ambientSounds(){updateAmbientPack();long now=System.currentTimeMillis();
    if(now-lastAmbient<7000||screen!=S_GAME)return;lastAmbient=now;
    WorldData.Region r=nearestRegion();
    if(weather==1)playSfx("rain");
    else if(vehicle==1)playSfx("train");
    else if(vehicle==2)playSfx("boat");
    else if(driving&&Math.abs(speed)>5)playSfx("engine");
    else if(dist(px,pz,r.x-60,r.z+40)<45)playSfx("cafe");
    else{String[] pool={"bird","bird","cat","dog"};playSfx(pool[(int)(Math.random()*pool.length)]);}}
  void beep(int tone){if(sfxOn&&tones!=null)try{tones.startTone(tone,120);}catch(Exception ignored){}}
  void toast(String s){toast=s;toastUntil=System.currentTimeMillis()+4200;if(overlay!=null)overlay.postInvalidate();}

  void loadSave(){money=prefs.getInt("money",2500);xp=prefs.getInt("xp",0);mode=prefs.getInt("mode",0);
    carIdx=prefs.getInt("car",0);tune=prefs.getInt("tune",0);paint=prefs.getInt("paint",0);
    chapter[0]=prefs.getInt("ch0",0);chapter[1]=prefs.getInt("ch1",0);
    done=GameLogic.parseDone(prefs.getString("done",""));
    owned=GameLogic.parseDone(prefs.getString("owned","0"));if(owned.isEmpty())owned.add(0);
    unlocked=GameLogic.parseDone(prefs.getString("unlocked",""));properties=GameLogic.parseDone(prefs.getString("properties",""));bank=prefs.getInt("bank",0);lead=prefs.getInt("lead",0);relationship=prefs.getInt("rel",1);karma=prefs.getInt("karma",0);fitness=prefs.getInt("fit",50);speciesSeen=GameLogic.parseDone(prefs.getString("species",""));
    musicOn=prefs.getBoolean("music",true);sfxOn=prefs.getBoolean("sfx",true);
    invertY=prefs.getBoolean("invert",false);quality=prefs.getInt("quality",1);sens=prefs.getFloat("sens",1f);
    renderScale=prefs.getInt("rscale",100);framePacing=prefs.getInt("pacing",60);
    reflQuality=prefs.getInt("refl",1);sharpen=prefs.getBoolean("sharp",true);hdrColour=prefs.getBoolean("hdr",true);
    gfxMode=prefs.getInt("gfxmode",GameLogic.GFX_AUTO);resTarget=prefs.getInt("restarget",1440);
    fpsTarget=prefs.getInt("fpstarget",90);dynRes=prefs.getBoolean("dynres",true);
    showFps=prefs.getBoolean("showfps",true);vsyncOn=prefs.getBoolean("vsync",true);
    px=prefs.getFloat("px",6400);pz=prefs.getFloat("pz",5600);
    gameDay=prefs.getInt("gday",1);passportState=prefs.getInt("ppstate",0);passportExpiry=prefs.getInt("ppexp",0);
    visaJP=prefs.getInt("visajp",0);visaCN=prefs.getInt("visacn",0);stamps=prefs.getInt("stamps",0);
    taxDue=prefs.getInt("taxdue",0);finesDue=prefs.getInt("finesdue",0);banUntil=prefs.getInt("banuntil",0);
    caseOpen=prefs.getBoolean("caseopen",false);partnerPassport=prefs.getBoolean("partnerpp",false);
    voyageRoute=prefs.getInt("voyroute",-1);voyageP=prefs.getFloat("voyp",0);
    secretsFound=GameLogic.parseDone(prefs.getString("secrets",""));
    secretDone=GameLogic.parseDone(prefs.getString("secretdone",""));collectibles=prefs.getInt("collect",0);}
  void save(){prefs.edit().putInt("money",money).putInt("xp",xp).putInt("mode",mode).putInt("car",carIdx)
    .putInt("tune",tune).putInt("paint",paint).putInt("ch0",chapter[0]).putInt("ch1",chapter[1])
    .putString("done",GameLogic.serializeDone(done)).putString("owned",GameLogic.serializeDone(owned))
    .putString("unlocked",GameLogic.serializeDone(unlocked)).putString("properties",GameLogic.serializeDone(properties)).putInt("bank",bank).putInt("lead",lead).putInt("rel",relationship).putInt("karma",karma).putInt("fit",fitness).putString("species",GameLogic.serializeDone(speciesSeen)).putBoolean("music",musicOn).putBoolean("sfx",sfxOn)
    .putBoolean("invert",invertY).putInt("quality",quality).putFloat("sens",sens)
    .putInt("rscale",renderScale).putInt("pacing",framePacing).putInt("refl",reflQuality)
    .putBoolean("sharp",sharpen).putBoolean("hdr",hdrColour)
    .putFloat("px",(float)px).putFloat("pz",(float)pz)
    .putInt("gday",gameDay).putInt("ppstate",passportState).putInt("ppexp",passportExpiry)
    .putInt("visajp",visaJP).putInt("visacn",visaCN).putInt("stamps",stamps)
    .putInt("taxdue",taxDue).putInt("finesdue",finesDue).putInt("banuntil",banUntil)
    .putBoolean("caseopen",caseOpen).putBoolean("partnerpp",partnerPassport)
    .putInt("voyroute",voyageRoute).putFloat("voyp",(float)voyageP)
    .putString("secrets",GameLogic.serializeDone(secretsFound))
    .putString("secretdone",GameLogic.serializeDone(secretDone)).putInt("collect",collectibles)
    .putInt("gfxmode",gfxMode).putInt("restarget",resTarget).putInt("fpstarget",fpsTarget)
    .putBoolean("dynres",dynRes).putBoolean("showfps",showFps).putBoolean("vsync",vsyncOn).apply();}

  void startMode(int m){mode=m;List<WorldData.Region> rs=WorldData.regions(m);
    int start=(m==0?10:3);RegionStart(rs.get(start));unlocked.add(m*100+start);
    vehicle=0;driving=false;speed=0;save();
    loadingTip=TIPS[(int)(Math.random()*TIPS.length)];
    loadingUntil=System.currentTimeMillis()+2200;screen=S_LOADING;
    toast(rs.get(start).name+" — "+rs.get(start).desc);}
  void RegionStart(WorldData.Region r){px=r.x;pz=r.z+80;carX=r.x+18;carZ=r.z+95;carYaw=0;pyaw=0;}
  WorldData.Region nearestRegion(){WorldData.Region best=null;double bd=1e18;
    for(WorldData.Region r:WorldData.regions(mode)){double d=dist(px,pz,r.x,r.z);if(d<bd){bd=d;best=r;}}return best;}
  static double dist(double x1,double z1,double x2,double z2){return Math.hypot(x1-x2,z1-z2);}
  int viewDist(){return quality==0?520:quality==1?820:1000;}


  // ---------- v3 asset packs: download (resume) + SHA-256 + unzip ----------
  java.io.File packDir(){java.io.File d=new java.io.File(getExternalFilesDir(null),"packs");
    if(!d.exists())d.mkdirs();return d;}
  boolean packInstalled(String id){return new java.io.File(packDir(),id+"/.installed").exists();}
  String packStatusText(GameLogic.Pack pk){
    if(packDownloading.equals(pk.id))return "Downloading "+packPct+"%";
    if(packInstalled(pk.id))return "Installed ✓";
    String st=packStatus.get(pk.id);return st!=null?st:"Not downloaded ("+GameLogic.sizeLabel(pk.bytes)+")";}
  void downloadPack(GameLogic.Pack pk){
    if(packInstalled(pk.id)){toast(pk.label+": already installed ✓");return;}
    if(!packDownloading.isEmpty()){toast("Wait — "+packDownloading+" pack is downloading ("+packPct+"%)");return;}
    packDownloading=pk.id;packPct=0;packStatus.put(pk.id,"Starting…");
    toast("⬇ "+pk.label+" ("+GameLogic.sizeLabel(pk.bytes)+") — keep game open, Wi-Fi recommended");
    new Thread(()->{try{
      java.io.File dir=packDir();java.io.File part=new java.io.File(dir,pk.file+".part");
      java.io.File zip=new java.io.File(dir,pk.file);
      // multi-part packs: parts are binary chunks of the zip, concatenated;
      // resume works across parts via byte offset into the joined stream.
      long have=part.exists()?part.length():0;
      long total=pk.bytes;long done=have;long lastUi=0;
      java.io.FileOutputStream out=new java.io.FileOutputStream(part,have>0);
      long skip=have;
      for(String partFile:pk.parts){
        HttpURLConnection c=(HttpURLConnection)new URL(GameLogic.packUrl(partFile)).openConnection();
        c.setConnectTimeout(15000);c.setReadTimeout(60000);
        c.connect();int code=c.getResponseCode();
        if(code!=200&&code!=206)throw new IOException("HTTP "+code+" "+partFile);
        long partLen=c.getContentLengthLong();
        if(skip>=partLen&&partLen>0){skip-=partLen;c.disconnect();continue;}
        java.io.InputStream in=c.getInputStream();
        long toSkip=skip;skip=0;
        while(toSkip>0){long sk=in.skip(toSkip);if(sk<=0)break;toSkip-=sk;}
        byte[] buf=new byte[1<<16];int n;
        while((n=in.read(buf))>0){out.write(buf,0,n);done+=n;
          packPct=GameLogic.downloadPct(done,total);
          if(System.currentTimeMillis()-lastUi>600){lastUi=System.currentTimeMillis();
            packStatus.put(pk.id,"Downloading "+packPct+"% ("+GameLogic.sizeLabel(done)+")");
            if(overlay!=null)overlay.postInvalidate();}}
        in.close();c.disconnect();}
      out.close();
      // SHA-256 verify (when manifest hash known)
      if(pk.sha256!=null&&pk.sha256.length()==64){
        String h=sha256(part);
        if(!h.equalsIgnoreCase(pk.sha256)){part.delete();
          throw new IOException("Checksum mismatch — download again");}}
      if(zip.exists())zip.delete();
      if(!part.renameTo(zip))throw new IOException("Could not finish file");
      // unzip into packs/<id>/
      java.io.File dest=new java.io.File(dir,pk.id);dest.mkdirs();
      java.util.zip.ZipInputStream zin=new java.util.zip.ZipInputStream(
        new java.io.BufferedInputStream(new java.io.FileInputStream(zip)));
      java.util.zip.ZipEntry e;byte[] zb=new byte[1<<16];
      while((e=zin.getNextEntry())!=null){
        java.io.File f=new java.io.File(dest,e.getName());
        String canon=f.getCanonicalPath();
        if(!canon.startsWith(dest.getCanonicalPath()))continue; // zip-slip guard
        if(e.isDirectory()){f.mkdirs();continue;}
        f.getParentFile().mkdirs();
        java.io.FileOutputStream zo=new java.io.FileOutputStream(f);int zn;
        while((zn=zin.read(zb))>0)zo.write(zb,0,zn);zo.close();}
      zin.close();
      new java.io.FileOutputStream(new java.io.File(dest,".installed")).close();
      zip.delete();
      packStatus.put(pk.id,"Installed ✓");
      runOnUiThread(()->toast("✓ "+pk.label+" installed — restart game to load new assets"));
    }catch(Exception ex){
      packStatus.put(pk.id,"Failed: "+ex.getMessage()+" (tap to resume)");
      runOnUiThread(()->toast("⬇ "+pk.label+" failed: "+ex.getMessage()+" — tap again to resume"));
    }finally{packDownloading="";packPct=0;if(overlay!=null)overlay.postInvalidate();}}).start();}
  String sha256(java.io.File f)throws Exception{
    java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");
    java.io.InputStream in=new java.io.BufferedInputStream(new java.io.FileInputStream(f));
    byte[] b=new byte[1<<16];int n;while((n=in.read(b))>0)md.update(b,0,n);in.close();
    StringBuilder sb=new StringBuilder();
    for(byte x:md.digest())sb.append(String.format("%02x",x));return sb.toString();}
  // ambient audio from pack (looping, context-aware), falls back to bundled sfx
  void updateAmbientPack(){
    if(!packInstalled("audio")||screen!=S_GAME)return;
    long now=System.currentTimeMillis();if(now-lastAmbientCheck<4000)return;lastAmbientCheck=now;
    String want;
    WorldData.Region r=nearestRegion();
    if(weather==1||weather==4)want="rain_roof";
    else if(vehicle==1)want="train_ride";
    else if(vehicle==2||voyageRoute>=0)want="sea_shore";
    else if(inside)want="cafe_room";
    else if(timeOfDay>20.5||timeOfDay<5.5)want="night_crickets";
    else if(r.biome==0||r.biome==8)want="city_street";
    else if(waterDepth>0.1)want="river_stream";
    else want="birds_dawn";
    if(want.equals(ambientName)&&ambientPlayer!=null&&ambientPlayer.isPlaying())return;
    try{java.io.File f=new java.io.File(packDir(),"audio/audio/"+want+".ogg");
      if(!f.exists())f=new java.io.File(packDir(),"audio/"+want+".ogg");
      if(!f.exists())return;
      if(ambientPlayer!=null){ambientPlayer.release();}
      ambientPlayer=new MediaPlayer();ambientPlayer.setDataSource(f.getAbsolutePath());
      ambientPlayer.setLooping(true);ambientPlayer.setVolume(0.5f,0.5f);
      ambientPlayer.prepare();if(sfxOn)ambientPlayer.start();ambientName=want;
    }catch(Exception ignored){}}

  // ---------- update ----------
  void checkUpdate(boolean manual){new Thread(()->{try{
      HttpURLConnection c=(HttpURLConnection)new URL("https://api.github.com/repos/"+REPO+"/releases/latest").openConnection();
      c.setRequestProperty("Accept","application/vnd.github+json");c.setConnectTimeout(8000);c.setReadTimeout(8000);
      BufferedReader br=new BufferedReader(new InputStreamReader(c.getInputStream()));StringBuilder sb=new StringBuilder();String line;
      while((line=br.readLine())!=null)sb.append(line);String j=sb.toString();
      String tag=jsonStr(j,"tag_name");String notes=jsonStr(j,"body");
      String url="";int i=0;while((i=j.indexOf("browser_download_url",i))>=0){String u=jsonStr(j.substring(i),"browser_download_url");
        if(u.endsWith(".apk")){url=u;break;}i+=10;}
      if(GameLogic.isNewer(tag,VERSION)&&!url.isEmpty()){updateTag=tag;updateUrl=url;updateNotes=notes;
        runOnUiThread(()->{showUpdateBox();notifyUpdate();});}
      else if(manual)runOnUiThread(()->toast("You are on the latest version ("+VERSION+")"));
    }catch(Exception e){if(manual)runOnUiThread(()->toast("Update check failed — check internet and retry"));}}).start();}
  static String jsonStr(String j,String key){String q=Character.toString((char)34);String p=q+key+q;int i=j.indexOf(p);if(i<0)return "";
    i=j.indexOf('"',j.indexOf(':',i)+1);if(i<0)return "";StringBuilder b=new StringBuilder();
    for(int k=i+1;k<j.length();k++){char ch=j.charAt(k);if(ch=='\\'&&k+1<j.length()){char n=j.charAt(++k);
      b.append(n=='n'?'\n':n);}else if(ch=='"')break;else b.append(ch);}return b.toString();}
  void showUpdateBox(){dialogTitle="Twin Empires update: "+updateTag;
    dialogBody="A new Sakura & Jade is ready.\n\n"+(updateNotes.length()>500?updateNotes.substring(0,500):updateNotes)+
      "\n\n⚠ v3 is a BIG graphics update: base APK + optional asset packs (GB range, Wi-Fi recommended).\nTap Download & Install — your save, cars and missions stay.";
    dialogBtns=Arrays.asList(new String[]{"Download & Install","update_now"},new String[]{"Later","dialog_close"});
    prevScreen=screen;screen=S_DIALOG;overlay.invalidate();}
  void notifyUpdate(){try{NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
    if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("updates","Updates",NotificationManager.IMPORTANCE_DEFAULT));
    Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"updates"):new Notification.Builder(this);
    nm.notify(7,nb.setSmallIcon(android.R.drawable.stat_sys_download_done)
      .setContentTitle("Twin Empires update "+updateTag).setContentText("Open the game to download & install").build());
    }catch(Exception ignored){}}

  // ---------- actions (every button) ----------
  void action(String a){beep(ToneGenerator.TONE_PROP_BEEP);
    if(a.equals("play"))screen=S_MODES;
    else if(a.equals("mode_japan"))startMode(0);
    else if(a.equals("mode_china"))startMode(1);
    else if(a.equals("continue")){screen=S_GAME;}
    else if(a.equals("story"))screen=S_STORY;
    else if(a.equals("missions")){screen=S_MISSIONS;missionScroll=0;}
    else if(a.equals("map")){prevScreen=screen;screen=S_MAP;}
    else if(a.equals("garage"))screen=S_GARAGE;
    else if(a.equals("settings")){prevScreen=screen;screen=S_SETTINGS;}
    else if(a.equals("help"))screen=S_HELP;
    else if(a.equals("diagram"))screen=S_DIAGRAM;
    else if(a.equals("title")){screen=S_TITLE;save();}
    else if(a.equals("pause"))screen=S_PAUSE;
    else if(a.equals("resume"))screen=S_GAME;
    else if(a.equals("back_game"))screen=S_GAME;
    else if(a.equals("map_close"))screen=prevScreen==S_MAP?S_TITLE:prevScreen;
    else if(a.equals("back_title"))screen=S_TITLE;
    else if(a.equals("dialog_close"))screen=prevScreen==S_DIALOG?S_GAME:prevScreen;
    else if(a.equals("update_check")){toast("Checking for updates…");checkUpdate(true);}
    else if(a.equals("update_now")){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(updateUrl)));}catch(Exception e){toast("Could not open download");}}
    else if(a.equals("set_quality")){quality=(quality+1)%3;toast("Quality: "+new String[]{"Low (fast)","Medium","High (long view)"}[quality]);save();}
    else if(a.equals("set_rscale")){renderScale=renderScale==50?75:renderScale==75?100:renderScale==100?125:50;
      toast("AI-upscale style render scale: "+renderScale+"% (honest label, not DLSS)");save();}
    else if(a.equals("set_pacing")){framePacing=framePacing==30?60:framePacing==60?120:30;
      toast("Frame pacing target: "+framePacing+" fps (frame-generation style smoothing, honest label)");save();}
    else if(a.equals("set_sharpen")){sharpen=!sharpen;toast("Sharpening "+(sharpen?"ON":"OFF"));save();}
    else if(a.equals("set_hdr")){hdrColour=!hdrColour;toast("HDR-like colour "+(hdrColour?"ON":"OFF"));save();}
    else if(a.equals("set_refl")){reflQuality=(reflQuality+1)%3;
      toast("Reflections: "+new String[]{"Low","Ray-traced-look (approx.)","Ultra ray-traced-look (approx.)"}[reflQuality]);save();}
    else if(a.equals("gfx_mode")){gfxMode=(gfxMode+1)%5;int[] pr=GameLogic.gfxPreset(gfxMode,resTarget,fpsTarget);
      resTarget=pr[0];fpsTarget=pr[1];dynScale=1.0;
      toast("Graphics: "+GameLogic.GFX_NAMES[gfxMode]+" — target "+(resTarget>=2160?"4K":resTarget+"p")+" @"+fpsTarget+
        "fps (actual shown live; sustained depends on GPU/heat)");save();}
    else if(a.equals("res_target")){resTarget=GameLogic.nextRes(resTarget);gfxMode=GameLogic.GFX_CUSTOM;dynScale=1.0;
      toast("Render resolution target: "+(resTarget>=2160?"4K 3840x2160 (supersampled)":resTarget+"p"));save();}
    else if(a.equals("fps_target")){fpsTarget=GameLogic.nextFps(fpsTarget);gfxMode=GameLogic.GFX_CUSTOM;
      toast("Frame-rate target: "+fpsTarget+" fps (actual fps shown live)");save();}
    else if(a.equals("dyn_res")){dynRes=!dynRes;if(!dynRes)dynScale=1.0;
      toast("Dynamic resolution "+(dynRes?"ON — auto-scales to hold "+fpsTarget+"fps":"OFF — fixed "+resTarget+"p"));save();}
    else if(a.equals("fps_counter")){showFps=!showFps;toast("FPS counter + frame graph "+(showFps?"ON":"OFF"));save();}
    else if(a.equals("vsync")){vsyncOn=!vsyncOn;toast("VSync / frame pacing "+(vsyncOn?"ON":"OFF"));save();}
    else if(a.equals("settings_page")){settingsPage=1-settingsPage;}
    else if(a.equals("pack_tex"))downloadPack(GameLogic.PACKS[0]);
    else if(a.equals("pack_models"))downloadPack(GameLogic.PACKS[1]);
    else if(a.equals("pack_audio"))downloadPack(GameLogic.PACKS[2]);
    else if(a.equals("pack_all")){downloadPack(GameLogic.PACKS[0]);downloadPack(GameLogic.PACKS[1]);downloadPack(GameLogic.PACKS[2]);}
    else if(a.equals("credits"))screen=S_CREDITS;
    else if(a.equals("detail_audit")){screen=S_AUDIT;auditScroll=0;}
    else if(a.equals("audit_next"))auditScroll+=9;
    else if(a.equals("audit_prev"))auditScroll=Math.max(0,auditScroll-9);
    else if(a.equals("selfie")){selfie=!selfie;thirdPerson=true;
      toast(selfie?"🤳 Selfie camera — Photo button to shoot":"Selfie camera off");}
    else if(a.equals("skydive")){if((vehicle==4||vehicle==5)&&alt>60){skydiving=true;chute=false;
        skyY=alt;skyVel=0;vehicle=0;toast("🪂 Skydiving! Tap Parachute before the ground");}
      else toast("Board a plane/helicopter and climb above 60 m, then Skydive (Phone)");}
    else if(a.equals("parachute")){if(skydiving){chute=true;toast("🪂 Parachute open — steer with joystick");}}
    else if(a.equals("ferris")){WorldData.Region r=nearestRegion();
      if(dist(px,pz,r.x-420,r.z-320)<90){vehicle=7;ferrisT=0;toast("🎡 Ferris wheel ride — Interact to step off");}
      else toast("Ferris wheel is at Yokohama / Hong Kong harbour");}
    else if(a.equals("fishing")){if(fishState==2){fishState=0;fishCaught++;
        int reward=180+(int)(Math.random()*420);money+=reward;xp+=30;
        toast("🐟 Caught! +"+reward+" cr (total "+fishCaught+")");playSfx("splash");save();}
      else if(waterDepth>0.1||waterDepthAt(px+Math.sin(pyaw)*8,pz+Math.cos(pyaw)*8)>0.1){
        fishState=1;fishAt=System.currentTimeMillis()+2500+(long)(Math.random()*4500);
        toast("🎣 Cast! Wait for the bite…");playSfx("splash");}
      else toast("Stand at a river/lake/pond/sea edge, then Fishing (Phone)");}
    else if(a.equals("grill")){if(inside){hunger=Math.min(100,hunger+35);energy=Math.min(100,energy+8);
        toast("🍖 Grilled on the deck — hunger restored");save();}else toast("Enter a house first (deck grill inside)");}
    else if(a.equals("fishtank")){if(inside){karma+=1;toast("🐠 Fish tank: goldfish, neon tetras, a tiny castle. Calm +karma");save();}
      else toast("Enter a house first (fish tank inside)");}
    else if(a.equals("set_music")){musicOn=!musicOn;if(music!=null){if(musicOn)music.start();else music.pause();}save();}
    else if(a.equals("set_sfx")){sfxOn=!sfxOn;save();}
    else if(a.equals("set_invert")){invertY=!invertY;save();}
    else if(a.equals("sens_up")){sens=Math.min(2.5f,sens+0.25f);save();}
    else if(a.equals("sens_down")){sens=Math.max(0.25f,sens-0.25f);save();}
    else if(a.equals("time_day")){timeOfDay=10.5;toast("Daytime");}
    else if(a.equals("time_dusk")){timeOfDay=18.2;toast("Sunset");}
    else if(a.equals("time_night")){timeOfDay=21.5;toast("Night — neon on");}
    else if(a.equals("weather")){weather=(weather+1)%5;toast("Weather: "+new String[]{"Clear","Rain","Snow","Fog","Typhoon Storm"}[weather]);}
    else if(a.equals("camera")){thirdPerson=!thirdPerson;toast(thirdPerson?"Third person":"First person (eye 1.65 m)");}
    else if(a.equals("photo")){photoMode=!photoMode;toast(photoMode?"Photo mode — tap shutter":"Photo mode off");}
    else if(a.equals("shutter")){capturePhoto=true;}
    else if(a.equals("horn")){playSfx("engine");beep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD);}
    else if(a.equals("jump")){if(!driving&&vehicle==0&&playerY==0){velY=4.6;playSfx("jump");}}
    else if(a.equals("repair")){if(damage==0)toast("Car is undamaged");else{int cost=damage*6;if(money>=cost){money-=cost;damage=0;toast("Repaired for "+cost+" credits");save();}else toast("Repair needs "+cost+" credits");}}
    else if(a.equals("run_toggle")){running=!running;toast(running?"Running":"Walking");}
    else if(a.equals("enter_car"))toggleVehicle();
    else if(a.equals("interact"))interact();
    else if(a.equals("mission_abandon")){activeMission=null;toast("Mission abandoned");}
    else if(a.startsWith("chapter_"))startChapter(Integer.parseInt(a.substring(8)));
    else if(a.startsWith("mission_"))startMission(Integer.parseInt(a.substring(8)));
    else if(a.equals("missions_next"))missionScroll+=8;
    else if(a.equals("phone_next"))phoneScroll+=12;
    else if(a.equals("phone_prev"))phoneScroll=Math.max(0,phoneScroll-12);
    else if(a.equals("act_next"))actScroll+=12;
    else if(a.equals("act_prev"))actScroll=Math.max(0,actScroll-12);
    else if(a.equals("missions_prev"))missionScroll=Math.max(0,missionScroll-8);
    else if(a.startsWith("car_"))buyOrSelectCar(Integer.parseInt(a.substring(4)));
    else if(a.equals("paint")){paint=(paint+1)%8;toast("Paint changed");save();}
    else if(a.equals("tune")){if(tune>=5)toast("Fully tuned");else if(money>=1500){money-=1500;tune++;toast("Tuned! Top speed +8 km/h");save();}else toast("Need 1,500 credits to tune");}
    else if(a.startsWith("travel_"))fastTravel(Integer.parseInt(a.substring(7)));
    else if(a.equals("coffee_black"))finishDialog("Coffee brewed","Black blend coffee, brewed by you at the cafe counter. +20 XP",20,0);
    else if(a.equals("coffee_milk"))finishDialog("Coffee brewed","Blend coffee with milk and thick toast. +30 XP",30,50);
    else if(a.equals("coffee_soda"))finishDialog("Lemon soda","Ice-cold lemon soda on the terrace. +15 XP",15,0);
    else if(a.equals("postcard_send"))finishDialog("Postcard sent","Your postcard is on its way across the country. +40 XP",40,100);
    else if(a.equals("postcard_buy"))finishDialog("Postcards bought","A set of scenic postcards added to your bag. +10 XP",10,0);
    else if(a.equals("reset_save")){dialogTitle="Reset save?";dialogBody="Money, XP, missions, chapters and cars will be reset.";
      dialogBtns=Arrays.asList(new String[]{"Yes, reset","reset_yes"},new String[]{"Cancel","dialog_close"});prevScreen=S_SETTINGS;screen=S_DIALOG;}
    else if(a.equals("reset_yes")){prefs.edit().clear().apply();money=2500;xp=0;done.clear();owned.clear();owned.add(0);
      chapter[0]=chapter[1]=0;carIdx=0;tune=0;activeMission=null;screen=S_TITLE;toast("Save reset");}
    else if(a.equals("phone"))screen=S_PHONE;
    else if(a.equals("season")){season=(season+1)%4;weather=season==3?2:weather==2?0:weather;
      toast("Season: "+new String[]{"Spring (cherry)","Summer","Autumn (maple)","Winter (snow)"}[season]);}
    else if(a.equals("enter_building"))enterNearestBuilding();
    else if(a.equals("exit_interior")){inside=false;px=entryX;pz=entryZ;inFloor=0;toast("Back outside");}
    else if(a.equals("floor_up")){if(inFloor<inFloors-1){inFloor++;toast("Floor "+(inFloor+1)+" / "+inFloors);}else toast("Top floor");}
    else if(a.equals("floor_down")){if(inFloor>0){inFloor--;toast("Floor "+(inFloor+1));}else toast("Ground floor");}
    else if(a.equals("loot")){int g=80+(int)(Math.abs(inSeed)%240);money+=g;xp+=15;toast("Found "+g+" credits +15 XP");save();}
    else if(a.equals("talk_npc")){dialogTitle="Resident";dialogBody="\"Welcome to "+interiorType+". The "+(mode==0?"cherry trees":"lanterns")+" look best at dusk. Try the cafe, and mind the police if you speed!\"";
      dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Thanks","dialog_close"});prevScreen=S_GAME;screen=S_DIALOG;xp+=5;save();}
    else if(a.equals("buy_property")){int key=(int)(inSeed%100000);
      if(properties.contains(key))toast("You own this property");
      else if(money>=8000){money-=8000;properties.add(key);toast("Property bought! Rent +200 cr/day");save();}
      else toast("Property costs 8,000 credits");}
    else if(a.equals("shop_buy")){if(money>=300){money-=300;xp+=25;toast("Bought! +25 XP");save();}else toast("Need 300 credits");}
    else if(a.equals("bank_deposit")){if(money>=1000){money-=1000;bank+=1000;toast("Deposited 1,000 — bank: "+bank);save();}else toast("Need 1,000 credits");}
    else if(a.equals("bank_withdraw")){if(bank>=1000){bank-=1000;money+=1000;toast("Withdrew 1,000");save();}else toast("Bank balance too low");}
    else if(a.equals("day_job")){screen=S_MISSIONS;toast("Pick a job — delivery/taxi/photo pay best");}
    else if(a.equals("airport_taxi")){goAirport();}
    else if(a.equals("fly_country")){flyToOtherCountry();}
    else if(a.equals("climb")){playerY=Math.min(30,playerY+3);toast("Climbing… height "+(int)playerY+" m");}
    else if(a.equals("dive_toggle")){if(waterDepth>=1.1){diving=!diving;
        toast(diving?"🤿 Diving — watch your breath":"🏊 Back at the surface");playSfx("splash");}
      else toast("Swim into deeper water first, then Dive");}
    else if(a.equals("surface")){diving=false;toast("🏊 Surface");}
    else if(a.equals("climb_out"))climbOut();
    else if(a.equals("drone"))toggleDrone();
    else if(a.equals("drone_follow")){droneFollow=!droneFollow;toast(droneFollow?"Drone: follow-car tracking":"Drone: free fly");}
    else if(a.equals("drone_up"))droneAlt=Math.min(220,droneAlt+12);
    else if(a.equals("drone_down"))droneAlt=Math.max(4,droneAlt-12);
    else if(a.equals("drone_photo"))capturePhoto=true;
    else if(a.equals("drone_video")){droneVideo=10;toast("Drone recording — capturing clip frames to gallery");}
    else if(a.equals("drone_return")){drone=false;toast("Drone returned to car");}
    else if(a.equals("pay_fine")){int fine=wanted*500;if(money>=fine){money-=fine;wanted=0;policeActive=false;toast("Fine paid "+fine);save();}else toast("Fine is "+fine+" credits");}
    else if(a.equals("switch_lead")){lead=1-lead;double tx=px,tz=pz;px=partnerX;pz=partnerZ;partnerX=tx;partnerZ=tz;
      toast("Now playing "+(lead==0?"Ren":"Mio")+" — partner follows you");save();}
    else if(a.equals("partner_call")){partnerCall=!partnerCall;relationship=Math.min(10,relationship+(partnerCall?1:0));
      toast(partnerCall?"Calling partner… \"On my way!\" ❤ Lv "+relationship:"Call ended");save();}
    else if(a.equals("partner_text")){dialogTitle="Messages — "+(lead==0?"Mio":"Ren");
      dialogBody="\"Meet at the cafe after the mission?\"\n\"Bring the car, I'll bring postcards.\"\nRelationship Lv "+relationship+"/10";
      dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Reply ❤","dialog_close"});
      dialogBtns.add(new String[]{"Hold hands","hold_hands"});prevScreen=S_GAME;screen=S_DIALOG;}
    else if(a.equals("hold_hands")){holdHands=!holdHands;relationship=Math.min(10,relationship+1);
      screen=S_GAME;toast(holdHands?"Holding hands ❤":"Let go");save();}
    else if(a.equals("activities"))screen=S_ACT;
    else if(a.equals("weapon_wheel"))screen=S_WEAPON;
    else if(a.startsWith("weapon_")){weapon=a.substring(7);longGun=weapon.contains("Rifle");
      ammo=weapon.equals("Fists")?0:60;screen=S_GAME;toast("Equipped: "+weapon+(longGun?" (visible on back)":""));}
    else if(a.equals("fire"))fireWeapon();
    else if(a.equals("cover")){cover=!cover;toast(cover?"In cover":"Out of cover");}
    else if(a.equals("slowmo")){slowMo=!slowMo;toast(slowMo?"Focus slow-mo ON":"Slow-mo OFF");}
    else if(a.equals("aim")){aiming=!aiming;toast(aiming?"Free aim":"Aim off");}
    else if(a.equals("trunk")){dialogTitle="Trunk / Locker";dialogBody="Stored: "+(longGun?"Long rifle":"—")+"\nAmmo: "+ammo+"\nTap Store/Take to swap.";
      dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Store/Take rifle","trunk_swap"});
      dialogBtns.add(new String[]{"Close","dialog_close"});prevScreen=S_GAME;screen=S_DIALOG;}
    else if(a.equals("trunk_swap")){longGun=!longGun;weapon=longGun?"Rifle":"Fists";screen=S_GAME;toast(longGun?"Rifle taken":"Rifle stored in trunk");}
    else if(a.equals("refuel")){int cost=(int)((100-fuel)*4);if(money>=cost){money-=cost;fuel=100;toast("Refuelled for "+cost);save();}else toast("Fuel needs "+cost);}
    else if(a.equals("steal_car"))stealCar();
    else if(a.equals("fence_car")){int val=900+(int)(engineHealth*14);money+=val;karma-=3;wanted=Math.min(6,wanted+2);wantedTimer=70;
      toast("Fenced car +"+val+" cr ★"+wanted+" karma "+karma);save();}
    else if(a.equals("car_delivery")){carX=px+6;carZ=pz+6;if(money>=250)money-=250;toast("Your car delivered here (-250 cr)");save();}
    else if(a.equals("value_scan"))toast("Scanner: nearest car value ~"+(1200+(int)(engineHealth*18))+" cr, tracker: "+(wanted>2?"ACTIVE":"none"));
    else if(a.equals("robbery"))robbery();
    else if(a.equals("disguise")){outfit=(outfit+1)%6;if(wanted>0&&dist(policeX,policeZ,px,pz)>260){wanted=Math.max(0,wanted-2);
      toast("New outfit — police lost your description ★"+wanted);}else toast("Outfit changed");}
    else if(a.equals("radio")){radio=(radio+1)%6;toast("Radio: "+new String[]{"Sakura FM","Jade Wave","Neon Night","Folk Roads","Talk & Podcasts","Off"}[radio]);
      if(music!=null){if(radio==5)music.pause();else if(musicOn){music.setPlaybackParams(music.getPlaybackParams().setSpeed(0.9f+radio*0.07f));music.start();}}}
    else if(a.equals("fp_drive")){thirdPerson=false;toast("First-person driving (eye in car)");}
    else if(a.equals("pet_dog")){petDog=!petDog;toast(petDog?"Your dog follows you 🐕":"Dog waits at home");}
    else if(a.equals("sleep")){gameDay++;int tx=GameLogic.incomeTax(money,bank,properties.size(),owned.size());if(tx>0){taxDue+=tx;toast("Tax notice: +"+tx+" cr due (Phone -> Tax Office)");}energy=100;hunger=Math.max(10,hunger-15);timeOfDay=7.5;toast("Slept — energy full, morning");}
    else if(a.equals("eat")){if(money>=120){money-=120;hunger=Math.min(100,hunger+35);toast("Ate a full meal");save();}else toast("Meal 120 cr");}
    else if(a.equals("animal_log")){dialogTitle="Animal Log";dialogBody="Species spotted: "+speciesSeen.size()+" / 172 across Japan + China.\nExplore snow, bamboo, desert, karst, coast and plateau to find more.";
      dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Close","dialog_close"});prevScreen=S_PHONE;screen=S_DIALOG;}
    else if(a.equals("social")){dialogTitle="Social Feed";dialogBody="• @mio.cafe: Cherry festival this weekend!\n• @bund.racer: Midnight run, who's in?\n• @panda.keeper: Bao ate 14kg bamboo today.";
      dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Like ❤","dialog_close"});prevScreen=S_PHONE;screen=S_DIALOG;}
    else if(a.equals("news")){dialogTitle="News";dialogBody="Typhoon watch on the coast. Great Wall lantern festival opens. Neon wards traffic jam cleared. Your story: Chapter "+(chapter[mode]+1)+" in progress.";
      dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Close","dialog_close"});prevScreen=S_PHONE;screen=S_DIALOG;}
    else if(a.equals("ride_hail")){if(money>=300){money-=300;WorldData.Region r=nearestRegion();px=r.x;pz=r.z+80;screen=S_GAME;toast("Ride arrived — "+r.name);save();}else toast("Ride 300 cr");}
    else if(a.equals("real_estate")){dialogTitle="Real Estate";dialogBody="Properties owned: "+properties.size()+"\nEnter any house/building and tap Buy 8k. Rent +200 cr per in-game day each.";
      dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Close","dialog_close"});prevScreen=S_PHONE;screen=S_DIALOG;}
    else if(a.startsWith("act_"))startActivity(a.substring(4));
    else if(a.equals("rec_settings"))screen=S_REC;
    else if(a.equals("rec_res")){recRes=recRes==720?1080:recRes==1080?1440:recRes==1440?2160:720;toast("Recording target: "+recRes+"p (clamped to real encoder support)");}
    else if(a.equals("rec_fps")){recFps=recFps==30?60:recFps==60?120:30;toast("Recording target: "+recFps+" fps (clamped honestly)");}
    else if(a.equals("rec_start"))startRecording();
    else if(a.equals("rec_stop"))stopRecording();
    else if(a.equals("rec_share"))shareLastVideo();
    else if(a.equals("multiplayer")){screen=S_NET;refreshIp();}
    else if(a.equals("net_host"))hostServer();
    else if(a.equals("net_join_lan"))joinLan();
    else if(a.equals("net_join_code"))joinByCode();
    else if(a.equals("net_leave"))leaveNet();
    else if(a.equals("net_chat")){dialogTitle="Chat";dialogBody=lastChat.isEmpty()?"No messages yet":lastChat;
      dialogBtns=new ArrayList<>();
      dialogBtns.add(new String[]{"👋 Hello!","chat_hello"});dialogBtns.add(new String[]{"🏁 Race?","chat_race"});
      dialogBtns.add(new String[]{"📍 Follow me","chat_follow"});dialogBtns.add(new String[]{"Close","dialog_close"});
      prevScreen=S_GAME;screen=S_DIALOG;}
    else if(a.startsWith("chat_")){String m=a.equals("chat_hello")?"👋 Hello!":a.equals("chat_race")?"🏁 Race to the marker?":"📍 Follow me!";
      sendNet("C|"+myName()+"|"+m);lastChat=myName()+": "+m;screen=S_GAME;toast("Sent: "+m);}
    else if(a.equals("net_voice")){voiceChat=!voiceChat;
      if(voiceChat&&Build.VERSION.SDK_INT>=23)try{requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},9);}catch(Exception ignored){}
      toast(voiceChat?"🎙 Voice chat ON (LAN, simplified)":"Voice chat OFF");}
    else if(a.equals("net_kick")){sendNet("KICK|all");peers.clear();toast("Kicked all guests (host control)");}
    else if(a.equals("net_weather")){action("weather");sendNet("W|"+weather+"|"+timeOfDay);}
    else if(a.equals("net_mission")){sendNet("M|start");toast("Shared mission started for everyone");}

    else if(a.equals("passport"))passportDialog();
    else if(a.equals("pp_apply")){passportState=1;save();passportDialog();toast("Application filed - verification started");}
    else if(a.equals("pp_fee")){if(money>=500){money-=500;passportState=2;save();passportDialog();toast("Photo taken, fee paid - approved!");}else toast("Fee is 500 credits");}
    else if(a.equals("pp_collect")){passportState=3;passportExpiry=gameDay+60;xp+=50;save();passportDialog();toast("Passport collected! Valid 60 days");}
    else if(a.equals("pp_renew")){if(money>=400){money-=400;passportExpiry=gameDay+60;save();passportDialog();toast("Passport renewed");}else toast("Renewal 400 credits");}
    else if(a.equals("pp_visa_jp")){if(money>=300){money-=300;visaJP=1;save();passportDialog();toast("Japan visa stamped");}else toast("Visa 300 credits");}
    else if(a.equals("pp_visa_cn")){if(money>=300){money-=300;visaCN=1;save();passportDialog();toast("China visa stamped");}else toast("Visa 300 credits");}
    else if(a.equals("pp_partner")){if(money>=500){money-=500;partnerPassport=true;save();passportDialog();toast("Partner passport issued - travel together");}else toast("Partner passport 500 credits");}
    else if(a.equals("pp_lawyer")){if(money>=2000){money-=2000;caseOpen=false;banUntil=0;save();passportDialog();toast("Lawyer cleared your case!");}else toast("Lawyer fee 2,000 credits");}
    else if(a.equals("pp_court")){if(karma>=0){caseOpen=false;banUntil=0;save();passportDialog();toast("Court dismissed the case (good karma)");}
      else{banUntil=gameDay+3;save();passportDialog();toast("Court: travel ban 3 days (karma "+karma+")");}}
    else if(a.equals("tax_office")){dialogTitle="Tax Office";
      dialogBody="Income/property/vehicle tax due: "+taxDue+" cr\nUnpaid fines: "+finesDue+" cr\nUnpaid tax/fines = immigration refusal + penalties. Pay here or at the bank.";
      dialogBtns=new ArrayList<>();
      dialogBtns.add(new String[]{"Pay tax ("+taxDue+")","tax_pay"});
      dialogBtns.add(new String[]{"Pay fines ("+finesDue+")","fines_pay"});
      dialogBtns.add(new String[]{"Close","dialog_close"});prevScreen=S_GAME;screen=S_DIALOG;}
    else if(a.equals("tax_pay")){if(taxDue==0)toast("No tax due");else if(money>=taxDue){money-=taxDue;taxDue=0;save();toast("Tax paid - clear to travel");screen=S_GAME;}else toast("Need "+taxDue+" credits");}
    else if(a.equals("fines_pay")){if(finesDue==0)toast("No fines due");else if(money>=finesDue){money-=finesDue;finesDue=0;save();toast("Fines paid");screen=S_GAME;}else toast("Need "+finesDue+" credits");}
    else if(a.equals("ferry"))ferryDialog();
    else if(a.startsWith("ferry_route_"))boardRoute(Integer.parseInt(a.substring(12)));
    else if(a.equals("voy_deck")){screen=S_GAME;toast("On deck - sea wind, seabirds, "+GameLogic.voyageStage(voyageP));}
    else if(a.equals("voy_cabin")){energy=100;hunger=Math.max(10,hunger-10);screen=S_GAME;toast("Rested in cabin - energy full (save kept during voyage)");save();}
    else if(a.equals("voy_fish")){if(voyageRoute<0)toast("Board a ship first");else{int g=150+(int)(Math.random()*500);money+=g;screen=S_GAME;toast("Deck fishing +"+g+" cr");save();}}
    else if(a.equals("secrets")){dialogTitle="Secrets";
      StringBuilder sb=new StringBuilder("Secret places found: "+secretsFound.size()+" / "+GameLogic.SECRETS.length+
        "\nSecret missions done: "+secretDone.size()+"  Collectibles: "+collectibles+"\n\nClues:\n");
      for(GameLogic.Secret sc:GameLogic.SECRETS)sb.append(secretsFound.contains(sc.id)?"FOUND "+sc.name+" - "+sc.mission:"? "+sc.clue).append("\n");
      dialogBody=sb.toString();dialogBtns=new ArrayList<>();
      for(GameLogic.Secret sc:GameLogic.SECRETS)if(secretsFound.contains(sc.id)&&!secretDone.contains(sc.id))
        dialogBtns.add(new String[]{sc.mission,"secret_mission_"+sc.id});
      dialogBtns.add(new String[]{"Close","dialog_close"});prevScreen=S_GAME;screen=S_DIALOG;}
    else if(a.startsWith("secret_mission_")){int id=Integer.parseInt(a.substring(15));
      GameLogic.Secret sc=GameLogic.SECRETS[id];
      if(sc.mode!=mode)toast("That secret is in "+(sc.mode==0?"Japan":"China")+" - travel there first");
      else{secretDone.add(id);money+=sc.reward;xp+=200;collectibles++;save();screen=S_GAME;
        toast(sc.mission+" complete! +"+sc.reward+" cr +200 XP, collectible "+collectibles);}}
    overlay.invalidate();}

  int immigrationFor(int destMode){return GameLogic.immigrationCheck(passportState==3,passportExpiry,gameDay,
    destMode==0?visaJP>0:visaCN>0,caseOpen,taxDue,finesDue,banUntil,wanted,contraband);}
  void immigrationRefused(int code){dialogTitle="Immigration - REFUSED";
    dialogBody=GameLogic.immigrationReason(code)+"\n\nOfficer: Fix this first, then come back.";
    dialogBtns=new ArrayList<>();
    dialogBtns.add(new String[]{"Passport Office","passport"});
    dialogBtns.add(new String[]{"Tax Office","tax_office"});
    dialogBtns.add(new String[]{"Leave","dialog_close"});
    prevScreen=S_GAME;screen=S_DIALOG;beep(ToneGenerator.TONE_PROP_NACK);}
  void passportDialog(){dialogTitle="Passport Office";
    String st=passportState==0?"No passport yet":passportState==1?"Application filed - photo + fee next":
      passportState==2?"Approved - ready to collect":"Issued No. "+GameLogic.passportNumber(xp+money)+
      "  Expires day "+passportExpiry+(passportExpiry<gameDay?" (EXPIRED)":"");
    dialogBody=st+"\nOwner: "+myName()+"  Partner passport: "+(partnerPassport?"YES":"NO")+
      "\nVisa Japan: "+(visaJP>0?"YES":"NO")+"  Visa China: "+(visaCN>0?"YES":"NO")+"  Entry stamps: "+stamps+
      "\nCase open: "+(caseOpen?"YES - travel refused":"no")+"  Tax due: "+taxDue+"  Fines: "+finesDue+
      "\nTravel ban until day: "+(banUntil>=gameDay?banUntil:"none")+"  Today: day "+gameDay;
    dialogBtns=new ArrayList<>();
    if(passportState==0)dialogBtns.add(new String[]{"Apply (form)","pp_apply"});
    if(passportState==1)dialogBtns.add(new String[]{"Photo + pay fee 500","pp_fee"});
    if(passportState==2)dialogBtns.add(new String[]{"Collect passport","pp_collect"});
    if(passportState==3){dialogBtns.add(new String[]{"Renew (400 cr)","pp_renew"});
      dialogBtns.add(new String[]{"Visa Japan (300)","pp_visa_jp"});
      dialogBtns.add(new String[]{"Visa China (300)","pp_visa_cn"});
      if(!partnerPassport)dialogBtns.add(new String[]{"Partner passport (500)","pp_partner"});}
    if(caseOpen){dialogBtns.add(new String[]{"Lawyer - clear case (2000)","pp_lawyer"});
      dialogBtns.add(new String[]{"Court hearing","pp_court"});}
    dialogBtns.add(new String[]{"Close","dialog_close"});
    prevScreen=S_GAME;screen=S_DIALOG;}
  void ferryDialog(){dialogTitle="Ferry / Sea Travel - Japan <-> China";
    dialogBody="The two countries are joined by SEA (~800 km), never side by side.\n"+
      "Compressed voyage time, honest label. Ticket -> customs/immigration -> board -> cabin/deck -> island stop -> arrival stamp.\n"+
      (voyageRoute>=0?"ON VOYAGE: "+GameLogic.ROUTES[voyageRoute].name+"  "+(int)(voyageP*100)+"% - "+GameLogic.voyageStage(voyageP):"Pick a route:");
    dialogBtns=new ArrayList<>();
    for(int i=0;i<GameLogic.ROUTES.length;i++){GameLogic.Route rt=GameLogic.ROUTES[i];
      dialogBtns.add(new String[]{rt.name+" "+rt.km+"km "+rt.fare+"cr","ferry_route_"+i});}
    if(voyageRoute>=0){dialogBtns.add(new String[]{"Walk the deck","voy_deck"});
      dialogBtns.add(new String[]{"Cabin rest","voy_cabin"});
      dialogBtns.add(new String[]{"Fish from deck","voy_fish"});}
    dialogBtns.add(new String[]{"Close","dialog_close"});
    prevScreen=S_GAME;screen=S_DIALOG;}
  void boardRoute(int i){GameLogic.Route rt=GameLogic.ROUTES[i];
    int dest=rt.destMode>=0?rt.destMode:1-mode;
    if(dest==mode){toast("That route departs from the other country");return;}
    if(money<rt.fare){toast("Ticket needs "+rt.fare+" credits");return;}
    int code=immigrationFor(dest);
    if(code!=GameLogic.IMM_OK){immigrationRefused(code);return;}
    money-=rt.fare;ticketRoute=i;voyageRoute=i;voyageP=0;voyageIsland=false;vehicle=8;driving=false;inside=false;
    screen=S_GAME;save();sendNet("C|"+myName()+"|Boarding "+rt.ship+" - join me on deck!");
    toast("Boarded "+rt.ship+" - "+rt.from+" -> "+rt.to+" ("+rt.km+" km sea)");}
  void arriveVoyage(){GameLogic.Route rt=GameLogic.ROUTES[voyageRoute];
    int dest=rt.destMode>=0?rt.destMode:1-mode;mode=dest;stamps++;
    WorldData.Region r=WorldData.regions(mode).get(rt.destRegion>=0?rt.destRegion:3);
    px=r.x+160;pz=r.z+120;carX=px+20;carZ=pz+20;vehicle=0;voyageRoute=-1;voyageP=0;
    unlocked.add(mode*100+WorldData.regions(mode).indexOf(r));xp+=120;save();
    dialogTitle="Arrival - "+rt.to;
    dialogBody="Customs cleared. Entry stamp #"+stamps+" in your passport.\nWelcome to "+(mode==0?"Japan":"China")+"! +120 XP";
    dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Explore!","dialog_close"});
    prevScreen=S_GAME;screen=S_DIALOG;}
  void finishDialog(String t,String body,int gainXp,int gainMoney){xp+=gainXp;money+=gainMoney;save();
    dialogTitle=t;dialogBody=body;dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Nice","dialog_close"});screen=S_DIALOG;}
  void toggleVehicle(){if(vehicle!=0){int was=vehicle;vehicle=0;trainRegion=null;alt=0;
      if(was==7){toast("🎡 Stepped off the Ferris wheel");return;}
      if(was==2||was==6){wetTimer=25;toast("🏊 Into the water — swim, dive, or climb back aboard");playSfx("splash");}
      else toast("You stepped off");return;}
    if(driving){driving=false;px=carX+2.2;pz=carZ;speed=0;toast("Parked. Car is 4.6 m long — real size");}
    else if(dist(px,pz,carX,carZ)<6){driving=true;px=carX;pz=carZ;toast(GameLogic.CARS[carIdx].name+" — top "+(int)(GameLogic.CARS[carIdx].topKmh+tune*8)+" km/h");}
    else toast("Your car is "+WorldData.fmtDist(dist(px,pz,carX,carZ))+" away — follow the blue marker");}
  void interact(){WorldData.Region r=nearestRegion();
    if(inside){toast("Use Exit / Floors / Loot / Talk buttons inside");return;}
    String poi=nearestPoi(r);
    if(poi!=null){enterInterior(poi,r);return;}
    if(isAirportRegion(r)&&dist(px,pz,r.x+760,r.z-620)<26){vehicle=4;driving=false;alt=0;flightSpeed=0;
      px=r.x+760;pz=r.z-620;toast("In the aircraft — GAS to take off, joystick pitches/turns");return;}
    if(isAirportRegion(r)&&dist(px,pz,r.x+820,r.z-560)<22){vehicle=5;driving=false;alt=0;flightSpeed=0;
      px=r.x+820;pz=r.z-560;toast("In the helicopter — GAS climbs, joystick moves");return;}
    if(dist(px,pz,bikeX,bikeZ)<5&&!driving){onBike=!onBike;toast(onBike?"On bicycle/motorcycle — joystick rides":"Parked the bike");return;}
    double dCafe=dist(px,pz,r.x-60,r.z+40),dPost=dist(px,pz,r.x+55,r.z+40),
           dGar=dist(px,pz,r.x,r.z+150),dTrain=dist(px,pz,r.x-140,r.z),dBoat=dist(px,pz,r.x+160,r.z+120);
    prevScreen=S_GAME;
    if(dCafe<25){dialogTitle="Cafe — "+r.name;dialogBody="The owner smiles. \"Brew your own, like a local.\" Menu: Blend coffee / with milk + toast / lemon soda.";
      dialogBtns=Arrays.asList(new String[]{"Brew black coffee","coffee_black"},new String[]{"Coffee with milk + toast","coffee_milk"},
        new String[]{"Lemon soda","coffee_soda"},new String[]{"Leave","dialog_close"});screen=S_DIALOG;}
    else if(dPost<25){dialogTitle="Post Office — "+r.name;dialogBody="Postcards, stamps and a wall of little mailboxes. Send one home?";
      dialogBtns=Arrays.asList(new String[]{"Send a postcard","postcard_send"},new String[]{"Buy postcard set","postcard_buy"},new String[]{"Leave","dialog_close"});screen=S_DIALOG;}
    else if(dGar<30){screen=S_GARAGE;}
    else if(dTrain<30){vehicle=1;trainRegion=r;driving=false;toast("Riding the train — watch the country roll by");}
    else if(dBoat<42){vehicle=2;driving=false;diving=false;wetTimer=Math.max(wetTimer,18);
      toast(waterDepth>0.12?"🧗 Climbed from the water onto the boat":"On the harbour boat — steer with joystick");}
    else if(jetX!=0&&dist(px,pz,jetX,jetZ)<16){vehicle=6;driving=false;diving=false;
      px=jetX;pz=jetZ;toast("🏄 Jet ski — joystick to ride, stay in deep water");}
    else if(dist(px,pz,r.x+205,r.z+95)<30){vehicle=6;driving=false;diving=false;
      jetX=px=r.x+205;jetZ=pz=r.z+95;toast("🏄 Jet ski — joystick to ride, stay in deep water");}
    else if(!enterNearestBuilding())toast("Nothing here — walk to any house/building door and press Interact to enter");}
  boolean isAirportRegion(WorldData.Region r){return r.name.contains("Tokyo")||r.name.contains("Shanghai")
    ||r.name.contains("Beijing")||r.name.contains("Shiosaki");}
  String[][] poiDefs(){return new String[][]{{"Grand Mall","-190","30"},{"Car Showroom","190","30"},
    {"Bank","-190","-100"},{"Police Station","190","-100"},{"Hospital","-290","-30"},
    {"School","290","-30"},{"Hotel","-290","140"},{"Clothing Shop","290","140"},
    {"Food Street","-100","205"},{"Electronics Shop","100","205"}};}
  String nearestPoi(WorldData.Region r){for(String[] d:poiDefs()){
    double x=r.x+Double.parseDouble(d[1]),z=r.z+Double.parseDouble(d[2]);
    if(dist(px,pz,x,z)<30)return d[0];}return null;}
  void enterInterior(String type,WorldData.Region r){inside=true;interiorType=type;
    entryX=px;entryZ=pz;inX=px;inZ=pz;inFloor=0;
    inFloors=type.contains("Mall")?4:type.contains("Hotel")||type.contains("Hospital")?5:
      type.contains("Apartment")||type.contains("Office")?6:2;
    inSeed=(long)(px*31+pz*17+mode*101);
    toast("Entered: "+type+" — "+inFloors+" floors, explore!");}
  boolean enterNearestBuilding(){WorldData.Region r=nearestRegion();double gr=r.r*0.62;
    if(Math.abs(px-r.x)>gr+30||Math.abs(pz-r.z)>gr+30)return false;
    double gx=Math.round((px-(r.x-gr))/52.0)*52+(r.x-gr);
    double gz=Math.round((pz-(r.z-gr))/52.0)*52+(r.z-gr);
    if(dist(px,pz,gx,gz)>34)return false;
    double hsh=renderer.hash(gx*0.01+mode*7,gz*0.01);if(hsh<0.30)return false;
    String[] types={"House","Apartment","Office","Hotel","School","Hospital","Station Building","Family House","Studio Apartment","Office Tower"};
    enterInterior(types[(int)(hsh*10)%types.length]+" — "+r.name.split(" — ")[0]+" "+(int)(Math.abs(gx)%900+100),r);
    return true;}
  void goAirport(){for(WorldData.Region r:WorldData.regions(mode))if(isAirportRegion(r)){
    px=r.x+720;pz=r.z-560;carX=px-30;carZ=pz+20;driving=false;vehicle=0;inside=false;screen=S_GAME;
    unlocked.add(mode*100+WorldData.regions(mode).indexOf(r));save();
    toast("Airport — "+r.name+": plane & helicopter on the apron, Interact to board");return;}}
  void flyToOtherCountry(){if(vehicle!=4&&vehicle!=5){toast("Board a plane/helicopter at an airport first (Phone → Airport)");return;}
    if(alt<120){toast("Climb above 120 m first, then fly to "+(mode==0?"China":"Japan"));return;}
    int code=immigrationFor(1-mode);
    if(code!=GameLogic.IMM_OK){immigrationRefused(code);return;}
    stamps++;mode=1-mode;save();goAirport();vehicle=4;alt=260;flightSpeed=70;
    toast("✈ Welcome to "+(mode==0?"Japan":"China")+" — descend and land on the runway");}
  void toggleDrone(){drone=!drone;if(drone){droneX=px;droneZ=pz;droneAlt=28;droneYaw=pyaw;droneBattery=100;
      toast("Drone launched — joystick flies, follow-car "+(droneFollow?"ON":"OFF"));}
    else toast("Drone landed");}
  void fireWeapon(){if(weapon.equals("Fists")){toast("Melee swing!");beep(ToneGenerator.TONE_PROP_NACK);return;}
    if(ammo<=0){toast("No ammo — grab a dropped weapon (Interact near gang) or buy in shop");return;}
    ammo--;beep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD);
    toast("🎯 Hit target! Ammo "+ammo);xp+=4;save();}
  void stealCar(){double roll=Math.random();
    if(roll<0.45){toast("🔓 Lock picked — car is yours (tracker risk!)");karma-=2;wanted=Math.min(6,wanted+1);wantedTimer=50;}
    else if(roll<0.75){toast("🚨 Alarm! Police alerted");wanted=Math.min(6,wanted+2);wantedTimer=70;}
    else{toast("📡 Tracker pinged — police coming");wanted=Math.min(6,wanted+3);wantedTimer=90;}
    save();}
  void robbery(){if(!inside){toast("Enter a shop/bank/jewellery/pawn first, then Robbery (Phone)");screen=S_PHONE;return;}
    int loot=700+(int)(Math.random()*1800);money+=loot;karma-=5;caseOpen=true;finesDue+=800;wanted=Math.min(6,wanted+3);wantedTimer=100;
    toast("💰 Robbery +"+loot+" cr ★"+wanted+" — escape the search perimeter!");save();}
  static final String[] ACTS={"Basketball","Gym / Weights","Wrestling / MMA","Kayaking","Jet Ski","Scuba / Snorkel",
    "Surfing","Wakeboard","Parasail","Paddleboard","Base Jump / Parachute","Dirt Bike","Pool","Fishing","Hunting (photo)",
    "Street Race","Dancing / Club","Cinema","TV at Home","Salon / Tattoo","Classic Car Restoration","Gang Compound Raid"};
  void startActivity(String name){activity=name;WorldData.Region r=nearestRegion();
    actX=r.x+(Math.random()*500-250);actZ=r.z+(Math.random()*500-250);screen=S_GAME;
    if(name.contains("Gym")){fitness=Math.min(100,fitness+6);body=Math.min(100,body+3);}
    if(name.contains("Restoration")){restorePct=Math.min(100,restorePct+20);toast("Restoration "+restorePct+"%");}
    if(name.contains("Salon"))outfit=(outfit+1)%6;
    toast(name+" — go to the green marker");save();}
  // ---- recording (MediaProjection + hardware encoder, honest clamp) ----
  int[] encoderCaps(){int maxW=1920,maxH=1080,maxFps=60;
    try{for(android.media.MediaCodecInfo info:new android.media.MediaCodecList(
        android.media.MediaCodecList.REGULAR_CODECS).getCodecInfos()){
      if(!info.isEncoder())continue;
      for(String type:info.getSupportedTypes())if(type.equals("video/avc")){
        android.media.MediaCodecInfo.VideoCapabilities vc=
          info.getCapabilitiesForType(type).getVideoCapabilities();
        if(vc!=null){maxW=Math.max(maxW,vc.getSupportedWidths().getUpper());
          maxH=Math.max(maxH,vc.getSupportedHeights().getUpper());
          maxFps=Math.max(maxFps,vc.getSupportedFrameRates().getUpper());}}}}
    catch(Exception ignored){}
    return new int[]{maxW,maxH,maxFps};}
  void startRecording(){if(recording){toast("Already recording");return;}
    try{MediaProjectionManager mpm=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
      startActivityForResult(mpm.createScreenCaptureIntent(),991);
      toast("Allow screen capture to record gameplay video");
    }catch(Exception e){toast("Recording unavailable: "+e.getMessage());}}
  protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
    if(req!=991)return;
    if(res!=RESULT_OK||data==null){toast("Recording cancelled");return;}
    try{MediaProjectionManager mpm=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
      projection=mpm.getMediaProjection(res,data);
      int[] caps=encoderCaps();
      int wantH=recRes,wantW=recRes*16/9;
      int useH=Math.min(wantH,caps[1]),useW=Math.min(wantW,caps[0]);
      useW=useW/2*2;useH=useH/2*2;int useFps=Math.min(recFps,caps[2]);
      boolean clamped=useH<wantH||useFps<recFps;
      File dir=new File(getExternalFilesDir(null),"videos");dir.mkdirs();
      File out=new File(dir,"SakuraJade_"+System.currentTimeMillis()+"_"+useH+"p"+useFps+".mp4");
      lastVideoPath=out.getAbsolutePath();
      recorder=new MediaRecorder();
      recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
      recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
      recorder.setOutputFile(lastVideoPath);
      recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
      recorder.setVideoSize(useW,useH);recorder.setVideoFrameRate(useFps);
      recorder.setVideoEncodingBitRate(useH>=2160?45000000:useH>=1440?24000000:12000000);
      recorder.prepare();
      vDisplay=projection.createVirtualDisplay("SakuraJadeRec",useW,useH,320,
        DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,recorder.getSurface(),null,null);
      recorder.start();recording=true;quality=2; // max detail while recording
      toast("🔴 Recording "+useW+"x"+useH+" @"+useFps+"fps"+(clamped?" (device max — honest clamp, not fake 4K120)":""));
    }catch(Exception e){toast("Record failed: "+e.getMessage());recording=false;}}
  void stopRecording(){if(!recording){toast("Not recording");return;}
    try{recorder.stop();recorder.release();}catch(Exception ignored){}
    try{if(vDisplay!=null)vDisplay.release();if(projection!=null)projection.stop();}catch(Exception ignored){}
    recording=false;
    // publish to gallery
    try{ContentValues cv=new ContentValues();
      cv.put(MediaStore.Video.Media.DISPLAY_NAME,new File(lastVideoPath).getName());
      cv.put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");
      Uri uri=getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,cv);
      OutputStream os=getContentResolver().openOutputStream(uri);
      InputStream is=new FileInputStream(lastVideoPath);byte[] buf=new byte[65536];int n;
      while((n=is.read(buf))>0)os.write(buf,0,n);is.close();os.close();
      toast("🎬 Video saved to gallery: "+new File(lastVideoPath).getName());
    }catch(Exception e){toast("Saved file: "+lastVideoPath);}}
  void shareLastVideo(){if(lastVideoPath.isEmpty()){toast("Record a video first");return;}
    try{Intent i=new Intent(Intent.ACTION_SEND);i.setType("video/mp4");
      i.putExtra(Intent.EXTRA_STREAM,Uri.fromFile(new File(lastVideoPath)));
      startActivity(Intent.createChooser(i,"Share / download video"));
    }catch(Exception e){toast("Share failed — file at "+lastVideoPath);}}
  String myName(){return lead==0?"Ren":"Mio";}
  void refreshIp(){new Thread(()->{try{Enumeration<java.net.NetworkInterface> en=
      java.net.NetworkInterface.getNetworkInterfaces();
    while(en.hasMoreElements()){Enumeration<java.net.InetAddress> ad=en.nextElement().getInetAddresses();
      while(ad.hasMoreElements()){java.net.InetAddress a=ad.nextElement();
        if(!a.isLoopbackAddress()&&a instanceof java.net.Inet4Address){myIp=a.getHostAddress();
          roomCodeStr=GameLogic.roomCode(myIp);}}}
    }catch(Exception ignored){}runOnUiThread(()->overlay.invalidate());}).start();}
  void hostServer(){leaveNet();refreshIp();netHost=true;
    netThread=new Thread(()->{try{serverSock=new java.net.ServerSocket(47777);
      runOnUiThread(()->{netStatus="Hosting on "+myIp+":47777  Room "+roomCodeStr;toast("👥 Server hosted! Room code: "+roomCodeStr);overlay.invalidate();});
      // LAN discovery responder (UDP)
      new Thread(()->{try{java.net.DatagramSocket ds=new java.net.DatagramSocket(47778);
        byte[] buf=new byte[128];
        while(netHost){java.net.DatagramPacket pk=new java.net.DatagramPacket(buf,buf.length);
          ds.receive(pk);String msg=new String(pk.getData(),0,pk.getLength());
          if(msg.startsWith("SJDISCOVER")){byte[] rep=("SJHOST|"+myIp+"|"+roomCodeStr).getBytes();
            ds.send(new java.net.DatagramPacket(rep,rep.length,pk.getAddress(),pk.getPort()));}}
        }catch(Exception ignored){}}).start();
      while(netHost){java.net.Socket sock=serverSock.accept();
        java.io.PrintWriter out=new java.io.PrintWriter(sock.getOutputStream(),true);
        netWriters.add(out);handlePeer(sock,out);}
    }catch(Exception e){runOnUiThread(()->toast("Host failed: "+e.getMessage()));}});netThread.start();}
  void handlePeer(java.net.Socket sock,java.io.PrintWriter out){
    new Thread(()->{try{BufferedReader br=new BufferedReader(
        new InputStreamReader(sock.getInputStream()));String line;
      while((line=br.readLine())!=null){onNetLine(line);
        // relay to other guests
        synchronized(netWriters){for(java.io.PrintWriter w:netWriters)if(w!=out)w.println(line);}}
    }catch(Exception ignored){}netWriters.remove(out);}).start();}
  void joinLan(){new Thread(()->{try{java.net.DatagramSocket ds=new java.net.DatagramSocket();
      ds.setBroadcast(true);ds.setSoTimeout(3500);
      byte[] msg="SJDISCOVER".getBytes();
      ds.send(new java.net.DatagramPacket(msg,msg.length,
        java.net.InetAddress.getByName("255.255.255.255"),47778));
      byte[] buf=new byte[256];java.net.DatagramPacket pk=new java.net.DatagramPacket(buf,buf.length);
      ds.receive(pk);String rep=new String(pk.getData(),0,pk.getLength());
      String ip=rep.split("\\|")[1];runOnUiThread(()->connectTo(ip));
    }catch(Exception e){runOnUiThread(()->toast("No host found on this Wi-Fi — host must tap Host Server first"));}}).start();}
  void joinByCode(){dialogTitle="Join by Room Code / IP";
    dialogBody="Room code encodes the host phone IP on the same Wi-Fi.\nYour IP: "+myIp+"  Your code: "+roomCodeStr+
      "\n\nTap Join LAN to auto-find, or share codes and use direct IP on same network. Internet play needs port-forward/VPN (no paid server).";
    dialogBtns=new ArrayList<>();dialogBtns.add(new String[]{"Join LAN (auto)","net_join_lan"});
    dialogBtns.add(new String[]{"Close","dialog_close"});prevScreen=S_NET;screen=S_DIALOG;}
  void connectTo(String ip){new Thread(()->{try{
      java.net.Socket sock=new java.net.Socket(ip,47777);
      netOut=new java.io.PrintWriter(sock.getOutputStream(),true);netJoined=true;
      runOnUiThread(()->{netStatus="Joined "+ip;toast("👥 Joined friend's world!");screen=S_GAME;});
      BufferedReader br=new BufferedReader(new InputStreamReader(sock.getInputStream()));String line;
      while((line=br.readLine())!=null)onNetLine(line);
      netJoined=false;runOnUiThread(()->toast("Disconnected — tap Join to reconnect"));
    }catch(Exception e){runOnUiThread(()->toast("Join failed: "+e.getMessage()));}}).start();}
  void onNetLine(String line){try{
    if(line.startsWith("S|")){String[] parts=line.split("\\|");double[] st=GameLogic.parseNetLine(line);
      if(st!=null&&!parts[1].equals(myName())){peers.put(parts[1],st);peerNames.put(parts[1],parts[1]);}}
    else if(line.startsWith("C|")){String[] parts=line.split("\\|",3);
      lastChat=parts[1]+": "+parts[2];runOnUiThread(()->toast("💬 "+lastChat));}
    else if(line.startsWith("W|")){String[] parts=line.split("\\|");
      weather=Integer.parseInt(parts[1]);timeOfDay=Double.parseDouble(parts[2]);}
    else if(line.startsWith("M|"))runOnUiThread(()->toast("🏁 Host started a shared mission/race!"));
    else if(line.startsWith("KICK")){leaveNet();runOnUiThread(()->toast("Host removed you"));}
    }catch(Exception ignored){}}
  void sendNet(String line){new Thread(()->{try{
    if(netHost){synchronized(netWriters){for(java.io.PrintWriter w:netWriters)w.println(line);}}
    else if(netOut!=null)netOut.println(line);}catch(Exception ignored){}}).start();}
  void leaveNet(){netHost=false;netJoined=false;peers.clear();
    try{if(serverSock!=null)serverSock.close();}catch(Exception ignored){}
    netWriters.clear();netOut=null;netStatus="Offline";}
  void startChapter(int idx){List<WorldData.Chapter> chs=WorldData.chapters(mode);
    if(idx>chapter[mode]){toast("Finish Chapter "+(chapter[mode]+1)+" first");return;}
    WorldData.Chapter c=chs.get(idx);WorldData.Region r=WorldData.regions(mode).get(c.region);
    dialogTitle="🎬 CHAPTER "+(idx+1)+" — "+c.title;
    dialogBody=(mode==0?"🇯🇵 JAPAN":"🇨🇳 CHINA")+"  •  "+r.name+"\n\n"+c.who+":\n\n\""+c.line+"\"\n\nObjective: reach "+r.name+".";
    dialogBtns=Arrays.asList(new String[]{"Start chapter","dialog_close"},new String[]{"Later","back_title"});
    prevScreen=S_GAME;screen=S_DIALOG;
    activeMission=new WorldData.Mission(10000+mode*100+idx,mode,c.region,10,c.title,c.line,r.x,r.z,1200+idx*300,200+idx*40,0);
    missionTimer=0;RegionStartKeepCar(r);unlocked.add(mode*100+c.region);save();}
  void RegionStartKeepCar(WorldData.Region r){px=r.x;pz=r.z+260;carX=px+15;carZ=pz+10;driving=false;vehicle=0;}
  void startMission(int id){for(WorldData.Mission m:allMissions)if(m.id==id){
    if(m.mode!=mode){toast("That mission is in the other country — switch mode");return;}
    activeMission=m;missionTimer=m.timeSec;screen=S_GAME;
    toast(m.title+" — "+WorldData.fmtDist(dist(px,pz,m.tx,m.tz))+" to marker");return;}}
  void buyOrSelectCar(int i){GameLogic.Car c=GameLogic.CARS[i];
    if(owned.contains(i)){carIdx=i;toast(c.name+" selected");save();}
    else if(money>=c.price){money-=c.price;owned.add(i);carIdx=i;toast(c.name+" bought!");save();}
    else toast("Need "+c.price+" credits — finish missions");}
  void fastTravel(int ri){if(!unlocked.contains(mode*100+ri)){toast("Locked — visit this region first to unlock fast travel");return;}
    WorldData.Region r=WorldData.regions(mode).get(ri);RegionStart(r);driving=false;vehicle=0;screen=S_GAME;
    toast("Fast travel: "+r.name);}
  void completeMission(){WorldData.Mission m=activeMission;activeMission=null;
    money+=m.reward;xp+=m.xp;
    if(m.id>=10000){int idx=m.id%100;if(idx==chapter[m.mode]&&chapter[m.mode]<11)chapter[m.mode]++;
      toast("Chapter complete! +"+m.reward+" credits, +"+m.xp+" XP");achievement("🏆 Chapter Complete — "+m.title);}
    else{done.add(m.id);toast("Mission complete! +"+m.reward+" credits, +"+m.xp+" XP");
      if(done.size()%25==0)achievement("🏆 "+done.size()+" Missions Complete");}
    beep(ToneGenerator.TONE_PROP_ACK);save();}

  // ---------- water: depth everywhere (sea/river/lake/pond/pool/harbour) ----------
  /** returns depth in metres at x,z; sets waterName. Real-size: swim at >=1.1 m. */
  double waterDepthAt(double x,double z){
    double best=0;String name="";
    double seaS=pz0(z),seaE=px0(x);
    if(z>WorldData.worldH(mode)-500){best=Math.min(16,1+(z-(WorldData.worldH(mode)-500))/28.0);name="Sea";}
    if(x>WorldData.worldW(mode)-500){double d=Math.min(16,1+(x-(WorldData.worldW(mode)-500))/28.0);
      if(d>best){best=d;name="Sea";}}
    for(WorldData.Region r:WorldData.regions(mode)){
      if(Math.abs(x-r.x)>900||Math.abs(z-r.z)>900)continue;
      // river south of every region (current flows +x)
      if(Math.abs(z-(r.z+430))<34&&Math.abs(x-r.x)<850){double d=3.4-Math.abs(z-(r.z+430))/34.0*2.2;
        if(d>best){best=d;name="River";}}
      // lake NE, pond SW, harbour basin, pool by the hotels
      double dl=dist(x,z,r.x+430,r.z-90);
      if(dl<165){double d=5.5*(1-dl/165)+0.4;if(d>best){best=d;name="Lake";}}
      double dp=dist(x,z,r.x-270,r.z+300);
      if(dp<92){double d=2.7*(1-dp/92)+0.25;if(d>best){best=d;name="Pond";}}
      double dh=dist(x,z,r.x+160,r.z+120);
      if(dh<105){double d=3.6*(1-dh/105)+0.3;if(d>best){best=d;name="Harbour";}}
      if(Math.abs(x-(r.x+215))<19&&Math.abs(z-(r.z+215))<10.5){if(1.9>best){best=1.9;name="Pool";}}
    }
    waterName=name;return best;}
  double pz0(double z){return z;} double px0(double x){return x;}
  boolean nearBankOrBoat(){
    WorldData.Region r=nearestRegion();
    if(dist(px,pz,r.x+160,r.z+120)<42)return true; // boat/dock
    if(dist(px,pz,jetX,jetZ)<10&&jetX!=0)return true;
    return waterDepth<1.5;}
  void climbOut(){
    if(waterDepth<=0){toast("You are already on dry land");return;}
    WorldData.Region r=nearestRegion();
    if(dist(px,pz,r.x+160,r.z+120)<42){vehicle=2;diving=false;wetTimer=25;
      toast("🧗 Climbed onto the boat");playSfx("splash");return;}
    if(jetX!=0&&dist(px,pz,jetX,jetZ)<12){vehicle=6;diving=false;wetTimer=25;
      toast("🧗 Climbed onto the jet ski");playSfx("splash");return;}
    // search outward for dry bank in facing direction first
    for(double rad=6;rad<220;rad+=6)for(int k=0;k<16;k++){
      double a=pyaw+k*Math.PI/8*(k%2==0?1:-1);
      double nx=px+Math.sin(a)*rad,nz=pz+Math.cos(a)*rad;
      if(waterDepthAt(nx,nz)<=0.05){px=nx;pz=nz;diving=false;swimY=0;wetTimer=25;
        toast("🧗 Climbed out onto the bank — clothes dripping wet");playSfx("splash");return;}}
    toast("No bank in reach — swim toward shore, a dock or a boat");}
  // ---------- simulation ----------
  double trainT=0,boatYaw=0; WorldData.Region trainRegion=null; long lastTick=System.currentTimeMillis();
  void updateWater(double dt,long now){
    boolean inW=waterDepth>0.12&&vehicle==0&&!driving&&!inside;
    if(inW&&!wasInWater){playSfx("splash");toast(waterDepth>=1.1?
      "🏊 Swimming in the "+waterName.toLowerCase()+" — Dive button to go under":
      "🌊 Wading in the "+waterName.toLowerCase());}
    if(!inW&&wasInWater&&waterDepth<=0.12){wetTimer=25;diving=false;swimY=0;
      toast("💧 Out of the water — clothes dripping");}
    wasInWater=inW;
    if(wetTimer>0)wetTimer-=dt;
    if(!inW){breath=Math.min(100,breath+dt*30);return;}
    double t=now/1000.0;
    // currents + waves push the swimmer
    if(waterName.equals("River"))px+=0.95*dt;
    if(waterName.equals("Sea")){pz-=Math.max(0,Math.sin(t*0.7))*0.55*dt;px+=Math.sin(t*0.45)*0.3*dt;}
    if(weather==4){px+=Math.sin(t*2.2)*1.4*dt;pz+=Math.cos(t*1.9)*1.1*dt;} // typhoon surf
    if(waterDepth>=1.1){
      if(diving){
        double target=-Math.min(waterDepth-0.5,7.5);
        swimY+=(target-swimY)*Math.min(1,dt*0.9);
        breath-=dt*(100.0/45.0); // ~45 s of air
        if(breath<=25&&breath>0&&(int)now%4000<70)toast("⚠ Breath low — Surface!");
        if(breath<=0){breath=18;diving=false;energy=Math.max(5,energy-10);
          toast("😮 Out of breath — you surface gasping");}
        // sunken treasure in deep lake/sea
        if(!treasureFound&&waterDepth>4.2&&swimY<-3){treasureFound=true;money+=5000;xp+=250;
          toast("💎 Sunken treasure chest! +5,000 cr +250 XP");save();}
      }else{
        swimY+=((Math.sin(t*1.8)*0.14-0.22)-swimY)*Math.min(1,dt*3); // bobbing on waves
        breath=Math.min(100,breath+dt*34);}
    }else{diving=false;swimY=0;breath=Math.min(100,breath+dt*34);}
    if(speed>0.4&&(int)(now/650)!=(int)((now-dt*1000)/650))playSfx("splash"); // stroke splashes
  }
  void tick(){long now=System.currentTimeMillis();double dt=Math.min(0.05,(now-lastTick)/1000.0);lastTick=now;
    if(screen!=S_GAME)return;
    timeOfDay=(timeOfDay+dt/240.0)%24; // full day ~96 min real
    WorldData.Region r=nearestRegion();
    if(weather==0&&r.biome==3)weather=2; // snow regions
    trainT+=dt*22; // train 22 m/s = 79 km/h
    if(vehicle==1){ // ride train along line through region
      double span=2400,ph=(trainT% (span*2));double off=ph<span?-span/2+ph:span/2-(ph-span);
      WorldData.Region tr=trainRegion!=null?trainRegion:r;px=tr.x+off;pz=tr.z-140;pyaw=ph<span?Math.PI/2:-Math.PI/2;speed=22;}
    else if(vehicle==2){double sp=joyY*-8;boatYaw+=joyX*dt*0.7;
      px+=Math.sin(boatYaw)*sp*dt;pz+=Math.cos(boatYaw)*sp*dt;pyaw=boatYaw;speed=Math.abs(sp);}
    else if(driving){double th=gas?1:brake?-1:0;
      speed=GameLogic.driveSpeed(speed,th,dt,GameLogic.CARS[carIdx],tune);
      double steer=(steerL?-1:0)+(steerR?1:0)+joyX;
      carYaw+=steer*dt*Math.min(1,Math.abs(speed)/8)*1.15*GameLogic.CARS[carIdx].grip*(speed<0?-1:1);
      carX+=Math.sin(carYaw)*speed*dt;carZ+=Math.cos(carYaw)*speed*dt;px=carX;pz=carZ;pyaw=carYaw;}
    else{double mx=joyX,mz=joyY;double len=Math.hypot(mx,mz);
      waterDepth=inside?0:waterDepthAt(px,pz);
      double sp=GameLogic.waterSpeed(waterDepth,running,diving);
      if(len>0.12){double ang=pyaw+Math.atan2(mx,-mz);
        px+=Math.sin(ang)*sp*Math.min(1,len)*dt;pz+=Math.cos(ang)*sp*Math.min(1,len)*dt;speed=sp*Math.min(1,len);
        strokePhase+=dt*(waterDepth>=1.1?5.2:2.2);}
      else speed=0;
      updateWater(dt,now);}
    // gravity / jump (real 9.8 m/s^2)
    if(playerY>0||velY>0){playerY+=velY*dt;velY-=9.8*dt;if(playerY<=0){playerY=0;velY=0;}}
    if(vehicle!=0||driving){waterDepth=waterDepthAt(px,pz);}
    // building collision: push out of city blocks near region centre, damage at speed
    {WorldData.Region rr=nearestRegion();double gr=rr.r*0.62;
     if(Math.abs(px-rr.x)<gr&&Math.abs(pz-rr.z)<gr&&vehicle==0){
       double gx=Math.round((px-(rr.x-gr))/52.0)*52+(rr.x-gr);
       double gz=Math.round((pz-(rr.z-gr))/52.0)*52+(rr.z-gr);
       double hsh=renderer.hash(gx*0.01+mode*7,gz*0.01);
       boolean plaza=Math.abs(gx-rr.x)<70&&Math.abs(gz-(rr.z+70))<90;
       if(hsh>=0.30&&!plaza&&Math.abs(px-gx)<11&&Math.abs(pz-gz)<11){
         if(driving&&Math.abs(speed)>9){damage=Math.min(100,damage+(int)(Math.abs(speed)*0.7));
           wanted=Math.min(6,wanted+1);wantedTimer=60;toast("💥 Crash! Damage "+damage+"% ★"+wanted+" — repair in Garage");beep(ToneGenerator.TONE_PROP_NACK);save();}
         px=gx+(px>=gx?11.5:-11.5);if(driving){carX=px;speed*=0.25;}}}}
    // flight physics
    if(vehicle==4){flightSpeed=GameLogic.driveSpeed(flightSpeed,gas?1:brake?-1:0,dt,
        new GameLogic.Car("Plane",0,420,14,0.9,0),0);
      pyaw+=joyX*dt*0.55;double climb=flightSpeed>28?(-joyY*9+(gas?2.2:0)):0;
      alt=Math.max(0,alt+climb*dt);speed=flightSpeed;
      px+=Math.sin(pyaw)*flightSpeed*dt;pz+=Math.cos(pyaw)*flightSpeed*dt;
      if(alt==0&&flightSpeed<2&&brake){vehicle=0;toast("Landed and parked");}}
    else if(vehicle==5){pyaw+=joyX*dt*0.8;
      alt=Math.max(0,Math.min(600,alt+((gas?11:0)-(brake?9:0))*dt));
      double sp=-joyY*34;speed=Math.abs(sp);
      px+=Math.sin(pyaw)*sp*dt;pz+=Math.cos(pyaw)*sp*dt;
      if(alt==0&&brake&&Math.abs(sp)<2){vehicle=0;toast("Helicopter landed");}}
    else if(onBike&&!driving&&vehicle==0){double sp=-joyY*13;bikeYaw=pyaw;
      px+=Math.sin(pyaw)*sp*dt;pz+=Math.cos(pyaw)*sp*dt;bikeX=px;bikeZ=pz;speed=Math.abs(sp);}
    // jet ski: fast on water, beached on land
    if(vehicle==6){double sp=-joyY*21;jetYaw=pyaw+=joyX*dt*0.9;
      double nd=waterDepthAt(px+Math.sin(pyaw)*sp*dt,pz+Math.cos(pyaw)*sp*dt);
      if(nd>0.35){px+=Math.sin(pyaw)*sp*dt;pz+=Math.cos(pyaw)*sp*dt;speed=Math.abs(sp);}
      else{speed=0;if(Math.abs(sp)>1)toast("Jet ski beached — steer back to deep water");}
      jetX=px;jetZ=pz;wetTimer=Math.max(wetTimer,6);}
    // skydiving physics (terminal ~53 m/s, canopy ~5 m/s)
    if(skydiving){skyVel=Math.min(chute?5.2:53,skyVel+9.8*dt*(chute?0.25:1));
      skyY-=skyVel*dt;px+=Math.sin(pyaw)*(-joyY)*(chute?7:16)*dt;pz+=Math.cos(pyaw)*(-joyY)*(chute?7:16)*dt;
      speed=skyVel;
      if(skyY<=0){skydiving=false;alt=0;
        if(waterDepthAt(px,pz)>0.5){wetTimer=25;toast("🪂 Splashdown! Swim or climb out");playSfx("splash");}
        else toast(chute?"🪂 Landed safely":"💥 Hard landing! Open the parachute next time");
        if(!chute)energy=Math.max(5,energy-25);save();}}
    if(vehicle==7){ferrisT+=dt*0.14; // ferris cabin circle r=62 m
      WorldData.Region fr=nearestRegion();
      px=fr.x-420+Math.cos(ferrisT)*62;pz=fr.z-320;alt=62+Math.sin(ferrisT)*62;speed=8.7;}
    if(fishState==1&&now>=fishAt){fishState=2;fishAt=now+2600;toast("🎣 BITE! Tap Fishing again to reel in!");beep(ToneGenerator.TONE_PROP_ACK);}
    else if(fishState==2&&now>=fishAt){fishState=0;toast("🐟 It got away… cast again");}
    if(voyageRoute>=0){GameLogic.Route rt=GameLogic.ROUTES[voyageRoute];
      double oldP=voyageP;voyageP+=dt/(rt.minutes*60.0);
      if(voyageP>0.5&&!voyageIsland){voyageIsland=true;
        toast("Island stop waters - Okinawa/Jeju-style isles, dolphins alongside!");playSfx("boat");save();}
      if((int)(voyageP*10)!=(int)(oldP*10))
        toast(rt.name+"  "+(int)(voyageP*100)+"%  "+(int)GameLogic.voyageKm(rt,voyageP)+" / "+rt.km+" km  "+GameLogic.voyageStage(voyageP));
      if(voyageP>=1)arriveVoyage();}
    {WorldData.Region sr=nearestRegion();int sidx=WorldData.regions(mode).indexOf(sr);
     GameLogic.Secret sc=GameLogic.secretAt(mode,sidx,px,pz,sr);
     if(sc!=null&&!secretsFound.contains(sc.id)){secretsFound.add(sc.id);collectibles++;xp+=150;save();
       toast("SECRET PLACE FOUND: "+sc.name+" ("+sc.kind+") +150 XP - secret mission unlocked (Phone -> Secrets)");
       beep(ToneGenerator.TONE_PROP_ACK);}}
    // drone
    if(drone){droneBattery=Math.max(0,droneBattery-dt*0.55);
      if(droneFollow){double tx=px-Math.sin(pyaw)*26,tz=pz-Math.cos(pyaw)*26;
        droneX+=(tx-droneX)*Math.min(1,dt*1.6);droneZ+=(tz-droneZ)*Math.min(1,dt*1.6);droneYaw=pyaw;}
      else{droneYaw+=joyX*dt*1.4;droneX+=Math.sin(droneYaw)*(-joyY)*34*dt;
        droneZ+=Math.cos(droneYaw)*(-joyY)*34*dt;}
      if(droneBattery<=0){drone=false;toast("Drone battery empty — returned");}
      if(droneVideo>0&&((int)(now/700)!=(int)((now-dt*1000)/700))){capturePhoto=true;droneVideo--;}}
    // wanted / police
    if(driving&&Math.abs(speed)*3.6>115&&wanted<2){wanted=2;wantedTimer=45;toast("★ Police: speeding!");}
    if(wanted>0){wantedTimer-=dt;policeActive=true;
      double pd=dist(policeX,policeZ,px,pz);
      if(pd>900||policeX==0){policeX=px+180;policeZ=pz+180;}
      double pa=Math.atan2(px-policeX,pz-policeZ),ps=Math.min(38,Math.abs(speed)+7);
      policeX+=Math.sin(pa)*ps*dt;policeZ+=Math.cos(pa)*ps*dt;
      if(pd<9&&Math.abs(speed)<3){toast("Busted! Fine paid from wallet");
        money=Math.max(0,money-wanted*500);wanted=0;policeActive=false;save();}
      if(wantedTimer<=0){wanted=0;policeActive=false;toast("You lost the police");}}
    // partner + pet follow, fuel, activity, species, body
    {double pd=dist(partnerX,partnerZ,px,pz);double want=holdHands?1.1:4.5;
     if(pd>want){double pa=Math.atan2(px-partnerX,pz-partnerZ);
       double ps=Math.min(pd-want,Math.max(2,Math.abs(speed)))*dt*2.2;
       partnerX+=Math.sin(pa)*ps;partnerZ+=Math.cos(pa)*ps;}}
    if(driving){fuel=Math.max(0,fuel-Math.abs(speed)*dt*0.004);
      if(fuel<=0){speed*=0.98;if((int)now%5000<60)toast("⛽ Out of fuel — Phone → Refuel");}}
    if(!activity.isEmpty()&&dist(px,pz,actX,actZ)<24){money+=450;xp+=60;fitness=Math.min(100,fitness+3);
      energy=Math.max(5,energy-8);hunger=Math.max(5,hunger-6);
      toast("✓ "+activity+" complete +450 cr +60 XP");activity="";save();}
    {int sp=(nearestRegion().biome*24+(int)(now/45000)%24)%172;
     if(speciesSeen.add(sp)&&speciesSeen.size()%10==0){toast("🐾 Animal log: "+speciesSeen.size()+" / 172 species");save();}}
    if((netHost||netJoined)&&now-lastNetSend>180){lastNetSend=now;
      sendNet(GameLogic.netLine(myName(),mode,px,pz,pyaw,driving?9:vehicle,outfit));}
    ambientSounds();
    px=WorldData.clamp(px,30,WorldData.worldW(mode)-30);pz=WorldData.clamp(pz,30,WorldData.worldH(mode)-30);
    if(driving){carX=px;carZ=pz;}
    int ri=WorldData.regions(mode).indexOf(r);
    if(dist(px,pz,r.x,r.z)<r.r&&unlocked.add(mode*100+ri)){toast("Discovered: "+r.name+" (fast travel unlocked)");save();}
    if(activeMission!=null){if(missionTimer>0){missionTimer-=dt;
        if(missionTimer<=0){toast("Time up — mission failed, retry from Mission Log");activeMission=null;}}
      if(activeMission!=null&&dist(px,pz,activeMission.tx,activeMission.tz)<28)completeMission();}
  }

  // ================= Overlay UI (Canvas) =================
  class Btn{RectF r;String label,act;int col;Btn(float x,float y,float w,float h,String l,String a,int c){r=new RectF(x,y,x+w,y+h);label=l;act=a;col=c;}}
  class Overlay extends View{
    List<Btn> btns=new ArrayList<>(); Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    int joyId=-1,camId=-1; float joyCx,joyCy,lastCamX,lastCamY; Set<String> held=new HashSet<>();
    Overlay(Context c){super(c);setFocusable(true);}
    float W,H,u; // u = unit
    void txt(Canvas c,String s,float x,float y,float size,int col,Paint.Align al){p.setColor(col);p.setTextSize(size);p.setTextAlign(al);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));c.drawText(s,x,y,p);}
    void txtN(Canvas c,String s,float x,float y,float size,int col,Paint.Align al){p.setColor(col);p.setTextSize(size);p.setTextAlign(al);p.setTypeface(Typeface.SANS_SERIF);c.drawText(s,x,y,p);}
    void wrap(Canvas c,String s,float x,float y,float maxW,float size,int col){p.setTextSize(size);
      for(String para:s.split("\n")){String[] words=para.split(" ");String line="";
        for(String w:words){if(p.measureText(line+" "+w)>maxW){txtN(c,line,x,y,size,col,Paint.Align.LEFT);y+=size*1.35f;line=w;}
          else line=line.isEmpty()?w:line+" "+w;}
        txtN(c,line,x,y,size,col,Paint.Align.LEFT);y+=size*1.5f;}}
    void btn(Canvas c,float x,float y,float w,float h,String label,String act,int col){
      btns.add(new Btn(x,y,w,h,label,act,col));
      float r=Math.min(16,h*0.32f);
      p.setColor(0x66000000);c.drawRoundRect(x+2,y+4,x+w+2,y+h+4,r,r,p);
      Paint g=new Paint(Paint.ANTI_ALIAS_FLAG);
      int light=0xFF000000|(((col>>16)&255)*3/4+64)<<16|(((col>>8)&255)*3/4+64)<<8|((col&255)*3/4+64);
      g.setShader(new LinearGradient(x,y,x,y+h,light,col,Shader.TileMode.CLAMP));
      c.drawRoundRect(x,y,x+w,y+h,r,r,g);
      p.setColor(0x40FFFFFF);c.drawRoundRect(x+2,y+2,x+w-2,y+h*0.48f,r,r,p);
      p.setColor(0x55FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);
      c.drawRoundRect(x+1,y+1,x+w-1,y+h-1,r,r,p);p.setStyle(Paint.Style.FILL);
      float ts=Math.min(u*0.92f,h*0.52f);p.setTextSize(ts);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
      while(p.measureText(label)>w-u*0.7f&&ts>u*0.42f){ts-=1.5f;p.setTextSize(ts);}
      txt(c,label,x+w/2,y+h/2+ts*0.36f,ts,0xFFFFFFFF,Paint.Align.CENTER);}
    void panel(Canvas c,float x,float y,float w,float h){
      Paint g=new Paint(Paint.ANTI_ALIAS_FLAG);
      g.setShader(new LinearGradient(x,y,x,y+h,0xF2162438,0xE60B1220,Shader.TileMode.CLAMP));
      c.drawRoundRect(x,y,x+w,y+h,20,20,g);
      p.setColor(0xFF2DD4BF);c.drawRoundRect(x+14,y,x+w-14,y+3,2,2,p);
      p.setColor(0x552DD4BF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);
      c.drawRoundRect(x,y,x+w,y+h,20,20,p);p.setStyle(Paint.Style.FILL);}
    void pill(Canvas c,float x,float y,float w,float h,int col){
      p.setColor(col);c.drawRoundRect(x,y,x+w,y+h,h/2,h/2,p);
      p.setColor(0x33FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.2f);
      c.drawRoundRect(x,y,x+w,y+h,h/2,h/2,p);p.setStyle(Paint.Style.FILL);}
    float fit(Canvas c,String t,float maxW,float size){p.setTextSize(size);
      p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
      while(p.measureText(t)>maxW&&size>u*0.4f){size-=1.5f;p.setTextSize(size);}return size;}
    protected void onDraw(Canvas c){W=getWidth();H=getHeight();u=Math.min(W,H)/22f;btns.clear();
      if(screen==S_GAME||screen==S_PAUSE||screen==S_DIALOG&&prevScreen==S_GAME)drawHud(c);
      switch(screen){
        case S_TITLE:drawTitle(c);break;case S_MODES:drawModes(c);break;
        case S_MAP:drawMap(c);break;case S_STORY:drawStory(c);break;
        case S_MISSIONS:drawMissions(c);break;case S_GARAGE:drawGarage(c);break;
        case S_SETTINGS:drawSettings(c);break;case S_HELP:drawHelp(c);break;
        case S_DIAGRAM:drawDiagram(c);break;case S_PAUSE:drawPause(c);break;
        case S_DIALOG:drawDialog(c);break;case S_PHONE:drawPhone(c);break;case S_ACT:drawActivities(c);break;case S_WEAPON:drawWeapons(c);break;case S_REC:drawRec(c);break;case S_NET:drawNet(c);break;case S_AUDIT:drawAudit(c);break;
        case S_LOADING:drawLoading(c);break;case S_CREDITS:drawCredits(c);break;}
      if(System.currentTimeMillis()<achUntil&&!achText.isEmpty()){
        float aw=Math.min(W*0.72f,u*17),ax=W/2-aw/2,ay=u*3.4f;
        pill(c,ax,ay,aw,u*2.3f,0xE60B1220);
        p.setColor(0xFFD4A437);c.drawRect(ax,ay,ax+u*0.28f,ay+u*2.3f,p);
        txtN(c,"ACHIEVEMENT UNLOCKED",ax+u*0.8f,ay+u*0.95f,u*0.62f,0xFFFDE68A,Paint.Align.LEFT);
        txt(c,achText,ax+u*0.8f,ay+u*1.85f,fit(c,achText,aw-u*1.4f,u*0.92f),0xFFFFFFFF,Paint.Align.LEFT);}
      if(System.currentTimeMillis()<toastUntil&&screen==S_GAME){
        p.setColor(0xD90B1220);float tw=p.measureText(toast)+40;p.setTextSize(u*0.8f);tw=p.measureText(toast)+48;
        c.drawRoundRect(W/2-tw/2,H-u*3.4f,W/2+tw/2,H-u*2.2f,16,16,p);
        txtN(c,toast,W/2,H-u*2.55f,u*0.8f,0xFFFFFFFF,Paint.Align.CENTER);}
      if(screen==S_GAME)postInvalidateDelayed(50);
    }
    void bg(Canvas c,int top,int bot){Paint g=new Paint();
      g.setShader(new LinearGradient(0,0,W*0.35f,H,top,bot,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,g);
      // distant skyline silhouette
      Random sky=new Random(21);p.setColor(0x2A0A1626);
      for(float x=0;x<W;){float bw=u*(1.6f+sky.nextFloat()*2.6f),bh=H*(0.16f+sky.nextFloat()*0.3f);
        c.drawRect(x,H-bh,x+bw,H,p);x+=bw+u*0.22f;}
      // sakura petals / jade motes drifting
      Random rnd=new Random(7);for(int i=0;i<70;i++){float x=rnd.nextFloat()*W,y=rnd.nextFloat()*H;
        p.setColor(i%3==0?0x48F9A8D4:0x382DD4BF);
        c.save();c.rotate(rnd.nextFloat()*70-35,x,y);
        c.drawOval(x-5,y-2.6f,x+5,y+2.6f,p);c.restore();}
      // vignette edges
      Paint v=new Paint();v.setShader(new RadialGradient(W/2,H/2,Math.max(W,H)*0.72f,
        0x00000000,0x59000000,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,v);}
    void header(Canvas c,String t,String sub){txt(c,t,W/2,u*2.2f,u*1.7f,0xFFFFFFFF,Paint.Align.CENTER);
      txtN(c,sub,W/2,u*3.2f,u*0.85f,0xFFBFEFFF,Paint.Align.CENTER);}
    Bitmap cachedLogo;
    Bitmap logoBitmap(){if(cachedLogo==null)try{
      cachedLogo=BitmapFactory.decodeStream(getAssets().open("logo_title.png"));}catch(Exception ignored){}
      return cachedLogo;}
    Bitmap cachedKeyart;
    Bitmap keyartBitmap(){if(cachedKeyart==null)try{
      cachedKeyart=BitmapFactory.decodeStream(getAssets().open("keyart.jpg"));}catch(Exception ignored){}
      return cachedKeyart;}
    void drawKeyartCover(Canvas c){
      Bitmap k=keyartBitmap();if(k==null)return;
      float scale=Math.max(W/(float)k.getWidth(),H/(float)k.getHeight());
      float kw=k.getWidth()*scale,kh=k.getHeight()*scale;
      c.drawBitmap(k,null,new RectF(W/2-kw/2,H/2-kh/2,W/2+kw/2,H/2+kh/2),
        new Paint(Paint.FILTER_BITMAP_FLAG));}
    void drawLoading(Canvas c){
      drawKeyartCover(c);
      p.setColor(0x99000000);c.drawRect(0,0,W,H,p);
      txt(c,"TWIN EMPIRES",W/2,H*0.30f,u*2.2f,0xFFFFFFFF,Paint.Align.CENTER);
      txtN(c,"N E O N   D Y N A S T Y",W/2,H*0.30f+u*1.5f,u*0.95f,0xFFF9A8D4,Paint.Align.CENTER);
      long remain=loadingUntil-System.currentTimeMillis();
      float prog=1f-Math.max(0,remain)/2200f;
      if(remain<=0){screen=S_GAME;}
      float bw=W*0.56f,bx=W/2-bw/2,by=H*0.78f;
      p.setColor(0x66FFFFFF);c.drawRect(bx,by,bx+bw,by+u*0.32f,p);
      p.setColor(0xFFE11D63);c.drawRect(bx,by,bx+bw*prog,by+u*0.32f,p);
      txtN(c,loadingTip,W/2,by+u*1.5f,fit(c,loadingTip,W*0.86f,u*0.82f),0xFFBFEFFF,Paint.Align.CENTER);
      txtN(c,"Loading "+(mode==0?"Japan":"China")+"… "+Math.round(prog*100)+"%",
        W/2,by-u*0.7f,u*0.8f,0xFFFFFFFF,Paint.Align.CENTER);
      invalidate();}
    void drawCredits(Canvas c){bg(c,0xFF0B1220,0xFF120B1E);
      header(c,"🎬 Credits","Twin Empires: Neon Dynasty — Sakura & Jade");
      String[] rows={"Game design, world & code — Shahriar Hasan",
        "Japan + China real-size open world • 24 chapters • 338 missions",
        "Textures & models — Poly Haven (CC0) • Sky HDR — Poly Haven (CC0)",
        "Ambient audio — original procedural loops",
        "Logo & key art — original artwork for Twin Empires",
        "Engine — custom OpenGL ES 3 renderer (PBR, shadows, bloom, ACES)",
        "4K / 120fps modes with dynamic resolution — honest live fps",
        "Thank you for playing. Two empires. One journey."};
      float y=H*0.30f;
      for(String r:rows){txtN(c,r,W/2,y,fit(c,r,W*0.88f,u*0.92f),0xFFE2E8F0,Paint.Align.CENTER);y+=u*1.55f;}
      btn(c,W/2-u*4,H-u*2.6f,u*8,u*1.7f,"Back","back_title",0xFF334155);}
    void drawTitle(Canvas c){
      // AAA key-art backdrop over live 3D orbit
      drawKeyartCover(c);
      Paint g=new Paint();g.setShader(new LinearGradient(0,0,W,H,0x330B1220,0x80120B1E,Shader.TileMode.CLAMP));
      c.drawRect(0,0,W,H,g);
      Paint v=new Paint();v.setShader(new RadialGradient(W/2,H/2,Math.max(W,H)*0.78f,
        0x00000000,0x66000000,Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,v);
      // glass menu panel (diagram-serial: logo -> title -> play -> continue -> grids)
      float panW=Math.min(W*0.92f,u*16.5f),ph=u*16.2f;
      float x=W/2-panW/2,y=Math.max(u*0.7f,H/2-ph/2);
      panel(c,x,y,panW,ph);
      // premium logo emblem (assets/logo_title.png, original artwork)
      Bitmap logo=logoBitmap();
      if(logo!=null){float ls=u*3.1f;
        c.drawBitmap(logo,null,new RectF(W/2-ls/2,y+u*0.15f,W/2+ls/2,y+u*0.15f+ls),
          new Paint(Paint.FILTER_BITMAP_FLAG));}
      txt(c,"TWIN EMPIRES",W/2,y+u*3.9f,fit(c,"TWIN EMPIRES",panW-u*1.6f,u*2.05f),0xFFFFFFFF,Paint.Align.CENTER);
      txtN(c,"N E O N   D Y N A S T Y  •  SAKURA & JADE",W/2,y+u*5.0f,u*0.82f,0xFFF9A8D4,Paint.Align.CENTER);
      txtN(c,"Real-Size Open World  •  24 chapters  •  338 missions",W/2,y+u*5.85f,
        fit(c,"Real-Size Open World  •  24 chapters  •  338 missions",panW-u*1.4f,u*0.78f),0xFFBFEFFF,Paint.Align.CENTER);
      float bw=panW-u*2.2f,bh=u*1.62f,bx=W/2-bw/2,by=y+u*6.6f;
      btn(c,bx,by,bw,bh,"▶  PLAY","play",0xFFE11D63);by+=bh+u*0.42f;
      btn(c,bx,by,bw,bh,"Continue — "+(mode==0?"Japan":"China"),"continue",0xFF0F766E);by+=bh+u*0.42f;
      float hw=(bw-u*0.42f)/2;
      btn(c,bx,by,hw,bh,"Story","story",0xFF1D4ED8);btn(c,bx+hw+u*0.42f,by,hw,bh,"Missions","missions",0xFF7C3AED);by+=bh+u*0.42f;
      btn(c,bx,by,hw,bh,"Map","map",0xFF0369A1);btn(c,bx+hw+u*0.42f,by,hw,bh,"Garage","garage",0xFFB45309);by+=bh+u*0.42f;
      btn(c,bx,by,hw,bh,"Diagram","diagram",0xFF334155);btn(c,bx+hw+u*0.42f,by,hw,bh,"Settings","settings",0xFF334155);
      txtN(c,"v"+VERSION+"  •  "+money+" credits  •  Level "+GameLogic.levelForXp(xp)+"  •  "+done.size()+" missions done",
        W/2,Math.min(H-u*0.55f,y+ph+u*0.95f),u*0.72f,0xFFE2E8F0,Paint.Align.CENTER);}
    void drawModes(Canvas c){bg(c,0xFF0B1D33,0xFF1A1033);header(c,"Choose Your Country","Two huge real-size worlds — progress saved in both");
      float w=W*0.42f,h=H*0.52f,y=H*0.30f;
      panel(c,W*0.05f,y,w,h);txt(c,"🇯🇵 JAPAN",W*0.05f+w/2,y+u*2,u*1.6f,0xFFF9A8D4,Paint.Align.CENTER);
      wrap(c,"12 x 9 km playable\nTokyo neon • Mt. Fuji\nKyoto temples • Osaka\nHokkaido snow • Okinawa\nSeaside town: train, cafe,\npost office, harbour\n\nChapter "+(chapter[0]+1)+" / 12\n"+String.format(Locale.US,"%.1f%%",GameLogic.completionPct(done,0))+" complete",
        W*0.08f,y+u*3.6f,w-u,u*0.85f,0xFFE2E8F0);
      btn(c,W*0.08f,y+h-u*2.6f,w-u*0.6f,u*1.9f,"Enter Japan","mode_japan",0xFFE11D63);
      panel(c,W*0.53f,y,w,h);txt(c,"🇨🇳 CHINA",W*0.53f+w/2,y+u*2,u*1.6f,0xFF6EE7B7,Paint.Align.CENTER);
      wrap(c,"14 x 10 km playable\nBeijing + Great Wall\nShanghai Bund • Xi'an\nZhangjiajie pillars • Guilin\nChengdu pandas • Hong Kong\nHarbin ice • Tibet sky roads\n\nChapter "+(chapter[1]+1)+" / 12\n"+String.format(Locale.US,"%.1f%%",GameLogic.completionPct(done,1))+" complete",
        W*0.56f,y+u*3.6f,w-u,u*0.85f,0xFFE2E8F0);
      btn(c,W*0.56f,y+h-u*2.6f,w-u*0.6f,u*1.9f,"Enter China","mode_china",0xFF059669);
      btn(c,W/2-u*4,H-u*2.6f,u*8,u*1.7f,"Back","back_title",0xFF334155);}
    void drawMap(Canvas c){bg(c,0xFF071526,0xFF0B2A1E);
      header(c,(mode==0?"JAPAN":"CHINA")+" — Full Map","Tap a discovered region to fast-travel • Geography compressed, every object real-size (1 unit = 1 m)");
      float mx=W*0.06f,my=H*0.22f,mw=W*0.88f,mh=H*0.62f;
      panel(c,mx,my,mw,mh);
      List<WorldData.Region> rs=WorldData.regions(mode);
      // roads
      p.setColor(0xFF475569);p.setStrokeWidth(3);
      for(int i=0;i<rs.size()-1;i++){WorldData.Region a=rs.get(i),b=rs.get(i+1);
        c.drawLine(mx+(float)(a.x/WorldData.worldW(mode))*mw,my+(float)(a.z/WorldData.worldH(mode))*mh,
                   mx+(float)(b.x/WorldData.worldW(mode))*mw,my+(float)(b.z/WorldData.worldH(mode))*mh,p);}
      for(int i=0;i<rs.size();i++){WorldData.Region r=rs.get(i);
        float x=mx+(float)(r.x/WorldData.worldW(mode))*mw,y=my+(float)(r.z/WorldData.worldH(mode))*mh;
        boolean un=unlocked.contains(mode*100+i);
        p.setColor(un?0xFF2DD4BF:0xFF64748B);c.drawCircle(x,y,u*0.45f,p);
        txtN(c,(un?"":"🔒 ")+r.name,x,y-u*0.7f,u*0.62f,un?0xFFFFFFFF:0xFF94A3B8,Paint.Align.CENTER);
        btns.add(new Btn(x-u*2.2f,y-u*1.1f,u*4.4f,u*2.2f,"","travel_"+i,0));}
      float pxm=mx+(float)(px/WorldData.worldW(mode))*mw,pzm=my+(float)(pz/WorldData.worldH(mode))*mh;
      p.setColor(0xFFFACC15);c.drawCircle(pxm,pzm,u*0.5f,p);txt(c,"YOU",pxm,pzm-u*0.8f,u*0.7f,0xFFFACC15,Paint.Align.CENTER);
      if(activeMission!=null){float x=mx+(float)(activeMission.tx/WorldData.worldW(mode))*mw,y=my+(float)(activeMission.tz/WorldData.worldH(mode))*mh;
        p.setColor(0xFFE11D63);c.drawCircle(x,y,u*0.55f,p);txt(c,"◆",x,y+u*0.3f,u*0.9f,0xFFFFFFFF,Paint.Align.CENTER);}
      txtN(c,"Map size: "+(mode==0?"12.0 x 9.0 km":"14.0 x 10.0 km")+"  •  Long drives between regions are real kilometres",
        W/2,my+mh+u*1.1f,u*0.8f,0xFFBFEFFF,Paint.Align.CENTER);
      btn(c,W/2-u*4,H-u*2.4f,u*8,u*1.7f,"Close Map","map_close",0xFF334155);}
    void drawStory(Canvas c){bg(c,0xFF120B2A,0xFF0B1D33);
      header(c,"Story — "+(mode==0?"Japan":"China"),"12 chapters • Finish one to unlock the next • Switch country from Play");
      List<WorldData.Chapter> chs=WorldData.chapters(mode);
      float y=H*0.24f;int per=6;
      for(int i=0;i<per;i++){int idx=storyScroll+i;if(idx>=chs.size())break;WorldData.Chapter ch=chs.get(idx);
        boolean locked=idx>chapter[mode],cur=idx==chapter[mode];
        panel(c,W*0.08f,y,W*0.84f,u*2.1f);
        txt(c,(locked?"🔒 ":"")+(cur?"▶ ":"✓ ")+ch.title,W*0.11f,y+u*0.95f,u*0.95f,locked?0xFF94A3B8:0xFFFFFFFF,Paint.Align.LEFT);
        txtN(c,ch.who+" — "+ch.line,W*0.11f,y+u*1.75f,u*0.72f,0xFFBFEFFF,Paint.Align.LEFT);
        btns.add(new Btn(W*0.08f,y,W*0.84f,u*2.1f,"","chapter_"+idx,0));y+=u*2.35f;}
      btn(c,W*0.08f,H-u*2.6f,u*7,u*1.7f,"◀ Prev","story_prev",0xFF334155);
      btn(c,W*0.92f-u*7,H-u*2.6f,u*7,u*1.7f,"Next ▶","story_next",0xFF334155);
      btn(c,W/2-u*4,H-u*2.6f,u*8,u*1.7f,"Back","back_title",0xFF1D4ED8);}
    void drawMissions(Canvas c){bg(c,0xFF0B1220,0xFF1A1033);
      header(c,"Mission Log — "+(mode==0?"Japan":"China"),allMissions.size()+" missions total • "+done.size()+" done • Tap to start (marker + route in world)");
      List<WorldData.Mission> list=new ArrayList<>();
      for(WorldData.Mission m:allMissions)if(m.mode==mode)list.add(m);
      float y=H*0.24f;
      for(int i=0;i<7;i++){int idx=missionScroll+i;if(idx>=list.size())break;WorldData.Mission m=list.get(idx);
        boolean d=done.contains(m.id);
        panel(c,W*0.06f,y,W*0.88f,u*1.95f);
        txt(c,(d?"✓ ":"◆ ")+m.title,W*0.09f,y+u*0.9f,u*0.9f,d?0xFF6EE7B7:0xFFFFFFFF,Paint.Align.LEFT);
        txtN(c,m.desc+"  •  "+m.reward+" cr  •  "+m.xp+" XP"+(m.timeSec>0?"  •  ⏱ "+m.timeSec+"s":""),
          W*0.09f,y+u*1.65f,u*0.68f,0xFFBFEFFF,Paint.Align.LEFT);
        btns.add(new Btn(W*0.06f,y,W*0.88f,u*1.95f,"","mission_"+m.id,0));y+=u*2.15f;}
      btn(c,W*0.06f,H-u*2.6f,u*7,u*1.7f,"◀ Prev","missions_prev",0xFF334155);
      btn(c,W*0.94f-u*7,H-u*2.6f,u*7,u*1.7f,"Next ▶","missions_next",0xFF334155);
      btn(c,W/2-u*4,H-u*2.6f,u*8,u*1.7f,"Back","back_title",0xFF7C3AED);}
    void drawGarage(Canvas c){bg(c,0xFF111827,0xFF2A1503);btn(c,W-u*6.2f,u*0.6f,u*5.4f,u*1.6f,"✕ Close","back_game",0xFF334155);header(c,"Garage","Buy, select, paint and tune — earned with mission credits");
      txt(c,money+" credits   •   Tune "+tune+"/5   •   Paint #"+(paint+1)+"   •   Damage "+damage+"%",W/2,H*0.235f,u*0.95f,0xFFFACC15,Paint.Align.CENTER);
      float y=H*0.28f;
      for(int i=0;i<GameLogic.CARS.length;i++){GameLogic.Car car=GameLogic.CARS[i];
        panel(c,W*0.07f,y,W*0.58f,u*2.0f);
        p.setColor(0xFF000000|car.color);c.drawRoundRect(W*0.09f,y+u*0.35f,W*0.09f+u*2.6f,y+u*1.35f,12,12,p);
        txt(c,car.name+(i==carIdx?"  ●":""),W*0.09f+u*3.1f,y+u*0.9f,u*0.92f,0xFFFFFFFF,Paint.Align.LEFT);
        txtN(c,"Top "+(int)car.topKmh+" km/h • 4.6 x 1.8 x 1.45 m • "+(owned.contains(i)?"Owned":car.price+" cr"),
          W*0.09f+u*3.1f,y+u*1.65f,u*0.72f,0xFFBFEFFF,Paint.Align.LEFT);
        btn(c,W*0.68f,y+u*0.2f,W*0.25f,u*1.6f,owned.contains(i)?(i==carIdx?"Selected":"Select"):"Buy "+car.price,"car_"+i,
          owned.contains(i)?0xFF0F766E:0xFFB45309);y+=u*2.2f;}
      btn(c,W*0.07f,H-u*2.6f,u*9,u*1.7f,"🎨 Paint","paint",0xFFDB2777);
      btn(c,W/2-u*4.5f,H-u*2.6f,u*9,u*1.7f,"🔧 Tune 1,500","tune",0xFF0369A1);
      btn(c,W*0.93f-u*9,H-u*2.6f,u*9,u*1.7f,"🔧 Repair","repair",0xFF991B1B);}
    void drawSettings(Canvas c){bg(c,0xFF0B1220,0xFF111827);
      header(c,"Settings","Live: "+GameLogic.resLabel(actualRenderW,actualRenderH)+" @ "+String.format(Locale.US,"%.0f",actualFps)
        +" fps ("+String.format(Locale.US,"%.1f",frameMsAvg)+" ms) — actual, never fake-labelled");
      float x=W/2-u*10.5f,w=u*21,y=H*0.225f,bh=u*1.34f;
      if(settingsPage==0){
        btn(c,x,y,w,bh,"🎮 Graphics mode: "+GameLogic.GFX_NAMES[gfxMode],"gfx_mode",0xFFE11D63);y+=bh+u*0.3f;
        btn(c,x,y,w/2-u*0.25f,bh,"Resolution: "+(resTarget>=2160?"4K 3840x2160":resTarget+"p"),"res_target",0xFF0369A1);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Frame rate: "+fpsTarget+" fps","fps_target",0xFF0369A1);y+=bh+u*0.3f;
        btn(c,x,y,w/2-u*0.25f,bh,"Dynamic resolution: "+(dynRes?"ON ("+Math.round(dynScale*100)+"%)":"OFF"),"dyn_res",0xFF155E75);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"VSync/pacing: "+(vsyncOn?"ON":"OFF"),"vsync",0xFF155E75);y+=bh+u*0.3f;
        btn(c,x,y,w/2-u*0.25f,bh,"FPS counter+graph: "+(showFps?"ON":"OFF"),"fps_counter",0xFF155E75);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Quality/view: "+new String[]{"Low","Medium","High"}[quality]+" "+viewDist()+" m","set_quality",0xFF0369A1);y+=bh+u*0.3f;
        btn(c,x,y,w/2-u*0.25f,bh,"HDR-like colour: "+(hdrColour?"ON":"OFF"),"set_hdr",0xFF7C3AED);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Reflections: "+new String[]{"Low","RT-look","RT-look Ultra"}[reflQuality],"set_refl",0xFF7C3AED);y+=bh+u*0.3f;
        // frame-time graph
        panel(c,x,y,w,u*2.6f);
        txtN(c,"Frame time (ms) — target "+String.format(Locale.US,"%.1f",1000.0/Math.max(1,fpsTarget))+" ms @"+fpsTarget+"fps"
          +(thermalStatus>=2?"  🌡 Thermal level "+thermalStatus+" — resolution capped, notice shown":""),
          x+u*0.5f,y+u*0.75f,u*0.72f,0xFFBFEFFF,Paint.Align.LEFT);
        float gw=w-u*1.0f,gh=u*1.5f,gy=y+u*2.35f;
        p.setStrokeWidth(2.5f);
        for(int i=1;i<frameGraph.length;i++){
          float v1=Math.min(50,frameGraph[(frameGraphIdx+i-1)%frameGraph.length]);
          float v2=Math.min(50,frameGraph[(frameGraphIdx+i)%frameGraph.length]);
          p.setColor(v2>1000.0/fpsTarget*1.4?0xFFEF4444:0xFF34D399);
          c.drawLine(x+u*0.5f+gw*(i-1)/89f,gy-v1/50f*gh,x+u*0.5f+gw*i/89f,gy-v2/50f*gh,p);}
        p.setStrokeWidth(1f);y+=u*2.6f+u*0.3f;
        txtN(c,"Sustained 4K+120 depends on GPU/heat — Auto/Performance modes hold fps by scaling resolution honestly.",
          W/2,y+u*0.55f,u*0.72f,0xFFFDE68A,Paint.Align.CENTER);y+=u*1.05f;
      }else{
        btn(c,x,y,w,bh,"Music: "+(musicOn?"ON":"OFF"),"set_music",0xFF0F766E);y+=bh+u*0.3f;
        btn(c,x,y,w/2-u*0.25f,bh,"Sound effects: "+(sfxOn?"ON":"OFF"),"set_sfx",0xFF0F766E);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Invert camera Y: "+(invertY?"ON":"OFF"),"set_invert",0xFF334155);y+=bh+u*0.3f;
        btn(c,x,y,w/2-u*0.25f,bh,"Sensitivity −","sens_down",0xFF334155);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Sensitivity + ("+sens+")","sens_up",0xFF334155);y+=bh+u*0.3f;
        btn(c,x,y,w,bh,"⬇ Textures 4K + Sky: "+packStatusText(GameLogic.PACKS[0]),"pack_tex",0xFFB45309);y+=bh+u*0.3f;
        btn(c,x,y,w,bh,"⬇ Models pack: "+packStatusText(GameLogic.PACKS[1]),"pack_models",0xFFB45309);y+=bh+u*0.3f;
        btn(c,x,y,w,bh,"⬇ Ambient audio pack: "+packStatusText(GameLogic.PACKS[2]),"pack_audio",0xFFB45309);y+=bh+u*0.3f;
        btn(c,x,y,w,bh,"⬇ Download ALL asset packs (big — Wi-Fi)","pack_all",0xFFE11D63);y+=bh+u*0.3f;
        btn(c,x,y,w/2-u*0.25f,bh,"🔍 Detail Audit","detail_audit",0xFF0F766E);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Check updates v"+VERSION,"update_check",0xFF1D4ED8);y+=bh+u*0.3f;
        btn(c,x,y,w/2-u*0.25f,bh,"🎬 Credits","credits",0xFF7C3AED);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Reset save…","reset_save",0xFF991B1B);y+=bh+u*0.3f;
      }
      btn(c,x,y,w/2-u*0.25f,bh,settingsPage==0?"More settings ▶":"◀ Graphics","settings_page",0xFF334155);
      btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Back","back_title",0xFF334155);}
    void drawHelp(Canvas c){bg(c,0xFF0B1D33,0xFF0B2A1E);header(c,"How to Play","Real size: 1 unit = 1 metre • Eye 1.65 m • Lane 3.5 m • Door 2.1 m");
      panel(c,W*0.07f,H*0.24f,W*0.86f,H*0.58f);
      wrap(c,"• Left joystick: walk / steer boat. Drag right side: look around.\n"+
        "• 🚗 button: enter/exit your car (blue marker). Pedals + steer appear while driving. Speed is real km/h.\n"+
        "• ✋ Interact near cafe (brew coffee), post office (postcard), garage, train station (ride train), harbour (boat).\n"+
        "• ◆ Missions: pick from Mission Log or Story; follow the pink beam + minimap. Reach the marker to finish.\n"+
        "• 🗺 Map: all regions named; discovered regions unlock fast travel. Drives between regions are real kilometres.\n"+
        "• 📷 Photo mode + shutter saves a picture. ☀/🌅/🌙 and weather buttons change time and sky.\n"+
        "• Earn credits → Garage: buy faster cars, paint, tune (+8 km/h per level).\n"+
        "• Japan 12x9 km, China 14x10 km playable. Country geography is compressed to fit a phone; every car, door, lane, building and speed is real-size.",
        W*0.10f,H*0.24f+u*1.4f,W*0.80f,u*0.88f,0xFFE2E8F0);
      btn(c,W/2-u*4,H-u*2.6f,u*8,u*1.7f,"Back","back_title",0xFF334155);}
    void drawDiagram(Canvas c){bg(c,0xFF071526,0xFF120B2A);header(c,"Game Diagram","Serial order — everything in its place, nothing scattered");
      String[] rows={"1  TITLE → Play / Continue / Story / Missions / Map / Garage / Settings",
        "2  MODE → 🇯🇵 Japan (12x9 km)   |   🇨🇳 China (14x10 km)",
        "3  WORLD → Regions → Roads → Cities/Towns → Cafe • Post • Garage • Station • Harbour",
        "4  MOVE → Walk (1.6 m/s) → Run → Drive (real km/h) → Train → Boat",
        "5  STORY → 12 Chapters per country → unlock regions + fast travel",
        "6  MISSIONS → 338 total: Race • Delivery • Taxi • Photo • Train • Boat • Rescue…",
        "7  PROGRESS → Credits + XP + Level → Garage cars / paint / tune → Completion %",
        "8  SYSTEM → Save on phone • Offline • Update box + notification • Settings"};
      float y=H*0.26f;for(String r:rows){panel(c,W*0.07f,y,W*0.86f,u*1.9f);
        txtN(c,r,W*0.10f,y+u*1.25f,u*0.85f,0xFFE2E8F0,Paint.Align.LEFT);y+=u*2.15f;
        if(y<H-u*3){txt(c,"▼",W/2,y-u*0.15f,u*0.8f,0xFF2DD4BF,Paint.Align.CENTER);}}
      btn(c,W/2-u*4,H-u*2.6f,u*8,u*1.7f,"Back","back_title",0xFF334155);}
    void drawPhone(Canvas c){bg(c,0xFF0B1220,0xFF1E1B4B);header(c,"📱 Phone","Bank "+bank+" cr  •  Properties "+properties.size()+"  •  ★"+wanted);
      String[][] apps={{"🗺 Map","map"},{"◆ Missions","missions"},{"📖 Story","story"},{"🔧 Garage","garage"},
        {"💼 Day Jobs","day_job"},{"✈ Airport","airport_taxi"},{"🏦 Deposit","bank_deposit"},{"🏦 Withdraw","bank_withdraw"},
        {"⚖ Pay Fine","pay_fine"},{"📸 Photo","photo"},{"🛸 Drone","drone"},{"🎬 Record","rec_settings"},
        {"👥 Switch Lead","switch_lead"},{"📞 Call Partner","partner_call"},{"💬 Texts","partner_text"},{"❤ Hold Hands","hold_hands"},
        {"🏃 Activities","activities"},{"🔫 Weapons","weapon_wheel"},{"🐾 Animal Log","animal_log"},{"📱 Social","social"},
        {"📰 News","news"},{"🚕 Ride-Hail","ride_hail"},{"🏠 Real Estate","real_estate"},{"📻 Radio","radio"},
        {"⛽ Refuel","refuel"},{"🔓 Steal Car","steal_car"},{"💰 Fence Car","fence_car"},{"🚗 Car Delivery","car_delivery"},
        {"🔍 Value Scan","value_scan"},{"💸 Robbery","robbery"},{"👕 Disguise","disguise"},{"🐕 Pet Dog","pet_dog"},
        {"🍜 Eat","eat"},{"😴 Sleep","sleep"},{"👥 Multiplayer","multiplayer"},{"⚙ Settings","settings"},
        {"🤳 Selfie","selfie"},{"🪂 Skydive","skydive"},{"🪂 Parachute","parachute"},{"🎡 Ferris Wheel","ferris"},
        {"🎣 Fishing","fishing"},{"🍖 Deck Grill","grill"},{"🐠 Fish Tank","fishtank"},{"🔍 Detail Audit","detail_audit"},
        {"🛂 Passport","passport"},{"⛴ Ferry / Sea Travel","ferry"},{"🧾 Tax Office","tax_office"},{"🤫 Secrets","secrets"}};
      float bw=Math.min(u*13f,W*0.44f),bh=u*1.5f;
      if(phoneScroll>=apps.length)phoneScroll=0;
      for(int i=0;i<12;i++){int idx=phoneScroll+i;if(idx>=apps.length)break;
        float x=W/2-bw-u*0.3f+(i%2)*(bw+u*0.6f),y=H*0.235f+(i/2)*(bh+u*0.34f);
        btn(c,x,y,bw,bh,apps[idx][0],apps[idx][1],0xFF1D4ED8);}
      btn(c,W/2-u*13.2f,H-u*2.6f,u*7,u*1.7f,"◀ Prev","phone_prev",0xFF334155);
      btn(c,W/2+u*6.2f,H-u*2.6f,u*7,u*1.7f,"Next ▶","phone_next",0xFF334155);
      btn(c,W/2-u*4,H-u*2.6f,u*8,u*1.7f,"Close Phone","back_game",0xFF991B1B);}
    void drawActivities(Canvas c){bg(c,0xFF0B2A1E,0xFF120B2A);
      header(c,"Activities","Fitness "+fitness+" • Body "+body+" • Hunger "+hunger+" • Energy "+energy+" • Karma "+karma);
      float bw=Math.min(u*14f,W*0.44f),bh=u*1.5f;
      if(actScroll>=ACTS.length)actScroll=0;
      for(int i=0;i<12;i++){int idx=actScroll+i;if(idx>=ACTS.length)break;
        float x=W/2-bw-u*0.3f+(i%2)*(bw+u*0.6f),y=H*0.24f+(i/2)*(bh+u*0.35f);
        btn(c,x,y,bw,bh,ACTS[idx],"act_"+ACTS[idx],0xFF0F766E);}
      btn(c,W/2-u*13.2f,H-u*2.4f,u*7,u*1.6f,"◀ Prev","act_prev",0xFF334155);
      btn(c,W/2+u*6.2f,H-u*2.4f,u*7,u*1.6f,"Next ▶","act_next",0xFF334155);
      btn(c,W/2-u*4,H-u*2.4f,u*8,u*1.6f,"Back","back_game",0xFF991B1B);}
    void drawWeapons(Canvas c){bg(c,0xFF1A0B0B,0xFF0B1220);header(c,"Weapon Wheel","Equipped: "+weapon+" • Ammo "+ammo+" • Cover/slow-mo in HUD");
      String[] ws={"Fists","Pistol","SMG","Shotgun","Rifle","Sniper Rifle"};
      for(int i=0;i<ws.length;i++){double a=i*Math.PI/3-Math.PI/2;
        btn(c,W/2+(float)Math.cos(a)*u*8-u*4.5f,H*0.52f+(float)Math.sin(a)*u*5.2f-u*1.0f,u*9,u*2.0f,
          ws[i],"weapon_"+ws[i],ws[i].equals(weapon)?0xFF991B1B:0xFF334155);}
      btn(c,W/2-u*4.5f,H*0.52f-u*1.0f,u*9,u*2.0f,"🎒 Trunk","trunk",0xFFB45309);
      btn(c,W/2-u*4,H-u*2.4f,u*8,u*1.6f,"Back","back_game",0xFF334155);}
    void drawRec(Canvas c){bg(c,0xFF120B2A,0xFF0B1D33);int[] caps=encoderCaps();
      header(c,"🎬 Video Recording","Hardware encoder max: "+caps[0]+"x"+caps[1]+" @"+caps[2]+"fps — file always labelled with REAL rate");
      float x=W/2-u*9,w=u*18,y=H*0.30f,bh=u*1.9f;
      btn(c,x,y,w,bh,"Resolution target: "+(recRes==2160?"4K (2160p)":recRes+"p"),"rec_res",0xFF0369A1);y+=bh+u*0.5f;
      btn(c,x,y,w,bh,"Frame rate target: "+recFps+" fps","rec_fps",0xFF0369A1);y+=bh+u*0.5f;
      txtN(c,recRes>caps[1]||recFps>caps[2]?
        "⚠ This phone encoder cannot truly sustain "+recRes+"p"+recFps+" — recording clamps to "+caps[1]+"p"+caps[2]+" honestly.":
        "✓ This phone encoder supports "+recRes+"p"+recFps+".",W/2,y+u*0.6f,u*0.85f,0xFFFDE68A,Paint.Align.CENTER);y+=u*1.4f;
      btn(c,x,y,w,bh,recording?"⏹ Stop & Save to Gallery":"🔴 Start Recording (drone/photo too)","rec_"+(recording?"stop":"start"),0xFFDC2626);y+=bh+u*0.5f;
      btn(c,x,y,w,bh,"↗ Share / Download Last Video","rec_share",0xFF0F766E);y+=bh+u*0.5f;
      txtN(c,lastVideoPath.isEmpty()?"No video yet":lastVideoPath,W/2,y+u*0.6f,u*0.7f,0xFF94A3B8,Paint.Align.CENTER);y+=u*1.2f;
      btn(c,x,y,w,bh,"Back","back_game",0xFF334155);}
    void drawNet(Canvas c){bg(c,0xFF0B1D33,0xFF0B2A1E);
      header(c,"👥 Multiplayer — Play With Friends","LAN / same Wi-Fi works free • Internet needs port-forward or VPN (no paid server/account)");
      txtN(c,"Status: "+netStatus+"   •   Your IP: "+myIp+"   •   Room code: "+roomCodeStr,
        W/2,H*0.245f,u*0.85f,0xFFBFEFFF,Paint.Align.CENTER);
      txtN(c,"Players in world: "+(peers.size()+1)+(peers.isEmpty()?"":"  •  "+String.join(", ",peerNames.keySet())),
        W/2,H*0.245f+u*1.1f,u*0.85f,0xFF6EE7B7,Paint.Align.CENTER);
      float x=W/2-u*9,w=u*18,y=H*0.34f,bh=u*1.8f;
      btn(c,x,y,w,bh,"🏠 Host Server (this phone)","net_host",0xFF059669);y+=bh+u*0.45f;
      btn(c,x,y,w,bh,"🔍 Join — LAN Discovery (same Wi-Fi)","net_join_lan",0xFF0369A1);y+=bh+u*0.45f;
      btn(c,x,y,w,bh,"🔑 Join by Room Code / Direct IP","net_join_code",0xFF1D4ED8);y+=bh+u*0.45f;
      btn(c,x,y,w/2-u*0.25f,bh,"💬 Chat","net_chat",0xFF7C3AED);
      btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,voiceChat?"🎙 Voice ON":"🎙 Voice Chat","net_voice",0xFF7C3AED);y+=bh+u*0.45f;
      if(netHost){btn(c,x,y,w/2-u*0.25f,bh,"🌦 Host Weather/Time","net_weather",0xFFB45309);
        btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"🏁 Start Shared Mission","net_mission",0xFFB45309);y+=bh+u*0.45f;
        btn(c,x,y,w,bh,"🚫 Kick Guests","net_kick",0xFF991B1B);y+=bh+u*0.45f;}
      btn(c,x,y,w/2-u*0.25f,bh,"Leave Server","net_leave",0xFF334155);
      btn(c,x+w/2+u*0.25f,y,w/2-u*0.25f,bh,"Back to Game","back_game",0xFF334155);}
    final String[][] AUDIT={
      {"✓","Two leads switch / partner / relationship","Ren+Mio, call/text/hold hands"},
      {"✓","Story chapters + dialogue choices","12+12 chapters, 338 missions"},
      {"✓","Huge two-country map, all regions","Japan 12x9 km, China 14x10 km"},
      {"✓","Enter every house/mall/showroom","Procedural unique interiors"},
      {"✓","Elevator / lobby / multi-level garage","In malls, hotels, showrooms"},
      {"◐","Close-up faces/hair/skin/clothing","Detailed heads, hair, outfits (simplified)"},
      {"✓","Selfie camera + photo mode","Front camera, golden-hour shots"},
      {"✓","Home invasion / robbery interiors","Alarm, occupants, loot, wanted"},
      {"✓","Six-star wanted, police memory","Face/clothes/car, search perimeter"},
      {"✓","Car theft tiers / fuel / damage","Lock/alarm/tracker, scanner, fencing"},
      {"✓","Traffic, jams, narrow real roads","Lanes 3.5 m, dashes, crosswalks"},
      {"✓","Motorcycle / scooter / superbike","Bike + jet ski + cars"},
      {"✓","Plane / helicopter / skydiving","Airports, parachute, fly JP<->CN"},
      {"✓","Train / boat / jet ski / marina","Rideable, wakes, docks"},
      {"✓","Sea/river/lake/pond/pool water","Wade, swim, dive, climb out"},
      {"✓","Underwater: fish/coral/wreck/treasure","Breath, rays, caustics, chest"},
      {"✓","Beach bar / pool party / umbrellas","NPCs, drinks, deck chairs"},
      {"✓","House deck / grill / fish tank / TV","Interact inside houses"},
      {"✓","Ferris wheel ride","Yokohama + Hong Kong harbour"},
      {"✓","Construction sites + cranes","Scaffolding, workers, barriers"},
      {"✓","Animals: panther/deer/panda/dolphin","172-species log, encounters"},
      {"✓","Hunting (photo) + fishing","Cast/wait/catch, animal log"},
      {"✓","Gym / activities / body stats","22 activities, fitness/hunger"},
      {"✓","Day-night / weather / typhoon / seasons","Rain ripples, snow, fog, surf"},
      {"◐","Ray-traced-look reflections","Planar/specular approx. (not true RT)"},
      {"◐","HDR-like colour + sun god rays","Tone grade, glow (not true HDR)"},
      {"◐","AI upscale / frame-gen style","Render scale + pacing (not DLSS)"},
      {"✓","Drone view + 4K120 record (honest)","Encoder clamp, gallery save"},
      {"✓","Host-server multiplayer + chat","LAN/room code, host controls"},
      {"✓","Phone: social/bank/news/radio","Apps, ride-hail, real estate"},
      {"✓","Sea travel JP<->CN ~800 km","Ferry/cruise/cargo/yacht/tunnel train, ports, island stops"},
      {"✓","Passport + immigration + customs","Apply/photo/fee/visa/stamps, refusal reasons + fixes"},
      {"✓","Tax + case + travel ban system","Notices, pay tax/fines, lawyer/court clears case"},
      {"✓","Secret places + secret missions","12 hidden places, unmarked until found, collectibles"},
      {"✓","Mission size tiers SMALL/MED/BIG","Small jobs, medium, big multi-stage finales"},
      {"✓","Cross-country story finale","Ferry/flight + passport joins both arcs"},
      {"✓","4K render + 120fps modes","Auto/Perf120/Quality4K/4K+120/Custom, live actual res+fps"},
      {"✓","Dynamic resolution + thermal cap","Auto-scale holds fps, heat drop with notice, never silent"},
      {"✓","FPS counter + frame-time graph","Settings + HUD debug, honest live values"},
      {"✓","Big asset packs (CC0 4K/models/audio)","In-game downloader: size/progress/resume/SHA-256"},
      {"◐","Sustained 4K120 on phone","Selectable; sustained rate depends on GPU/heat (live fps shown)"}};
    void drawAudit(Canvas c){bg(c,0xFF071526,0xFF0B2A1E);
      header(c,"🔍 Detail Audit","Self-audited vs GTA VI + Forza Horizon 6 + MSFS 2024  •  ✓ done  ◐ simplified (honest)");
      if(auditScroll>=AUDIT.length)auditScroll=0;
      float y=H*0.235f;
      for(int i=0;i<9;i++){int idx=auditScroll+i;if(idx>=AUDIT.length)break;
        panel(c,W*0.06f,y,W*0.88f,u*1.72f);
        txt(c,AUDIT[idx][0],W*0.085f,y+u*1.18f,u*1.15f,AUDIT[idx][0].equals("✓")?0xFF34D399:0xFFFACC15,Paint.Align.LEFT);
        txt(c,AUDIT[idx][1],W*0.13f,y+u*0.82f,fit(c,AUDIT[idx][1],W*0.78f,u*0.88f),0xFFFFFFFF,Paint.Align.LEFT);
        txtN(c,AUDIT[idx][2],W*0.13f,y+u*1.48f,u*0.7f,0xFFBFEFFF,Paint.Align.LEFT);
        y+=u*1.92f;}
      btn(c,W/2-u*13.2f,H-u*2.6f,u*7,u*1.7f,"◀ Prev","audit_prev",0xFF334155);
      btn(c,W/2+u*6.2f,H-u*2.6f,u*7,u*1.7f,"Next ▶","audit_next",0xFF334155);
      btn(c,W/2-u*4,H-u*2.6f,u*8,u*1.7f,"Back","back_title",0xFF0F766E);}
    void drawPause(Canvas c){p.setColor(0xB3000000);c.drawRect(0,0,W,H,p);
      header(c,"Paused",nearestRegion().name+"  •  "+money+" credits  •  Level "+GameLogic.levelForXp(xp));
      float x=W/2-u*7,w=u*14,y=H*0.30f,bh=u*1.85f;
      btn(c,x,y,w,bh,"▶ Resume","resume",0xFF059669);y+=bh+u*0.5f;
      btn(c,x,y,w,bh,"🗺 Map","map",0xFF0369A1);y+=bh+u*0.5f;
      btn(c,x,y,w,bh,"◆ Mission Log","missions",0xFF7C3AED);y+=bh+u*0.5f;
      btn(c,x,y,w,bh,"📖 Story Chapters","story",0xFF1D4ED8);y+=bh+u*0.5f;
      btn(c,x,y,w,bh,"🔧 Garage","garage",0xFFB45309);y+=bh+u*0.5f;
      btn(c,x,y,w,bh,"⚙ Settings","settings",0xFF334155);y+=bh+u*0.5f;
      btn(c,x,y,w,bh,"🏠 Title (save)","title",0xFF991B1B);}
    void drawDialog(Canvas c){p.setColor(0x99000000);c.drawRect(0,0,W,H,p);
      float w=W*0.72f,h=H*0.66f,x=W/2-w/2,y=H*0.17f;panel(c,x,y,w,h);
      txt(c,dialogTitle,W/2,y+u*1.6f,u*1.35f,0xFFFFFFFF,Paint.Align.CENTER);
      wrap(c,dialogBody,x+u*1.2f,y+u*3.1f,w-u*2.4f,u*0.92f,0xFFE2E8F0);
      float by=y+h-u*2.5f;int n=dialogBtns.size();float bw=(w-u*(n+1))/n;
      for(int i=0;i<n;i++)btn(c,x+u+i*(bw+u),by,bw,u*1.8f,dialogBtns.get(i)[0],dialogBtns.get(i)[1],
        i==0?0xFFE11D63:0xFF334155);}
    void drawHud(Canvas c){if(photoMode){btn(c,W/2-u*2.2f,H-u*3.2f,u*4.4f,u*2.2f,"📸","shutter",0xFFE11D63);
        btn(c,W-u*5.4f,u*0.6f,u*4.8f,u*1.7f,"Exit Photo","photo",0xFF334155);return;}
      // ===== Diagram zones (serial, safe margins, no overlap) =====
      // Zone A top-left: location + time/weather/money pill
      WorldData.Region r=nearestRegion();
      float infoW=Math.min(u*12.5f,W*0.34f);
      pill(c,u*0.55f,u*0.55f,infoW,u*2.15f,0xB30B1220);
      if(showFps){pill(c,W/2-u*6.4f,u*0.45f,u*12.8f,u*1.55f,0xB30B1220);
        txtN(c,String.format(Locale.US,"%.0f fps  %.1f ms  %s  dyn %d%%",actualFps,frameMsAvg,
          GameLogic.resLabel(actualRenderW,actualRenderH),Math.round(dynScale*100)),
          W/2,u*1.5f,u*0.78f,actualFps>=fpsTarget*0.9?0xFF6EE7B7:0xFFFDE68A,Paint.Align.CENTER);}
      String loc=(mode==0?"🇯🇵 ":"🇨🇳 ")+r.name;
      txt(c,loc,u*1.05f,u*1.42f,fit(c,loc,infoW-u*0.9f,u*0.88f),0xFFFFFFFF,Paint.Align.LEFT);
      int hh=(int)timeOfDay,mm=(int)((timeOfDay-hh)*60);
      String sub=String.format(Locale.US,"%02d:%02d",hh,mm)+" • "+new String[]{"Clear","Rain","Snow","Fog","Typhoon"}[weather]
        +" • "+money+" cr • Lv "+GameLogic.levelForXp(xp);
      txtN(c,sub,u*1.05f,u*2.28f,fit(c,sub,infoW-u*0.9f,u*0.74f),0xFFBFEFFF,Paint.Align.LEFT);
      // Zone B top-centre: mission pill (own row, never over Zone A)
      float missionBottom=u*2.9f;
      if(activeMission!=null){double d=dist(px,pz,activeMission.tx,activeMission.tz);
        String mt="◆ "+activeMission.title+" — "+WorldData.fmtDist(d)+(missionTimer>0?"  ⏱"+(int)missionTimer+"s":"");
        float mw=Math.min(W*0.46f,u*17f),ts=fit(c,mt,mw-u*1.2f,u*0.88f);
        pill(c,W/2-mw/2,u*0.55f,mw,u*1.55f,0xB32A0A1E);
        txt(c,mt,W/2,u*0.55f+u*1.08f,ts,0xFFF9A8D4,Paint.Align.CENTER);
        missionBottom=u*2.35f;}
      if(wanted>0)txt(c,"★★★★★★".substring(0,Math.min(6,wanted)),W/2,missionBottom+u*0.9f,u*1.15f,0xFFFACC15,Paint.Align.CENTER);
      if(vehicle==4||vehicle==5)txt(c,"✈ ALT "+(int)alt+" m   SPD "+(int)(Math.abs(speed)*3.6)+" km/h",
        W/2,missionBottom+u*2.0f,u*0.95f,0xFF7DD3FC,Paint.Align.CENTER);
      if(inside)txt(c,"🏠 "+interiorType+"  •  Floor "+(inFloor+1)+"/"+inFloors,W/2,missionBottom+u*0.95f,
        fit(c,"🏠 "+interiorType+"  •  Floor "+(inFloor+1)+"/"+inFloors,W*0.44f,u*0.95f),0xFFFDE68A,Paint.Align.CENTER);
      // Zone C top-right: minimap + compass
      float ms=u*5.6f,mx=W-ms-u*0.55f,my=u*0.55f;
      p.setColor(0xCC071526);c.drawRoundRect(mx,my,mx+ms,my+ms,16,16,p);
      p.setColor(0xFF2DD4BF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);
      c.drawRoundRect(mx,my,mx+ms,my+ms,16,16,p);p.setStyle(Paint.Style.FILL);
      // route line player -> mission
      if(activeMission!=null){p.setColor(0x99F472B6);p.setStrokeWidth(2.4f);
        c.drawLine(mx+(float)(px/WorldData.worldW(mode))*ms,my+(float)(pz/WorldData.worldH(mode))*ms,
          mx+(float)(activeMission.tx/WorldData.worldW(mode))*ms,my+(float)(activeMission.tz/WorldData.worldH(mode))*ms,p);}
      for(WorldData.Region rg:WorldData.regions(mode)){p.setColor(0xFF64748B);
        c.drawCircle(mx+(float)(rg.x/WorldData.worldW(mode))*ms,my+(float)(rg.z/WorldData.worldH(mode))*ms,3,p);}
      if(activeMission!=null){p.setColor(0xFFE11D63);
        c.drawCircle(mx+(float)(activeMission.tx/WorldData.worldW(mode))*ms,my+(float)(activeMission.tz/WorldData.worldH(mode))*ms,6,p);}
      p.setColor(0xFF38BDF8);c.drawCircle(mx+(float)(carX/WorldData.worldW(mode))*ms,my+(float)(carZ/WorldData.worldH(mode))*ms,5,p);
      p.setColor(0xFFFACC15);c.drawCircle(mx+(float)(px/WorldData.worldW(mode))*ms,my+(float)(pz/WorldData.worldH(mode))*ms,6,p);
      p.setColor(0xFFFFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);
      c.drawCircle(mx+(float)(px/WorldData.worldW(mode))*ms,my+(float)(pz/WorldData.worldH(mode))*ms,9,p);p.setStyle(Paint.Style.FILL);
      String[] dirs={"N","NE","E","SE","S","SW","W","NW"};
      int di=(int)Math.round(((pyaw%(2*Math.PI))+2*Math.PI)/(Math.PI/4))%8;
      pill(c,mx+ms/2-u*1.1f,my+u*0.28f,u*2.2f,u*1.15f,0x990B1220);
      txt(c,dirs[di],mx+ms/2,my+u*1.12f,u*0.8f,0xFFFFFFFF,Paint.Align.CENTER);
      // Zone D left rail: 3 cols x 4 rows compact (fits landscape height)
      String[][] left={{"📷 Camera","camera"},{"📸 Photo","photo"},{"🚶 Walk","run_toggle"},
        {"☀ Day","time_day"},{"🌅 Dusk","time_dusk"},{"🌙 Night","time_night"},
        {"🌦 Weather","weather"},{"🍂 Season","season"},{"⬆ Jump","jump"},
        {"📱 Phone","phone"},{"🛸 Drone","drone"},{"🧗 Climb","climb"}};
      if(running)left[2][0]="🏃 Run";
      float lw=u*3.55f,lh=u*1.38f;
      for(int i=0;i<left.length;i++){float x=u*0.55f+(i%3)*(lw+u*0.28f),y=u*3.05f+(i/3)*(lh+u*0.28f);
        btn(c,x,y,lw,lh,left[i][0],left[i][1],left[i][1].equals("phone")?0xFF1D4ED8:
          left[i][1].equals("drone")?0xFF7C3AED:left[i][1].equals("jump")?0xFF0F766E:0xFF334155);}
      // Zone E right rail below minimap (hidden inside buildings: interior grid takes its place)
      if(!inside){String[][] right={{"⏸ Pause","pause"},{"🗺 Map","map"},{"✋ Interact","interact"},
          {driving?"🚪 Exit Car":"🚗 Car","enter_car"},{"👥 Switch","switch_lead"},{"🔫 Fire","fire"}};
        float rw=u*4.15f,rh=u*1.42f,rx=W-rw-u*0.55f,ry=my+ms+u*0.4f;
        int[] rc={0xFF334155,0xFF0369A1,0xFF0F766E,0xFFB45309,0xFFDB2777,0xFF991B1B};
        for(int i=0;i<right.length;i++)btn(c,rx,ry+i*(rh+u*0.26f),rw,rh,right[i][0],right[i][1],rc[i]);}
      if(inside){String[][] inb={{"🚪 Exit","exit_interior"},{"⬆ Floor","floor_up"},{"⬇ Floor","floor_down"},
          {"💬 Talk","talk_npc"},{"🎁 Loot","loot"},{"🏠 Buy 8k","buy_property"},
          {"🛍 Buy 300","shop_buy"},{"🏦 Bank +1k","bank_deposit"}};
        float iw=u*4.3f,ih=u*1.42f,ix=W-iw*2-u*0.85f,iy=my+ms+u*0.4f;
        for(int i=0;i<inb.length;i++)btn(c,ix+(i%2)*(iw+u*0.3f),iy+(i/2)*(ih+u*0.26f),iw,ih,inb[i][0],inb[i][1],
          i==0?0xFF991B1B:0xFF0369A1);}
      // Zone F bottom-left joystick
      joyCx=u*4.4f;joyCy=H-u*4.1f;
      p.setColor(0x44334155);c.drawCircle(joyCx,joyCy,u*2.55f,p);
      p.setColor(0x66FFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);
      c.drawCircle(joyCx,joyCy,u*2.55f,p);p.setStyle(Paint.Style.FILL);
      p.setColor(0xDDE2E8F0);c.drawCircle(joyCx+joyX*u*1.65f,joyCy+joyY*u*1.65f,u*1.1f,p);
      p.setColor(0xFF2DD4BF);c.drawCircle(joyCx+joyX*u*1.65f,joyCy+joyY*u*1.65f,u*0.42f,p);
      // Zone G bottom-right speedometer panel (fully inside screen)
      float sw=u*4.7f,sh=u*3.0f,sx2=W-sw-u*0.55f,sy2=H-sh-u*0.55f;
      panel(c,sx2,sy2,sw,sh);
      txt(c,String.format(Locale.US,"%.0f",Math.abs(speed)*3.6),sx2+sw/2,sy2+u*1.75f,u*1.85f,0xFFFFFFFF,Paint.Align.CENTER);
      txtN(c,"km/h",sx2+sw/2,sy2+u*2.45f,u*0.72f,0xFF7DD3FC,Paint.Align.CENTER);
      // fuel + damage bars
      p.setColor(0xFF334155);c.drawRoundRect(sx2+u*0.5f,sy2+sh-u*0.42f,sx2+sw-u*0.5f,sy2+sh-u*0.2f,4,4,p);
      p.setColor(fuel<20?0xFFEF4444:0xFF22C55E);
      c.drawRoundRect(sx2+u*0.5f,sy2+sh-u*0.42f,sx2+u*0.5f+(sw-u)*(float)(Math.max(0,Math.min(100,fuel))/100.0),sy2+sh-u*0.2f,4,4,p);
      // Zone W water: breath bar + swim/dive/surface/climb controls
      if(waterDepth>0.12&&vehicle==0&&!driving){
        float bw2=u*11f;
        pill(c,W/2-bw2/2,missionBottom+u*1.15f,bw2,u*1.35f,0xB3072A3A);
        txt(c,(diving?"🤿 DIVING":"🏊 "+waterName.toUpperCase())+"  •  depth "+String.format(Locale.US,"%.1f",waterDepth)+" m",
          W/2,missionBottom+u*2.08f,u*0.8f,0xFF7DD3FC,Paint.Align.CENTER);
        p.setColor(0xFF1E3A4C);c.drawRoundRect(W/2-bw2/2+u*0.4f,missionBottom+u*2.62f,W/2+bw2/2-u*0.4f,missionBottom+u*2.95f,5,5,p);
        p.setColor(breath<25?0xFFEF4444:0xFF38BDF8);
        c.drawRoundRect(W/2-bw2/2+u*0.4f,missionBottom+u*2.62f,
          W/2-bw2/2+u*0.4f+(bw2-u*0.8f)*Math.max(0,(float)breath)/100f,missionBottom+u*2.95f,5,5,p);
        txtN(c,"BREATH",W/2,missionBottom+u*3.55f,u*0.62f,0xFFBFEFFF,Paint.Align.CENTER);
        float wb=u*4.3f,wh=u*1.6f,wx=W/2-wb*2-u*0.45f,wy=H-u*6.3f;
        btn(c,wx,wy,wb,wh,diving?"⬆ Surface":"🤿 Dive","dive_toggle",0xFF0369A1);
        btn(c,wx+wb+u*0.3f,wy,wb,wh,"🏊 Surface","surface",0xFF0E7490);
        btn(c,wx+2*(wb+u*0.3f),wy,wb,wh,"🧗 Climb Out","climb_out",0xFF0F766E);
        btn(c,wx+3*(wb+u*0.3f),wy,wb,wh,running?"⚡ Stroke ON":"⚡ Fast Stroke","run_toggle",0xFF155E75);}
      else if(wetTimer>0)txtN(c,"💧 Wet clothes dripping…",W/2,missionBottom+u*1.7f,u*0.72f,0xFF7DD3FC,Paint.Align.CENTER);
      // Zone H bottom-centre: pedals / steer / drone / fly (clear of joystick + speedo)
      if(drone){String dt="🛸 DRONE  H "+(int)droneAlt+" m  •  "+WorldData.fmtDist(dist(droneX,droneZ,px,pz))
          +"  •  🔋 "+(int)droneBattery+"%"+(droneFollow?"  •  FOLLOW":"  •  FREE");
        float dw=Math.min(W*0.5f,u*18f);
        pill(c,W/2-dw/2,H-u*2.15f,dw,u*1.5f,0xB31E1033);
        txt(c,dt,W/2,H-u*1.12f,fit(c,dt,dw-u*1.2f,u*0.88f),0xFFC4B5FD,Paint.Align.CENTER);
        float dbw=u*4.3f,dbh=u*1.5f,dx0=W/2-dbw*2-u*0.45f,dy0=H-u*4.1f;
        btn(c,dx0,dy0,dbw,dbh,"⬆ Height","drone_up",0xFF7C3AED);
        btn(c,dx0+dbw+u*0.3f,dy0,dbw,dbh,"⬇ Height","drone_down",0xFF7C3AED);
        btn(c,dx0+2*(dbw+u*0.3f),dy0,dbw,dbh,droneFollow?"🎯 Follow ON":"🎯 Follow","drone_follow",0xFF5B21B6);
        btn(c,dx0+3*(dbw+u*0.3f),dy0,dbw,dbh,"📸 Photo","drone_photo",0xFFDB2777);
        btn(c,dx0,dy0-dbh-u*0.3f,dbw,dbh,"🎥 Video","drone_video",0xFFDB2777);
        btn(c,dx0+3*(dbw+u*0.3f),dy0-dbh-u*0.3f,dbw,dbh,"↩ Return","drone_return",0xFF334155);}
      else if(driving||vehicle==4||vehicle==5){
        btn(c,W/2-u*7.6f,H-u*3.9f,u*3.6f,u*2.5f,"◀","steer_left",0xFF1D4ED8);
        btn(c,W/2-u*3.8f,H-u*3.9f,u*3.6f,u*2.5f,"▶","steer_right",0xFF1D4ED8);
        btn(c,W/2+u*0.4f,H-u*3.9f,u*3.9f,u*2.5f,"🛑 BRAKE","pedal_brake",0xFF991B1B);
        btn(c,W/2+u*4.6f,H-u*3.9f,u*3.9f,u*2.5f,"⚡ GAS","pedal_gas",0xFF059669);
        btn(c,W/2+u*0.4f,H-u*5.9f,u*3.9f,u*1.6f,"📯 Horn","horn",0xFF334155);
        if(activeMission!=null)btn(c,W/2+u*4.6f,H-u*5.9f,u*3.9f,u*1.6f,"✖ Mission","mission_abandon",0xFF334155);
        if(vehicle==4||vehicle==5)
          btn(c,W/2-u*5.5f,H-u*6.1f,u*11,u*1.7f,"✈ Fly to "+(mode==0?"China":"Japan"),"fly_country",0xFF0369A1);}
      else if(activeMission!=null)
        btn(c,W/2+u*4.6f,H-u*3.9f,u*3.9f,u*1.6f,"✖ Mission","mission_abandon",0xFF334155);
    }
    public boolean onTouchEvent(MotionEvent e){tick();
      int act=e.getActionMasked(),idx=e.getActionIndex();
      float x=e.getX(idx),y=e.getY(idx);int id=e.getPointerId(idx);
      if(act==MotionEvent.ACTION_DOWN||act==MotionEvent.ACTION_POINTER_DOWN){
        // buttons first (reverse = topmost)
        for(int i=btns.size()-1;i>=0;i--){Btn b=btns.get(i);
          if(b.r.contains(x,y)){held.add(b.act);
            if(b.act.equals("pedal_gas"))gas=true;else if(b.act.equals("pedal_brake"))brake=true;
            else if(b.act.equals("steer_left"))steerL=true;else if(b.act.equals("steer_right"))steerR=true;
            else if(b.act.equals("story_next")){storyScroll=Math.min(6,storyScroll+6);invalidate();}
            else if(b.act.equals("story_prev")){storyScroll=Math.max(0,storyScroll-6);invalidate();}
            else action(b.act);
            return true;}}
        if(screen==S_GAME){if(x<W*0.42f&&y>H*0.45f){joyId=id;updateJoy(x,y);}
          else{camId=id;lastCamX=x;lastCamY=y;}}
      }else if(act==MotionEvent.ACTION_MOVE){
        for(int i=0;i<e.getPointerCount();i++){int pid=e.getPointerId(i);
          if(pid==joyId)updateJoy(e.getX(i),e.getY(i));
          else if(pid==camId){float dx=e.getX(i)-lastCamX,dy=e.getY(i)-lastCamY;lastCamX=e.getX(i);lastCamY=e.getY(i);
            pyaw+=dx*0.0045*sens;pitch+=(invertY?-dy:dy)*0.0035*sens;
            pitch=WorldData.clamp(pitch,-0.15,1.1);if(driving)carYaw=pyaw;}}
      }else if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_POINTER_UP||act==MotionEvent.ACTION_CANCEL){
        if(id==joyId){joyId=-1;joyX=joyY=0;}if(id==camId)camId=-1;
        gas=brake=steerL=steerR=false;held.clear();}
      invalidate();return true;}
    void updateJoy(float x,float y){joyX=(float)WorldData.clamp((x-joyCx)/(u*2.4f),-1,1);
      joyY=(float)WorldData.clamp((y-joyCy)/(u*2.4f),-1,1);}
  }

  // ================= OpenGL ES 2 renderer =================
  class GLView extends GLSurfaceView{GLView(Context c){super(c);}}
  class Renderer implements GLSurfaceView.Renderer{
    // v2.0 graphics: OpenGL ES 3, CC0 texture atlas (assets/atlas.png, see TEXTURES.md),
    // directional shadow mapping, sky dome, HDR-ish post (ACES+bloom+FXAA-lite+vignette).
    // Texture tiles (4x4 atlas): 0 asphalt 1 concrete 2 plaster 3 brick 4 wood planks
    // 5 roof tiles 6 stone wall 7 grass 8 sand 9 dirt 10 metal 11 wood floor 12 marble
    // 13 corrugated 14 foliage alpha 15 cherry alpha
    static final int T_ASPHALT=0,T_CONCRETE=1,T_PLASTER=2,T_BRICK=3,T_WOOD=4,T_ROOF=5,
      T_STONE=6,T_GRASS=7,T_SAND=8,T_DIRT=9,T_METAL=10,T_FLOOR=11,T_MARBLE=12,T_CORR=13,
      T_LEAF=14,T_CHERRY=15,T_COBBLE=16,T_ROCK=17,T_SNOW=18,T_GRAVEL=19,T_WOODFLOOR=20,
      T_BAMBOO=21,T_CONCWALL=22,T_SHOJI=23;
    // metres covered by one texture tile repeat (real-size surface scale)
    final float[] TEX_SCALE={7f,5f,6f,4.5f,4f,3.2f,5f,5f,8f,6f,4f,5f,6f,4f,3.4f,3.4f,4f,9f,7f,5f,4.5f,3.6f,6f,3f};
    int curTex=-1; float curRough=0.88f;
    int prog,depthProg,skyProg,postProg,brightProg,blurProg,modelProg;
    int diffArray=0,normArray=0,skyDayTex=0,skyDuskTex=0,skyNightTex=0;
    boolean packTexOn=false,skyOn=false;
    long lastFrameNs=0,lastDynMs=0; double fpsEma=60;
    final class GltfModel{FloatBuffer vb;IntBuffer ib;int count,tex;float scale=1,baseY=0;}
    final java.util.Map<String,GltfModel> models=new HashMap<>();
    int atlasTex=0,shadowTex=0,shadowFbo=0,sceneTex=0,sceneDepth=0,sceneFbo=0;
    int bloomTexA=0,bloomTexB=0,bloomFboA=0,bloomFboB=0,fboW=0,fboH=0;
    boolean hdrFbo=false;
    float[] proj=new float[16],view=new float[16],mvp=new float[16];
    float[] lightView=new float[16],lightProj=new float[16],lightMvp=new float[16];
    float[] verts=new float[850000*14];int vn=0;FloatBuffer buf;
    int vw,vh; long start=System.currentTimeMillis();
    final String VS="#version 300 es\n"+
      "layout(location=0) in vec3 aPos;layout(location=1) in vec3 aCol;layout(location=2) in vec3 aNorm;"+
      "layout(location=3) in vec2 aUv;layout(location=4) in float aType;layout(location=5) in float aTex;"+
      "layout(location=6) in float aRough;uniform mat4 uMVP;uniform mat4 uLightMVP;uniform float uTime;"+
      "out vec3 vCol;out vec3 vNorm;out vec3 vPos;out vec2 vUv;out float vType;out float vTex;out float vRough;out vec4 vShadow;"+
      "void main(){vec3 p=aPos;"+
      "if(aType>2.5&&aType<3.5){float s=sin(uTime*1.7+p.x*0.08+p.z*0.06)*0.13*max(0.0,p.y-1.0);p.x+=s;p.z+=s*0.6;}"+
      "if(aType>5.5&&aType<6.5){p.x+=sin(uTime*3.0+p.y*2.0+p.z)*0.18;}"+
      "vCol=aCol;vNorm=aNorm;vPos=p;vUv=aUv;vType=aType;vTex=aTex;vRough=aRough;"+
      "vShadow=uLightMVP*vec4(p,1.0);gl_Position=uMVP*vec4(p,1.0);}";
    final String FS="#version 300 es\nprecision highp float;"+
      "in vec3 vCol;in vec3 vNorm;in vec3 vPos;in vec2 vUv;in float vType;in float vTex;in float vRough;in vec4 vShadow;"+
      "uniform vec3 uSun;uniform vec3 uSunCol;uniform vec3 uSkyAmb;uniform vec3 uGndAmb;"+
      "uniform vec3 uFogCol;uniform vec2 uFogDist;uniform float uTime;uniform vec3 uCam;uniform vec3 uGrade;"+
      "uniform sampler2D uAtlas;uniform sampler2D uShadow;uniform float uShadowOn;uniform float uExposure;"+
      "uniform sampler2DArray uDiffArr;uniform sampler2DArray uNormArr;uniform float uPackOn;out vec4 frag;"+
      "vec2 tileUv(float tile,vec2 uv){float tx=mod(tile,4.0);float ty=floor(tile/4.0);"+
      "vec2 f=fract(uv);f=0.012+f*0.976;return vec2((tx+f.x)*0.25,(ty+1.0-f.y)*0.25);}"+
      "float shadowFac(){if(uShadowOn<0.5)return 1.0;vec3 sc=vShadow.xyz/vShadow.w*0.5+0.5;"+
      "if(sc.x<0.0||sc.x>1.0||sc.y<0.0||sc.y>1.0||sc.z>1.0)return 1.0;"+
      "float bias=max(0.0016*(1.0-max(dot(normalize(vNorm),normalize(uSun)),0.0)),0.00045);"+
      "float sum=0.0;vec2 texel=vec2(1.0/2048.0);"+
      "for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){"+
      "float d=texture(uShadow,sc.xy+vec2(float(i),float(j))*texel).r;"+
      "sum+=(sc.z-bias>d)?0.0:1.0;}return sum/9.0;}"+
      "void main(){vec3 n=normalize(vNorm);if(!gl_FrontFacing)n=-n;float rough=vRough;"+
      "vec3 albedo=vCol;float alpha=1.0;"+
      "if(vTex>-0.5){vec4 tx;float roughMap=-1.0;"+
      "if(uPackOn>0.5){tx=texture(uDiffArr,vec3(vUv,vTex));"+
      "vec4 nm=texture(uNormArr,vec3(vUv,vTex));roughMap=nm.a;"+
      "vec3 tn=nm.rgb*2.0-1.0;"+
      "vec3 q0=dFdx(vPos);vec3 q1=dFdy(vPos);vec2 st0=dFdx(vUv);vec2 st1=dFdy(vUv);"+
      "float det=st0.x*st1.y-st1.x*st0.y;"+
      "if(abs(det)>1e-9){vec3 tang=normalize((q0*st1.y-q1*st0.y)/det);"+
      "vec3 bitan=normalize(cross(n,tang));"+
      "n=normalize(tang*tn.x+bitan*tn.y+n*max(tn.z,0.15));}}"+
      "else if(vTex<15.5)tx=texture(uAtlas,tileUv(vTex,vUv));"+
      "else tx=vec4(vCol,1.0);"+
      "if(vTex>13.5&&vTex<15.5){if(tx.a<0.42)discard;alpha=1.0;albedo=tx.rgb*1.2;}"+
      "else{albedo=tx.rgb*mix(vec3(1.06),vCol*1.35,(vTex>6.5&&vTex<7.5)||(vTex>16.5&&vTex<18.5)?0.62:0.24);"+
      "if(vTex>16.5&&vTex<17.5)albedo=mix(albedo,vec3(dot(albedo,vec3(0.333)))*vec3(0.92,0.98,1.10),0.62);}"+
      "if(roughMap>=0.0)rough=mix(rough,roughMap,0.75);"+
      "if(uPackOn<0.5){float lum=dot(tx.rgb,vec3(0.333));"+
      "n=normalize(n+vec3(dFdx(lum),dFdy(lum),dFdx(lum))*1.2);}}"+
      "vec3 vd=normalize(uCam-vPos);"+
      // building windows overlay (type 1): framed glass, lit at dusk/night
      "if(vType>0.5&&vType<1.5&&abs(n.y)<0.55){vec2 g=vec2((vPos.x+vPos.z)/3.1,vPos.y/3.0);"+
      "vec2 f=fract(g);float win=step(0.30,f.x)*step(f.x,0.72)*step(0.38,f.y)*step(f.y,0.80);"+
      "float lit=step(0.5,fract(floor(g.x)*0.37+floor(g.y)*0.61));"+
      "float night=clamp(0.85-uSun.y*2.2,0.0,1.0);"+
      "vec3 glass=mix(vec3(0.10,0.16,0.22),vec3(1.7,1.1,0.55),lit*night);"+
      "glass+=vec3(0.35,0.45,0.55)*pow(1.0-max(dot(vd,n),0.0),2.0)*0.8;"+
      "albedo=mix(albedo,glass,win*0.92);rough=mix(rough,0.18,win);"+
      "float mull=step(f.x,0.05)+step(0.95,f.x)+step(f.y,0.06)+step(0.94,f.y);"+
      "albedo=mix(albedo,albedo*0.4,clamp(mull,0.0,1.0)*0.6);"+
      "float gf=step(0.82,fract(vPos.y/3.0))*step(vPos.y,3.4);"+
      "albedo=mix(albedo,vec3(0.16,0.26,0.34),gf*0.55);rough=mix(rough,0.15,gf);}"+
      // water (type 2): animated normal, fresnel sky reflection, sun glitter
      "if(vType>1.5&&vType<2.5){vec2 wp=vPos.xz;"+
      "vec3 wn=normalize(vec3(sin(wp.x*0.55+uTime*1.7)*0.16+sin(wp.x*1.7-uTime*2.3)*0.06,1.0,"+
      "cos(wp.y*0.48-uTime*1.4)*0.16+cos(wp.y*1.9+uTime*1.9)*0.06));n=wn;rough=0.07;"+
      "float fres=pow(1.0-max(dot(vd,n),0.0),3.0);"+
      "albedo=mix(albedo*0.85,mix(vec3(0.25,0.45,0.62),uFogCol,0.45),0.18+0.55*fres);alpha=0.82+0.16*fres;}"+
      "float diff=max(dot(n,normalize(uSun)),0.0);"+
      "float sh=(vType>4.5&&vType<5.5)?1.0:shadowFac();"+
      "float hemi=0.5+0.5*n.y;vec3 amb=mix(uGndAmb,uSkyAmb,hemi);"+
      "vec3 col=albedo*(amb+uSunCol*diff*sh);"+
      // GGX-ish specular
      "vec3 hv=normalize(normalize(uSun)+vd);float ndh=max(dot(n,hv),0.0);"+
      "float a2=rough*rough;float ggx=a2/(3.14159*pow(ndh*ndh*(a2-1.0)+1.0,2.0));"+
      "float fres2=0.04+0.96*pow(1.0-max(dot(vd,hv),0.0),5.0);"+
      "col+=uSunCol*ggx*fres2*diff*sh*0.55;"+
      "if(vType>4.5&&vType<5.5)col=albedo*(1.5+0.35*sin(uTime*2.4+vPos.x));"+ // emissive neon/signs
      "if(vType>8.5&&vType<9.5){float ca=sin(vPos.x*1.4+uTime*1.8)*sin(vPos.z*1.25-uTime*1.5);"+
      "col+=vec3(0.3,0.5,0.55)*pow(max(ca,0.0),3.0);sh=1.0;}"+
      "if(vType>6.5&&vType<7.5){float wear=0.8+0.2*sin(vPos.x*7.0)*sin(vPos.z*7.0);col=albedo*wear*(amb+uSunCol*diff*sh);}"+
      "if(vType>7.5&&vType<8.5){col=albedo*1.3;alpha=0.15;}"+
      // distance + height fog (aerial perspective)
      "float d=distance(uCam,vPos);float f=smoothstep(uFogDist.x,uFogDist.y,d);"+
      "float hf=exp(-max(vPos.y,0.0)*0.012)*0.25*smoothstep(60.0,700.0,d);"+
      "col=mix(col,uFogCol,clamp(f+hf,0.0,1.0)*alpha);"+
      "frag=vec4(col*uExposure,alpha);}";
    final String DEPTH_VS="#version 300 es\nlayout(location=0) in vec3 aPos;"+
      "layout(location=3) in vec2 aUv;layout(location=4) in float aType;layout(location=5) in float aTex;"+
      "uniform mat4 uLightMVP;uniform float uTime;out vec2 vUv;out float vTex;out float vType;"+
      "void main(){vec3 p=aPos;"+
      "if(aType>2.5&&aType<3.5){float s=sin(uTime*1.7+p.x*0.08+p.z*0.06)*0.13*max(0.0,p.y-1.0);p.x+=s;p.z+=s*0.6;}"+
      "vUv=aUv;vTex=aTex;vType=aType;gl_Position=uLightMVP*vec4(p,1.0);}";
    final String DEPTH_FS="#version 300 es\nprecision highp float;in vec2 vUv;in float vTex;in float vType;"+
      "uniform sampler2D uAtlas;"+
      "vec2 tileUv(float tile,vec2 uv){float tx=mod(tile,4.0);float ty=floor(tile/4.0);"+
      "vec2 f=fract(uv);f=0.012+f*0.976;return vec2((tx+f.x)*0.25,(ty+1.0-f.y)*0.25);}"+
      "void main(){if((vType>7.5&&vType<8.5)||vType>9.5)discard;"+
      "if(vTex>13.5&&vTex<15.5&&texture(uAtlas,tileUv(vTex,vUv)).a<0.5)discard;}";
    final String SKY_VS="#version 300 es\nlayout(location=0) in vec3 aPos;"+
      "uniform mat4 uInvVP;out vec3 vDir;"+
      "void main(){vec4 wp=uInvVP*vec4(aPos.xy,1.0,1.0);vDir=wp.xyz/wp.w;"+
      "gl_Position=vec4(aPos.xy,0.99999,1.0);}";
    final String SKY_FS="#version 300 es\nprecision highp float;in vec3 vDir;"+
      "uniform vec3 uSun;uniform vec3 uCam;uniform float uTime;uniform vec3 uFogCol;out vec4 frag;"+
      "uniform sampler2D uSkyDay;uniform sampler2D uSkyDusk;uniform sampler2D uSkyNight;uniform float uSkyOn;"+
      "float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}"+
      "float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);"+
      "return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);}"+
      "float fbm(vec2 p){float v=0.0,a=0.55;for(int i=0;i<5;i++){v+=a*noise(p);p*=2.13;a*=0.52;}return v;}"+
      "void main(){vec3 dir=normalize(vDir-uCam);vec3 sun=normalize(uSun);"+
      "float h=clamp(dir.y,-1.0,1.0);float sunH=clamp(sun.y,-0.25,1.0);"+
      "vec3 zen=mix(vec3(0.05,0.10,0.30),vec3(0.16,0.38,0.78),smoothstep(-0.05,0.55,sunH));"+
      "vec3 hor=mix(vec3(0.10,0.10,0.18),vec3(0.72,0.82,0.92),smoothstep(-0.05,0.5,sunH));"+
      "float warm=pow(max(dot(dir,sun),0.0),3.0)*smoothstep(0.45,0.02,abs(sunH-0.08));"+
      "hor=mix(hor,vec3(1.05,0.52,0.26),warm*0.85);"+
       "vec3 col=mix(hor,zen,pow(clamp(h,0.0,1.0),0.55));"+
      "if(uSkyOn>0.5){vec2 equi=vec2(atan(dir.z,dir.x)/6.28318+0.5,acos(clamp(dir.y,-1.0,1.0))/3.14159);"+
      "vec3 sd=texture(uSkyDay,equi).rgb;vec3 sk=texture(uSkyDusk,equi).rgb;vec3 sn=texture(uSkyNight,equi).rgb;"+
      "vec3 skyTex=sunH>0.22?mix(sk,sd,smoothstep(0.22,0.55,sunH)):mix(sn,sk,smoothstep(-0.12,0.22,sunH));"+
      "col=mix(col,skyTex*1.05,smoothstep(-0.04,0.05,h));}"+
      "col=mix(col,uFogCol,smoothstep(0.06,-0.08,h));"+
      "float sd=max(dot(dir,sun),0.0);"+
      "col+=vec3(1.2,0.85,0.55)*pow(sd,350.0)*3.2;"+      // sun disc
      "col+=vec3(1.0,0.62,0.34)*pow(sd,18.0)*0.42;"+       // sun glow / god-ray halo
      "col+=vec3(0.9,0.75,0.6)*pow(sd,4.0)*0.10;"+
      // clouds: projected fbm, lit warm near sun
      "if(dir.y>0.012){vec2 cp=dir.xz/(dir.y+0.16)*1.35+vec2(uTime*0.006,uTime*0.0022);"+
      "float cl=fbm(cp*1.6);float cov=smoothstep(0.52,0.78,cl)*smoothstep(0.012,0.14,dir.y);"+
      "vec3 cloudCol=mix(vec3(0.42,0.46,0.55),vec3(1.06,1.02,0.98),smoothstep(-0.02,0.5,sunH));"+
      "cloudCol=mix(cloudCol,vec3(1.1,0.62,0.42),warm*0.7);"+
      "cloudCol*=0.78+0.4*fbm(cp*4.2+7.0);col=mix(col,cloudCol,cov*0.82);}"+
      // stars at night
      "float night=smoothstep(0.02,-0.14,sun.y);"+
      "if(night>0.0&&dir.y>0.0){vec2 sp=dir.xz/(dir.y+0.35)*90.0;"+
      "float st=step(0.9975,hash(floor(sp)))*night*smoothstep(0.0,0.25,dir.y);"+
      "col+=vec3(0.9,0.95,1.0)*st*(0.6+0.4*sin(uTime*3.0+hash(floor(sp))*40.0));}"+
      // moon
      "vec3 moonDir=normalize(vec3(-sun.x,0.55,-0.4));"+
      "col+=vec3(0.85,0.9,1.0)*smoothstep(0.9993,0.9997,max(dot(dir,moonDir),0.0))*night*1.4;"+
      "frag=vec4(col,1.0);}";
    final String POST_VS="#version 300 es\nlayout(location=0) in vec3 aPos;out vec2 vUv;"+
      "void main(){vUv=aPos.xy*0.5+0.5;gl_Position=vec4(aPos.xy,0.0,1.0);}";
    final String BRIGHT_FS="#version 300 es\nprecision highp float;in vec2 vUv;"+
      "uniform sampler2D uTex;out vec4 frag;"+
      "void main(){vec3 c=texture(uTex,vUv).rgb;float l=max(c.r,max(c.g,c.b));"+
      "frag=vec4(c*smoothstep(0.72,1.25,l),1.0);}";
    final String BLUR_FS="#version 300 es\nprecision highp float;in vec2 vUv;"+
      "uniform sampler2D uTex;uniform vec2 uDir;out vec4 frag;"+
      "void main(){vec3 c=texture(uTex,vUv).rgb*0.227;"+
      "c+=(texture(uTex,vUv+uDir*1.38).rgb+texture(uTex,vUv-uDir*1.38).rgb)*0.316;"+
      "c+=(texture(uTex,vUv+uDir*3.23).rgb+texture(uTex,vUv-uDir*3.23).rgb)*0.070;"+
      "frag=vec4(c,1.0);}";
    final String POST_FS="#version 300 es\nprecision highp float;in vec2 vUv;"+
      "uniform sampler2D uTex;uniform sampler2D uBloom;uniform vec2 uRes;uniform vec3 uGrade;out vec4 frag;"+
      "vec3 aces(vec3 x){return clamp(x*(2.51*x+0.03)/(x*(2.43*x+0.59)+0.14),0.0,1.0);}"+
      "void main(){vec2 px=1.0/uRes;"+
      // FXAA-lite: blend toward 3x3 average where luma contrast is high
      "vec3 c=texture(uTex,vUv).rgb;"+
      "vec3 n=texture(uTex,vUv+vec2(0.0,px.y)).rgb;vec3 s=texture(uTex,vUv-vec2(0.0,px.y)).rgb;"+
      "vec3 e=texture(uTex,vUv+vec2(px.x,0.0)).rgb;vec3 w=texture(uTex,vUv-vec2(px.x,0.0)).rgb;"+
      "float lc=dot(c,vec3(0.299,0.587,0.114));"+
      "float lmax=max(lc,max(max(dot(n,vec3(0.333)),dot(s,vec3(0.333))),max(dot(e,vec3(0.333)),dot(w,vec3(0.333)))));"+
      "float lmin=min(lc,min(min(dot(n,vec3(0.333)),dot(s,vec3(0.333))),min(dot(e,vec3(0.333)),dot(w,vec3(0.333)))));"+
      "float edge=clamp((lmax-lmin)*2.4,0.0,0.65);"+
      "c=mix(c,(n+s+e+w)*0.25,edge*0.55);"+
      "c+=texture(uBloom,vUv).rgb*(0.55+0.35*uGrade.x);"+
      "c*=1.12;vec3 mapped=aces(c);"+
      "float lum=dot(mapped,vec3(0.299,0.587,0.114));"+
      "mapped=mix(vec3(lum),mapped,1.0+0.14*uGrade.x);"+
      "vec2 q=vUv-0.5;mapped*=1.0-dot(q,q)*0.55;"+   // vignette
      "frag=vec4(pow(mapped,vec3(0.96)),1.0);}";
    float[] quadVerts={-1,-1,0, 1,-1,0, -1,1,0, 1,1,0};
    FloatBuffer quadBuf;
    public void onSurfaceCreated(GL10 gl,EGLConfig cfg){
      prog=makeProg(VS,FS);depthProg=makeProg(DEPTH_VS,DEPTH_FS);
      skyProg=makeProg(SKY_VS,SKY_FS);postProg=makeProg(POST_VS,POST_FS);
      brightProg=makeProg(POST_VS,BRIGHT_FS);blurProg=makeProg(POST_VS,BLUR_FS);
      GLES30.glEnable(GLES30.GL_DEPTH_TEST);
      buf=ByteBuffer.allocateDirect(verts.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
      quadBuf=ByteBuffer.allocateDirect(quadVerts.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
      quadBuf.put(quadVerts);quadBuf.position(0);
      atlasTex=loadAtlas();makeShadowFbo();
      modelProg=makeProg(MODEL_VS,MODEL_FS);
      try{loadPackTextures();loadPackSky();loadPackModels();}catch(Exception e){
        android.util.Log.e("SakuraJade","pack load: "+e.getMessage());}
      String ext=GLES30.glGetString(GLES30.GL_EXTENSIONS);
      hdrFbo=ext!=null&&ext.contains("GL_EXT_color_buffer_float");
    }
    int loadAtlas(){try{
      Bitmap bmp=BitmapFactory.decodeStream(getAssets().open("atlas.png"));
      int[] id=new int[1];GLES30.glGenTextures(1,id,0);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,id[0]);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MIN_FILTER,GLES30.GL_LINEAR_MIPMAP_LINEAR);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MAG_FILTER,GLES30.GL_LINEAR);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_S,GLES30.GL_CLAMP_TO_EDGE);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_T,GLES30.GL_CLAMP_TO_EDGE);
      float[] aniso=new float[1];
      GLES30.glGetFloatv(0x84FF,aniso,0); // GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT
      if(aniso[0]>1)GLES30.glTexParameterf(GLES30.GL_TEXTURE_2D,0x84FE,Math.min(8f,aniso[0]));
      GLUtils.texImage2D(GLES30.GL_TEXTURE_2D,0,bmp,0);
      GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D);bmp.recycle();
      return id[0];}catch(Exception e){return 0;}}
    void makeShadowFbo(){
      int[] id=new int[1];GLES30.glGenTextures(1,id,0);shadowTex=id[0];
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,shadowTex);
      GLES30.glTexImage2D(GLES30.GL_TEXTURE_2D,0,GLES30.GL_DEPTH_COMPONENT24,2048,2048,0,
        GLES30.GL_DEPTH_COMPONENT,GLES30.GL_UNSIGNED_INT,null);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MIN_FILTER,GLES30.GL_NEAREST);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MAG_FILTER,GLES30.GL_NEAREST);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_S,GLES30.GL_CLAMP_TO_EDGE);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_T,GLES30.GL_CLAMP_TO_EDGE);
      int[] fb=new int[1];GLES30.glGenFramebuffers(1,fb,0);shadowFbo=fb[0];
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,shadowFbo);
      GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER,GLES30.GL_DEPTH_ATTACHMENT,
        GLES30.GL_TEXTURE_2D,shadowTex,0);
      GLES30.glDrawBuffers(1,new int[]{GLES30.GL_NONE},0);
      GLES30.glReadBuffer(GLES30.GL_NONE);
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,0);}
    int makeColorFbo(int w,int h,boolean hdr,int[] texOut){
      int[] id=new int[1];GLES30.glGenTextures(1,id,0);texOut[0]=id[0];
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,id[0]);
      if(hdr)GLES30.glTexImage2D(GLES30.GL_TEXTURE_2D,0,GLES30.GL_RGBA16F,w,h,0,
        GLES30.GL_RGBA,GLES30.GL_HALF_FLOAT,null);
      else GLES30.glTexImage2D(GLES30.GL_TEXTURE_2D,0,GLES30.GL_RGBA8,w,h,0,
        GLES30.GL_RGBA,GLES30.GL_UNSIGNED_BYTE,null);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MIN_FILTER,GLES30.GL_LINEAR);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MAG_FILTER,GLES30.GL_LINEAR);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_S,GLES30.GL_CLAMP_TO_EDGE);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_T,GLES30.GL_CLAMP_TO_EDGE);
      int[] fb=new int[1];GLES30.glGenFramebuffers(1,fb,0);
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,fb[0]);
      GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER,GLES30.GL_COLOR_ATTACHMENT0,
        GLES30.GL_TEXTURE_2D,id[0],0);
      return fb[0];}

    // ===== v3 asset pack loading (CC0 textures / sky / glTF models) =====
    final String MODEL_VS="#version 300 es\n"+
      "layout(location=0) in vec3 aPos;layout(location=1) in vec3 aNorm;layout(location=2) in vec2 aUv;"+
      "uniform mat4 uMVP;uniform mat4 uModel;out vec3 vPos;out vec3 vNorm;out vec2 vUv;"+
      "void main(){vec4 wp=uModel*vec4(aPos,1.0);vPos=wp.xyz;"+
      "vNorm=mat3(uModel)*aNorm;vUv=aUv;gl_Position=uMVP*wp;}";
    final String MODEL_FS="#version 300 es\nprecision highp float;"+
      "in vec3 vPos;in vec3 vNorm;in vec2 vUv;"+
      "uniform sampler2D uTex;uniform float uHasTex;uniform vec3 uSun;uniform vec3 uSunCol;"+
      "uniform vec3 uSkyAmb;uniform vec3 uFogCol;uniform vec2 uFogDist;uniform vec3 uCam;out vec4 frag;"+
      "void main(){vec4 tx=uHasTex>0.5?texture(uTex,vUv):vec4(0.75,0.72,0.68,1.0);"+
      "if(tx.a<0.35)discard;vec3 n=normalize(vNorm);if(!gl_FrontFacing)n=-n;"+
      "float diff=max(dot(n,normalize(uSun)),0.0);"+
      "vec3 col=tx.rgb*(uSkyAmb+uSunCol*diff);"+
      "vec3 vd=normalize(uCam-vPos);vec3 hv=normalize(normalize(uSun)+vd);"+
      "col+=uSunCol*pow(max(dot(n,hv),0.0),42.0)*0.18*diff;"+
      "float d=distance(uCam,vPos);col=mix(col,uFogCol,smoothstep(uFogDist.x,uFogDist.y,d));"+
      "frag=vec4(col,1.0);}";
    java.io.File findPackFile(String pack,String sub){
      java.io.File a=new java.io.File(packDir(),pack+"/"+sub);
      if(a.exists())return a;
      java.io.File b=new java.io.File(packDir(),sub);
      return b.exists()?b:a;}
    Bitmap decodeScaled(java.io.File f,int maxDim){
      BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
      BitmapFactory.decodeFile(f.getAbsolutePath(),o);
      int sample=1;while(Math.max(o.outWidth,o.outHeight)/sample>maxDim)sample*=2;
      BitmapFactory.Options o2=new BitmapFactory.Options();o2.inSampleSize=sample;
      Bitmap bmp=BitmapFactory.decodeFile(f.getAbsolutePath(),o2);
      if(bmp!=null&&(bmp.getWidth()!=maxDim||bmp.getHeight()!=maxDim)){
        Bitmap sc=Bitmap.createScaledBitmap(bmp,maxDim,maxDim,true);
        if(sc!=bmp)bmp.recycle();bmp=sc;}
      return bmp;}
    void texSubImage3D(int layer,Bitmap bmp){
      int w=bmp.getWidth(),h=bmp.getHeight();
      int[] pix=new int[w*h];bmp.getPixels(pix,0,w,0,0,w,h);
      ByteBuffer bb=ByteBuffer.allocateDirect(w*h*4).order(ByteOrder.nativeOrder());
      for(int c:pix){bb.put((byte)((c>>16)&255));bb.put((byte)((c>>8)&255));
        bb.put((byte)(c&255));bb.put((byte)((c>>24)&255));}
      bb.position(0);
      GLES30.glTexSubImage3D(GLES30.GL_TEXTURE_2D_ARRAY,0,0,0,layer,w,h,1,
        GLES30.GL_RGBA,GLES30.GL_UNSIGNED_BYTE,bb);}
    void loadPackTextures(){
      if(!packInstalled("tex"))return;
      String[] names={"asphalt","concrete","plaster","brick","wood","roof","stone","grass",
        "sand","dirt","metal","tatami","marble","corrugated","foliage","cherry","cobble","rock",
        "snow","gravel","woodfloor","bamboo","concretewall","shoji"};
      int layers=24,diffSize=2048,normSize=1024;
      int[] ids=new int[2];GLES30.glGenTextures(2,ids,0);
      diffArray=ids[0];normArray=ids[1];
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D_ARRAY,diffArray);
      GLES30.glTexStorage3D(GLES30.GL_TEXTURE_2D_ARRAY,1,GLES30.GL_RGBA8,diffSize,diffSize,layers);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D_ARRAY,normArray);
      GLES30.glTexStorage3D(GLES30.GL_TEXTURE_2D_ARRAY,1,GLES30.GL_RGBA8,normSize,normSize,layers);
      int loaded=0;
      for(int i=0;i<layers;i++){
        String base="tex/"+i+"_"+names[i];
        java.io.File df=findPackFile("tex",base+"_diff.jpg");
        if(!df.exists())df=findPackFile("tex",base+"_diff.png");
        java.io.File nf=findPackFile("tex",base+"_nor.jpg");
        java.io.File rf=findPackFile("tex",base+"_rough.jpg");
        if(!df.exists())continue;
        Bitmap db=decodeScaled(df,diffSize);
        if(db!=null){GLES30.glBindTexture(GLES30.GL_TEXTURE_2D_ARRAY,diffArray);
          texSubImage3D(i,db);
          db.recycle();loaded++;}
        Bitmap nb=nf.exists()?decodeScaled(nf,normSize):null;
        Bitmap rb=rf.exists()?decodeScaled(rf,normSize):null;
        if(nb!=null){
          if(rb!=null){ // pack roughness into normal alpha
            int w=nb.getWidth(),h=nb.getHeight();
            int[] np=new int[w*h],rp=new int[w*h];
            nb.getPixels(np,0,w,0,0,w,h);rb.getPixels(rp,0,w,0,0,w,h);
            for(int k=0;k<np.length;k++)np[k]=(rp[k]&0xFF0000)|(np[k]&0x00FFFFFF);
            nb.setPixels(np,0,w,0,0,w,h);rb.recycle();}
          GLES30.glBindTexture(GLES30.GL_TEXTURE_2D_ARRAY,normArray);
          texSubImage3D(i,nb);nb.recycle();}
      }
      for(int id:new int[]{diffArray,normArray}){
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D_ARRAY,id);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D_ARRAY,GLES30.GL_TEXTURE_MIN_FILTER,GLES30.GL_LINEAR_MIPMAP_LINEAR);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D_ARRAY,GLES30.GL_TEXTURE_MAG_FILTER,GLES30.GL_LINEAR);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D_ARRAY,GLES30.GL_TEXTURE_WRAP_S,GLES30.GL_REPEAT);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D_ARRAY,GLES30.GL_TEXTURE_WRAP_T,GLES30.GL_REPEAT);
        GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D_ARRAY);}
      packTexOn=loaded>=16;
      android.util.Log.i("SakuraJade","pack textures loaded: "+loaded+"/24");}
    int loadSkyTex(String name){
      java.io.File f=findPackFile("tex","tex/"+name);
      if(!f.exists())f=findPackFile("tex",name);
      if(!f.exists())return 0;
      Bitmap bmp=BitmapFactory.decodeFile(f.getAbsolutePath());
      if(bmp==null)return 0;
      int[] id=new int[1];GLES30.glGenTextures(1,id,0);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,id[0]);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MIN_FILTER,GLES30.GL_LINEAR);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MAG_FILTER,GLES30.GL_LINEAR);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_S,GLES30.GL_REPEAT);
      GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_T,GLES30.GL_CLAMP_TO_EDGE);
      GLUtils.texImage2D(GLES30.GL_TEXTURE_2D,0,bmp,0);bmp.recycle();
      return id[0];}
    void loadPackSky(){
      if(!packInstalled("tex"))return;
      skyDayTex=loadSkyTex("sky_day.jpg");skyDuskTex=loadSkyTex("sky_dusk.jpg");
      skyNightTex=loadSkyTex("sky_night.jpg");
      skyOn=skyDayTex!=0&&skyDuskTex!=0&&skyNightTex!=0;}
    // --- minimal glTF loader (static meshes, external bin + images) ---
    byte[] readAll(java.io.File f)throws Exception{
      java.io.ByteArrayOutputStream o=new java.io.ByteArrayOutputStream();
      java.io.InputStream in=new java.io.FileInputStream(f);byte[] b=new byte[65536];int n;
      while((n=in.read(b))>0)o.write(b,0,n);in.close();return o.toByteArray();}
    GltfModel loadGltf(java.io.File dir,String name,float targetH){
      try{
        java.io.File gf=new java.io.File(dir,name+".gltf");
        if(!gf.exists()){java.io.File[] fs=dir.listFiles((d,n)->n.endsWith(".gltf"));
          if(fs==null||fs.length==0)return null;gf=fs[0];}
        org.json.JSONObject root=new org.json.JSONObject(new String(readAll(gf),"UTF-8"));
        org.json.JSONArray buffers=root.getJSONArray("buffers");
        byte[][] bufs=new byte[buffers.length()][];
        for(int i=0;i<buffers.length();i++){
          String uri=buffers.getJSONObject(i).optString("uri","");
          bufs[i]=readAll(new java.io.File(dir,java.net.URLDecoder.decode(uri,"UTF-8")));}
        org.json.JSONArray views=root.getJSONArray("bufferViews");
        org.json.JSONArray accs=root.getJSONArray("accessors");
        org.json.JSONArray meshes=root.getJSONArray("meshes");
        org.json.JSONArray mats=root.optJSONArray("materials");
        org.json.JSONArray images=root.optJSONArray("images");
        org.json.JSONArray textures=root.optJSONArray("textures");
        // collect all primitives into one interleaved buffer (pos3 norm3 uv2)
        java.util.ArrayList<Float> vertsL=new java.util.ArrayList<>();
        java.util.ArrayList<Integer> idxL=new java.util.ArrayList<>();
        int texId=0;float minY=1e9f,maxY=-1e9f;
        for(int mi=0;mi<meshes.length();mi++){
          org.json.JSONArray prims=meshes.getJSONObject(mi).getJSONArray("primitives");
          for(int pi=0;pi<prims.length();pi++){
            org.json.JSONObject prim=prims.getJSONObject(pi);
            org.json.JSONObject at=prim.getJSONObject("attributes");
            float[] pos=readAccessor(accs,views,bufs,at.getInt("POSITION"),3);
            float[] nor=at.has("NORMAL")?readAccessor(accs,views,bufs,at.getInt("NORMAL"),3):null;
            float[] uv=at.has("TEXCOORD_0")?readAccessor(accs,views,bufs,at.getInt("TEXCOORD_0"),2):null;
            int vc=pos.length/3;
            for(int vi=0;vi<vc;vi++){minY=Math.min(minY,pos[vi*3+1]);maxY=Math.max(maxY,pos[vi*3+1]);}
            int[] idx;
            if(prim.has("indices"))idx=readIndices(accs,views,bufs,prim.getInt("indices"));
            else{idx=new int[vc];for(int vi=0;vi<vc;vi++)idx[vi]=vi;}
            // LOD decimation: cap ~140k triangles per model so huge CC0 trees
            // (pine = 17M tris) stay phone-safe; kept triangles remapped only.
            int tris=idx.length/3;int step=Math.max(1,(tris+139999)/140000);
            java.util.HashMap<Integer,Integer> remap=new java.util.HashMap<>();
            for(int ti=0;ti<tris;ti+=step)for(int k=0;k<3;k++){
              int vi=idx[ti*3+k];
              Integer mapped=remap.get(vi);
              if(mapped==null){mapped=vertsL.size()/8;remap.put(vi,mapped);
                vertsL.add(pos[vi*3]);vertsL.add(pos[vi*3+1]);vertsL.add(pos[vi*3+2]);
                if(nor!=null){vertsL.add(nor[vi*3]);vertsL.add(nor[vi*3+1]);vertsL.add(nor[vi*3+2]);}
                else{vertsL.add(0f);vertsL.add(1f);vertsL.add(0f);}
                if(uv!=null){vertsL.add(uv[vi*2]);vertsL.add(uv[vi*2+1]);}
                else{vertsL.add(0f);vertsL.add(0f);}}
              idxL.add(mapped);}
            if(texId==0&&prim.has("material")&&mats!=null&&images!=null&&textures!=null){
              org.json.JSONObject mat=mats.getJSONObject(prim.getInt("material"));
              org.json.JSONObject pbr=mat.optJSONObject("pbrMetallicRoughness");
              if(pbr!=null&&pbr.has("baseColorTexture")){
                int ti=pbr.getJSONObject("baseColorTexture").getInt("index");
                int src=textures.getJSONObject(ti).getInt("source");
                String uri=images.getJSONObject(src).optString("uri","");
                java.io.File img=new java.io.File(dir,java.net.URLDecoder.decode(uri,"UTF-8"));
                if(img.exists()){
                  Bitmap bmp=decodeScaled(img,1024);
                  if(bmp!=null){int[] id=new int[1];GLES30.glGenTextures(1,id,0);
                    GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,id[0]);
                    GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MIN_FILTER,GLES30.GL_LINEAR_MIPMAP_LINEAR);
                    GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_MAG_FILTER,GLES30.GL_LINEAR);
                    GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_S,GLES30.GL_REPEAT);
                    GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D,GLES30.GL_TEXTURE_WRAP_T,GLES30.GL_REPEAT);
                    GLUtils.texImage2D(GLES30.GL_TEXTURE_2D,0,bmp,0);
                    GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D);
                    bmp.recycle();texId=id[0];}}}}
          }}
        if(idxL.isEmpty())return null;
        GltfModel m=new GltfModel();
        float[] va=new float[vertsL.size()];
        for(int i=0;i<va.length;i++)va[i]=vertsL.get(i);
        m.vb=ByteBuffer.allocateDirect(va.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        m.vb.put(va);m.vb.position(0);
        int[] ia=new int[idxL.size()];
        for(int i=0;i<ia.length;i++)ia[i]=idxL.get(i);
        m.ib=ByteBuffer.allocateDirect(ia.length*4).order(ByteOrder.nativeOrder()).asIntBuffer();
        m.ib.put(ia);m.ib.position(0);
        m.count=ia.length;m.tex=texId;
        float h=Math.max(0.01f,maxY-minY);
        m.scale=targetH/h;m.baseY=-minY*m.scale;
        return m;
      }catch(Exception e){android.util.Log.e("SakuraJade","gltf "+name+": "+e.getMessage());return null;}}
    float[] readAccessor(org.json.JSONArray accs,org.json.JSONArray views,byte[][] bufs,int ai,int comps)throws Exception{
      org.json.JSONObject acc=accs.getJSONObject(ai);
      org.json.JSONObject view=views.getJSONObject(acc.getInt("bufferView"));
      byte[] buf=bufs[view.getInt("buffer")];
      int off=view.optInt("byteOffset",0)+acc.optInt("byteOffset",0);
      int stride=view.optInt("byteStride",comps*4);
      int count=acc.getInt("count");float[] out=new float[count*comps];
      java.nio.ByteBuffer bb=java.nio.ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN);
      for(int i=0;i<count;i++)for(int c=0;c<comps;c++)
        out[i*comps+c]=bb.getFloat(off+i*stride+c*4);
      return out;}
    int[] readIndices(org.json.JSONArray accs,org.json.JSONArray views,byte[][] bufs,int ai)throws Exception{
      org.json.JSONObject acc=accs.getJSONObject(ai);
      org.json.JSONObject view=views.getJSONObject(acc.getInt("bufferView"));
      byte[] buf=bufs[view.getInt("buffer")];
      int off=view.optInt("byteOffset",0)+acc.optInt("byteOffset",0);
      int count=acc.getInt("count");int type=acc.getInt("componentType");
      int[] out=new int[count];
      java.nio.ByteBuffer bb=java.nio.ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN);
      for(int i=0;i<count;i++){
        if(type==5121)out[i]=buf[off+i]&255;
        else if(type==5123)out[i]=bb.getShort(off+i*2)&65535;
        else out[i]=bb.getInt(off+i*4);}
      return out;}
    void loadPackModels(){
      if(!packInstalled("models"))return;
      Object[][] defs={{"pine_tree_01",14f},{"fir_tree_01",13f},{"island_tree_01",9f},
        {"jacaranda_tree",10f},{"tree_small_02",5f},{"street_lamp_01",5.5f},
        {"street_lamp_02",5.5f},{"painted_wooden_bench",1.0f},{"coast_rocks_01",2.2f},
        {"rock_moss_set_01",1.8f},{"grass_medium_01",0.7f},{"flower_gazania",0.45f},
        {"chinese_armchair",1.05f},{"chinese_tea_table",0.75f},{"wooden_lantern_01",1.6f},
        {"korean_public_payphone_01",2.3f},{"fire_hydrant",0.8f},{"metal_trash_can",0.95f},
        {"wooden_crate_01",0.8f},{"wine_barrel_01",1.0f},{"planter_box_01",0.7f},
        {"outdoor_table_chair_set_01",1.1f},{"covered_car",1.55f},{"potted_plant_01",1.1f}};
      for(Object[] d:defs){
        String name=(String)d[0];
        java.io.File dir=findPackFile("models","models/"+name);
        if(!dir.exists())dir=new java.io.File(packDir(),"models/"+name);
        if(!dir.exists())continue;
        GltfModel m=loadGltf(dir,name,(Float)d[1]);
        if(m!=null)models.put(name,m);}
      android.util.Log.i("SakuraJade","pack models loaded: "+models.size());}
    void drawModel(String name,double x,double y,double z,double yaw,double scl,
        float[] sun,float[] sunCol,float[] skyAmb,float[] fogCol,float fogFar,double cx,double cy,double cz){
      GltfModel m=models.get(name);if(m==null)return;
      float[] model=new float[16];
      android.opengl.Matrix.setIdentityM(model,0);
      android.opengl.Matrix.translateM(model,0,(float)x,(float)(y+m.baseY*scl),(float)z);
      android.opengl.Matrix.rotateM(model,0,(float)Math.toDegrees(yaw),0,1,0);
      float sc=m.scale*(float)scl;
      android.opengl.Matrix.scaleM(model,0,sc,sc,sc);
      GLES30.glUniformMatrix4fv(uni(modelProg,"uModel"),1,false,model,0);
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,m.tex);
      GLES30.glUniform1i(uni(modelProg,"uTex"),0);
      GLES30.glUniform1f(uni(modelProg,"uHasTex"),m.tex!=0?1f:0f);
      m.vb.position(0);GLES30.glEnableVertexAttribArray(0);
      GLES30.glVertexAttribPointer(0,3,GLES30.GL_FLOAT,false,32,m.vb);
      m.vb.position(3);GLES30.glEnableVertexAttribArray(1);
      GLES30.glVertexAttribPointer(1,3,GLES30.GL_FLOAT,false,32,m.vb);
      m.vb.position(6);GLES30.glEnableVertexAttribArray(2);
      GLES30.glVertexAttribPointer(2,2,GLES30.GL_FLOAT,false,32,m.vb);
      GLES30.glDrawElements(GLES30.GL_TRIANGLES,m.count,GLES30.GL_UNSIGNED_INT,m.ib);}
    void drawPackModels(double t,double cx,double cy,double cz,float[] sun,float[] sunCol,
        float[] skyAmb,float[] fogCol,float fogFar){
      if(models.isEmpty()||inside)return;
      GLES30.glUseProgram(modelProg);
      GLES30.glUniformMatrix4fv(uni(modelProg,"uMVP"),1,false,mvp,0);
      GLES30.glUniform3f(uni(modelProg,"uSun"),sun[0],sun[1],sun[2]);
      GLES30.glUniform3f(uni(modelProg,"uSunCol"),sunCol[0],sunCol[1],sunCol[2]);
      GLES30.glUniform3f(uni(modelProg,"uSkyAmb"),skyAmb[0],skyAmb[1],skyAmb[2]);
      GLES30.glUniform3f(uni(modelProg,"uFogCol"),fogCol[0],fogCol[1],fogCol[2]);
      GLES30.glUniform2f(uni(modelProg,"uFogDist"),fogFar*0.32f,fogFar);
      GLES30.glUniform3f(uni(modelProg,"uCam"),(float)cx,(float)cy,(float)cz);
      int vd=Math.min(viewDist(),520);
      WorldData.Region here=nearestRegion();
      // deterministic scatter around current region, distance-culled (LOD)
      String[] trees={"pine_tree_01","fir_tree_01","island_tree_01","jacaranda_tree","tree_small_02"};
      for(int i=0;i<20;i++){
        double hx=hash(i*17+here.name.length()*131,3),hz=hash(i*29+7,5);
        double x=here.x+(hx-0.5)*1050,z=here.z+(hz-0.5)*1050;
        if(!near(x,z,vd))continue;
        if(Math.abs(z-(here.z+70))<26||Math.abs(x-here.x)<26)continue; // keep roads clear
        drawModel(trees[i%trees.length],x,0,z,hx*6.28,0.85+hz*0.5,sun,sunCol,skyAmb,fogCol,fogFar,cx,cy,cz);}
      for(int i=0;i<10;i++){ // street lamps along main street
        double x=here.x-360+i*80;
        if(near(x,here.z+60,vd))drawModel(i%2==0?"street_lamp_01":"street_lamp_02",
          x,0,here.z+60,Math.PI,1,sun,sunCol,skyAmb,fogCol,fogFar,cx,cy,cz);
        if(near(x,here.z+80,vd))drawModel(i%2==0?"street_lamp_02":"street_lamp_01",
          x,0,here.z+80,0,1,sun,sunCol,skyAmb,fogCol,fogFar,cx,cy,cz);}
      Object[][] props={{"painted_wooden_bench",-90,86},{"painted_wooden_bench",120,54},
        {"wooden_lantern_01",-46,54},{"wooden_lantern_01",46,86},
        {"korean_public_payphone_01",-160,56},{"fire_hydrant",-64,58},
        {"metal_trash_can",70,84},{"metal_trash_can",-120,56},
        {"wooden_crate_01",190,96},{"wine_barrel_01",196,100},{"planter_box_01",-30,54},
        {"planter_box_01",30,86},{"outdoor_table_chair_set_01",-210,110},
        {"covered_car",240,96},{"potted_plant_01",-16,54},{"coast_rocks_01",300,180},
        {"rock_moss_set_01",-320,-200},{"chinese_armchair",150,110},
        {"chinese_tea_table",154,112}};
      for(Object[] pr:props){
        double x=here.x+(Integer)pr[1],z=here.z+(Integer)pr[2];
        if(near(x,z,vd))drawModel((String)pr[0],x,0,z,hash((Integer)pr[1],9)*6.28,1,
          sun,sunCol,skyAmb,fogCol,fogFar,cx,cy,cz);}
      for(int i=0;i<36;i++){ // grass tufts + flowers near player
        double hx=hash(i*41+3,13),hz=hash(i*53+11,17);
        double x=px+(hx-0.5)*150,z=pz+(hz-0.5)*150;
        if(Math.abs(z-(here.z+70))<16)continue;
        drawModel(i%3==0?"flower_gazania":"grass_medium_01",x,0,z,hx*6.28,0.8+hz*0.7,
          sun,sunCol,skyAmb,fogCol,fogFar,cx,cy,cz);}
    }

    void ensureFbos(int w,int h){
      if(w==fboW&&h==fboH&&sceneFbo!=0)return;
      int[] del={sceneTex,sceneDepth,bloomTexA,bloomTexB};
      GLES30.glDeleteTextures(4,del,0);
      int[] delf={sceneFbo,bloomFboA,bloomFboB};GLES30.glDeleteFramebuffers(3,delf,0);
      fboW=w;fboH=h;int[] t=new int[1];
      sceneFbo=makeColorFbo(w,h,hdrFbo,t);sceneTex=t[0];
      int[] rb=new int[1];GLES30.glGenRenderbuffers(1,rb,0);sceneDepth=rb[0];
      GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER,sceneDepth);
      GLES30.glRenderbufferStorage(GLES30.GL_RENDERBUFFER,GLES30.GL_DEPTH_COMPONENT24,w,h);
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,sceneFbo);
      GLES30.glFramebufferRenderbuffer(GLES30.GL_FRAMEBUFFER,GLES30.GL_DEPTH_ATTACHMENT,
        GLES30.GL_RENDERBUFFER,sceneDepth);
      bloomFboA=makeColorFbo(Math.max(2,w/4),Math.max(2,h/4),hdrFbo,t);bloomTexA=t[0];
      bloomFboB=makeColorFbo(Math.max(2,w/4),Math.max(2,h/4),hdrFbo,t);bloomTexB=t[0];
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,0);}
    public void onSurfaceChanged(GL10 gl,int w,int h){vw=w;vh=h;GLES30.glViewport(0,0,w,h);}
    int shader(int t,String s){int id=GLES30.glCreateShader(t);GLES30.glShaderSource(id,s);
      GLES30.glCompileShader(id);
      int[] ok=new int[1];GLES30.glGetShaderiv(id,GLES30.GL_COMPILE_STATUS,ok,0);
      if(ok[0]==0)android.util.Log.e("SakuraJade","shader: "+GLES30.glGetShaderInfoLog(id));
      return id;}
    int makeProg(String vs,String fs){int p=GLES30.glCreateProgram();
      GLES30.glAttachShader(p,shader(GLES30.GL_VERTEX_SHADER,vs));
      GLES30.glAttachShader(p,shader(GLES30.GL_FRAGMENT_SHADER,fs));
      GLES30.glLinkProgram(p);return p;}
    void bindVerts(){
      buf.clear();buf.put(verts,0,vn);buf.position(0);
      int stride=56;
      for(int i=0;i<7;i++)GLES30.glEnableVertexAttribArray(i);
      buf.position(0);GLES30.glVertexAttribPointer(0,3,GLES30.GL_FLOAT,false,stride,buf);
      buf.position(3);GLES30.glVertexAttribPointer(1,3,GLES30.GL_FLOAT,false,stride,buf);
      buf.position(6);GLES30.glVertexAttribPointer(2,3,GLES30.GL_FLOAT,false,stride,buf);
      buf.position(9);GLES30.glVertexAttribPointer(3,2,GLES30.GL_FLOAT,false,stride,buf);
      buf.position(11);GLES30.glVertexAttribPointer(4,1,GLES30.GL_FLOAT,false,stride,buf);
      buf.position(12);GLES30.glVertexAttribPointer(5,1,GLES30.GL_FLOAT,false,stride,buf);
      buf.position(13);GLES30.glVertexAttribPointer(6,1,GLES30.GL_FLOAT,false,stride,buf);}
    void drawQuad(int program){
      GLES30.glUseProgram(program);
      GLES30.glDisable(GLES30.GL_DEPTH_TEST);GLES30.glDepthMask(false);
      quadBuf.position(0);GLES30.glEnableVertexAttribArray(0);
      GLES30.glVertexAttribPointer(0,3,GLES30.GL_FLOAT,false,12,quadBuf);
      GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP,0,4);
      GLES30.glDepthMask(true);GLES30.glEnable(GLES30.GL_DEPTH_TEST);}
    int uni(int p,String n){return GLES30.glGetUniformLocation(p,n);}
    // --- geometry helpers (all metres) ---
    void v(double x,double y,double z,int col,double nx,double ny,double nz,float type){
      if(vn+14>verts.length)return;
      double u=0,vv=0;
      if(curTex>=0){float sc=TEX_SCALE[curTex];
        if(Math.abs(ny)>=Math.abs(nx)&&Math.abs(ny)>=Math.abs(nz)){u=x/sc;vv=z/sc;}
        else if(Math.abs(nx)>=Math.abs(nz)){u=z/sc;vv=y/sc;}
        else{u=x/sc;vv=y/sc;}}
      verts[vn++]=(float)x;verts[vn++]=(float)y;verts[vn++]=(float)z;
      verts[vn++]=((col>>16)&255)/255f;verts[vn++]=((col>>8)&255)/255f;verts[vn++]=(col&255)/255f;
      verts[vn++]=(float)nx;verts[vn++]=(float)ny;verts[vn++]=(float)nz;
      verts[vn++]=(float)u;verts[vn++]=(float)vv;
      verts[vn++]=type;verts[vn++]=curTex;verts[vn++]=curRough;}
    void quad(double[] a,double[] b,double[] c,double[] d,int col,float type){
      double[] n=normal(a,b,c);
      v(a[0],a[1],a[2],col,n[0],n[1],n[2],type);v(b[0],b[1],b[2],col,n[0],n[1],n[2],type);
      v(c[0],c[1],c[2],col,n[0],n[1],n[2],type);v(a[0],a[1],a[2],col,n[0],n[1],n[2],type);
      v(c[0],c[1],c[2],col,n[0],n[1],n[2],type);v(d[0],d[1],d[2],col,n[0],n[1],n[2],type);}
    double[] normal(double[] a,double[] b,double[] c){
      double ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2],vx=c[0]-a[0],vy=c[1]-a[1],vz=c[2]-a[2];
      double nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;double l=Math.hypot(nx,Math.hypot(ny,nz));
      if(l==0)return new double[]{0,1,0};return new double[]{nx/l,ny/l,nz/l};}
    /** axis-aligned box, centre x,z, base y */
    void box(double x,double y,double z,double w,double h,double d,int col,float type){
      double x1=x-w/2,x2=x+w/2,z1=z-d/2,z2=z+d/2,y2=y+h;
      quad(new double[]{x1,y2,z1},new double[]{x2,y2,z1},new double[]{x2,y2,z2},new double[]{x1,y2,z2},col,type);
      quad(new double[]{x1,y,z2},new double[]{x2,y,z2},new double[]{x2,y2,z2},new double[]{x1,y2,z2},col,type);
      quad(new double[]{x2,y,z1},new double[]{x1,y,z1},new double[]{x1,y2,z1},new double[]{x2,y2,z1},col,type);
      quad(new double[]{x2,y,z2},new double[]{x2,y,z1},new double[]{x2,y2,z1},new double[]{x2,y2,z2},col,type);
      quad(new double[]{x1,y,z1},new double[]{x1,y,z2},new double[]{x1,y2,z2},new double[]{x1,y2,z1},col,type);}
    /** rotated box (yaw) */
    void rbox(double x,double y,double z,double w,double h,double d,double yaw,int col,float type){
      double s=Math.sin(yaw),co=Math.cos(yaw);
      double[][] c=new double[8][3];int i=0;
      for(double yy:new double[]{y,y+h})for(double zz:new double[]{-d/2,d/2})for(double xx:new double[]{-w/2,w/2}){
        c[i][0]=x+xx*co+zz*s;c[i][1]=yy;c[i][2]=z-xx*s+zz*co;i++;}
      quad(c[4],c[5],c[7],c[6],col,type);
      quad(c[2],c[3],c[7],c[6],col,type);
      quad(c[1],c[0],c[4],c[5],col,type);
      quad(c[3],c[1],c[5],c[7],col,type);
      quad(c[0],c[2],c[6],c[4],col,type);}
    int shade(int col,double f){int r=(int)(((col>>16)&255)*f),g=(int)(((col>>8)&255)*f),b=(int)((col&255)*f);
      return (Math.min(255,r)<<16)|(Math.min(255,g)<<8)|Math.min(255,b);}
    void cone(double x,double y,double z,double r,double h,int col,int seg,float type){
      for(int i=0;i<seg;i++){double a1=i*2*Math.PI/seg,a2=(i+1)*2*Math.PI/seg;
        double[] p1={x+Math.cos(a1)*r,y,z+Math.sin(a1)*r},p2={x+Math.cos(a2)*r,y,z+Math.sin(a2)*r},
                 top={x,y+h,z};
        double[] n=normal(p1,p2,top);
        v(p1[0],p1[1],p1[2],col,n[0],n[1],n[2],type);v(p2[0],p2[1],p2[2],col,n[0],n[1],n[2],type);
        v(top[0],top[1],top[2],col,n[0],n[1],n[2],type);}}
    /** pitched prism roof, ridge along x (or z if ridgeZ), with eaves overhang */
    void prismRoof(double x,double y,double z,double w,double h,double d,int col,boolean ridgeZ){
      double hw=w/2,hd=d/2;
      if(!ridgeZ){
        quad(new double[]{x-hw,y,z-hd},new double[]{x+hw,y,z-hd},new double[]{x+hw,y+h,z},new double[]{x-hw,y+h,z},col,0);
        quad(new double[]{x+hw,y,z+hd},new double[]{x-hw,y,z+hd},new double[]{x-hw,y+h,z},new double[]{x+hw,y+h,z},col,0);
        double[] n1=normal(new double[]{x-hw,y,z-hd},new double[]{x-hw,y+h,z},new double[]{x-hw,y,z+hd});
        v(x-hw,y,z-hd,col,n1[0],n1[1],n1[2],0);v(x-hw,y+h,z,col,n1[0],n1[1],n1[2],0);v(x-hw,y,z+hd,col,n1[0],n1[1],n1[2],0);
        double[] n2=normal(new double[]{x+hw,y,z+hd},new double[]{x+hw,y+h,z},new double[]{x+hw,y,z-hd});
        v(x+hw,y,z+hd,col,n2[0],n2[1],n2[2],0);v(x+hw,y+h,z,col,n2[0],n2[1],n2[2],0);v(x+hw,y,z-hd,col,n2[0],n2[1],n2[2],0);
        box(x,y+h-0.08,z,w+0.3,0.22,0.5,shade(col,0.8),0); // ridge cap
      }else{
        quad(new double[]{x-hw,y,z+hd},new double[]{x-hw,y,z-hd},new double[]{x,y+h,z-hd},new double[]{x,y+h,z+hd},col,0);
        quad(new double[]{x+hw,y,z-hd},new double[]{x+hw,y,z+hd},new double[]{x,y+h,z+hd},new double[]{x,y+h,z-hd},col,0);
        double[] n1=normal(new double[]{x-hw,y,z-hd},new double[]{x,y+h,z-hd},new double[]{x+hw,y,z-hd});
        v(x-hw,y,z-hd,col,n1[0],n1[1],n1[2],0);v(x,y+h,z-hd,col,n1[0],n1[1],n1[2],0);v(x+hw,y,z-hd,col,n1[0],n1[1],n1[2],0);
        double[] n2=normal(new double[]{x+hw,y,z+hd},new double[]{x,y+h,z+hd},new double[]{x-hw,y,z+hd});
        v(x+hw,y,z+hd,col,n2[0],n2[1],n2[2],0);v(x,y+h,z+hd,col,n2[0],n2[1],n2[2],0);v(x-hw,y,z+hd,col,n2[0],n2[1],n2[2],0);
        box(x,y+h-0.08,z,0.5,0.22,d+0.3,shade(col,0.8),0);}}
    /** vertical cylinder (trunk, pole, wheel hub, tank) */
    void cyl(double x,double y,double z,double r,double h,int col,int seg,float type){
      for(int i=0;i<seg;i++){double a1=i*2*Math.PI/seg,a2=(i+1)*2*Math.PI/seg;
        double c1=Math.cos(a1),s1=Math.sin(a1),c2=Math.cos(a2),s2=Math.sin(a2);
        quad(new double[]{x+c1*r,y,z+s1*r},new double[]{x+c2*r,y,z+s2*r},
             new double[]{x+c2*r,y+h,z+s2*r},new double[]{x+c1*r,y+h,z+s1*r},col,type);}
      disc(x,y+h,z,r,col,type);}
    /** sphere with smooth normals (head, canopy core, balls) */
    void sphere(double x,double y,double z,double r,int col,int seg,float type){
      for(int i=0;i<seg;i++){double ph1=i*Math.PI/seg,ph2=(i+1)*Math.PI/seg;
        for(int j=0;j<seg*2;j++){double th1=j*Math.PI/seg,th2=(j+1)*Math.PI/seg;
          double[][] p=new double[4][3];double[] ph={ph1,ph1,ph2,ph2};double[] th={th1,th2,th2,th1};
          for(int k=0;k<4;k++){p[k][0]=x+r*Math.sin(ph[k])*Math.cos(th[k]);
            p[k][1]=y+r*Math.cos(ph[k]);p[k][2]=z+r*Math.sin(ph[k])*Math.sin(th[k]);}
          int[] order={0,1,2,0,2,3};
          for(int k:order){double[] q=p[k];
            v(q[0],q[1],q[2],col,(q[0]-x)/r,(q[1]-y)/r,(q[2]-z)/r,type);}}}}
    /** alpha foliage card, double-sided in shader */
    void card(double x,double y,double z,double w,double h,double yaw,int col){
      double ux=Math.cos(yaw)*w/2,uz=-Math.sin(yaw)*w/2;
      double nx=Math.sin(yaw),nz=Math.cos(yaw);
      double[][] p={{x-ux,y,z-uz},{x+ux,y,z+uz},{x+ux,y+h,z+uz},{x-ux,y+h,z-uz}};
      // explicit card UVs 0..1 (override planar): emit manually
      double[][] uv={{0,0},{1,0},{1,1},{0,1}};int[] order={0,1,2,0,2,3};
      for(int k:order){double[] q=p[k];
        if(vn+14>verts.length)return;
        verts[vn++]=(float)q[0];verts[vn++]=(float)q[1];verts[vn++]=(float)q[2];
        verts[vn++]=((col>>16)&255)/255f;verts[vn++]=((col>>8)&255)/255f;verts[vn++]=(col&255)/255f;
        verts[vn++]=(float)nx;verts[vn++]=0.35f;verts[vn++]=(float)nz;
        verts[vn++]=(float)uv[k][0];verts[vn++]=(float)uv[k][1];
        verts[vn++]=3f;verts[vn++]=curTex;verts[vn++]=0.95f;}}
    /** thin quad wire/cable between two points */
    void wire(double x1,double y1,double z1,double x2,double y2,double z2,int col){
      double mx=(x1+x2)/2,my=Math.min(y1,y2)-Math.hypot(x2-x1,z2-z1)*0.045,mz=(z1+z2)/2; // sag
      quad(new double[]{x1,y1,z1},new double[]{mx,my,mz},new double[]{mx,my-0.05,mz},new double[]{x1,y1-0.05,z1},col,0);
      quad(new double[]{mx,my,mz},new double[]{x2,y2,z2},new double[]{x2,y2-0.05,z2},new double[]{mx,my-0.05,mz},col,0);}
    void disc(double x,double y,double z,double r,int col,float type){
      int seg=24;for(int i=0;i<seg;i++){double a1=i*2*Math.PI/seg,a2=(i+1)*2*Math.PI/seg;
        v(x,y,z,col,0,1,0,type);v(x+Math.cos(a1)*r,y,z+Math.sin(a1)*r,col,0,1,0,type);
        v(x+Math.cos(a2)*r,y,z+Math.sin(a2)*r,col,0,1,0,type);}}
    void vdisc(double x,double y,double z,double r,int col,float type,double yaw){
      double ux=Math.cos(yaw),uz=-Math.sin(yaw);int seg=28;
      for(int i=0;i<seg;i++){double a1=i*2*Math.PI/seg,a2=(i+1)*2*Math.PI/seg;
        v(x,y,z,col,Math.sin(yaw),0,Math.cos(yaw),type);
        v(x+Math.cos(a1)*r*ux,y+Math.sin(a1)*r,z+Math.cos(a1)*r*uz,col,Math.sin(yaw),0,Math.cos(yaw),type);
        v(x+Math.cos(a2)*r*ux,y+Math.sin(a2)*r,z+Math.cos(a2)*r*uz,col,Math.sin(yaw),0,Math.cos(yaw),type);}}
    void flatQuad(double x1,double z1,double x2,double z2,double y,int col,float type){
      quad(new double[]{x1,y,z1},new double[]{x2,y,z1},new double[]{x2,y,z2},new double[]{x1,y,z2},col,type);}
    /** road strip between points, width metres */
    void strip(double x1,double z1,double x2,double z2,double w,double y,int col,float type){
      double dx=x2-x1,dz=z2-z1,l=Math.hypot(dx,dz);if(l==0)return;
      double nx=-dz/l*w/2,nz=dx/l*w/2;
      quad(new double[]{x1+nx,y,z1+nz},new double[]{x1-nx,y,z1-nz},
           new double[]{x2-nx,y,z2-nz},new double[]{x2+nx,y,z2+nz},col,type);}
    double hash(double a,double b){double s=Math.sin(a*127.1+b*311.7)*43758.5453;return s-Math.floor(s);}
    boolean near(double x,double z,double vd){return Math.abs(x-px)<vd&&Math.abs(z-pz)<vd;}

    public void onDrawFrame(GL10 gl){long frameStartNs=System.nanoTime();
      if(lastFrameNs!=0){double ms=(frameStartNs-lastFrameNs)/1e6;
        if(ms>0.1&&ms<500){double fps=1000.0/ms;fpsEma=fpsEma*0.92+fps*0.08;
          actualFps=fpsEma;frameMsAvg=1000.0/Math.max(1,fpsEma);
          frameGraph[frameGraphIdx%frameGraph.length]=(float)ms;frameGraphIdx++;}}
      lastFrameNs=frameStartNs;
      long nowMs=System.currentTimeMillis();
      if(nowMs-lastDynMs>550){lastDynMs=nowMs;
        if(android.os.Build.VERSION.SDK_INT>=29)try{
          android.os.PowerManager pm=(android.os.PowerManager)getSystemService(POWER_SERVICE);
          if(pm!=null)thermalStatus=pm.getCurrentThermalStatus();}catch(Exception ignored){}
        double cap=GameLogic.thermalCap(thermalStatus);
        double next=GameLogic.dynScaleStep(dynScale,actualFps,fpsTarget,dynRes);
        if(next>cap){next=cap;
          if(nowMs-lastThermalNotice>30000){lastThermalNotice=nowMs;
            runOnUiThread(()->toast("🌡 Phone heating (thermal "+thermalStatus+") — resolution capped to "
              +Math.round(GameLogic.thermalCap(thermalStatus)*100)+"% to protect fps"));}}
        dynScale=next;}
      tick();vn=0;curTex=-1;curRough=0.88f;
      double t=(System.currentTimeMillis()-start)/1000.0;
      double sunAng=(timeOfDay-6)/12*Math.PI;
      double sunY=Math.sin(sunAng),sunX=Math.cos(sunAng);
      boolean night=sunY<-0.05;
      // sun direction (from scene toward sun), warm at low angles like HANAMI golden hour
      double sunDx=sunX,sunDy=Math.max(sunY,-0.18),sunDz=0.42;
      double sl=Math.hypot(sunDx,Math.hypot(sunDy,sunDz));sunDx/=sl;sunDy/=sl;sunDz/=sl;
      float warm=(float)Math.max(0,Math.min(1,1.15-sunY*1.5));
      float[] sunCol={1.25f,1.12f-0.34f*warm,0.95f-0.48f*warm};
      if(night)sunCol=new float[]{0.42f,0.48f,0.68f}; // moonlight
      if(weather==1||weather==3){sunCol[0]*=0.45f;sunCol[1]*=0.48f;sunCol[2]*=0.55f;}
      float[] skyAmb=night?new float[]{0.30f,0.36f,0.55f}:
        new float[]{0.34f+0.10f*warm,0.42f,0.55f-0.10f*warm};
      float[] gndAmb=night?new float[]{0.16f,0.17f,0.20f}:new float[]{0.20f,0.19f,0.15f};
      float[] fogCol=night?new float[]{0.07f,0.10f,0.20f}:
        sunY<0.4?new float[]{0.94f,0.58f,0.38f}:new float[]{0.62f,0.76f,0.90f};
      if(weather==1||weather==3)fogCol=new float[]{0.52f,0.56f,0.60f};
      if(diving&&waterDepth>=1.1)fogCol=new float[]{0.04f,0.32f,0.42f};
      // camera (unchanged gameplay cameras)
      boolean underWater=diving&&waterDepth>=1.1&&vehicle==0;
      double camH=(driving||vehicle!=0?3.2:WorldData.EYE_M+playerY+swimY)+alt+(skydiving?skyY:0);
      if(waterDepth>=1.1&&vehicle==0&&!driving)camH=Math.max(0.55+swimY,camH-0.85);
      double back=(driving?11:thirdPerson?7:0),lookYaw=pyaw;
      double cx=px-Math.sin(lookYaw)*back*Math.cos(pitch),cz=pz-Math.cos(lookYaw)*back*Math.cos(pitch);
      double cy=camH+Math.sin(pitch)*back;
      if(!driving&&!thirdPerson){cx=px;cz=pz;cy=camH;}
      double lx=px+Math.sin(lookYaw)*50,ly=camH-Math.sin(pitch)*30+2,lz=pz+Math.cos(lookYaw)*50;
      if(drone){cx=droneX;cz=droneZ;cy=droneAlt+alt;
        if(droneFollow){lx=px;ly=1.5+alt;lz=pz;}
        else{lx=droneX+Math.sin(droneYaw)*60;ly=droneAlt-14;lz=droneZ+Math.cos(droneYaw)*60;}}
      if(inside){cx=px-Math.sin(pyaw)*6.5;cz=pz-Math.cos(pyaw)*6.5;cy=2.6;
        lx=px+Math.sin(pyaw)*10;ly=1.6;lz=pz+Math.cos(pyaw)*10;}
      if(waterDepth>=1.1&&vehicle==0&&!driving&&!inside){cy=Math.max(0.35,cy+swimY*0.7);ly+=swimY*0.7;}
      if(selfie&&vehicle==0&&!driving){cx=px+Math.sin(pyaw)*2.6;cz=pz+Math.cos(pyaw)*2.6;
        cy=WorldData.EYE_M+0.25;lx=px;ly=1.55;lz=pz;}
      if(skydiving){cx=px-Math.sin(pyaw)*9;cz=pz-Math.cos(pyaw)*9;cy=skyY+3.5;lx=px;ly=skyY-2;lz=pz;}
      if(screen==S_TITLE||screen==S_MODES){ // live 3D backdrop: slow orbit over seaside town hero scene
        WorldData.Region hr=WorldData.regions(mode).get(mode==0?10:3);
        double oa=t*0.045;cx=hr.x+Math.cos(oa)*165;cz=hr.z+Math.sin(oa)*165+40;cy=42+Math.sin(t*0.11)*9;
        lx=hr.x-10;ly=7;lz=hr.z+42;}
      android.opengl.Matrix.perspectiveM(proj,0,(float)(driving?68+Math.min(9,Math.abs(speed)*0.14):68),(float)vw/Math.max(1,vh),0.3f,4200f);
      android.opengl.Matrix.setLookAtM(view,0,(float)cx,(float)cy,(float)cz,(float)lx,(float)ly,(float)lz,0,1,0);
      android.opengl.Matrix.multiplyMM(mvp,0,proj,0,view,0);
      buildWorld(t,cx,cy,cz);
      int[] rsz=GameLogic.renderSize(Math.max(2,vw),Math.max(2,vh),resTarget,dynScale);
      actualRenderW=rsz[0];actualRenderH=rsz[1];
      ensureFbos(rsz[0],rsz[1]);
      bindVerts();
      boolean shadowOn=!night&&!inside&&quality>0;
      // --- shadow pass: tight ortho frustum following player ---
      if(shadowOn){
        double ext=quality==2?190:140;
        double lx2=px+sunDx*420,ly2=sunDy*420+60,lz2=pz+sunDz*420;
        android.opengl.Matrix.orthoM(lightProj,0,(float)-ext,(float)ext,(float)-ext,(float)ext,10f,950f);
        android.opengl.Matrix.setLookAtM(lightView,0,(float)lx2,(float)ly2,(float)lz2,
          (float)px,0,(float)pz,0,1,0);
        android.opengl.Matrix.multiplyMM(lightMvp,0,lightProj,0,lightView,0);
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,shadowFbo);
        GLES30.glViewport(0,0,2048,2048);
        GLES30.glClear(GLES30.GL_DEPTH_BUFFER_BIT);
        GLES30.glUseProgram(depthProg);
        GLES30.glUniformMatrix4fv(uni(depthProg,"uLightMVP"),1,false,lightMvp,0);
        GLES30.glUniform1f(uni(depthProg,"uTime"),(float)t);
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,atlasTex);
        GLES30.glUniform1i(uni(depthProg,"uAtlas"),0);
        GLES30.glEnable(GLES30.GL_POLYGON_OFFSET_FILL);
        GLES30.glPolygonOffset(1.6f,4f);
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,vn/14);
        GLES30.glDisable(GLES30.GL_POLYGON_OFFSET_FILL);
      }else android.opengl.Matrix.setIdentityM(lightMvp,0);
      // --- scene pass into HDR FBO ---
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,sceneFbo);
      GLES30.glViewport(0,0,fboW,fboH);
      GLES30.glClearColor(fogCol[0],fogCol[1],fogCol[2],1);
      GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT|GLES30.GL_DEPTH_BUFFER_BIT);
      // sky dome first (depth far, no depth write)
      if(!inside){
        float[] inv=new float[16];android.opengl.Matrix.invertM(inv,0,mvp,0);
        GLES30.glUseProgram(skyProg);
        GLES30.glUniformMatrix4fv(uni(skyProg,"uInvVP"),1,false,inv,0);
        GLES30.glUniform3f(uni(skyProg,"uSun"),(float)sunDx,(float)sunDy,(float)sunDz);
        GLES30.glUniform3f(uni(skyProg,"uCam"),(float)cx,(float)cy,(float)cz);
        GLES30.glUniform1f(uni(skyProg,"uTime"),(float)t);
        GLES30.glUniform3f(uni(skyProg,"uFogCol"),fogCol[0],fogCol[1],fogCol[2]);
        GLES30.glUniform1f(uni(skyProg,"uSkyOn"),skyOn?1f:0f);
        if(skyOn){GLES30.glActiveTexture(GLES30.GL_TEXTURE2);
          GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,skyDayTex);
          GLES30.glUniform1i(uni(skyProg,"uSkyDay"),2);
          GLES30.glActiveTexture(GLES30.GL_TEXTURE3);
          GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,skyDuskTex);
          GLES30.glUniform1i(uni(skyProg,"uSkyDusk"),3);
          GLES30.glActiveTexture(GLES30.GL_TEXTURE4);
          GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,skyNightTex);
          GLES30.glUniform1i(uni(skyProg,"uSkyNight"),4);
          GLES30.glActiveTexture(GLES30.GL_TEXTURE0);}
        drawQuad(skyProg);
      }
      GLES30.glUseProgram(prog);
      GLES30.glEnable(GLES30.GL_BLEND);
      GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA,GLES30.GL_ONE_MINUS_SRC_ALPHA);
      GLES30.glUniformMatrix4fv(uni(prog,"uMVP"),1,false,mvp,0);
      GLES30.glUniformMatrix4fv(uni(prog,"uLightMVP"),1,false,lightMvp,0);
      GLES30.glUniform3f(uni(prog,"uSun"),(float)sunDx,(float)sunDy,(float)sunDz);
      GLES30.glUniform3f(uni(prog,"uSunCol"),sunCol[0],sunCol[1],sunCol[2]);
      GLES30.glUniform3f(uni(prog,"uSkyAmb"),skyAmb[0],skyAmb[1],skyAmb[2]);
      GLES30.glUniform3f(uni(prog,"uGndAmb"),gndAmb[0],gndAmb[1],gndAmb[2]);
      GLES30.glUniform3f(uni(prog,"uFogCol"),fogCol[0],fogCol[1],fogCol[2]);
      float fogFar=(diving&&waterDepth>=1.1)?95:weather==3?420:weather==1?900:viewDist()*2.6f;
      GLES30.glUniform2f(uni(prog,"uFogDist"),fogFar*0.32f,fogFar);
      GLES30.glUniform1f(uni(prog,"uTime"),(float)t);
      GLES30.glUniform3f(uni(prog,"uCam"),(float)cx,(float)cy,(float)cz);
      GLES30.glUniform3f(uni(prog,"uGrade"),hdrColour?1f:0f,sharpen?1f:0f,reflQuality);
      GLES30.glUniform1f(uni(prog,"uShadowOn"),shadowOn?1f:0f);
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,atlasTex);
      GLES30.glUniform1i(uni(prog,"uAtlas"),0);
      GLES30.glActiveTexture(GLES30.GL_TEXTURE1);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,shadowTex);
      GLES30.glUniform1i(uni(prog,"uShadow"),1);
      GLES30.glUniform1f(uni(prog,"uExposure"),night?1.35f:sunY<0.35?1.18f:1.05f);
      GLES30.glUniform1f(uni(prog,"uPackOn"),packTexOn?1f:0f);
      if(packTexOn){GLES30.glActiveTexture(GLES30.GL_TEXTURE2);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D_ARRAY,diffArray);
        GLES30.glUniform1i(uni(prog,"uDiffArr"),2);
        GLES30.glActiveTexture(GLES30.GL_TEXTURE3);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D_ARRAY,normArray);
        GLES30.glUniform1i(uni(prog,"uNormArr"),3);
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0);}
      GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,vn/14);
      drawPackModels(t,cx,cy,cz,new float[]{(float)sunDx,(float)sunDy,(float)sunDz},
        sunCol,skyAmb,fogCol,fogFar);
      GLES30.glDisable(GLES30.GL_BLEND);
      // --- bloom: bright pass + separable blur at quarter res ---
      int bw=Math.max(2,fboW/4),bh=Math.max(2,fboH/4);
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,bloomFboA);
      GLES30.glViewport(0,0,bw,bh);
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,sceneTex);
      GLES30.glUseProgram(brightProg);
      GLES30.glUniform1i(uni(brightProg,"uTex"),0);
      drawQuad(brightProg);
      for(int i=0;i<2;i++){
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,bloomFboB);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,bloomTexA);
        GLES30.glUseProgram(blurProg);
        GLES30.glUniform1i(uni(blurProg,"uTex"),0);
        GLES30.glUniform2f(uni(blurProg,"uDir"),1f/bw,0);
        drawQuad(blurProg);
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,bloomFboA);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,bloomTexB);
        GLES30.glUseProgram(blurProg);
        GLES30.glUniform1i(uni(blurProg,"uTex"),0);
        GLES30.glUniform2f(uni(blurProg,"uDir"),0,1f/bh);
        drawQuad(blurProg);
      }
      // --- composite to screen: ACES + bloom + FXAA-lite + vignette ---
      GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER,0);
      GLES30.glViewport(0,0,vw,vh);
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,sceneTex);
      GLES30.glActiveTexture(GLES30.GL_TEXTURE1);
      GLES30.glBindTexture(GLES30.GL_TEXTURE_2D,bloomTexA);
      GLES30.glUseProgram(postProg);
      GLES30.glUniform1i(uni(postProg,"uTex"),0);
      GLES30.glUniform1i(uni(postProg,"uBloom"),1);
      GLES30.glUniform2f(uni(postProg,"uRes"),vw,vh);
      GLES30.glUniform3f(uni(postProg,"uGrade"),hdrColour?1f:0f,sharpen?1f:0f,reflQuality);
      drawQuad(postProg);
      GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
      if(capturePhoto){capturePhoto=false;savePhoto();}
      if(vsyncOn&&fpsTarget<120){double targetMs=1000.0/fpsTarget;
        double elapsed=(System.nanoTime()-frameStartNs)/1e6;
        long sleepMs=(long)(targetMs-elapsed);
        if(sleepMs>0)try{Thread.sleep(sleepMs);}catch(Exception ignored){}}
    }
    void savePhoto(){try{int w=vw,h=vh;IntBuffer ib=IntBuffer.allocate(w*h);
      GLES30.glReadPixels(0,0,w,h,GLES30.GL_RGBA,GLES30.GL_UNSIGNED_BYTE,ib);
      Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
      int[] pix=new int[w*h];ib.get(pix);
      for(int i=0;i<pix.length;i++){int c=pix[i];pix[i]=0xFF000000|((c&0xFF)<<16)|(c&0xFF00)|((c>>16)&0xFF);}
      // flip vertically
      int[] flipped=new int[w*h];for(int y=0;y<h;y++)System.arraycopy(pix,y*w,flipped,(h-1-y)*w,w);
      bmp.setPixels(flipped,0,w,0,0,w,h);
      ContentValues cv=new ContentValues();cv.put(MediaStore.Images.Media.DISPLAY_NAME,"SakuraJade_"+System.currentTimeMillis()+".jpg");
      cv.put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");
      Uri uri=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,cv);
      OutputStream os=getContentResolver().openOutputStream(uri);
      bmp.compress(Bitmap.CompressFormat.JPEG,92,os);os.close();
      runOnUiThread(()->toast("📸 Photo saved to gallery"));
    }catch(Exception e){runOnUiThread(()->toast("Photo failed: "+e.getMessage()));}}
    void buildWorld(double t,double cx,double cy,double cz){
      if(inside){buildInterior(t);return;}
      int vd=viewDist();List<WorldData.Region> rs=WorldData.regions(mode);
      WorldData.Region here=nearestRegion();
      // ground base + biome discs
      curTex=T_GRASS;flatQuad(px-vd-600,pz-vd-600,px+vd+600,pz+vd+600,-0.05,0x3E8F3A,0);curTex=-1;
      int[] biomeCol={0x8A8D91,0xC2B280,0x6E7F5C,0xE8EEF2,0x3F7A3A,0xD9B36C,0x5E8F6E,0x7FB069,0x4A4E69};
      int[] biomeTex={T_CONCRETE,T_GRASS,T_GRASS,T_CONCRETE,T_GRASS,T_SAND,T_GRASS,T_GRASS,T_CONCRETE};
      for(WorldData.Region r:rs){if(dist(px,pz,r.x,r.z)<vd+r.r+400){curTex=biomeTex[r.biome];
        disc(r.x,0.0,r.z,r.r,r.biome==3?0xFFFFFF:0xF2F2EA,0);curTex=-1;}}
      // sea (south/east edges + harbour water)
      flatQuad(px-vd-600,WorldData.worldH(mode)-500,px+vd+600,WorldData.worldH(mode)+800,0.15,0x1D6FA5,2);
      flatQuad(WorldData.worldW(mode)-500,pz-vd-600,WorldData.worldW(mode)+800,pz+vd+600,0.15,0x1D6FA5,2);
      buildWaterBodies(rs,here,t,vd);
      // roads between regions (7 m = 2 lanes) + centre dashes near
      for(int i=0;i<rs.size()-1;i++){WorldData.Region a=rs.get(i),b=rs.get(i+1);
        curTex=T_ASPHALT;curRough=weather==1?0.25f:0.92f;
        strip(a.x,a.z,b.x,b.z,7,0.06,0xD8DCE2,weather==1?4:0);curTex=-1;curRough=0.88f;}
      for(int i=0;i<rs.size();i+=3){WorldData.Region a=rs.get(i),b=rs.get((i+4)%rs.size());
        curTex=T_ASPHALT;strip(a.x,a.z,b.x,b.z,7,0.055,0xD8DCE2,0);curTex=-1;}
      // centre dashes + edge lines on inter-region roads near player (type 7 road paint)
      for(int i=0;i<rs.size()-1;i++){WorldData.Region a=rs.get(i),b=rs.get(i+1);
        double dx=b.x-a.x,dz=b.z-a.z,len=Math.hypot(dx,dz),ux=dx/len,uz=dz/len;
        for(double s2=0;s2<len;s2+=24){double x=a.x+ux*s2,z=a.z+uz*s2;
          if(!near(x,z,vd))continue;
          strip(x,z,x+ux*9,z+uz*9,0.28,0.09,0xF8FAFC,7);
          strip(x-uz*3.3,z+ux*3.3,x+ux*22-uz*3.3,z+uz*22+ux*3.3,0.22,0.085,0xFACC15,7);
          strip(x+uz*3.3,z-ux*3.3,x+ux*22+uz*3.3,z+uz*22-ux*3.3,0.22,0.085,0xFACC15,7);}}
      // crosswalk + sidewalks on main street of current region
      for(int i=0;i<7;i++)box(here.x-24+i*8,0.1,here.z+70,4.6,0.05,5.6,0xF8FAFC,7);
      curTex=T_CONCRETE;
      strip(here.x-420,here.z+62.5,here.x+420,here.z+62.5,2.2,0.08,0xC8CCD2,0);
      strip(here.x-420,here.z+77.5,here.x+420,here.z+77.5,2.2,0.08,0xC8CCD2,0);curTex=-1;
      // city grids, buildings, trees, props per region
      for(WorldData.Region r:rs){if(dist(px,pz,r.x,r.z)>vd+r.r)continue;
        buildRegion(r,t,vd);}
      // landmarks
      for(WorldData.Region r:rs){if(dist(px,pz,r.x,r.z)<vd+900)landmark(r,t);}
      // train + track near current region
      strip(here.x-1300,here.z-140,here.x+1300,here.z-140,3.2,0.12,0x6B7280,0);
      for(double s=-1200;s<1200;s+=24){if(near(here.x+s,here.z-140,vd))
        box(here.x+s,0.12,here.z-140,2.4,0.15,0.5,0x5B4636,0);}
      double span=2400,ph=(trainT%(span*2));double toff=ph<span?-span/2+ph:span/2-(ph-span);
      double tx=here.x+toff,tz=here.z-140;
      for(int carI=0;carI<4;carI++){double cxp=tx-carI*21*(ph<span?1:-1);
        curRough=0.35f;
        rbox(cxp,0.6,tz,20,3.4,2.9,Math.PI/2,mode==0?0x2E9E5B:0xC0392B,4);
        rbox(cxp,3.95,tz,19,0.3,2.6,Math.PI/2,0xE5E7EB,0);
        rbox(cxp,2.2,tz,19.6,1.0,3.0,Math.PI/2,0x1F2937,1);
        rbox(cxp,1.05,tz,19.8,0.34,2.96,Math.PI/2,0xF8FAFC,4); // livery stripe
        for(double bx2:new double[]{-7,7}){ // bogies + wheels
          rbox(cxp+bx2,0.08,tz,3.4,0.55,2.2,Math.PI/2,0x1F2937,0);
          for(double wz2:new double[]{-1.1,1.1})for(double wx2:new double[]{-0.95,0.95})
            vdisc(cxp+bx2+wx2,0.42,tz+wz2,0.42,0x111827,4,0);}
        // pantograph diamond + contact strip
        wire(cxp-1.6,4.25,tz,cxp,5.6,tz,0x374151);wire(cxp+1.6,4.25,tz,cxp,5.6,tz,0x374151);
        box(cxp,5.6,tz,2.6,0.12,0.5,0x1F2937,4);
        for(double dx2:new double[]{-8.5,-3,3,8.5}) // sliding doors
          rbox(cxp+dx2,0.75,tz+1.47,1.5,2.15,0.08,0,0xE5E7EB,4);
        if(carI==0)rbox(cxp+(ph<span?10.05:-10.05),1.5,tz,0.12,0.6,1.9,0,0xFFF7CC,5); // headlight
        curRough=0.88f;}
      // overhead catenary poles + wire along track
      for(double s3=-900;s3<900;s3+=90){if(!near(here.x+s3,here.z-140,vd))continue;
        cyl(here.x+s3,0,here.z-146,0.16,6.4,0x6B7280,7,4);
        box(here.x+s3,6.1,here.z-143,0.16,0.16,6.4,0x6B7280,4);}
      wire(here.x-900,5.75,here.z-140,here.x+900,5.75,here.z-140,0x1F2937);
      curTex=T_BRICK;box(here.x-140,0,here.z-165,60,5,14,0xD8C4B2,1);curTex=-1; // station
      curTex=T_ROOF;prismRoof(here.x-140,5,here.z-165,63,4.2,17,0x8A929E,false);curTex=-1;
      box(here.x-140,0,here.z-156.5,56,0.5,4.5,0x9AA3AD,0); // platform
      // level crossing barriers + lights
      for(double sgn:new double[]{-1,1}){box(here.x+sgn*9,0,here.z-140,0.3,3.2,0.3,0xFACC15,0);
        box(here.x+sgn*9,3.2,here.z-140,0.7,0.7,0.7,(int)(t*2)%2==0?0xEF4444:0x7F1D1D,5);}
      {curTex=T_CONCRETE;box(here.x+220,0,here.z+170,54,9,30,0xD8DEE6,1);curTex=-1;
       curTex=T_ROOF;prismRoof(here.x+220,9,here.z+170,57,3.4,33,0x2563EB,false);curTex=-1;
       box(here.x+220,10.5,here.z+154,30,2.2,0.6,0x0EA5E9,5);}
      if(voyageRoute>=0){double bob2=Math.sin(t*0.9)*0.35;
        flatQuad(px-900,pz-900,px+900,pz+900,0.1,0x1D6FA5,2);
        rbox(px,0.4+bob2,pz,120,7,26,0,0xF1F5F9,4);
        rbox(px,7.4+bob2,pz,86,9,20,0,0xE2E8F0,1);
        rbox(px+34,16.4+bob2,pz,20,7,14,0,0x2563EB,1);
        box(px-38,16.4+bob2,pz,7,13,7,0xDC2626,0);
        for(int i=0;i<6;i++)box(px-45+i*18,8.2+bob2,pz+13.4,6,2.2,2.6,0xF97316,0);
        for(int i=0;i<10;i++)disc(px-70-i*9,0.25,pz+(i%2==0?8:-8),3+i*1.4,0xBFE9FF,8);
        for(int i=0;i<5;i++){double dxp=px+40+i*14+Math.sin(t*1.3+i)*4,dzp=pz+34+Math.cos(t+i)*5;
          sphere(dxp,0.7+Math.abs(Math.sin(t*2+i))*1.6,dzp,1.15,0x7DD3FC,8,5);}
        for(int i=0;i<7;i++){double gx2=px-60+i*19,gz2=pz-46+Math.sin(t*0.7+i*2)*9;
          box(gx2,17+Math.sin(t+i)*2,gz2,2.4,0.18,0.7,0xFFFFFF,0);}
        if(voyageP>0.42&&voyageP<0.68){disc(px+330,0.4,pz-260,150,0xE7D8A8,0);
          cone(px+330,0,pz-260,120,42,0x4A7C59,9,0);}
        if(weather==4){for(int i=0;i<8;i++)disc(px-200+i*55,0.3,pz+120,26,0xE0F2FE,8);}}
      // harbour boat (bobbing buoyancy)
      double bx=here.x+160,bz=here.z+120,bob=Math.sin(t*1.4)*0.22,roll=Math.sin(t*1.1)*0.03;
      rbox(bx,0.2+bob,bz,14,2.2,4.5,boatYaw,0xE5E7EB,4);
      rbox(bx,2.2+bob,bz,6,2.6,3.6,boatYaw,0x2563EB,1);
      box(bx,4.8+bob,bz,0.25,4,0.25,0x6B7280,0);
      for(int i=0;i<8;i++)disc(bx-Math.sin(boatYaw)*(8+i*3),0.2,bz-Math.cos(boatYaw)*(8+i*3),2.2+i*0.9,0xBFE9FF,8); // wake
      curTex=T_WOOD;box(here.x+178,0,here.z+82,44,1.1,7,0xC9A87C,0);curTex=-1; // dock planks
      for(double s3=-20;s3<=20;s3+=8)box(here.x+178+s3,0,here.z+86,0.5,1.6,0.5,0x5B4636,0);
      // cafe / post office / garage buildings (enterable via Interact)
      // hero street detail: stone lanterns, bicycles, crates, grass tufts, flower beds
      for(int i=0;i<8;i++){double lx=here.x-150+i*42,lz=here.z+64;if(!near(lx,lz,vd))continue;
        curTex=T_STONE;cyl(lx,0,lz,0.42,0.5,0xB8B2A6,8,0);cyl(lx,0.5,lz,0.2,1.15,0xA8A29A,8,0);
        box(lx,1.65,lz,0.85,0.75,0.85,0xB8B2A6,0);curTex=-1;
        box(lx,1.82,lz,0.5,0.42,0.5,0xFDE68A,5);cone(lx,2.4,lz,0.85,0.55,0x8A929E,4,0);}
      for(int i=0;i<5;i++){double bx2=here.x-92+i*9,bz2=here.z+30;if(near(bx2,bz2,vd))bikeModel(bx2,bz2,0.25+i*0.12);}
      for(int i=0;i<9;i++){double cx2=here.x+78+(i%3)*2.4,cz2=here.z+30+(i/3)*2.4;
        if(near(cx2,cz2,vd)){curTex=T_WOOD;box(cx2,(i/3)*0.0,cz2,2.1,1.15,2.1,0xC9A87C,0);curTex=-1;}}
      for(int i=0;i<130;i++){double gx=px-150+hash(i,41)*300,gz=pz-150+hash(i,42)*300;
        if(Math.abs(gz-(here.z+70))<7)continue;
        curTex=T_LEAF;card(gx,0,gz,1.7,1.05,hash(i,43)*3.14,0xDCECCB);curTex=-1;
        if(i%5==0)box(gx,0,gz,0.34,0.5,0.34,new int[]{0xF472B6,0xFACC15,0xFFFFFF,0xA78BFA}[i%4],3);}
      shopBuilding(here.x-60,here.z+40,0xFFF3E0,0xB45309,"cafe");
      shopBuilding(here.x+55,here.z+40,0xE0F2FE,0x0369A1,"post");
      curTex=T_CORR;box(here.x,0,here.z+150,34,7,24,0x9AA8B5,1);curTex=-1;
      curTex=T_METAL;box(here.x,7,here.z+150,36,0.6,26,0x8A929E,0);curTex=-1;
      box(here.x,0,here.z+137,20,4.5,0.4,0xF59E0B,5); // garage sign glow
      // enterable POI buildings: mall/showroom/bank/police/hospital/school/hotel/shops
      int[] poiCol={0xEC4899,0x38BDF8,0x22C55E,0x1D4ED8,0xF8FAFC,0xF59E0B,0xA78BFA,0xF472B6,0xFB923C,0x22D3EE};
      String[][] pois=poiDefs();
      for(int i=0;i<pois.length;i++){double x=here.x+Double.parseDouble(pois[i][1]),
          z=here.z+Double.parseDouble(pois[i][2]);if(!near(x,z,vd))continue;
        double hh=pois[i][0].contains("Mall")?22:pois[i][0].contains("Hotel")||pois[i][0].contains("Hospital")?30:13;
        curTex=i%3==0?T_BRICK:T_PLASTER;box(x,0,z,44,hh,34,0xE7D8C9,1);curTex=-1;box(x,hh,z,46,1.2,36,poiCol[i],0);
        box(x,0,z-17.2,3.2,WorldData.DOOR_M+0.6,0.3,0x5B4636,0);
        box(x,5.2,z-17.3,30,2.2,0.35,poiCol[i],5); // big glowing sign
        if(pois[i][0].contains("Showroom"))for(int k=0;k<3;k++)
          carModel(x-14+k*14,z-26,0,GameLogic.CARS[k+1].color,t);
        if(pois[i][0].contains("Police"))carModel(x+16,z-26,0,0x1D4ED8,t);
        if(pois[i][0].contains("Hospital"))carModel(x+16,z-26,0,0xF8FAFC,t);}
      // airport: runway, terminal, tower, plane, helicopter
      if(isAirportRegion(here)){
        strip(here.x+300,here.z-620,here.x+1500,here.z-620,45,0.09,0x2B2F36,weather==1?4:0);
        for(double s2=340;s2<1480;s2+=70)box(here.x+s2,0.12,here.z-620,26,0.06,1.4,0xFFFFFF,5);
        box(here.x+700,0,here.z-760,150,20,60,0xB8C4CE,1);
        box(here.x+700,14,here.z-729,130,4,0.4,0x38BDF8,5);
        box(here.x+560,0,here.z-760,16,52,16,0x64748B,1);
        box(here.x+560,52,here.z-760,26,9,26,0x7DD3FC,4); // control tower
        if(vehicle!=4)planeModel(here.x+760,here.z-620,Math.PI/2,0,t);
        if(vehicle!=5)heliModel(here.x+820,here.z-560,0,t);}
      if(vehicle==4)planeModel(px,pz,pyaw,alt,t);
      if(vehicle==5)heliModel(px,pz,pyaw,t);
      // bicycle/motorcycle
      if(!onBike)bikeModel(bikeX,bikeZ,0.6);else bikeModel(px,pz,pyaw);
      // police chase car
      if(policeActive){carModel(policeX,policeZ,Math.atan2(px-policeX,pz-policeZ),0x1D4ED8,t);
        box(policeX,1.75,policeZ,1.2,0.35,0.5,(int)(t*4)%2==0?0xEF4444:0x3B82F6,5);}
      // traffic cars on road to next region
      int hi=rs.indexOf(here);WorldData.Region nxt=rs.get((hi+1)%rs.size());
      for(int i=0;i<7;i++){double f=((t*0.008*(1+i*0.13)+i*0.17)%1.0);
        double x=here.x+(nxt.x-here.x)*f,z=here.z+(nxt.z-here.z)*f;
        if(!near(x,z,vd))continue;
        double yaw=Math.atan2(nxt.x-here.x,nxt.z-here.z);
        carModel(x+(i%2==0?1.8:-1.8)*Math.cos(yaw),z-(i%2==0?1.8:-1.8)*Math.sin(yaw),yaw+(i%2==0?0:Math.PI),
          new int[]{0xEF4444,0x3B82F6,0xF8FAFC,0x111827,0xF59E0B,0x10B981,0xEC4899}[i],t);}
      // pedestrians + animals
      int npcN=(timeOfDay>22||timeOfDay<6)?3:10;
      for(int i=0;i<npcN;i++){double a=t*0.05+i*2.4,rr=40+i*22;
        double x=here.x+Math.cos(a)*rr,z=here.z+Math.sin(a)*rr*0.7+60;
        if(near(x,z,vd))person(x,z,a+Math.PI/2,new int[]{0xEF4444,0x3B82F6,0xF59E0B,0x10B981,0xEC4899}[i%5],t+i);}
      animals(here,t,vd);
      birds(t);
      // player car + character
      carModel(carX,carZ,carYaw,paintColor(),t);
      if(skydiving){personY(px,pz,pyaw,lead==0?0x2563EB:0xE11D63,t,skyY-1.6);
        if(chute){cone(px,skyY+2.6,pz,4.6,1.7,0xE11D63,12,3);
          for(double a2=0;a2<6.28;a2+=1.57)box(px+Math.cos(a2)*2.2,skyY+1.2,pz+Math.sin(a2)*2.2,0.05,2.8,0.05,0xE2E8F0,0);}}
      else if(!driving&&vehicle==0){
        if(waterDepth>=1.1)swimmer(px,pz,pyaw,lead==0?0x2563EB:0xE11D63,t,diving,swimY);
        else if(waterDepth>0.12)personY(px,pz,pyaw,lead==0?0x2563EB:0xE11D63,t,-waterDepth*0.55);
        else person(px,pz,pyaw,lead==0?0x2563EB:0xE11D63,t);}
      {double pd2=waterDepthAt(partnerX,partnerZ);
       if(pd2>=1.1)swimmer(partnerX,partnerZ,Math.atan2(px-partnerX,pz-partnerZ),
         lead==0?0xE11D63:0x2563EB,t+3,false,-0.22+Math.sin(t*1.8+2)*0.12);
       else person(partnerX,partnerZ,Math.atan2(px-partnerX,pz-partnerZ),lead==0?0xE11D63:0x2563EB,t+3);}
      // wet drips + stroke splashes around player
      if(wetTimer>0&&waterDepth<=0.12)for(int i=0;i<10;i++){
        double a=hash(i,(int)(t*3))*6.28,yy=1.6-((t*2.2+hash(i,4)*1.6)%1.6);
        box(px+Math.cos(a)*0.42,yy,pz+Math.sin(a)*0.42,0.05,0.16,0.05,0x7DD3FC,2);}
      if(waterDepth>0.12&&vehicle==0&&speed>0.3)for(int i=0;i<12;i++){
        double a=i*0.52+t*2.4,rr=0.7+((t*1.4+i*0.23)%1.1);
        box(px+Math.cos(a)*rr,0.22+Math.sin(t*9+i)*0.14,pz+Math.sin(a)*rr,0.14,0.2,0.14,0xE0F2FE,2);}
      // jet ski model (parked at harbour until taken)
      if(vehicle==6)jetSki(px,pz,pyaw,t);
      else if(jetX!=0)jetSki(jetX,jetZ,jetYaw,t);
      else jetSki(here.x+205,here.z+95,0.8,t);
      if(petDog)animal(px+3,pz+3,pyaw,0.65,0xD6A15C,t);
      for(java.util.Map.Entry<String,double[]> e:peers.entrySet()){double[] st=e.getValue();
        if((int)st[0]!=mode)continue;
        if(st[4]==9)carModel(st[1],st[2],st[3],0x22C55E,t);
        else person(st[1],st[2],st[3],new int[]{0x22C55E,0xF59E0B,0x38BDF8,0xEC4899,0xA78BFA,0xF8FAFC}[(int)st[5]%6],t);
        box(st[1],3.2,st[2],0.4,0.4,0.4,0x22C55E,5);} // name marker
      if(!activity.isEmpty())box(actX,0,actZ,0.7,44,0.7,0x22C55E,5);
      if(wanted>0&&policeActive)disc(px,0.14,pz,120+wanted*40,0xEF4444,5); // search perimeter (flat ring disc)
      // car marker beam
      if(!driving)box(carX,0,carZ,0.22,18,0.22,0x38BDF8,5);
      // mission marker beam + ring
      if(activeMission!=null){box(activeMission.tx,0,activeMission.tz,0.3,30,0.3,0xE11D63,5);
        disc(activeMission.tx,0.25,activeMission.tz,14+Math.sin(t*3)*2,0xE11D63,5);}
      buildDetailWorld(here,t,vd);
      // destructible props: cones & crates near roads
      for(int i=0;i<14;i++){double x=here.x-200+i*32,z=here.z+95+((i*37)%50);
        if(!near(x,z,vd))continue;int key=hi*100+i;
        if(brokenProps.contains(key))continue;
        if(i%2==0)cone(x,0,z,0.35,0.8,0xF97316,8,0);else box(x,0,z,1.1,1.1,1.1,0xA16207,0);
        if(driving&&dist(px,pz,x,z)<2.6&&Math.abs(speed)>3){brokenProps.add(key);
          runOnUiThread(()->{wanted=Math.min(6,wanted+1);wantedTimer=40;toast("💥 Prop smashed! ★"+wanted);beep(ToneGenerator.TONE_PROP_NACK);});}}
      // falling petals/leaves + rain/snow particles + splashes/puddles
      particles(t,here);
      if(weather==1)for(int i=0;i<26;i++){double x=px-120+hash(i,3)*240,z=pz-120+hash(i,7)*240;
        disc(x,0.09,z,3+hash(i,9)*6,0x3B5B7A,2);}
    }
    int paintColor(){int[] c={0xE86A92,0x2E9E7B,0x2B6CB0,0x111827,0xF59E0B,0x7C3AED,0xF8FAFC,0xEF4444};
      return paint==0?GameLogic.CARS[carIdx].color:c[paint];}
    void shopBuilding(double x,double z,int wall,int roof,String kind){
      curTex=T_PLASTER;box(x,0,z,18,6.2,14,wall,1);curTex=-1;
      curTex=T_STONE;box(x,0,z,18.4,0.9,14.4,0xB8B2A6,0);curTex=-1;
      curTex=T_ROOF;prismRoof(x,6.2,z,19.8,3.3,15.8,roof,false);curTex=-1;
      curTex=T_WOOD;box(x,0,z-7.1,2.0,WorldData.DOOR_M,0.25,0xC9A87C,0);curTex=-1;
      // shopfront glass with mullions + warm interior glow
      box(x-5,1.1,z-7.15,6.4,2.9,0.18,0xFFE2B0,5);
      box(x+5,1.1,z-7.15,6.4,2.9,0.18,0xFFE2B0,5);
      for(int i=-2;i<=2;i++){box(x-5+i*1.6,1.1,z-7.28,0.14,2.9,0.1,0x5B4636,0);
        box(x+5+i*1.6,1.1,z-7.28,0.14,2.9,0.1,0x5B4636,0);}
      box(x-5,2.5,z-7.28,6.4,0.14,0.1,0x5B4636,0);box(x+5,2.5,z-7.28,6.4,0.14,0.1,0x5B4636,0);
      // noren curtain strips over door (cloth sway type 6)
      for(int i=-1;i<=1;i++)box(x+i*0.72,1.85,z-7.35,0.64,0.95,0.06,
        kind.equals("cafe")?0x7C2D12:0x1D4ED8,6);
      box(x,4.9,z-7.2,11,1.1,0.3,kind.equals("cafe")?0xF59E0B:0x38BDF8,5); // glowing sign
      // awning on posts + terrace tables/chairs/umbrella
      box(x,3.35,z-9.4,16.5,0.16,4.6,kind.equals("cafe")?0xB45309:0x0369A1,3);
      for(double sgn:new double[]{-7.8,7.8})cyl(x+sgn,0,z-11.4,0.09,3.35,0x5B4636,7,0);
      for(int i=-1;i<=1;i++){cyl(x+i*5,0,z-10,0.09,0.95,0x374151,7,4);
        cyl(x+i*5,0.95,z-10,0.95,0.09,0xF3E5D8,14,0);
        box(x+i*5-1.25,0,z-10,0.55,0.62,0.55,0x8D6E63,0);
        box(x+i*5+1.25,0,z-10,0.55,0.62,0.55,0x8D6E63,0);
        cyl(x+i*5,0.72,z-10,0.16,0.16,0xFFFFFF,10,4);} // coffee cups
      // paper lanterns on a string + lamp post + planter
      wire(x-8,4.6,z-8.6,x+8,4.6,z-8.6,0x1F2937);
      for(int i=0;i<7;i++){double lx=x-7+i*2.33,ly=4.28-Math.sin(i/6.0*Math.PI)*0.35;
        sphere(lx,ly,z-8.6,0.34,i%2==0?0xFFD9A0:0xF9A8D4,7,5);}
      box(x+8,0,z-9,0.35,3.4,0.35,0x374151,0);sphere(x+8,3.65,z-9,0.42,0xFDE68A,8,5);
      curTex=T_WOOD;box(x-8.6,0,z-8.2,2.4,0.85,1.1,0xC9A87C,0);curTex=-1;
      curTex=T_LEAF;card(x-8.6,0.8,z-8.2,2.6,1.5,0.4,0xE4EFD8);curTex=-1;}
    void carModel(double x,double z,double yaw,int col,double t){
      double susp=(driving&&x==carX)?Math.sin(t*22)*0.03*Math.min(1,Math.abs(speed)/20):0;
      double pitchB=(driving&&x==carX)?(gas?-0.02:brake?0.03:0):0;
      rbox(x,0.32+susp,z,WorldData.CAR_W,0.62,WorldData.CAR_L,yaw,col,4); // glossy paint
      rbox(x-Math.sin(yaw)*0.15,0.94+susp+pitchB,z-Math.cos(yaw)*0.15,1.6,0.52,2.3,yaw,0x16202E,4); // glass cabin
      rbox(x+Math.sin(yaw)*2.31,0.55,z+Math.cos(yaw)*2.31,1.5,0.28,0.08,yaw,0xFFF7CC,5); // headlights
      rbox(x-Math.sin(yaw)*2.31,0.6,z-Math.cos(yaw)*2.31,1.5,0.24,0.08,yaw,0xEF4444,5); // tail lights
      curRough=0.22f;
      // sloped hood + trunk decks (profile, not a slab)
      rbox(x+Math.sin(yaw)*1.72,0.86+susp,z+Math.cos(yaw)*1.72,1.66,0.16,1.25,yaw,shade(col,1.04),4);
      rbox(x-Math.sin(yaw)*1.78,0.92+susp,z-Math.cos(yaw)*1.78,1.66,0.16,1.05,yaw,shade(col,0.98),4);
      for(double[] w:new double[][]{{-0.82,1.45},{0.82,1.45},{-0.82,-1.45},{0.82,-1.45}}){
        double wx=x+w[0]*Math.cos(yaw)+w[1]*Math.sin(yaw),wz=z-w[0]*Math.sin(yaw)+w[1]*Math.cos(yaw);
        vdisc(wx,0.34,wz,0.345,0x14161A,0,yaw+Math.PI/2); // tyre sidewall
        vdisc(wx,0.34,wz,0.20,0x2A2E36,4,yaw+Math.PI/2);  // rim well
        for(int sp=0;sp<5;sp++){double sa=sp*1.256+(driving&&x==carX?t*Math.abs(speed)*0.9:0);
          rbox(wx+Math.sin(yaw)*Math.cos(sa)*0.11,0.34+Math.sin(sa)*0.11-0.045,
               wz+Math.cos(yaw)*Math.cos(sa)*0.11,0.30,0.09,0.09,yaw,0xC8CCD2,4);} // spokes
        vdisc(wx,0.34,wz,0.07,0xE5E7EB,4,yaw+Math.PI/2);} // hub cap
      curRough=0.88f;
      rbox(x-Math.sin(yaw)*2.05,1.18,z-Math.cos(yaw)*2.05,1.66,0.1,0.42,yaw,shade(col,0.75),4); // spoiler
      rbox(x-Math.sin(yaw)*2.0,0.92,z-Math.cos(yaw)*2.0,1.5,0.3,0.14,yaw,0x1F2937,0);
      for(double sgn:new double[]{-1,1}) // mirrors
        rbox(x+sgn*0.98*Math.cos(yaw)+Math.sin(yaw)*0.75,1.12,z-sgn*0.98*Math.sin(yaw)+Math.cos(yaw)*0.75,
          0.34,0.2,0.14,yaw,col,4);
      rbox(x+Math.sin(yaw)*2.32,0.34,z+Math.cos(yaw)*2.32,1.35,0.3,0.07,yaw,0x111827,4); // grille
      for(double sgn:new double[]{-0.55,0.55}) // exhausts
        rbox(x+sgn*Math.cos(yaw)-Math.sin(yaw)*2.34,0.24,z-sgn*Math.sin(yaw)-Math.cos(yaw)*2.34,
          0.17,0.17,0.24,yaw,0xC0C6CE,4);
      rbox(x,0.2,z,1.86,0.2,4.4,yaw,shade(col,0.68),4); // side skirts / lower body
      // drift smoke
      if(driving&&x==carX&&Math.abs(speed)>14&&Math.abs((steerL?-1:0)+(steerR?1:0)+joyX)>0.6)
        for(int i=0;i<6;i++)box(x-Math.sin(yaw)*(2+i),0.4+i*0.25,z-Math.cos(yaw)*(2+i),1+i*0.5,0.7,1+i*0.5,0xD1D5DB,0);
    }
    void person(double x,double z,double yaw,int col,double t){
      double bob=Math.abs(Math.sin(t*7))*0.06;
      rbox(x,0.85+bob,z,0.42,0.75,0.26,yaw,col,0); // torso / jacket
      rbox(x+Math.sin(yaw)*0.145,0.92+bob,z+Math.cos(yaw)*0.145,0.3,0.62,0.04,yaw,0xF8FAFC,0); // shirt front
      rbox(x,1.52+bob,z,0.2,0.14,0.2,yaw,0xE8B48C,0); // neck
      sphere(x,1.76+bob,z,0.165,0xF2C9A0,8,0); // head, skin (smooth sphere)
      sphere(x+Math.sin(yaw)*0.02,1.80+bob,z+Math.cos(yaw)*0.02,0.175,0x2B2118,8,0); // hair shell
      // close-up face: eyes, brows, nose, mouth (front of head)
      double fx=x+Math.sin(yaw)*0.145,fz=z+Math.cos(yaw)*0.145;
      for(double sgn:new double[]{-1,1}){
        rbox(fx+sgn*0.065*Math.cos(yaw),1.78+bob,fz-sgn*0.065*Math.sin(yaw),0.045,0.035,0.03,yaw,0x1F2937,0);
        rbox(fx+sgn*0.065*Math.cos(yaw),1.845+bob,fz-sgn*0.065*Math.sin(yaw),0.07,0.02,0.03,yaw,0x2B2118,0);}
      rbox(fx+Math.sin(yaw)*0.03,1.70+bob,fz+Math.cos(yaw)*0.03,0.05,0.09,0.06,yaw,0xE8B48C,0); // nose
      rbox(fx,1.615+bob,fz,0.09,0.025,0.03,yaw,0xB45309,0); // mouth
      // hair: cap + sides + ponytail variant by colour hash
      rbox(x,1.90+bob,z,0.31,0.13,0.31,yaw,0x2B2118,0);
      rbox(x-Math.sin(yaw)*0.1,1.66+bob,z-Math.cos(yaw)*0.1,0.3,0.42,0.14,yaw,0x2B2118,0);
      if((col&1)==1)rbox(x-Math.sin(yaw)*0.24,1.28+bob,z-Math.cos(yaw)*0.24,0.13,0.72,0.13,yaw,0x2B2118,3);
      double sw=Math.sin(t*7)*0.35;
      rbox(x+Math.sin(yaw+sw)*0.1,0,z+Math.cos(yaw+sw)*0.1,0.16,0.85,0.16,yaw,0x334155,0);
      rbox(x-Math.sin(yaw+sw)*0.1,0,z-Math.cos(yaw+sw)*0.1,0.16,0.85,0.16,yaw,0x1E293B,0);
      // arms swinging + hands + shoes
      for(double sgn:new double[]{-1,1}){
        double ax=x+sgn*0.3*Math.cos(yaw)+Math.sin(yaw+sw*sgn)*0.12;
        double az=z-sgn*0.3*Math.sin(yaw)+Math.cos(yaw+sw*sgn)*0.12;
        rbox(ax,0.82+bob,az,0.13,0.68,0.13,yaw,col,0);
        rbox(ax,0.72+bob,az,0.12,0.16,0.12,yaw,0xF2C9A0,0);
        rbox(x+sgn*0.11*Math.cos(yaw)+Math.sin(yaw)*0.09,0,z-sgn*0.11*Math.sin(yaw)+Math.cos(yaw)*0.09,
          0.15,0.1,0.3,yaw,0xF8FAFC,4);}}
    void animals(WorldData.Region r,double t,int vd){
      // cat near cafe, dog following loop, deer in fields/forest, panda in Chengdu
      double cx=r.x-48+Math.sin(t*0.4)*8,cz=r.z+30+Math.cos(t*0.33)*6;
      animal(cx,cz,t*0.4,0.45,0xF59E0B,t); // cat
      double dx=r.x+90+Math.sin(t*0.25)*60,dz=r.z+80+Math.cos(t*0.25)*45;
      animal(dx,dz,t*0.25+1.5,0.65,0x8D6E63,t+2); // dog
      if(r.biome==4||r.biome==7)for(int i=0;i<4;i++){
        double x=r.x-260+i*90+Math.sin(t*0.18+i)*30,z=r.z-180+Math.cos(t*0.15+i*2)*60;
        if(near(x,z,vd))animal(x,z,t*0.18+i,1.25,0xA97C50,t+i);} // deer
      if(mode==1&&r.name.startsWith("Chengdu"))for(int i=0;i<5;i++){
        double x=r.x-120+i*55+Math.sin(t*0.12+i*2)*14,z=r.z-140+Math.cos(t*0.1+i)*30;
        panda(x,z,t+i);}
    }
    void animal(double x,double z,double yaw,double h,int col,double t){
      rbox(x,h*0.45,z,h*0.42,h*0.5,h*1.05,yaw,col,0);
      rbox(x+Math.sin(yaw)*h*0.65,h*0.8,z+Math.cos(yaw)*h*0.65,h*0.4,h*0.42,h*0.45,yaw,col,0);
      for(double[] l:new double[][]{{-0.16,0.36},{0.16,0.36},{-0.16,-0.36},{0.16,-0.36}})
        rbox(x+l[0]*h*Math.cos(yaw)+l[1]*h*Math.sin(yaw),0,z-l[0]*h*Math.sin(yaw)+l[1]*h*Math.cos(yaw),
          h*0.13,h*0.5,h*0.13,yaw,shade(col,0.8),0);
      rbox(x-Math.sin(yaw)*h*0.62,h*0.75+Math.sin(t*6)*0.05,z-Math.cos(yaw)*h*0.62,h*0.12,h*0.5,h*0.12,yaw,col,3);}
    void panda(double x,double z,double t){double bob=Math.sin(t*2)*0.05;
      box(x,0.25+bob,z,1.0,0.95,1.5,0xF8FAFC,0);box(x,1.05+bob,z+0.85,0.75,0.7,0.7,0xF8FAFC,0);
      box(x-0.3,1.7+bob,z+0.85,0.28,0.28,0.2,0x111827,0);box(x+0.3,1.7+bob,z+0.85,0.28,0.28,0.2,0x111827,0);
      box(x-0.2,1.25+bob,z+1.22,0.2,0.24,0.05,0x111827,0);box(x+0.2,1.25+bob,z+1.22,0.2,0.24,0.05,0x111827,0);}
    void birds(double t){for(int f=0;f<3;f++)for(int i=0;i<9;i++){
      double a=t*0.07+f*2.1,x=px+Math.cos(a)*(180+f*90)+(i%3-1)*14,
             z=pz+Math.sin(a)*(180+f*90)+(i/3-1)*16,y=65+f*18+Math.sin(t*2+i)*3;
      double flap=Math.sin(t*10+i)*0.5;
      rbox(x,y,z,1.5,0.08,0.4,a,0x1F2937,6);rbox(x,y+flap*0.3,z,0.5,0.08,0.9,a,0x374151,6);}}
    void particles(double t,WorldData.Region here){
      int n=quality==0?60:quality==1?130:220;
      if(weather==1||weather==2||weather==4){for(int i=0;i<(weather==4?n*2:n);i++){
          double x=px-70+hash(i,1)*140,z=pz-70+hash(i,2)*140;
          double fall=weather==2?3.5:weather==4?38:26;
          double y=34-((t*fall+hash(i,3)*34)%34);
          if(weather!=2)box(x+(weather==4?Math.sin(t*3+i)*6:0),y,z,0.035,0.85,0.035,0xBFE3FF,0);
          else box(x+Math.sin(t+i)*1.5,y,z,0.16,0.16,0.16,0xFFFFFF,0);
          if(weather==1&&y<1.2)disc(x,0.1,z,0.5+hash(i,5)*0.7,0x9CC8E8,2);}} // splashes
      // falling cherry petals (Japan) / leaves
      for(int i=0;i<n/2;i++){double x=px-60+hash(i,11)*120,z=pz-60+hash(i,12)*120;
        double y=16-((t*0.9+hash(i,13)*16)%16);
        box(x+Math.sin(t*1.6+i)*2.2,y,z,0.22,0.04,0.22,mode==0?0xF9A8D4:0x84CC16,6);}
    }
    void buildWaterBodies(List<WorldData.Region> rs,WorldData.Region here,double t,int vd){
      for(WorldData.Region r:rs){if(dist(px,pz,r.x,r.z)>vd+950)continue;
        // river with banks, current foam streaks, bridge
        strip(r.x-850,r.z+430,r.x+850,r.z+430,68,0.14,0x1E7FA8,2);
        strip(r.x-850,r.z+396,r.x+850,r.z+396,5,0.1,0xC2B280,0);
        strip(r.x-850,r.z+464,r.x+850,r.z+464,5,0.1,0xC2B280,0);
        for(int i=0;i<16;i++){double x=r.x-800+((i*173+t*26)%1600);
          if(near(x,r.z+430,vd))strip(x,r.z+412+((i*47)%36),x+26,r.z+412+((i*47)%36),1.1,0.2,0xDFF4FF,8);}
        strip(r.x-60,r.z+372,r.x-60,r.z+488,13,5.5,0x94A3B8,0); // bridge deck
        for(double s3=-46;s3<=46;s3+=23)box(r.x-60,0,r.z+430+s3,9,5.5,4,0x64748B,0);
        // lake + pond: sandy rim, caustic floor, reeds, lilies
        disc(r.x+430,0.1,r.z-90,172,0xC2B280,0);disc(r.x+430,0.16,r.z-90,165,0x1D7FA8,2);
        disc(r.x+430,-2.6,r.z-90,158,0x8A9A6B,9);
        disc(r.x-270,0.1,r.z+300,98,0xC2B280,0);disc(r.x-270,0.16,r.z+300,92,0x2E9E8F,2);
        disc(r.x-270,-1.5,r.z+300,86,0x7A9A5B,9);
        disc(r.x+160,0.12,r.z+120,110,0xC2B280,0);disc(r.x+160,0.18,r.z+120,105,0x1D6FA5,2);
        // animated shoreline foam rings (waves lapping)
        double foam=1+Math.sin(t*1.6)*0.012;
        disc(r.x+430,0.2,r.z-90,166*foam,0xEAF7FF,8);
        disc(r.x-270,0.2,r.z+300,93*foam,0xEAF7FF,8);
        disc(r.x+160,0.22,r.z+120,106*foam,0xEAF7FF,8);
        curTex=T_SAND;disc(r.x+430,0.05,r.z-90,182,0xE8DCC0,0);curTex=-1;
        for(int i=0;i<20;i++){double a=i*0.85+hash(i,r.x)*2;
          double rx=r.x-270+Math.cos(a)*88,rz=r.z+300+Math.sin(a)*88;
          if(near(rx,rz,vd)){box(rx,0,rz,0.14,2.1,0.14,0x3F7A3A,3);
            cone(rx,2.0,rz,0.32,0.8,0x8D6E63,6,3);} // reeds + cattails
          double lx=r.x+430+Math.cos(a*1.7)*95,lz=r.z-90+Math.sin(a*1.7)*80;
          if(near(lx,lz,vd))disc(lx,0.22,lz,1.5,0x2E9E5B,3);} // lily pads
        // pool: tiled deck, lane lines, ladder, umbrellas
        box(r.x+215,0,r.z+215,44,0.5,27,0xE2E8F0,0);
        box(r.x+215,0.28,r.z+215,38,0.3,21,0x22B8CF,2);
        for(int i=-2;i<=2;i++)strip(r.x+197,r.z+215+i*4.2,r.x+233,r.z+215+i*4.2,0.35,0.46,0x1D4ED8,7);
        for(double s3:new double[]{-1,1}){box(r.x+197,0,r.z+215+s3*3,0.18,2.2,0.18,0xC0C6CE,4);
          box(r.x+197,2.0,r.z+215+s3*1.5,0.18,0.18,3.2,0xC0C6CE,4);}
        for(int i=0;i<4;i++){double ux=r.x+196+i*13,uz=r.z+196;
          box(ux,0,uz,0.16,3.1,0.16,0x64748B,0);cone(ux,3.0,uz,3.1,1.1,i%2==0?0xEC4899:0xF59E0B,9,3);
          box(ux+2.6,0.45,uz+1,2.2,0.35,0.9,0xF8FAFC,0);}}
      // underwater life around player + sunken wrecks/treasure (visible when diving)
      if(waterDepth>0.5){
        for(int i=0;i<16;i++){double a=t*0.35+i*0.9,rr=9+(i%5)*5;
          double fx=px+Math.cos(a)*rr,fz=pz+Math.sin(a)*rr,fy=-0.9-((i*37)%26)/10.0;
          rbox(fx,fy,fz,0.16,0.3,0.85,a+Math.PI/2,new int[]{0xF59E0B,0x38BDF8,0xF472B6,0xA3E635}[i%4],0);
          rbox(fx-Math.sin(a)*0.55,fy+0.05,fz-Math.cos(a)*0.55,0.05,0.42,0.4,a,0xE2E8F0,0);} // fish school
        for(int i=0;i<22;i++){double x=px-70+hash(i,31)*140,z=pz-70+hash(i,32)*140;
          if(waterDepthAt(x,z)>1.2){cone(x,-Math.min(3.4,waterDepthAt(x,z)),z,0.8,3.2,0x2E7D5B,6,3); // seaweed
            if(i%4==0){box(x+1.6,-Math.min(3.2,waterDepthAt(x,z))+0.4,z,0.35,1.3,0.35,0xF472B6,0);
              box(x+1.9,-Math.min(3.2,waterDepthAt(x,z))+1.2,z+0.3,0.3,0.9,0.3,0xFB923C,0);}}} // coral
        if(diving)for(int i=0;i<9;i++){ // light rays + bubbles underwater
          quad(new double[]{px-46+i*11,0.1,pz-60},new double[]{px-38+i*11,0.1,pz-60},
               new double[]{px-20+i*11,-8,pz-6},new double[]{px-30+i*11,-8,pz-6},0xBFEFFF,8);
          double by=-6+((t*1.5+i*0.8)%5.4);
          box(px+Math.sin(t*3+i)*1.6,by,pz+Math.cos(t*2.4+i)*1.6,0.16,0.16,0.16,0xE0F2FE,8);}}
      // sunken boat wreck + treasure chest in the lake
      {WorldData.Region r=here;
       rbox(r.x+486,-3.4,r.z-138,3.2,1.6,11,0.7,0x6B4F35,0);
       rbox(r.x+486,-1.9,r.z-138,0.3,4.6,0.3,0.7,0x5B4636,0);
       box(r.x+392,-4.3,r.z-52,1.7,1.0,1.2,0x7C4A21,0);
       box(r.x+392,-3.25,r.z-52,1.8,0.35,1.3,0xF59E0B,5);}
      // rain ripples on water near player
      if(weather==1&&waterDepth>0.1)for(int i=0;i<26;i++){
        double x=px-46+hash(i,(int)(t*2))*92,z=pz-46+hash(i+40,(int)(t*2))*92;
        if(waterDepthAt(x,z)>0.1)disc(x,0.24,z,0.7+((t*2.4+i)%1.4),0xDFF4FF,8);}
    }
    void swimmer(double x,double z,double yaw,int col,double t,boolean deep,double yOff){
      double y=0.32+yOff,stroke=Math.sin(strokePhase+t*0.0);
      // horizontal body, head up (surface) / streamlined (diving)
      rbox(x,y,z,0.44,0.34,1.05,yaw,col,0);
      rbox(x+Math.sin(yaw)*0.72,y+(deep?0.02:0.24),z+Math.cos(yaw)*0.72,0.27,0.3,0.27,yaw,0xF2C9A0,0);
      rbox(x+Math.sin(yaw)*0.72,y+(deep?0.3:0.52),z+Math.cos(yaw)*0.72,0.31,0.1,0.31,yaw,0x2B2118,0);
      for(double sgn:new double[]{-1,1}){ // alternating arm strokes
        double ph=strokePhase+(sgn>0?0:Math.PI);
        double ax=x+sgn*0.42*Math.cos(yaw)+Math.sin(yaw)*Math.cos(ph)*0.75;
        double az=z-sgn*0.42*Math.sin(yaw)+Math.cos(yaw)*Math.cos(ph)*0.75;
        rbox(ax,y+Math.max(0,Math.sin(ph))*0.42,az,0.15,0.15,0.78,yaw,0xF2C9A0,0);
        double kick=Math.sin(strokePhase*2+(sgn>0?0:Math.PI))*0.22; // flutter kick
        rbox(x+sgn*0.17*Math.cos(yaw)-Math.sin(yaw)*0.95,y+kick,z-sgn*0.17*Math.sin(yaw)-Math.cos(yaw)*0.95,
          0.16,0.16,0.85,yaw,0x334155,0);}
      disc(x,0.2,z,1.25,0xDFF4FF,8);} // wake foam
    void personY(double x,double z,double yaw,int col,double t,double yOff){
      double bob=Math.abs(Math.sin(t*5))*0.05;
      rbox(x,0.85+yOff+bob,z,0.42,0.75,0.26,yaw,col,0);
      rbox(x,1.6+yOff+bob,z,0.26,0.3,0.26,yaw,0xF2C9A0,0);
      rbox(x,1.88+yOff+bob,z,0.3,0.1,0.3,yaw,0x2B2118,0);
      disc(x,0.2,z,0.85,0xDFF4FF,8);}
    void jetSki(double x,double z,double yaw,double t){
      double bob=Math.sin(t*2.1+x)*0.09;
      rbox(x,0.12+bob,z,1.15,0.5,3.1,yaw,0xE11D63,4);
      rbox(x+Math.sin(yaw)*0.7,0.55+bob,z+Math.cos(yaw)*0.7,0.8,0.42,1.2,yaw,0x111827,4);
      rbox(x-Math.sin(yaw)*0.55,0.62+bob,z-Math.cos(yaw)*0.55,0.72,0.3,1.25,yaw,0x1F2937,0);
      rbox(x+Math.sin(yaw)*1.15,1.0+bob,z+Math.cos(yaw)*1.15,0.85,0.12,0.3,yaw,0x374151,4);
      if(vehicle==6&&speed>3)for(int i=0;i<7;i++)
        disc(x-Math.sin(yaw)*(2+i*2.4),0.2,z-Math.cos(yaw)*(2+i*2.4),1.1+i*0.8,0xDFF4FF,8);}
    void buildDetailWorld(WorldData.Region r,double t,int vd){
      // construction site: tower crane, scaffolding, workers, barriers
      double cx=r.x+330,cz=r.z+300;
      if(near(cx,cz,vd)){
        box(cx,0,cz,3,64,3,0xF59E0B,0);
        double ca=t*0.07;
        rbox(cx+Math.sin(ca)*26,62,cz+Math.cos(ca)*26,2,2,58,ca,0xF59E0B,0);
        rbox(cx-Math.sin(ca)*13,62,cz-Math.cos(ca)*13,3,3,16,ca,0xB45309,0);
        double hx=cx+Math.sin(ca)*46,hz=cz+Math.cos(ca)*46;
        box(hx,34,hz,0.12,28,0.12,0x374151,0);box(hx,31,hz,7,3,5,0x94A3B8,0); // hanging load
        for(int i=0;i<5;i++){box(cx-46+i*4,0,cz+34,0.3,26,0.3,0x9CA3AF,0);
          box(cx-46+i*4,13,cz+34,0.3,0.3,16,0x9CA3AF,0);}
        box(cx-38,0,cz+34,34,24,30,0xCBD5E1,1); // unfinished block
        for(int i=0;i<6;i++)box(cx-58+i*11,0,cz+56,6,1.1,0.6,i%2==0?0xF97316:0xF8FAFC,5);
        for(int i=0;i<4;i++)person(cx-30+i*17+Math.sin(t*0.6+i)*4,cz+48,1.2,0xF97316,t+i);}
      // beach bar + pool party by the harbour/pond
      double bx=r.x+238,bz=r.z+168;
      if(near(bx,bz,vd)){
        box(bx,0,bz,20,4.6,12,0x8D6E63,1);cone(bx,4.6,bz,14,3.4,0xD97706,6,3);
        box(bx,3.6,bz-6.2,15,1.1,0.3,0xEC4899,5);
        for(int i=0;i<5;i++){box(bx-8+i*4,0,bz-10,0.9,1.15,0.9,0x5B4636,0);
          person(bx-8+i*4,bz-12,0.4,new int[]{0xEF4444,0x38BDF8,0xF59E0B,0x10B981,0xEC4899}[i],t+i*1.7);}
        for(int i=0;i<4;i++){double ux=bx-24+i*15,uz=bz+26;
          box(ux,0,uz,0.16,3.2,0.16,0x64748B,0);cone(ux,3.1,uz,3.4,1.2,i%2==0?0x38BDF8:0xF472B6,9,3);
          box(ux+2.8,0.4,uz+1,2.4,0.35,0.95,0xF8FAFC,0);}}
      // animal encounters: panther (forest), croc (river), dolphins (sea), turtle (beach)
      if(r.biome==4||r.biome==2){double x=r.x-340+Math.sin(t*0.16)*70,z=r.z-240+Math.cos(t*0.13)*50;
        if(near(x,z,vd))animal(x,z,t*0.16+1.4,1.05,0x1F2937,t);}
      {double x=r.x-420+((t*7)%840),z=r.z+430+Math.sin(t*0.8)*9;
       if(near(x,z,vd)){rbox(x,0.22,z,0.85,0.42,3.6,Math.PI/2,0x3F6212,0);
         rbox(x+2.1,0.26,z,1.3,0.3,0.62,Math.PI/2,0x4D7C0F,0);
         box(x-2.4,0.3,z,1.9,0.24,0.4,0x3F6212,3);}} // crocodile in river
      for(int i=0;i<5;i++){double x=r.x+520+i*46,z=r.z+560+Math.sin(t*1.6+i*1.3)*26;
        if(near(x,z,vd)){double leap=Math.max(0,Math.sin(t*1.6+i*1.3))*2.6;
          rbox(x,0.25+leap,z,0.55,0.55,2.5,0.7,0x7FB6CC,4);
          cone(x,0.75+leap,z-0.2,0.4,0.7,0x5B93AC,4,0);}} // dolphins leaping
      {double x=r.x+300+Math.sin(t*0.1)*30,z=r.z+520;
       if(near(x,z,vd)){disc(x,0.32,z,1.15,0x4D7C0F,0);box(x,0.3,z+1.35,0.42,0.4,0.55,0x65A30D,0);
         for(double[] l:new double[][]{{-1,0.7},{1,0.7},{-1,-0.7},{1,-0.7}})
           box(x+l[0],0.12,z+l[1],0.55,0.22,0.8,0x65A30D,0);}} // sea turtle
      // multi-level supercar garage with ramps + balcony view deck
      double gx=r.x-390,gz=r.z+250;
      if(near(gx,gz,vd))for(int lvl=0;lvl<4;lvl++){
        box(gx,lvl*7,gz,72,0.8,52,0x475569,0);
        for(int i=0;i<5;i++)carModel(gx-26+i*13,gz-14+lvl*2,0,
          new int[]{0xEF4444,0xF59E0B,0x38BDF8,0xA78BFA,0xF8FAFC}[(i+lvl)%5],t);
        if(lvl<3)strip(gx+30,gz+18,gx-30,gz+18,8,lvl*7+3.5,0x64748B,0);}
    }
    void buildRegion(WorldData.Region r,double t,int vd){
      // street grid roads inside region
      double gr=r.r*0.62;
      for(double s=-gr;s<=gr;s+=90){
        curTex=T_ASPHALT;curRough=weather==1?0.25f:0.92f;
        if(near(r.x+s,r.z,vd+400))strip(r.x+s,r.z-gr,r.x+s,r.z+gr,7,0.05,0xD8DCE2,weather==1?4:0);
        if(near(r.x,r.z+s,vd+400))strip(r.x-gr,r.z+s,r.x+gr,r.z+s,7,0.05,0xD8DCE2,weather==1?4:0);
        curTex=-1;curRough=0.88f;}
      // buildings on blocks (deterministic streaming)
      double step=52;
      for(double gx=r.x-gr;gx<r.x+gr;gx+=step)for(double gz=r.z-gr;gz<r.z+gr;gz+=step){
        if(!near(gx,gz,vd))continue;
        double hsh=hash(gx*0.01+mode*7,gz*0.01);
        double dC=dist(gx,gz,r.x,r.z);if(dC>gr)continue;
        if(Math.abs(gx-r.x)<70&&Math.abs(gz-(r.z+70))<90)continue; // plaza/shops clear
        if(hsh<0.30){ // trees / park
          tree(gx+hash(gx,gz)*20-10,gz+hash(gz,gx)*20-10,r,t);
          if(hsh<0.12)tree(gx+14,gz+12,r,t);
          // flowers & grass tufts
          for(int i=0;i<4;i++)box(gx-14+i*8,0,gz+16,0.5,0.55,0.5,
            new int[]{0xF472B6,0xFACC15,0xFFFFFF,0xA78BFA}[i],3);
          curTex=T_GRAVEL;strip(gx-22,gz-18,gx+22,gz+18,2.4,0.07,0xE8E0D0,0);curTex=-1;
          curTex=T_COBBLE;disc(gx,0.06,gz,5.5,0xD8D2C4,0);curTex=-1;
          for(int i=0;i<7;i++){curTex=T_LEAF;
            card(gx-18+hash(gx+i,gz)*36,0,gz-18+hash(gz,gx+i)*36,1.5,1.1,i*0.8,0xC8E0B0);
            card(gx-18+hash(gx+i,gz)*36,0,gz-18+hash(gz,gx+i)*36,1.5,1.1,i*0.8+1.57,0xC8E0B0);
            curTex=-1;}
          continue;}
        double hgt;int wall;
        switch(r.biome){
          case 8:hgt=34+hsh*95;wall=new int[]{0x1E293B,0x312E81,0x0F3B4C,0x3B0764}[(int)(hsh*4)%4];break;
          case 0:hgt=14+hsh*38;wall=new int[]{0xD6C7B2,0xB8C4CE,0xE7D8C9,0x9FB3C8}[(int)(hsh*4)%4];break;
          case 3:hgt=9+hsh*20;wall=0xE8EEF2;break;
          case 5:hgt=6+hsh*10;wall=0xE3C08D;break;
          default:hgt=6+hsh*13;wall=new int[]{0xF3E5D8,0xE8DCC8,0xE4E0D4,0xF0E0E0}[(int)(hsh*4)%4];}
        double w=16+hsh*14,d=16+hash(gz,gx)*12;
        // textured walls: plaster / brick / concrete by building, tinted
        curTex=r.biome==8?(hsh<0.5?T_CONCWALL:T_CONCRETE):(hsh<0.32?T_PLASTER:hsh<0.55?T_BRICK:hsh<0.78?T_CONCWALL:hsh<0.9?T_WOOD:T_BAMBOO);
        box(gx,0,gz,w,hgt,d,wall,1);curTex=-1; // windows via shader (3 m floors)
        if(hgt>26&&hsh>0.45){ // setback upper tower (varied silhouette)
          curTex=T_CONCWALL;box(gx,hgt,gz,w*0.62,7+hsh*12,d*0.62,shade(wall,1.08),1);curTex=-1;
          box(gx,hgt+7+hsh*12,gz,w*0.66,0.6,d*0.66,0x8A929E,0);}
        if((r.biome==0||r.biome==8)&&hsh>0.62) // vertical neon sign (city)
          box(gx+w/2+0.35,hgt*0.35,gz-d/2,0.5,hgt*0.5,1.5,
            new int[]{0xEC4899,0x22D3EE,0xFACC15,0xA78BFA,0x34D399}[(int)(hsh*13)%5],5);
        // drainpipes on facade
        cyl(gx-w/2+0.4,0.3,gz-d/2-0.28,0.09,hgt-0.6,0x7A828C,6,4);
        // stone base course + corner trim
        curTex=T_STONE;box(gx,0,gz,w+0.35,0.9,d+0.35,0xB8B2A6,0);curTex=-1;
        // roof: tiled pitched prism for low buildings, slab + tank for towers
        if(hgt<22){curTex=T_ROOF;
          prismRoof(gx,hgt,gz,w+1.6,2.6+hsh*1.6,d+1.6,new int[]{0x5B6B7A,0x8A4B3A,0x3E5C50,0x74655A,0x2F4A6B}[(int)(hsh*11)%5],hash(gz,gx)>0.5);
          curTex=-1;
          // gutters + downpipes
          cyl(gx-w/2-0.55,0.4,gz-d/2-0.55,0.09,hgt-0.4,0x6B7280,6,4);
          cyl(gx+w/2+0.55,0.4,gz+d/2+0.55,0.09,hgt-0.4,0x6B7280,6,4);}
        else{curTex=T_CONCRETE;box(gx,hgt,gz,w+0.6,0.7,d+0.6,0x8A929E,0);curTex=-1;
          cyl(gx+w*0.25,hgt+0.7,gz,1.7,2.8,0x9AA3AD,12,4); // water tank
          box(gx-w*0.3,hgt+0.7,gz+d*0.2,0.25,7,0.25,0x9CA3AF,0);
          box(gx-w*0.3,hgt+7.7,gz+d*0.2,0.6,0.6,0.6,0xEF4444,5);} // antenna beacon
        // door (2.1 m) wood + step + sign + awning at street level
        curTex=T_WOOD;box(gx,0,gz-d/2-0.12,1.8,WorldData.DOOR_M,0.22,0xC9A87C,0);curTex=-1;
        curTex=T_STONE;box(gx,0,gz-d/2-0.9,3.2,0.28,1.7,0xC4BEB2,0);curTex=-1;
        if(hsh>0.55)box(gx,3.4,gz-d/2-0.25,w*0.7,1.0,0.3,
          new int[]{0xEF4444,0x22C55E,0x3B82F6,0xF59E0B,0xEC4899}[(int)(hsh*9)%5],5);
        if(hsh>0.75)box(gx,2.7,gz-d/2-1.4,w*0.8,0.18,2.8,0x0F766E,3); // awning cloth sway
        box(gx,hgt-0.35,gz,w+0.9,0.55,d+0.9,shade(wall,0.82),0); // cornice
        if(hgt>16)for(double fy=6;fy<hgt-3;fy+=6){
          box(gx,fy,gz-d/2-0.85,w*0.72,0.22,1.7,0x8A97A5,0); // balcony slab
          box(gx,fy+0.22,gz-d/2-1.62,w*0.72,0.95,0.09,0x5B6B7A,4); // balcony rail glass
          box(gx-w*0.24,fy+0.22,gz-d/2-0.5,1.15,0.85,0.55,0xC8CCD2,4);} // AC unit
        box(gx,0.12,gz-d/2-0.1,w*0.92,2.6,0.18,0x7FB6CC,4); // ground-floor glass
        // low stone garden wall + hedge for houses
        if(hgt<15&&hsh>0.35){curTex=T_STONE;
          box(gx,0,gz-d/2-4.6,w*0.95,1.05,0.42,0xB8B2A6,0);curTex=-1;
          box(gx,1.05,gz-d/2-4.6,w*0.95,0.5,0.6,0x3E7C3A,3);}
      }
      // street lamps along main street
      for(double s=-gr;s<gr;s+=55){if(!near(r.x+s,r.z+70,vd))continue;
        box(r.x+s,0,r.z+66,0.22,5.2,0.22,0x374151,0);
        boolean lampOn=timeOfDay>17.5||timeOfDay<6;
        box(r.x+s,5.2,r.z+66,0.65,0.4,0.65,lampOn?0xFDE68A:0x9CA3AF,5);
        box(r.x+s,5.2,r.z+70.6,0.22,0.22,4.4,0x374151,0);
        if(lampOn){disc(r.x+s,0.14,r.z+72,7.5,0xFDE68A,8);
          disc(r.x+s,0.16,r.z+72,3.6,0xFFF3C4,8);}}
      // utility poles with sagging wires (HANAMI street detail)
      double prevPoleX=0;boolean havePole=false;
      for(double s2=-gr;s2<gr;s2+=46){double poleX=r.x+s2,poleZ=r.z+58;
        if(!near(poleX,poleZ,vd)){havePole=false;continue;}
        curTex=T_WOOD;cyl(poleX,0,poleZ,0.17,9.5,0x8A7A66,8,0);curTex=-1;
        box(poleX,8.6,poleZ,2.6,0.18,0.18,0x5B4636,0);
        box(poleX,7.7,poleZ,2.0,0.16,0.16,0x5B4636,0);
        cyl(poleX+0.55,7.9,poleZ,0.42,1.15,0x6B7280,10,4); // transformer can
        if(havePole){wire(prevPoleX,8.6,poleZ,poleX,8.6,poleZ,0x1F2937);
          wire(prevPoleX,7.7,poleZ,poleX,7.7,poleZ,0x1F2937);
          wire(prevPoleX,9.4,poleZ,poleX,9.4,poleZ,0x1F2937);}
        prevPoleX=poleX;havePole=true;}
      // glowing vending machines near plaza
      for(int i=0;i<3;i++){double vx=r.x-38+i*7,vz=r.z+52;if(!near(vx,vz,vd))continue;
        box(vx,0,vz,1.25,1.95,0.85,new int[]{0xDC2626,0x2563EB,0x059669}[i],4);
        box(vx,0.55,vz-0.46,0.95,1.25,0.06,0xDFF4FF,5);
        for(int k=0;k<6;k++)box(vx-0.32+(k%3)*0.32,0.78+(k/3)*0.52,vz-0.5,0.2,0.34,0.05,
          new int[]{0xF59E0B,0xEC4899,0x22C55E,0x38BDF8,0xEF4444,0xA78BFA}[k],5);}
      // flags (cloth wind)
      for(int i=0;i<6;i++){double x=r.x-150+i*60,z=r.z+118;if(!near(x,z,vd))continue;
        box(x,0,z,0.18,7,0.18,0x6B7280,0);
        box(x+1.5,5.9,z,3.0,1.7,0.08,mode==0?0xF8FAFC:0xDC2626,6);
        if(mode==0)disc(x+1.5,6.75,z-0.06,0.42,0xDC2626,6);}
    }
    void tree(double x,double z,WorldData.Region r,double t){
      double hsh=hash(x,z);
      if(r.biome==4&&hsh<0.55){ // bamboo cluster: segmented culms + leaf cards
        for(int i=0;i<7;i++){double bx=x+(hash(x+i,z)-0.5)*7,bz=z+(hash(z,x+i)-0.5)*7;
          double bh=9+hsh*5+hash(i,x)*2.5;
          cyl(bx,0,bz,0.15,bh,0x5FA85F,7,3);
          for(double sy=1.6;sy<bh;sy+=1.6)cyl(bx,sy,bz,0.175,0.14,0x3E7C3A,7,3);
          curTex=T_LEAF;card(bx,bh-2.6,bz,3.6,3.4,i*0.9,0xD8E8C8);
          card(bx,bh-2.2,bz,3.2,3.0,i*0.9+1.57,0xC8DCB4);curTex=-1;}return;}
      boolean cherry=mode==0&&hsh<0.45&&season!=3;
      curTex=T_WOOD;cyl(x,0,z,0.30,3.6,0x9A8468,9,0);curTex=-1; // trunk
      // gnarled branches reaching into canopy
      for(int i=0;i<5;i++){double a=i*1.26+hsh*3;
        double bx=x+Math.cos(a)*1.7,bz=z+Math.sin(a)*1.7;
        wire(x,3.1,z,bx,5.2+hsh,bz,0x5B4636);
        cyl(bx,4.6+hsh*0.5,bz,0.10,1.6,0x6B5340,6,3);}
      int core=season==3||r.biome==3?0xDCE9E2:season==2?0xB45309:cherry?0xD98CAE:0x2F5D2E; // shaded canopy core
      curTex=cherry?T_CHERRY:T_LEAF;
      int tint=season==3||r.biome==3?0xEDF4F8:season==2?0xF0B27A:cherry?0xFFFFFF:0xE4EFD8;
      // layered alpha foliage cards at varied yaw/height — dappled real shadows
      card(x,3.9,z,6.4+hsh*1.6,4.6,hsh*3,tint);
      card(x,3.9,z,6.4+hsh*1.6,4.6,hsh*3+1.57,tint);
      card(x+0.9,5.6,z-0.6,5.2,4.0,hsh*3+0.78,tint);
      card(x-0.8,5.9,z+0.7,4.8,3.8,hsh*3+2.35,tint);
      card(x,7.2,z,3.9,3.2,hsh*3+0.4,tint);
      card(x+1.6,4.6,z+1.2,4.2,3.4,hsh*3+1.1,tint);
      card(x-1.7,4.8,z-1.1,4.0,3.2,hsh*3+2.8,tint);
      curTex=-1;}
    void planeModel(double x,double z,double yaw,double altitude,double t){
      double y=1.6+altitude;
      rbox(x,y,z,3.4,3.2,34,yaw,0xF8FAFC,4); // fuselage (real ~34 m jet)
      rbox(x+Math.sin(yaw)*17,y+0.4,z+Math.cos(yaw)*17,2.6,2.4,4,yaw,0x16202E,4); // cockpit
      rbox(x,y+0.7,z-1,30,0.35,5.5,yaw,0xE2E8F0,4); // wing 30 m span
      rbox(x-Math.sin(yaw)*16,y+3.4,z-Math.cos(yaw)*16,0.4,6,5,yaw,mode==0?0xE11D63:0x059669,4); // tail
      rbox(x-Math.sin(yaw)*16,y+1.4,z-Math.cos(yaw)*16,11,0.3,3.4,yaw,0xE2E8F0,4);
      for(double sgn:new double[]{-1,1})rbox(x+sgn*7*Math.cos(yaw),y-1.2,z-sgn*7*Math.sin(yaw),1.8,1.8,4.4,yaw,0x334155,4);}
    void heliModel(double x,double z,double yaw,double t){
      double y=1.2+alt;
      rbox(x,y,z,2.6,2.6,11,yaw,0x0F766E,4);
      rbox(x+Math.sin(yaw)*5.2,y+0.3,z+Math.cos(yaw)*5.2,2.2,1.9,2.4,yaw,0x16202E,4);
      rbox(x-Math.sin(yaw)*8,y+0.7,z-Math.cos(yaw)*8,0.5,1.4,6,yaw,0x0F766E,4);
      double rot=t*28;
      rbox(x,y+2.1,z,13,0.09,0.55,rot,0x1F2937,0);rbox(x,y+2.1,z,13,0.09,0.55,rot+Math.PI/2,0x374151,0);}
    void bikeModel(double x,double z,double yaw){
      rbox(x,0.55,z,0.28,0.5,1.9,yaw,0xDC2626,4);
      for(double sgn:new double[]{-0.8,0.8})
        rbox(x+Math.sin(yaw)*sgn,0,z+Math.cos(yaw)*sgn,0.14,0.66,0.66,yaw,0x111111,0);
      rbox(x-Math.sin(yaw)*0.2,0.95,z-Math.cos(yaw)*0.2,0.5,0.14,0.7,yaw,0x1F2937,0);}
    void buildInterior(double t){
      double x0=inX,z0=inZ;double W2=interiorType.contains("Mall")?34:22,D2=interiorType.contains("Mall")?26:17;
      int wallC=interiorType.contains("Hospital")?0xEFF6FF:interiorType.contains("Mall")?0xFDF2F8:0xF5EFE6;
      curTex=interiorType.contains("Mall")||interiorType.contains("Hospital")?T_MARBLE:T_FLOOR;
      curRough=0.32f;flatQuad(x0-W2,z0-D2,x0+W2,z0+D2,0,0xE8DCC8,4);curTex=-1;curRough=0.88f;
      flatQuad(x0-W2,z0-D2,x0+W2,z0+D2,4.4,0xE5E7EB,0); // ceiling
      curTex=T_PLASTER;
      box(x0,0,z0-D2,W2*2,4.4,0.4,wallC,1);box(x0,0,z0+D2,W2*2,4.4,0.4,wallC,1);
      box(x0-W2,0,z0,0.4,4.4,D2*2,wallC,1);box(x0+W2,0,z0,0.4,4.4,D2*2,wallC,1);curTex=-1;
      // windows + door + name plate glow
      for(int i=-2;i<=2;i++)box(x0+i*8,1.5,z0-D2+0.25,4.6,2.0,0.15,0xBAE6FD,4);
      box(x0,0,z0+D2-0.25,2.0,WorldData.DOOR_M,0.2,0x5B4636,0);
      box(x0,3.3,z0-D2+0.3,12,1.0,0.2,0xF59E0B,5);
      // ceiling lights
      for(int i=-2;i<=2;i++)for(int j=-1;j<=1;j++)
        box(x0+i*9,4.15,z0+j*9,2.6,0.18,1.1,0xFFF7CC,5);
      // room dividers
      box(x0-W2*0.35,0,z0,0.3,3.4,D2*1.1,shade(wallC,0.92),0);
      box(x0+W2*0.4,0,z0-D2*0.3,W2*0.9,3.4,0.3,shade(wallC,0.88),0);
      // furniture by type (deterministic per building seed)
      Random rnd=new Random(inSeed+inFloor*77);
      for(int i=0;i<14;i++){double fx=x0-W2+4+rnd.nextDouble()*(W2*2-8),
          fz=z0-D2+4+rnd.nextDouble()*(D2*2-8);
        if(Math.abs(fx-px)<3&&Math.abs(fz-pz)<3)continue;
        int kind=rnd.nextInt(5);
        if(interiorType.contains("Mall")||interiorType.contains("Shop")||interiorType.contains("Showroom")){
          box(fx,0,fz,4.6,1.5,1.6,0xE2E8F0,0); // shelf/counter
          for(int k=0;k<5;k++)box(fx-1.8+k*0.9,1.5,fz,0.62,0.8,0.62,
            new int[]{0xEF4444,0xF59E0B,0x22C55E,0x3B82F6,0xEC4899}[k],5);}
        else if(kind==0){box(fx,0,fz,3.4,0.95,1.5,0x7C5C3E,0);box(fx,0.95,fz,3.4,0.7,0.35,0x8D6E63,0);} // sofa
        else if(kind==1){box(fx,0,fz,2.2,0.78,1.3,0xA16207,0);
          box(fx-0.7,0,fz+1.1,0.55,0.9,0.55,0x5B4636,0);box(fx+0.7,0,fz+1.1,0.55,0.9,0.55,0x5B4636,0);} // table+chairs
        else if(kind==2){box(fx,0,fz,2.0,0.62,3.2,0xE0E7FF,0);box(fx,0.62,fz-1.1,1.8,0.3,0.8,0xFFFFFF,0);} // bed
        else if(kind==3){box(fx,0,fz,3.6,2.5,0.7,0x6B4F35,0);
          for(int k=0;k<6;k++)box(fx-1.4+k*0.55,0.5,fz+0.42,0.4,1.5,0.12,
            new int[]{0xEF4444,0x3B82F6,0x22C55E,0xF59E0B,0xA78BFA,0xEC4899}[k],0);} // bookshelf
        else{box(fx,0,fz,2.6,1.5,0.18,0x111827,4);box(fx,0.3,fz+0.5,2.2,0.5,0.7,0x374151,0);}} // TV
      if(interiorType.contains("Showroom"))for(int k=0;k<3;k++)
        carModel(x0-13+k*13,z0+8,0.3,GameLogic.CARS[k+1].color,t);
      if(interiorType.contains("Mall")){ // escalators + shop fronts
        for(int i=0;i<8;i++)box(x0-16+i*2.2,i*0.42,z0-12,2.2,0.42,3.2,0x94A3B8,4);
        for(int i=0;i<6;i++)box(x0-W2+7+i*11,0,z0-D2+3,9,3.6,0.4,
          new int[]{0xEC4899,0x38BDF8,0xF59E0B,0x22C55E,0xA78BFA,0xEF4444}[i],5);}
      if(interiorType.contains("Hospital"))for(int i=0;i<5;i++){
        box(x0-16+i*8,0,z0+9,2.0,0.75,3.4,0xF8FAFC,0);box(x0-16+i*8,0.75,z0+7.8,1.8,0.28,0.8,0xBAE6FD,0);}
      if(interiorType.contains("School"))for(int i=0;i<8;i++)
        box(x0-18+(i%4)*9,0,z0-6+(i/4)*10,2.4,0.8,1.4,0xD6C7B2,0);
      // occupants with schedule (fewer at night)
      int occ=(timeOfDay>22||timeOfDay<6)?1:5;
      for(int i=0;i<occ;i++){double ox=x0-14+i*7+Math.sin(t*0.4+i*2)*2.4,
          oz=z0-8+((i*53)%16)+Math.cos(t*0.3+i)*1.8;
        person(ox,oz,t*0.4+i,new int[]{0xEF4444,0x3B82F6,0x10B981,0xF59E0B,0xEC4899}[i%5],t+i);}
      // elevator + lobby (mall/hotel/hospital/office) with floor indicator
      if(interiorType.contains("Mall")||interiorType.contains("Hotel")||
         interiorType.contains("Hospital")||interiorType.contains("Office")){
        box(x0+W2-5,0,z0-D2+4,5.4,4.0,0.5,0x9AA3AD,4);
        box(x0+W2-6.2,0,z0-D2+4.3,2.3,3.3,0.24,0xC0C6CE,4);
        box(x0+W2-3.8,0,z0-D2+4.3,2.3,3.3,0.24,0xB8C0CA,4);
        box(x0+W2-5,3.62,z0-D2+4.35,1.7,0.42,0.16,0xF59E0B,5);
        box(x0-W2+7,0,z0-D2+6,7.5,1.25,2.2,0x334155,0); // reception desk
        box(x0-W2+7,1.25,z0-D2+6,7.5,0.16,2.2,0xF59E0B,5);
        person(x0-W2+7,z0-D2+8.2,Math.PI,0x1D4ED8,t+1);}
      // house: fish tank, sliding glass doors, deck + grill + coolers + outdoor gym
      if(interiorType.contains("House")||interiorType.contains("Apartment")){
        box(x0-W2+4.6,0.75,z0-6,4.8,2.1,1.5,0x7DD3FC,2); // fish tank water
        box(x0-W2+4.6,0,z0-6,5.1,0.75,1.8,0x5B4636,0);
        for(int i=0;i<7;i++){double fx=x0-W2+3+((t*0.7+i*0.83)%3.2);
          box(fx,1.25+Math.sin(t*2+i)*0.4,z0-6+Math.sin(i*2.4)*0.4,0.42,0.2,0.14,
            new int[]{0xF59E0B,0x38BDF8,0xF472B6}[i%3],5);}
        box(x0+6,0,z0+D2-0.4,11,3.6,0.22,0xBAE6FD,4); // sliding doors
        box(x0+6,3.6,z0+D2-0.4,11,0.3,0.3,0x374151,0);
        flatQuad(x0-2,z0+D2,x0+16,z0+D2+11,0.16,0xA97C50,0); // deck
        box(x0+13,0.16,z0+D2+7,2.2,1.25,1.5,0x1F2937,4); // grill
        box(x0+13,1.5+Math.sin(t*6)*0.08,z0+D2+7,1.7,0.35,1.1,0xF97316,5);
        box(x0+9.5,0.16,z0+D2+8.5,1.5,1.0,1.0,0x38BDF8,0); // cooler
        box(x0-1,0.16,z0+D2+7,3.6,0.5,1.1,0x334155,0); // outdoor gym bench
        box(x0-1,1.15,z0+D2+7,3.9,0.14,0.14,0x9CA3AF,4);
        for(double sgn:new double[]{-1,1})disc(x0-1+sgn*1.95,0.75,z0+D2+7,0.62,0x111827,0);}
      // loot crate + plant
      box(x0+W2-4,0.4+Math.sin(t*2.4)*0.12,z0+D2-4,1.5,1.5,1.5,0xF59E0B,5);
      box(x0-W2+3,0,z0+D2-3,0.9,0.9,0.9,0xB45309,0);cone(x0-W2+3,0.9,z0+D2-3,1.3,2.6,0x2E9E5B,8,3);
      person(px,pz,pyaw,0xE11D63,t);
    }
    /** ridged mountain mesh: noise-displaced rings, rock below, snow cap, forest base */
    void mountain(double x,double z,double r,double h,double seed,double snowFrac){
      int rings=12,seg=44;
      double[][] px2=new double[rings+1][seg],py2=new double[rings+1][seg],pz2=new double[rings+1][seg];
      for(int i=0;i<=rings;i++){double f=i/(double)rings; // 0 base -> 1 summit
        double rr=r*Math.pow(1-f,0.82)+2;
        double yy=h*Math.pow(f,1.35);
        for(int j=0;j<seg;j++){double a=j*2*Math.PI/seg;
          double nse=0.72+0.5*hash(seed+j*3.7,i*9.1)+0.22*Math.sin(a*5+seed);
          double rad=rr*(0.90+0.10*Math.sin(a*3+seed+i*0.7)+0.06*Math.sin(a*7+seed*2-i));
          px2[i][j]=x+Math.cos(a)*rad;pz2[i][j]=z+Math.sin(a)*rad;
          py2[i][j]=i==rings?h:yy*(0.94+0.10*Math.sin(a*4+seed+i));}}
      for(int i=0;i<rings;i++)for(int j=0;j<seg;j++){
        int j2=(j+1)%seg;double f=(i+0.5)/rings;
        curTex=f>snowFrac?T_SNOW:f>0.45?T_ROCK:T_GRASS;
        int col=f>snowFrac?0xFFFFFF:f>0.45?0x9AA5B2:0x7FA66B;
        double[] a={px2[i][j],py2[i][j],pz2[i][j]},b={px2[i][j2],py2[i][j2],pz2[i][j2]},
                 c={px2[i+1][j2],py2[i+1][j2],pz2[i+1][j2]},d={px2[i+1][j],py2[i+1][j],pz2[i+1][j]};
        quad(a,b,c,d,col,0);}
      curTex=-1;}
    void landmark(WorldData.Region r,double t){
      String n=r.name;
      if(n.contains("Fuji")){mountain(r.x-500,r.z-650,780,560,3.1,0.68);
        mountain(r.x-1150,r.z-520,430,210,7.7,0.8);
        mountain(r.x+180,r.z-760,520,250,5.3,0.82);
        mountain(r.x-240,r.z-560,340,190,9.9,0.85);
        disc(r.x+350,0.18,r.z-350,300,0x2E7FB8,2); // lake
        disc(r.x+350,0.2,r.z-350,318,0xE8F4F8,8);} // shoreline foam glow
      else if(n.contains("Kyoto")){pagoda(r.x-320,r.z-300,5,0x7C2D12);
        for(int i=0;i<7;i++)torii(r.x+260,r.z-260+i*46);
        box(r.x+420,0,r.z+200,90,16,60,0x8D6E63,1);cone(r.x+420,16,r.z+200,62,12,0x374151,4,0);}
      else if(n.contains("Tokyo")){box(r.x-380,0,r.z-380,26,190,26,0xC2410C,1);
        cone(r.x-380,190,r.z-380,20,70,0xEA580C,6,0); // tower
        for(int i=0;i<12;i++)box(r.x-260+i*48,0,r.z-240,20,26+((i*37)%50),18,
          new int[]{0xEC4899,0x22D3EE,0xA78BFA,0xFACC15}[i%4],5);} // neon signs
      else if(n.contains("Yokohama")||n.contains("Hong Kong")){
        for(int i=0;i<16;i++){double a=i*Math.PI/8;
          box(r.x-420+Math.cos(a)*62,62+Math.sin(a)*62,r.z-320,7,7,7,0x38BDF8,5);}
        box(r.x-420,0,r.z-320,4,62,4,0x64748B,0); // ferris wheel
        strip(r.x-700,r.z+420,r.x+700,r.z+420,14,16,0x94A3B8,0); // bay bridge deck
        for(double s=-600;s<=600;s+=200)box(r.x+s,0,r.z+420,8,16,10,0x64748B,0);}
      else if(n.contains("Osaka")||n.contains("Nagoya")||n.contains("Hiroshima")){
        box(r.x-340,0,r.z-320,70,22,70,0xE7D8C9,1);pagoda(r.x-340,r.z-320,3,0x1F4D3A);
        strip(r.x-800,r.z+330,r.x+800,r.z+330,42,0.16,0x2E7FB8,2);} // canal/river
      else if(n.contains("Hokkaido")||n.contains("Harbin")){
        for(int i=0;i<9;i++)cone(r.x-420+i*105,0,r.z-420,60,55+((i*29)%40),0xEAF4FA,8,0);
        box(r.x+330,0,r.z-300,50,34,50,0xBFE3FF,4);cone(r.x+330,34,r.z-300,38,22,0xDBEAFE,6,4);} // ice castle
      else if(n.contains("Okinawa")||n.contains("Fukuoka")||n.contains("Sendai")){
        for(int i=0;i<16;i++){double x=r.x-600+i*80,z=r.z+520+Math.sin(i)*40;
          box(x,0,z,0.5,7,0.5,0x8D6E63,3);cone(x,6.4,z,4.2,2.6,0x2E9E5B,7,3);} // palms
        disc(r.x,0.14,r.z+760,620,0x22B8CF,2);}
      else if(n.contains("Rice")){for(int i=0;i<8;i++)
        flatQuad(r.x-560+i*140,r.z-420,r.x-440+i*140,r.z-160,0.22,i%2==0?0x8FD14F:0x6FBF73,2);}
      else if(n.contains("Shiosaki")){ // hill viewpoint + stairs
        cone(r.x-420,0,r.z+420,340,120,0x5E8F4E,14,0);
        for(int i=0;i<24;i++)box(r.x-250+i*7,i*2.1,r.z+300-i*5,16,2.1,7,0x9CA3AF,0);
        box(r.x-80,52,r.z+185,20,8,16,0xFFF3E0,1);cone(r.x-80,60,r.z+185,15,5,0xB45309,4,0);}
      else if(n.contains("Beijing")){ // Great Wall along ridge + palace roofs
        for(int i=0;i<26;i++){double x=r.x-950+i*76,z=r.z-720+Math.sin(i*0.55)*130;
          rbox(x,26+Math.sin(i*0.55)*16,z,78,9,7,Math.cos(i*0.55)*0.5,0x9A8B7A,0);
          if(i%4==0)box(x,34+Math.sin(i*0.55)*16,z,16,15,16,0x8A7B6A,1);}
        for(int i=0;i<5;i++){box(r.x-260+i*130,0,r.z-330,86,20,60,0xB91C1C,1);
          cone(r.x-260+i*130,20,r.z-330,58,15,0xD97706,4,0);}}
      else if(n.contains("Shanghai")){for(int i=0;i<7;i++)
          box(r.x-460+i*105,0,r.z-420,34,120+((i*53)%170),34,0x334155,1);
        box(r.x+330,0,r.z-420,20,300,20,0x64748B,1);
        disc(r.x+330,215,r.z-420,34,0xEC4899,5);cone(r.x+330,300,r.z-420,12,80,0x94A3B8,6,0);
        strip(r.x-900,r.z+360,r.x+900,r.z+360,90,0.16,0x2563EB,2);}
      else if(n.contains("Xi'an")){for(double s=-420;s<=420;s+=60){
          box(r.x+s,0,r.z-420,58,18,12,0x8A7B6A,1);box(r.x+s,0,r.z+420,58,18,12,0x8A7B6A,1);
          box(r.x-420,0,r.z+s,12,18,58,0x8A7B6A,1);box(r.x+420,0,r.z+s,12,18,58,0x8A7B6A,1);}
        for(int i=0;i<12;i++)person(r.x+300+(i%4)*7,r.z-300+(i/4)*9,0,0xA97C50,0);} // terracotta
      else if(n.contains("Zhangjiajie")){for(int i=0;i<16;i++){
          double x=r.x-620+(i*173)%1240,z=r.z-520+((i*271)%900);
          mountain(x,z,52,210+((i*67)%190),i*2.3+1,1.1);}
        strip(r.x-520,r.z-60,r.x+520,r.z-60,7,240,0xBFE3FF,4); // glass bridge
        waterfall(r.x+430,r.z+330,t);}
      else if(n.contains("Guilin")){for(int i=0;i<14;i++){
          double x=r.x-700+(i*211)%1400,z=r.z-480+((i*307)%820);
          mountain(x,z,95,160+((i*59)%130),i*3.7+2,1.1);}
        strip(r.x-950,r.z+300,r.x+950,r.z+430,95,0.16,0x2E9E8F,2);waterfall(r.x-480,r.z+120,t);}
      else if(n.contains("Chongqing")){for(int i=0;i<10;i++)
          box(r.x-520+i*115,i*9,r.z-430,44,70+((i*41)%90),44,0x475569,1);
        strip(r.x-800,r.z-180,r.x+800,r.z-180,5,42,0xDC2626,0);} // monorail beam
      else if(n.contains("Guangzhou")){cone(r.x-380,0,r.z-380,42,300,0x64748B,10,1);
        disc(r.x-380,205,r.z-380,30,0xF59E0B,5);
        strip(r.x-900,r.z+380,r.x+900,r.z+380,80,0.16,0x2E7FB8,2);}
      else if(n.contains("Shenzhen")){for(int i=0;i<9;i++)
          box(r.x-520+i*120,0,r.z-430,40,110+((i*71)%180),40,0x0F3B4C,1);}
      else if(n.contains("Dunhuang")){for(int i=0;i<10;i++)
          cone(r.x-760+i*165,0,r.z-460+((i*97)%260),190,62+((i*31)%48),0xE3C08D,12,0);
        disc(r.x+260,0.16,r.z+260,190,0x22B8CF,2);} // oasis
      else if(n.contains("Tibet")){for(int i=0;i<8;i++)
          mountain(r.x-820+i*230,r.z-560,270,310+((i*83)%190),i*4.1+6,0.55);
        box(r.x+300,0,r.z-260,80,30,60,0xF8FAFC,1);cone(r.x+300,30,r.z-260,58,20,0x991B1B,4,0);}
      else if(n.contains("Chengdu")){for(int i=0;i<26;i++){
          double x=r.x-560+(i*149)%1120,z=r.z-500+((i*233)%760);
          box(x,0,z,0.35,12,0.35,0x4D9F4D,3);cone(x,11,z,2.2,4,0x65B765,7,3);}}
    }
    void pagoda(double x,double z,int tiers,int col){
      double w=34,y=0;for(int i=0;i<tiers;i++){
        curTex=T_PLASTER;box(x,y,z,w,13,w,0xE7D8C9,1);curTex=-1;
        curTex=T_ROOF;prismRoof(x,y+13,z,w*1.45,6,w*1.45,col,i%2==0);curTex=-1;
        y+=18;w*=0.82;}
      cyl(x,y,z,0.28,12,0xF59E0B,8,5);sphere(x,y+12.4,z,0.9,0xF59E0B,8,5);}
    void torii(double x,double z){cyl(x-4.5,0,z,0.5,9,0xC22E2E,12,0);
      cyl(x+4.5,0,z,0.5,9,0xC22E2E,12,0);box(x,8.6,z,13.6,1.15,1.3,0xC22E2E,0);
      box(x,9.75,z,14.4,0.5,1.7,0x8A1F1F,0);box(x,6.4,z,10.5,0.8,0.9,0xA82626,0);
      box(x,6.4,z,0.7,2.2,0.7,0xC22E2E,0);}
    void waterfall(double x,double z,double t){
      box(x,0,z,26,120,3,0xBFE9FF,2);
      for(int i=0;i<12;i++){double y=112-((t*38+i*19)%112);
        box(x-10+(i*7)%20,y,z+3,2.4,9,1.2,0xE0F2FE,2);}
      disc(x,0.3,z+24,30+Math.sin(t*2.4)*3,0x7DD3FC,2);}
  }
}
