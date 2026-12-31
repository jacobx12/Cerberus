package sk.jakub.cerber3d;
import sk.jakub.cerberus.*;
class Test{
 static int n;
 static void check(boolean b){if(!b)throw new Error("failed "+n);n++;}
 public static void main(String[] args){
 Core.Provider p=new Core.Provider();p.id="nvidia";Flow.begin();
 check(!Flow.call(p,"","bad","u","",null,null,true).ok());
 check(!Flow.call(p,"","bad","u","",null,null).ok());
 check(Api.calls==1);check(Flow.call(p,"","good","u","",null,null).ok());check(Api.calls==2);
 Flow.begin();Flow.call(p,"","bad","u","",null,null);check(Api.calls==3);
 p.id="other";Flow.call(p,"","bad","u","",null,null);check(Api.calls==4);
check(Flow.offline("Offline záloha – bez API kľúča").contains("404"));check(Flow.failed.get()==null);
 String line="NVIDIA: Model alebo adresa sa nenašla. NVIDIA 404 Nemotron\nHTTP 404 Function id abcdef1234567890123456789012345 not found\n";
 String label="Offline záloha – API neodpovedalo:\n"+line+line;
 MainActivity a=new MainActivity();String t=Flow.finish(a,"Toto je offline záloha bez API kľúča.\n\nAPI kľúč máš, ale volanie zlyhalo:\n"+line+line,label);
 check(!t.contains("bez API"));check(t.contains("404"));check(!a.speak);check(!a.diagnostic.contains("abcdef"));check(a.diagnostic.split("Function id").length==2);check(!Flow.label(label).contains("HTTP"));check(Flow.reason("HTTP 401").contains("prístup"));check(Flow.reason("HTTP 429").contains("Limit"));
 a.speak=true;check("text".equals(Flow.finish(a,"text","Google · demo")));check(a.diagnostic.isEmpty());check(a.speak);
 System.out.println(n+" checks passed");}}
