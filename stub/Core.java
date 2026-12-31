package sk.jakub.cerberus;
public class Core {
 public static class Provider {public String name,id,defaultModel,baseUrl,kind;public boolean paid,keyOptional;}
 public static native Provider byId(String id);
 public static native java.util.List<Provider> providers();
 public static native String[] presetModels(String id);
}
