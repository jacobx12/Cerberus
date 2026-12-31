package sk.jakub.cerber3d;
import com.google.gson.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

class WebIndex {
 static final String ENDPOINT="searxEndpoint402";
 static String endpoint(String s){
  try{URI u=URI.create(s.trim());if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null||u.getQuery()!=null||u.getFragment()!=null)return "";
   return u.toString().replaceAll("/+$","");}catch(Exception e){return "";}
 }
 static String searchUrl(String base,String q)throws Exception{return endpoint(base)+"/search?format=json&q="+URLEncoder.encode(q,"UTF-8");}
 static Tavily.Result parse(String raw,String focus,String date){
  Tavily.Result r=new Tavily.Result();r.status=200;
  if(raw.trim().startsWith("<")){
   r.error="Server vrátil stránku namiesto JSON. Skús mobilný web.";return r;
  }
  try{for(JsonElement item:SearchData.arr(JsonParser.parseString(raw).getAsJsonObject(),"results")){
   if(!item.isJsonObject())continue;JsonObject h=item.getAsJsonObject();
   String url=Tavily.publicUrl(SearchData.string(h,"url")),title=Tavily.safe(SearchData.string(h,"title")),chunk=Tavily.safe(SearchData.string(h,"content"));
   if(url.isEmpty()||chunk.isEmpty()||r.links.containsKey(url)||!Research.relevant(focus,title+" "+chunk,date))continue;
   if(title.isEmpty())title=URI.create(url).getHost();
   r.links.put(url,Team.cap(title,130));r.facts+="["+r.links.size()+"] "+Team.cap(title,130)+" · "+Team.cap(SearchData.string(h,"publishedDate"),60)+"\n"+Team.cap(chunk,1700)+"\n";
   if(r.links.size()==5)break;
  }}catch(Exception e){r.error="Neplatná JSON odpoveď vyhľadávača.";}
  if(r.links.isEmpty()&&r.error.isEmpty())r.error="SearXNG nenašlo relevantné zdroje.";
  return r;
 }
 static String read(InputStream input,int max)throws IOException{
  try(InputStream in=input;ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(out.size()+n>max)throw new IOException("limit");out.write(buf,0,n);}return new String(out.toByteArray(),StandardCharsets.UTF_8);
  }
 }
 static Tavily.Result search(String base,String q,String focus,String date){
  Tavily.Result r=new Tavily.Result();HttpURLConnection c=null;
  try{if(endpoint(base).isEmpty())throw new IOException("endpoint");c=(HttpURLConnection)new URL(searchUrl(base,q)).openConnection();
   c.setConnectTimeout(8000);c.setReadTimeout(12000);c.setInstanceFollowRedirects(false);c.setRequestProperty("Accept","application/json");
   int status=c.getResponseCode();if(status!=200){r.status=status;r.error="SearXNG HTTP "+status+" · over adresu a povolený JSON formát.";return r;}
   return parse(read(c.getInputStream(),1500000),focus,date);
  }catch(Exception e){r.error="SearXNG nedostupné alebo neplatná adresa.";return r;}finally{if(c!=null)c.disconnect();}
 }
}
