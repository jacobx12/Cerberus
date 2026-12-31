package sk.jakub.cerber3d;
import java.util.*;
import sk.jakub.cerberus.Api.Msg;
class TopicTest {
 static int n;
 static void check(boolean b){if(!b)throw new AssertionError(++n);n++;}
 public static void main(String[] args){
 String root="najnovšie novinky vohľadne od Trumpa v USA a",first="Čítaj viac toho o tom",second="hľadať na internete pokračovanie toho čo sme sa bavili";
 List<Msg> h=new ArrayList<>();h.add(new Msg("user",root));h.add(new Msg("assistant","Správy o USA [1]"));h.add(new Msg("user",first));
 SearchData d=new SearchData();d.text=h.get(1).text;d.topic=root;d.links.put("https://example.org/a","článok A");d.links.put("https://example.org/b","článok B");
 Topic t=Topic.resolve(first,h,d);check(t.follow&&t.prior);check(t.query.equals(root));check(t.notes.contains("článok B"));check(Tavily.needs(first,t.prior&&t.follow));
 h.add(new Msg("assistant","Nemám prístup k internetu"));h.add(new Msg("user",second));
 t=Topic.resolve(second,h,null);check(t.follow&&t.prior);check(t.query.equals(root));check(!Team.context(h,second).contains("Nemám prístup"));
 for(String q:new String[]{"Pokračuj","Čo ešte?","A prečo?","čítaj ďalej","Povedz mi viac","Viac o tom","a čo včera?"}){
 t=Topic.resolve(q,h,d);check(t.follow&&t.prior);check(q.contains("včera")?t.query.contains("Trumpa")&&t.query.contains("USA")&&t.query.contains(java.time.LocalDate.now().minusDays(1).toString()):t.query.contains(root));}
 check(Topic.resolve("Prečítaj zdroj 2",h,d).url.equals("https://example.org/b"));
 check(!Topic.resolve("Prečítaj zdroj 7",h,d).error.isEmpty());
 check(Topic.resolve("Čítaj viac o Kube",h,d).query.contains("Kube"));
 check(!Topic.resolve("Aké počasie je dnes v Nitre?",h,d).prior);
 check(!Topic.resolve(first,new ArrayList<>(),d).prior);
 check(!Topic.resolve(second,new ArrayList<>(),null).error.isEmpty());
 check(!Tavily.needs("Pokračuj bez webu",true));
 h.add(new Msg("user","Napíš mi báseň"));h.add(new Msg("assistant","Báseň"));check(!Topic.resolve(first,h,d).prior);
 check(!Topic.resolve("Zhrň https://example.org",h,d).follow);
 h=h.subList(0,2);
 h.get(1).text+="  ";
 check(Topic.resolve("Prečítaj mi prvý článok",h,d).url.equals("https://example.org/a"));
 check(Topic.resolve("Otvor druhý zdroj",h,d).url.equals("https://example.org/b"));
 check(Topic.resolve("Čo ešte o tom vieš?",h,d).query.equals(root));
 check(!Topic.resolve("Prečítaj článok",h,d).error.isEmpty());
 d.links.remove("https://example.org/b");
 check(Topic.resolve("Prečítaj ten článok",h,d).url.equals("https://example.org/a"));
 System.out.println("Topic "+n+" OK");
 }}
