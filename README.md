# Sudoku

Life is puzzling enough. Just plain old sudokus, without ads.

Android app (Kotlin, Jetpack Compose). No network permission; progress stays on the phone.

## Build

JDK 21 and the Android SDK (`sdk.dir=...` in `local.properties`):

```sh
./gradlew testDebugUnitTest installDebug
```

## Release

Published in the Potloodgum F-Droid repo (https://fdroid.potloodgum.com/repo), kept in `~/Projects/mistysteps/fdroid`.
Signing key: `~/Keystores/potloodgum/sudoku-release.jks`, password in the git-ignored `keystore.properties`.
Back both up: without them installed users get no updates.

For a new version: raise `versionCode` and `versionName` in `app/build.gradle.kts`, add a changelog, run
`./gradlew clean testDebugUnitTest lintRelease assembleRelease`, copy the APK to the repo as
`com.potloodgum.sudoku_<versionCode>.apk`, run `fdroid update` and `cf deploy` from its `site` folder.

Changing the puzzle generator changes which puzzle a number gives.

## Credits

Poems: public-domain excerpts from [PoetryDB](https://poetrydb.org). Font: Inter Tight (SIL OFL). Licence: GPL-3.0.
