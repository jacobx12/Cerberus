package sk.jakub.cerber3d;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.media.*;
import android.media.audiofx.AcousticEchoCanceler;
import android.widget.*;
import java.util.*;

public final class LiveVoice {
 final MainActivity a;final Handler handler=new Handler(Looper.getMainLooper());
 SpeechRecognizer stt;boolean foreground,session,awaitReply;int generation;String partial="";
 volatile long retryMonitor;volatile boolean monitor;volatile AudioRecord record;Thread listening;
 LiveVoice(MainActivity a){this.a=a;}
 boolean enabled(){return a.prefs.getBoolean("liveVoice402",true);}
 boolean barge(){return a.prefs.getBoolean("barge402",false);}
 int retries;
 boolean monitorWarning;
 void warnMonitor(){
  if(!monitorWarning&&session&&foreground&&state()==3){
   monitorWarning=true;
   Toast.makeText(a,"Hlasové prerušenie nie je dostupné. Ťukni na mikrofón.",Toast.LENGTH_SHORT).show();
  }
 }
 int state(){return (int)a.field("orbState");}
 void resume(){foreground=true;handler.removeCallbacks(tick);handler.post(tick);}
 void pause(){foreground=false;stop();a.field("speakReply",false);handler.removeCallbacks(tick);}
 public static boolean doneAllowed(Activity act){return !(act instanceof MainActivity)||(int)((MainActivity)act).field("orbState")==3;}
 void stopSpeech(){TextToSpeech t=(TextToSpeech)a.field("tts");if(t!=null)t.stop();}
 void stop(){
  generation++;session=false;awaitReply=false;partial="";releaseMonitor();cancelRecognition();stopSpeech();
  if(state()==1||state()==3)a.field("orbState",0);
 }
 void cancelRecognition(){SpeechRecognizer r=stt;stt=null;if(r!=null){try{r.cancel();r.destroy();}catch(Exception ignored){}}}
 void tap(){
  int s=state();if(s==1){a.stopAll();return;}
  if(s==2||s==3){a.stopAll();if(!enabled())return;}
  if(!enabled()||!SpeechRecognizer.isRecognitionAvailable(a)){a.runAction("startVoice");return;}
  if(a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){a.requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},7);return;}
  session=true;retries=0;monitorWarning=false;listen();
 }
 void listen(){
  if(!foreground||!session)return;
  releaseMonitor();cancelRecognition();partial="";
  int id=++generation;
  try{
   SpeechRecognizer r=SpeechRecognizer.createSpeechRecognizer(a);stt=r;
   r.setRecognitionListener(new RecognitionListener(){
    boolean current(){return generation==id&&stt==r&&foreground&&session;}
    public void onReadyForSpeech(Bundle p){}
    public void onBeginningOfSpeech(){}
    public void onRmsChanged(float v){}
    public void onBufferReceived(byte[] b){}
    public void onEndOfSpeech(){}
    public void onError(int e){if(!current())return;
     if((e==SpeechRecognizer.ERROR_NO_MATCH||e==SpeechRecognizer.ERROR_SPEECH_TIMEOUT||e==SpeechRecognizer.ERROR_RECOGNIZER_BUSY)&&retries<2){
      cancelRecognition();partial="";
      int ticket=++generation;
      handler.postDelayed(()->{if(session&&foreground&&generation==ticket&&state()==1)listen();},500L*++retries);
      return;
     }
     stop();Toast.makeText(a,"Hlas · "+(e==SpeechRecognizer.ERROR_NO_MATCH||e==SpeechRecognizer.ERROR_SPEECH_TIMEOUT?"nič som nezachytil":"rozpoznávanie zlyhalo ("+e+")")+". Ťukni na mikrofón.",Toast.LENGTH_SHORT).show();a.refreshVoice();}
    public void onPartialResults(Bundle b){if(!current())return;ArrayList<String> words=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(words!=null&&!words.isEmpty())partial=words.get(0);}
    public void onResults(Bundle b){if(!current())return;
     ArrayList<String> words=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);float[] scores=b.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES);
     cancelRecognition();partial="";a.field("orbState",0);
     if(words==null||words.isEmpty()||words.get(0).trim().isEmpty()){stop();return;}
     if(a.prefs.getBoolean("confirmVoice402",false)||(scores!=null&&scores.length>0&&scores[0]>=0&&scores[0]<0.55f)){
      EditText edit=new EditText(a);edit.setText(words.get(0));edit.setSelectAllOnFocus(false);
      AlertDialog dlg=new AlertDialog.Builder(a).setTitle("Správne som ťa počul?").setView(edit).setPositiveButton("Odoslať",(d,w)->submit(edit.getText().toString())).setNegativeButton("Zrušiť",(d,w)->stop()).create();dlg.setOnCancelListener(d->stop());dlg.show();
     }else submit(words.get(0));
    }
    public void onEvent(int e,Bundle b){}
   });
   Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,(boolean)a.field("sk")?"sk-SK":"en-US").putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true).putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,3);
   a.field("orbState",1);r.startListening(i);a.refreshVoice();
  }catch(Exception e){stop();a.runAction("startVoice");}
 }
 void submit(String q){
  if(!session||!foreground)return;
  q=q.trim();if(q.isEmpty()||Topic.norm(q).matches("(?:cerberus )?(?:stop|zastav|staci|ticho|prestan)")){a.stopAll();return;}
  String normalized=Topic.norm(q);
  if(normalized.matches("(?:(?:zapni|nastav|prepni na) )?(?:vision|modry rezim|blue mode|cerveny rezim|red mode)")||normalized.matches("(?:rezim |jadro )?(?:humanoid|mozog|orb|galaxia|dna|atom)")){
   session=false;ArrayList<String> spoken=new ArrayList<>();spoken.add(q);a.onActivityResult(11,Activity.RESULT_OK,new Intent().putStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS,spoken));return;
  }
  retries=0;awaitReply=true;a.runAction("sendMessage",q,true);a.refreshVoice();
 }
 final Runnable tick=new Runnable(){int previous=0;long idle=0;public void run(){
  if(!foreground)return;int s=state();
  if(session){
   if(s==3){idle=0;if(barge()&&!monitor&&listening==null&&SystemClock.elapsedRealtime()>retryMonitor)startMonitor();}
   else {releaseMonitor();if(s==2||s==1)idle=0;
    else if(s==0&&awaitReply){if(idle==0)idle=SystemClock.elapsedRealtime();if(SystemClock.elapsedRealtime()-idle>550){awaitReply=false;idle=0;listen();}}
   }
  }else idle=0;
  previous=s;handler.postDelayed(this,180);
 }};
 void releaseMonitor(){monitor=false;AudioRecord r=record;if(r!=null)try{r.stop();}catch(Exception ignored){}}
 void startMonitor(){
  if(monitorWarning)return;
  if(!AcousticEchoCanceler.isAvailable()||a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){warnMonitor();return;}
  monitor=true;int id=generation;
  listening=new Thread(()->{
   boolean started=false;AudioRecord r=null;AcousticEchoCanceler echo=null;
   try{
    int min=AudioRecord.getMinBufferSize(16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
    if(min<=0)return;
    r=new AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION,16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,6400));
    if(r.getState()!=AudioRecord.STATE_INITIALIZED)return;
    echo=AcousticEchoCanceler.create(r.getAudioSessionId());if(echo==null||echo.setEnabled(true)!=0||!echo.getEnabled())return;
    if(!monitor)return;record=r;r.startRecording();
    if(r.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)return;
    started=true;
    short[] samples=new short[320];int count=0,frames=0;
    while(monitor){int n=r.read(samples,0,samples.length);if(n<=0)break;
     double sum=0;for(int j=0;j<n;j++){double x=samples[j]/32768.0;sum+=x*x;}
     if(++frames>12){count=Math.sqrt(sum/n)>0.035?count+1:Math.max(0,count-2);if(count>=9){handler.post(()->{if(foreground&&session&&id==generation&&state()==3){stopSpeech();a.field("orbState",0);awaitReply=false;handler.postDelayed(()->{if(foreground&&session&&generation==id)listen();},200);}});break;}}
    }
   }catch(Exception ignored){}finally{if(!started&&monitor)handler.post(()->{if(id==generation)warnMonitor();});monitor=false;record=null;if(r!=null){try{r.stop();}catch(Exception ignored){}r.release();}if(echo!=null)echo.release();handler.post(()->{listening=null;retryMonitor=SystemClock.elapsedRealtime()+1500;});}
  },"Cerberus-echo");listening.start();
 }
}
