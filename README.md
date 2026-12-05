# Soli Catering

Android app to order a solidarity catering in Bern (Switzerland), built in 2023 for the
**Living Room** collective and finished in 2026. The profit of the catering goes to people in a
precarious situation in the canton of Bern.

The app works **fully offline**: the catalogue ships with the app, orders are stored on the
phone. A back office / REST API (planned "phase 2") is not part of this project.

[Résumé en français](#résumé-en-français)

| Home | Menus | Dish | Basket |
|---|---|---|---|
| ![Home](docs/captures/1-accueil.png) | ![Menus](docs/captures/2-menus.png) | ![Dish](docs/captures/3-plat.png) | ![Basket](docs/captures/4-panier.png) |

| Delivery form | Order history | Empty basket | German UI |
|---|---|---|---|
| ![Form](docs/captures/5-formulaire.png) | ![History](docs/captures/6-historique.png) | ![Empty basket](docs/captures/7-panier-vide.png) | ![German](docs/captures/8-deutsch.png) |

*Screenshots of the release build on an Android 15 emulator (360 dp wide). Without an image
server the app shows its logo instead of the dish photos.*

## Features

The customer composes a catering with a **points budget**:

1. **Home**: what the project is, an "order" button and the collective's past events.
2. **Menus**: each menu gives a budget of points, a price per person and an ordering notice
   (*Menu Royal*: 20 points, CHF 30.00 per person, 72 h notice).
3. **Categories**: chef's dishes, salads, finger food, sauces. A category is greyed out when the
   remaining points are not enough.
4. **Dishes**: 24 Moroccan dishes with spice level and vegetarian icons; choose a quantity and add
   it to the basket. The counter at the top shows the remaining points, the basket icon a badge.
5. **Basket**: change quantities, swipe a line to remove it. The order can be confirmed only
   when all the points are used.
6. **Delivery form**: contact, address, date and time with system pickers, number of persons
   (30 to 999), optional note. Every field is validated; the delivery cannot be earlier than the
   **notice** = the longest of the menu notice and the preparation time of the chosen dishes.
   The contact and address of the previous order are pre-filled.
7. **Order history**: every order with its dishes, total price and tracking steps (validation,
   taken in charge, preparation, delivered). An order still waiting for validation can be
   **cancelled** after a confirmation.

Also: empty states, French / German / English interface, screen reader labels, works offline,
counter and basket survive a restart.

## Tech stack

| Area | Choice |
|---|---|
| Language | Java 11 |
| UI | XML layouts, ViewBinding, DataBinding (two-way binding on the form), Material Components |
| Architecture | MVVM: Fragment / ViewModel / Repository / Room DAO, LiveData |
| Navigation | Jetpack Navigation (bottom bar, nested graph, dialog destinations) |
| Data | Room 2.5 (SQLite, schema version 2 with a migration), pre-populated from `app/src/main/assets/database/RoomDB.db` |
| Local state | SharedPreferences for the points counter |
| Images | Picasso + OkHttp, optional image server, logo placeholder offline |
| Tests | JUnit 4 (JVM), AndroidX Test, Espresso, Room `MigrationTestHelper` |
| Build | AGP 7.4.2, Gradle 8.0.2, compileSdk / targetSdk 33, minSdk 21, R8 for release |

## Architecture

```
  Fragment (view/)  --observes-->  ViewModel (viewModel/)  -->  Repository (repository/)
        |                                  |                            |
  ViewBinding / DataBinding       LiveData, MediatorLiveData     Room DAO (model/room/dao)
                                                                        |
                              SQLite "RoomDB"  <--  copied on first launch from assets/database/RoomDB.db
```

```
app/src/main/java/website/livingRoom/soliCatering/
  MainActivity.java            single activity, bottom navigation, points counter, basket badge
  model/entitys/               Room entities (Menu, Categorie, Plat, Panier, ArticlePanier, Client,
                               Evenement) and form objects (Adresse, InformationLivraison)
  model/room/                  AppDatabase (singleton, one executor, Migration 1->2) and the DAOs
  model/sharedPreferences/     persistence of the counter (selected menu, remaining points, basket)
  repository/                  data access used by the ViewModels
  viewModel/                   one ViewModel per screen; ConteurViewModel is shared by the activity
  view/                        one package per screen: Fragment + RecyclerView adapters / holders
  utile/                       validation (ExpressionValidateur), notice rule (DelaiLivraison),
                               form state, Picasso / OkHttp, helpers
app/schemas/                   exported Room schemas (versions 1 and 2)
app/src/test/                  JVM unit tests
app/src/androidTest/           instrumented tests (Room, migration, end-to-end order)
```

Data model: a **category** groups the dishes that cost the same number of points
(`categories.point = plats.point`). A **basket** (`paniers`) is identified by the counter's
basket number; its lines are `articlepaniers` (dish + quantity). Confirming an order saves the
basket with the delivery information and the price, then the counter starts a new basket.

## Build and run

Requirements: Android Studio (or the Android SDK with platform 33 and build-tools 33.0.1) and a
JDK 17.

```bash
git clone https://github.com/ybitite/solicatering.git
cd solicatering
cp local.properties.example local.properties   # set sdk.dir (Android Studio does it for you)
./gradlew assembleDebug                         # app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug                          # on a connected emulator or phone
```

Release build (R8, about 3 MB): `./gradlew assembleRelease`. It is signed with the keystore
described in `local.properties` (see below), otherwise unsigned.

### Configuration (`local.properties`, never committed)

| Key | Meaning |
|---|---|
| `sdk.dir` | path of the Android SDK |
| `soli.imageBaseUrl` | optional base URL of the pictures (file name = `nomPic` column). Empty: logo placeholder, fully offline |
| `soli.storeFile`, `soli.storePassword`, `soli.keyAlias`, `soli.keyPassword` | release signing (keystore kept outside the repository) |
| `soli.releaseWithDebugKey` | `true` to sign the release build with the debug key, only to try it on an emulator |

The OkHttp client that accepts self-signed certificates (old local test server) is used **only in
debug builds**; release builds keep the normal certificate checks.

## Tests

```bash
./gradlew testDebugUnitTest            # 24 JVM tests, no device needed
./gradlew connectedDebugAndroidTest    # 8 instrumented tests, needs an emulator or a phone
```

| Test | What it checks |
|---|---|
| `ExpressionValidateurTest` | every form rule (names, Swiss postcode, phone, e-mail, date, time, note, persons) |
| `DelaiLivraisonTest` | notice rule, rounding, month and year change, strict date parsing |
| `ConteurTest` | points budget, full basket, points given back |
| `CatalogueEmbarqueTest` | the bundled database opens with schema 2, full catalogue, no customer data |
| `MigrationTest` | migration 1 -> 2 keeps an existing order and sets the notices |
| `PanierDaoTest` | quantities, preparation time, order with its dishes, cancellation in one transaction |
| `ParcoursCommandeTest` | Espresso, end to end: fresh install, menu, dishes, basket, form, history, cancellation |

The workflow `.github/workflows/android.yml` runs the unit tests, lint, the debug and release
builds, then the instrumented tests on an API 30 emulator.

## Known limits

- No back end: orders stay on the phone, the tracking steps after "validation" are never reached.
- The dish pictures are not in the repository (image server).
- The catalogue texts are in French in every language (they come from the database).
- Changing the catalogue means shipping a new `RoomDB.db` (and a Room migration if the schema
  changes).

## License

[MIT](LICENSE)

---

## Résumé en français

**Soli Catering** est une application Android de commande de catering solidaire à Berne, créée
en 2023 pour le collectif **Living Room** et terminée en 2026 : le bénéfice va aux personnes en
situation précaire du canton de Berne.

Le client choisit un menu qui lui donne un budget de points, compose son catering par catégories
et par plats, valide son panier quand tous les points sont utilisés, puis remplit le formulaire de
livraison : chaque champ est contrôlé, la date ne peut pas être plus tôt que le délai du menu et
des plats, et les coordonnées de la commande précédente sont reprises. L'historique montre chaque
commande et son suivi ; une commande en attente peut être annulée. L'interface existe en
français, allemand et anglais, et l'application fonctionne entièrement hors ligne.

Pile : Java, MVVM, Room (base embarquée, schéma 2 avec migration), LiveData, DataBinding,
Navigation, Picasso. 24 tests unitaires et 8 tests instrumentés (dont un parcours de commande
complet avec Espresso), intégration continue GitHub Actions.

Lancer : `cp local.properties.example local.properties`, puis `./gradlew installDebug` ou Android
Studio. Tests : `./gradlew testDebugUnitTest` et `./gradlew connectedDebugAndroidTest`.
