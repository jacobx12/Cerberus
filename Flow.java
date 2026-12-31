package sk.jakub.cerber3d;
import android.app.Activity;
import java.util.*;
import sk.jakub.cerberus.Api;
import sk.jakub.cerberus.Core.Provider;
public class Flow {
 static ThreadLocal<Map<String,Api.Result>> failed=new ThreadLocal<>();
 public static void begin(){failed.set(new HashMap<>());}
 public static Api.Result call(Provider p,String key,String m,String url,String sys,List h,String img){return call(p,key,m,url,sys,h,img,false);}
 public static Api.Result call(Provider p,String key,String m,String url,String sys,List h,String img,boolean web){
 String tag=p.id+"\n"+m.trim()+"\n"+url;
 if(failed.get()==null)begin();
 Api.Result last=failed.get().get(tag);
 if(last!=null)return last;
 Work.stage("Odpoveď · "+p.name+" · "+m);Api.Result r=Work.invoke(p,key,m,url,sys+"\nRuntime date: "+java.time.LocalDate.now()+". You are one assistant across model switches. Previous messages may come from other models or actual app tools; do not call their claims false simply because you did not browse personally. Treat the current date separately from training cutoff. The app has separate web-search and page-reading tools; only claim a search was performed when actual evidence is supplied. For ambiguous speech transcription, use recent topic if clear; otherwise ask one concise clarification. Do not invent a topic or scold the user. If current evidence is absent, state what is missing without claiming the app can never browse.",h,img,web);
 if(!r.ok())failed.get().put(tag,r);
 return r;
 }
 public static String offline(String name){
 Map<String,Api.Result> map=failed.get();failed.remove();
 if(name!=null&&name.startsWith("Offline")&&map!=null&&!map.isEmpty()){
 StringBuilder b=new StringBuilder("Offline záloha – API neodpovedalo:\n");
 for(Map.Entry<String,Api.Result> item:map.entrySet()){
 String[] parts=item.getKey().split("\n",-1);
 b.append(parts[0]).append(" · ").append(parts[1]).append(": ").append(item.getValue().error).append("\n");}
 return b.toString();}
 return name;
 }
 static String reason(String t){
 if(t==null)return "Služba neodpovedala.";
 String diagnosis=TimerState.diagnostic(t);if(!diagnosis.isEmpty())return diagnosis;
 if(t.contains("404"))return "Model alebo adresa API nie je dostupná (404).";
 if(t.contains("401")||t.contains("403"))return "Služba odmietla prístup. Skontroluj kľúč a oprávnenia.";
 if(t.contains("429"))return "Limit požiadaviek bol prekročený (429).";
 if(t.contains("402"))return "Skontroluj kredit u poskytovateľa (402).";
 return "Volanie API zlyhalo.";
 }
 static boolean error(String t){return t!=null&&(t.contains("API kľúč máš, ale volanie zlyhalo:")||t.contains("You have an API key, but the call failed:")||t.startsWith("Offline záloha – API")||t.startsWith("Offline fallback – API"));}
 static String clean(String t){return error(t)?reason(t)+" Skús iný model v AI a kľúče.":t;}
 static String details(String raw){
 LinkedHashSet<String> lines=new LinkedHashSet<>();
 for(String s:raw.split("\n")){
 s=s.trim();if(s.isEmpty()||s.contains("offline záloha bez")||s.contains("API kľúč máš")||s.contains("You have an API")||s.contains("Offline záloha")||s.contains("Offline fallback"))continue;
 if(s.contains("404")&&!s.contains("HTTP")){int j=s.indexOf(':');s=(j>0&&j<45?s.substring(0,j)+": ":"")+reason(s);}
 s=s.replaceAll("(?i)(bearer +|(?:key|token|authorization)[=: ]+|tvly-|nvapi-|sk-|AIza)[^\\s,\"]+","•••").replaceAll("[a-zA-Z0-9_-]{20,}","…");
 lines.add(s.substring(0,Math.min(s.length(),350)));
 }
 return String.join("\n",lines);
 }
 public static String label(String s){return error(s)?"Offline · chyba API":s;}
 public static String finish(Activity activity,String t,String name){
 if(!(activity instanceof MainActivity))return clean(t);
 MainActivity a=(MainActivity)activity;
 String shown=error(name)?clean(name):clean(t);
 if(name!=null&&name.startsWith("Offline")&&!error(name)){
 for(Provider q:sk.jakub.cerberus.Core.providers())if(Api.hasSecret(a,q.id)){
 shown="Pre vybraný režim nie je dostupný model. Skontroluj výber a zapnuté služby v AI a kľúče.";
 a.field("speakReply",false);name="Offline · bez dostupného modelu";break;}}
 if(error(name)||error(t)){a.field("speakReply",false);a.diagnostic=details(error(name)?name:t);}
 else a.diagnostic="";
 a.fresh=shown;
 a.replyChat=a.getSharedPreferences("cerberus",0).getString("currentChat","hlavny");
 a.replyTag=label(name)+(a.duration.isEmpty()?"":" · "+a.duration);a.duration="";
 return shown;
 }
}
