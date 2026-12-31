import java.io.*;import java.util.Random;import static java.lang.Math.*;
class Paint {Paint(int a){}void setColor(int c){}void setShader(Object o){}void setStrokeWidth(float f){}}
class Shader {enum TileMode{CLAMP}}
class RadialGradient{RadialGradient(Object...o){}}
class Canvas{int n;void drawPaint(Paint p){}void save(){}void translate(float x,float y){}void drawLine(Object...o){}void rotate(int a){}void restore(){}void drawPoints(float[] data,int start,int count,Paint p){for(int i=start;i<start+count;i++)if(!Float.isFinite(data[i]))throw new Error();n+=count/2;}}
class Check{public static void main(String[] args)throws Exception{
float[] mesh=Cloud.read(new ByteArrayInputStream("v 1 0 0\nv 0 1 0\nv 0 0 1".getBytes()));
for(int k=0;k<4;k++)for(int i=0;i<4;i++){Cloud c=new Cloud(null,k,mesh);c.state=i;Canvas v=new Canvas();c.onDraw(v);if(v.n!=(k==3?3:17000))throw new Error();}
for(String bad:new String[]{"","v NaN 0 1","v 0 0 0\nv 0 0 0\nv 0 0 0"})try{Cloud.read(new ByteArrayInputStream(bad.getBytes()));throw new Error();}catch(IOException ok){}
System.out.println("16 projections, OBJ and 3 invalid inputs passed");}}
class Cloud {
 int getWidth(){return 1080;}int getHeight(){return 1200;}void postInvalidateDelayed(int i){} int state,shape,n;float[] xyz,points;Paint paint=new Paint(1);float drag,start;int[] count=new int[6];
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
 Cloud(Object a,int k,float[] custom){shape=k;
 if(k==3&&custom!=null)xyz=custom;else{xyz=new float[51000];Random rand=new Random(22);
 for(int j=0;j<xyz.length;j+=3){double t=rand.nextDouble()*2*PI,y=rand.nextDouble()*2-1,r=sqrt(1-y*y);
 if(k==2){double u=rand.nextDouble()*2*PI;r=.76+.26*cos(u);y=.26*sin(u);}
 xyz[j]=(float)(r*cos(t));xyz[j+1]=(float)y;xyz[j+2]=(float)(r*sin(t));}}
 n=xyz.length/3;points=new float[12*n];}
 protected void onDraw(Canvas c){
 float x=getWidth()/2f,y=getHeight()/2f,R=min(x,y)*.96f;if(R<1)return;
 double t=1234L%628319/1000.,angle=drag+t*(state==2?.8:.2),co=cos(angle),si=sin(angle);
 paint.setShader(new RadialGradient(x,y,R*1.14f,0xff500509,0x00090000,Shader.TileMode.CLAMP));c.drawPaint(paint);paint.setShader(null);
 paint.setStrokeWidth(max(1,R*.004f));paint.setColor(state==0?0x73962a2c:0xffe23526);
 c.save();c.translate(x,y);for(int i=0;i<120;i++){c.drawLine(0,R,0,R*(state==0?.97f:.94f+.035f*(float)sin(i*.7+t*6)),paint);c.rotate(3);}c.restore();
 java.util.Arrays.fill(count,0);
 double rad=R*(.49+(state==0?.012:.045)*sin(t*(state==0?2:7))),tilt=shape==2?.77:.12*sin(t),ct=cos(tilt),st=sin(tilt);
 for(int j=0;j<xyz.length;j+=3){double a=xyz[j],b=xyz[j+1],z=xyz[j+2],u=a*co-z*si,v=a*si+z*co,w=b*ct-v*st;v=v*ct+b*st;
 double f=shape==0?1+.085*sin(4*u+2*w+t)*cos(3*v-t)+.058*sin(5*w-3*v+t)+.017*sin(11*u+7*v-t):1;
 double scale=rad*f/(1-.15*v);int l=(int)max(0,min(5,2.1-1.6*u+v-1.1*w+1.35*cos(5*w+3*u+t)*sin(4*v+t)));
 int pos=l*2*n+count[l];points[pos]=(float)(x+scale*u);points[pos+1]=(float)(y-scale*w);count[l]+=2;}
 int[] colors={0x66850917,0x92980b19,0xaac3111d,0xccec1722,0xeaff3329,0xffff6542};
 for(int i=0;i<6;i++){paint.setStrokeWidth(n<500?R*.025f:max(1.2f,R*.006f));paint.setColor(colors[i]);c.drawPoints(points,i*2*n,count[i],paint);}
 postInvalidateDelayed(33);
 }
}
