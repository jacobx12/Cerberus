package sk.jakub.cerber3d;
import android.graphics.*;
import android.view.View;
import java.io.*;
import java.util.Random;
import static java.lang.Math.*;
class Cloud extends View {
 int glow,ring,ink;int[] colors=new int[6];double spin;long prev; int state,shape,n;float[] xyz,points;Paint paint=new Paint(1);float drag,start,initial;boolean moved;int[] count=new int[6];
 static float[] read(InputStream in)throws Exception{
 ByteArrayOutputStream buf=new ByteArrayOutputStream();byte[] b=new byte[8192];int m;
 while((m=in.read(b))!=-1){if(buf.size()+m>8388608)throw new IOException();buf.write(b,0,m);}
 BufferedReader r=new BufferedReader(new StringReader(buf.toString("UTF-8")));String s;Random rnd=new Random(1);float[] data=new float[54000];int size=0;
 while((s=r.readLine())!=null){s=s.trim();if(!s.startsWith("v ")&&!s.startsWith("v\t"))continue;
 String[] a=s.split("\\s+",5);int j=size<18000?size:rnd.nextInt(size+1);size++;if(j>=18000)continue;
 for(int i=0;i<3;i++){float v=Float.parseFloat(a[i+1]);if(!Float.isFinite(v)||abs(v)>1e12)throw new IOException();data[j*3+i]=v;}}
 if(size<3)throw new IOException();size=min(size,18000);
 float scale=0;for(int i=0;i<3;i++){float lo=Float.MAX_VALUE,hi=-lo;for(int j=i;j<3*size;j+=3){lo=min(lo,data[j]);hi=max(hi,data[j]);}for(int j=i;j<3*size;j+=3)data[j]-=(lo+hi)/2;scale=max(scale,hi-lo);}
 if(scale<1e-12)throw new IOException();for(int i=0;i<size*3;i++)data[i]*=1.8f/scale;
 return java.util.Arrays.copyOf(data,size*3);
 }
 Cloud(MainActivity a,int k,float[] custom){super(a);shape=k;
 ink=a.theme.accent;glow=Panel.mix(a.theme.bg,ink,.29f);ring=(ink&0xffffff)|0x55000000;
 for(int i=0;i<6;i++)colors[i]=(Panel.mix(Panel.mix(0xff000000,ink,.32f),Panel.mix(ink,-1,.19f),i/5f)&0xffffff)|((95+i*32)<<24);
 if(ink==Panel.palette[0]){glow=0xff500509;ring=0x73962a2c;colors=new int[]{0x66850917,0x92980b19,0xaac3111d,0xccec1722,0xeaff3329,0xffff6542};}
 if(k==3&&custom!=null)xyz=custom;else{xyz=new float[51000];Random rand=new Random(22);
 for(int j=0;j<xyz.length;j+=3){double t=rand.nextDouble()*2*PI,y=rand.nextDouble()*2-1,r=sqrt(1-y*y);
 if(k==2){double u=rand.nextDouble()*2*PI;r=.76+.26*cos(u);y=.26*sin(u);}
 double x=r*cos(t),z=r*sin(t);
 if(k==12){
 double sy=y;
 if(j<29000){x*=.43*(1+.18*sy);y=.58+.61*sy;z*=.49;
 if(z>0){z+=.15*exp(-110*x*x-14*sy*sy)-.08*exp(-180*pow(abs(x)-.19,2)-60*sy*sy)+.04*exp(-25*x*x-200*pow(sy+.46,2));}}
 else if(j<34000){x=.23*cos(t);z=.23*sin(t);y=-.12+.32*sy;}
 else{x=1.09*cos(t)*sqrt(1-sy*sy);z=.49*sin(t)*sqrt(1-sy*sy);y=-1.05+.81*abs(sy);}
 }else if(k==6){
 double side=(j%2==0?1:-1),fold=sin(14*z+3*sin(6*y)+2*cos(7*x))+sin(12*y+2*cos(8*z)+sin(8*x));
 double f=1-.14*exp(-7*fold*fold)+.022*cos(13*x+5*y);
 x=side*(.52+.49*x*f);z*=1.13*f;y=.17+.79*y*f-.10*z*z;
 if(j<4200){x=r*cos(t)*.43;y=-.48+.29*y;z=-.58+.39*r*sin(t);}
 else if(j<5700){x=.14*r*cos(t);z=-.28+.13*r*sin(t)+.15*y;y=-.68+.46*y;}
 }else if(k==7){double u=y*7+(j%2)*PI,rr=.44+.052*cos(t);if(j%5==0){u=round(y*14)*.5;y=round(y*14)/14.;rr*=rand.nextDouble()*2-1;}x=rr*cos(u);z=rr*sin(u);y*=1.22;}
 else if(k==8){double rr=pow(rand.nextDouble(),.8),u=rr*5+(j%4)*PI/2+rand.nextGaussian()*.17;x=1.27*rr*cos(u);z=1.27*rr*sin(u);y*=.22*(1-rr)+.03;}
 else if(k==9){double u=(j%6)*PI/3,rr=1-abs(y);x=rr*(cos(u)*(1-t/(2*PI))+cos(u+PI/3)*t/(2*PI));z=rr*(sin(u)*(1-t/(2*PI))+sin(u+PI/3)*t/(2*PI));y*=1.33;}
 else if(k==10){x=1.1*(rand.nextDouble()*2-1);z=y;y=.25*sin(5*x+3*z)+.18*cos(z*5);}
 else if(k==11&&j%5!=0){double u=(j%3)*PI/3,h=1.18*cos(t);x=h*cos(u)-.32*sin(t)*sin(u);y=h*sin(u)+.32*sin(t)*cos(u);z=sin(t)*.72;}
 else if(k==11){x*=.26;y*=.26;z*=.26;}
 xyz[j]=(float)x;xyz[j+1]=(float)y;xyz[j+2]=(float)z;}}
 n=xyz.length/3;points=new float[12*n];}
 public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==0){initial=start=e.getX();moved=false;}if(e.getAction()==2){if(abs(e.getX()-initial)>18)moved=true;drag+=(e.getX()-start)*4/max(1,getWidth());start=e.getX();}if(e.getAction()==1&&moved){setPressed(false);cancelLongPress();return true;}return super.onTouchEvent(e);}
 protected void onDraw(Canvas c){
 float x=getWidth()/2f,y=getHeight()/2f,R=min(x,y)*.96f;if(R<1)return;
 long now=android.os.SystemClock.uptimeMillis();spin+=min(60,now-prev)*.001*(state==2?.85:.19);prev=now;
 double t=now%628319/1000.,angle=drag+(shape==12?.45*sin(spin):spin),co=cos(angle),si=sin(angle);
 paint.setShader(new RadialGradient(x,y,R*1.14f,glow,glow&0xffffff,Shader.TileMode.CLAMP));c.drawPaint(paint);paint.setShader(null);
 paint.setStrokeWidth(max(1,R*.004f));paint.setColor(state==0?ring:ink);
 c.save();c.translate(x,y);for(int i=0;i<120;i++){c.drawLine(0,R,0,R*(state==0?.97f:state==1?.90f+.078f*(float)sin(i*.37+t*5):state==2?.97f:.92f+.055f*(float)sin(i*.7+t*10)),paint);c.rotate(3);}c.restore();
 java.util.Arrays.fill(count,0);
 double rad=R*(.49+(state==0?.012:.045)*sin(t*(state==0?2:7))),tilt=shape==2?.77:shape==8||shape==10?.50:shape==6?.34:.12*sin(t),ct=cos(tilt),st=sin(tilt);
 for(int j=0;j<xyz.length;j+=3){double a=xyz[j],b=xyz[j+1],z=xyz[j+2],u=a*co-z*si,v=a*si+z*co,w=b*ct-v*st;v=v*ct+b*st;
 double f=shape==0?1+.085*sin(4*u+2*w+t)*cos(3*v-t)+.058*sin(5*w-3*v+t)+.017*sin(11*u+7*v-t):1;
 double scale=rad*f/(1-.15*v);int l=(int)max(0,min(5,2.1-1.6*u+v-1.1*w+1.35*cos(5*w+3*u+t)*sin(4*v+t)));
 int pos=l*2*n+count[l];points[pos]=(float)(x+scale*u);points[pos+1]=(float)(y-scale*w);count[l]+=2;}

 for(int i=0;i<6;i++){paint.setStrokeWidth(n<500?R*.025f:max(1.2f,R*.006f));paint.setColor(colors[i]);c.drawPoints(points,i*2*n,count[i],paint);}
 postInvalidateDelayed(33);
 }
}
