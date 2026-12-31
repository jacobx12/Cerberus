package sk.jakub.cerberus;
import android.content.Context;
import java.util.List;
public class Api{
 public static class Msg{public String role,text;public Msg(String r,String t){role=r;text=t;}}
 public static class Result{public String text,model,providerName,error;public boolean ok(){return text!=null&&!text.isEmpty();}}
 public static native String loadSecret(Context c,String id);
 public static native boolean hasSecret(Context c,String id);
 public static native List<String> fetchModels(Core.Provider p,String key,String url);
 public static native Result call(Core.Provider p,String key,String m,String u,String prompt,List list,String image);
 public static native Result call(Core.Provider p,String key,String m,String u,String prompt,List list,String image,boolean web);
}
