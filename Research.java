package sk.jakub.cerber3d;
import java.time.*;
import java.util.*;
import java.util.regex.*;
class Research {
 static final Pattern ISO=Pattern.compile("\\b(\\d{4})-(\\d\\d)-(\\d\\d)\\b");
 static final Pattern DATE=Pattern.compile("\\b(\\d{1,2})\\s*[./]\\s*(\\d{1,2})(?:[./ ]+([12]\\d{3}))?(?!\\d)");
 static final Pattern DAY=Pattern.compile("^(?:(?:najdi|zisti|vyhladaj|pozri|mi|co|sa|stalo|udialo|dialo|bolo|a|dna|v|zo|spravy|za|este|ako|to|s|tym|myslim|ja|myslel|som|nie|na|den|tak) +)*(\\d{1,2})(?: ho)?$");
 static final String[] MONTH={"januar","februar","marec","april","maj","jun","jul","august","september","oktober","november","december"};
 static final Pattern WORD=Pattern.compile("\\b(\\d{1,2})\\.? +(januar|februar|marec|marc|april|maj|jun|jul|august|septemb|oktob|novemb|decemb)\\w*(?: +([12]\\d{3}))?\\b");
 static final Pattern REL=Pattern.compile("\\b(predvcerom|vcera|dnes)\\b");
 static boolean correction(String q){return Topic.norm(q).matches("^(?:ja )?(?:myslim|myslel som|mam na mysli|opravujem|nie myslel som|mal som na mysli)\\b.*");}
 static boolean hasDate(String q){String s=Knowledge.norm(q);return DATE.matcher(s).find()||ISO.matcher(s).find()||WORD.matcher(s).find()||DAY.matcher(Topic.norm(q)).matches();}
 static String strip(String s){
 return s.replaceAll("(?iu)\\b(?:najnovšie|najnovsie|novinky|najnovších|správy|spravy|news|latest|daj|mi|vlastne|nájdi|najdi|ja|myslím|myslim|myslel|som|č[oó]|co|sa|stalo|udialo|dnes|včera|vcera|predvčerom|a|o|za|z|na|v|dňa|zo|the|of|from|what|happened|aktuálne|aktuálneho|informácie)\\b"," ").replaceAll("[?.,!]+"," ").replaceAll("\\s+"," ").trim();
 }
 static LocalDate anchor(String root,LocalDate now){
 Matcher a=ISO.matcher(root);if(a.find())try{return LocalDate.parse(a.group());}catch(Exception ignore){}
 return now;
 }
 static void apply(Topic t,String q,LocalDate now){
 if(Topic.source(q)>=0||Tavily.LINK.matcher(q).find()||!SearchData.wants(q,true)||Tavily.KEYS.matcher(q).find())return;
 String s=Knowledge.norm(q);Matcher iso=ISO.matcher(s),date=DATE.matcher(s),word=WORD.matcher(s),day=DAY.matcher(Topic.norm(q)),rel=REL.matcher(s);
 boolean correct=correction(q),news=Tavily.needs(q,false)||s.matches("(?s).*\\b(stalo|udialo|spravy|udalosti|news)\\b.*");
 if(!news&&!t.prior&&!correct)return;
 if(s.matches("^(napis|vytvor|preloz|naprogramuj|uprav) .*"))return;
 String root=t.root;LocalDate base=anchor(root,now),when=null;
 String rest=q;
 try{
 if(iso.find()){when=LocalDate.parse(iso.group());rest=iso.replaceFirst("");}
 else if(date.find()||word.find()){
 boolean numeric=date.reset().find();Matcher m=numeric?date:word;
 int month=0;if(numeric)month=Integer.parseInt(m.group(2));
 else for(int i=0;i<12;i++)if(MONTH[i].startsWith(m.group(2).substring(0,3)))month=i+1;
 when=LocalDate.of(m.group(3)==null?base.getYear():Integer.parseInt(m.group(3)),month,Integer.parseInt(m.group(1)));
 rest=s.substring(0,m.start())+" "+s.substring(m.end());
 }else if(day.matches()){
 if(!news&&!t.prior)return;
 if(root.isEmpty()||(!ISO.matcher(root).find()&&!Knowledge.norm(root).matches(".*(najnov|novink|aktual|dnes|vcera|latest|news|spravy).*"))){
 t.force=true;t.error="Myslíš "+day.group(1)+". deň ktorého mesiaca a roka? Doplň aj tému.";return;}
 when=base.withDayOfMonth(Integer.parseInt(day.group(1)));rest="";
 if(when.isAfter(now)&&!ISO.matcher(root).find()){t.force=true;t.error="Ktorý mesiac a rok máš na mysli?";return;}
 }else if(t.prior&&rel.find()){when=now.minusDays(rel.group().equals("dnes")?0:rel.group().equals("vcera")?1:2);rest="";}
 else if(correct&&t.prior){t.force=true;t.query=Team.cap(t.root+" "+Tavily.safe(q),390);return;}
 else if(t.prior&&ISO.matcher(root).find()){
 t.date=base.toString();t.focus=strip(ISO.matcher(root).replaceAll(""));return;
 }else return;
 }catch(DateTimeException e){t.force=true;t.error="Tento dátum v kalendári neexistuje. Ktorý deň si myslel?";return;}
 t.force=true;t.url="";t.error="";
 String subject=strip(rest);
 if(subject.length()<3)subject=strip(ISO.matcher(root).replaceAll(""));
 if(subject.length()<3){t.error="Čo mám overiť pre "+when+"? Doplň tému alebo miesto.";return;}
 t.date=when.toString();t.focus=Team.cap(subject,220);
 t.query=t.focus+" news "+t.date;t.root=t.query;
 if(correct){t.notes="";t.follow=false;}
 }
 static boolean relevant(String focus,String text,String date){
 if(!relevant(focus,text))return false;
 if(date.isEmpty())return true;
 Matcher year=Pattern.compile("\\b(?:19|20)[0-9]{2}\\b").matcher(text);
 boolean any=false;
 while(year.find()){any=true;if(date.startsWith(year.group()))return true;}
 return !any;
 }
 static boolean relevant(String focus,String text){
 if(focus.isEmpty())return true;
 String body=" "+Knowledge.norm(text).replaceAll("[^a-z0-9]+"," ")+" ";
 int matches=0;Set<String> keys=new HashSet<>();
 for(String w:Knowledge.norm(focus).split("[^a-z0-9]+")){
 if(w.length()<3||w.matches("\\d+|ako|bolo|pre|kto|kde|ten|tom|este|den|the|and"))continue;
 String k=w.substring(0,Math.min(5,w.length()));
 if(!keys.add(k))continue;
 if(body.contains(" "+k)||(k.equals("usa")&&body.matches(".* (united states|u s |ameri|spojene staty).*"))||(k.matches("[ck]ub.*")&&body.matches(".* [ck]ub.*")))matches++;
 }
 return matches>=Math.min(2,keys.size());
 }
}
