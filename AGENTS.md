# Thruster Build Notes

This file documents the Gradle/build behavior for the `Simulated-Project/thruster` module so future agents do not guess.

## Scope

These notes apply to everything under `Simulated-Project/thruster/`.

## Project shape

- Root module file: `Simulated-Project/thruster/build.gradle`
- Shared Gradle logic: `Simulated-Project/thruster/buildSrc/src/main/groovy/`
- Common sources: `Simulated-Project/thruster/common/`
- NeoForge loader sources: `Simulated-Project/thruster/neoforge/`

The module uses the multiloader setup:

- `common/build.gradle` applies `multiloader-common`
- `neoforge/build.gradle` applies `multiloader-loader`

## Version source

Do not guess the output version from the jar name already in `build/libs`.

The authoritative version for this module is:

- `Simulated-Project/thruster/gradle.properties`
- key: `mod_version`

As of this note:

- `mod_version=1.2.1`

## Artifact naming

Artifact base names come from `buildSrc/src/main/groovy/multiloader-common.gradle`:

```groovy
archivesName = "${mod_id}-${project.name}-${minecraft_version}"
```

For the NeoForge jar, that produces names like:

- `tr4shy_thruster-neoforge-1.21.1-1.2.1.jar`

Current output directory:

- `Simulated-Project/thruster/neoforge/build/libs/`

## Correct build command

From `Simulated-Project/`, use:

```powershell
./gradlew.bat :thruster:neoforge:jar
```

This is the normal jar task that has been used successfully in this workspace.

## Why builds fail in Codex sometimes

The most common failure here is not a Java compile error. It is the Gradle wrapper/cache failing inside the sandbox.

Typical sandbox failure:

- Gradle cannot create the wrapper lock file under a sandboxed `.gradle` path
- or Gradle cannot download the wrapper/distribution because network access is blocked

Typical symptoms:

- `Could not create parent directory for lock file ... gradle-9.4.1-bin.zip.lck`
- `Permission denied: getsockopt`
- wrapper download/network errors before any project compilation starts

If that happens, rerun the exact same Gradle command outside the sandbox with escalation. Do not treat that as a project compile failure.

## What to verify after builds

After a successful build, confirm:

1. `BUILD SUCCESSFUL` appeared.
2. The jar exists in `thruster/neoforge/build/libs/`.
3. The filename version matches `thruster/gradle.properties`.

## Current known warnings

These warnings are currently known and not build blockers:

- deprecation warnings around `addLayer(Supplier<Supplier<RenderType>>)` in `ThrusterBlocks.java`
- occasional deprecation notes from `LiquidFuelThrusterBlockEntity.java`

Do not report these as new failures unless they change to actual compilation errors.
