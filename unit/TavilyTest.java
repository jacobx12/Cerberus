package sk.jakub.cerber3d;
import java.io.*;import java.net.*;import java.util.*;
import sk.jakub.cerberus.Api.Msg;
class TavilyTest{
 static int n;
 static void check(boolean b){if(!b)throw new AssertionError(n+1);n++;}
 static String raw; static int status=200;
 static class Mock extends HttpURLConnection{
 ByteArrayOutputStream buf=new ByteArrayOutputStream();
 Mock(URL u){super(u);}
 public OutputStream getOutputStream(){return buf;}
 public int getResponseCode(){return status;}
 public InputStream getInputStream()throws IOException{return new ByteArrayInputStream(raw.getBytes("UTF-8"));}
 public void connect(){}public void disconnect(){}public boolean usingProxy(){return false;}
 }
 static Mock c;
 public static void main(String[] args)throws Exception{
 URL.setURLStreamHandlerFactory(p->p.equals("https")?new URLStreamHandler(){protected URLConnection openConnection(URL u){return c=new Mock(u);}}:null);
 String q="Najnovšie správy dnes",url="https://example.org/a";
 check(Tavily.needs(q,false));check(!Tavily.needs("bez webu dnes",true));check(!Tavily.needs("Ahoj",false));
 check(Tavily.needs("Zhrň "+url,false));check(Tavily.publicUrl("Prečítaj "+url+".").equals(url));
 check(Tavily.publicUrl("https://127.0.0.1/x").isEmpty());check(Tavily.publicUrl(url+"?token=abcdef").isEmpty());
 check(Tavily.query("A čo včera?",Arrays.asList(new Msg("user",q)),true).contains(q));
 raw="{results:[";
 for(int i=0;i<7;i++)raw+=(i==0?"":",")+"{url:'"+url+i+"',title:'NASA',content:'test',published_date:'2026-12-30'}";
 raw+="]}";
 Tavily.Result r=Tavily.request("dummy",q,false);
 check(r.ok());check(r.links.size()==5);check(r.facts.contains("[5] NASA"));check(r.facts.contains("2026-12-30"));
 check(c.getURL().toString().equals("https://api.tavily.com/search"));check(c.getRequestProperty("Authorization").equals("Bearer dummy"));check(!c.getInstanceFollowRedirects());check(c.getRequestMethod().equals("POST"));
 String body=c.buf.toString("UTF-8");check(!body.contains("dummy"));check(body.contains("news"));check(body.contains("day"));
 raw="{results:[{url:'"+url+"',raw_content:'hello world'}]}";
 check(Tavily.request("dummy",url,true).facts.contains("hello world"));check(c.getURL().getPath().equals("/extract"));
 raw="{}";check(!Tavily.request("dummy",q,false).ok());raw="broken";check(!Tavily.request("dummy",q,false).ok());
 for(int code:new int[]{401,403,429,432,433,500}){status=code;r=Tavily.request("dummy",q,false);check(!r.ok());check(r.fallback()==(status>403));}
 System.out.println("Tavily "+n+" OK");
 }
}
