# Contributing to BExceptMod

Thank you for helping improve BExceptMod! Bug reports, suggestions, and pull
requests are welcome.

## Proposing changes

- **Bugs or ideas:** Open an issue describing what happened or what you would
  like to see. For bug reports, include the Minecraft and Fabric versions,
  reproduction steps, and relevant logs when possible.
- **Code changes:** Create a branch, keep the change focused, and open a pull
  request against `main`.
- Describe the problem, your changes, and any visible effects on the mod in the
  pull request.

## Before opening a pull request

- [ ] The change is limited to its stated purpose.
- [ ] Affected Minecraft versions and possible effects on other supported
  versions have been checked.
- [ ] The build succeeds.
- [ ] Documentation and translations have been updated where needed.
- [ ] No credentials, private data, or generated build files have been added.

The Fabric mod currently supports Minecraft **1.21.11, 26.1, 26.2, and
26.3**. Forge support is available for Minecraft **1.20.1** with Forge
**47.4.28**. Run the default Fabric 26.2 build locally with:

```sh
./gradlew clean build
```

To build the Forge variant locally, use its separate Gradle 8.8 wrapper:

```sh
cd forge
./gradlew clean build
```

The Forge JAR is written to `build/forge/libs/` at the repository root.

For a targeted Fabric build, use the matching dependency versions from
[`.github/workflows/build.yml`](./.github/workflows/build.yml), for example:

```sh
./gradlew clean build \
  -Pminecraft_version=1.21.11 \
  -Pfabric_api_version=0.141.6+1.21.11 \
  -Pmodmenu_version=17.0.1 \
  -Pcloth_config_version=21.11.153
```

Fabric builds use Java 25 to run Gradle; Minecraft 1.21.11 is compiled with
Java 21. The Forge build uses Java 17.
