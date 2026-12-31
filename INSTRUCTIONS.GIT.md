# Git, Stonecutter & Release Guide

This repository builds every supported Minecraft version from one shared source tree
using [Stonecutter](https://stonecutter.kikugie.dev/).

## Branch

- **`main`** is the single release branch. Pushing to it builds every version and
  publishes each one to Modrinth, CurseForge and GitHub Releases.
- Feature/fix branches can be merged into `main` through a pull request.

## Supported versions

Every stable release from 1.20 through 26.4.1 is registered in `settings.gradle.kts`
and configured in `stonecutter.properties.toml`:

- 1.20.x (Java 17): `1.20`, `1.20.1`, `1.20.2`, `1.20.3`, `1.20.4`
- 1.20.5+ (Java 21): `1.20.5`, `1.20.6`, `1.21` through `1.21.11`
- 26.x (Java 25): `26.1`, `26.1.1`, `26.1.2`, `26.2`, `26.3`, `26.4`, `26.4.1`

The active editing target is **26.2** (see `stonecutter.gradle.kts` and
`vcsVersion` in `settings.gradle.kts`).

## Building

```bash
# Build every version
./gradlew build

# Build one version
./gradlew :26.2:build
./gradlew :1.21.11:build
```

Each version produces its jar in `versions/<mc-version>/build/libs/`, named
`lifesteal-v<mod-version>+mc-<mc-version>.jar`.

## Version branches in source

Use Stonecutter comment directives for version-specific code:

```java
//? if >=1.21 {
// modern API
//?} else {
// legacy API
//?}
```

After adding or changing directives, normalize the shared source back to the active
version with:

```bash
./gradlew "Reset active project"
```

Do not commit source while it is switched to a different active version.

## Versioning

`mod.version` in `stonecutter.properties.toml` is shared across all versions. The full
published version is:

```
v${mod.version}+mc-${minecraft_version}
```

Bump `mod.version` before every release. Duplicate versions are rejected before
publishing.

## Releasing

1. Bump `mod.version` in `stonecutter.properties.toml` on a branch and merge it into
   `main`.
2. The push to `main` runs `.github/workflows/publish.yml`.
3. The matrix builds each version and publishes
   `v<mod.version>+mc-<mc-version>` to Modrinth, CurseForge and a GitHub Release.

## Maintainer secrets

Set these once in GitHub: **Settings → Secrets and variables → Actions**:

- `MODRINTH_TOKEN` — Modrinth PAT with *Create versions* scope.
- `CURSEFORGE_TOKEN` — CurseForge upload API token.

`GITHUB_TOKEN` is provided automatically. Modrinth/CurseForge project IDs are stored
in `.github/workflows/publish.yml`.
