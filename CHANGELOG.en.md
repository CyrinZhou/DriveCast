# DriveCast changelog

[中文](CHANGELOG.md) · [Project home](README.en.md) · [Releases](https://github.com/CyrinZhou/DriveCast/releases)

Independent DriveCast releases only. Android versionCode equals the zero-based build count plus one. Keep the dedicated signing key and increase the build count for each public release. [Inherited version history](docs/history/UPSTREAM-CHANGELOG.en.md).

## 1.0.2 (build count 2)

- Replaced old Sponsor, email, survey, remote donor source and inherited-platform payment resources with DriveCast support.
- Moved upstream copyright to third-party notices and linked in-app help to the complete manual.
- Added a documentation index, bilingual user guides, FAQ, permissions/data and support pages, separating platform history and protocol research.
- Bound the independent supporter directory to the DriveCast product, without importing another project's donor records.
- Retains the same application ID and dedicated key; connection, recovery and capture protocols are unchanged.

## 1.0.1 (build count 1)

- Moved project, issues, APK publication, update discovery and history to CyrinZhou/DriveCast.
- Added the supplied Douyin link and code, with preview and original-image saving.
- Added APK-derived metadata, hashes, certificate fingerprint and public Latest fallback when the API is unavailable.
- Hosted checks and signing passed. Local validation: 176 JVM, 7 capture runtime and 1 public-update acceptance test, with no Lint errors.

## 1.0.0 (build count 0, local delivery)

- New independent ID `com.cyrin.drivecast` and signing key, coexisting with the old package.
- Redesigned Home/theme, active reconnect, CarLife, M Power, media/camera/screen sources, notification overlay and supplied payment images.
- The update source was not enabled; install 1.0.1 or later manually first.
