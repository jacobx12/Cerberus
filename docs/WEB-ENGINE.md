# Cerberus Web Engine

Modely NVIDIA, OpenRouter a ďalšie nemusia mať vlastnú vyhľadávaciu službu. Cerberus môže získať dôkazy cez samostatný nástroj a odovzdať ich modelu Úlohy. Tento engine je v 4.0.2 prvá rozšírená verzia, nie univerzálny vlastný index internetu.

## Vlastný SearXNG server

1. Nasaď vlastnú inštanciu podľa [oficiálneho návodu](https://docs.searxng.org/admin/installation.html). Môže bežať na PC/serveri, ktorý je z mobilu dostupný cez HTTPS. Chráň server a jeho limity, nevkladaj osobné kľúče do verejnej inštancie.
2. V settings.yml povoľ pod existujúcim kľúčom search formáty:
   ```yaml
   search:
     formats:
       - html
       - json
   ```
3. Na vlastnom serveri vyskúšaj `https://tvoj-server/search?q=NASA&format=json`. Ak nie je povolené JSON, API môže vrátiť 403. [Search API](https://docs.searxng.org/dev/search_api.html).
4. V aplikácii AI a kľúče → Cerberus Web Engine → zadaj HTTPS základnú adresu bez /search a stlač test. Úspešný výsledok uloží adresu do nastavení. Na odpovedanie vyber funkčný model Úlohy a jeho kľúč.

Výsledky môžu byť limitované upstream vyhľadávačmi. Čítanie odkazov bez Tavily: požiadavka používateľa na konkrétny článok cez Cerberus Reader; číta základný verejný statický HTML alebo text, nevykonáva JavaScript, nenasleduje presmerovanie. Nevstupuje do prihlásených účtov. Priame čítanie nemá platené API, ale spotrebúva internet a zvolený model má vlastné limity. Vyhľadávací server dostáva dopyty používateľa; používaj dôveryhodnú inštanciu. Vlastný index celého webu, viacstupňová verifikácia tvrdení a prehliadač s JavaScriptom nie sú zatiaľ implementované.

Voliteľný prepínač Hlbší prieskum po vyhľadávaní skúsi prečítať až dva nájdené články cez Tavily a doplní text do dôkazov s pôvodnými číslami zdrojov. Potrebuje uložený Tavily kľúč, môže čerpať ďalší kredit a zvyšuje čas odozvy. Pri zlyhaní sa zachovajú úryvky a stav čítania je v podrobnostiach.

## Mobilný režim 4.0.3

Prepínač Mobilný web má prednosť pred SearXNG, Tavily a Google API. Pri textovom webovom dopyte vynechá ďalšie roly a platené zálohy. Bežný chat, správy s fotkami a ďalšie funkcie sa riadia vlastnými nastaveniami. Podrž Web pre ručné hľadanie cez Google aj bez nastaveného API. Odkaz cez Zdieľať sa pripraví v koncepte.

MobileWeb.java súbežne sťahuje päť kanálov BBC cez HTTPS, ukladá ich na päť minút do RAM, triedi podľa dátumu vydania a filtruje články staršie ako sedem dní. Dátum vydania sa môže líšiť od dátumu udalosti. Zdroje sú v angličtine. Zameranie na BBC obmedzuje pokrytie aj nezávislé overovanie. Všeobecné vyhľadávanie využíva existujúce Search.search a posiela dopyt do DuckDuckGo a Wikipédie. Stránky vyžadujúce JavaScript alebo prihlásenie a presmerovania môžu zlyhať. Bez zhrnutia sa zobrazuje pôvodný jazyk. Zhrnutie odošle text a relevantný kontext do OpenRoutera. Pri chybe vráti pôvodné úryvky.

Lokálne testy používajú pripravené RSS vzorky. Na fyzickom telefóne over test správ, podržanie Web, zdieľanie odkazu pri studenom štarte aj otvorenom chate, výpadok siete a chýbajúci kľúč.
