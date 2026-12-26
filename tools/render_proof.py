#!/usr/bin/env python3
"""Off-device actual-renderer proof: same geometry/shader rules as the game
(texture-array PBR, windows overlay, sky, ACES-ish grade), rendered with
ModernGL/llvmpipe using the real CC0 pack textures. NOT a phone screenshot."""
import math, os, random, sys
import numpy as np
import moderngl
from PIL import Image

ROOT = os.path.expanduser("~/workspace/sakura-jade")
TEXDIR = os.path.join(ROOT, "packs/work/tex")
import zipfile, io
ZIP = zipfile.ZipFile(os.path.join(ROOT,"packs/sakura-assets-tex.zip")) if os.path.exists(os.path.join(ROOT,"packs/sakura-assets-tex.zip")) else None
SKYDIR = os.path.join(ROOT, "packs/work/sky")
NAMES = ["asphalt","concrete","plaster","brick","wood","roof","stone","grass",
 "sand","dirt","metal","tatami","marble","corrugated","foliage","cherry","cobble",
 "rock","snow","gravel","woodfloor","bamboo","concretewall","shoji"]
SCALE = [7,5,6,4.5,4,3.2,5,5,8,6,4,5,6,4,3.4,3.4,4,9,7,5,4.5,3.6,6,3]
T = {n:i for i,n in enumerate(NAMES)}
random.seed(7)

verts = []
cur = [-1]
def col3(c): return ((c>>16&255)/255,(c>>8&255)/255,(c&255)/255)
def v(x,y,z,c,nx,ny,nz,typ=0):
    u=vv=0.0
    if cur[0]>=0:
        sc=SCALE[cur[0]]
        if abs(ny)>=abs(nx) and abs(ny)>=abs(nz): u,vv=x/sc,z/sc
        elif abs(nx)>=abs(nz): u,vv=z/sc,y/sc
        else: u,vv=x/sc,y/sc
    r,g,b=col3(c)
    verts.extend([x,y,z,r,g,b,nx,ny,nz,u,vv,typ,cur[0]])
def normal(a,b,c):
    ux,uy,uz=b[0]-a[0],b[1]-a[1],b[2]-a[2]
    vx,vy,vz=c[0]-a[0],c[1]-a[1],c[2]-a[2]
    nx,ny,nz=uy*vz-uz*vy,uz*vx-ux*vz,ux*vy-uy*vx
    l=math.sqrt(nx*nx+ny*ny+nz*nz) or 1
    return nx/l,ny/l,nz/l
def quad(a,b,c,d,col,typ=0):
    n=normal(a,b,c)
    for p in (a,b,c,a,c,d): v(p[0],p[1],p[2],col,*n,typ)
def box(x,y,z,w,h,d,col,typ=0):
    x1,x2,z1,z2,y2=x-w/2,x+w/2,z-d/2,z+d/2,y+h
    quad((x1,y2,z1),(x2,y2,z1),(x2,y2,z2),(x1,y2,z2),col,typ)
    quad((x1,y,z2),(x2,y,z2),(x2,y2,z2),(x1,y2,z2),col,typ)
    quad((x2,y,z1),(x1,y,z1),(x1,y2,z1),(x2,y2,z1),col,typ)
    quad((x2,y,z2),(x2,y,z1),(x2,y2,z1),(x2,y2,z2),col,typ)
    quad((x1,y,z1),(x1,y,z2),(x1,y2,z2),(x1,y2,z1),col,typ)
def prism(x,y,z,w,h,d,col,ridge_z=False):
    hw,hd=w/2,d/2
    if not ridge_z:
        quad((x-hw,y,z-hd),(x+hw,y,z-hd),(x+hw,y+h,z),(x-hw,y+h,z),col)
        quad((x+hw,y,z+hd),(x-hw,y,z+hd),(x-hw,y+h,z),(x+hw,y+h,z),col)
        n=normal((x-hw,y,z-hd),(x-hw,y+h,z),(x-hw,y,z+hd))
        for p in ((x-hw,y,z-hd),(x-hw,y+h,z),(x-hw,y,z+hd)): v(*p,col,*n)
        n=normal((x+hw,y,z+hd),(x+hw,y+h,z),(x+hw,y,z-hd))
        for p in ((x+hw,y,z+hd),(x+hw,y+h,z),(x+hw,y,z-hd)): v(*p,col,*n)
    else:
        quad((x-hw,y,z+hd),(x-hw,y,z-hd),(x,y+h,z-hd),(x,y+h,z+hd),col)
        quad((x+hw,y,z-hd),(x+hw,y,z+hd),(x,y+h,z+hd),(x,y+h,z-hd),col)
        n=normal((x-hw,y,z-hd),(x,y+h,z-hd),(x+hw,y,z-hd))
        for p in ((x-hw,y,z-hd),(x,y+h,z-hd),(x+hw,y,z-hd)): v(*p,col,*n)
        n=normal((x+hw,y,z+hd),(x,y+h,z+hd),(x-hw,y,z+hd))
        for p in ((x+hw,y,z+hd),(x,y+h,z+hd),(x-hw,y,z+hd)): v(*p,col,*n)
