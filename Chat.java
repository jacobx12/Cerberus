package sk.jakub.cerber3d;
import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.text.TextUtils;
import sk.jakub.cerberus.Api.Msg;
import java.util.*;
import java.lang.reflect.Method;
class Chat {
 final MainActivity a;final Panel u;final Models tools;
 final LinearLayout root,thread;final ScrollView scroll;final List<Msg> history;
 final String id;
 EditText input;boolean follow=true;
 int d(int n){return a.d(n);}
 Chat(Panel ui){a=ui.a;u=ui;tools=new Models(u);root=a.line(true);thread=a.line(true);scroll=new ScrollView(a);history=(List<Msg>)a.field("history");id=u.p.getString("currentChat","hlavny");}
 void toast(String s){Toast.makeText(a,s,0).show();}
 boolean busy(){int s=(int)a.field("orbState");return s==1||s==2;}
 TextView action(String label,String desc,Runnable r){
 TextView t=a.label(label,14);t.setContentDescription(desc);t.setTextColor(Panel.mix(u.accent,-1,.72f));t.setPadding(d(9),0,d(9),0);t.setMinHeight(d(42));t.setOnClickListener(v->r.run());return t;}
 void drawer(){
 if(busy()){toast("Počkaj na dokončenie odpovede.");return;}
 try{
 Dialog dlg=new Dialog(a,android.R.style.Theme_Material_Dialog_NoActionBar);ScrollView sv=new ScrollView(a);LinearLayout col=a.line(true);col.setPadding(d(14),d(20),d(14),d(18));col.setGravity(48);sv.setBackgroundColor(u.bg);sv.addView(col);
 tools.add(col,u.text("Konverzácie",22,true));
 tools.add(col,tools.button("Poznámka pre ďalší model",()->{
 EditText pin=new EditText(a);pin.setMinLines(3);pin.setMaxLines(8);pin.setHint("Cieľ, rozhodnutia a ďalší krok");pin.setText(u.p.getString("pin."+id,""));pin.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1200)});
 new AlertDialog.Builder(a).setTitle("Pamäť tohto chatu").setMessage("Poznámka sa odošle modelom v tomto chate aj pri nadväzujúcom hľadaní. Nevkladaj heslá ani kľúče.").setView(pin).setPositiveButton("Uložiť",(x,y)->{u.p.edit().putString("pin."+id,pin.getText().toString().trim()).apply();toast("Poznámka uložená");}).setNeutralButton("Vymazať",(x,y)->u.p.edit().remove("pin."+id).apply()).setNegativeButton("Zrušiť",null).show();}));
 LinearLayout original=(LinearLayout)u.call("chatsBar");LinearLayout items=(LinearLayout)((HorizontalScrollView)original.getChildAt(0)).getChildAt(0);
 for(int j=0;j<items.getChildCount();j++){View old=items.getChildAt(j);if(!(old instanceof Button))continue;Button b=(Button)old;
 TextView row=tools.button(b.getText().toString(),()->{dlg.dismiss();b.performClick();});
 row.setOnLongClickListener(v->{new AlertDialog.Builder(a).setMessage("Odstrániť tento chat?").setPositiveButton("Odstrániť",(x,y)->{dlg.dismiss();b.performLongClick();}).setNegativeButton("Zrušiť",null).show();return true;});
 if(j>=items.getChildCount()-2||!b.isLongClickable())row.setOnLongClickListener(null);tools.add(col,row);}
 tools.add(col,action("Vymazať správy","Vymazať tento rozhovor",()->new AlertDialog.Builder(a).setMessage("Vymazať správy z tohto chatu?").setNegativeButton("Zrušiť",null).setPositiveButton("Vymazať",(x,y)->{dlg.dismiss();history.clear();u.p.edit().remove("pin."+id).apply();a.webData=null;a.field("lastReply","");a.runAction("saveHistory");a.runAction("persistCurrentChat");a.tab(1);}).show()));
 dlg.setContentView(sv);dlg.show();Window w=dlg.getWindow();w.setGravity(Gravity.LEFT);w.setLayout(Math.min(d(335),a.getResources().getDisplayMetrics().widthPixels*85/100),-1);
 }catch(Exception e){toast("Históriu sa nepodarilo otvoriť.");}}
 void bottom(){scroll.post(()->{if(follow)scroll.scrollTo(0,thread.getHeight());});}
 void speak(String s){
 if((int)a.field("orbState")==3){a.stopAll();return;}
 if(busy()||!(boolean)a.field("ttsReady")){toast("Hlas ešte nie je pripravený.");return;}
 try{Method m=a.base.getDeclaredMethod("speak",String.class);m.setAccessible(true);m.invoke(a,s);}catch(Exception e){toast("Čítanie nie je dostupné.");}}
 CharSequence format(String s){try{Method m=a.base.getDeclaredMethod("markdown",String.class);m.setAccessible(true);return (CharSequence)m.invoke(a,s);}catch(Exception e){return s;}}
 void bubble(Msg message,boolean user,String question,boolean latest){String raw=message.text;
 String s=user?raw:Flow.clean(raw);
 TextView t=u.text("",16,false);t.setTextColor(0xfffaf7f6);t.setLineSpacing(d(3),1);t.setTextIsSelectable(true);
 LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(user?-2:-1,-2);lp.gravity=user?Gravity.RIGHT:Gravity.LEFT;lp.topMargin=d(14);
 if(user){t.setBackground(u.box(Panel.mix(u.card,u.accent,.22f),20));t.setMaxWidth(a.getResources().getDisplayMetrics().widthPixels*81/100);t.setPadding(d(16),d(11),d(16),d(11));t.setText(s);}
 else if(latest&&s.equals(a.fresh)&&id.equals(a.replyChat)&&a.diagnostic.isEmpty()){
 a.fresh=null;long start=android.os.SystemClock.uptimeMillis();t.post(new Runnable(){public void run(){if(!t.isAttachedToWindow())return;int n=(int)Math.min(s.length(),(android.os.SystemClock.uptimeMillis()-start+35)*Math.max(.09,s.length()/1700.));if(n==s.length()){t.setText(format(s));bottom();return;}if(n>0&&Character.isHighSurrogate(s.charAt(n-1)))n--;t.setText(s.substring(0,n));bottom();t.postDelayed(this,32);}});
 }else t.setText(format(s));
 thread.addView(t,lp);if(user)return;
 boolean current=latest&&id.equals(a.replyChat)&&raw.equals(a.field("lastReply"));
 if(current&&a.replyTag!=null&&!a.replyTag.isEmpty())a.labels.put(message,a.replyTag);if(a.labels.containsKey(message)){TextView tag=u.text(a.labels.get(message),12,false);tag.setPadding(0,d(8),0,0);thread.addView(tag,-1,-2);}
 if(current&&a.webData!=null&&raw.equals(a.webData.text))a.webReplies.put(message,a.webData);
 Online.sources(this,a.webReplies.get(message));
 String diag=Flow.error(raw)?Flow.details(raw):current?a.diagnostic:"";
 HorizontalScrollView actions=new HorizontalScrollView(a);actions.setHorizontalScrollBarEnabled(false);LinearLayout line=a.line(false);actions.addView(line);
 line.addView(action("Kopírovať","Kopírovať odpoveď",()->{((ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Cerberus",s));toast("Skopírované");}));
 if(diag.isEmpty())line.addView(action("Čítať","Čítať alebo zastaviť",()->speak(s)));
 else line.addView(action("Podrobnosti","Diagnostika",()->new AlertDialog.Builder(a).setTitle("Diagnostika API").setMessage(diag).setPositiveButton("Zatvoriť",null).show()));
 if(question!=null)line.addView(action("Zopakovať","Opýtať sa znova",()->send(question,false)));
 thread.addView(actions,-1,-2);
 }
 void draw(){
 thread.removeAllViews();String prev=null;
 if(history.isEmpty())thread.addView(u.text("Ako ti môžem pomôcť?",23,true),-1,d(120));
 for(int i=0;i<history.size();i++){Msg m=history.get(i);if(m.text==null)continue;boolean user="user".equals(m.role);if(user)prev=m.text;bubble(m,user,prev,i==history.size()-1);}
 if((int)a.field("orbState")==2){TextView pending=u.text("Cerberus premýšľa…",15,false);pending.setOnClickListener(v->Work.controls(a));pending.setPadding(0,d(16),0,d(16));thread.addView(pending,-1,-2);pending.post(new Runnable(){public void run(){if(!pending.isAttachedToWindow()||!busy())return;pending.setText(Work.live(a)+"\nPodrobnosti / Zastaviť");pending.postDelayed(this,250);}});}
 bottom();}
 void send(String msg,boolean clear){if(msg.trim().isEmpty()){a.voice();return;}if(busy()||(int)a.field("orbState")==3)a.stopAll();follow=true;if(clear)input.setText("");a.runAction("sendMessage",msg.trim(),false);draw();}
 View screen(){
 root.setBackgroundColor(u.bg);root.setPadding(d(8),d(3),d(8),d(8));LinearLayout header=a.line(false);View back=u.glyph(-2);back.setContentDescription("Domov");back.setOnClickListener(v->a.onBackPressed());header.addView(back,d(46),d(48));
 TextView model=action(u.model()+"  ▾","Zmeniť AI model",()->{a.returnChat=true;a.tab(7);});model.setSingleLine();model.setEllipsize(TextUtils.TruncateAt.MIDDLE);model.setTextColor(-1);header.addView(model,new LinearLayout.LayoutParams(0,-2,1));
 TextView menu=action("☰","História chatov",this::drawer);menu.setTextSize(23);header.addView(menu,d(48),d(48));root.addView(header,-1,-2);
 try{if((boolean)u.call("currentIsolated"))root.addView(a.label("Izolovaný chat",12),-1,d(25));}catch(Exception ignored){}
 thread.setGravity(48);thread.setPadding(d(10),d(3),d(10),d(16));scroll.addView(thread);scroll.setOnTouchListener((v,e)->{if(e.getAction()==2)follow=false;if(e.getAction()==1)follow=scroll.getScrollY()+scroll.getHeight()>=thread.getHeight()-d(30);return false;});root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 LinearLayout bar=a.line(false);bar.setBackground(u.box(u.card,28));bar.setPadding(d(5),d(5),d(5),d(5));
 bar.addView(a.icon(3,"Pridať fotku",()->a.runAction("pickPhoto")));
 boolean web=u.p.getBoolean("searchAlways",false);TextView toggle=action("Web","Vyhľadávanie na webe",()->{});toggle.setTextColor(web?u.accent:0xffbab5b5);toggle.setOnClickListener(v->{boolean on=!u.p.getBoolean("searchAlways",false);u.p.edit().putBoolean("searchAlways",on).apply();toggle.setTextColor(on?u.accent:0xffbab5b5);toast(on?"Web zapnutý":"Web vypnutý");});toggle.setOnLongClickListener(v->{
 EditText query=tools.edit("Čo hľadať na Googli?");query.setText(input.getText().toString());
 new AlertDialog.Builder(a).setTitle("Google v prehliadači").setMessage("Otvor článok a zvoľ Zdieľať → Cerberus. Pred odoslaním môžeš upraviť otázku.").setView(query).setNegativeButton("Späť",null).setPositiveButton("Otvoriť Google",(dlg,n)->{
 String q=query.getText().toString().trim();if(Tavily.KEYS.matcher(q).find()){toast("Odstráň API kľúč.");return;}
 try{a.startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.google.com/search?q="+android.net.Uri.encode(q))));}catch(Exception e){toast("Prehliadač sa nepodarilo otvoriť.");}}).show();return true;});bar.addView(toggle);
 input=tools.edit("Správa");input.setSingleLine(false);input.setMaxLines(5);input.setBackground(null);input.setText(a.drafts.getOrDefault(id,""));input.setSelection(input.length());bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
 TextView stop=action("■","Zastaviť všetko",()->a.stopAll());bar.addView(stop,d(42),d(46));
 View send=a.icon(5,"Mikrofón",()->send(input.getText().toString(),true));send.setBackground(u.box(Panel.mix(u.accent,0xff000000,.15f),26));bar.addView(send);
 Runnable update=()->{a.drafts.put(id,input.getText().toString());send.setSelected(!input.getText().toString().trim().isEmpty());send.setContentDescription(send.isSelected()?"Odoslať":"Mikrofón");send.invalidate();};tools.watch(input,update);update.run();
 if(a.field("attachedImageB64")!=null&&!"".equals(a.field("attachedImageB64")))root.addView(action("Fotka priložená   ×","Odstrániť prílohu",()->{a.field("attachedImageB64",(Object)null);a.tab(1);}));
 TextView voiceStatus=u.text("",13,false);voiceStatus.setVisibility(View.GONE);root.addView(voiceStatus,-1,-2);
 root.addView(bar,-1,-2);
 root.post(new Runnable(){public void run(){if(!root.isAttachedToWindow())return;int st=(int)a.field("orbState");stop.setVisibility(st==0?View.GONE:View.VISIBLE);String status=st==1?(a.live!=null&&!a.live.partial.isEmpty()?a.live.partial:"Počúvam…"):st==3?"Hovorím · mikrofón prevezme slovo":"";voiceStatus.setText(status);voiceStatus.setVisibility(status.isEmpty()?View.GONE:View.VISIBLE);root.postDelayed(this,200);}});
 root.post(()->{if(!root.isAttachedToWindow())return;draw();ViewGroup hidden=(ViewGroup)a.field("chatBox");if(hidden!=null)hidden.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener(){public void onChildViewAdded(View p,View v){root.post(()->{if(root.isAttachedToWindow())draw();});}public void onChildViewRemoved(View p,View v){}});});return root;}

}
