# Publikacja Water & Stone na Modrinth

Instrukcja krok po kroku. Publikację robi się ręcznie na stronie modrinth.com, na własnym koncie.

## Zasady Modrinth dotyczące AI (stan na grudzień 2026)

Ten mod powstał z dużą pomocą asystenta AI. Napisał on kod, worldgen, skrypty tekstur i ikony oraz teksty. Modrinth wymaga, żeby to uczciwie oznaczyć:

- Ujawnienie użycia AI jest **obowiązkowe** i robi się je w zakładce **Disclosures** w ustawieniach projektu.
- Projekty, które powstały prawie wyłącznie przez AI („little-to-no human input beyond prompting or testing”), nie trafiają do publicznego wyszukiwania. Zwykle mogą zostać jako **unlisted**, czyli dostępne z linku.
- Obrazy z AI są **zakazane** w ikonie, galerii i opisie.

Szczegóły:
- [Content Rules](https://modrinth.com/legal/rules)
- [Disclosure and Usage of AI](https://support.modrinth.com/en/articles/16551575-ai-usage-on-modrinth)
- [Content Disclosures](https://support.modrinth.com/en/articles/16567675-content-disclosures)

## Przygotowanie pliku

1. W katalogu projektu uruchom `./gradlew build`. Komenda musi zakończyć się `BUILD SUCCESSFUL`, a wszystkie testy gry muszą przejść.
2. Plik do wysłania to `build/libs/waterstone-<wersja>.jar`. Plik `-sources.jar` zostaw na boku.
   Z Windowsa jar jest pod `\\wsl.localhost\Ubuntu\home\sosen\workspace\personal\minecraft\new-dimensions-mod\build\libs\`.

## Pierwsza publikacja

1. Zaloguj się na modrinth.com i wybierz **Create a project**:
   - typ: **Mod**;
   - nazwa: `Water & Stone`;
   - slug: `waterstone`, bo na niego wskazuje `contact.homepage` w `fabric.mod.json`;
   - podsumowanie (summary): *Two new dimensions, a sky sea of floating islands and a stony realm of peaks and caverns, reached through vanilla-block portals.*
2. **Description**: wklej zawartość pliku [`description.md`](description.md) z tego katalogu. Opis musi być po angielsku. Ostatnie zdanie o pomocy AI można usunąć, bo właściwe oznaczenie jest w Disclosures.
3. **Settings**:
   - License: **MIT**;
   - kategorie: **Adventure**, **Worldgen**;
   - Environment: **Client: required**, **Server: required**.
4. **Disclosures**: włącz **Contains AI-generated content** i zaznacz **code**, **assets** i **text**. Opcję **functionality** zostaw wyłączoną, bo mod sam nie korzysta z AI.
5. **Ikona**: narysuj własną albo na razie ją pomiń. Obecną `icon.png` wygenerował skrypt napisany przez AI, więc na stronie projektu jej nie używaj.
6. **Gallery**: dodaj własne zrzuty ekranu z gry (klawisz F2, pliki trafiają do folderu `screenshots` profilu), np. portale, wyspy Sky Sea, szczyty i jaskinie Stone Reach. Nie poprawiaj ich narzędziami AI.
7. **Versions → Create version**:
   - plik: `waterstone-0.1.0.jar`;
   - numer wersji: `0.1.0`, nazwa np. `Water & Stone 0.1.0`;
   - kanał: **Beta**;
   - loader: **Fabric**, wersja gry: **26.4.1**;
   - Dependencies: **Fabric API**, typ **Required**;
   - changelog: skopiuj wpis z [`CHANGELOG.md`](../../CHANGELOG.md).
8. **Submit for review**. Modrinth celuje w 2 dni, ale bywa to nawet kilka tygodni. Wynik:
   - **approved**: mod jest publiczny i widoczny w wyszukiwarce;
   - **unlisted**: nie ma go w wyszukiwarce, ale każdy z linkiem może go pobrać i zainstalować;
   - **rejected**: moderatorzy piszą powód w wiadomości do projektu. Można poprawić i wysłać ponownie.

## Kolejne wersje

1. Podbij `version` w `gradle.properties`, np. `0.2.0`.
2. Dopisz wpis na górze `CHANGELOG.md`.
3. Uruchom `./gradlew build`.
4. Na stronie projektu wybierz **Versions → Create version** i ustaw te same pola co wyżej. Dla nowej wersji gry zmień też `minecraft_version`, `fabric_api_version` i zależność `minecraft` w `fabric.mod.json`.
5. Jeśli doszły nowe treści z AI, zaktualizuj Disclosures.

Później można to zautomatyzować pluginem Gradle [Minotaur](https://plugins.gradle.org/plugin/com.modrinth.minotaur) (`com.modrinth.minotaur`), który wysyła wersję tokenem Modrinth (`MODRINTH_TOKEN`). Ma to sens dopiero po pierwszej, ręcznej publikacji. Tokenu nie wpisuj do repozytorium, trzymaj go w zmiennej środowiskowej.

## Instalacja dla graczy

- **Modrinth App**: wyszukaj „Water & Stone” albo otwórz link do projektu i kliknij Install. Fabric API doinstaluje się samo.
- **Inne launchery**: pobierz jar oraz Fabric API i wrzuć oba pliki do folderu `mods` profilu Fabric 26.4.1.
- **Serwer**: te same dwa pliki w folderze `mods` serwera Fabric. Gracze też muszą mieć mod.
