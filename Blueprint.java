package sk.jakub.cerber3d;
import java.util.*;
import java.util.regex.*;
class Blueprint {
 static String brief(String name,String description,String type){
 String s=(name+" "+description+" "+type).toLowerCase(Locale.ROOT);
 String direction;
 if(s.contains("pizz")||s.contains("pizzu")||s.contains("pizzer"))direction="Pizzeria. Cieľ je vybrať pizzu a objednať. Ak zákazník neurčil inak, použi smer BRASA: celoplošný detail pizze pri peci, voľné tmavé miesto vľavo pre krátky krémový serifový nadpis s kurzívou, výrazné paradajkové CTA, pod tým svetlé menu. Jednotný pohľad zhora na samostatné pizze. Na mobile ponechaj viditeľnú pizzu aj objednávku. Ceny, alergény a zloženie len podľa podkladov.";
 else if(s.matches("(?s).*(reštaur|restaur|kaviare|bistro|cukráre).*"))direction="Gastronómia. Hlavná fotografia signature jedla, detail surovín, priestor. Dostupné menu a rezervácia s minimom krokov.";
 else if(s.matches("(?s).*(autoservis|pneuservis|autodiel).*"))direction="Autoservis. Skutočná dielňa, technik pri práci a detail opravy. Priorita je služba, termín a kontakt. Typografia inšpirovaná technickými manuálmi.";
 else direction="Odvoď odvetvie, hlavný motív a najdôležitejšiu akciu z konkrétneho zadania. Nepouži generickú šablónu.";
 return "Projekt: "+name+"\nTyp: "+type+"\nZadanie klienta: "+description+"\nVýchodisko podriadené zadaniu klienta: "+direction;
 }
 static final String plan="Si kreatívny riaditeľ a produktový dizajnér. Po slovensky napíš stručný pracovný plán do 220 slov, bez kódu. Uveď cieľ zákazníka, dva odlišné vizuálne smery a výber jedného s dôvodom, konkrétne farby a typografiu, poradie sekcií, krátky titulok a hlavnú akciu, rozloženie na mobile. Pre každú fotografiu daj názov súboru v tvare images/nazov.jpg, kompozíciu, svetlo a pomer strán. Rozlíš dodané fakty, chýbajúce podklady a funkcie vyžadujúce backend. Stanov tri konkrétne skúšky výsledku. Neber farby aplikácie ako zadanie pre web.";
 static final String build="Implement the client's approved plan as one complete responsive HTML5 document. Return only <!doctype html> through </html>, with lang, title, viewport, semantic main, one h1, embedded CSS including mobile media queries and embedded JS where useful. Follow the brand rather than a dashboard template. Use Slovak unless requested otherwise. Real navigation, keyboard focus, readable contrast and working local interactions. No external scripts, tracking, remote resources, network requests or real transactions. Use only relative images/*.jpg paths in img elements with useful alt text, styled fallback when missing. Do not invent contacts, prices, reviews or opening hours. Identify demos and unconnected actions honestly. Include no technical commentary in the page.";
 static List<String> audit(String html){
 String h=html.toLowerCase(Locale.ROOT);ArrayList<String> errors=new ArrayList<>();
 if(!h.contains("<html")||!h.contains("</html>")||!h.contains("</body>"))errors.add("Neúplný HTML dokument");
 if(!h.contains("viewport"))errors.add("Chýba mobilný viewport");
 if(!h.contains("<title")||!h.contains("<h1"))errors.add("Chýba titulok alebo H1");
 if(!h.contains("@media"))errors.add("Chýba CSS pre mobil");
 if(!h.contains("<main"))errors.add("Chýba hlavný obsah main");
 Matcher imgs=Pattern.compile("(?is)<img\\b[^>]*>").matcher(h);
 while(imgs.find())if(!imgs.group().matches("(?s).*\\balt\\s*=.*")){errors.add("Obrázok bez alt");break;}
 Matcher anchors=Pattern.compile("(?i)href\\s*=\\s*['\"]#([^'\"]*)['\"]").matcher(h);
 while(anchors.find()){String id=anchors.group(1);if(id.isEmpty()||!Pattern.compile("\\bid\\s*=\\s*['\"]"+Pattern.quote(id)+"['\"]").matcher(h).find()){errors.add("Odkaz bez cieľa #"+id);break;}}
 if(h.contains("lorem ipsum"))errors.add("Výplňový text");
 return errors;
 }
 static String html(String r){
 String lower=r.toLowerCase(Locale.ROOT);int i=lower.indexOf("<!doctype"),end=lower.lastIndexOf("</html>");if(i<0)i=lower.indexOf("<html");
 if(i<0||end<i)throw new IllegalArgumentException("Neúplný HTML výstup. Skús stručnejšie zadanie.");
 return r.substring(i,end+7);
 }
}
