package sk.jakub.cerber3d;
import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
import sk.jakub.cerberus.*;
import sk.jakub.cerberus.Core.Provider;

class Models {
 final MainActivity a;final Panel ui;final SharedPreferences p;
 final List<Provider> all=Core.providers();
 Models(Panel u){ui=u;a=u.a;p=u.p;}
 int d(int n){return a.d(n);}
 String model(Provider q){String s=p.getString("model_"+q.id,"").trim();return s.isEmpty()?q.defaultModel:s;}
 String url(Provider q){String s=p.getString("url_"+q.id,"").trim();return s.isEmpty()?q.baseUrl:s;}
 TextView button(String s,Runnable click){
 TextView v=a.label(s,14);v.setBackground(ui.box(Panel.mix(ui.card,ui.accent,.23f),14));v.setPadding(d(9),d(8),d(9),d(8));v.setMinHeight(d(46));v.setOnClickListener(x->click.run());return v;}
 void add(LinearLayout l,View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(d(6),d(4),d(6),d(4));l.addView(v,lp);}
 void pair(LinearLayout parent,View x,View y){LinearLayout l=a.line(false);l.addView(x,new LinearLayout.LayoutParams(0,-2,1));l.addView(new View(a),d(6),1);l.addView(y,new LinearLayout.LayoutParams(0,-2,1));add(parent,l);}
 void toggle(LinearLayout body,String name,String key){
 Switch s=new Switch(a);s.setText(name);s.setTextColor(-1);s.setTextSize(15);s.setMinHeight(d(52));s.setPadding(d(12),0,d(12),0);s.setChecked(p.getBoolean(key,true));s.setOnCheckedChangeListener((v,on)->p.edit().putBoolean(key,on).apply());add(body,s);}
 void choose(String role,TextView target){
 String[] names=new String[all.size()];for(int i=0;i<names.length;i++)names[i]=all.get(i).name;
 new AlertDialog.Builder(a).setTitle("Poskytovateľ").setItems(names,(dlg,i)->pick(all.get(i),role,target,null)).show();}
 LinearLayout dual(){
 LinearLayout b=a.line(true);b.setBackground(ui.box(ui.card,20));b.setPadding(d(6),d(6),d(6),d(10));toggle(b,"Spolupráca modelov","dualMode");
 ui.row(b,9,"Internet",WebEngine.summary(p),()->ui.open(9));
 for(String role:new String[]{"search","task"}){
 boolean search=role.equals("search");String title=search?"Vyhľadávací model bez Tavily":"Úlohy";
 Provider q=Core.byId(p.getString(role+"Provider",search?"google":"openrouter"));TextView t=button("",()->{});
 t.setText(title+"   ›\n"+(q==null?"Vyber poskytovateľa":q.name+" · "+p.getString(role+"Model",search?"gemini-3.5-flash-lite":"nvidia/nemotron-3.5-super-vl:free")));
 t.setOnClickListener(v->choose(role,t));add(b,t);}
 Online.test(this,b);
 add(b,ui.text("Pri zapnutom Tavily má prednosť model Úlohy. Voliteľné roly dostanú otázku, výsledok, poznámky a pri nadviazaní do 8 správ z aktívneho chatu. Každá rola môže čerpať kredit. Rovnakého poskytovateľa môžeš vybrať viackrát.",13,false));
 Switch allText=new Switch(a);allText.setText("Použiť roly aj v bežnom chate · zdieľa sa poznámka a do 8 správ");allText.setTextColor(-1);allText.setTextSize(14);allText.setChecked(p.getBoolean("teamAll371",false));allText.setOnCheckedChangeListener((v,on)->p.edit().putBoolean("teamAll371",on).apply());add(b,allText);
 for(int i=0;i<Team.roles.length;i++){String key=Team.roles[i],label=Team.names[i];
 Switch sw=new Switch(a);sw.setText(label);sw.setMinHeight(d(42));sw.setTextColor(-1);sw.setChecked(p.getBoolean(key+"Active",false));
 sw.setOnCheckedChangeListener((v,on)->p.edit().putBoolean(key+"Active",on).apply());add(b,sw);
 Provider chosen=Core.byId(p.getString(key+"Provider",""));TextView selection=button(chosen==null?"Vybrať model":chosen.name+" · "+p.getString(key+"Model",""),()->{});
 selection.setOnClickListener(v->choose(key,selection));add(b,selection);}
 return b;}
 void form(LinearLayout card,Provider q){
 ArrayList<EditText> fields=new ArrayList<>();LinearLayout actions=null;
 for(int i=0;i<card.getChildCount();i++){View v=card.getChildAt(i);if(v instanceof EditText)fields.add((EditText)v);
 if(v instanceof LinearLayout&&((LinearLayout)v).getChildAt(0) instanceof Button)actions=(LinearLayout)v;}
 if(fields.size()!=3)return;
 if(actions!=null){actions.setOrientation(1);for(int i=0;i<actions.getChildCount();i++){View b=actions.getChildAt(i);if(b instanceof Button&&"Test".contentEquals(((Button)b).getText()))((Button)b).setText("Uložiť a overiť API");b.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));}}
 int first=card.indexOfChild(fields.get(0));
 if(first==2){View guide=card.getChildAt(1);card.removeView(guide);card.addView(guide);}
 int j=0;for(EditText ed:fields){String s=new String[]{"API kľúč"+(q.keyOptional?" · voliteľný":""),"Model","Adresa API"}[j++];TextView label=ui.text(s,13,true);label.setPadding(0,d(10),0,d(3));card.addView(label,card.indexOfChild(ed));ed.setMinHeight(d(46));ed.setTextColor(-1);ed.setHintTextColor(0xffc7babe);ed.setBackground(ui.box(ui.bg,12));ed.setPadding(d(10),d(8),d(10),d(8));}
 EditText key=fields.get(0);key.setInputType(129);key.setSaveEnabled(false);key.setImportantForAutofill(8);key.setHint(Api.hasSecret(a,q.id)?"Uložený · vlož nový na výmenu":"Vlož API kľúč");
 EditText ed=fields.get(1);card.addView(button("Vybrať model zo zoznamu",()->pick(q,"form",null,ed)),card.indexOfChild(ed)+1);
 }
 void api(LinearLayout l){
 if(l.getChildCount()!=all.size()+4)return;
 l.removeViewAt(2);l.addView(dual(),2);
 for(int j=0;j<all.size();j++)if(l.getChildAt(j+4) instanceof LinearLayout)form((LinearLayout)l.getChildAt(j+4),all.get(j));
 }
 EditText edit(String hint){EditText e=new EditText(a);e.setHint(hint);e.setTextColor(-1);e.setHintTextColor(0xffbaaaaa);e.setSingleLine();e.setTextSize(15);e.setPadding(d(12),d(10),d(12),d(10));e.setBackground(ui.box(ui.bg,14));e.setMinHeight(d(46));return e;}
 void watch(EditText e,Runnable cb){e.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int i,int b,int c){}public void onTextChanged(CharSequence s,int i,int b,int c){}public void afterTextChanged(Editable s){cb.run();}});}
 LinkedHashSet<String> options(Provider q){
 LinkedHashSet<String> out=new LinkedHashSet<>();out.add(model(q));String[] presets=Core.presetModels(q.id);if(presets!=null)Collections.addAll(out,presets);
 out.addAll(a.catalog.getOrDefault(q.id,Collections.emptyList()));out.remove(null);out.remove("");return out;}
 void checkPair(LinearLayout box){
 TextView report=ui.text("Krátky test odpovede oboch služieb bez histórie chatu.",13,false);
 TextView start=button("Overiť Google a OpenRouter",()->{});
 add(box,start);add(box,report);
 start.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Overiť obe služby?")
 .setMessage("Google · gemini-3.5-flash-lite\nOpenRouter · openrouter/free\n\nDva krátke testy s uloženými kľúčmi. Google môže na platenom účte čerpať kredit. Testuje sa chat bez vyhľadávania.")
 .setNegativeButton("Zrušiť",null).setPositiveButton("Overiť",(d,n)->{
 start.setEnabled(false);report.setText("Overujem pripojenia…");
 new Thread(()->{
 StringBuilder summary=new StringBuilder();Map<String,Boolean> marks=new HashMap<>();
 for(String id:new String[]{"google","openrouter"}){
 Provider q=Core.byId(id);String m=id.equals("google")?"gemini-3.5-flash-lite":"openrouter/free";
 String state="Chýba uložený kľúč";
 try{
 String key=Api.loadSecret(a,id);
 if(key!=null&&!key.trim().isEmpty()){
 Api.Result r=Api.call(q,key,m,url(q),"Reply with OK.",Collections.singletonList(new Api.Msg("user","OK?")),null);
 boolean ok=r.ok()&&m.equals(r.model);
 state=ok?"🟢 Odpovedá":r.ok()?"Odpovedal iný model":Flow.reason(r.error);
 marks.put(tag(q,m),ok);
 }
 }catch(Exception e){state="Test sa nepodaril.";}
 summary.append(id.equals("google")?"Google":"OpenRouter").append(" · ").append(state).append("\n");
 }
 a.runOnUiThread(()->{if(a.isDestroyed())return;a.tests.putAll(marks);start.setEnabled(true);report.setText(summary.toString().trim());});
 }).start();
 }).show());
 }
 void page(LinearLayout body){
 LinearLayout first=ui.group(body);
 ui.row(first,4,"Predvolený model",ui.model(),()->choose("sel",null));
 ui.row(first,-1,"Automatický výber",p.getString("selProvider","").isEmpty()?"Aktívny":"Použiť režim Auto",()->{p.edit().remove("selProvider").remove("selModel").apply();a.tab(7);});
 toggle(first,"Záloha cez Auto","selFallback");
 checkPair(first);
 EditText query=edit("Hľadať službu alebo model");add(body,query);
 LinearLayout list=a.line(true);body.addView(list,-1,-2);
 Runnable refresh=()->{list.removeAllViews();String term=query.getText().toString().toLowerCase(Locale.ROOT).trim();
 for(Provider q:all){boolean byName=q.name.toLowerCase(Locale.ROOT).contains(term);
 if(!byName&&!options(q).toString().toLowerCase(Locale.ROOT).contains(term))continue;
 LinearLayout g=ui.group(list);
 ui.row(g,-1,q.name,model(q)+"\n"+(Api.hasSecret(a,q.id)?"Kľúč uložený":q.keyOptional?"Kľúč je voliteľný":"Chýba kľúč"),()->pick(q,"provider",null,null));
 add(g,button("API kľúč a pripojenie",()->keyDialog(q)));}
 };watch(query,refresh);refresh.run();
 }
 void keyDialog(Provider q){
 try{java.lang.reflect.Method m=a.base.getDeclaredMethod("providerCard",Provider.class);m.setAccessible(true);LinearLayout card=(LinearLayout)m.invoke(a,q);ui.style(card);form(card,q);ScrollView s=new ScrollView(a);s.addView(card);
 new AlertDialog.Builder(a).setView(s).setPositiveButton("Zavrieť",null).setOnDismissListener(x->{a.tests.clear();a.tab(7);}).show();
 }catch(Exception e){a.tab(5);}}
 void pick(Provider q,String role,TextView target,EditText form){
 boolean isRole=target!=null;
 Dialog dlg=new Dialog(a,android.R.style.Theme_Material_NoActionBar);LinearLayout root=a.line(true);root.setGravity(48);root.setPadding(d(14),d(10),d(14),d(10));root.setBackgroundColor(ui.bg);
 add(root,button("←   "+q.name,dlg::dismiss));
 EditText selected=edit("Vlastný názov modelu");selected.setText(form!=null?form.getText().toString():!role.equals("provider")&&q.id.equals(p.getString(role+"Provider",""))?p.getString(role+"Model",model(q)):model(q));
 TextView msg=ui.text("Sivé označenie znamená, že model ešte nebol testovaný.",13,false);msg.setMaxLines(4);
 EditText filter=edit(q.id.equals("openrouter")?"Filter · napíš free pre bezplatné":"Filtrovať modely");ListView list=new ListView(a);list.setDividerHeight(1);
 ArrayList<String> ids=new ArrayList<>();LinkedHashSet<String> opts=options(q);
 boolean[] only={false};
 Runnable populate=()->{ids.clear();ArrayList<String> labels=new ArrayList<>();String term=filter.getText().toString().toLowerCase(Locale.ROOT).trim();
 for(String id:opts)if((!only[0]||Boolean.TRUE.equals(a.tests.get(tag(q,id))))&&(q.id.equals("openrouter")&&term.equals("free")?ModelBatch.free(id):id.toLowerCase(Locale.ROOT).contains(term))){ids.add(id);labels.add(mark(q,id)+"   "+id);}
 list.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_list_item_1,labels){public View getView(int pos,View old,ViewGroup parent){TextView v=ui.text(getItem(pos),15,false);v.setTextColor(-1);v.setPadding(d(8),d(12),d(6),d(12));v.setMinHeight(d(50));return v;}});};
 list.setOnItemClickListener((v,w,i,j)->{selected.setText(ids.get(i));selected.setSelection(selected.length());});
 watch(filter,populate);populate.run();
 watch(selected,()->msg.setText(mark(q,selected.getText().toString().trim())+"  Overenie používa uložený kľúč a adresu API."));
 TextView load=button("Načítať zo služby",()->{}),test=button("Otestovať",()->{});

 TextView batch=button("Hromadný test",()->{}),working=button("Len funkčné",()->{});
 working.setOnClickListener(v->{only[0]=!only[0];working.setText(only[0]?"Zobraziť všetky":"Len funkčné");populate.run();
 if(ids.isEmpty())msg.setText("Vo filtri nie sú overené modely.");else msg.setText("Zobrazené modely: "+ids.size());});
 class Runner {
 ModelBatch run;boolean busy,closed;
 void lock(boolean on){
 load.setEnabled(!on);test.setEnabled(!on);filter.setEnabled(!on);selected.setEnabled(!on);working.setEnabled(!on);list.setEnabled(!on);
 batch.setText(on?"Zastaviť":"Hromadný test");batch.setEnabled(true);
 }
 void cancel(){
 if(run==null)return;
 run.stop="Zastavené";batch.setEnabled(false);
 if(busy)msg.setText("Dokončujem aktuálny test…");else finish();
 }
 void finish(){
 if(closed||run==null)return;
 msg.setText((run.stop.isEmpty()?"Hotovo":run.stop)+" · "+run.progress()+"\nVýber modelu zostal nezmenený.");
 run=null;lock(false);populate.run();
 }
 void step(ModelBatch job){
 if(closed||!dlg.isShowing()||job!=run||a.isFinishing()||a.isDestroyed())return;
 if(!job.more()){finish();return;}
 String id=job.next(),u=url(q);busy=true;msg.setText(job.progress()+"\nTestujem "+id);
 new Thread(()->{
 boolean passed=false;String err="";
 try{
 Api.Result r=Api.call(q,Api.loadSecret(a,q.id),id,u,"Reply with OK.",Collections.singletonList(new Api.Msg("user","OK?")),null);
 passed=r.ok()&&id.equals(r.model);err=r.ok()?"":r.error;
 }catch(Exception ignored){}
 final boolean good=passed;final String error=err;
 a.runOnUiThread(()->{
 busy=false;if(closed||!dlg.isShowing()||job!=run)return;
 job.record(good,error);a.tests.put(tag(q,id),good);populate.run();
 if(!job.more()){finish();return;}
 msg.setText(job.progress()+"\n"+id+" · "+(good?"OK":Flow.reason(error)));
 batch.postDelayed(()->step(job),1100);
 });
 }).start();
 }
 void chooseBatch(){
 if(run!=null){cancel();return;}
 if(!q.keyOptional&&!Api.hasSecret(a,q.id)){msg.setText("Najprv ulož API kľúč pre "+q.name+".");return;}
 List<String> labels=new ArrayList<>();List<List<String>> groups=new ArrayList<>();
 if(q.id.equals("openrouter")){
 labels.add("Len bezplatné v zozname");groups.add(ModelBatch.select(opts,true,Collections.emptySet()));}
 labels.add("Aktuálne zobrazené");groups.add(new ArrayList<>(ids));
 Set<String> seen=new HashSet<>();for(String id:opts)if(a.tests.containsKey(tag(q,id)))seen.add(id);
 labels.add("Zatiaľ netestované v zozname");groups.add(ModelBatch.select(opts,false,seen));
 labels.add("Všetky v zozname");groups.add(new ArrayList<>(opts));
 for(int i=0;i<groups.size();i++)labels.set(i,labels.get(i)+" ("+groups.get(i).size()+")");
 new AlertDialog.Builder(a).setTitle("Hromadný test · "+q.name).setItems(labels.toArray(new String[0]),(dialog,i)->{
 List<String> chosen=groups.get(i);
 if(chosen.isEmpty()){msg.setText("Prázdny výber. Skús Načítať zo služby alebo zmeň filter.");return;}
 new AlertDialog.Builder(a).setTitle(labels.get(i)).setMessage("Počet plánovaných testov: "+chosen.size()+". Každému modelu pošlem krátku otázku OK? bez histórie chatu. Testy môžu čerpať kredit alebo denný limit. Zatvorením zoznamu zastavíš ďalšie volania.").setNegativeButton("Zrušiť",null).setPositiveButton("Spustiť",(x,n)->{
 if(closed||run!=null||!dlg.isShowing())return;
 run=new ModelBatch(chosen);lock(true);step(run);
 }).show();
 }).show();
 }
 }
 Runner runner=new Runner();batch.setOnClickListener(v->runner.chooseBatch());dlg.setOnDismissListener(x->runner.closed=true);
 Runnable fetch=()->{load.setEnabled(false);batch.setEnabled(false);test.setEnabled(false);msg.setText("Načítavam dostupné modely…");String u=url(q);
 new Thread(()->{List<String> names=new ArrayList<>();try{List<String> r=Api.fetchModels(q,Api.loadSecret(a,q.id),u);if(r!=null)for(String n:r)if(n!=null&&!n.trim().isEmpty())names.add(n.trim());}catch(Exception ignored){}
 a.runOnUiThread(()->{if(!dlg.isShowing())return;load.setEnabled(true);batch.setEnabled(true);test.setEnabled(true);only[0]=false;working.setText("Len funkčné");populate.run();
 if(names.isEmpty()){msg.setText("Služba nevrátila zoznam. Skontroluj uložený kľúč a adresu. Zostávajú predvoľby.");return;}
 a.catalog.put(q.id,names);opts.clear();opts.addAll(names);populate.run();msg.setText("Zo služby načítaných "+opts.size()+" modelov. Dostupnosť skontroluj testom.");});}).start();};
 load.setOnClickListener(v->fetch.run());
 test.setOnClickListener(v->{String m=selected.getText().toString().trim();if(m.isEmpty()){selected.setError("Vyber model");return;}
 if(!q.keyOptional&&!Api.hasSecret(a,q.id)){msg.setText("Najprv ulož API kľúč pre "+q.name+".");return;}
 String u=url(q);batch.setEnabled(false);load.setEnabled(false);test.setEnabled(false);msg.setText("Testujem "+m+"…");
 new Thread(()->{String result;boolean ok=false;try{
 Api.Result r=Api.call(q,Api.loadSecret(a,q.id),m,u,"Reply with OK.",Collections.singletonList(new Api.Msg("user","OK?")),null);
 ok=r.ok()&&m.equals(r.model);result=ok?"Overené · "+m:r.ok()?"Odpovedal iný model · "+r.model:Flow.reason(r.error);
 }catch(Exception e){result="Test zlyhal. Skontroluj pripojenie.";}
 final boolean passed=ok;final String text=result;
 a.runOnUiThread(()->{if(!dlg.isShowing())return;test.setEnabled(true);batch.setEnabled(true);load.setEnabled(true);a.tests.put(tag(q,m),passed);populate.run();
 String proposal="";if(!passed){for(String id:opts)if(Boolean.TRUE.equals(a.tests.get(tag(q,id)))){proposal=" Skús overený model "+id;break;}if(proposal.isEmpty())for(String id:opts)if(!id.equals(m)&&!Boolean.FALSE.equals(a.tests.get(tag(q,id)))){proposal=" Na otestovanie navrhujem "+id+" (neoverený).";break;}if(proposal.isEmpty())proposal=" Načítaj zoznam zo služby a otestuj iný model.";}
 msg.setText(m+" · "+text+proposal);});}).start();});
 add(root,selected);pair(root,load,test);pair(root,batch,working);add(root,msg);add(root,filter);root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
 if(q.paid)add(root,ui.text("Platená služba · test aj používanie môžu čerpať kredit.",12,false));
 if(role.equals("provider"))pair(root,button("Pre "+q.name,()->save(dlg,q,role,selected,target,form)),button("Pre Cerberus",()->save(dlg,q,"sel",selected,target,form)));
 else add(root,button(isRole?"Uložiť pre túto úlohu":form!=null?"Vložiť do formulára":"Nastaviť pre Cerberus",()->save(dlg,q,role,selected,target,form)));
 dlg.setContentView(root);dlg.getWindow().setSoftInputMode(16|3);dlg.show();
 }
 String tag(Provider q,String id){return q.id+"\n"+url(q)+"\n"+id;}
 String mark(Provider q,String id){Boolean b=a.tests.get(tag(q,id));return b==null?"⚪":b?"🟢":"🔴";}
 void save(Dialog dlg,Provider q,String role,EditText input,TextView target,EditText form){
 String m=input.getText().toString().trim();if(m.isEmpty()){input.setError("Vyber model");return;}
 if(form!=null){form.setText(m);dlg.dismiss();return;}
 SharedPreferences.Editor ed=p.edit();if(role.equals("provider"))ed.putString("model_"+q.id,m);
 else ed.putString(role+"Provider",q.id).putString(role+"Model",m);
 ed.apply();dlg.dismiss();Toast.makeText(a,"Uložené · "+q.name+" · "+m,0).show();if(target!=null)target.setText((role.equals("search")?"Vyhľadávací model bez Tavily   ›\n":role.equals("task")?"Úlohy   ›\n":"")+q.name+" · "+m);else a.tab(7);
 }
}
