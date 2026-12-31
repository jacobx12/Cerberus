package sk.jakub.cerber3d;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;
final class Knowledge {
 final String title,keywords,goal,look,action,sequence,hero,detail,missing,check;
 Knowledge(String t,String k,String g,String l,String a,String s,String h,String d,String m,String c){
 title=t;keywords=k;goal=g;look=l;action=a;sequence=s;hero=h;detail=d;missing=m;check=c;}
 static final Knowledge[] guides={
 new Knowledge("Pizzeria","pizz|piceria|neapolsk","Vybrať pizzu a začať objednávku","Tmavý kameň #151311, smotanová #FFF6E7, paradajková #C82518. Veľký serif s kurzívou a striedme bezpätkové menu.","Pozrieť pizze","Detail pri peci → kategórie menu → zloženie a výber → spôsob prevzatia","Detail nepravidelného okraja a čerstvej bazalky na lopate vpravo, teplé bočné svetlo, ľavá tretina tmavá","Pizza zhora na svetlom kameni, rozptýlené denné svetlo, rovnaká mierka každého druhu","Ceny, alergény, spôsob doručenia a napojenie pokladne","Po filtrovaní a návrate na všetky pizze sa obnoví celé menu. Mobilný orez zachová okraj aj bazalku."),
 new Knowledge("Kaviareň","kaviaren|kava|coffee|cafe|cukrar","Nájsť ponuku a naplánovať návštevu","Orech #36271D, papier #F8EFDC, olivová #485633. Jemný serif a otvorená sadzba.","Pozrieť ponuku","Atmosféra → nápoje a dezerty → otváracie hodiny → cesta","Šálka pri okne, mäkké ranné protisvetlo, pokojný stôl naľavo","Prúd mlieka v espresse zhora, prirodzené tiene","Aktuálna ponuka, hodiny a adresa","Návštevník nájde hodiny aj adresu bez otvorenia galérie."),
 new Knowledge("Ubytovanie","hotel|penzion|apartman|ubytov|chata|resort","Porovnať pobyty a zistiť dostupnosť","Ľan #F6F1E7, les #173F34, bronz #845B38. Pokojná typografia, široké horizontálne fotografie.","Porovnať izby","Poloha → izby a kapacita → vybavenie → dopyt","Výhľad cez otvorené okno izby, ranné svetlo bez HDR, rovné zvislice","Detail postele a textílií pri okne v mäkkom svetle","Kapacita, ceny, podmienky a rezervačný systém","Prepnutie izby zmení údaje v dopyte. Bez servera nesľubuj potvrdený termín."),
 new Knowledge("Autoservis","autoservis|pneuservis|autodiel|oprava aut|auto servis","Vybrať opravu a požiadať o termín","Grafit #141B22, ľadová #F4F7FA, oranžová #EE6618 na tmavom podklade. Úzke tučné nadpisy a číselné štítky.","Vybrať službu","Dielňa → služby podľa problému → postup → dopyt","Skutočná dielňa, technik pri zdviháku vpravo, chladné bočné svetlo","Detail náradia pri oprave, čistá kompozícia a jasná textúra kovu","Rozsah služieb, kontakt a dostupné termíny","Zvolená služba sa prenesie do formulára. Termín je len žiadosť."),
 new Knowledge("Salón a barber","barber|holic|kader|kozmetik|salon|beauty","Porovnať služby a vybrať termín","Atrament #191716, teplá biela #FFF8EE, meď #A76A40. Portrétny vizuál, veľkorysé medzery.","Vybrať službu","Výsledok práce → cenník s trvaním → tím → rezervácia","Portrét zboku v mäkkom svetle, neutrálne pozadie s priestorom pre text","Detail rúk pri práci v prirodzenom svetle","Fotky so súhlasom, cenník, trvanie a kalendár","Na mobile je pri každej službe čitateľná cena aj trvanie, ak boli dodané."),
 new Knowledge("Stavby a remeslá","stavebn|stavby|rekonstruk|remes|elektrik|elektro|strech|stolar","Posúdiť prácu a vyžiadať ponuku","Betón #E7E5DF, uhlie #202322, petrolej #135750. Racionálny raster a pevná sadzba.","Pozrieť realizácie","Výsledok → realizácie → postup → nezáväzný dopyt","Dokončený objekt v bočnom podvečernom svetle, presná perspektíva","Detail povrchu a spoja, bočné svetlo na štruktúru","Skutočné realizácie, región a kontakt","Dopyt zachová typ zákazky. Nevymýšľaj referencie ani certifikáty."),
 new Knowledge("Reštaurácia","restaur|bistro|gastro|jedalen|burger|sushi","Vybrať jedlo a kontaktovať prevádzku","Slonovina #FFF8EA, vínová #702438, grafit #241D1B. Menu ako čitateľná redakčná sadzba.","Pozrieť menu","Hlavné jedlo → menu → atmosféra → kontakt","Typické jedlo z uhla 45 stupňov, svetlo zboku, priestor na titulok","Interiér so stolovaním, prirodzené večerné svetlo","Menu, alergény, ceny a rezervácie","Menu je textové, čitateľné bez sťahovania PDF."),
 new Knowledge("E-shop","e-shop|eshop|obchod|predaj|shop","Porovnať výrobky a upraviť košík","Papier #FAFAF7, atrament #17202A, modrá #164FC0. Presné zarovnanie cien a jednotné proporcie produktov.","Prezrieť produkty","Použitie → filter → varianty → košík","Produkt v reálnom prostredí vpravo, čisté denné svetlo","Produkt spredu na neutrálnej ploche, rovnaké tiene a mierka","Katalóg, ceny, sklad, doprava a platby","Zmena množstva prepočíta súčet. Odstránenie poslednej položky zobrazí prázdny košík."),
 new Knowledge("Portfólio","portfolio|fotograf|architekt|designer|grafik","Ukázať prácu a získať relevantný dopyt","Biela #FCFBF8 a čierna #171717. Asymetrické kompozície, stručné titulky a veľké reprodukcie.","Pozrieť projekty","Vybrané dielo → galéria → proces → spolupráca","Dominantná ukážka diela v prirodzenom svetle bez prekrytia podstatnej časti","Detail materiálu alebo postupu v mäkkom osvetlení","Autorizované ukážky, popisy a kontakt","Galériu možno zavrieť klávesom Escape a fokus sa vráti na položku."),
 new Knowledge("Vlastné zadanie","","Urči, čo chce návštevník dosiahnuť","Vyber farby a typografiu podľa zákazníka. Uprednostni jasnú hierarchiu a čitateľnosť.","Zistiť viac","Hlavný prínos → konkrétna ukážka → ďalší krok","Ukážka výsledku v reálnom prostredí, svetlo zboku, čistá plocha na text","Detail podstatnej vlastnosti v mäkkom svetle","Potvrdené údaje o ponuke, podklady a kontakt","Prejdi hlavnú úlohu od začiatku po výsledok iba klávesnicou.")
 };
 static String norm(String x){return Normalizer.normalize(x,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);}
 static Knowledge find(String input){String s=norm(input);for(Knowledge g:guides)if(g.keywords.isEmpty()||Pattern.compile("\\b(?:"+g.keywords+")").matcher(s).find())return g;return guides[guides.length-1];}
 String local(String brand,String note){
 return brand+"  /  "+title+"\n\nCIEĽ\n"+goal+". Príklad hlavnej akcie: „"+action+"“.\n\nVIZUÁLNY SMER\n"+look+"\n\nPORADIE\n"+sequence+"\n\nFOTOGRAFIE NA DOPLNENIE\nimages/hero.jpg · 16:9 · "+hero+".\nimages/detail.jpg · 1:1 · "+detail+".\n\nMOBIL\nPri 360 px daj titulok a akciu nad fotografiu. Ovládanie aspoň 44 px, bez vodorovného posunu.\n\nOVERIŤ S KLIENTOM\n"+missing+".\n\nSKÚŠKA\n"+check+(note.isEmpty()?"":"\n\nPREFERENCIE\n"+note);
 }
 String system(int mode,String note){
 String common="\nPriorita: výslovné zadanie klienta a schválený plán majú prednosť pred príkladmi. Vzor slúži iba na dizajn. Chýbajúce fakty neodhaduj. Pre hru alebo kalkulačku uprednostni ovládanie a funkčnosť pred predajnou stránkou.\n";
 String examples="\nUkážka pre odvetvie "+title+": "+goal+". Namiesto všeobecného 'Vitajte na našej stránke' pomenuj konkrétny prínos a ponúkni jednu akciu, napríklad „"+action+"“. "+sequence+". "+look+" Fotografia: "+hero+". Over: "+check;
 String rules="\nUse the exact brand name in visible text. Link every action to a real section or handler. Include all planned image paths as img src with meaningful alt. Provide a usable layout without photos. Use fluid sizing, visible :focus-visible styles, labels on form controls. No fake submission confirmation. Test target widths 360 and 1280. Avoid repeated generic cards. Preserve working features when fixing errors.";
 return (mode==0?Blueprint.plan:Blueprint.build+rules)+common+(mode==2?"Return the full corrected document, preserve approved text and visual identity.":examples)+(note.isEmpty()?"":"\nPoužívateľská preferencia pre toto odvetvie: "+note);
 }
 static List<String> audit(String html,String brand,String plan){
 List<String> issues=Blueprint.audit(html);
 String dom=html.replaceAll("(?is)<!--.*?-->|<(script|style|head)\\b[^>]*>.*?</\\1>"," ");
 String plain=dom.replaceAll("<[^>]+>"," ").replace("&amp;","&").replace("&nbsp;"," ").replaceAll("\\s+"," ");
 if(!norm(plain).contains(norm(brand).trim()))issues.add("Značka chýba vo viditeľnom texte");
 if(!html.matches("(?is).*<html\\b[^>]*\\slang\\s*=.*"))issues.add("Chýba jazyk dokumentu");
 if(!html.contains(":focus"))issues.add("Chýba štýl fokusu klávesnice");
 if(!dom.matches("(?is).*<(a|button|input|select)\\b.*"))issues.add("Chýba ovládanie alebo odkaz");
 Matcher m=Pattern.compile("images/[a-zA-Z0-9_./-]+\\.(?:jpg|jpeg|png|webp)").matcher(plan);
 Set<String> seen=new LinkedHashSet<>();
 while(m.find()&&seen.size()<20){String path=m.group();if(seen.add(path)&&!Pattern.compile("(?i)<img\\b[^>]*\\ssrc\\s*=\\s*['\"]"+Pattern.quote(path)+"['\"]").matcher(dom).find())issues.add("Chýba odkaz na "+path);}
 return issues;
 }
 static boolean better(List<String> before,List<String> after){return before.size()>after.size()&&before.containsAll(after);}
}
