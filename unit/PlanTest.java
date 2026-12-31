package sk.jakub.cerber3d;
class PlanTest {
 public static void main(String[] args){
 assert Blueprint.brief("BRASA","pizzeria","Web").contains("paradajkové");
 assert Blueprint.brief("Motors","autoservis","Web").contains("technik");
 assert !Blueprint.brief("Hotel","luxus","Web").contains("pizzu");
 String h="<html><title>A</title><meta name='viewport'><style>@media only screen{}</style><body><main><h1>A</h1><a href='#menu'>Menu</a><img alt='Pizza'><section id='menu'></section></main></body></html>";
 assert Blueprint.html("~~~html"+h+"~~~").equals(h);
 assert Blueprint.audit(h).isEmpty();
 for(String s:new String[]{"viewport","@media","alt","title","h1","main","</body>","id="})assert !Blueprint.audit(h.replace(s,"X")).isEmpty():s;
 try{Blueprint.html("no html");throw new Error();}catch(IllegalArgumentException ok){}
 System.out.println("14 checks OK");}}
