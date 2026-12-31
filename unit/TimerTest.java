package sk.jakub.cerber3d;
class TimerTest {
 public static void main(String[] args){
 TimerState s=new TimerState(1000);
 assert s.live(1000).startsWith("00:00");
 assert !s.live(15999).contains("čakám");
 assert s.live(16000).contains("čakám");
 s.step("NVIDIA",17000);
 assert !s.live(18000).contains("čakám");
 assert s.detail(18000).contains("00:16");
 assert s.detail(18000).contains("00:01  NVIDIA");
 assert s.live(62000).startsWith("01:01");
 s.stopped=true;s.step("Late",70000);
 assert !s.detail(70000).contains("Late");
 assert TimerState.diagnostic("timeout").contains("Vypršal");
 assert TimerState.diagnostic("503").contains("nedostupná");
 assert TimerState.diagnostic("unknownhost").contains("sieť");
 assert TimerState.diagnostic("401").isEmpty();
 System.out.println("Timer 12 OK");
 }}
