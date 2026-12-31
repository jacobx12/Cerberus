package sk.jakub.cerber3d;
import java.net.*;
import java.util.*;
import sk.jakub.cerberus.Api.Msg;
class Engine402Test{
 static int n;
 static void check(boolean yes){if(!yes)throw new AssertionError("case "+(n+1));n++;}
 public static void main(String[] args)throws Exception{
 for(String q:new String[]{"naj nvosie spravy","najnvosie spravy usa a kuba","najnovosi spravy","najdi na internete","správy USA","najnovsie spravy"})check(SearchData.wants(q,false));
 check(!SearchData.wants("najnovsie spravy bez webu",true));
 List<Msg> history=new ArrayList<>();history.add(new Msg("user","najnovšie správy USA a Kuba"));history.add(new Msg("assistant","Nemám internet"));
 Topic t=Topic.resolve("najdi na internete",history,null);check(t.prior&&t.follow&&t.query.contains("Kuba")&&!t.query.endsWith("internete"));
 t=Topic.resolve("najdi na internete",new ArrayList<>(),null);check(t.force&&!t.error.isEmpty());
 check(WebIndex.endpoint("https://example.org/").equals("https://example.org"));
 for(String s:new String[]{"http://example.org","https://user:pw@example.org","https://example.org?token=abc","file:///foo","https://example.org/#a"})check(WebIndex.endpoint(s).isEmpty());
 check(WebIndex.searchUrl("https://example.org","A & B").contains("A+%26+B"));
 Tavily.Result r=WebIndex.parse("{results:[{url:'https://example.org/a',title:'Kuba USA',content:'Kuba USA spravy'},{url:'http://example.org',content:'Kuba'},{url:'https://example.org/a',content:'duplicate'},{url:'https://example.org/b',title:'pizza',content:'pizza'}]}","Kuba USA","");
 check(r.ok()&&r.links.size()==1&&r.facts.contains("[1]"));
 check(!WebIndex.parse("invalid","","").ok());check(!WebIndex.parse("{results:[]}","","").ok());
 for(String ip:new String[]{"127.0.0.1","10.1.1.1","192.168.1.1","169.254.169.254","100.64.0.1","::1","fc00::1","fe80::1"})check(!PageReader.publicAddress(InetAddress.getByName(ip)));
 check(PageReader.publicAddress(InetAddress.getByName("8.8.8.8")));
 check(PageReader.text("<html><script>bad</script><nav>menu</nav><p>Article &amp; text</p></html>").equals("Article & text"));
 System.out.println("Engine402 "+n+" OK");
 }
}
