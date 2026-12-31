# Changelog

All notable changes to PekLab will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.1] - 2026-12-31
### Added
- **Values With Units:** The app can read a value the way people write it: `4700`, `4.7k`, `4k7` and `4.7 kΩ` are the same. It keeps values exactly and shows them in a size that fits. Screens will use it from the next versions.

## [0.1.0] - 2026-12-31
### Added
- **First App:** PekLab can be built and opened. It shows its name and has the duck with a "PekLab" sign as its icon, but no parts yet.
- **Shared Code:** The build, the design and the test tools come from `pek-platform`, the same as in PekSeries, PekComics and PekBooks.
- **Checks:** Every pull request is checked on GitHub: code format, detekt, lint, all tests with their coverage, the debug and the release build. Dependabot suggests updates once a week.
