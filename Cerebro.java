package sk.jakub.cerber3d;
import android.widget.*;
import android.view.*;
import android.webkit.*;
import android.content.*;
import java.util.*;
import sk.jakub.cerberus.Api;
import sk.jakub.cerberus.Core;
class Cerebro {
 final MainActivity a;final Panel u;final Models tools;final SharedPreferences p;
 EditText name,desc,plan;TextView status;LinearLayout form;
 Cerebro(Panel ui){u=ui;a=u.a;p=u.p;tools=new Models(ui);}
 Knowledge guide,forced;
 TextView selector;EditText preference;boolean loading;
 String brand(){return name.getText().toString().trim();}
 String note(){return preference.getText().toString().trim();}
 String input(){return "Projekt: "+brand()+"\nTyp: "+a.field("studioType")+"\nZadanie klienta: "+desc.getText()+"\nProfil: "+guide.title+"\nPreferencia: "+note();}
 void detect(){
 Knowledge g=forced==null?Knowledge.find(desc.getText()+" "+brand()+" "+a.field("studioType")):forced;
 if(g!=guide){guide=g;loading=true;preference.setText(p.getString("art."+guide.title,""));loading=false;}
 selector.setText((forced==null?"Auto · ":"")+guide.title+"   ▾");
 }
 void choose(){
 String[] names=new String[Knowledge.guides.length+1];names[0]="Automaticky";
 for(int i=1;i<names.length;i++)names[i]=Knowledge.guides[i-1].title;
 new android.app.AlertDialog.Builder(a).setTitle("Odvetvie").setItems(names,(x,n)->{forced=n==0?null:Knowledge.guides[n-1];detect();}).show();
 }
 void draft(){
 if(brand().isEmpty()){name.setError("Doplň názov firmy");return;}
 Runnable create=()->{plan.setText(guide.local(brand(),note()));report("Miestny návrh podľa profilu. Doplň údaje firmy a skontroluj plán.");};
 if(plan.length()==0)create.run();else new android.app.AlertDialog.Builder(a).setMessage("Nahradiť rozpísaný plán návrhom podľa profilu?").setPositiveButton("Nahradiť",(x,n)->create.run()).setNegativeButton("Zrušiť",null).show();
 }
 void inspect(){
 String html=(String)a.field("studioHtml");
 if(html==null||html.trim().isEmpty()){report("Najskôr vytvor web.");return;}
 List<String> problems=Knowledge.audit(html,brand(),plan.getText().toString());
 String test=guide.check;
 WebView w=(WebView)a.field("studioPreview");
 w.evaluateJavascript("(function(){var d=document.documentElement;return [d.clientWidth,d.scrollWidth,Array.from(document.images).filter(function(i){return !i.naturalWidth}).length,document.querySelectorAll('h1').length]})()",value->{
 String metrics="Náhľad zatiaľ nie je pripravený.";
 try{org.json.JSONArray v=new org.json.JSONArray(value);int width=v.getInt(0);if(width>0)metrics="Šírka náhľadu "+width+" px · presah "+Math.max(0,v.getInt(1)-width)+" px\nObrázky bez načítaného obsahu: "+v.getInt(2)+" · nadpisy H1: "+v.getInt(3);}catch(Exception ignored){}
 if(!status.isAttachedToWindow())return;
 new android.app.AlertDialog.Builder(a).setTitle("Kontrola návrhu").setMessage(metrics+"\n\n"+(problems.isEmpty()?"V kontrolovaných pravidlách HTML sa nenašla chyba.":String.join("\n",problems))+"\n\nRučná skúška\n"+test).setPositiveButton("Zavrieť",null).show();});
 }
  void mount(LinearLayout body){
 if(!(body.getChildAt(3) instanceof LinearLayout))return;
 form=(LinearLayout)body.getChildAt(3);
 if(!(form.getChildAt(0) instanceof EditText)||!(form.getChildAt(1) instanceof EditText))return;
 name=(EditText)form.getChildAt(0);desc=(EditText)form.getChildAt(1);
 if(body.getChildAt(1) instanceof TextView)((TextView)body.getChildAt(1)).setText("CEREBRO   /   ART DIRECTOR\nOd zadania k návrhu. Plán môžeš pred tvorbou upraviť. Fotky doplníš podľa zoznamu v pláne.");
 Button old=(Button)form.getChildAt(2);old.setText("Pôvodný postup · rýchly návrh / šablóna");
 LinearLayout box=a.line(true);box.setPadding(0,a.d(10),0,a.d(10));form.addView(box,2,new LinearLayout.LayoutParams(-1,-2));
 tools.add(box,u.text("Model · "+u.model()+"\nMiestny plán je bez API. Kroky s AI môžu čerpať kredit.",13,false));
 selector=tools.button("",this::choose);tools.add(box,selector);
 preference=tools.edit("Napr. teplé farby, veľké fotografie");detect();
 tools.add(box,u.text("Štýl pre toto odvetvie · uloží sa v mobile a použije sa v zadaní pre AI. Vymazaním poľa ho zrušíš.",12,false));tools.add(box,preference);
 tools.watch(preference,()->{if(!loading)p.edit().putString("art."+guide.title,note()).apply();});
 tools.pair(box,tools.button("Miestny plán",this::draft),tools.button("Plán s AI",()->run(0)));
 plan=tools.edit("Tu sa zobrazí plán. Môžeš napísať aj vlastný.");plan.setSingleLine(false);plan.setMinLines(3);plan.setMaxLines(14);plan.setText(p.getString("cerebroPlan",""));plan.setOnTouchListener((v,e)->{if(v.canScrollVertically(1)||v.canScrollVertically(-1))v.getParent().requestDisallowInterceptTouchEvent(true);return false;});tools.add(box,plan);
 tools.watch(plan,()->p.edit().putString("cerebroPlan",plan.getText().toString()).apply());
 tools.watch(name,()->{save();detect();});tools.watch(desc,()->{save();detect();});
 tools.add(box,tools.button("Vytvoriť web s AI",()->run(1)));
 tools.add(box,tools.button("Opraviť HTML s AI",()->run(2)));
 tools.add(box,tools.button("Skontrolovať náhľad",this::inspect));
 status=u.text(a.progress,13,false);tools.add(box,status);
 WebView w=(WebView)a.field("studioPreview");
 if(w!=null){w.getSettings().setAllowFileAccess(false);w.getSettings().setAllowContentAccess(false);w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return true;}});}
 }
 void save(){p.edit().putString("studioName",name.getText().toString()).putString("studioDesc",desc.getText().toString()).apply();}
 void report(String s){a.progress=s;status.setText(s);if(!status.isAttachedToWindow()&&!a.isDestroyed())Toast.makeText(a,s,1).show();}
 Core.Provider provider()throws Exception{
 String id=p.getString("selProvider","");if(!id.isEmpty())return Core.byId(id);
 List<String> enabled=(List<String>)u.call("enabledProviderIds");
 for(Core.Provider q:Core.providers())if(enabled.contains(q.id)&&!q.paid&&(q.keyOptional||Api.hasSecret(a,q.id)))return q;return null;
 }
 void run(int mode){
 if(a.creating){report("Spracúvam predchádzajúci krok.");return;}
 if(name.getText().toString().trim().isEmpty()){name.setError("Doplň názov");return;}
 if(mode!=0&&plan.getText().toString().trim().isEmpty()){plan.setError("Najprv vytvor plán");return;}
 String client=brand(),system=guide.system(mode,note()),brief=input(),approved=plan.getText().toString(),previous=(String)a.field("studioHtml");
 if(mode==2&&(previous==null||previous.isEmpty()||!brief.equals(a.lastBrief))){report("Najprv vytvor web pre toto zadanie.");return;}
 if(mode==2&&Knowledge.audit(previous,client,approved).isEmpty()){report("Základná kontrola nenašla chyby. Skontroluj náhľad a funkcie ručne.");return;}
 Core.Provider q;try{q=provider();}catch(Exception e){q=null;}
 if(q==null||(!q.keyOptional&&!Api.hasSecret(a,q.id))){report("V AI modeloch zvoľ dostupný model a nastav kľúč. Pôvodný postup podporuje aj šablónu.");return;}
 final Core.Provider selected=q;
 String model=q.id.equals(p.getString("selProvider",""))?p.getString("selModel",tools.model(q)):tools.model(q),url=tools.url(q);
 String request=brief+(mode==0?"":"\nSchválený plán:\n"+approved)+(mode==2?"\nOprav iba tieto chyby: "+Knowledge.audit(previous,client,approved)+"\n"+previous:"");
 save();a.creating=true;report((mode==0?"Plánujem":mode==1?"Tvorím web":"Opravujem")+" · "+q.name+" / "+model);
 new Thread(()->{
 try{
 Api.Result result=Api.call(selected,Api.loadSecret(a,selected.id),model,url,system,Collections.singletonList(new Api.Msg("user",request)),null);
 if(!result.ok())throw new IllegalArgumentException(Flow.reason(result.error));
 String content=mode==0?result.text.trim():Blueprint.html(result.text);
 List<String> issues=mode==0?Collections.emptyList():Knowledge.audit(content,client,approved);
 a.runOnUiThread(()->{
 a.creating=false;
 if(a.isDestroyed()||!status.isAttachedToWindow()||!brief.equals(input())||!approved.equals(plan.getText().toString())||!Objects.equals(previous,a.field("studioHtml"))){report("Zadanie alebo obrazovka sa zmenili. Starší výsledok som nepoužil.");return;}
 if(mode==0){plan.setText(content);report("Plán uložený · skontroluj fakty a uprav smer.");return;}
 if(mode==2&&!Knowledge.better(Knowledge.audit(previous,client,approved),issues)){report("Oprava pridala chybu alebo neznížila počet chýb. Zachovávam predošlú verziu.");return;}
 a.lastBrief=brief;a.field("studioHtml",content);
 WebView preview=(WebView)a.field("studioPreview");preview.getSettings().setBlockNetworkLoads(true);preview.loadDataWithBaseURL(null,content,"text/html","UTF-8",null);
 ((TextView)a.field("studioCode")).setText(content);
 ((TextView)a.field("studioStatus")).setText("Návrh · "+selected.name+" / "+model);
 report((issues.isEmpty()?"Základná kontrola HTML prešla.":"Kontrola · "+String.join(" · ",issues))+" Fotografie, vzhľad a funkčnosť treba preveriť.");
 });
 }catch(Exception e){a.runOnUiThread(()->{a.creating=false;report(e instanceof IllegalArgumentException&&e.getMessage()!=null&&e.getMessage().length()<100?e.getMessage():"Tvorba zlyhala. Skontroluj model a pripojenie.");});}
 }).start();
 }
}