def cyl(x,y,z,r,h,col,seg=10,typ=0):
    for i in range(seg):
        a1,a2=i*2*math.pi/seg,(i+1)*2*math.pi/seg
        quad((x+math.cos(a1)*r,y,z+math.sin(a1)*r),(x+math.cos(a2)*r,y,z+math.sin(a2)*r),
             (x+math.cos(a2)*r,y+h,z+math.sin(a2)*r),(x+math.cos(a1)*r,y+h,z+math.sin(a1)*r),col,typ)
def disc(x,y,z,r,col,typ=0,seg=28):
    for i in range(seg):
        a1,a2=i*2*math.pi/seg,(i+1)*2*math.pi/seg
        v(x,y,z,col,0,1,0,typ)
        v(x+math.cos(a1)*r,y,z+math.sin(a1)*r,col,0,1,0,typ)
        v(x+math.cos(a2)*r,y,z+math.sin(a2)*r,col,0,1,0,typ)
def card(x,y,z,w,h,yaw,col):
    ux,uz=math.cos(yaw)*w/2,-math.sin(yaw)*w/2
    nx,nz=math.sin(yaw),math.cos(yaw)
    p=[(x-ux,y,z-uz),(x+ux,y,z+uz),(x+ux,y+h,z+uz),(x-ux,y+h,z-uz)]
    uv=[(0,0),(1,0),(1,1),(0,1)]
    r,g,b=col3(col)
    for k in (0,1,2,0,2,3):
        verts.extend([p[k][0],p[k][1],p[k][2],r,g,b,nx,0.35,nz,uv[k][0],uv[k][1],3,cur[0]])
def flat(x1,z1,x2,z2,y,col,typ=0):
    quad((x1,y,z1),(x2,y,z1),(x2,y,z2),(x1,y,z2),col,typ)
def strip(x1,z1,x2,z2,w,y,col,typ=0):
    dx,dz=x2-x1,z2-z1; l=math.hypot(dx,dz); ux,uz=-dz/l*w/2,dx/l*w/2
    quad((x1-ux,y,z1-uz),(x1+ux,y,z1+uz),(x2+ux,y,z2+uz),(x2-ux,y,z2-uz),col,typ)
def mountain(x,z,r,h,seed,snow_frac):
    rings,seg=12,44
    P=[]
    for i in range(rings+1):
        f=i/rings; rr=r*(1-f)**0.82+2; yy=h*f**1.35; row=[]
        for j in range(seg):
            a=j*2*math.pi/seg
            hsh=abs(math.sin(seed+j*3.7+i*9.1)*43758.5)%1
            rad=rr*(0.90+0.10*math.sin(a*3+seed+i*0.7)+0.06*math.sin(a*7+seed*2-i))
            row.append((x+math.cos(a)*rad, h if i==rings else yy*(0.94+0.10*math.sin(a*4+seed+i)), z+math.sin(a)*rad))
        P.append(row)
    for i in range(rings):
        for j in range(seg):
            f=(i+0.5)/rings
            cur[0]=T['snow'] if f>snow_frac else T['rock'] if f>0.45 else T['grass']
            col=0xFFFFFF if f>snow_frac else 0x9AA5B2 if f>0.45 else 0x7FA66B
            quad(P[i][j],P[i][(j+1)%seg],P[i+1][(j+1)%seg],P[i+1][j],col)
    cur[0]=-1
def tree(x,z,cherry=False,scale=1.0):
    cyl(x,0,z,0.22*scale,3.4*scale,0x6B4A35,8,3)
    cur[0]=T['cherry'] if cherry else T['foliage']
    for i in range(5):
        card(x,2.2*scale+i*0.9*scale,z,(5.6-i*0.7)*scale,3.2*scale,i*0.63,0xF2D8E4 if cherry else 0xC8E0B0)
    cur[0]=-1
