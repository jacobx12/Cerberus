package sk.jakub.cerber3d;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
class Panel {
 final MainActivity a;final SharedPreferences p; final int accent,bg,card,stroke;
 static final int[] palette={0xffff3022,0xff389aff,0xff995dff,0xff0bcbb7,0xffffa127,0xfffa498b,0xff61ce57,0xffa4bdd2};
 static final String[] colors={"Červená","VISION modrá","Fialová","Tyrkysová","Jantárová","Ružová","Zelená","Strieborná"};
 static final String[] shapes={"Živé častice","Guľa","Prstenec","Vlastný OBJ","Import OBJ","Častice","Mozog","DNA","Galaxia","Kryštál","Vlna","Atóm","Humanoid"};
 static final String[] titles={"AI a kľúče","Tvoj PC","Hlas a jazyk","Konverzácia","Vzhľad a téma","Podpor Cerberus","O aplikácii a pomoc","Nástroje","Častice","Internet"};
 static final String[] pages={"Cerberus","Správy","Creative Studio","Pamäť","Moduly","AI a kľúče","Nastavenia","AI modely"};
 static int mix(int a,int b,float f){return Color.rgb((int)(Color.red(a)*(1-f)+Color.red(b)*f),(int)(Color.green(a)*(1-f)+Color.green(b)*f),(int)(Color.blue(a)*(1-f)+Color.blue(b)*f));}
 Panel(MainActivity m){a=m;p=a.getSharedPreferences("cerberus",0);accent=palette[a.prefs.getInt("tone",0)];bg=accent==palette[0]?0xff070304:mix(0xff030303,accent,.043f);card=mix(0xff090707,accent,.086f);stroke=mix(card,0xffffffff,.13f);}
 int d(int n){return a.d(n);}
 GradientDrawable box(int col,int radius){GradientDrawable g=new GradientDrawable();g.setColor(col);g.setCornerRadius(d(radius));g.setStroke(1,stroke);return g;}
 TextView text(String s,int size,boolean title){TextView v=a.label(s,size);v.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);v.setIncludeFontPadding(false);v.setTextColor(title?0xfffff7f6:mix(0xffc7c1c1,accent,.07f));if(title)v.setTypeface(Typeface.create("sans-serif-medium",0));return v;}
 View glyph(int id){return new View(a){protected void onDraw(Canvas c){
 Paint q=new Paint(3);q.setColor(id<0?0xffeee0dc:mix(accent,-1,.32f));q.setStrokeWidth(1.85f);q.setStyle(Paint.Style.STROKE);q.setStrokeJoin(Paint.Join.ROUND);q.setStrokeCap(Paint.Cap.ROUND);
 c.translate(getWidth()/2f-d(12),getHeight()/2f-d(12));c.scale(d(24)/24f,d(24)/24f);
 Path b=new Path();
 switch(id){
 case -2:c.drawLines(new float[]{4,12,20,12,4,12,11,5,4,12,11,19},q);break;
 case -1:c.drawLines(new float[]{10,7,15,12,15,12,10,17},q);break;
 case 0:c.drawCircle(15.5f,8,6,q);c.drawPoint(17,7,q);b.moveTo(10,11);b.lineTo(2,19);b.lineTo(2,22);b.lineTo(6,22);b.lineTo(6,19);b.lineTo(9,19);b.lineTo(9,17);b.lineTo(13,13);break;
 case 1:c.drawRoundRect(2,3,22,17,2,2,q);c.drawLines(new float[]{12,17,12,21,8,21,16,21},q);break;
 case 2:for(int j=0;j<5;j++){int r=new int[]{2,6,10,5,2}[j];c.drawLine(2+5*j,12-r,2+5*j,12+r,q);}break;
 case 3:b.moveTo(2,22);b.lineTo(2,5);b.quadTo(2,3,4,3);b.lineTo(20,3);b.quadTo(22,3,22,5);b.lineTo(22,17);b.lineTo(6,17);b.close();c.drawLines(new float[]{7,7,16,7,7,10,18,10,7,13,13,13},q);break;
 case 4:b.moveTo(12,22);b.cubicTo(-2,22,-1,2,12,2);b.cubicTo(24,2,25,17,16,15);b.cubicTo(10,14,18,22,12,22);c.drawPoints(new float[]{6,12,8,8,13,6,17,9},q);break;
 case 9:c.drawCircle(12,12,10,q);c.drawOval(7,2,17,22,q);c.drawLine(2,12,22,12,q);break;
 case 5:b.moveTo(12,21);b.cubicTo(-9,6,7,-2,12,6);b.cubicTo(17,-2,33,6,12,21);break;
 default:c.drawCircle(12,12,10,q);b.moveTo(9,9);b.cubicTo(9,4,19,6,14,11);b.quadTo(12,12,12,14);c.drawPoint(12,17,q);}
 c.drawPath(b,q);}};}
 LinearLayout group(LinearLayout parent){LinearLayout g=a.line(true);g.setBackground(box(card,21));g.setClipToOutline(true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=d(20);parent.addView(g,lp);return g;}
 void row(LinearLayout g,int i,String title,String desc,Runnable action){
 if(g.getChildCount()>0){View div=new View(a);div.setBackgroundColor(stroke);g.addView(div,-1,1);}
 LinearLayout r=a.line(false);r.setPadding(d(8),d(12),d(10),d(12));r.setMinimumHeight(d(67));
 if(i>=0)r.addView(glyph(i),d(40),d(32));
 LinearLayout col=a.line(true);col.setGravity(19);col.setPadding(d(8),0,d(6),0);col.addView(text(title,16,true));if(desc.length()>0){TextView sub=text(desc,13,false);sub.setPadding(0,d(4),0,0);sub.setLineSpacing(d(2),1);col.addView(sub);}
 r.addView(col,new LinearLayout.LayoutParams(0,-2,1));r.addView(glyph(-1),d(32),d(30));
 r.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x28ffffff),null,new ColorDrawable(-1)));r.setOnClickListener(v->action.run());g.addView(r,-1,-2);}
 Object call(String name)throws Exception{Method m=a.base.getDeclaredMethod(name);m.setAccessible(true);return m.invoke(a);}
 String model(){try{return call("modelLineText").toString().replace("▾","").trim();}catch(Exception e){return "Poskytovatelia a modely";}}
 void open(int idx){a.detail=idx;a.tab(6);}
 void menu(LinearLayout body){
 String[] subs={model(),p.getBoolean("en_pc",false)?"Povolené · Ollama / LM Studio":"Zatiaľ nenastavené",(p.getBoolean("voiceFemale",false)?"Ženský":"Mužský")+", "+((boolean)a.field("sk")?"slovenčina":"angličtina"),p.getBoolean("detailed",false)?"Podrobné odpovede":"Krátke odpovede",shapes[a.prefs.getInt("shape",0)]+" · "+colors[a.prefs.getInt("tone",0)],"Pomôž zlepšiť hlasového asistenta","Verzia 4.0.3"};
 LinearLayout g=null;for(int j=0;j<7;j++){int i=j;if(i==0||i==2||i==5)g=group(body);row(g,i,titles[i],subs[i],()->open(i));if(i==0)row(g,9,titles[9],WebEngine.summary(p),()->open(9));}}
 void info(LinearLayout body,String s){TextView v=text(s,15,false);v.setLineSpacing(d(4),1);v.setPadding(d(10),0,d(10),d(18));body.addView(v,-1,-2);}
 void color(int n){a.prefs.edit().putInt("tone",n).apply();p.edit().putBoolean("red",n!=1).apply();a.field("red",n!=1);}
 void appearance(LinearLayout body){
 int k=a.prefs.getInt("shape",0),tone=a.prefs.getInt("tone",0);
 Cloud preview=new Cloud(a,k,a.mesh);body.addView(preview,-1,d(162));
 TextView heading=text(colors[tone],15,true);heading.setGravity(17);body.addView(heading,-1,d(34));
 for(int j=0;j<2;j++){LinearLayout l=a.line(false);body.addView(l,-1,d(48));for(int i=j*4;i<j*4+4;i++){int n=i;FrameLayout f=new FrameLayout(a);View sw=new View(a);GradientDrawable b=box(palette[i],24);if(i==tone)b.setStroke(d(3),-1);sw.setBackground(b);f.addView(sw,new FrameLayout.LayoutParams(d(34),d(34),17));f.setContentDescription(colors[i]);f.setSelected(i==tone);f.setOnClickListener(v->{color(n);open(4);});l.addView(f,new LinearLayout.LayoutParams(0,-1,1));}}
 body.addView(new View(a),-1,d(16));
 LinearLayout g=group(body);for(int i:new int[]{6,12,0,7,8,11,9,10,1,2,3}){int n=i;row(g,-1,(i==k?"✓   ":"")+shapes[i],i==3?"Importovať súbor do 8 MB":"",()->{
 if(n==3){if(a.mesh==null)a.pickObj();else new android.app.AlertDialog.Builder(a).setItems(new String[]{"Použiť uložený model","Importovať nový OBJ"},(dlg,pos)->{if(pos==1)a.pickObj();else{a.prefs.edit().putInt("shape",3).apply();open(4);}}).show();return;}a.prefs.edit().putInt("shape",n).apply();open(4);});}
 }
 void detail(LinearLayout body,int i)throws Exception{
 if(i<0){menu(body);return;}
 if(i==9){WebEngine.controls(new Models(this),body);return;}
 if(i==7){LinearLayout g=group(body);for(int j:new int[]{2,3,4})row(g,-1,pages[j],"",()->a.tab(j));return;}
 if(i==4){appearance(body);return;}
 if(i==0){LinearLayout g=group(body);row(g,0,"Poskytovatelia a kľúče","Prístup, účty a záloha",()->a.tab(5));row(g,4,"AI modely",model(),()->a.tab(7));return;}
 if(i==1){Class<?> c=Class.forName("sk.jakub.cerberus.Core");Method m=c.getDeclaredMethod("byId",String.class);m.setAccessible(true);Object pc=m.invoke(null,"pc");Method pcCard=a.base.getDeclaredMethod("providerCard",pc.getClass());pcCard.setAccessible(true);View v=(View)pcCard.invoke(a,pc);style(v);new Models(this).form((LinearLayout)v,sk.jakub.cerberus.Core.byId("pc"));body.addView(v);return;}
 if(i==5){info(body,"Čo by mal Cerberus zvládnuť lepšie? Návrh môžeš zdieľať cez aplikáciu podľa vlastného výberu.");row(group(body),5,"Zdieľať návrh","",()->a.startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,"Cerberus 4.0.3 – môj návrh na zlepšenie: "),"Zdieľať návrh")));return;}
 if(i==6){info(body,"CERBERUS   /   4.0.3\n\nHlasový asistent pre Android\nAutor nápadu · Jakub\n\nŤukni na jadro a polož otázku. Počas odpovede ťukni na mikrofón, ak chceš hovoriť, alebo na STOP, ak ju chceš ukončiť. Pre hlasový vstup povoľ mikrofón. Dostupnosť slovenčiny závisí od hlasového systému telefónu.\n\nVlastný model sa zobrazuje ako častice z vrcholov súboru OBJ bez materiálov a textúr.");return;}
 ScrollView s=(ScrollView)call("settingsScreen");ViewGroup list=(ViewGroup)s.getChildAt(0);LinearLayout part=(LinearLayout)list.getChildAt(i);list.removeView(part);part.removeViewAt(0);
 
 style(part);part.setBackground(box(card,20));body.addView(part,-1,-2);
 if(i==2){row(group(body),2,"Vyskúšať hlas","",()->a.sample());
 LinearLayout liveGroup=group(body);
 Switch liveSwitch=new Switch(a);liveSwitch.setText("Live Voice · automaticky počúvať po odpovedi");liveSwitch.setTextColor(-1);liveSwitch.setChecked(a.prefs.getBoolean("liveVoice402",true));liveSwitch.setOnCheckedChangeListener((w,x)->{a.prefs.edit().putBoolean("liveVoice402",x).apply();if(a.live!=null)a.live.stop();});liveGroup.addView(liveSwitch);
 Switch interrupt=new Switch(a);interrupt.setText("Experimentálne · prerušenie vlastným hlasom");interrupt.setTextColor(-1);interrupt.setChecked(a.prefs.getBoolean("barge402",false));interrupt.setOnCheckedChangeListener((w,x)->a.prefs.edit().putBoolean("barge402",x).apply());liveGroup.addView(interrupt);
 Switch confirm=new Switch(a);confirm.setText("Pred odoslaním skontrolovať rozpoznanú reč");confirm.setTextColor(-1);confirm.setChecked(a.prefs.getBoolean("confirmVoice402",false));confirm.setOnCheckedChangeListener((w,x)->a.prefs.edit().putBoolean("confirmVoice402",x).apply());liveGroup.addView(confirm);
 info(liveGroup,"Počas hlasovej relácie môže mikrofón počúvať aj pri odpovedi. Vyžaduje kompatibilné potlačenie ozveny; môže zachytiť hlas asistenta. Tlačidlom ■ ukončíš reláciu alebo úlohu.");
 }
 }
 void style(View v){
 if(v instanceof Button){Button b=(Button)v;boolean active=b.getCurrentTextColor()==-1;
 b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),box(mix(card,accent,active?.6f:.09f),18),null));b.setAllCaps(false);b.setTextSize(13);b.setMinWidth(0);b.setMinimumWidth(0);b.setTextColor(-1);b.setPadding(d(9),d(6),d(9),d(6));}
 if(v instanceof LinearLayout&&v.getBackground() instanceof GradientDrawable)v.setBackground(box(card,18));
 if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int j=0;j<g.getChildCount();j++)style(g.getChildAt(j));}}
 View screen(int t){
 LinearLayout root=a.line(true);root.setBackgroundColor(bg);root.setGravity(48);
 LinearLayout bar=a.line(false);bar.setPadding(d(7),d(2),d(14),d(10));View back=glyph(-2);back.setContentDescription("Späť");back.setOnClickListener(v->a.onBackPressed());bar.addView(back,d(48),d(48));
 TextView title=text(t==6&&a.detail>=0?titles[a.detail]:pages[t],24,false);title.setTextColor(0xfffff6f4);title.setPadding(d(6),0,0,0);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar,-1,-2);
 if(t==6||t==7){ScrollView scroll=new ScrollView(a);LinearLayout body=a.line(true);body.setGravity(48);body.setPadding(d(18),d(6),d(18),d(24));scroll.addView(body);root.addView(scroll,-1,-1);
 try{if(t==7)new Models(this).page(body);else detail(body,a.detail);}catch(Exception e){android.util.Log.e("Cerberus","Settings",e);info(body,"Sekciu sa nepodarilo načítať.");row(group(body),-1,"Späť na nastavenia","",()->open(-1));}
 }else{
 FrameLayout frame=(FrameLayout)a.field("content");((ViewGroup)frame.getParent()).removeView(frame);root.addView(frame,new LinearLayout.LayoutParams(-1,0,1));
 frame.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener(){public void onChildViewRemoved(View p,View v){}public void onChildViewAdded(View p,View v){
 style(v);if(v instanceof ScrollView){View child=((ScrollView)v).getChildAt(0);if(child instanceof LinearLayout){
 if(t==2)new Cerebro(Panel.this).mount((LinearLayout)child);
 if(t==5)new Models(Panel.this).api((LinearLayout)child);
 if(t==4){LinearLayout modules=(LinearLayout)child;for(int j=modules.getChildCount()-1;j>=0;j--){View item=modules.getChildAt(j);if(item instanceof ViewGroup){View heading=((ViewGroup)item).getChildAt(0);if(heading instanceof TextView&&((TextView)heading).getText().toString().matches(".*(Moje AI appky|My AI apps).*"))modules.removeViewAt(j);}}}
  View first=((LinearLayout)child).getChildAt(0);if(first instanceof TextView&&!(first instanceof Button)&&!(first instanceof EditText)&&((TextView)first).getText().length()<28)first.setVisibility(View.GONE);}}
 if(t==1&&v instanceof LinearLayout){View first=((LinearLayout)v).getChildAt(0);if(first instanceof LinearLayout){LinearLayout l=(LinearLayout)first;for(int j=0;j<Math.min(3,l.getChildCount());j++)l.getChildAt(j).setVisibility(View.GONE);}}
 }});
 }return root;}
}
