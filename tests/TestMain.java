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
    System.out.println("ALL TESTS PASSED: "+checks+" checks, "+ms.size()+" missions ("+jp+" JP + "+cn+" CN), "
      +WorldData.chapters(0).size()+"+"+WorldData.chapters(1).size()+" chapters");
  }
}
