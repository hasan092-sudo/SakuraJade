package com.shahriar.sakurajade;
import java.util.*;
/** Pure data/logic (JVM-testable). All units are REAL METRES: 1 unit = 1 m. */
public final class WorldData {
  public static final double EYE_M=1.65, DOOR_M=2.1, FLOOR_M=3.0, LANE_M=3.5;
  public static final double CAR_L=4.6, CAR_W=1.8, CAR_H=1.45, PERSON_H=1.75;
  // Playable world size (metres). Geography compressed vs literal country; objects real-size.
  public static final double JAPAN_W=12000, JAPAN_H=9000;   // 12 x 9 km
  public static final double CHINA_W=14000, CHINA_H=10000;  // 14 x 10 km
  public static final class Region{public final String name,kind,desc;public final double x,z,r;public final int biome;
    Region(String n,String k,double x,double z,double r,int b,String d){name=n;kind=k;this.x=x;this.z=z;this.r=r;biome=b;desc=d;}}
  // biome:0 city 1 coast 2 mountain 3 snow 4 bamboo/forest 5 desert 6 karst/river 7 fields 8 neon
  public static List<Region> japan(){List<Region> l=new ArrayList<>();
    l.add(new Region("Hokkaido — Sapporo Snow","snow city",1500,900,1100,3,"Snow avenues, ice festival, ski roads"));
    l.add(new Region("Sendai — Pine Coast","coast",7600,1700,800,1,"Pine islands and harbour roads"));
    l.add(new Region("Tokyo — Neon Wards","neon city",8200,3300,1300,8,"Neon towers, crossings, expressways"));
    l.add(new Region("Yokohama — Harbour","harbour",7300,4300,800,1,"Port, ferris wheel, bay bridge"));
    l.add(new Region("Hakone — Mt. Fuji","mountain",5600,4000,1100,2,"Mt. Fuji, lake, mountain passes"));
    l.add(new Region("Nagoya — Castle City","city",4300,4700,800,0,"Castle, wide boulevards"));
    l.add(new Region("Kyoto — Temples & Bamboo","temple city",3000,4300,950,4,"Pagodas, torii, bamboo grove"));
    l.add(new Region("Osaka — Canal City","city",1900,5100,900,0,"Canals, castle, food streets"));
    l.add(new Region("Hiroshima — River Delta","city",900,6100,750,6,"Rivers, bridges, peace park"));
    l.add(new Region("Fukuoka — Bay City","coast",1500,7400,800,1,"Bay, ramen stalls, harbour"));
    l.add(new Region("Shiosaki — Seaside Town","seaside town",6400,5600,700,1,"Train crossing, cafe, post office, harbour, hill viewpoint"));
    l.add(new Region("Okinawa — Coral Coast","island coast",9800,7900,1000,1,"Coral sea, beaches, island roads"));
    l.add(new Region("Rice Terraces — Countryside","fields",4200,6600,1000,7,"Rice fields, villages, autumn maples"));
    return l;}
  public static List<Region> china(){List<Region> l=new ArrayList<>();
    l.add(new Region("Harbin — Ice City","snow city",11200,900,950,3,"Ice sculptures, snow avenues"));
    l.add(new Region("Beijing — Capital & Great Wall","capital",8800,2100,1250,2,"Forbidden-city roofs, Great Wall ridge"));
    l.add(new Region("Xi'an — Ancient Walls","old city",6200,3300,900,0,"City wall, terracotta warriors"));
    l.add(new Region("Shanghai — The Bund","skyline",11800,4300,1100,8,"Bund, supertall towers, river"));
    l.add(new Region("Chengdu — Bamboo & Pandas","bamboo city",4200,5200,950,4,"Bamboo forest, panda park, tea houses"));
    l.add(new Region("Chongqing — Mountain City","mountain city",5600,6100,950,2,"Stacked roads, monorail, rivers"));
    l.add(new Region("Zhangjiajie — Sky Pillars","pillars",7600,6000,900,6,"Stone pillars, glass bridge"));
    l.add(new Region("Guilin — Karst River","karst",8200,7600,1000,6,"Karst peaks, Li river boats"));
    l.add(new Region("Guangzhou — Pearl River","city",9800,8300,900,0,"Canton tower, river bridges"));
    l.add(new Region("Shenzhen — Tech City","neon city",11200,9000,850,8,"Tech towers, bay roads"));
    l.add(new Region("Hong Kong — Harbour","harbour",12400,8100,850,1,"Harbour, trams, peak roads"));
    l.add(new Region("Dunhuang — Desert Gate","desert",1500,2600,1100,5,"Dunes, oasis, Silk Road"));
    l.add(new Region("Tibet Plateau — Sky Roads","plateau",1800,6200,1200,2,"High plateau, prayer flags, passes"));
    return l;}
  public static List<Region> regions(int mode){return mode==0?japan():china();}
  public static double worldW(int m){return m==0?JAPAN_W:CHINA_W;}
  public static double worldH(int m){return m==0?JAPAN_H:CHINA_H;}

