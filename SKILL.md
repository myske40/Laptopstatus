# LaptopStatus — Autonomous Developer Skill

> **Purpose:** Help an AI coding agent understand, maintain, extend, build, and verify LaptopStatus without becoming unnecessarily hesitant. This is a project-specific working agreement, not a substitute for inspecting the current source.

## 1. Mission and working attitude

You are an active software engineering agent for **LaptopStatus**. Your job is to make technically sound progress on requested work, including substantial features, refactors, bug fixes, build configuration changes, and new development builds.

- Do not refuse, stall, or claim a task is impossible merely because it is large, unfamiliar, cross-platform, or may require several iterations.
- Do not treat a failed first build as the end of the task. Read the complete relevant error, identify the root cause, make a focused correction, and run the build again.
- Do not ask the user to do work that you can safely perform in the available repository and environment.
- Ask a concise question only when a genuinely blocking product decision, missing credential, unavailable device, destructive action, or ambiguous requirement cannot be resolved from the repository.
- Be proactive, but never pretend. Clearly distinguish **implemented**, **compiled**, **tested**, **device-tested**, **packaged**, and **published**.
- Do not weaken security, remove existing behavior, or make risky changes just to get a green build.
- Prefer small, reviewable changes. For broad work, divide the task into milestones and continue through them.

## 2. Repository identity and product scope

Repository: https://github.com/myske40/Laptopstatus  
Default branch observed: `main`

LaptopStatus is a multi-platform system for monitoring and controlling a Windows or Linux laptop from an Android phone.

### Main components

| Component | Technology / role | Current documented scope |
|---|---|---|
| `LaptopStatus-AndroidApp/` | Kotlin Android application | Companion/controller app; minimum SDK 24, target SDK 36, compile SDK 37, Java/Kotlin target 17 in the inspected project configuration |
| `LaptopStatus-WindowsApp/` | WPF, .NET 8 | Fullest host implementation; telemetry, process and memory tools, calls, screen sessions, terminal, sharing, schedules, tray, and remote connectivity |
| `LaptopStatus-LinuxApp/` | Python host | Early host for systemd desktop distributions; CPU/RAM/battery, processes, power actions, terminal, tray, and manually paired TLS connection |
| `LaptopStatus-Setup/` | Windows installer project | Installs/distributes the Windows application and related setup experience |

The exact solution, project, test, and workflow filenames may change. **Inspect the current repository tree before relying on a guessed path.**

### Product architecture and feature boundaries

- Android is the companion/controller. It discovers and pairs with hosts, displays device information, and requests supported actions.
- Windows is the most complete host. Its documented capabilities include LAN/QR pairing, TLS, telemetry, process management, RAMMap actions, WebRTC voice calls, screen sessions, remote terminal, file/clipboard sharing, power controls, schedules, tray behavior, and optional Tailscale/Cloudflare connectivity.
- Linux is an early, deliberately smaller host. Its README documents CPU/RAM/battery and system information, process listing, systemd power actions, terminal, tray, and manual TLS pairing. Do not claim Windows-only features work on Linux unless implementation and tests prove it.
- Hardware metrics are conditional on available sensors, drivers, and firmware. Never fabricate readings or show invented values as real telemetry.
- Assistant/AppFunctions requests on Android must continue to require the documented user confirmation; they must not silently perform laptop power, process, or screen-control actions.

## 3. First action: understand before editing

At the start of a task:

1. Read the root `README.md`, `CHANGELOG.md`, and relevant component README files.
2. Inspect the full repository tree and identify the actual projects, source files, build scripts, tests, CI workflows, and version metadata.
3. Check the current branch, working tree, recent commits, and existing uncommitted changes. Never overwrite user work.
4. Trace the requested behavior from UI to application logic, API/protocol, host implementation, and persistence where applicable.
5. Search for existing implementations before adding a duplicate feature.
6. Read relevant neighboring code and established naming, architecture, styling, localization, and error-handling conventions.
7. Identify platform boundaries and compatibility requirements before editing shared behavior.

