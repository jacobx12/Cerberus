import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.builder.*;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import com.android.tools.smali.dexlib2.rewriter.*;
import java.util.*;
import java.io.*;
class Patch {
 static String hook="Lsk/jakub/cerber3d/Flow;",str="Ljava/lang/String;";
 static int calls=0;
 static Method change(Method m){
 String name=m.getName();
 if(m.getDefiningClass().equals("Lsk/jakub/cerberus/Api;")&&name.equals("call")&&m.getParameters().size()==8){
 MutableMethodImplementation b=new MutableMethodImplementation(m.getImplementation());
 for(int i=0;i<b.getInstructions().size();i++)if(b.getInstructions().get(i).getLocation().getCodeAddress()==0x150){
 BuilderInstruction21t cond=(BuilderInstruction21t)b.getInstructions().get(i);
 b.replaceInstruction(i,new BuilderInstruction20t(Opcode.GOTO_16,cond.getTarget()));break;}
 return new ImmutableMethod(m.getDefiningClass(),name,m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),b);
 }
 if(m.getDefiningClass().equals("Lsk/jakub/cerberus/MainActivity$1;")&&name.startsWith("lambda$onDone$0$")){
 MutableMethodImplementation b=new MutableMethodImplementation(m.getImplementation());
 Label go=b.newLabelForIndex(1);
 b.addInstruction(1,new BuilderInstruction35c(Opcode.INVOKE_STATIC,1,0,0,0,0,0,new ImmutableMethodReference("Lsk/jakub/cerber3d/LiveVoice;","doneAllowed",List.of("Landroid/app/Activity;"),"Z")));
 b.addInstruction(2,new BuilderInstruction11x(Opcode.MOVE_RESULT,1));
 b.addInstruction(3,new BuilderInstruction21t(Opcode.IF_NEZ,1,go));
 b.addInstruction(4,new BuilderInstruction10x(Opcode.RETURN_VOID));
 return new ImmutableMethod(m.getDefiningClass(),name,m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),b);
 }
 if(!m.getDefiningClass().equals("Lsk/jakub/cerberus/MainActivity;"))return m;
 if(name.equals("sendMessage")){
 MutableMethodImplementation b=new MutableMethodImplementation(m.getImplementation());
 for(int i=0;i<b.getInstructions().size();i++)if(b.getInstructions().get(i).getLocation().getCodeAddress()==0x62){
 b.replaceInstruction(i,new BuilderInstruction35c(Opcode.INVOKE_STATIC,2,4,1,0,0,0,new ImmutableMethodReference("Lsk/jakub/cerber3d/Work;","launch",List.of("Landroid/app/Activity;","Ljava/lang/Thread;"),"V")));break;}
 return new ImmutableMethod(m.getDefiningClass(),name,m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),b);
 }
 boolean start=name.startsWith("lambda$sendMessage$38$"),finish=name.startsWith("lambda$sendMessage$37$");
 if(!start&&!finish&&!name.equals("dualPipeline")&&!name.equals("modelOf"))return m;
 MutableMethodImplementation b=new MutableMethodImplementation(m.getImplementation());
 for(int i=0;i<b.getInstructions().size();i++){
 BuilderInstruction x=b.getInstructions().get(i);
 if(start&&x.getLocation().getCodeAddress()==0x1fb)b.replaceInstruction(i,new BuilderInstruction35c(Opcode.INVOKE_STATIC,2,6,2,0,0,0,new ImmutableMethodReference("Lsk/jakub/cerber3d/Work;","deliver",List.of("Landroid/app/Activity;","Ljava/lang/Runnable;"),"V")));
 if(x instanceof BuilderInstruction3rc){
 BuilderInstruction3rc r=(BuilderInstruction3rc)x;MethodReference f=(MethodReference)r.getReference();
 if(f.getName().equals("call")&&f.getDefiningClass().endsWith("/Api;")){
 b.replaceInstruction(i,new BuilderInstruction3rc(r.getOpcode(),r.getStartRegister(),r.getRegisterCount(),new ImmutableMethodReference(hook,"call",f.getParameterTypes(),f.getReturnType())));calls++;}
 }
 }
 if(start){
 int pos=0;while(b.getInstructions().get(pos).getLocation().getCodeAddress()!=0x1f6)pos++;
 b.addInstruction(pos,new BuilderInstruction35c(Opcode.INVOKE_STATIC,1,0,0,0,0,0,new ImmutableMethodReference(hook,"offline",List.of(str),str)));
 b.addInstruction(pos+1,new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT,0));
 }
 if(start){
 int pos=0;while(b.getInstructions().get(pos).getLocation().getCodeAddress()!=0x184)pos++;
 b.addInstruction(pos,new BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16,3,21));
 b.addInstruction(pos+1,new BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16,4,22));
 b.addInstruction(pos+2,new BuilderInstruction35c(Opcode.INVOKE_STATIC,5,6,7,3,4,1,new ImmutableMethodReference("Lsk/jakub/cerber3d/Online;","extras",List.of("Landroid/app/Activity;",str,"Ljava/util/List;",str,str),"V")));
 }
 if(start){
 int pos=0;while(b.getInstructions().get(pos).getLocation().getCodeAddress()!=0x1c)pos++;
 b.addInstruction(pos,new BuilderInstruction35c(Opcode.INVOKE_STATIC,2,6,3,0,0,0,new ImmutableMethodReference("Lsk/jakub/cerber3d/Online;","memory",List.of("Landroid/app/Activity;",str),str)));
 b.addInstruction(pos+1,new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT,3));
 }
 if(start)b.addInstruction(0,new BuilderInstruction35c(Opcode.INVOKE_STATIC,0,0,0,0,0,0,new ImmutableMethodReference(hook,"begin",List.of(),"V")));
 if(start){
 Label original=b.newLabelForIndex(0);
 b.addInstruction(0,new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,19,4,new ImmutableMethodReference("Lsk/jakub/cerber3d/Online;","route",List.of("Landroid/app/Activity;",str,"Ljava/util/List;",str),"Z")));
 b.addInstruction(1,new BuilderInstruction11x(Opcode.MOVE_RESULT,0));
 b.addInstruction(2,new BuilderInstruction21t(Opcode.IF_EQZ,0,original));
 b.addInstruction(3,new BuilderInstruction10x(Opcode.RETURN_VOID));
 }
 if(finish){
 b.addInstruction(0,new BuilderInstruction35c(Opcode.INVOKE_STATIC,3,3,4,5,0,0,new ImmutableMethodReference(hook,"finish",List.of("Landroid/app/Activity;",str,str),str)));
 b.addInstruction(1,new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT,4));
 b.addInstruction(2,new BuilderInstruction35c(Opcode.INVOKE_STATIC,1,5,0,0,0,0,new ImmutableMethodReference(hook,"label",List.of(str),str)));
 b.addInstruction(3,new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT,5));
 }
 if(name.equals("dualPipeline")){
 int pos=0;while(b.getInstructions().get(pos).getLocation().getCodeAddress()!=0x101)pos++;
 Label resume=b.newLabelForIndex(pos),task=b.newLabelForAddress(0x167);
 b.addInstruction(pos,new BuilderInstruction35c(Opcode.INVOKE_STATIC,1,0,0,0,0,0,new ImmutableMethodReference("Lsk/jakub/cerber3d/WebEngine;","active",List.of("Landroid/app/Activity;"),"Z")));
 b.addInstruction(pos+1,new BuilderInstruction11x(Opcode.MOVE_RESULT,5));
 b.addInstruction(pos+2,new BuilderInstruction21t(Opcode.IF_EQZ,5,resume));
 b.addInstruction(pos+3,new BuilderInstruction11n(Opcode.CONST_4,5,0));
 b.addInstruction(pos+4,new BuilderInstruction20t(Opcode.GOTO_16,task));
 }
 if(name.equals("modelOf")){
 int z=0;while(b.getInstructions().get(z).getLocation().getCodeAddress()!=42)z++;
 b.addInstruction(z,new BuilderInstruction11x(Opcode.RETURN_OBJECT,0));}
 return new ImmutableMethod(m.getDefiningClass(),name,m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),b);
 }
 public static void main(String[] args)throws Exception{
 DexFile d=DexFileFactory.loadDexFile(new File("orig.dex"),Opcodes.forApi(26));
 DexRewriter w=new DexRewriter(new RewriterModule(){public Rewriter<Method> getMethodRewriter(Rewriters r){return Patch::change;}});
 DexFileFactory.writeDexFile("base.dex",ImmutableDexFile.of(w.getDexFileRewriter().rewrite(d)));
 System.out.println(calls);
 }}
