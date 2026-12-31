package sk.jakub.cerber3d;
import java.util.*;
final class ModelBatch {
 static boolean free(String id){return id.equals("openrouter/free")||id.endsWith(":free");}
 static List<String> select(Collection<String> ids,boolean onlyFree,Set<String> skip){
 LinkedHashSet<String> out=new LinkedHashSet<>();
 for(String s:ids)if(s!=null&&!s.isEmpty()&&(!onlyFree||free(s))&&!skip.contains(s))out.add(s);
 return new ArrayList<>(out);
 }
 final List<String> queue;
 int done,ok,credit;String stop="";
 ModelBatch(List<String> ids){queue=new ArrayList<>(ids);}
 boolean more(){return stop.isEmpty()&&done<queue.size();}
 String next(){return queue.get(done);}
 void record(boolean passed,String err){
 done++;if(passed){ok++;return;}
 if(err==null)return;
 if(err.contains("401"))stop="Odmietnutý kľúč (401)";
 else if(err.contains("429"))stop="Limit požiadaviek (429)";
 else if(err.contains("402"))credit++;
 }
 String progress(){return done+"/"+queue.size()+"  ·  🟢 "+ok+"  🔴 "+(done-ok)+(credit>0?"  ·  kredit (402): "+credit:"");}
}
