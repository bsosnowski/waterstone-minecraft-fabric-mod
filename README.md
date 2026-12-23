# Water & Stone

A Fabric mod for Minecraft Java Edition **26.4.1** that adds two new dimensions, each reached through its own portal.

*[Polska wersja poniżej](#polski)*

## Dimensions

**Sky Sea** (`waterstone:sky_sea`): an endless ocean with floating islands at Y≈110–215. The islands are grassy and wooded, with springs and waterfalls pouring off them. Below the surface there are kelp forests, warm reefs, trenches, shipwrecks and ocean ruins.

**Stone Reach** (`waterstone:stone_reach`): jagged amplified-style peaks with snowy tops, gravel canyons and layered tuff badlands. Underneath are large cave systems and glowing Crystal Caverns, with richer ores than the Overworld (coal, iron, copper, gold, diamond).

## Getting there

| Portal | Frame (any mix of) | Lit with |
|---|---|---|
| Sky Sea | Prismarine, Prismarine Bricks, Dark Prismarine | Tide Key |
| Stone Reach | Chiseled Stone Bricks, Chiseled Deepslate | Stone Key |

Frames are built like a Nether portal: a vertical ring around an empty interior of 2×3 up to 21×21. Use the key on the frame. Each use costs 1 durability, and a key has 16 uses. Walking through takes you to the dimension at 1:1 coordinates. On the other side, the mod reuses a nearby portal if one exists. Otherwise it builds a new one, and in the Sky Sea it prefers an island and falls back to a small platform on the water. Breaking the frame closes the portal.

The frame blocks are block tags (`#waterstone:sky_sea_portal_frame`, `#waterstone:stone_reach_portal_frame`), so a datapack can change them.

### Recipes

- **Tide Key**: Nautilus Shell in the center, Prismarine Crystals on top, Prismarine Shards left, right and bottom.
- **Stone Key**: Cobbled Deepslate in the center, Amethyst Shard on top, Iron Ingots left, right and bottom.
- **Sea Glass** ×8: 8 Glass around Prismarine Crystals.
- **Island Stone Bricks** and **Polished Quartzite**: 2×2 of the base block, or use a stonecutter.

### New blocks

Island Stone and Island Stone Bricks, Sea Glass (translucent), Quartzite and Polished Quartzite, and Cave Crystal (glows at light level 10). Sea Glass and Cave Crystal drop only with Silk Touch. Everything is in the *Water & Stone* creative tab.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or newer for Minecraft 26.4.1.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and `waterstone-<version>.jar` into the `mods` folder.

It works in any launcher (official, Modrinth App, Prism, ...). It is required on **both** the server and the client. The dimensions are added to existing worlds automatically. If you remove the mod later, the rest of the world should still load, but anything inside the two dimensions is lost.

## Building and development

Requires JDK 25 or newer. The Gradle wrapper is included.

| Command | What it does |
|---|---|
| `./gradlew build` | Builds `build/libs/waterstone-<version>.jar` and runs the server game tests |
| `./gradlew runClient` / `runServer` | Starts a development client or server |
| `./gradlew runDatagen` | Regenerates models, loot tables, recipes and translations into `src/main/generated` |
| `./gradlew runGameTest` | Server game tests: dimensions load, portals light, break, link and teleport |
| `./gradlew runClientGameTest` | Real client test (singleplayer and dedicated server), with screenshots in `build/run/clientGameTest/screenshots` |

The project is laid out as follows:

- Java code lives in `src/main/java`, with datagen in `src/client/java`.
- Tests live in `src/gametest`.
- Worldgen JSON is in `src/main/resources/data`. It is produced by `tools/worldgen.py`, so edit the script and run `python3 tools/worldgen.py` instead of editing the JSON by hand.
- Placeholder textures and the icon come from `tools/textures.py`.
- `tools/preview.sh [radius] [x,z]` renders top-down and side-view maps of both dimensions with statistics into `build/preview`. Use it to tune terrain without starting the game.

## License

[MIT](LICENSE)

---

<a id="polski"></a>

# Water & Stone (PL)

Mod Fabric do Minecraft Java Edition **26.4.1**, który dodaje dwa nowe wymiary. Do każdego prowadzi własny portal.

## Wymiary

**Podniebne Morze** (`waterstone:sky_sea`): bezkresny ocean z latającymi wyspami na wysokości Y≈110–215. Na wyspach rośnie trawa i drzewa, a z ich brzegów spływają źródła i wodospady. Pod wodą są lasy wodorostów, ciepłe rafy, rowy, wraki statków i ruiny oceaniczne.

**Kamienne Rubieże** (`waterstone:stone_reach`): poszarpane szczyty w stylu „amplified” z ośnieżonymi wierzchołkami, żwirowe kaniony i warstwowe tufowe pustkowia. Pod spodem są rozległe jaskinie i świecące Kryształowe Jaskinie, a rud jest więcej niż w Overworldzie (węgiel, żelazo, miedź, złoto, diamenty).

## Jak się tam dostać

| Portal | Rama (dowolna mieszanka) | Zapalany |
|---|---|---|
| Podniebne Morze | pryzmaryn, pryzmarynowe cegły, ciemny pryzmaryn | Kluczem Przypływu |
| Kamienne Rubieże | rzeźbione kamienne cegły, rzeźbiony łupek | Kluczem Skały |

Ramę buduje się jak portal do Netheru: pionowy pierścień wokół pustego wnętrza o rozmiarze od 2×3 do 21×21. Klucz używa się na ramie. Każde użycie kosztuje 1 punkt wytrzymałości, a klucz ma 16 użyć. Przejście przenosi do wymiaru na te same współrzędne (1:1). Po drugiej stronie mod używa pobliskiego portalu, jeśli taki istnieje. W przeciwnym razie buduje nowy, a w Podniebnym Morzu szuka wyspy, a gdy jej nie ma, stawia małą platformę na wodzie. Zniszczenie ramy zamyka portal.

Bloki ram to tagi (`#waterstone:sky_sea_portal_frame`, `#waterstone:stone_reach_portal_frame`), więc można je zmienić datapackiem.

### Receptury

- **Klucz Przypływu**: muszla łodzika w środku, kryształy pryzmarynu na górze, odłamki pryzmarynu po lewej, po prawej i na dole.
- **Klucz Skały**: łupkowy bruk w środku, odłamek ametystu na górze, sztabki żelaza po lewej, po prawej i na dole.
- **Szkło morskie** ×8: 8 szkła wokół kryształów pryzmarynu.
- **Cegły z kamienia wyspowego** i **polerowany kwarcyt**: 2×2 bloku bazowego albo przecinarka.

### Nowe bloki

Kamień wyspowy i cegły z kamienia wyspowego, szkło morskie (przezroczyste), kwarcyt i polerowany kwarcyt oraz kryształ jaskiniowy (świeci z poziomem 10). Szkło morskie i kryształ jaskiniowy wypadają tylko z jedwabnym dotykiem. Wszystko jest w zakładce kreatywnej *Woda i Kamień*.

## Instalacja

1. Zainstaluj [Fabric Loader](https://fabricmc.net/use/) 0.20.1 lub nowszy dla Minecrafta 26.4.1.
2. Wrzuć [Fabric API](https://modrinth.com/mod/fabric-api) i `waterstone-<wersja>.jar` do folderu `mods`.

Mod działa w każdym launcherze (oficjalny, Modrinth App, Prism, ...). Jest wymagany **i** na serwerze, **i** u klienta. Wymiary dodają się do istniejących światów automatycznie. Po usunięciu moda reszta świata powinna się nadal wczytać, ale zawartość obu wymiarów przepadnie.

## Budowanie i rozwój

Wymagany JDK 25 lub nowszy. Wrapper Gradle jest w repozytorium.

| Polecenie | Co robi |
|---|---|
| `./gradlew build` | Buduje `build/libs/waterstone-<wersja>.jar` i uruchamia serwerowe testy gry |
| `./gradlew runClient` / `runServer` | Klient lub serwer deweloperski |
| `./gradlew runDatagen` | Generuje modele, loot tables, receptury i tłumaczenia do `src/main/generated` |
| `./gradlew runGameTest` | Testy serwerowe: wymiary się ładują, portale się zapalają, gasną, łączą i teleportują |
| `./gradlew runClientGameTest` | Test w prawdziwym kliencie (singleplayer i serwer dedykowany), zrzuty ekranu w `build/run/clientGameTest/screenshots` |

Układ projektu:

- Kod Javy jest w `src/main/java`, a datagen w `src/client/java`.
- Testy są w `src/gametest`.
- JSON-y worldgenu w `src/main/resources/data` generuje `tools/worldgen.py`, więc zmieniaj skrypt i uruchamiaj `python3 tools/worldgen.py` zamiast edytować JSON ręcznie.
- Tymczasowe tekstury i ikona pochodzą z `tools/textures.py`.
- `tools/preview.sh [promień] [x,z]` renderuje mapy z góry i z boku obu wymiarów wraz ze statystykami do `build/preview`. Służy do strojenia terenu bez uruchamiania gry.

## Licencja

[MIT](LICENSE)