def building(x,z,w,d,h,wall,tex,roof_col,sign=None):
    cur[0]=tex; box(x,0,z,w,h,d,wall,1); cur[0]=-1
    cur[0]=T['stone']; box(x,0,z,w+0.35,0.9,d+0.35,0xB8B2A6); cur[0]=-1
    if h<22:
        cur[0]=T['roof']; prism(x,h,z,w+1.6,2.6+random.random()*1.6,d+1.6,roof_col,random.random()>0.5); cur[0]=-1
        cyl(x-w/2-0.55,0.4,z-d/2-0.55,0.09,h-0.4,0x6B7280,6,4)
    else:
        cur[0]=T['concrete']; box(x,h,z,w+0.6,0.7,d+0.6,0x8A929E); cur[0]=-1
        cyl(x+w*0.25,h+0.7,z,1.7,2.8,0x9AA3AD,12,4)
    cur[0]=T['wood']; box(x,0,z-d/2-0.12,1.8,2.1,0.22,0xC9A87C); cur[0]=-1
    if sign: box(x,3.4,z-d/2-0.25,w*0.7,1.0,0.3,sign,5)
    box(x,h-0.35,z,w+0.9,0.55,d+0.9,0x9A8F80)
    if h>16:
        fy=6
        while fy<h-3:
            box(x,fy,z-d/2-0.85,w*0.72,0.22,1.7,0x8A97A5)
            box(x,fy+0.22,z-d/2-1.62,w*0.72,0.95,0.09,0x5B6B7A,4)
            box(x-w*0.24,fy+0.22,z-d/2-0.5,1.15,0.85,0.55,0xC8CCD2,4)
            fy+=6
    box(x,0.12,z-d/2-0.1,w*0.92,2.6,0.18,0x7FB6CC,4)

def build_scene(night=False):
    verts.clear()
    cur[0]=T['grass']; flat(-700,-500,700,700,-0.05,0x3E8F3A); cur[0]=-1
    # sea + beach
    flat(-700,240,700,900,0.15,0x1D6FA5,2)
    cur[0]=T['sand']; flat(-700,205,700,245,0.06,0xE8DCC0); cur[0]=-1
    disc(0,0.22,252,700,0xEAF7FF,8,8)  # foam hint
    # main street
    cur[0]=T['asphalt']; strip(-420,70,420,70,7,0.06,0xD8DCE2); cur[0]=-1
    for s in range(-400,420,24):
        strip(s,70,s+9,70,0.28,0.09,0xF8FAFC,7)
    cur[0]=T['concrete']
    strip(-420,62.5,420,62.5,2.2,0.08,0xC8CCD2); strip(-420,77.5,420,77.5,2.2,0.08,0xC8CCD2)
    cur[0]=-1
    # cross street + level crossing + train track
    cur[0]=T['asphalt']; strip(-30,-300,-30,240,7,0.055,0xD8DCE2); cur[0]=-1
    strip(-500,-140,500,-140,3.2,0.12,0x6B7280)
    for s in range(-480,500,24): box(s,0.12,-140,2.4,0.15,0.5,0x5B4636)
    # green train
    for i in range(4):
        cxp=60-i*21
        box(cxp,0.6,-140,20,3.4,2.9,0x2E9E5B,4)
        box(cxp,3.95,-140,19,0.3,2.6,0xE5E7EB)
        box(cxp,2.2,-140,19.6,1.0,3.0,0x1F2937,1)
    # buildings: varied heights/facades/roofs (seaside town)
    walls=[0xF3E5D8,0xE8DCC8,0xE4E0D4,0xF0E0E0,0xD6C7B2,0xE7D8C9]
    roofs=[0x5B6B7A,0x8A4B3A,0x3E5C50,0x74655A,0x2F4A6B]
    texs=[T['plaster'],T['brick'],T['concretewall'],T['wood'],T['bamboo']]
    signs=[0xEF4444,0x22C55E,0x3B82F6,0xF59E0B,0xEC4899]
    random.seed(11)
    for gx in range(-360,380,52):
        for gz in (-230,-178,-90,-38,14,120,172):
            if abs(gx)<70 and abs(gz-70)<90: continue
            if random.random()<0.30:
                tree(gx+random.uniform(-10,10),gz+random.uniform(-10,10),random.random()<0.4)
                cur[0]=T['gravel']; strip(gx-22,gz-18,gx+22,gz+18,2.4,0.07,0xE8E0D0); cur[0]=-1
                continue
            h=6+random.random()*16 if gz>0 else 10+random.random()*34
            building(gx,gz,16+random.random()*14,16+random.random()*12,h,
                     random.choice(walls),random.choice(texs),random.choice(roofs),
                     random.choice(signs) if random.random()>0.55 else None)
    # cafe + post office (hero)
    building(-52,108,26,18,7,0xFFF3E0,T['plaster'],0x8A4B3A,0xF59E0B)
    building(52,108,24,18,8,0xE8F0E4,T['brick'],0x3E5C50,0x22C55E)
    # cherry street trees + lamps + poles
    for s in range(-380,400,46):
        tree(s+8,84,s%92==0,0.9)
        box(s,0,66,0.22,5.2,0.22,0x374151)
        box(s,5.2,66,0.65,0.4,0.65,0xFDE68A if night else 0x9CA3AF,5)
        if night:
            disc(s,0.14,72,7.5,0xFDE68A,8); disc(s,0.16,72,3.6,0xFFF3C4,8)
        cyl(s+20,0,58,0.17,9.5,0x8A7A66,8)
        box(s+20,8.6,58,2.6,0.18,0.18,0x5B4636)
    # harbour boat
    box(160,0.4,190,34,3.4,9,0xF1F5F9,4); box(160,3.8,190,20,3.4,7,0xE2E8F0,1)
    cyl(150,3.8,190,0.3,11,0x8D6E63,8)
    # Fuji + hills
    mountain(-500,-650,780,560,3.1,0.68)
    mountain(420,-700,520,250,5.3,0.82)
    mountain(-80,-820,600,300,7.7,0.8)
    return np.array(verts,dtype='f4')

