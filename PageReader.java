package sk.jakub.cerber3d;
import java.net.*;
import java.util.*;
import java.util.regex.*;

class PageReader {
 static boolean publicAddress(InetAddress addr){
  if(addr.isAnyLocalAddress()||addr.isLoopbackAddress()||addr.isLinkLocalAddress()||addr.isSiteLocalAddress()||addr.isMulticastAddress())return false;
  byte[] ip=addr.getAddress();
  if(ip.length==4){int a=ip[0]&255,b=ip[1]&255;return a!=0&&a<224&&a!=127&&a!=10&&!(a==100&&b>=64&&b<=127)&&!(a==169&&b==254)&&!(a==172&&b>=16&&b<=31)&&!(a==192&&(b==168||b==0))&&!(a==198&&(b==18||b==19));}
  return ip.length==16&&(ip[0]&0xe0)==0x20; // globally routed IPv6 only
 }
 static String text(String html){
  return html.replaceAll("(?is)<!--.*?-->"," ").replaceAll("(?is)<(script|style|noscript|svg|nav|footer|header|form|iframe|aside)\\b[^>]*>.*?</\\1\\s*>"," ")
   .replaceAll("(?is)<[^>]{0,2048}>"," ").replace("&nbsp;"," ").replace("&amp;","&").replace("&quot;","\"").replace("&#39;","'").replace("&lt;","<").replace("&gt;",">").replaceAll("\\s+"," ").trim();
 }
 static Tavily.Result read(String q){
  Tavily.Result r=new Tavily.Result();HttpURLConnection c=null;
  String url=Tavily.publicUrl(q);
  try{
   if(url.isEmpty())throw new IllegalArgumentException();URI u=URI.create(url);
   if(u.getPort()!=-1&&u.getPort()!=443)throw new IllegalArgumentException();
   InetAddress[] addresses=InetAddress.getAllByName(u.getHost());for(InetAddress address:addresses)if(!publicAddress(address))throw new IllegalArgumentException();
   c=(HttpURLConnection)u.toURL().openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(10000);c.setUseCaches(false);
   c.setRequestProperty("Accept","text/html,text/plain");c.setRequestProperty("User-Agent","CerberusPageReader/4.0.3");
   r.status=c.getResponseCode();
   if(r.status!=200){r.error="Stránka sa nedá priamo načítať (HTTP "+r.status+"). Presmerovanie môžeš otvoriť v prehliadači.";return r;}
   String type=c.getContentType();if(type==null||!(type.toLowerCase(Locale.ROOT).startsWith("text/html")||type.toLowerCase(Locale.ROOT).startsWith("text/plain"))){r.error="Priame čítanie podporuje iba verejné HTML a textové stránky.";return r;}
   String body=WebIndex.read(c.getInputStream(),1000000);
   Matcher m=Pattern.compile("(?is)<title[^>]*>(.*?)</title>").matcher(body);
   String title=m.find()?Team.cap(text(m.group(1)),130):u.getHost();
   String content=type.toLowerCase(Locale.ROOT).startsWith("text/plain")?body:text(body);
   if(content.length()<150){r.error="Stránka má málo čitateľného textu. Môže vyžadovať JavaScript alebo prihlásenie.";return r;}
   r.links.put(url,title);r.facts="[1] "+title+"\n"+Team.cap(Tavily.safe(content),12000);return r;
  }catch(Exception e){r.error="Priame čítanie zlyhalo. Over verejnú HTTPS adresu.";return r;}finally{if(c!=null)c.disconnect();}
 }
}
