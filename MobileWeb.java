package sk.jakub.cerber3d;
import java.util.*;
import java.util.concurrent.*;
import java.net.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import sk.jakub.cerberus.Search;

final class MobileWeb {
 static final String MODE="mobileWeb403", AI="mobileFree403";
 static boolean defaultMobile(boolean tavily,String endpoint){
  return !tavily&&endpoint.isEmpty();
 }
 static final String BBC="https://feeds.bbci.co.uk/news/";
 static final String[] FEEDS={BBC+"world/rss.xml",BBC+"world/us_and_canada/rss.xml",BBC+"technology/rss.xml",BBC+"business/rss.xml",BBC+"science_and_environment/rss.xml"};
 static final Map<String,String> cache=new HashMap<>();
 static final Map<String,Long> times=new HashMap<>();
 static String feed(String url)throws Exception{
  synchronized(cache){Long t=times.get(url);if(t!=null&&System.nanoTime()-t<300000000000L)return cache.get(url);}
  HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
  try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(4000);c.setReadTimeout(5000);
   c.setRequestProperty("User-Agent","Cerberus/4.0.3 (Android RSS reader)");
   if(c.getResponseCode()!=200)throw new IOException();
   String xml=WebIndex.read(c.getInputStream(),900000);
   synchronized(cache){cache.put(url,xml);times.put(url,System.nanoTime());}return xml;
  }finally{c.disconnect();}
 }
 static String tag(Element e,String key){
  Node n=e.getElementsByTagName(key).item(0);return n==null?"":PageReader.text(n.getTextContent());
 }
 static class Hit{
  String title,url,body;long time;
  Hit(String t,String u,String b,long stamp){title=t;url=u;body=b;time=stamp;}
 }
 static List<Hit> parse(String xml)throws Exception{
  String lower=xml.toLowerCase(Locale.ROOT);
  if(lower.contains("<!doctype")||lower.contains("<!entity"))throw new IOException();
  DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();f.setExpandEntityReferences(false);
  NodeList items=f.newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes("UTF-8"))).getElementsByTagName("item");
  List<Hit> out=new ArrayList<>();
  for(int i=0;i<Math.min(150,items.getLength());i++){
   Element e=(Element)items.item(i);
   try{long time=ZonedDateTime.parse(tag(e,"pubDate"),DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli();
    out.add(new Hit(tag(e,"title"),tag(e,"link"),tag(e,"description"),time));
   }catch(Exception ignored){}
  }return out;
 }
 static String subject(String q){
  return Research.strip(Topic.norm(q)).replaceAll("\\b(aktualne|aktualnych|dnesne|ake|su|teraz|vo|svete|precitaj|najdi|najdolezitejsie|najcerstvejsie|najnvosie|najnovsie|novinky|spravy|sprav|hladaj|vyhladaj|na internete|internete|webe|sveta|svet|zo|daj|mi|prosim|ohlade|ohladne|hlavne|dalsie|viac|aktuality|latest|news|world|dnes|vcera|vcerajsie|informacie|zisti|ukaz|povedz|o|a)\\b"," ").replaceAll("\\s+"," ").trim();
 }
 static Tavily.Result select(List<Hit> hits,String focus,boolean news,long now){
  Tavily.Result r=new Tavily.Result();r.status=200;
  hits.removeIf(Objects::isNull);hits.sort((x,y)->Long.compare(y.time,x.time));Set<String> seen=new HashSet<>();
  for(Hit h:hits){
   if(h==null||h.url==null||h.title==null||h.body==null||h.title.trim().isEmpty())continue;
   if(news&&(h.time>now+300000||now-h.time>7L*86400000))continue;
   String url=Tavily.publicUrl(h.url.split("[#?]")[0]);
   String title=Team.cap(Tavily.safe(h.title),165),body=Team.cap(Tavily.safe(h.body),900);
   if(url.isEmpty()||r.links.containsKey(url)||!Research.relevant(focus,title+" "+body)||!seen.add(Topic.norm(title)))continue;
   r.links.put(url,title);r.facts+="["+r.links.size()+"] "+title+" · "+URI.create(url).getHost()+(h.time>0?" · "+Instant.ofEpochMilli(h.time):"")+"\n"+body+"\n";
   if(r.links.size()==5)break;
  }
  if(r.links.isEmpty())r.error="V mobilných zdrojoch som nenašiel zhodu. Podrž Web a otvor Google alebo vlož adresu článku.";
  return r;
 }
 static Tavily.Result search(String q,String date,boolean sk){
  boolean news=SearchData.normalizeQuery(q).matches("(?s).*\\b(spravy|novink\\w*|aktualit\\w*|najnovs\\w*|news|latest|dnes|vcera|stalo)\\b.*")||!date.isEmpty();
  String focus=subject(Research.ISO.matcher(q).replaceAll(" "));List<Hit> hits=new ArrayList<>();
  ExecutorService pool=Executors.newFixedThreadPool(3);
  try{
   List<Callable<List<Hit>>> jobs=new ArrayList<>();
   if(news){for(String url:FEEDS)jobs.add(()->parse(feed(url)));}
   else jobs.add(()->{
    List<Hit> found=new ArrayList<>();
    for(Search.Hit hit:Search.search(q,sk))found.add(new Hit(hit.title,hit.url,hit.snippet,0));return found;});
   int success=0;
   for(Future<List<Hit>> f:pool.invokeAll(jobs,12,TimeUnit.SECONDS))try{List<Hit> result=f.get();if(!result.isEmpty())success++;hits.addAll(result);}catch(Exception ignored){}
   if(date.isEmpty()&&Topic.norm(q).matches(".*\\b(vcera|dnes)\\b.*")){LocalDate target=LocalDate.now().minusDays(Topic.norm(q).contains("vcera")?1:0);hits.removeIf(h->!Instant.ofEpochMilli(h.time).atZone(ZoneId.systemDefault()).toLocalDate().equals(target));}
   if(!date.isEmpty())hits.removeIf(h->!Instant.ofEpochMilli(h.time).atZone(ZoneId.systemDefault()).toLocalDate().toString().equals(date));
   Tavily.Result r=select(hits,news?focus:"",news,System.currentTimeMillis());
   if(success==0)r.error="Mobilné zdroje nevrátili použiteľné dáta. Podrž Web a skús Google.";
   return r;
  }catch(Exception e){Tavily.Result r=new Tavily.Result();r.error="Mobilné vyhľadávanie sa prerušilo.";return r;}
  finally{pool.shutdownNow();}
 }
}
