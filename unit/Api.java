package sk.jakub.cerberus;
public class Api{
 public static int calls;
public static boolean hasSecret(Object a,String s){return false;}
 public static class Result{public String error="HTTP 404";public boolean success;public boolean ok(){return success;}}
 public static Result call(Core.Provider p,String key,String m,String u,String prompt,java.util.List list,String image,boolean web){calls++;Result r=new Result();r.success=m.equals("good");return r;}
}
