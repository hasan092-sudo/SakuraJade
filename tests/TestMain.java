package com.shahriar.sakurajade;
import java.util.*;
public class TestMain{
  static int checks=0;
  static void ok(boolean c,String m){checks++;if(!c)throw new AssertionError(m);}
  public static void main(String[] a){
    ok(WorldData.japan().size()>=13,"japan regions");
    ok(WorldData.china().size()>=13,"china regions");
    ok(WorldData.JAPAN_W==12000&&WorldData.JAPAN_H==9000,"japan 12x9km");
    ok(WorldData.CHINA_W==14000&&WorldData.CHINA_H==10000,"china 14x10km");
    ok(WorldData.EYE_M==1.65&&WorldData.DOOR_M==2.1&&WorldData.LANE_M==3.5,"real size");
    ok(WorldData.CAR_L==4.6&&WorldData.CAR_W==1.8,"car real size");
    ok(WorldData.chapters(0).size()>=10&&WorldData.chapters(1).size()>=10,"chapters >=10 each");
    List<WorldData.Mission> ms=WorldData.missions();
    ok(ms.size()>=300,"missions >=300 got "+ms.size());
    Set<Integer> ids=new HashSet<>();int jp=0,cn=0;
    for(WorldData.Mission m:ms){ok(ids.add(m.id),"unique mission id");
      ok(m.tx>=0&&m.tx<=WorldData.worldW(m.mode)&&m.tz>=0&&m.tz<=WorldData.worldH(m.mode),"mission in world");
      ok(m.reward>0&&m.xp>0,"reward");if(m.mode==0)jp++;else cn++;}
    ok(jp>=150&&cn>=150,"missions both countries "+jp+"/"+cn);
    for(WorldData.Region r:WorldData.japan())ok(r.x<WorldData.JAPAN_W&&r.z<WorldData.JAPAN_H,"region in japan "+r.name);
    for(WorldData.Region r:WorldData.china())ok(r.x<WorldData.CHINA_W&&r.z<WorldData.CHINA_H,"region in china "+r.name);
    double v=0;for(int i=0;i<600;i++)v=GameLogic.driveSpeed(v,1,1.0/60,GameLogic.CARS[2],0);
    ok(v*3.6>180&&v*3.6<=251,"car reaches real speed "+v*3.6);
    double v2=GameLogic.driveSpeed(20,-1,1,GameLogic.CARS[0],0);ok(v2<20,"braking");
    ok(GameLogic.walkSpeed(false)==1.6&&GameLogic.walkSpeed(true)>5,"walk speeds real");
    ok(GameLogic.levelForXp(0)==1&&GameLogic.levelForXp(100000)>10,"levels");
    Set<Integer> s=new HashSet<>(Arrays.asList(3,1,9));
    ok(GameLogic.parseDone(GameLogic.serializeDone(s)).equals(s),"save roundtrip");
    ok(GameLogic.isNewer("v1.1.0","1.0.0")&&!GameLogic.isNewer("v1.0.0","1.0.0")
       &&GameLogic.isNewer("v2.0","1.9.9"),"version compare");
    ok(GameLogic.CARS.length>=6,"cars");
    ok(WorldData.fmtDist(500).equals("500 m")&&WorldData.fmtDist(2500).contains("km"),"dist fmt");
    ok(GameLogic.ipFromCode(GameLogic.roomCode("192.168.1.42")).equals("192.168.1.42"),"room code roundtrip");
    ok(GameLogic.ipFromCode(GameLogic.roomCode("10.0.0.7")).equals("10.0.0.7"),"room code 2");
    double[] ns=GameLogic.parseNetLine(GameLogic.netLine("Ren",1,1234.5,678.9,1.2,0,3));
    ok(ns!=null&&ns[0]==1&&Math.abs(ns[1]-1234.5)<0.01,"net state roundtrip");
    ok(GameLogic.parseNetLine("garbage")==null,"net parse reject");
    ok(GameLogic.waterSpeed(0,false,false)==1.6,"dry walk");
    ok(GameLogic.waterSpeed(0.5,false,false)<1.6&&GameLogic.waterSpeed(0.5,false,false)>0.8,"wading slows");
    ok(GameLogic.waterSpeed(1.0,true,false)<GameLogic.waterSpeed(0.3,true,false),"deeper wade slower");
    ok(GameLogic.waterSpeed(3,false,false)>1.2&&GameLogic.waterSpeed(3,true,false)>2.0,"swim stroke speeds");
    ok(GameLogic.waterSpeed(5,false,true)>1.4,"dive speed");
    ok(GameLogic.breathAfter(100,45,true)==0,"45s breath");
    ok(GameLogic.breathAfter(10,10,false)==100,"breath refill capped");

    // sea travel / passport / tax / secrets / tiers
    ok(GameLogic.ROUTES.length>=7,"sea routes");
    for(GameLogic.Route rt:GameLogic.ROUTES)ok(rt.km>=750&&rt.km<=850,"route ~800km sea "+rt.name);
    ok(GameLogic.voyageKm(GameLogic.ROUTES[0],0.5)==400,"voyage km half");
    ok(GameLogic.immigrationCheck(false,99,1,true,false,0,0,0,0,false)==GameLogic.IMM_NO_PASSPORT,"no passport refused");
    ok(GameLogic.immigrationCheck(true,0,5,true,false,0,0,0,0,false)==GameLogic.IMM_EXPIRED,"expired refused");
    ok(GameLogic.immigrationCheck(true,99,1,false,false,0,0,0,0,false)==GameLogic.IMM_NO_VISA,"no visa refused");
    ok(GameLogic.immigrationCheck(true,99,1,true,true,0,0,0,0,false)==GameLogic.IMM_CASE,"case refused");
    ok(GameLogic.immigrationCheck(true,99,1,true,false,500,0,0,0,false)==GameLogic.IMM_TAX,"tax refused");
    ok(GameLogic.immigrationCheck(true,99,1,true,false,0,0,9,0,false)==GameLogic.IMM_BAN,"ban refused");
    ok(GameLogic.immigrationCheck(true,99,1,true,false,0,0,0,4,false)==GameLogic.IMM_WANTED,"wanted refused");
    ok(GameLogic.immigrationCheck(true,99,1,true,false,0,0,0,0,true)==GameLogic.IMM_CONTRABAND,"contraband refused");
    ok(GameLogic.immigrationCheck(true,99,1,true,false,0,0,0,0,false)==GameLogic.IMM_OK,"cleared after fixes");
    ok(GameLogic.incomeTax(1000,0,0,1)==0&&GameLogic.incomeTax(100000,0,2,3)>0,"tax calc");
    ok(GameLogic.SECRETS.length>=12,"secret places >=12");
    int sj=0,sc2=0;for(GameLogic.Secret x:GameLogic.SECRETS){if(x.mode==0)sj++;else sc2++;}
    ok(sj>=6&&sc2>=6,"secrets both countries");
    WorldData.Region rr=WorldData.japan().get(10);
    ok(GameLogic.secretAt(0,10,rr.x-640,rr.z-520,rr)!=null,"secret discovery path");
    ok(GameLogic.secretAt(0,10,rr.x,rr.z,rr)==null,"secret hidden from centre");
    int small=0,med=0,big=0;for(WorldData.Mission m:ms){String t=GameLogic.missionTier(m);
      if(t.equals("SMALL"))small++;else if(t.equals("MEDIUM"))med++;else big++;}
    ok(small>0&&med>0&&big>0,"mission tiers "+small+"/"+med+"/"+big);

    // graphics 4K/120 + dynamic resolution + packs
    ok(GameLogic.gfxPreset(GameLogic.GFX_4K120,720,30)[0]==2160&&GameLogic.gfxPreset(GameLogic.GFX_4K120,720,30)[1]==120,"4K120 preset");
    ok(GameLogic.gfxPreset(GameLogic.GFX_PERF120,2160,30)[1]==120,"perf 120 preset");
    ok(GameLogic.gfxPreset(GameLogic.GFX_QUALITY4K,720,30)[0]==2160,"quality 4K preset");
    ok(GameLogic.nextRes(1440)==2160&&GameLogic.nextRes(2160)==720,"res cycle to 4K");
    ok(GameLogic.nextFps(90)==120&&GameLogic.nextFps(120)==30,"fps cycle to 120");
    ok(GameLogic.dynScaleStep(1.0,40,120,true)<1.0,"dyn res drops when fps low");
    ok(GameLogic.dynScaleStep(0.6,130,120,true)>0.6,"dyn res recovers with headroom");
    ok(GameLogic.dynScaleStep(0.5,10,120,false)==1.0,"dyn off = full res");
    ok(GameLogic.dynScaleStep(0.43,5,120,true)>=0.42,"dyn res floor");
    ok(GameLogic.thermalCap(3)<GameLogic.thermalCap(2)&&GameLogic.thermalCap(0)==1.0,"thermal caps");
    int[] rs4k=GameLogic.renderSize(2400,1080,2160,1.0);
    ok(rs4k[0]==3840&&rs4k[1]<=2160&&rs4k[1]>1600,"4K render size capped "+rs4k[0]+"x"+rs4k[1]);
    int[] rsDyn=GameLogic.renderSize(2400,1080,2160,0.5);
    ok(rsDyn[1]<rs4k[1],"dynamic scale lowers render res");
    ok(GameLogic.resLabel(3840,2160).startsWith("4K"),"4K label");
    ok(GameLogic.PACKS.length==3,"three asset packs");
    ok(GameLogic.rangeHeader(0)==null&&GameLogic.rangeHeader(500).equals("bytes=500-"),"resume range header");
    ok(GameLogic.downloadPct(50,200)==25&&GameLogic.downloadPct(999,200)==100,"download pct");
    ok(GameLogic.packUrl("x.zip").contains("/v3.0.0/x.zip"),"pack url");
    System.out.println("ALL TESTS PASSED: "+checks+" checks, "+ms.size()+" missions ("+jp+" JP + "+cn+" CN), "
      +WorldData.chapters(0).size()+"+"+WorldData.chapters(1).size()+" chapters");
  }
}