VS="""#version 330
in vec3 aPos;in vec3 aCol;in vec3 aNorm;in vec2 aUv;in float aType;in float aTex;
uniform mat4 uMVP;uniform float uTime;
out vec3 vCol;out vec3 vNorm;out vec3 vPos;out vec2 vUv;out float vType;out float vTex;
void main(){vec3 p=aPos;
if(aType>2.5&&aType<3.5){float s=sin(uTime*1.7+p.x*0.08+p.z*0.06)*0.13*max(0.0,p.y-1.0);p.x+=s;p.z+=s*0.6;}
vCol=aCol;vNorm=aNorm;vPos=p;vUv=aUv;vType=aType;vTex=aTex;
gl_Position=uMVP*vec4(p,1.0);}"""
FS="""#version 330
precision highp float;
in vec3 vCol;in vec3 vNorm;in vec3 vPos;in vec2 vUv;in float vType;in float vTex;
uniform vec3 uSun;uniform vec3 uSunCol;uniform vec3 uSkyAmb;uniform vec3 uGndAmb;
uniform vec3 uFogCol;uniform vec2 uFogDist;uniform float uTime;uniform vec3 uCam;
uniform sampler2DArray uDiffArr;uniform sampler2DArray uNormArr;uniform float uExposure;
out vec4 frag;
void main(){vec3 n=normalize(vNorm);if(!gl_FrontFacing)n=-n;float rough=0.88;
vec3 albedo=vCol;float alpha=1.0;
if(vTex>-0.5){vec4 tx=texture(uDiffArr,vec3(vUv,vTex));
vec4 nm=texture(uNormArr,vec3(vUv,vTex));rough=mix(rough,nm.a,0.75);
vec3 tn=nm.rgb*2.0-1.0;
vec3 q0=dFdx(vPos);vec3 q1=dFdy(vPos);vec2 st0=dFdx(vUv);vec2 st1=dFdy(vUv);
float det=st0.x*st1.y-st1.x*st0.y;
if(abs(det)>1e-9){vec3 tang=normalize((q0*st1.y-q1*st0.y)/det);
vec3 bitan=normalize(cross(n,tang));
n=normalize(tang*tn.x+bitan*tn.y+n*max(tn.z,0.15));}
if(vTex>13.5&&vTex<15.5){if(tx.a<0.42)discard;albedo=tx.rgb*1.2;}
else{albedo=tx.rgb*mix(vec3(1.06),vCol*1.35,(vTex>6.5&&vTex<7.5)||(vTex>16.5&&vTex<18.5)?0.62:0.24);if(vTex>16.5&&vTex<17.5)albedo=mix(albedo,vec3(dot(albedo,vec3(0.333)))*vec3(0.92,0.98,1.10),0.62);}}
vec3 vd=normalize(uCam-vPos);
if(vType>0.5&&vType<1.5&&abs(n.y)<0.55){vec2 g=vec2((vPos.x+vPos.z)/3.1,vPos.y/3.0);
vec2 f=fract(g);float win=step(0.30,f.x)*step(f.x,0.72)*step(0.38,f.y)*step(f.y,0.80);
float lit=step(0.5,fract(floor(g.x)*0.37+floor(g.y)*0.61));
float night=clamp(0.85-uSun.y*2.2,0.0,1.0);
vec3 glass=mix(vec3(0.10,0.16,0.22),vec3(1.7,1.1,0.55),lit*night);
glass+=vec3(0.35,0.45,0.55)*pow(1.0-max(dot(vd,n),0.0),2.0)*0.8;
albedo=mix(albedo,glass,win*0.92);rough=mix(rough,0.18,win);
float mull=step(f.x,0.05)+step(0.95,f.x)+step(f.y,0.06)+step(0.94,f.y);
albedo=mix(albedo,albedo*0.4,clamp(mull,0.0,1.0)*0.6);}
if(vType>1.5&&vType<2.5){vec2 wp=vPos.xz;
vec3 wn=normalize(vec3(sin(wp.x*0.55+uTime*1.7)*0.16,1.0,cos(wp.y*0.48-uTime*1.4)*0.16));n=wn;rough=0.07;
float fres=pow(1.0-max(dot(vd,n),0.0),3.0);
albedo=mix(albedo*0.85,mix(vec3(0.25,0.45,0.62),uFogCol,0.45),0.18+0.55*fres);alpha=0.82+0.16*fres;}
float diff=max(dot(n,normalize(uSun)),0.0);
float hemi=0.5+0.5*n.y;vec3 amb=mix(uGndAmb,uSkyAmb,hemi);
vec3 col=albedo*(amb+uSunCol*diff);
vec3 hv=normalize(normalize(uSun)+vd);float ndh=max(dot(n,hv),0.0);
float a2=rough*rough;float ggx=a2/(3.14159*pow(ndh*ndh*(a2-1.0)+1.0,2.0));
float fres2=0.04+0.96*pow(1.0-max(dot(vd,hv),0.0),5.0);
col+=uSunCol*ggx*fres2*diff*0.55;
if(vType>4.5&&vType<5.5)col=albedo*(1.5+0.35*sin(uTime*2.4+vPos.x));
if(vType>6.5&&vType<7.5)col=albedo*(amb+uSunCol*diff);
if(vType>7.5&&vType<8.5){col=albedo*1.3;alpha=0.15;}
float d=distance(uCam,vPos);float f=smoothstep(uFogDist.x,uFogDist.y,d);
col=mix(col,uFogCol,clamp(f,0.0,1.0)*alpha);
frag=vec4(col*uExposure,alpha);}"""
SKY_VS="""#version 330
in vec3 aPos;uniform mat4 uInvVP;out vec3 vDir;
void main(){vec4 wp=uInvVP*vec4(aPos.xy,1.0,1.0);vDir=wp.xyz/wp.w;
gl_Position=vec4(aPos.xy,0.99999,1.0);}"""
SKY_FS="""#version 330
precision highp float;in vec3 vDir;
uniform vec3 uSun;uniform vec3 uCam;uniform vec3 uFogCol;
uniform sampler2D uSky;uniform float uSkyOn;out vec4 frag;
void main(){vec3 dir=normalize(vDir-uCam);vec3 sun=normalize(uSun);
float h=clamp(dir.y,-1.0,1.0);float sunH=clamp(sun.y,-0.25,1.0);
vec3 zen=mix(vec3(0.05,0.10,0.30),vec3(0.16,0.38,0.78),smoothstep(-0.05,0.55,sunH));
vec3 hor=mix(vec3(0.10,0.10,0.18),vec3(0.72,0.82,0.92),smoothstep(-0.05,0.5,sunH));
float warm=pow(max(dot(dir,sun),0.0),3.0)*smoothstep(0.45,0.02,abs(sunH-0.08));
hor=mix(hor,vec3(1.05,0.52,0.26),warm*0.85);
vec3 col=mix(hor,zen,pow(clamp(h,0.0,1.0),0.55));
if(uSkyOn>0.5){vec2 equi=vec2(atan(dir.z,dir.x)/6.28318+0.5,acos(clamp(dir.y,-1.0,1.0))/3.14159);
col=mix(col,texture(uSky,equi).rgb*1.05,smoothstep(-0.04,0.05,h));}
col=mix(col,uFogCol,smoothstep(0.06,-0.08,h));
float sd=max(dot(dir,sun),0.0);
col+=vec3(1.2,0.85,0.55)*pow(sd,350.0)*3.2;
col+=vec3(1.0,0.62,0.34)*pow(sd,18.0)*0.42;
frag=vec4(col,1.0);}"""
POST_VS="""#version 330
in vec3 aPos;out vec2 vUv;void main(){vUv=aPos.xy*0.5+0.5;gl_Position=vec4(aPos.xy,0.0,1.0);}"""
POST_FS="""#version 330
precision highp float;in vec2 vUv;uniform sampler2D uTex;out vec4 frag;
vec3 aces(vec3 x){return clamp(x*(2.51*x+0.03)/(x*(2.43*x+0.59)+0.14),0.0,1.0);}
void main(){vec3 c=texture(uTex,vUv).rgb*1.12;
vec3 m=aces(c);float lum=dot(m,vec3(0.299,0.587,0.114));
m=mix(vec3(lum),m,1.14);vec2 q=vUv-0.5;m*=1.0-dot(q,q)*0.55;
frag=vec4(pow(m,vec3(0.96)),1.0);}"""

