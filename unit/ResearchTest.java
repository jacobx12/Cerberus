package sk.jakub.cerber3d;
import java.time.*;
import java.util.*;
import sk.jakub.cerberus.Api.Msg;
class ResearchTest {
 static int n;
 static void check(boolean b,String why){if(!b)throw new AssertionError((n+1)+" "+why);n++;}
 static LocalDate now=LocalDate.of(2026,12,31);
 static String root="Daj mi najnovšie správy vlastne USA Trumpa",q="Nájdi Čo sa stalo 29";
 static List<Msg> hist=Arrays.asList(new Msg("user",root),new Msg("assistant","Správy o Kube"));
 static Topic get(String q){return Topic.resolve(q,hist,null,now);}
 public static void main(String[] args){
 Topic t=get(q);check(t.useTavily(q,false),t.query);check(t.query.contains("USA")&&t.query.contains("Trump")&&t.date.equals("2026-12-29"),t.query);
 check(!Tavily.payload(t.query,false).contains("time_range"),"date override");
 String wrong="{results:[{url:'https://example.org/a',title:'Čo sa stalo 29. augusta 1944',content:'SNP'}, {url:'https://example.org/b',title:'NBA',content:'29 rokov'}]}";
 check(!Tavily.parse(200,wrong,false,t.focus).ok(),"reject unrelated");
 String fix="ja myslim 29.12 2026 usa a trump a cuba";
 t=Topic.resolve(fix,Arrays.asList(new Msg("user",q),new Msg("assistant","SNP 1944")),null,now);
 check(t.useTavily(fix,false),"correction");check(t.query.contains("cuba")&&t.query.contains("trump")&&t.date.equals("2026-12-29")&&!t.query.contains("1944"),t.query);
 check(Research.relevant(t.focus,"Trump and Cuba"),"subject");
 check(!Research.relevant(t.focus,"Slovensko 1944"),"irrelevant");
 for(String x:new String[]{"a 29.","Čo sa stalo 29. decembra 2026?","29.12.2026","29/12/2026","29.12 2026","2026-12-29","čo sa stalo 29 ho"})check(get(x).date.equals("2026-12-29"),x+" "+get(x).query);
 check(!Topic.resolve(q,new ArrayList<>(),null,now).error.isEmpty(),"needs clarification");
 check(!get("čo sa stalo 31.2.2026").error.isEmpty(),"calendar");
 check(!get("bez webu čo sa stalo 29").useTavily("bez webu čo sa stalo 29",false),"opt out");
 check(!get("Napíš báseň 29.12.2026").useTavily("Napíš báseň 29.12.2026",false),"creative");
 check(get("pokračuje ďalej").query.equals(root),"continue");
 check(get("včera").date.equals("2026-12-30"),"yesterday");
 check(!get("vypočítaj 29 + 1").force,"math");
 check(!get("Nová téma počasie dnes").prior,"switch");
 check(!Research.relevant("USA Trump","USA Trump 2016","2026-12-29"),"wrong year");
 check(Research.relevant("USA Trump","USA Trump 2026","2026-12-29"),"valid year");
 System.out.println("Research "+n+" OK");
 }}
