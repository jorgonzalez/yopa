# yopa

The name comes from *yo-pa(pa)* and *y-opa*.

A picture-naming quiz for Android. The player sees a photo of an everyday object or
animal and names it. It is designed for older people and people with cognitive
impairment: large text and buttons, high contrast, no timers, and gentle hints
instead of penalties.

- **Topics:** men's and women's clothing, fruits, vegetables, legumes, nuts, liquids,
  kitchen appliances, means of transport, animals, colors, and a mixed run. In advanced mode you can also
  add your own topics and items, with up to four pictures each, in the order you choose.
- **Languages:** Spanish (Spain), English, French, German, Finnish, Italian,
  Portuguese, Romanian.
- **Answering:** type the name, pick it from four names, or pick it from four pictures.
  Names can be read aloud with the phone's voice. With four pictures, every wrong tap repeats the
  name we are looking for and names the picture that was tapped, and a button goes
  back to the pictures; Options can turn this off.
- **Guide:** a short guide explains the main screen and the first game each time the app is opened, or
  after 30 minutes away. Options can turn this off, and "Show the guide again" there runs the full guide.
- **Statistics:** for caretakers, Options shows progress by week, month, quarter or year, with charts of the
  questions answered, the share with mistakes, and the items that give most trouble. The results stay on the device.
- **Offline:** no ads, no purchases, no network permission. The only web links are on the Credits screen.

## Screenshots

| Main screen | Game | Options | Statistics (sample data) |
| --- | --- | --- | --- |
| ![Main screen](docs/screenshots/main.png) | ![Game](docs/screenshots/game.png) | ![Options](docs/screenshots/options.png) | ![Statistics](docs/screenshots/stats.png) |

Status: version 0.10.0. See [CHANGELOG.md](CHANGELOG.md).

## Download

Ready-made APKs are on the [Releases page](https://github.com/jorgonzalez/yopa/releases).
Open the newest release and download the `yopa-<version>.apk` file attached to it.

1. On the phone or tablet, open the downloaded file. Android may ask you to allow installs from
   this source (your browser or file manager). Allow it, then install.
2. Updates from a new release install over the old one and keep your settings and your own items.
   A debug build made by Android Studio is signed with a different key, so it cannot be updated
   this way: uninstall the app first, which deletes its saved data.

## Install

### Requirements

- Android 8.0 (API 26) or newer.
- To build it yourself: JDK 17 or newer and the Android SDK (platform 35). Android
  Studio installs both.

### Build the app

1. Clone the repository:

   ```sh
   git clone https://github.com/jorgonzalez/yopa.git
   cd yopa
   ```

2. Tell Gradle where the Android SDK is. Create a file named `local.properties` in
   the project folder with one line (use your own path):

   ```properties
   sdk.dir=/path/to/Android/sdk
   ```

   Android Studio creates this file for you when you open the project.

3. Build the debug APK (or the release APK, see below):

   ```sh
   ./gradlew assembleDebug
   ```

   The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Pictures and licences

The app ships pictures under several licences. The code is GPL-3.0, but the images are not.
Every image and its licence are listed in [IMAGE-LICENSES.md](IMAGE-LICENSES.md), and each
folder under `app/src/main/assets/images/` has its own `LICENSE.txt`.

### Release build

`./gradlew assembleRelease` produces `app/build/outputs/apk/release/app-release.apk`.
It is signed only if `local.properties` contains `yopa.signing.properties=<path>`,
pointing to a properties file with `storeFile`, `storePassword`, `keyAlias` and
`keyPassword`. Without it the release build is unsigned. Keep the key and the
properties file out of the repository.

### Install it on a phone or tablet

1. On the device, enable developer options and USB debugging.
2. Connect the device and run:

   ```sh
   ./gradlew installDebug
   ```

   Or copy `app-debug.apk` to the device and open it. Your device may ask you to allow
   installs from unknown sources.

## Develop

### Build and test

```sh
./gradlew testDebugUnitTest   # unit tests (answer checking, hints, game logic, catalogue, guide)
./gradlew assembleDebug       # debug APK
./gradlew lintDebug           # Android lint
```

Run the tests before each commit that changes code.

### Content

- Items, categories and translations live in
  `app/src/main/java/com/jorgonzalez/yopa/Catalog.kt`. Each item has a name in all
  eight languages. Synonyms are listed in `Catalog.SYNONYMS`.
- Photos go in `app/src/main/assets/images/` and are named
  `{category}_{item}_{index}.webp`, for example `fruits_apple_1.webp` (up to four per
  item, index 1 to 4). Category thumbnails go in `app/src/main/assets/images/categories/`
  as `{category}.webp`. Missing files show a placeholder.
- The colors topic has no picture files: its patches are drawn from `Pictures.SWATCHES`.
- The user-interface text is in `app/src/main/res/values*/strings.xml`.

### Code map

| Path | What it holds |
| --- | --- |
| `MainActivity.kt` | Starts the app and applies the chosen language |
| `App.kt` | Navigation between screens, theme, shared buttons |
| `MainScreen.kt`, `OptionsScreen.kt`, `GameScreen.kt`, `SummaryScreen.kt` | The main screens |
| `ItemPickerScreen.kt` | Advanced mode: switch items and whole sections off (opened from Options) |
| `OwnContentScreen.kt` | Advanced mode: add and edit your own topics, items and pictures |
| `CustomContent.kt` | Saves your own topics, items and pictures in the app's private storage |
| `PhotoFiles.kt` | The order of the pictures of one own item: move, delete, add last |
| `Tour.kt` | The guide: its steps, the highlight and the text card |
| `Speech.kt` | Reads names aloud with the phone's text-to-speech voice |
| `GameLogic.kt` | Run state, hint levels, run building, four-choice options |
| `Answers.kt` | Answer checking and hint text |
| `Catalog.kt` | Categories, items, translations, synonyms |
| `Settings.kt` | Saved settings, advanced mode, hidden items and sections (SharedPreferences) |
| `Stats.kt`, `StatsScreen.kt` | Saves each finished question on the device, and shows the statistics |
| `Pictures.kt` | Loading photos from the assets |

## License

Code: GPL-3.0. See [LICENSE](LICENSE). Images have their own licences: see [IMAGE-LICENSES.md](IMAGE-LICENSES.md).
