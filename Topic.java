package sk.jakub.cerber3d;
import java.util.*;
import java.util.regex.*;
import sk.jakub.cerberus.Api.Msg;
class Topic {
 static String norm(String s){return Knowledge.norm(s).replaceAll("[\\s,.!?…:;]+"," ").trim()
 .replaceFirst("^(?:prosim |chcem |mozes |mohol by si |skus )+","")
 .replaceFirst("^precitat\\b","precitaj").replaceFirst("^citat\\b","citaj")
 .replaceFirst("^pokracovat\\b","pokracuj").replaceFirst("^hladat\\b","hladaj")
 .replaceFirst("^vyhladat\\b","vyhladaj");}
 static int source(String q){
 String command=norm(q).replaceFirst("^(?:precitaj|citaj|otvor|zhrn|rozober|over|ukaz)(?: mi)? ","");
 String[] ordinals={"prvy","druhy","treti","stvrty","piaty"};
 for(int i=0;i<ordinals.length;i++)
  if(command.matches(ordinals[i]+" (?:clanok|zdroj|odkaz)"))return i+1;
 Matcher m=Pattern.compile("^(?:(?:precitaj|citaj|otvor|zhrn|rozober|over|ukaz)(?: mi)? )?(?:zdroj|clanok|odkaz) *(?:cislo *)?\\[?([0-9]{1,3})\\]?(?: |$)").matcher(norm(q));
 return m.find()?Integer.parseInt(m.group(1)):-1;
 }
 static boolean genericSearch(String q){return norm(q).matches("(?:najdi|hladaj|vyhladaj|over|pozri)(?: mi| to)? (?:na internete|na webe|online)(?: to)?");}
 static boolean more(String q){
 String s=norm(q);
 return s.matches("(?:precitaj|citaj|otvor|zhrn)(?: mi)? (?:ten )?clanok|povedz mi o tom viac|co este o tom vies|viac podrobnosti")||genericSearch(q)||s.matches("^(?:pokrac|rozvin|dopln|rozsir|vysvetl)\\w*(?: (?:dalej|viac|to|v tom|podrobnejsie|v teme|v citani))*$")||source(q)>=0||s.matches("(?s)(?:(?:precitaj|citaj|pozri|povedz|zisti|rozvin|rozober|vyhladaj|najdi|hladaj)(?: mi)? (?:viac|dalej|podrobnosti|o tom)|viac o tom|dalsie podrobnosti|dalsie informacie o tom|dalej|pokracuj|pokracovanie|co este|co dalej|podrobnejsie|rozvin to|tell me more|read more|continue)(?: .*|$)")||
 s.matches(".*(?:toho co sme sa bavili|o com sme (sa )?(bavili|hovorili)|pokracovanie (toho|tejto temy)|o tej istej teme|o tom viac|k tomu viac|predchadzajucej temy).*");
 }
 static boolean follow(String q){
 String s=norm(q);
 if(s.matches("^(napis|vytvor|preloz|naprogramuj|uprav|vypocitaj|pripomen|nastav|uloz) .*")||Tavily.LINK.matcher(q).find()||s.matches("^(?:nova tema|ina tema|zmenme temu|a teraz (?:nieco ine|ina tema)).*"))return false;
 return Research.hasDate(q)||Research.correction(q)||more(q)||s.matches("(?:a |to |kedy |kto |preco |viac |upresni|over to|what about|and |yesterday|vcera).*")||s.matches("preco|ako to|kedy|a preco|co tym myslis");
 }
 String root="",query="",url="",error="",notes="";
 boolean prior,follow,force;String focus="",date="";
 boolean useTavily(String q,boolean always){return Tavily.needs(q,always||force||(prior&&follow)||source(q)>=0);}
 static Topic resolve(String q,List<Msg> history,SearchData last){
 return resolve(q,history,last,java.time.LocalDate.now());
 }
 static Topic resolve(String q,List<Msg> history,SearchData last,java.time.LocalDate today){
 Topic t=base(q,history,last);
 Research.apply(t,q,today);
 return t;
 }
 static Topic base(String q,List<Msg> history,SearchData last){
 Topic t=new Topic();t.follow=follow(q);t.query=Tavily.query(q,null,false);
 if(!t.follow)return t;
 int i=history.size()-1;
 if(i>=0&&"user".equals(history.get(i).role)&&q.equals(history.get(i).text))i--;
 SearchData hit=null;
 for(int n=0;i>=0&&n<24;i--,n++){
 Msg msg=history.get(i);String s=msg.text;
 if(s==null||s.trim().isEmpty())continue;
 if("assistant".equals(msg.role)&&last!=null&&last.ok()&&s.trim().equals(last.text.trim())){hit=last;break;}
 if(!"user".equals(msg.role))continue;
 if(Tavily.KEYS.matcher(s).find()||!SearchData.wants(s,true))break;
 if(more(s)||follow(s)&&!Tavily.needs(s,false))continue;
 if((Tavily.needs(s,false)||genericSearch(q))&&!Tavily.LINK.matcher(s).find()&&s.trim().length()>8)t.root=Tavily.query(s,null,false);
 break;
 }
 if(hit!=null){
 if(norm(q).matches("(?:precitaj|citaj|otvor|zhrn)(?: mi)? (?:ten )?clanok")){
  if(hit.links.size()==1)t.url=Tavily.publicUrl(hit.links.keySet().iterator().next());
  if(t.url.isEmpty()){t.force=true;t.error="Ktorý článok? Povedz číslo zdroja alebo pošli HTTPS odkaz.";}
 }
 t.root=hit.topic;t.notes="Previous web answer, for reference only: "+Team.cap(Tavily.safe(hit.text),1800);
 int k=0;
 for(Map.Entry<String,String> link:hit.links.entrySet()){
 t.notes+="\n["+(++k)+"] "+Team.cap(Tavily.safe(link.getValue()),140);
 if(source(q)==k)t.url=Tavily.publicUrl(link.getKey());
 }
 }
 t.prior=hit!=null||!t.root.isEmpty();
 if(source(q)>=0&&t.url.isEmpty())t.error="Tento zdroj v poslednej odpovedi nevidím. Pošli mi jeho verejnú HTTPS adresu.";
 if(!t.root.isEmpty()){
 String detail=more(q)?"":t.query;
 Matcher extra=Pattern.compile("(?iu)\\b(?:viac o|podrobnosti o|viac k) (.+)").matcher(q);
 if(extra.find()&&!norm(extra.group(1)).matches("(?:tom|tomto|tom co sme.*|tom .*)"))detail=extra.group(1);
 t.query=Team.cap(t.root+(detail.isEmpty()?"":" "+Tavily.safe(detail)),390);
 }else if(hit!=null&&t.url.isEmpty()&&hit.links.size()==1)t.url=Tavily.publicUrl(hit.links.keySet().iterator().next());
 else if(more(q)&&t.url.isEmpty()&&t.error.isEmpty()&&Tavily.needs(q,false)){t.force=true;t.error="K akej téme sa mám vrátiť? Stačí názov alebo odkaz.";}
 return t;
 }
}
