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
}