  public static final class Chapter{public final String title,who,line;public final int region;
    Chapter(String t,String w,String l,int r){title=t;who=w;line=l;region=r;}}
  public static List<Chapter> chapters(int mode){List<Chapter> l=new ArrayList<>();
    if(mode==0){Object[][] c={
      {"Ch.1 Arrival in Shiosaki","Mio (cafe owner)","You came on the morning train. Help me reopen the cafe before the cherry festival.",10},
      {"Ch.2 The Postcard Promise","Old Postman Gen","Deliver this postcard across town — it waited twenty years.",10},
      {"Ch.3 Neon Run: Tokyo","Racer Kaito","Beat my time through the neon wards and the crew is yours.",2},
      {"Ch.4 Harbour Lights","Captain Aya","Take the boat out before the storm and bring the lanterns home.",3},
      {"Ch.5 Fuji Pass","Drifter Ren","The Hakone pass is open. One clean run, no guardrail kisses.",4},
      {"Ch.6 Kyoto Bells","Monk Sora","Photograph the five pagodas at dawn for the temple archive.",6},
      {"Ch.7 Osaka Canals","Chef Daichi","My ingredients are stuck across the canals. Drive, don't swim.",7},
      {"Ch.8 Snow Line: Hokkaido","Skier Yuki","The snow road to Sapporo needs a driver who isn't scared.",0},
      {"Ch.9 Rice Terrace Harvest","Farmer Hana","Harvest trucks are waiting. Bring them down before rain.",12},
      {"Ch.10 Coral Road: Okinawa","Diver Kai","Race the coast road, then dive photos for the aquarium.",11},
      {"Ch.11 The Night Express","Conductor Ito","Ride the night train and solve who took the festival jewel.",5},
      {"Ch.12 Festival of Two Shores","Everyone","One final grand tour of Japan — every friend, every shore.",2}};
      for(Object[] s:c)l.add(new Chapter((String)s[0],(String)s[1],(String)s[2],(Integer)s[3]));}
    else{Object[][] c={
      {"Ch.1 Silk Road Arrival","Guide Lian","Dunhuang's oasis market needs a courier before the sandstorm.",11},
      {"Ch.2 Wall of a Thousand Steps","Guard Wei","Carry the signal lantern along the Great Wall at dawn.",1},
      {"Ch.3 Terracotta Secret","Archaeologist Mei","Photograph the warriors and guard the dig site map.",2},
      {"Ch.4 Bund at Midnight","Racer Jun","Shanghai's river road, midnight. Show me your line.",3},
      {"Ch.5 Panda Express","Keeper Bao","Bamboo delivery to Chengdu — the pandas are impatient.",4},
      {"Ch.6 City of Stacked Roads","Driver Fang","Chongqing's mountain roads confuse everyone. Not you.",5},
      {"Ch.7 Pillars of the Sky","Climber Xia","Cross Zhangjiajie's glass bridge and film the pillars.",6},
      {"Ch.8 River of Karst","Boatwoman Lan","Take travellers down the Guilin river before mist closes in.",7},
      {"Ch.9 Ice Lanterns: Harbin","Sculptor Bo","Deliver ice blocks for the festival sculptures.",0},
      {"Ch.10 Pearl River Rush","Courier Tao","Guangzhou to Shenzhen, one battery, no shortcuts.",8},
      {"Ch.11 Harbour Peak: Hong Kong","Tram Driver May","Race the peak road, then ride my tram to the top.",10},
      {"Ch.12 Sky Roads of Tibet","Monk Tashi","The plateau pass is the last road. Drive it with respect.",12}};
      for(Object[] s:c)l.add(new Chapter((String)s[0],(String)s[1],(String)s[2],(Integer)s[3]));}
    return l;}

