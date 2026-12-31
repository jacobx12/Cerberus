package sk.jakub.cerber3d;
import com.google.gson.*;
import java.util.*;
import java.io.*;
import java.net.*;
import java.util.regex.*;
import sk.jakub.cerberus.Api.Msg;
class Tavily {
 static final String BASE="https://api.tavily.com/";
 static final Pattern LINK=Pattern.compile("https://[^\\s<>\"]+",Pattern.CASE_INSENSITIVE);
 static final Pattern KEYS=Pattern.compile("(?i)(tvly-|nvapi-|sk-|AIza)[a-zA-Z0-9_-]{10,}");
 static String publicUrl(String q){
 Matcher m=LINK.matcher(q);if(!m.find())return "";
 String link=m.group().replaceFirst("[.,;!?)]+$","");
 if(!SearchData.url(link))return "";
 URI u=URI.create(link);String h=u.getHost().toLowerCase(Locale.ROOT);
 if(!h.contains(".")||h.matches("[0-9.]+")||h.endsWith(".local")||h.endsWith(".internal")||u.getPort()!=-1||KEYS.matcher(link).find()||link.toLowerCase(Locale.ROOT).matches(".*[?&](key|api_key|token|access_token|signature|sig|x-amz-signature)=.*"))return "";
 return link;
 }
 static boolean extract(String q){return LINK.matcher(q.trim()).matches()||LINK.matcher(q).find()&&Knowledge.norm(q).matches("(?s).*(precitaj|citaj|zhrn|analyzuj|o com je|prestuduj|read |summarize|summarise|vytiahni|otvor |preloz|preskumaj).*");}
 static boolean needs(String q,boolean explicit){
 String t=Knowledge.norm(q);
 return SearchData.wants(q,explicit||extract(q)||t.matches("(?s).*(najdi (mi |na )?|pozri na webe|vygoogli|over na internete|search for |vyhladat|na internete|na webe|spravy zo|zisti mi aktual|tavily ).*"));
 }
 static String safe(String s){return KEYS.matcher(s).replaceAll("[redacted]").replaceAll("[\\r\\n\\t]+"," ").trim();}
 static String query(String q,List<Msg> history,boolean follow){
 String clean=safe(q).replaceAll("(?iu)\\bnaj(?:nvosie|novosi|nvos|nvosi|nvosie|novsie)\\b","najnovšie").replaceFirst("(?iu)^(?:hľadaj|hladaj|vyhľadaj|vyhladaj|tavily|search)\\s+","");
 if(follow&&clean.length()<120&&history!=null){
 for(int i=history.size()-1;i>=0&&i>=history.size()-9;i--){Msg prev=history.get(i);
 if(!"user".equals(prev.role)||prev.text==null||q.equals(prev.text)||Team.follow(prev.text)||LINK.matcher(prev.text).find()||KEYS.matcher(prev.text).find())continue;
 if(SearchData.wants(prev.text,false)||needs(prev.text,false)){clean=Team.cap(safe(prev.text),190)+" "+clean;break;}
 }}
 return Team.cap(clean,390);
 }
 static String payload(String query,boolean page){
 JsonObject request=new JsonObject();request.addProperty("include_published_date",true);
 if(page){request.addProperty("urls",query);request.addProperty("extract_depth","basic");request.addProperty("format","text");}
 else{String t=Knowledge.norm(query);boolean news=t.matches("(?s).*(novink|spravy|news|latest news|breaking news|aktualit|najnovs).*");
 request.addProperty("topic",news?"news":"general");request.addProperty("query",query);request.addProperty("search_depth","basic");request.addProperty("max_results",5);
 if(news&&!t.matches(".*(19|20)[0-9]{2}.*"))request.addProperty("time_range",t.contains("dnes")?"day":"week");}
 return request.toString();
 }
 static class Result{
 int status;String error="",facts="";LinkedHashMap<String,String> links=new LinkedHashMap<>();
 boolean ok(){return status==200&&error.isEmpty()&&!links.isEmpty();}
 boolean fallback(){return status==429||status==432||status==433||status==434||status==402||status>=500;}
 }
 static Result parse(int status,String raw,boolean page){return parse(status,raw,page,"");}
 static Result parse(int status,String raw,boolean page,String focus){return parse(status,raw,page,focus,"");}
 static Result parse(int status,String raw,boolean page,String focus,String event){
 Result r=new Result();r.status=status;
 if(status!=200){r.error="Tavily ("+status+") · "+(status==401||status==403?"skontroluj API kľúč a prístup.":status==429?"priveľa požiadaviek.":status==432||status==433||status==402?"skontroluj dostupný kredit a limit.":status==434?"požiadavka bola zamietnutá.":status==400||status==422?"neplatný dopyt alebo adresa.":"služba neodpovedala úspešne.");return r;}
 try{
 JsonObject root=JsonParser.parseString(raw).getAsJsonObject();
 for(JsonElement el:SearchData.arr(root,"results")){
 if(!el.isJsonObject())continue;JsonObject hit=el.getAsJsonObject();
 String link=SearchData.string(hit,"url");if(!SearchData.url(link)||r.links.containsKey(link)||KEYS.matcher(link).find())continue;
 String txt=safe(SearchData.string(hit,page?"raw_content":"content"));if(txt.isEmpty())continue;
 String title=Team.cap(safe(SearchData.string(hit,"title")),110);if(title.isEmpty())title=URI.create(link).getHost();
 String date=Team.cap(safe(SearchData.string(hit,"published_date")),50);
 if(!Research.relevant(focus,title+" "+txt,event))continue;
 r.links.put(link,title);r.facts+="[" +r.links.size()+"] "+title+" ("+URI.create(link).getHost()+") "+date+"\n"+Team.cap(txt,page?12000:1700)+"\n";
 if(r.links.size()>=5)break;
 }
 if(r.links.isEmpty())r.error=page?"Tavily nedokázalo prečítať túto stránku.":"Tavily nenašlo použiteľné zdroje.";
 }catch(Exception e){r.error="Nepodarilo sa prečítať odpoveď Tavily.";}
 return r;
 }
 static Result request(String key,String query,boolean page){return request(key,query,page,"");}
 static Result request(String key,String query,boolean page,String focus){
 Result err=new Result();if(key==null||key.isEmpty()){err.error="Nastav kľúč Tavily v AI a kľúče.";return err;}
 if(query.isEmpty()||(page&&!query.equals(publicUrl(query)))){err.error="Zadaj verejnú HTTPS adresu bez prihlasovacích údajov.";return err;}
 HttpURLConnection c=null;
 try{
 c=(HttpURLConnection)new URL(BASE+(page?"extract":"search")).openConnection();
 c.setConnectTimeout(12000);c.setReadTimeout(35000);c.setInstanceFollowRedirects(false);c.setUseCaches(false);
 c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Authorization","Bearer "+key);
 try(OutputStream out=c.getOutputStream()){out.write(payload(query,page).getBytes("UTF-8"));}
 int status=c.getResponseCode();if(status!=200)return parse(status,"",page);
 StringBuilder b=new StringBuilder();try(Reader rd=new InputStreamReader(c.getInputStream(),"UTF-8")){
 char[] buf=new char[4096];int n;while((n=rd.read(buf))!=-1){if(b.length()+n>3000000){err.error="Výsledok je príliš veľký.";return err;}b.append(buf,0,n);}}
 Matcher stamp=Research.ISO.matcher(query);return parse(status,b.toString(),page,focus,!focus.isEmpty()&&stamp.find()?stamp.group():"");
 }catch(SocketTimeoutException e){err.error="Tavily neodpovedalo včas.";}catch(Exception e){err.error="Spojenie s Tavily zlyhalo.";}finally{if(c!=null)c.disconnect();}
 return err;
 }
}
