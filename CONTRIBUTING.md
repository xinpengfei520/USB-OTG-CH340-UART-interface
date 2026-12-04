# Contributing

Thanks for taking the time to contribute! This project is a small hardware
library, so a few minutes of setup gets you a full build.

## Development setup

Requirements:

- JDK 17
- Android SDK 36 (`platforms;android-36`)
- Git

```bash
git clone https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface.git
cd USB-OTG-CH340-UART-interface

# Point Gradle at your SDK (git-ignored)
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties

# Build and test
./gradlew assembleDebug testDebugUnitTest
```

On Linux/Windows, set `ANDROID_HOME` or adjust `local.properties`.

## Workflow

1. Fork the repository and create a branch:
   `git checkout -b feat/short-description` or `fix/short-description`.
2. Make a focused change. Keep unrelated refactors out of the same PR.
3. Add or update tests when behavior changes.
4. Run `./gradlew assembleDebug testDebugUnitTest`.
5. Commit using [Conventional Commits](https://www.conventionalcommits.org/):
   - `feat: add Flow-based receive API`
   - `fix: stop reader thread on detach`
   - `docs: update targetSdk note`
   - `refactor: extract permission helper`
6. Open a pull request and fill in the template.

## Code style

- Kotlin official style; 4-space indentation.
- Public library members need `@JvmStatic` to remain Java-friendly.
- Log through `LogUtils`, not `android.util.Log`, inside the library.
- Put user-visible text in `res/values/strings.xml` and the localized variants.
- Do not modify `ch340-library/libs/CH34xUARTDriver.jar`.

## Hardware testing

If your change touches USB behavior, please mention:

- phone/tablet model and Android version;
- CH340 board/model (CH340G, CH340C, CH340N, CH341…);
- target device (Arduino, STM32, sensor, etc.);
- baud rate and wiring.

We cannot run hardware tests in CI, so this information is valuable.

## Documentation

The README exists in four languages. When you change the public API or setup
steps, update all four:

- `README.md` (English, default)
- `README.zh-CN.md`
- `README.ja.md`
- `README.ko.md`

Architecture changes belong in `docs/ARCHITECTURE.md` and
`docs/ARCHITECTURE.zh-CN.md`. Breaking changes also need a
`docs/MIGRATION.md` note and a `CHANGELOG.md` entry.

## Pull request checklist

- [ ] `./gradlew assembleDebug testDebugUnitTest` passes
- [ ] New behavior is covered by a unit test where possible
- [ ] Public API changes update the READMEs and `docs/`
- [ ] `CHANGELOG.md` has an entry under `[Unreleased]`
- [ ] No new dependency on `jcenter()` or `com.android.support`

## License

By contributing, you agree that your contributions are licensed under the
Apache License 2.0, the same license as this project.
