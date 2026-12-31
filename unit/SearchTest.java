package sk.jakub.cerber3d;
import java.util.*;
import sk.jakub.cerberus.Api.Msg;
class SearchTest {
 static int count;static void check(boolean b){if(!b)throw new Error("failed "+count);count++;}
 public static void main(String[] args){
 for(String q:new String[]{"najnovšie správy volanie Rusko Ukrajina","čo sa stalo dnes?","aktuálny kurz","a čo včera?","vyhľadaj BRASA","počasie zajtra","najnovsie spravy","today in europe","práve teraz"})check(SearchData.wants(q,false));
 for(String q:new String[]{"ahoj","Vytvor web pre pizzeriu","napíš článok o dnešnej generácii","prelož dnes","ako sa máš?"})check(!SearchData.wants(q,false));
 check(!SearchData.wants("dnes bez webu",true));check(SearchData.wants("Bratislava",true));
 String data="{candidates:[{content:{parts:[{thought:true,text:'skip'},{text:'**Test**'}]},groundingMetadata:{webSearchQueries:['test'],groundingChunks:[{web:{uri:'https://example.org/a',title:'Ex'}},{web:{uri:'https://example.org/a'}},{web:{uri:'javascript:abc'}}]}}]}";
 SearchData d=SearchData.parse(data);check(d.ok());check(d.links.size()==1);check(d.text.equals("Test"));check(d.queries==1);
 check(!SearchData.parse(data.replace("groundingChunks","noChunks")).ok());check(!SearchData.parse("{}").ok());check(!SearchData.parse(data.replace("groundingMetadata","none")).ok());check(!SearchData.parse(data.replace("https:","http:")).ok());
 for(int code:new int[]{400,401,403,404,429,500})check(SearchData.failure(code,"private").contains(""+code)&&!SearchData.failure(code,"private").contains("private"));
 List<Msg> msgs=new ArrayList<>();msgs.add(new Msg("user","Bratislava"));msgs.add(new Msg("assistant","Nemám prístup k správam"));msgs.add(new Msg("user","a čo včera?"));
 String ctx=Team.context(msgs,"a čo včera?");check(ctx.equals("user | Bratislava"));check(Team.follow("A čo včera?"));check(Team.memory(true,"secret","pin").contains("pin"));check(!Team.memory(true,"secret","pin").contains("secret"));check(Team.memory(false,"global","pin").contains("global"));
 for(int i=0;i<30;i++)msgs.add(new Msg("user","text"+i));check(Team.context(msgs,"x").split("\n").length==8);
 check(Team.handoff("q","ctx","answer","prior").contains("prior"));System.out.println(count+" passed");
 }}
