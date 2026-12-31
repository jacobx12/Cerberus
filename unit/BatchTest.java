package sk.jakub.cerber3d;
import java.util.*;
class BatchTest {
 static int n;
 static void check(boolean b){if(!b)throw new AssertionError(n+1);n++;}
 public static void main(String[] args){
 List<String> in=Arrays.asList("openrouter/free","test:free","test:free","test:tee","free-model","paid",null,"");
 List<String> all=ModelBatch.select(in,false,Collections.emptySet());
 check(all.size()==5);check(ModelBatch.select(in,true,Collections.emptySet()).equals(all.subList(0,2)));
 check(ModelBatch.select(in,true,Collections.singleton("test:free")).size()==1);
 check(ModelBatch.select(in,false,new HashSet<>(all)).isEmpty());
 ModelBatch b=new ModelBatch(all);check(b.more());check(b.next().equals("openrouter/free"));b.record(true,null);check(b.ok==1);
 b.record(false,"HTTP 402");check(b.more()&&b.credit==1);check(b.progress().contains("402"));b.record(false,"404");check(b.more());b.record(false,null);b.record(true,"");check(!b.more()&&b.ok==2&&b.done==5);
 for(String code:new String[]{"401","429"}){b=new ModelBatch(all);b.record(false,"HTTP "+code);check(!b.more()&&b.done==1&&b.stop.contains(code));}
 b=new ModelBatch(all);b.stop="Zastavené";check(!b.more());check(b.done==0);
 check(!new ModelBatch(Collections.emptyList()).more());
 System.out.println("Batch "+n+" OK");
 }}
