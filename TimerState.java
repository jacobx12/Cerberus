package sk.jakub.cerber3d;
import java.util.*;
class TimerState {
 final long start;
 volatile long since; String phase="Pripravujem otázku",log="";
 volatile boolean stopped;
 TimerState(long now){start=since=now;}
 static String clock(long ms){long s=Math.max(0,ms)/1000;return String.format(Locale.ROOT,"%02d:%02d",s/60,s%60);}
 synchronized void step(String value,long now){
 if(stopped)return;
 log+=clock(now-since)+"  "+phase+"\n";since=now;phase=value;
 }
 synchronized String live(long now){return clock(now-start)+" · "+phase+(now-since>=15000?" · čakám na odozvu":"");}
 synchronized String detail(long now){return log+clock(now-since)+"  "+phase+"\nSpolu "+clock(now-start);}
 static String diagnostic(String err){
 String s=String.valueOf(err).toLowerCase(Locale.ROOT);
 if(s.contains("timed out")||s.contains("timeout"))return "Vypršal čas na odpoveď.";
 if(s.contains("unknownhost")||s.contains("resolve host"))return "Adresa služby sa nedá preložiť. Skontroluj sieť.";
 if(s.contains("connect"))return "Spojenie so službou zlyhalo.";
 if(s.contains("ssl"))return "Chyba zabezpečeného spojenia.";
 if(s.contains("503")||s.contains("502")||s.contains("504"))return "Služba je dočasne nedostupná.";
 if(s.contains("400"))return "Neplatná požiadavka (400).";
 if(s.contains("empty reply")||s.contains("prázdna odpoveď"))return "Model vrátil prázdnu odpoveď.";
 return "";
 }
}
