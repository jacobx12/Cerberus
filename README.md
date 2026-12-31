# Cerberus

Hlasový AI asistent pre Android so slovenským rozhraním. Verzia **4.0.3** podporuje spoločnú prácu viacerých modelov, vyhľadávanie cez Tavily a Google Search a sledovanie času jednotlivých úloh.

## Inštalácia

[Stiahnuť testovacie APK 4.0.3](https://raw.githubusercontent.com/jacobx12/Cerberus/main/apk/Cerberus-4.0.3-3D.apk) · [SHA-256](SHA256SUMS)

Android 8 alebo novší. Balík `sk.jakub.cerber3d`, kód verzie 33. APK má testovací podpis. Na aktualizáciu existujúcej inštalácie je potrebný rovnaký podpis.

V nastaveniach **AI a kľúče** zadaj vlastné prístupy. Test modelu overuje chat. Google Search a Tavily majú samostatné testy. Volania môžu čerpať kredit. Voliteľná záloha pošle otázku, kontext a výsledky Tavily do OpenRoutera. Zastavenie zahodí odpoveď, poskytovateľ môže už prijaté volanie účtovať. Čitateľnú zálohu kľúčov nezverejňuj.

## Mobilný web bez PC

V AI a kľúče zapni Mobilný web a otestuj správy. Predvolene je vypnutý kvôli zachovaniu nastavení. Po zapnutí majú textové webové otázky samostatnú cestu. Správy sa filtrujú priamo v telefóne z piatich kanálov BBC. Všeobecné pojmy spracúva DuckDuckGo Instant Answer a Wikipédia. Anglické zdroje nemusia zodpovedať slovenským kľúčovým slovám. Úryvky sú dostupné bez kľúča. Voliteľné zhrnutie používa iba openrouter/free s vlastným kľúčom. Nastavenia bežného chatu a obrázkov zostávajú samostatné.

Podrž Web v chate, potvrď dopyt pre Google a v prehliadači zdieľaj vybraný verejný článok do Cerberusu. Odkaz sa vloží do konceptu. Pred odoslaním ho skontroluj. V mobilnom režime číta článok priamo telefón. Google vyžaduje ručný výber odkazu.

## Live Voice a Web Engine (4.0.3)

- Mikrofón otvorí hlasovú reláciu v aplikácii. Po odpovedi sa automaticky vráti k počúvaniu; STOP ukončí reláciu, hlas aj čakajúcu úlohu. Ťuknutie na mikrofón pri odpovedi preruší reč a začne nový vstup. Pri nízkej dostupnej dôvere zobrazuje kontrolu prepisu; všetky prepisy možno kontrolovať prepínačom.
- Hlas a jazyk: vypnuteľný Live Voice, voliteľné auto-prerušenie hlasom (experimentálne, iba v popredí, vyžaduje funkčné AEC), voliteľné potvrdenie prepisu. Keď SpeechRecognizer nie je dostupný, využije sa pôvodný systémový dialóg. Android rozpoznávač rozhoduje, kedy je výpoveď skončená. Pri prerušení ozvenou sa začiatok vety môže stratiť.
- AI a kľúče: existujúce Tavily a Google, voliteľná vlastná HTTPS inštancia SearXNG s JSON API (test pred uložením), priame čítanie verejného textu/HTML bez Tavily kľúča. SearXNG získa úryvky, zvolený model Úlohy ich vyhodnotí. Povedz „prečítaj zdroj 1“ alebo pošli verejnú HTTPS adresu a žiadosť o prečítanie.
- SearXNG je metavyhľadávač, nie súčasť APK. Vyžaduje nasadený server; bez neho sú k dispozícii doterajšie vyhľadávacie služby. [Nastavenie SearXNG](docs/WEB-ENGINE.md).
- Opravené preklepy a vety typu „nájdi na internete“ – zachovajú predchádzajúcu tému, prípadne si vypýtajú jej spresnenie. Aktuálne otázky nemajú potichu prejsť na obyčajný model bez vyhľadávania.

## Zostavenie

Tento repozitár obsahuje zdroje rozšírení, úpravy DEX a testy. Pôvodná časť aplikácie vyžaduje lokálny binárny vstup. Zostavenie bolo overené na Linuxe s Bash, Python 3, unzip a JDK 21.

1. Vlož vlastnú kópiu pôvodného APK do `upload/Cerberus-3.2.apk`. SHA-256 vstupu je `3188465637c2be40246ffdfb24230f185dabc906a8be5440f59aa254ccf0c89c`.
2. Priprav JDK v `tc/jdk` a Android SDK v `tc/sdk` s platformou 34 a Build Tools 34.0.0. Môžeš použiť symbolické odkazy. Pridaj JDK do PATH.
3. Do `tc/jars` vlož gson-2.10.jar, smali-dexlib2-3.0.3.jar, guava-31.1-jre.jar, failureaccess-1.0.1.jar a jsr305-3.0.2.jar.
4. Spusti `bash tests.sh`. Testy používajú lokálne simulácie. Živé API a správanie Androidu vyžadujú samostatné overenie.
5. Nastav premennú CERBERUS_STORE na cestu k vlastnému podpisovému úložisku s jedným kľúčom a CERBERUS_PASSWORD na heslo. Spusti `bash build.sh`. Výsledok bude v `dist/`.

[História zmien](CHANGELOG.md) · [Plán vývoja](ROADMAP.md)

## Pre ďalšieho vývojára

- [Kompletné pokyny pre vývoj (AGENTS.md)](AGENTS.md)
- [Architektúra, známe chyby a regresné scenáre](docs/DEVELOPMENT.md)
- [Automatizované zostavenie, súkromné vstupy a správa podpisu](docs/BUILD.md)
- [GitHub Actions](https://github.com/jacobx12/Cerberus/actions)

Automatická inštalácia nástrojov: `bash scripts/setup-toolchain.sh`. Verzie závislostí sú overované cez `dependencies.sha256`. Verejný repozitár neobsahuje pôvodný APK 3.2 ani podpisový kľúč, preto bez ich súkromnej konfigurácie prebehne iba testovacia časť CI.
