# Sigil Gesture App

Turn a word into a sigil, bind the sigil to an app, then draw it over any screen to open that app.

Letters become numbers (A=1 … I=9, J=1 … Z=8), the numbers are cast into a box, and the line
through them is your sigil. The app draws it, saves it as a PNG, and can hand it to the gesture
circle, where one stroke over the launcher, a game or a settings screen opens the app you bound it to.

No internet permission, no accounts, no analytics, no data collection of any kind. Every sigil
you make is stored locally on your phone and is entirely private.

## Screenshots

| | | | |
|:--:|:--:|:--:|:--:|
| ![Sigil Gesture App](docs/screenshots/1.jpg) | ![Sigil Gesture App](docs/screenshots/2.jpg) | ![Sigil Gesture App](docs/screenshots/3.jpg) | ![Sigil Gesture App](docs/screenshots/4.jpg) |

*The altar, the box, binding a sigil, and the west permits screen showing the 2 permits (draw over other apps + accessibility service). No data collected; every sigil stays local and private.*

## What it does

**The box (north).** Type a word or phrase. Each letter becomes a digit, so `bad` becomes `214`.
The nine numbers sit in a 3×3 box (bigger boxes for longer words) and the sigil is the line that
visits the digits of your word in order. Drag numbers to different cells to change the shape,
shuffle for a fresh arrangement, resize the box, or turn the connecting line off.

**The shelf.** Save the result as a PNG in `Pictures/SigilBox`, share it, or find it again in the
in-app Sigil Shelf where each image has a × to remove it.

**The circle (east, south, west).** Bind a sigil to any installed app — either draw one freehand or
send one straight over from the box. A small star sits at the edge of the screen; tap it, draw the
bound sigil, and the app opens. The bound sigils screen lists every binding, with a delete button
each, and the west screen shows the two permissions the circle needs.

## Permissions

The west screen of the app (the permits screen) lists exactly what is needed and links straight to
Android's own switches for each one: **2 permits**, nothing else.

- **Draw over other apps** — the star and the drawing sheet appear on top of whatever is open.
- **Accessibility service** — keeps the overlay alive and notices when the screen changes, so the
  star follows you between apps. It does not read screen content, type for you, or send anything
  anywhere.

The app requests no internet permission at all, so it cannot phone home even in principle.

## Privacy

- **No data is collected.** No accounts, no analytics, no crash reporting, no advertising, no
  tracking, no telemetry. The app has no internet permission, so it has no way to send anything off
  the phone even if it wanted to.
- **Everything stays on the phone.** The words you type, the sigils you draw, the apps you bind and
  the PNGs you save live only in the app's private storage on your device — plus
  `Pictures/SigilBox` for the images you export yourself.
- **Every sigil is entirely private.** There is no sync, no cloud, no backup service and no server.
  Nobody, including the author, can see a word you turned into a sigil or an app you bound.
- **Nothing is shared.** The overlay and the accessibility service work inside your phone only; the
  service hosts the star and does not read the screen.
- Uninstalling the app (or clearing its data) deletes all of it; no copy exists anywhere else.


## Install

Download the APK from the [Releases](https://github.com/shinalucard642/SigilGestureApp/releases) page and open it. Android 10 or newer. Developed and tested on a Pixel 9 Pro.
You will need to allow installing unknown apps for your browser or file manager, and then grant the
two permissions from the west screen.

## Quick start (see it work)

1. Install the APK and open **Sigil Gesture App**.
2. On the compass, tap **west** (Permits) and turn on the 2 permits: *Draw over other apps* and the app's *Accessibility service*. Go back to the altar.
3. Tap **north** (the box). Type a word (e.g. `notes`), see the numbers/sigil appear, then tap **Send to circle** to hand that sigil to the binder.
4. In the binder, pick an app (e.g. Notes), tap **Save sigil**. The small star appears at the edge of the screen.
5. Leave the app. Tap the star, draw the same sigil you made, and the bound app opens. You can see or delete bindings from **south** (Bound sigils).

## Build

The project builds with the Android Gradle plugin:

```sh
git clone https://github.com/shinalucard642/SigilGestureApp.git
cd SigilGestureApp
gradle assembleRelease           # Android Studio can also open the folder directly
```

Java 17, Android SDK 36 and Gradle 8.9 or newer are required. No Gradle wrapper is committed,
so use your own `gradle` (Android Studio adds a wrapper when it opens the project). The sources live in `java/` and `res/` at the project root
rather than under `app/src/main`; `build.gradle` points the Android plugin at them.

For a signed release, copy `keystore.properties.example` to `keystore.properties`, point it at your
keystore and build. Releases must always be signed with the same key, so keep that keystore and its
password safe (and out of the repository).

The same tree also builds without Gradle, using `aapt2`, `javac`, `d8` and `apksigner` directly —
handy on a phone, and the reason `AndroidManifest.xml` still carries a `package` attribute, which
the Gradle build strips into a generated copy.

## F-Droid

`fdroid/com.anontek.gestureapp3.yml` is a starting point for a merge request to
[fdroiddata](https://gitlab.com/fdroid/fdroiddata). F-Droid builds and signs from source, so the
key above is only used for GitHub releases.

## License

GPL-3.0-or-later. See [LICENSE](LICENSE).

The name, the theme and the sigil method are for fun; nothing here claims any supernatural effect.
