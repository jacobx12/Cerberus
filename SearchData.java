package sk.jakub.cerber3d;
import com.google.gson.*;
import java.util.*;
import java.net.URI;
import java.util.regex.*;
class SearchData {
 String topic="",evidence="";
 String engine="Google Search",text="",suggest="",model="",error="";
 int queries;
 final List<String> steps=new ArrayList<>();
 final LinkedHashMap<String,String> links=new LinkedHashMap<>();
 static String string(JsonObject o,String key){JsonElement v=o.get(key);return v!=null&&v.isJsonPrimitive()?v.getAsString():"";}
 static JsonObject obj(JsonObject o,String k){return o.has(k)&&o.get(k).isJsonObject()?o.getAsJsonObject(k):new JsonObject();}
 static JsonArray arr(JsonObject o,String k){return o.has(k)&&o.get(k).isJsonArray()?o.getAsJsonArray(k):new JsonArray();}
 static boolean url(String s){try{URI u=URI.create(s);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getUserInfo()==null;}catch(Exception e){return false;}}
 static String plain(String s){return s.replace("**","").replace("__","").replaceAll("(?m)^#{1,6} +","").trim();}
 static String normalizeQuery(String question){return Knowledge.norm(question).trim().replaceAll("\\bnaj(?:n?v?o?v?si|novosi|nvos|nvosie|nvosi|nvosie|novsie)\\w*\\b","najnovsie").replaceAll("\\bsprav(?:il|y|i|a)\\b","spravy");}
 static boolean wants(String question,boolean explicit){
 String t=normalizeQuery(question);
 if(t.matches("(?s).*(bez internetu|bez webu|nehladaj|nevyhladavaj|nepouzivaj (web|internet)|do not search|offline only).*"))return false;
 if(explicit||t.matches("(?s)^(hladaj|vyhladaj|search|najdi na webe|najdi na internete|over na webe)\\b.*"))return true;
 if(t.matches("(?s)^(napis|vytvor|preloz|uprav|naprogramuj)\\b.*")&&!t.contains("vyhladaj"))return false;
 return Pattern.compile("\\b(najnovs\\w*|aktualn\\w*|dnes\\w*|vcera|teraz vo svete|novink\\w*|spravy|pocasie|kurz (eur|usd)|latest|today|breaking news|prave teraz|online spravy|hladaj|vyhladaj)\\b").matcher(t).find();
 }
 static String failure(int code,String raw){
 String t=raw.toUpperCase(Locale.ROOT);
 if(t.contains("API_KEY_INVALID")||code==401)return "Google odmietol API kľúč ("+code+").";
 if(code==403)return "Google zamietol prístup (403). Skontroluj oprávnenia kľúča.";
 if(code==404)return "Google nenašiel model (404). Načítaj dostupné modely.";
 if(code==429)return "Google hlási prekročený limit (429).";
 if(code==400)return "Google odmietol požiadavku (400). Over model a podporu Google Search.";
 return "Google Search zlyhal (HTTP "+code+").";
 }
 static SearchData parse(String raw){
 SearchData out=new SearchData();JsonObject root=JsonParser.parseString(raw).getAsJsonObject();
 out.model=string(root,"modelVersion");
 JsonArray cs=arr(root,"candidates");
 if(cs.size()==0){out.error="Google nevrátil odpoveď.";return out;}
 JsonObject c=cs.get(0).getAsJsonObject(),meta=obj(c,"groundingMetadata");
 out.queries=arr(meta,"webSearchQueries").size();
 out.suggest=string(obj(meta,"searchEntryPoint"),"renderedContent");
 StringBuilder b=new StringBuilder();for(JsonElement item:arr(obj(c,"content"),"parts")){
 if(!item.isJsonObject())continue;JsonObject part=item.getAsJsonObject();if(!"true".equals(string(part,"thought")))b.append(string(part,"text"));}
 out.text=plain(b.toString());
 for(JsonElement el:arr(meta,"groundingChunks")){
 if(!el.isJsonObject())continue;JsonObject web=obj(el.getAsJsonObject(),"web");String link=string(web,"uri"),title=string(web,"title");
 if(url(link))out.links.put(link,title.isEmpty()?URI.create(link).getHost():title);}
 if(out.text.isEmpty())out.error="Google nevrátil text odpovede.";
 else if(out.links.isEmpty())out.error=out.queries>0?"Google spustil hľadanie, ale nevrátil odkazy.":"Google odpovedal bez potvrdeného vyhľadávania.";
 else if("MAX_TOKENS".equals(string(c,"finishReason")))out.error="Google vrátil neúplnú odpoveď.";
 return out;
 }
 boolean ok(){return error.isEmpty()&&!links.isEmpty()&&!text.isEmpty();}
}