def look_at(eye,center,up=(0,1,0)):
    e=np.array(eye,float);c=np.array(center,float)
    f=c-e;f/=np.linalg.norm(f)
    s=np.cross(f,up);s/=np.linalg.norm(s)
    u=np.cross(s,f)
    m=np.identity(4)
    m[0,:3]=s;m[1,:3]=u;m[2,:3]=-f
    m[:3,3]=[-s@e,-u@e,f@e]
    return m
def perspective(fov,asp,near,far):
    f=1/math.tan(math.radians(fov)/2);m=np.zeros((4,4))
    m[0,0]=f/asp;m[1,1]=f;m[2,2]=(far+near)/(near-far);m[2,3]=2*far*near/(near-far);m[3,2]=-1
    return m

def load_array(ctx,kind,size):
    layers=[]
    for i,name in enumerate(NAMES):
        base=os.path.join(TEXDIR,f"{i}_{name}_{kind}")
        path=None
        for ext in (".jpg",".png"):
            if os.path.exists(base+ext): path=base+ext;break
        zname=f"tex/{i}_{name}_{kind}.jpg"
        zname_png=f"tex/{i}_{name}_{kind}.png"
        if ZIP and zname in ZIP.namelist():
            img=Image.open(io.BytesIO(ZIP.read(zname))).convert("RGBA").resize((size,size))
        elif ZIP and zname_png in ZIP.namelist():
            img=Image.open(io.BytesIO(ZIP.read(zname_png))).convert("RGBA").resize((size,size))
        elif path:
            img=Image.open(path).convert("RGBA").resize((size,size))
        else:
            img=Image.new("RGBA",(size,size),(180,175,165,255))
        if kind=="nor":
            rz=f"tex/{i}_{name}_rough.jpg"
            if ZIP and rz in ZIP.namelist():
                r=Image.open(io.BytesIO(ZIP.read(rz))).convert("L").resize((size,size))
                img.putalpha(r)
        layers.append(np.array(img))
    data=np.stack(layers).astype('u1')
    tex=ctx.texture_array((size,size,24),4,data.tobytes())
    tex.build_mipmaps();tex.repeat_x=True;tex.repeat_y=True
    tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR)
    return tex

