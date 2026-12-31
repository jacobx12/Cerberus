package sk.jakub.cerber3d;
import java.util.*;
class GuideTest {
 static int n;
 static void check(boolean b){if(!b)throw new AssertionError(n);n++;}
 public static void main(String[] args){
 String[] values={"PIZZÉRIA v Nitre","Kaviareň","Apartmány","pneuservis","Holičstvo","stavebná firma","Reštaurácia","E-shop","fotograf","súkromná zbierka"};
 for(int i=0;i<values.length;i++){
 Knowledge g=Knowledge.find(values[i]);check(g==Knowledge.guides[i]);String plan=g.local("Demo","indigo");
 check(plan.contains("indigo"));check(plan.contains(g.action));check(plan.contains("images/hero.jpg"));check(plan.contains(g.check));check(g.system(0,"").contains(g.goal));check(g.system(1,"indigo").contains("indigo"));check(g.system(2,"").contains("corrected document"));
 }
 String h="<html lang='sk'><head><title>BRASA</title><meta name='viewport'><style>@media only screen{} button:focus{}</style></head><body><main><h1>BRASA</h1><a href='#menu'>Menu</a><img src='images/hero.jpg' alt='Pizza'><img src='images/detail.jpg' alt='Margherita'><section id='menu'></section></main></body></html>";
 String plan=Knowledge.guides[0].local("BRASA","");
 check(Knowledge.audit(h,"BRASA",plan).isEmpty());
 for(String s:new String[]{"lang=",":focus","<h1>BRASA","images/hero.jpg","images/detail.jpg","id=","alt=","<a "})check(!Knowledge.audit(h.replace(s,"!"),"BRASA",plan).isEmpty());
 check(!Knowledge.better(Arrays.asList("a","b"),Arrays.asList("c")));
 check(Knowledge.better(Arrays.asList("a","b"),Arrays.asList("b")));
 System.out.println(n+" checks passed");}}
