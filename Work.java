package sk.jakub.cerber3d;
import android.app.*;
import android.content.*;
import android.os.SystemClock;
import java.util.*;
import java.util.concurrent.*;
import sk.jakub.cerberus.Api;
import sk.jakub.cerberus.Core;
public class Work extends TimerState {
 static final java.util.concurrent.ConcurrentHashMap<Thread,Work> queued=new java.util.concurrent.ConcurrentHashMap<>();
 static final ThreadLocal<Work> local=new ThreadLocal<>();
 final MainActivity a;final String chat;
 volatile FutureTask<?> pending;
 volatile SearchData extra;
 static long now(){return SystemClock.elapsedRealtime();}
 Work(MainActivity a,String chat){super(now());this.a=a;this.chat=chat;}
 public static void launch(Activity act,Thread thread){
 if(act instanceof MainActivity){MainActivity a=(MainActivity)act;Work w=new Work(a,a.getSharedPreferences("cerberus",0).getString("currentChat","hlavny"));a.work=w;queued.put(thread,w);}
 thread.start();
 }
 static void begin(MainActivity a,String chat){
 Work w=queued.remove(Thread.currentThread());if(w==null){w=new Work(a,chat);a.work=w;}local.set(w);
 }
 boolean valid(){return !stopped&&a.work==this&&!a.isDestroyed()&&chat.equals(a.getSharedPreferences("cerberus",0).getString("currentChat","hlavny"));}
 static boolean cancelled(){Work w=local.get();return w!=null&&!w.valid();}
 static void stage(String text){Work w=local.get();if(w!=null)w.step(text,now());}
 static String live(MainActivity a){Work w=a.work;return w==null?"Pripravujem…":w.live(now());}
 static void stop(MainActivity a){Work w=a.work;if(w!=null){w.stopped=true;FutureTask<?> f=w.pending;if(f!=null)f.cancel(true);}a.work=null;}
 static void controls(MainActivity a){
 Work w=a.work;if(w==null)return;
 AlertDialog dialog=new AlertDialog.Builder(a).setTitle("Priebeh úlohy").setMessage(w.detail(now())+"\n\nPo zastavení sa odpoveď zahodí. Odoslané volanie môže byť účtované.").setNegativeButton("Späť",null).setPositiveButton("Zastaviť",(d,i)->{
 if(a.work!=w)return;a.stopAll();
 }).show();
 android.view.View root=dialog.getWindow().getDecorView();
 root.post(new Runnable(){public void run(){
 if(!dialog.isShowing())return;
 if(a.work!=w){dialog.dismiss();return;}
 dialog.setMessage(w.detail(now())+(now()-w.since>=15000?"\nČakám na odozvu služby.":"")+"\n\nZastavenie zahodí výsledok. Odoslané volanie môže byť účtované.");
 root.postDelayed(this,500);
 }});

 }
 public static void deliver(Activity act,Runnable body){
 Work w=local.get();local.remove();
 if(w==null){act.runOnUiThread(body);return;}
 act.runOnUiThread(()->{
 MainActivity a=w.a;if(a.work!=w||a.isDestroyed())return;
 if(!w.valid()){a.work=null;a.field("orbState",0);a.runAction("buildUi");return;}
 a.duration=clock(now()-w.start);a.work=null;a.webData=w.extra;
 if(w.extra!=null)w.extra.steps.add("Čas úloh\n"+w.detail(now()));
 body.run();
 });
 }
 static Api.Result invoke(Core.Provider p,String key,String model,String url,String sys,List history,String image,boolean web){
 Work w=local.get();
 if(w==null)return Api.call(p,key,model,url,sys,history,image,web);
 Api.Result fail=new Api.Result();fail.model=model;fail.providerName=p.name;fail.error="Zastavené";
 if(!w.valid())return fail;
 FutureTask<Api.Result> f=new FutureTask<>(()->Api.call(p,key,model,url,sys,history,image,web));
 w.pending=f;
 try{if(!w.valid())return fail;new Thread(f).start();return f.get(30,TimeUnit.SECONDS);}
 catch(TimeoutException e){fail.error="Timeout 30 s";f.cancel(true);}
 catch(Exception e){fail.error=e.getCause()==null?e.getClass().getSimpleName():e.getCause().getClass().getSimpleName();}
 finally{w.pending=null;}
 return fail;
 }
}
