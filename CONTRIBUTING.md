# Contributing
Compose Generator is a community-driven project. This means that we are open for feature requests or suggestions for improvement.
Apart from that, feel free to fork this project and send us some code contributions via pull request.

In every case please read the [Code of Conduct](https://github.com/spicelang/intellij-spice/blob/main/CODE_OF_CONDUCT.md) before contributing.

## Security issues
Please do **not** open issues on GitHub! Please read our [Security Policy](https://github.com/spicelang/intellij-spice/blob/main/SECURITY.md) and contact us via non-public ways, e.g. per mail: [contact@chillibits.com](mailto:contact@chillibits.com).

## Feature request and bugs
If you want to contribute by reporting a bug (except a security issue) or you want to send in a feature request, please navigate to the [issues section](https://github.com/spicelang/intellij-spice/issues). Issues that are easy to work on and appropriate for beginners are marked as 'good first issue'. Feel free to claim one of those issues by commenting that you want to do so. After we assign you to the issue, you can start working on the problem / feature request. Please open a pull request qhen you're done with the work and please only work on one issue at once.

## Releasing
Releases are made by the [release workflow](.github/workflows/release.yml). To release a new version, open a pull request, that
1. sets `pluginVersion` in `gradle.properties`, if it is not set to the new version already, and
2. moves the entries of the "Unreleased" section in `CHANGELOG.md` to a section for that version. `./gradlew patchChangelog` does this.

After merging it, tag the merge commit on `main` with the version and push the tag:
```sh
git switch main && git pull
git tag 1.0.15 && git push origin 1.0.15
```
The workflow tests and builds the plugin, publishes it to the JetBrains Marketplace and creates the GitHub release.
It fails, if the tag does not match `pluginVersion`, `CHANGELOG.md` has no section for it, or the commit is not on `main`.
If it fails for another reason before the plugin is published, run it again under "Actions".

If publishing succeeded and only the GitHub release failed, do not run the workflow again, as it would upload the same version
a second time. Create the release by hand instead:
```sh
git switch --detach 1.0.15
./gradlew buildPlugin
./gradlew -q --no-configuration-cache getChangelog --project-version=1.0.15 --no-header > build/notes.md
gh release create 1.0.15 build/distributions/intellij-spice-1.0.15.zip --verify-tag --title v1.0.15 --notes-file build/notes.md
```

The workflow needs the secret `PUBLISH_TOKEN`, a [Marketplace token](https://plugins.jetbrains.com/author/me/tokens). To sign the
plugin, it also needs [`CERTIFICATE_CHAIN`, `PRIVATE_KEY` and `PRIVATE_KEY_PASSWORD`](https://plugins.jetbrains.com/docs/intellij/plugin-signing.html).
