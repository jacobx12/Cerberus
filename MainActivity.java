package sk.jakub.cerber3d;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.lang.reflect.*;

public class MainActivity extends sk.jakub.cerberus.MainActivity {
 final Map<String,List<String>> catalog=new HashMap<>();
 final Map<String,Boolean> tests=new HashMap<>();
 final Map<sk.jakub.cerberus.Api.Msg,String> labels=new WeakHashMap<>();
 final Map<String,String> drafts=new HashMap<>();
 volatile Work work;String duration="";
 volatile SearchData webData;
 final Map<sk.jakub.cerberus.Api.Msg,SearchData> webReplies=new WeakHashMap<>();
 String diagnostic="",fresh,replyChat="",replyTag="";
 boolean returnChat;
 boolean creating;String progress="Pripravené · plán a návrh",lastBrief="";
 SharedPreferences prefs;
 Class<?> base=sk.jakub.cerberus.MainActivity.class;
 Object field(String n,Object... v){try{Field f=base.getDeclaredField(n);f.setAccessible(true);if(v.length>0)f.set(this,v[0]);return f.get(this);}catch(Exception e){throw new RuntimeException(e);}}
 void runAction(String n,Object... args){try{Method m=base.getDeclaredMethod(n,args.length==0?new Class[0]:new Class[]{String.class,boolean.class});m.setAccessible(true);m.invoke(this,args);}catch(Exception e){Toast.makeText(this,"Akcia zlyhala – "+n,1).show();}}
 int d(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 void tab(int t){field("drawerOpen",false);field("tab",t);runAction("buildUi");}
 protected void onCreate(Bundle b){
 prefs=getSharedPreferences("core3D",0);
 SharedPreferences p=getSharedPreferences("cerberus",0);
 if(!p.contains("red"))p.edit().putBoolean("red",true).apply();
 if(!prefs.contains("tone"))prefs.edit().putInt("tone",p.getBoolean("red",true)?0:1).apply();
 if(prefs.getInt("shape",0)==5)prefs.edit().putInt("shape",0).apply();
 super.onCreate(b);
 live=new LiveVoice(this);if(b==null)receiveShare(getIntent());
 
 getWindow().setSoftInputMode(16);
 }
 @Override protected void onNewIntent(Intent incoming){super.onNewIntent(incoming);receiveShare(incoming);}
 void receiveShare(Intent incoming){
 if(incoming==null||!Intent.ACTION_SEND.equals(incoming.getAction()))return;
 String shared=incoming.getStringExtra(Intent.EXTRA_TEXT);if(shared==null)return;
 String link=Tavily.publicUrl(shared);String id=getSharedPreferences("cerberus",0).getString("currentChat","hlavny");
 String draft=drafts.getOrDefault(id,"").trim();
 String value=link.isEmpty()?Team.cap(shared,4000):"Prečítaj a zhrň "+link;
 drafts.put(id,draft.isEmpty()?value:draft+"\n"+value);tab(1);
 }
 int detail=-1;
 Panel theme;
 public void onBackPressed(){
 int t=(int)field("tab");
 if(t==6&&detail>=0){detail=-1;tab(6);}
 else if(t==7&&returnChat){returnChat=false;tab(1);}else if(t==5||t==7){detail=0;tab(6);}
 else if(t!=0||(boolean)field("drawerOpen")){detail=-1;tab(0);}else super.onBackPressed();}
 void sample(){if(!(boolean)field("ttsReady")){Toast.makeText(this,"Hlas ešte nie je pripravený",0).show();return;}
 try{Method m=base.getDeclaredMethod("speak",String.class);m.setAccessible(true);m.invoke(this,(boolean)field("sk")?"Ahoj, som Cerberus. Ako ti môžem pomôcť?":"Hello, I am Cerberus. How can I help?");}catch(Exception e){Toast.makeText(this,"Hlas nie je dostupný",0).show();}}
 LiveVoice live;
 void refreshVoice(){if((int)field("tab")==1||(int)field("tab")==0)runAction("buildUi");}
 void stopAll(){if(live!=null)live.stop();Work.stop(this);field("speakReply",false);field("orbState",0);refreshVoice();}
 void voice(){if(live!=null)live.tap();else runAction("startVoice");}
 @Override protected void onResume(){super.onResume();if(live!=null)live.resume();}
 @Override protected void onPause(){if(live!=null)live.pause();super.onPause();}
  LinearLayout line(boolean vertical){LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?1:0);l.setGravity(17);return l;}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xfffff6f4);t.setGravity(17);return t;}
 GradientDrawable pill(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(45));g.setStroke(d(1),0x2effdfd9);return g;}
 View icon(int i,String desc,Runnable action){
 View v=new View(this){protected void onDraw(Canvas c){
 Paint p=new Paint(1);p.setColor(0xfffff6f3);p.setStrokeWidth(1.9f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
 c.translate(getWidth()/2f-d(12),getHeight()/2f-d(12));c.scale(d(24)/24f,d(24)/24f);
 switch(i){
 case 0:c.drawLines(new float[]{12,2,21,7,21,7,21,17,21,17,12,22,12,22,3,17,3,17,3,7,3,7,12,2,3,7,12,12,12,12,21,7,12,12,12,22},p);break;
 case 1:Path a=new Path();a.moveTo(3,3);a.lineTo(21,3);a.lineTo(21,17);a.lineTo(8,17);a.lineTo(3,21);a.close();c.drawPath(a,p);c.drawLines(new float[]{7,8,17,8,7,12,13,12},p);break;
 case 2:c.drawCircle(7,7,3,p);c.drawCircle(17,17,3,p);c.drawLines(new float[]{10,7,21,7,3,17,14,17},p);break;
 case 3:c.drawRoundRect(2,7,22,20,3,3,p);c.drawCircle(12,13,3.5f,p);c.drawLines(new float[]{7,7,9,4,9,4,15,4,15,4,17,7},p);break;
 case 4:c.drawCircle(12,12,9,p);c.drawLines(new float[]{12,2,12,7,12,17,12,22,2,12,7,12,17,12,22,12},p);break;
 default:if(isActivated())c.drawRoundRect(6,6,18,18,2,2,p);else if(isSelected())c.drawLines(new float[]{12,20,12,4,5,11,12,4,12,4,19,11},p);else{c.drawRoundRect(9,2,15,14,3,3,p);c.drawArc(5,4,19,18,0,180,false,p);c.drawLine(12,18,12,22,p);}
 }}};
 v.setContentDescription(desc);v.setOnClickListener(x->action.run());v.setLayoutParams(new LinearLayout.LayoutParams(d(48),d(48)));return v;
 }
 void pickObj(){startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE),932);}
  float[] mesh;
 protected void onActivityResult(int r,int s,Intent data){
 if(r!=932){
 if(r==11&&s==RESULT_OK&&data!=null){
 ArrayList<String> results=data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
 if(results!=null&&!results.isEmpty()){
 String cmd=results.get(0).toLowerCase(Locale.ROOT).trim().replaceFirst("^cerberus[, ]+","");
 if(cmd.matches("((zapni|nastav|prepni na) )?(vision|modrý režim|modry rezim|blue mode|červený režim|cerveny rezim|red mode)")){
 int tone=cmd.matches(".*(vision|modr|blue).*")?1:0;field("orbState",0);theme.color(tone);tab(0);return;}
 if(cmd.matches("(režim |rezim |jadro )?(humanoid|mozog|orb|galaxia|dna|atóm)")){
 int k=cmd.contains("humanoid")?12:cmd.contains("mozog")?6:cmd.contains("dna")?7:cmd.contains("galaxia")?8:cmd.contains("atóm")?11:0;
 prefs.edit().putInt("shape",k).apply();field("orbState",0);tab(0);return;}
 }}
 super.onActivityResult(r,s,data);return;}
 if(s!=RESULT_OK||data==null)return;
 new Thread(()->{try(InputStream in=getContentResolver().openInputStream(data.getData())){
 float[] pts=Cloud.read(in);
 try(DataOutputStream out=new DataOutputStream(openFileOutput("mesh",0))){out.writeInt(pts.length);for(float x:pts)out.writeFloat(x);}
 runOnUiThread(()->{mesh=pts;prefs.edit().putInt("shape",3).apply();detail=4;tab(6);});
 }catch(Exception e){runOnUiThread(()->Toast.makeText(this,"Vyber OBJ s vrcholmi v x y z do 8 MB",1).show());}}).start();
 }
 String draft="";
 public void setContentView(View old){
 if((boolean)field("red")!=(prefs.getInt("tone",0)!=1))prefs.edit().putInt("tone",(boolean)field("red")?0:1).apply();
 theme=new Panel(this);int page=(int)field("tab");
 getWindow().setStatusBarColor(theme.bg);getWindow().setNavigationBarColor(theme.bg);
 if(page<0||page>7){tab(0);return;}
 if(page==1){super.setContentView(new Chat(theme).screen());return;}
 if(page!=0){super.setContentView(theme.screen(page));return;}
 detail=-1;
 int k=prefs.getInt("shape",0);
  if(mesh==null&&getFileStreamPath("mesh").exists())try(DataInputStream in=new DataInputStream(openFileInput("mesh"))){float[] arr=new float[in.readInt()];for(int j=0;j<arr.length;j++)arr[j]=in.readFloat();mesh=arr;}catch(Exception ignored){}
 LinearLayout root=new LinearLayout(this){protected void onDraw(Canvas c){Paint p=new Paint();p.setShader(new RadialGradient(getWidth()*.58f,getHeight()*1.08f,getHeight()*.34f,theme.accent==Panel.palette[0]?0xff79231a:Panel.mix(theme.bg,theme.accent,.38f),theme.bg,Shader.TileMode.CLAMP));c.drawPaint(p);}};
 root.setWillNotDraw(false);root.setOrientation(1);root.setPadding(d(13),d(6),d(13),d(9));
 LinearLayout header=line(false),title=line(true);title.setGravity(19);title.setPadding(d(6),0,0,0);
 TextView brand=label("CERBERUS",14);brand.setLetterSpacing(.21f);title.addView(brand);
 TextView mode=label(prefs.getInt("tone",0)==1?"○  VISION":"○  Hlasový asistent",12);mode.setTextColor(Panel.mix(theme.accent,-1,.54f));mode.setPadding(0,d(4),0,0);title.addView(mode);
 
 header.addView(title,new LinearLayout.LayoutParams(0,-1,1));header.addView(icon(0,"Nástroje",()->theme.open(7)));header.addView(icon(1,"Chat",()->tab(1)));header.addView(icon(2,"Nastavenia",()->theme.open(-1)));root.addView(header,-1,d(54));
 TextView status=label("",13);status.setTextColor(Panel.mix(theme.accent,-1,.62f));
 int h=Calendar.getInstance().get(11);
 TextView greeting=label(h<5||h>=18?"Dobrý večer":h<10?"Dobré ráno":"Dobrý deň",30);
 greeting.setMaxLines(3);greeting.setEllipsize(android.text.TextUtils.TruncateAt.END);greeting.setOnClickListener(v->tab(1));
 Cloud core=new Cloud(this,k,mesh);core.setOnClickListener(v->voice());core.setContentDescription("Ťukni na jadro a hovor");
 root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,.15f));View center=core;
 root.addView(center,new LinearLayout.LayoutParams(-1,0,1));
 status.setOnClickListener(v->Work.controls(this));root.addView(status,-1,d(48));root.addView(greeting,-1,-2);
 if(!replyTag.isEmpty()&&replyChat.equals(theme.p.getString("currentChat","hlavny"))&&!"".equals(field("lastReply"))){TextView tag=label(replyTag+(diagnostic.isEmpty()?"":"  ·  Podrobnosti"),12);tag.setTextColor(0xffcebdbd);tag.setOnClickListener(v->tab(1));root.addView(tag,-1,d(26));}root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,.17f));
 LinearLayout bar=line(false);bar.setBackground(pill(theme.card));bar.setPadding(d(4),0,d(6),0);bar.addView(icon(3,"Pridať fotku",()->runAction("pickPhoto")));
 EditText input=new EditText(this);input.setSingleLine();input.setBackground(null);input.setTextColor(-1);input.setHintTextColor(Panel.mix(theme.accent,-1,.62f));input.setTextSize(15);input.setHint("Opýtaj sa Cerbera");input.setImeOptions(4);input.setText(draft);input.setSelection(draft.length());bar.addView(input,new LinearLayout.LayoutParams(0,-1,1));
 Runnable send=()->{String msg=input.getText().toString().trim();if(msg.isEmpty())voice();else if((int)field("orbState")==2){Toast.makeText(this,"Počkaj na odpoveď.",0).show();}else{input.setText("");draft="";runAction("sendMessage",msg,false);}};
 TextView stop=label("■",22);stop.setContentDescription("Zastaviť všetko");stop.setOnClickListener(v->stopAll());bar.addView(stop,d(40),d(48));
 View mic=icon(5,"Mikrofón",send);mic.setBackground(pill(theme.accent==Panel.palette[0]?0xffe73722:Panel.mix(theme.accent,0xff000000,.15f)));bar.addView(mic);root.addView(bar,-1,d(64));
 input.setOnEditorActionListener((v,a,e)->{if(a==4){send.run();return true;}return false;});
 input.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){}public void afterTextChanged(android.text.Editable e){draft=e.toString();mic.setSelected(!draft.trim().isEmpty());mic.invalidate();mic.setContentDescription(mic.isSelected()?"Odoslať":"Mikrofón");}});
 mic.setSelected(!draft.trim().isEmpty());
 super.setContentView(root);
 root.post(new Runnable(){String last="";public void run(){if(!root.isAttachedToWindow())return;int state=(int)field("orbState");core.state=state;
 stop.setVisibility(state==0?View.GONE:View.VISIBLE);core.setContentDescription(state==3?"Prerušiť a hovoriť":"Hovoriť");
 mic.setActivated(state==3&&!mic.isSelected());mic.setContentDescription(mic.isSelected()?"Odoslať":state==3?"Zastaviť hlas":"Mikrofón");
 String msg=new String[]{"Ťukni na jadro a hovor","Počúvam…","Rozmýšľam…","Hovorím · ťuknutím prevezmeš slovo"}[Math.max(0,Math.min(3,state))];
 if(state==1&&live!=null&&!live.partial.isEmpty())msg=live.partial;
 if(state==2)msg=Work.live(MainActivity.this)+"  ·  Podrobnosti / Stop";
 if(state==0&&field("attachedImageB64")!=null&&!field("attachedImageB64").equals(""))msg="Fotka priložená";
 if(!msg.contentEquals(status.getText()))status.setText(msg);
 String reply=(String)field("lastReply");if(reply!=null&&!reply.isEmpty()&&!reply.equals(last)){last=reply;greeting.setTextSize(17);greeting.setText(SearchData.plain(Flow.clean(reply)));}
 root.postDelayed(this,220);}});
 }
}
