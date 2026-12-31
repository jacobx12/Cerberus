package sk.jakub.cerber3d;
import android.content.SharedPreferences;
import android.security.keystore.*;
import android.util.Base64;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
class Vault {
 static final String ID="cerberus.tavily.372";
 static synchronized java.security.Key key(boolean create)throws Exception{
 KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
 if(store.containsAlias(ID))return store.getKey(ID,null);
 if(!create)throw new IllegalStateException();
 KeyGenerator generator=KeyGenerator.getInstance("AES","AndroidKeyStore");
 generator.init(new KeyGenParameterSpec.Builder(ID,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());
 return generator.generateKey();
 }
 static boolean put(SharedPreferences p,String token){
 try{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key(true));
 String v=Base64.encodeToString(c.getIV(),2)+"."+Base64.encodeToString(c.doFinal(token.getBytes("UTF-8")),2);
 return p.edit().putString(ID,v).commit()&&token.equals(read(p));}catch(Exception e){return false;}
 }
 static String read(SharedPreferences p){
 try{String[] data=p.getString(ID,"").split("\\.");if(data.length!=2)return "";
 Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(false),new GCMParameterSpec(128,Base64.decode(data[0],2)));
 return new String(c.doFinal(Base64.decode(data[1],2)),"UTF-8");}catch(Exception e){return "";}
 }
}
