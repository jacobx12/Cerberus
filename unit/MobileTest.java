package sk.jakub.cerber3d;
import java.util.*;
import java.time.*;
class MobileTest{
 static int n;
 static void ok(boolean b){if(!b)throw new AssertionError("Mobile "+(n+1));n++;}
 public static void main(String[] args)throws Exception{
 long now=Instant.parse("2026-12-31T12:00:00Z").toEpochMilli();
 String item="<item><title>US and Cuba</title><link>https://www.bbc.com/news/example?src=x</link><description><![CDATA[<b>United States</b> test]]></description><pubDate>Thu, 31 Dec 2026 10:00:00 GMT</pubDate></item>";
 List<MobileWeb.Hit> hits=MobileWeb.parse("<rss><channel>"+item+item+item.replace("US and Cuba","Other").replace("example","other").replace("United States","Unrelated")+"</channel></rss>");
 ok(hits.size()==3);ok(hits.get(0).body.equals("United States test"));
 ok(MobileWeb.subject("najnovšie správy").isEmpty());
 String focus=MobileWeb.subject("najnovšie správy USA a Kuba");ok(focus.equals("usa kuba"));
 Tavily.Result r=MobileWeb.select(hits,focus,true,now);ok(r.ok());ok(r.links.size()==1);ok(!r.facts.contains("Other"));
 ok(!MobileWeb.select(hits,focus,true,now+9L*86400000).ok());
 ok(!MobileWeb.select(hits,focus,true,now-86400000).ok());
 ok(MobileWeb.parse("<rss>"+item.replace("Thu","???")+"</rss>").isEmpty());
 try{MobileWeb.parse("<!DOCTYPE x><rss/>");throw new AssertionError();}catch(java.io.IOException e){n++;}
 ok(!MobileWeb.select(hits,"Mars",true,now).ok());
 ok(MobileWeb.subject("Aké sú aktuálne správy zo sveta?").isEmpty());
 ok(MobileWeb.subject("Prečítaj mi dnešné správy o Kube").equals("kube"));
 ok(Tavily.extract("https://example.org/article"));
 ok(Tavily.extract("Čítaj https://example.org/article"));
 ok(!Tavily.needs("Čítaj https://example.org/article bez internetu",true));
 ok(MobileWeb.defaultMobile(false,""));
 ok(!MobileWeb.defaultMobile(true,""));
 ok(!MobileWeb.defaultMobile(false,"https://example.org"));
 ok(WebIndex.parse("  <html>captcha</html>","","").error.contains("namiesto JSON"));
 System.out.println("Mobile "+n+" OK");
 }}