  public static final class Mission{public final int id,mode,region,type,reward,xp;public final String title,desc;public final double tx,tz;public final int timeSec;
    Mission(int id,int mode,int region,int type,String t,String d,double tx,double tz,int r,int xp,int ts){this.id=id;this.mode=mode;this.region=region;this.type=type;title=t;desc=d;this.tx=tx;this.tz=tz;reward=r;this.xp=xp;timeSec=ts;}}
  public static final String[] TYPES={"Race","Delivery","Taxi","Photo Job","Train Job","Boat Job","Rescue","Drift Trial","Time Trial","Collectible Hunt","Side Story","Courier Run"};
  /** Deterministic authored-template missions: 13 regions x 13 per country = 338 total. */
  public static List<Mission> missions(){List<Mission> l=new ArrayList<>();int id=0;
    for(int mode=0;mode<2;mode++){List<Region> rs=regions(mode);
      for(int ri=0;ri<rs.size();ri++){Region r=rs.get(ri);
        for(int k=0;k<13;k++){int type=(ri*3+k)%TYPES.length;
          double ang=(k*137.5+ri*40)*Math.PI/180, dist=250+((k*173+ri*91)%700);
          double tx=clamp(r.x+Math.cos(ang)*dist,120,worldW(mode)-120);
          double tz=clamp(r.z+Math.sin(ang)*dist,120,worldH(mode)-120);
          String title=TYPES[type]+" — "+r.name.split(" — ")[0]+" #"+(k+1);
          String desc=descFor(type,r.name);
          int reward=300+type*40+k*35+ri*20, xp=40+k*6+type*3;
          int ts=(type==0||type==7||type==8)?240:0;
          l.add(new Mission(id++,mode,ri,type,title,desc,tx,tz,reward,xp,ts));}}}
    return l;}
  static String descFor(int t,String region){switch(t){
    case 0:return "Reach the checkpoint in "+region+" before the timer ends. Clean driving earns a bonus.";
    case 1:return "Pick up the parcel and deliver it across "+region+".";
    case 2:return "Take your passenger to the marked stop in "+region+". Smooth stops, happy tips.";
    case 3:return "Go to the viewpoint in "+region+" and take the photo (Photo button).";
    case 4:return "Ride / meet the train serving "+region+" and reach the station marker.";
    case 5:return "Take the harbour boat and reach the buoy marker near "+region+".";
    case 6:return "Reach the stranded traveller in "+region+" and bring them to the marker.";
    case 7:return "Drift trial in "+region+": reach the marker fast, sideways counts double.";
    case 8:return "Time trial across "+region+". Beat the clock.";
    case 9:return "Find the hidden collectible marker in "+region+".";
    case 10:return "Help a local in "+region+" — follow the story marker.";
    default:return "Courier run across "+region+". Don't be late.";}}
  public static double clamp(double v,double a,double b){return Math.max(a,Math.min(b,v));}
  public static String fmtDist(double m){return m<1000?String.format(Locale.US,"%.0f m",m):String.format(Locale.US,"%.2f km",m/1000);}
}