def render(out,night=False):
    ctx=moderngl.create_standalone_context()
    W,H=1600,900
    fbo=ctx.framebuffer(color_attachments=[ctx.texture((W,H),4,dtype='f2')],
                        depth_attachment=ctx.depth_renderbuffer((W,H)))
    prog=ctx.program(vertex_shader=VS,fragment_shader=FS)
    sky_prog=ctx.program(vertex_shader=SKY_VS,fragment_shader=SKY_FS)
    post=ctx.program(vertex_shader=POST_VS,fragment_shader=POST_FS)
    diff=load_array(ctx,"diff",1024);norm=load_array(ctx,"nor",512)
    diff.use(2);norm.use(3)
    prog['uDiffArr']=2;prog['uNormArr']=3
    sky_tex=None
    sky_name="sky_night.jpg" if night else "sky_day.jpg"
    for cand in (os.path.join(SKYDIR,sky_name),os.path.join(TEXDIR,sky_name)):
        if ZIP and f"tex/{sky_name}" in ZIP.namelist():
            img=Image.open(io.BytesIO(ZIP.read(f"tex/{sky_name}"))).convert("RGB")
            sky_tex=ctx.texture(img.size,3,np.array(img).tobytes())
            sky_tex.repeat_x=True;sky_tex.use(4);break
        if os.path.exists(cand):
            img=Image.open(cand).convert("RGB")
            sky_tex=ctx.texture(img.size,3,np.array(img).tobytes())
            sky_tex.repeat_x=True;sky_tex.use(4);break
    data=build_scene(night)
    vbo=ctx.buffer(data.tobytes())
    vao=ctx.vertex_array(prog,[(vbo,'3f 3f 3f 2f 1f 1f','aPos','aCol','aNorm','aUv','aType','aTex')])
    quad=ctx.buffer(np.array([-1,-1,0,1,-1,0,-1,1,0,1,1,0],dtype='f4').tobytes())
    sky_vao=ctx.vertex_array(sky_prog,[(quad,'3f','aPos')])
    post_vao=ctx.vertex_array(post,[(quad,'3f','aPos')])
    if night:
        eye=(110,24,205);center=(-90,6,-30)
        sun=(-0.4,0.55,-0.4);sun_col=(0.42,0.48,0.68)
        sky_amb=(0.30,0.36,0.55);gnd=(0.16,0.17,0.20);fog=(0.07,0.10,0.20);expo=1.35
    else:
        eye=(110,24,205);center=(-90,6,-30)
        sun=(0.55,0.62,0.42);sun_col=(1.25,1.0,0.78)
        sky_amb=(0.40,0.42,0.50);gnd=(0.20,0.19,0.15);fog=(0.62,0.76,0.90);expo=1.05
    sl=math.sqrt(sum(x*x for x in sun));sun=tuple(x/sl for x in sun)
    proj=perspective(68,W/H,0.3,4200);view=look_at(eye,center);mvp=proj@view
    fbo.use();ctx.clear(*fog,1.0,depth=1.0)
    ctx.enable(moderngl.DEPTH_TEST)
    sky_prog['uInvVP'].write(np.linalg.inv(mvp).T.astype('f4').tobytes())
    sky_prog['uSun']=sun;sky_prog['uCam']=eye;sky_prog['uFogCol']=fog
    sky_prog['uSky']=4;sky_prog['uSkyOn']=1.0 if sky_tex else 0.0
    ctx.depth_mask=False;sky_vao.render(moderngl.TRIANGLE_STRIP);ctx.depth_mask=True
    prog['uMVP'].write(mvp.T.astype('f4').tobytes())
    prog['uSun']=sun;prog['uSunCol']=sun_col;prog['uSkyAmb']=sky_amb;prog['uGndAmb']=gnd
    prog['uFogCol']=fog;prog['uFogDist']=(800,2600);prog['uTime']=12.0
    prog['uCam']=eye;prog['uExposure']=expo
    ctx.enable(moderngl.BLEND);ctx.blend_func=moderngl.SRC_ALPHA,moderngl.ONE_MINUS_SRC_ALPHA
    vao.render(moderngl.TRIANGLES)
    ctx.disable(moderngl.BLEND)
    # post
    out_fbo=ctx.framebuffer(color_attachments=[ctx.texture((W,H),4)])
    out_fbo.use();fbo.color_attachments[0].use(0);post['uTex']=0
    ctx.disable(moderngl.DEPTH_TEST);post_vao.render(moderngl.TRIANGLE_STRIP)
    img=Image.frombytes("RGBA",(W,H),out_fbo.read(components=4)).transpose(Image.FLIP_TOP_BOTTOM)
    img.convert("RGB").save(out)
    print(out,img.size,"verts",len(data)//13)

if __name__=="__main__":
    os.makedirs(os.path.join(ROOT,"screenshots"),exist_ok=True)
    render(os.path.join(ROOT,"screenshots/01-hero-seaside-actual.png"),night=False)
    render(os.path.join(ROOT,"screenshots/02-shanghai-night-actual.png"),night=True)
