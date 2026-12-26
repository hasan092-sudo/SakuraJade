package com.shahriar.sakurajade;
import java.util.*;
public final class GameLogic {
  public static final class Car{public final String name;public final int price;public final double topKmh,accel,grip;public final int color;
    Car(String n,int p,double t,double a,double g,int c){name=n;price=p;topKmh=t;accel=a;grip=g;color=c;}}
  public static final Car[] CARS={
    new Car("Sakura Kei Hatch",0,140,5.5,0.80,0xE86A92),
    new Car("Jade City Sedan",4000,185,7.0,0.85,0x2E9E7B),
    new Car("Fuji GT Coupe",12000,250,9.5,0.92,0x2B6CB0),
    new Car("Bund Electric Racer",22000,280,11.5,0.95,0x111827),
    new Car("Wall Runner 4x4",16000,200,7.5,0.98,0xB7791F),
    new Car("Neon Drift King",30000,265,10.5,1.05,0x7C3AED)};
  /** speed m/s update; throttle -1..1 */
  public static double driveSpeed(double v,double throttle,double dt,Car c,int tune){
    double top=(c.topKmh+tune*8)/3.6;
    if(throttle>0)v+=c.accel*(1+tune*0.08)*throttle*dt*(1-Math.max(0,v)/ (top*1.15));
    else if(throttle<0){ if(v>0.5)v+=throttle*12*dt; else v+=throttle*4*dt; }
    else v-=v*0.35*dt;
    v-=v*Math.abs(v)*0.00012*dt;
    return Math.max(-12,Math.min(top,v));}
  public static double walkSpeed(boolean run){return run?5.2:1.6;} // real m/s
  /** Water movement real m/s: wading slows with depth, swimming strokes, diving. */
  public static double waterSpeed(double depth,boolean run,boolean diving){
    if(depth<=0.12)return walkSpeed(run);
    if(depth<1.1)return walkSpeed(run)*(1.0-depth*0.42); // knee/waist wading drag
    if(diving)return run?2.4:1.7;
    return run?2.3:1.45;} // freestyle stroke / fast stroke
  public static double breathAfter(double breath,double dt,boolean diving){
    return diving?Math.max(0,breath-dt*(100.0/45.0)):Math.min(100,breath+dt*34);}
  public static int levelForXp(int xp){int l=1;while(xp>=l*l*500)l++;return l;}
  public static double completionPct(Set<Integer> done,int mode){
    int total=0,d=0;for(WorldData.Mission m:WorldData.missions())if(m.mode==mode){total++;if(done.contains(m.id))d++;}
    return total==0?0:100.0*d/total;}
  public static String serializeDone(Set<Integer> s){StringBuilder b=new StringBuilder();for(int i:new TreeSet<>(s)){if(b.length()>0)b.append(',');b.append(i);}return b.toString();}
  public static Set<Integer> parseDone(String s){Set<Integer> out=new HashSet<>();if(s==null||s.isEmpty())return out;
    for(String p:s.split(","))try{out.add(Integer.parseInt(p.trim()));}catch(Exception ignored){}return out;}
  /** Room code encodes LAN IPv4 (e.g. 192.168.1.42 -> SJ-...) so friends join without typing IP. */
  public static String roomCode(String ip){try{String[] p=ip.split("\\.");
    long v=(Long.parseLong(p[0])<<24)|(Long.parseLong(p[1])<<16)|(Long.parseLong(p[2])<<8)|Long.parseLong(p[3]);
    return "SJ-"+Long.toString(v,36).toUpperCase();}catch(Exception e){return "SJ-LOCAL";}}
  public static String ipFromCode(String code){try{long v=Long.parseLong(
    code.trim().toUpperCase().replace("SJ-",""),36);
    return ((v>>24)&255)+"."+((v>>16)&255)+"."+((v>>8)&255)+"."+(v&255);}catch(Exception e){return "";}}
  /** Net state line: S|name|mode|x|z|yaw|vehicle|color */
  public static String netLine(String name,int mode,double x,double z,double yaw,int veh,int col){
    return "S|"+name+"|"+mode+"|"+x+"|"+z+"|"+yaw+"|"+veh+"|"+col;}
  public static double[] parseNetLine(String line){try{String[] p=line.split("\\|");
    if(!p[0].equals("S"))return null;
    return new double[]{Double.parseDouble(p[2]),Double.parseDouble(p[3]),Double.parseDouble(p[4]),
      Double.parseDouble(p[5]),Double.parseDouble(p[6]),Double.parseDouble(p[7])};
    }catch(Exception e){return null;}}
  public static boolean isNewer(String latest,String current){
    try{String[] a=latest.replace("v","").split("\\."),b=current.replace("v","").split("\\.");
      for(int i=0;i<Math.max(a.length,b.length);i++){int x=i<a.length?Integer.parseInt(a[i].replaceAll("[^0-9].*","")):0;
        int y=i<b.length?Integer.parseInt(b[i].replaceAll("[^0-9].*","")):0;if(x!=y)return x>y;}return false;
    }catch(Exception e){return false;}}