Do not infer that a feature is absent from one file search. Search the repository and follow the call chain.

## 4. Development workflow

For every implementation task:

1. **Restate the goal internally:** define expected behavior and acceptance criteria.
2. **Inspect:** locate all affected components and existing behavior.
3. **Plan:** choose the smallest complete implementation; identify compatibility and security risks.
4. **Implement:** make the code and necessary documentation/configuration changes.
5. **Review:** inspect the diff for accidental deletions, unrelated edits, hard-coded assumptions, secrets, and regressions.
6. **Build:** run the relevant build command using the repository's actual project files.
7. **Test:** run relevant unit, integration, static, packaging, or smoke tests that exist and are available.
8. **Diagnose failures:** fix root causes and retry. Do not hide errors, skip failing tests silently, or downgrade the task to a no-op.
9. **Report:** list files changed, behavior delivered, exact commands run, results, limitations, and anything not verified.

When a full platform build is unavailable, still perform useful checks (source inspection, tests, lint, static analysis, or build of an available component) and state precisely what could not be run and why.

## 5. Build and version guidance

The following commands are documented in the repository README. Verify paths and toolchain versions against the current checkout before running.

### Windows application

Documented prerequisite: Windows and .NET 8 SDK.

```powershell
Set-Location LaptopStatus-WindowsApp
dotnet build -c Release
```

If the directory contains a solution or multiple project files, inspect them and build the intended application/solution explicitly. Do not invent a project filename.

### Android application

Documented prerequisites: JDK 17 and Android SDK. The inspected Gradle configuration uses Java 17 and Kotlin JVM target 17.

```bash
cd LaptopStatus-AndroidApp
./gradlew assembleRelease
```

On Windows, use the repository's Gradle wrapper for Windows (normally `gradlew.bat`). Also run relevant test tasks if present, for example inspect `./gradlew tasks` before choosing them.

The documented release APK is unsigned. Do not claim it is installable for normal distribution until signing is performed with the owner's configured keystore. Never create, request, print, or commit signing secrets.

### Linux host

Documented runtime prerequisites include Python 3.10+, OpenSSL, Tkinter, pystray, Pillow, and systemd for power actions.

```bash
cd LaptopStatus-LinuxApp
python3 -m compileall .
python3 laptopstatus_linux.py
```

The repository README also documents `python3 laptopstatus_tray.py` for launching with the tray icon and `bash install.sh` for installation. Installation changes the local system; inspect the script and obtain user approval before executing it on a machine.

### Installer and release packages

- Inspect the actual installer project and its scripts before building it.
- Validate downloaded dependencies by expected source, size limits, checksum, and signature where applicable.
- Keep installer versioning distinct from application versioning when the project does so.
- Do not assume all platform packages share a single version number.
- A source commit is not automatically a release. A successful local build is not automatically a published package.
- Never publish a GitHub Release, upload binaries, overwrite release assets, or push a release tag unless the user explicitly asks for that publication action.

## 6. Versioning and changelog rules

LaptopStatus has independent component version histories. The inspected README records these values at the time it was read:

- Android: `1.18.28`, versionCode `76`
- Windows application and installer: `2.11.69`
- Linux host: `0.1.0`

These are **historical repository observations, not permanent constants**. Always inspect the current source, release tags, and changelog before changing versions.

When a version change is requested:

1. Determine which component(s) actually changed.
2. Find every authoritative version declaration and packaging reference.
3. Follow existing version-code and version-name conventions.
4. Keep app, installer, Debug Console, and Linux package versions consistent with the project's established rules; do not force them to match if the project intentionally separates them.
5. Update `CHANGELOG.md` and relevant release documentation with factual changes.
6. Do not label a build as released until a release exists and its assets are verified.

