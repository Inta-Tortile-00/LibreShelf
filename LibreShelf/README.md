# LibreShelf 0.1.0 — development preview

A local-first floating Android bookshelf for EPUB, PDF and CBZ. GPL-3.0-only. No network permission, advertising, analytics, root or broad storage permission.

## Build on Windows
1. Open this directory in Android Studio with JDK 17 and Android SDK Platform 36 installed.
2. Use Gradle 8.11.1 (AGP 8.10.1). This source distribution does not include the Gradle wrapper binary. If needed, install Gradle 8.11.1 and run `gradle wrapper --gradle-version 8.11.1` from the project root, then `gradlew.bat assembleDebug`.
3. Sync and Run on a device, or use Build > Build APK(s). Debug APK: app/build/outputs/apk/debug/app-debug.apk.
4. Add a folder or individually pin books, then add the LibreShelf widget using the launcher widget picker. Tap a book to open it; tap the shelf plank to open settings. Resize the widget to fit more rows.

## Scope
- Global shelf configuration shared by widget instances; manual refresh; alphabetical ordering with pins first.
- EPUB OPF title/creator and EPUB 2/3 embedded covers; PDF first page with filename title; CBZ first natural-sorted image and optional ComicInfo title/writer.
- SAF persistent read grants; external content URI intents; reader preference per book, format or global.
- Missing or unreadable covers use generated artwork. Some readers do not accept document URIs or CBZ MIME types. DRM is not bypassed.
- Index is a local JSON preference store, not Room. Very large libraries, URI alias deduplication, folder removal, custom ordering, pagination, per-widget configuration, periodic scans, robust scan cancellation and PDF metadata are future work. The app list displays up to 500 matches; the widget displays only books fitting its rows. Removing a folder book from the index does not exclude it from subsequent scans.

## Release gate
Not compiled or device-tested in the authoring environment (no Android SDK/Gradle). Test API 28 and API 36, launcher sizing and bitmap memory, rotation, process death, storage revocation, large/malformed archives, reader compatibility, accessibility and Play pre-launch checks. Review temporary archive disk use and scan lifecycle. Choose a permanent application ID before publishing; org.libreshelf is provisional. Generate signed AAB in Android Studio, keep signing secrets outside the repository. Complete Play Data safety, privacy policy, content rating, screenshots and any required testing. This is not a production release.

## 0.2.0 upgrade

Install over 0.1.0 with the same signing key. Package and library preference keys are unchanged. Open Shelf appearance & mode to try the live preview, wood grain, shadow softness, seven materials and rotation settings. Apply commits changes; Cancel leaves the shelf unchanged. Previous/next arrows appear when additional pages exist. Rotation is off by default; 15/30/60/120-minute inexact alarms run when the device is awake and can be delayed by Android. Keep pins visible reserves up to capacity minus one slots; overflow pinned books rotate with other books. Page position is stored separately per widget, but visual settings are shared. No continuous animation or exact alarm permission is used. Covers remain uniformly scaled. This source update has not been built against an Android SDK in the generation environment.

## v0.3.0 — Cloth & Catalogue

- In Shelf appearance & mode, select global defaults or an individual widget. A widget override is a snapshot of its settings; Use defaults clears it. Each widget has its own appearance, mode, page and rotation interval. The book index, pins and reader assignments are shared.
- Wool and linen binding textures are procedural; set Binding texture intensity above zero to enable. Original ratio preserves cover proportions inside a uniform book slot.
- Animated bookshelf & ISBN catalogue opens a full-screen book-by-book gallery. Swipe or use arrows; Play rotates every four seconds while the gallery is visible. Tap the cover to open your reader, or use ISBN lookup. In a paginated widget, tapping the page number also opens the gallery. The home widget itself still switches pages discretely.
- ISBN lookup validates ISBN-10/13 checksums; EPUB identifiers and CBZ ComicInfo ISBN/GTIN fields are read on import/refresh. Existing books can be refreshed or assigned an ISBN manually. PDF ISBN extraction is not implemented. Title/author lookup is available when no ISBN is known. A valid checksum does not confirm the edition exists.
- Open Library, Google Books and WorldCat are external browser destinations. This feature does not borrow or download books, or retrieve catalogue metadata into LibreShelf. No network permission is added.
- An 8 MiB in-memory rendered-cover cache supplements the existing persistent cover files. The source retains the app ID and library preference format; upgrade with the same signing key.

Validation: XML and ZIP structural checks and isolated ISBN checksum tests. Android SDK compilation and device validation remain required.


## 0.4.0 — Favorites & Cover Flow
- Stars are shared library bookmarks, independent of permanent pins, and stored by document URI. Existing pins are not automatically starred.
- Tap the star beside a book in the library or the catalogue. The Starred favorites button above Shelf appearance filters the main list.
- Under Shelf appearance choose global defaults or an individual widget, then select All books, Favorites first, or Favorites only. This combines with the existing Hybrid/Permanent/Dynamic mode. Optional gold badges appear on favorite covers. Existing stationary-pin rotation still takes precedence over page order.
- The catalogue shows perspective-tilted neighboring covers, supports swipes, neighboring cover taps, previous/next, automatic playback and ISBN lookup. The gallery favorites filter narrows the current shelf selection.
- Home-screen widgets retain paginated updates rather than continuous animation.
- Same application ID and storage keys; version code 4. No new permissions. Source-only release; Android compilation and device tests pending.

## 0.5.0 — Scale & Tiles

Under Shelf appearance & mode choose global defaults or a particular widget. Cover size: Small (legacy width cap 80 dp), Medium (105 dp), Large (140 dp), Extra large (190 dp). Actual dimensions shrink to fit the widget. Maximum books per row limits density. Tiles removes the shelf planks and uses compact row gaps; covers retain reader click targets, stars and rotation. Tap a row gap for settings or open the app directly. Resize the widget to accommodate larger covers. Fastlane metadata is included; add your real device screenshots before submission.

## 0.6.0 — Portable Catalogue

Use **Export library / favorites** on the main screen. Android's document picker saves favorites JSON, full library JSON, or a standalone HTML catalogue. HTML supports offline search, favorite/pin filters, optional cached PNG covers (up to 2 MB per image), and external catalogue links. JSON schemaVersion 1 is a portable metadata export, not a restorable backup: document URIs, paths, reader settings and ebook contents are excluded. Exports may reveal reading interests; share only deliberately. HTML is UTF-8 and escapes book metadata. Large catalogues with covers may be slow to open.

Custom cover width and height ratio, cover gap, gloss and additional binding styles are available in shelf appearance. Vertical gallery gestures are optional; widget paging is unchanged. Masonry, named collections and import remain future work.
