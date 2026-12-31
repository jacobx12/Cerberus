# Cerberus

Hlasový AI asistent pre Android so slovenským rozhraním. Verzia **4.0.1** podporuje spoločnú prácu viacerých modelov, vyhľadávanie cez Tavily a Google Search a sledovanie času jednotlivých úloh.

## Inštalácia

[Stiahnuť testovacie APK 4.0.1](https://raw.githubusercontent.com/jacobx12/Cerberus/main/apk/Cerberus-4.0.1-3D.apk) · [SHA-256](SHA256SUMS)

Android 8 alebo novší. Balík `sk.jakub.cerber3d`, kód verzie 31. APK má testovací podpis. Na aktualizáciu existujúcej inštalácie je potrebný rovnaký podpis.

V nastaveniach **AI a kľúče** zadaj vlastné prístupy. Test modelu overuje chat. Google Search a Tavily majú samostatné testy. Volania môžu čerpať kredit. Voliteľná záloha pošle otázku, kontext a výsledky Tavily do OpenRoutera. Zastavenie zahodí odpoveď, poskytovateľ môže už prijaté volanie účtovať. Čitateľnú zálohu kľúčov nezverejňuj.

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
