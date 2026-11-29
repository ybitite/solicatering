# Soli Catering

Android app to order a solidarity catering in Bern (Switzerland), built in 2023 for the
**Living Room** collective. The profit of the catering goes to people in a precarious situation
in the canton of Bern.

> **Status: phase 1 prototype.** The whole ordering flow works offline on a local database.
> Phase 2 (sync with a REST API and a real back office) was never started.

[Résumé en français](#résumé-en-français)

## What the app does

The customer composes a catering with a **points budget**:

1. **Home**: the collective's past events and an "Order" button.
2. **Menus**: each menu gives a budget of points and a price per person
   (for example *Menu Royale*: 20 points, CHF 30 per person).
3. **Categories**: chef's dishes, salads, finger food, sauces. A category is greyed out when the
   remaining points are not enough.
4. **Dishes**: 24 dishes with spice level and vegetarian icons; choose a quantity and add it to
   the basket. The counter at the top shows the remaining points.
5. **Basket**: change quantities, swipe a line to remove it. The order can be validated only
   when all the points are used.
6. **Delivery form**: name, e-mail, phone, address, date, time, number of persons (30 to 999),
   optional remark, with validation of each field.
7. **Catering history**: every order with its dishes and its tracking status
   (validation, taken in charge, preparation, delivered).

The interface is in French (only a few strings are translated to Swiss German and English).

Screenshots: none yet (the app needs an emulator or a phone; see [Run](#run)).

## Tech stack

| Area | Choice |
|---|---|
| Language | Java 11 |
| UI | XML layouts, ViewBinding, DataBinding (two-way binding on the form), Material Components |
| Architecture | MVVM: Fragment / ViewModel / Repository / Room DAO |
| Navigation | Jetpack Navigation (bottom bar, nested graph, dialog destinations) |
| Data | Room 2.5 (SQLite), pre-populated from `app/src/main/assets/database/RoomDB.db`, LiveData |
| Local state | SharedPreferences for the points counter |
| Images | Picasso + OkHttp, loaded from a configurable server |
| Debug | LeakCanary (debug builds only) |
| Build | Android Gradle Plugin 7.4.2, Gradle 8.0.2, compileSdk / targetSdk 33, minSdk 21 |

## Architecture

```
app/src/main/java/website/livingRoom/soliCatering/
  MainActivity.java            single activity, bottom navigation, points counter
  model/entitys/               Room entities (Menu, Categorie, Plat, Panier, ArticlePanier, Client,
                               Evenement) and form objects (Adresse, InformationLivraison)
  model/room/                  AppDatabase (singleton + executor) and the DAOs
  model/sharedPreferences/     persistence of the counter (selected menu, remaining points)
  repository/                  one repository per entity, used by the ViewModels
  viewModel/                   one ViewModel per screen; ConteurViewModel is shared by the activity
  view/                        one package per screen: Fragment + RecyclerView adapters / holders
  utile/                       validation (ExpressionValidateur), form state, Picasso / OkHttp, helpers
app/schemas/                   exported Room schemas (version 1)
app/src/test/                  JVM unit tests (form validation rules)
```

Data flow: the DAOs return `LiveData`, the fragments observe it through their ViewModel and
submit the lists to `ListAdapter`s. Writes run on a fixed thread pool
(`AppDatabase.getDatabaseWriteExecutor()`).

## Run

Requirements: Android Studio (or the Android SDK with platform 33 and build-tools 33.0.1) and a
JDK 11 or 17.

```bash
git clone https://github.com/ybitite/solicatering.git
cd solicatering
cp local.properties.example local.properties   # then set sdk.dir (Android Studio does it for you)
./gradlew assembleDebug                         # APK in app/build/outputs/apk/debug/
./gradlew testDebugUnitTest                     # unit tests
```

Open the project in Android Studio and run the `app` configuration on an emulator or a phone.

### Configuration

`local.properties` (never committed, see `local.properties.example`):

| Key | Meaning |
|---|---|
| `sdk.dir` | path of the Android SDK |
| `soli.imageBaseUrl` | base URL of the menu and dish pictures (file name = `nomPic` column). Optional; defaults to the original local test server. The app logo is shown when a picture cannot be loaded |

The original test server used a self-signed certificate. The OkHttp client that accepts it is
used **only in debug builds**; release builds keep the normal certificate checks.

## Known limits

- No back end: orders stay on the phone (phase 2 was planned with a REST API).
- The pictures are not in the repository; they come from the image server.
- The catalogue is the one of the bundled database; changing it means shipping a new database
  (and a Room migration if the schema changes).

## License

[MIT](LICENSE)

---

## Résumé en français

**Soli Catering** est une application Android de commande de catering solidaire à Berne, créée
en 2023 pour le collectif **Living Room** : le bénéfice va aux personnes en situation précaire
du canton de Berne.

Le client choisit un menu qui lui donne un budget de points, compose son catering par catégories
et par plats, valide son panier quand tous les points sont utilisés, remplit le formulaire de
livraison (contrôlé champ par champ) puis suit ses commandes dans l'historique.

Pile : Java, architecture MVVM, Room (base pré-remplie), LiveData, DataBinding, Navigation,
Picasso. C'est un **prototype de phase 1** : tout fonctionne en local, la synchronisation avec une
API (phase 2) n'a pas été faite.

Lancer : `cp local.properties.example local.properties`, puis `./gradlew assembleDebug` ou
Android Studio. Tests : `./gradlew testDebugUnitTest`.
