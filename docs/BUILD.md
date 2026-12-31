# Zostavenie, testy a aktualizácie Androidu

## Východisková verzia 4.0.2

- Package: sk.jakub.cerber3d
- versionName: 4.0.2
- versionCode: 32
- Android min API 26, compile/target API 34
- Overený podpisový certifikát SHA-256: d7386dbfc527fbeb368a16f2f57cffc4173ef96449a8fd0752512f1114650914
- Publikované APK: apk/Cerberus-4.0.2-3D.apk, jeho kontrolný súčet je v SHA256SUMS.

Projekt nie je úplný pôvodný Android/Gradle projekt. Obsahuje dostupný Java kód nadstavby, rozhrania pre pôvodný DEX, patch pôvodného DEX a zostavovacie skripty. Pôvodný APK 3.2 obsahuje zvyšné triedy, manifest a zdroje, ktoré nie je možné zostaviť z týchto Java súborov samostatne. Súbory v stub/ sú rozhrania na kompiláciu, nie plnohodnotná implementácia API.

## Súkromné vstupy, ktoré v GitHube nie sú

| Vstup | Umiestnenie alebo názov | Účel |
|---|---|---|
| Pôvodný APK 3.2 | upload/Cerberus-3.2.apk | Vstup pre patch DEX a zdroje Androidu |
| Podpisové úložisko | CERBERUS_STORE | Podpis nového APK |
| Heslo | CERBERUS_PASSWORD | Prístup k podpisovému úložisku |

Presný SHA-256 pôvodného APK: `3188465637c2be40246ffdfb24230f185dabc906a8be5440f59aa254ccf0c89c`.
Publikovaný APK 4.0.2 sa nesmie zameniť za pôvodný APK 3.2. Patch obsahuje adresy pôvodných inštrukcií a kontroluje konkrétny vstup. Pôvodný APK nebol zverejnený. Získaj verifikovanú súkromnú kópiu od vlastníka projektu. Ak chýba, testy a vývoj nadstavby sú možné, kompletné zostavenie je blokované.

API kľúče používateľov na zostavenie netreba. Zakladateľ musí uchovať pôvodný podpisový kľúč v bezpečnej súkromnej zálohe. Ak zostavíš APK s iným kľúčom, Android ho nepovolí ako aktualizáciu existujúcej aplikácie.

## Lokálne zostavenie (Linux alebo WSL)

Nainštaluj JDK 21, Android SDK command-line tools, Python 3, Bash, curl, unzip a coreutils. Priprav JAVA_HOME, ANDROID_SDK_ROOT (alebo ANDROID_HOME) a PATH. Licencie SDK prijmi podľa podmienok dodávateľa.

```bash
bash scripts/setup-toolchain.sh
bash tests.sh
```

Setup používa Android platformu 34, Build Tools 34.0.0, Gson 2.10, smali-dexlib2 3.0.3, Guava 31.1-jre, failureaccess 1.0.1, jsr305 3.0.2. Súbory s pevnou verziou sa overujú cez dependencies.sha256. Pri rozdielnom súčte skontroluj pôvod závislosti, nemeň automaticky očakávaný súčet.

Polož súkromný vstup APK do upload/. Nastav CERBERUS_STORE a CERBERUS_PASSWORD súkromným spôsobom vo svojom prostredí (nepíš ich do shell history ani do súborov Git). Potom:

```bash
bash build.sh
tc/sdk/build-tools/34.0.0/apksigner verify --print-certs dist/Cerberus-4.0.2-3D.apk
```

Výsledok je v dist/. Zostavenie s rovnakým podpisom bolo overené v pracovnom prostredí. SHA-256 výsledného APK sa môže pri opakovanom zostavení zmeniť v dôsledku metadát archívu; kompatibilitu podpisu posudzuj podľa certifikátu, názvu balíka a versionCode.

## GitHub Actions

Workflow .github/workflows/android.yml:
- Push do main a pull request spustia lokálne simulačné testy Java a kontrolu zverejneného APK.
- Push do main spustí aj podpísaný build, ak sú nakonfigurované všetky tri súkromné vstupy.
- Bez súkromných vstupov sa na push preskočí podpisovanie s informačnou poznámkou. Pri ručnom spustení cez Run workflow z main chýbajúce vstupy vyvolajú chybu. Build je zámerne vypnutý pri pull requestoch.
- Výstup podpísaného buildu je artefakt cerberus-android v príslušnom behu Actions. Workflow automaticky neprepíše verejné APK ani nevydáva Release.
- Certifikát buildu sa musí zhodovať s certifikátom aktuálne publikovaného APK.

V Settings → Secrets and variables → Actions → New repository secret musí vlastník súkromne nastaviť:

| Secret | Obsah |
|---|---|
| CERBERUS_BASE_APK_URL | Súkromná HTTPS adresa na stiahnutie pôvodného APK 3.2. Môže ísť o časovo obmedzený podpísaný odkaz na súkromné úložisko. |
| CERBERUS_KEYSTORE_BASE64 | Base64 pôvodného úložiska s podpisovým kľúčom (len ak sa zmestí do limitu GitHub secret). |
| CERBERUS_PASSWORD | Heslo podpisového úložiska. |

Súbory a heslá sa v logoch nesmú zobrazovať. Podpisovanie je určené výlučne pre dôveryhodný kód vo vetve main; pred povolením automatického podpisovania skontroluj oprávnenia zápisu do main a workflow. Kľúče nikdy nepridávaj do Git histórie. Ak je úložisko príliš veľké pre repository secret, použi bezpečný privátny build lokálne alebo uprav schválený privátny mechanizmus. Secret hodnoty zatiaľ neboli nastavené.

## Postup vydania novej verzie

1. Vychádzaj z posledného commitu main; vytvor pracovnú vetvu a zachovaj zdroje 4.0.2.
2. Pridaj regresné testy a rozšírenia. Znovu spusti tests.sh.
3. Aktualizuj versionName, versionCode a výstupný názov v build.sh. Manifest patch pracuje s päťznakovou verziou (napr. 4.0.2) a pevnými hodnotami z pôvodného APK. Pri zmene formátu verzie uprav patch a over aapt dump badging.
4. Vykonaj zostavenie s presným vstupom. Over podpis, zipalign, integritu ZIP a obsah oboch DEX. Zachovaj rovnaký package a vyšší versionCode.
5. Otestuj aktualizáciu na Android zariadení vrátane uložených nastavení, histórie a kľúčov; over reálne volania poskytovateľov. Automatické testy nenahrádzajú živé testovanie.
6. Zverejni až overený APK, SHA256SUMS, changelog aj zmeny kódu. Informuj vlastníka o všetkých ešte neoverených funkciách.

## Diagnostika

- Chyba 401/403: over kľúč a povolenia. Nikdy nezverejňuj kľúče.
- 402: skontroluj kredit; úspešný test modelu nepotvrdzuje, že ďalšie požiadavky budú bezplatné.
- 404: skontroluj poskytovateľa, endpoint a presné ID modelu.
- 429: limit; nespúšťaj ďalšie hromadné požiadavky bezhlavo.
- Zelené označenie modelu overuje odpoveď na krátky chat test, nie web, multimodalitu ani bezplatnosť.
- Google Search a Tavily majú samostatné testy. Pri výpadku Tavily je možné použiť Google; pri výpadku modelu spracúvajúceho dôkazy je možné voliteľne použiť OpenRouter Free.
