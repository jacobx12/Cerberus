# CERBERUS – pokyny na pokračovanie

Majiteľ projektu: Jakub (jacobx12). Produkt je slovenský hlasový asistent pre Android s jednotnou osobnosťou. Aktuálny publikovaný základ je 4.0.3. Táto dokumentácia vznikla ako odovzdanie projektu ďalšiemu vývojárovi alebo AI agentovi.

Pred zmenami prečítaj README.md, docs/BUILD.md, docs/DEVELOPMENT.md, ROADMAP.md a CHANGELOG.md. Skontroluj skutočný stav kódu. Nezamieňaj plánované moduly za implementované.

## Priorita

- Zachovaj fungujúce funkcie, identitu Cerberusu, červenú predvolenú tému, 3D jadro, hlas, chat, nastavenia, možnosti modelov a uložené používateľské údaje.
- Zlepšuj pochopenie zámeru a kontextu. Daj viacerým modelom rovnaký relevantný kontext, zdroje a aktuálny dátum; používateľ má komunikovať s jedným asistentom.
- Pri aktuálnych informáciách vyhľadávaj cez nástroje; uveď dôkazy a neistotu. Zastav spracovanie nesúvisiaceho výsledku. Nevyhlasuj neoverenú predchádzajúcu odpoveď za nepravdivú.
- Rešpektuj nastavenia poskytovateľov, limity, kredit a súkromie. Nevystavuj API kľúče ani podpisové tajomstvá. Prepnúť poskytovateľa smie aplikácia podľa zvoleného nastavenia zálohy.
- Pracuj v zmysluplných dávkach: analyzuj, implementuj, otestuj, oprav a over. Nepýtaj sa na bežné implementačné rozhodnutia. Uveď konkrétne blokery a neoverené časti.
- Užitočná veta v chate je vhodnejšia ako viacero opakujúcich sa výstupov jednotlivých modelov. Technické detaily ponechaj rozbaľovacie.
- Pri tvorbe webov uprednostni originálny, doménovo vhodný profesionálny dizajn, kvalitné vizuály, mobilnú použiteľnosť, funkčné odkazy, preview a reálnu QA.

## Testovanie a build

Spusti bash scripts/setup-toolchain.sh a bash tests.sh. Detailný postup vrátane súkromných vstupov je v docs/BUILD.md. Nikdy nepovažuj test stubov, úspešné zostavenie ani podpis za dôkaz, že živá sieť alebo Android UI funguje. Testuj konkrétne regresie opísané v docs/DEVELOPMENT.md.

Pri novej verzii aktualizuj manifest patch, názov súboru APK, CHANGELOG, SHA256SUMS a dokumentáciu. Nevkladaj test.jks, API kľúče, podpisové heslá, zálohy užívateľa ani pôvodný súkromný APK do verejného repozitára. Ak tieto vstupy chýbajú, vykonaj čo môžeš a informuj vlastníka.

Na konci odovzdaj prehľad implementovaných zmien, reálne vykonaných testov, známych obmedzení a ďalšieho kroku.