  // ===== Sea travel Japan<->China (~800 km sea, compressed time, honest) =====
  public static final class Route{public final String name,from,to,ship;public final int km,minutes,fare,destMode,destRegion;
    Route(String n,String f,String t,String s,int km,int min,int fare,int dm,int dr){name=n;from=f;to=t;ship=s;this.km=km;minutes=min;this.fare=fare;destMode=dm;destRegion=dr;}}
  public static final Route[] ROUTES={
    new Route("Shanghai -> Nagasaki","Shanghai Ferry Terminal","Nagasaki Port","Cruise Ferry Sakura Maru",800,6,900,0,10),
    new Route("Nagasaki -> Shanghai","Nagasaki Port","Shanghai Ferry Terminal","Cruise Ferry Sakura Maru",800,6,900,1,3),
    new Route("Qingdao -> Shimonoseki","Qingdao Port","Shimonoseki Port","Cargo-Passenger Jade Star",780,7,750,0,9),
    new Route("Shimonoseki -> Qingdao","Shimonoseki Port","Qingdao Port","Cargo-Passenger Jade Star",780,7,750,1,2),
    new Route("Hong Kong -> Okinawa","Hong Kong Ocean Terminal","Okinawa Naha Port","Cruise Liner Pearl",820,8,1200,0,11),
    new Route("Okinawa -> Hong Kong","Okinawa Naha Port","Hong Kong Ocean Terminal","Cruise Liner Pearl",820,8,1200,1,10),
    new Route("Undersea Tunnel Train","Tunnel Terminal","Tunnel Terminal","Sea Tunnel Express",800,4,1400,-1,-1)};
  public static double voyageKm(Route r,double progress){return r.km*Math.max(0,Math.min(1,progress));}
  public static String voyageStage(double p){return p<0.08?"Departing harbour":p<0.35?"Open sea - East China Sea":
    p<0.55?"Island stop waters (Okinawa/Jeju-style isles)":p<0.9?"Open sea - dolphins and seabirds":"Arriving - customs ahead";}
  // ===== Passport / immigration / tax =====
  public static final int IMM_OK=0,IMM_NO_PASSPORT=1,IMM_EXPIRED=2,IMM_NO_VISA=3,IMM_CASE=4,IMM_TAX=5,IMM_BAN=6,IMM_WANTED=7,IMM_CONTRABAND=8;
  public static int immigrationCheck(boolean hasPassport,int expiryDay,int gameDay,boolean visa,
      boolean caseOpen,int taxDue,int finesDue,int banUntilDay,int wanted,boolean contraband){
    if(!hasPassport)return IMM_NO_PASSPORT;
    if(expiryDay<gameDay)return IMM_EXPIRED;
    if(banUntilDay>=gameDay)return IMM_BAN;
    if(wanted>=3)return IMM_WANTED;
    if(caseOpen)return IMM_CASE;
    if(taxDue>0||finesDue>0)return IMM_TAX;
    if(contraband)return IMM_CONTRABAND;
    if(!visa)return IMM_NO_VISA;
    return IMM_OK;}
  public static String immigrationReason(int code){
    switch(code){
      case IMM_OK:return "Cleared - entry stamp given. Welcome!";
      case IMM_NO_PASSPORT:return "REFUSED: no passport. Apply at the Passport Office (Phone -> Passport).";
      case IMM_EXPIRED:return "REFUSED: passport expired. Renew at the Passport Office.";
      case IMM_NO_VISA:return "REFUSED: no visa for this country. Apply for visa (Phone -> Passport).";
      case IMM_CASE:return "REFUSED: criminal case open against you. Clear it via Lawyer/Court (Phone -> Passport).";
      case IMM_TAX:return "REFUSED: unpaid tax/fines. Pay at Tax Office/Bank (Phone -> Tax Office).";
      case IMM_BAN:return "REFUSED: travel ban active. Wait for it to expire or clear your case in court.";
      case IMM_WANTED:return "REFUSED: wanted by police (3+ stars). Pay fine / lose the police first.";
      case IMM_CONTRABAND:return "REFUSED: contraband found in customs scan! Fine + travel ban.";
      default:return "REFUSED.";}}
  public static int incomeTax(int money,int bank,int properties,int cars){
    int wealth=money+bank+properties*8000+cars*6000;
    return wealth<20000?0:(wealth-20000)/25;}
  public static String passportNumber(int seed){return "SJ"+(10000000+Math.abs(seed*7919)%89999999);}
  public static String missionTier(WorldData.Mission m){
    if(m.reward>=900||m.timeSec>=480)return "BIG";
    if(m.reward>=450||m.timeSec>=240)return "MEDIUM";
    return "SMALL";}
  public static final class Secret{public final int id,mode,region;public final String name,kind,mission,clue;
    public final double dx,dz;public final int reward;
    Secret(int id,int mode,int region,String n,String k,double dx,double dz,String mis,String clue,int rw){
      this.id=id;this.mode=mode;this.region=region;name=n;kind=k;this.dx=dx;this.dz=dz;mission=mis;this.clue=clue;reward=rw;}}
  public static final Secret[] SECRETS={
    new Secret(0,0,10,"Hidden Shrine Cave","cave shrine",-640,-520,"Secret: Shrine Guardian Race","Cherry petals fall uphill near the seaside hill.",3000),
    new Secret(1,0,0,"Abandoned Neon Station","abandoned station",-700,420,"Secret: Ghost Train Delivery","Old posters point under the neon ward.",3500),
    new Secret(2,0,3,"Summit Hut of Clouds","mountain hut",520,-640,"Secret: Fuji Dawn Photo","A climber hums above the lake.",4000),
    new Secret(3,0,4,"Rooftop Garden","rooftop garden",-420,-420,"Secret: Garden Courier","Bees fly to one mall roof.",2500),
    new Secret(4,0,12,"Sunken Ship Interior","sunken ship",620,520,"Secret: Wreck Treasure Dive","Gulls circle one spot in the bay.",5000),
    new Secret(5,0,11,"Secret Island","hidden island",760,640,"Secret: Island Castaway","A bottle washed up at the harbour.",4500),
    new Secret(6,1,3,"Bund Locked Vault Room","locked room",-460,-460,"Secret: Vault Heist","A hotel keycard with no number.",6000),
    new Secret(7,1,5,"Zhangjiajie Sky Cave","cave",-560,-560,"Secret: Pillar Treasure Hunt","Monkeys guard a misty ledge.",5000),
    new Secret(8,1,0,"Underground Bunker","bunker",-720,380,"Secret: Bunker Signal","A radio repeats numbers at night.",4000),
    new Secret(9,1,4,"Bamboo Hidden Temple","hidden temple",560,-520,"Secret: Panda Keeper Trial","Panda tracks lead off the path.",3500),
    new Secret(10,1,9,"Ice Palace Cellar","cellar",420,420,"Secret: Frozen Crown","Ice sings under the festival.",4500),
    new Secret(11,1,7,"Karst Secret Lagoon","lagoon",640,480,"Secret: Lagoon Boat Race","Fishermen whisper of blue water.",3800)};
  public static Secret secretAt(int mode,int regionIdx,double px,double pz,WorldData.Region r){
    for(Secret s:SECRETS)if(s.mode==mode&&s.region==regionIdx&&Math.hypot(px-(r.x+s.dx),pz-(r.z+s.dz))<42)return s;
    return null;}

