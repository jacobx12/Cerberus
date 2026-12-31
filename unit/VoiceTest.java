package sk.jakub.cerber3d;
import java.util.*;
import sk.jakub.cerberus.Api.Msg;
class VoiceTest {
 static int n;
 static void check(boolean b,String q){if(!b)throw new AssertionError(q);n++;}
 public static void main(String[] args){
 String root="najnovšie spravil USA a a Kuba";
 SearchData d=new SearchData();d.topic=root;d.text="Odpoveď o USA [1]";d.links.put("https://example.org/a","USA a Kuba");
 for(String q:new String[]{"čítať ďalej","Čítať ďalej.","citat dalej","Čítaj ďalej!","čítaj mi ďalej","Prosím, čítať ďalej.","prečítať viac","Chcem čítať ďalej","pokračovať","pokračuj v čítaní","ďalšie podrobnosti","pokračuj","Čítaj viac toho o tom","hľadať na internete pokračovanie toho čo sme sa bavili"}){
 for(boolean cached:new boolean[]{true,false}){
 List<Msg> h=Arrays.asList(new Msg("user",root),new Msg("assistant",d.text),new Msg("user",q));
 Topic t=Topic.resolve(q,h,cached?d:null);
 check(t.follow&&t.prior&&t.useTavily(q,false),q);
 check(t.query.equals(root)&&t.error.isEmpty(),q+" "+t.query);
 }}
 check(Topic.source("Prečítať zdroj 1.")==1,"source");
 check(!Topic.follow("Ako naučiť dieťa čítať ďalej?"),"unrelated");
 check(!Topic.resolve("čítať ďalej",Collections.emptyList(),d).prior,"empty");
 check(!Tavily.needs("čítať ďalej bez internetu",true),"offline");
 System.out.println("Voice "+n+" OK");
 }}
