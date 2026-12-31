# Stav projektu a architektúra

## Cieľ

CERBERUS je modulárny hovoriaci AI asistent s vlastnou identitou, pamäťou, nástrojmi, výberom modelov a možnosťou postupne vytvárať profesionálne digitálne výstupy. Dlhodobý cieľ: ovládanie mobilu a prepojenie s Windows, tvorba webov, programovanie, práca s dokumentmi a vizuálny dohľad nad výsledkom.

Vizuál: tmavé pozadie, sýta červená, animované jadro, možnosť výberu modelu a farebnej témy, moderný prehľadný chat a nastavenia bez duplicitných položiek. Používateľ má preferenciu konverzácie, kde odpovede tvoria ucelenú správu a technické podrobnosti sa dajú rozbaliť.

## Mapa kódu

| Súbor | Zodpovednosť |
|---|---|
| MainActivity.java | Nadstavba obrazovky, jadro, integrácia pôvodnej aktivity |
| Cloud.java | Animácie jadra a 3D zobrazenie |
| Panel.java, Chat.java | Rozhranie, chat, navigácia a nastavenia |
| Models.java, ModelBatch.java | Poskytovatelia, modely, jednotlivé a hromadné testy |
| Online.java | Smerovanie webových otázok, Google Search, spolupráca rolí, zdroje |
| Tavily.java, WebEngine.java, Vault.java | Tavily, čítanie stránok, odovzdanie dôkazov modelu, uloženie kľúča Android Keystore |
| Topic.java, Research.java, Team.java, SearchData.java | Kontext, dátumy, vyhľadávací dopyt, dôkazy a roly |
| Work.java, TimerState.java, Flow.java | Priebeh, stop, čas, API volania, chyby a odpovede |
| Cerebro.java, Blueprint.java, Knowledge.java | Základy znalostí, projektového plánovania a webových návrhov |
| patch/Patch.java, patch/run | Úprava binárnej časti pôvodného APK a integrácia nadstavby |
| stub/ | Rozhrania pre kompiláciu, simulované grafické kontroly |
| unit/ | Lokálne simulačné testy a regresie |

Tok webovej otázky: Online.route → Topic/Research → Tavily alebo Google → WebEngine/Work.invoke → model Úlohy → voliteľné analytické roly → Work.deliver → chat. Pôvodná binárna časť obsahuje ďalšiu komunikáciu/API/ovládanie. Patch napája nové metódy na pôvodné callbacky; pri zásahu do nich over registráciu, typy a DEX.

## Verzia 4.0.2

- LiveVoice.java: hlasová relácia v popredí s Android SpeechRecognizer, čiastkový prepis, potvrdenie nízkej dôvery, STOP, voliteľné skúšobné prerušenie cez AudioRecord/AEC. Neukladá PCM. Zvuk môže spracúvať rozpoznávacia služba telefónu. Nepoužíva nepretržité STT na pozadí. Pri chybe/nedostupnosti skúsiť pôvodný hlasový režim.
- Work.launch registruje úlohu pred spustením vlákna, aby okamžitý STOP zahodil aj výsledok ešte nezačatej úlohy; neskorý TTS callback nesmie resetovať stav mikrofónu/úlohy.
- WebIndex.java: HTTPS SearXNG JSON hľadanie, filtrovanie, časové limity, zdroje, žiadny extra kľúč modelu. PageReader.java: priamy verejný HTML/text reader, bez skriptov, bez presmerovaní a prihlásenia; nepodporuje plnú vykreslenú JS stránku, PDF a paywall. Obsah webov je nedôveryhodný vstup; používateľ explicitne vyberá článok. Čítanie môže zlyhať pre zmeny stránok, ochrany alebo kódovanie.
- Testy Engine402Test pokrývajú preklepy, kontext, URL, filtrovanie JSON a základné čítanie; nepokrývajú živý SearXNG, TTS, mikrofón ani Xiaomi.
- Manuálna regresia na telefóne: spusti hlas, počkaj na prirodzený koniec, nechaj odpovedať, skús prerušiť mikrofónom, STOP počas reči/čakania/počúvania. Zapni experimentálne AEC a skontroluj vlastný hlas aj falošné spúšťanie reproduktorom. Vyskúšaj chybný prepis, pozastavenie aplikácie, návrat, zmenu chatu a odmietnutie povolenia. Over „najnvosie spravy usa a kuba“, „najdi na internete“, čítaj zdroj a výpadok všetkých služieb. Pokiaľ niečo zlyhá, zaznamenaj verziu a stav, nevkladaj API kľúč do logu.