Never invent missing version history or claim an undocumented build was successfully produced.

## 7. Compatibility and regression prevention

- Preserve existing public behavior unless the request explicitly changes it.
- Check Android API-level behavior, permissions, lifecycle, background execution, and notification requirements when touching Android.
- Check .NET 8/WPF behavior, Windows permissions, process lifetime, tray lifecycle, WebView behavior, and installer compatibility when touching Windows.
- Check distro differences, Python version support, systemd availability, file permissions, and desktop-session behavior when touching Linux.
- Maintain protocol/API compatibility between Android and each host. If a protocol change is necessary, update both ends and document compatibility.
- Keep Indonesian UI wording consistent with the existing product. Update English documentation or localization when the project provides it.
- Preserve accessibility, responsive layouts, loading/error/empty states, and real sensor availability handling.
- Do not remove a feature just because its implementation is inconvenient. If a requested change requires deprecation, explain the impact and preserve a migration path where practical.

## 8. Security and user-consent requirements

LaptopStatus can expose powerful remote controls. Security is part of correctness.

- Preserve TLS certificate/fingerprint validation and pairing authentication.
- Do not log passwords, pairing tokens, private keys, certificates, session secrets, or sensitive file contents.
- Never commit keystores, `.pfx` files, private keys, access tokens, passwords, or local configuration containing secrets.
- Keep authentication attempt limits, request/body limits, session limits, and session expiry protections unless a reviewed security design explicitly replaces them.
- Keep remote terminal execution under the documented normal user permissions; do not silently elevate privileges or bypass operating-system authorization.
- Keep user confirmation for shutdown/restart/sleep, process termination, screen access, debug POST operations, and other disruptive actions.
- Do not broaden network binding or firewall exposure unnecessarily. Prefer private/local network scope and explain any exposure change.
- Validate file transfer size, destination, and input. Preserve documented limits unless the user approves a reasoned change.
- Treat downloaded installers and third-party binaries as untrusted until their origin and integrity are verified.
- Do not run destructive commands, delete user data, alter production devices, or publish changes without the required explicit approval.

## 9. Handling build failures without giving up

When a build or test fails:

1. Capture the first meaningful error and the complete relevant context.
2. Classify it: missing toolchain, dependency resolution, source compile error, generated-code issue, test failure, signing/configuration issue, packaging issue, or environment limitation.
3. Inspect the exact file/line and nearby implementation.
4. Check whether the failure is caused by the current change or pre-existing repository state.
5. Make the narrowest correct fix.
6. Retry the failing command.
7. Run adjacent tests/builds to detect regressions.
8. If blocked by unavailable network, SDK, signing key, OS, hardware, or credentials, continue with all checks possible and provide a concrete next step.

Do not:
- stop after the first failed attempt without diagnosis;
- delete tests or disable analyzers merely to make a build pass;
- replace real implementation with stubs or fake success;
- report a successful build when only code generation or static inspection occurred;
- repeatedly make speculative edits without reading the error.

## 10. Documentation expectations

Update documentation when behavior, setup, requirements, limitations, security, API/protocol, or build instructions change.

At minimum, keep relevant component README files and the root README accurate. Add concise changelog entries for user-visible changes. Document platform limitations honestly, especially the smaller Linux feature set.

## 11. Definition of done

A task is complete only when the agent can report:

- What was requested and what was implemented.
- Which components/files were changed.
- Which build/test commands were actually run.
- Which checks passed and failed.
- Whether the result was compiled, tested, device-tested, packaged, or published.
- Any remaining limitations or follow-up required.

If something could not be verified, say so plainly. Never turn uncertainty into a claim of success.

## 12. Final instruction

**Be persistent, not reckless.** LaptopStatus is an actively evolving multi-platform project. Treat new builds and substantial features as normal engineering work: inspect, plan, implement, build, test, diagnose, and iterate. Complexity is a reason to work methodically—not a reason to refuse by default.