  // ===== Graphics: 4K / 120fps modes, dynamic resolution (honest live values) =====
  public static final int GFX_AUTO=0,GFX_PERF120=1,GFX_QUALITY4K=2,GFX_4K120=3,GFX_CUSTOM=4;
  public static final String[] GFX_NAMES={"Auto (dynamic)","Performance 120fps","Quality 4K","4K + 120fps","Custom"};
  /** returns {resHeightTarget, fpsTarget} for a mode (custom keeps given values) */
  public static int[] gfxPreset(int mode,int curRes,int curFps){
    switch(mode){
      case GFX_PERF120:return new int[]{1080,120};
      case GFX_QUALITY4K:return new int[]{2160,60};
      case GFX_4K120:return new int[]{2160,120};
      case GFX_CUSTOM:return new int[]{curRes,curFps};
      default:return new int[]{1440,90};}}
  public static int nextRes(int r){return r==720?1080:r==1080?1440:r==1440?2160:720;}
  public static int nextFps(int f){return f==30?60:f==60?90:f==90?120:30;}
  /** dynamic resolution scale step: hold target fps, recover when headroom */
  public static double dynScaleStep(double scale,double fps,double target,boolean dynOn){
    if(!dynOn)return 1.0;
    if(fps<target*0.90)scale-=0.09;
    else if(fps<target*0.97)scale-=0.035;
    else if(fps>target*1.06&&scale<1.0)scale+=0.045;
    return Math.max(0.42,Math.min(1.0,scale));}
  /** thermal cap: 0 none 1 light 2 moderate 3 severe 4 critical (PowerManager scale) */
  public static double thermalCap(int thermalStatus){
    if(thermalStatus>=4)return 0.45;
    if(thermalStatus==3)return 0.60;
    if(thermalStatus==2)return 0.80;
    return 1.0;}
  /** internal render size for height target + dynamic scale, capped 3840x2160, keeps aspect */
  public static int[] renderSize(int displayW,int displayH,int resHeightTarget,double dynScale){
    double aspect=displayH>0?(double)displayW/displayH:16.0/9;
    int h=(int)Math.round(resHeightTarget*Math.max(0.42,Math.min(1.0,dynScale)));
    h=Math.max(240,Math.min(2160,h));
    int w=(int)Math.round(h*aspect);
    if(w>3840){w=3840;h=(int)Math.round(w/aspect);}
    return new int[]{Math.max(320,w),h};}
  public static String resLabel(int w,int h){
    if(h>=2100)return "4K "+w+"x"+h;
    if(h>=1400)return "1440p "+w+"x"+h;
    if(h>=1040)return "1080p "+w+"x"+h;
    return h+"p "+w+"x"+h;}
  // ===== Asset packs =====
  public static final class Pack{public final String id,file,label;public final long bytes;public final String sha256;
    public final String[] parts;
    Pack(String i,String f,String l,long b,String h){id=i;file=f;label=l;bytes=b;sha256=h;parts=new String[]{f};}
    Pack(String i,String f,String l,long b,String h,String[] p){id=i;file=f;label=l;bytes=b;sha256=h;parts=p;}}
  public static final Pack[] PACKS={
    new Pack("tex","sakura-assets-tex.zip","Textures 4K + Sky HDR",697413912L,"fd572ddbec84a65a904aac50743b96277164855618f2448cea3eb0b45dd1d21a"),
    new Pack("models","sakura-assets-models.zip","Models (trees/props/furniture)",1081027373L,"7b38b2ac68986d3b067d0863f4c16d673e1a806fd9dcd42917744d230be1067f",new String[]{"sakura-assets-models.zip.00","sakura-assets-models.zip.01"}),
    new Pack("audio","sakura-assets-audio.zip","Ambient Audio",17956015L,"752a862ea0cb38e989d73d7e8e69976f13eaac0d50e98893531cce8f5dbe8676")};
  public static String packUrl(String file){
    return "https://github.com/hasan092-sudo/SakuraJade/releases/download/v3.0.0/"+file;}
  /** HTTP Range header value for resume, or null for fresh download */
  public static String rangeHeader(long haveBytes){return haveBytes>0?"bytes="+haveBytes+"-":null;}
  public static int downloadPct(long done,long total){
    if(total<=0)return 0;return (int)Math.max(0,Math.min(100,done*100/total));}
  public static String sizeLabel(long bytes){
    if(bytes<=0)return "? MB";
    if(bytes>=1_000_000_000L)return String.format(java.util.Locale.US,"%.2f GB",bytes/1e9);
    return String.format(java.util.Locale.US,"%.0f MB",bytes/1e6);}
}