## Predchádzajúce zlepšenia a obmedzenia

- Priebeh meria operačný čas a aktuálnu etapu. Upozornenie pri 15 s čakania, 30 s limit pre modelové volania via Work.invoke. Nie každý HTTP vyhľadávací request má rovnaký limit. Zastavenie zahodí neskorý výsledok; už odoslaný request môže bežať a byť účtovaný.
- Google Search test nevyžaduje zmenu výberu vyhľadávacieho modelu. Test vybraného modelu je samostatný chat test.
- Pri zlyhaní modelu Úlohy po Tavily možno použiť OpenRouter Free, ak je záloha povolená, má uložený kľúč a prepínač retry401 je zapnutý. Kontext a získané dôkazy sa posielajú záložnému poskytovateľovi.
- Kontext a webové pokračovanie v 4.0.0 využívajú pravidlá, posledné správy a webovú odpoveď. Nejde ešte o všeobecnú sémantickú pamäť ani úplne spoľahlivý agentový systém.
- Analýza, kontrola a zhrnutie sú voliteľné doplnkové roly. Výstupy môžu spotrebovať ďalšie požiadavky. Kontrolný model nie je náhrada nezávislého overenia dôkazov.
- Ceny, dostupnosť a limity modelov sa menia. Katalóg načítaj zo služby a testuj s vlastným kľúčom. Samotné modely bez nástroja na prehľadávanie webu nesmú predstierať aktuálne výsledky.
- Pokročilé vizuálne hodnotenie, profesionálne fotografie, automatizácia mobilu/PC a dlhodobá spoločná pamäť sú rozvojové ciele; neoznačovať ako hotové.
- Neboli k dispozícii živé API kľúče ani Android zariadenie na automatizované end-to-end overenie. APK je testovací build, nie potvrdenie všetkých funkcií v praxi.

## Najdôležitejšie regresie

| Vstup / situácia | Očakávané správanie |
|---|---|
| Webové správy → „čítať ďalej“ / „pokračuje ďalej“ | Rovnaká téma, nové hľadanie podľa potreby |
| Správy o USA a Kube → „čo sa stalo 29“ | Dátum odvodiť zo skutočného kontextu alebo si vyžiadať spresnenie |
| „ja myslim 29.12 2026 usa a trump a cuba“ | Znovu hľadať s presným dátumom, nie historické SNP 1944 |
| „Prečítaj zdroj 2“ | Výber druhého reálneho zdroja, ak ešte existuje |
| Nová téma alebo izolovaný chat | Neprenášať nesúvisiaci kontext |
| „Napíš báseň“ / „bez webu“ | Bez automatického webu, ak používateľ web nežiada |
| Chýba Google, vybraný OpenRouter/NVIDIA | Test príslušného modelu funguje nezávisle |
| Model 402, 429, 404 | Správna diagnostika, ukončenie dávky pri limite |
| Zastaviť počas odpovede | Neskorá odpoveď nesmie prepísať novú požiadavku |
| Model úloh zlyhá po úspešnom vyhľadaní | Zachovať dôkazy; záloha len podľa nastavení |
| Aktualizácia APK | Rovnaký package a podpis, vyšší versionCode, zachované dáta |

## Odporúčané ďalšie etapy

1. Zariadenie: reálne overiť audio, stabilitu časovača, ukončenie a návrat do chatu, zmenu chatu a prepnutie modelu. Doplniť testy reálneho Work namiesto jeho simulácie.
2. Zámer: sémantická klasifikácia a návrh samostatného vyhľadávacieho dopytu so štruktúrovaným výstupom, časovým kontextom a validáciou.
3. Výskum: kontrola relevantnosti, dátumov, nezávislých zdrojov a tvrdení. Jednotný výstup namiesto opakovania.
4. Pamäť: pre-chat uloženie témy, dôkazov, súhrnu a rozpracovaných úloh. Izolácia chatov, možnosť vymazania a kontrola citlivých údajov.
5. CEREBRO: rozširovať odborné znalostné postupy, referenčné webové návrhy, automatické testy a overiteľnú kvalitu.
6. Creative Studio: plán, vizuál, obsah, implementácia, mobilná kontrola, náhľad, funkčné testy, opravy a export. Cieľ profesionálnej úrovne, napríklad samostatná vizuálna identita pizzerie.
7. Mobilný a desktopový agent: bezpečné párovanie, explicitné oprávnenia, kontrola akcií a záznam práce.

Presné čísla budúcich verzií nech vychádzajú zo skutočne dokončených zmien a výsledkov.
