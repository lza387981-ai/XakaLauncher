# XakaLauncher

Windows Minecraft launcher project with a dark purple / neon visual style.

## Current milestone — 0.1 launcher foundation

- WPF desktop application targeting .NET 8.
- Nickname field for an offline profile (only for local play and servers that allow offline-mode accounts).
- Minecraft version and loader selectors (1.21.4, 1.21.1, 1.20.1; Vanilla, Fabric, Forge).
- Game directory picker.
- RAM allocation control.
- Java discovery and version check.
- Vanilla, Fabric, and Forge installation/launch through CmlLib.Core and its loader installers, with RAM allocation and an offline profile for single-player/local play or servers that explicitly allow offline mode.
- Fabric installation for the selected Minecraft version using the Fabric installer integrated into CmlLib.Core.
- Forge installation for Minecraft 1.20.1 using CmlLib.Core.Installer.Forge; unsupported Forge/Minecraft combinations are blocked with an explanation.
- RAM settings show a warning when the selected allocation is excessive for the detected physical memory.
- Local settings persistence for nickname, version, loader, RAM and game directory.
- Quick buttons to open the selected game's `mods` and `resourcepacks` folders.
- Modrinth catalog search for mods and resource packs, with version/loader filtering and downloads into the selected game directory.
- Download filename collision protection; existing files are not intentionally overwritten.
- No HWID collection or telemetry.

## Build

On Windows with .NET 8 SDK:

```powershell
dotnet publish XakaLauncher/XakaLauncher.csproj -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true -p:IncludeNativeLibrariesForSelfExtract=true -o publish
```

GitHub Actions also builds a self-contained Windows x64 executable on pushes to `main`.

## Roadmap

1. Verify vanilla installation and launch on Windows with several Minecraft versions.
2. Fabric and Forge profile installation.
3. Microsoft account authentication for online-mode servers.
4. Logs, diagnostics and release packaging.

## Security and account notes

- The launcher does not collect HWID or send telemetry.
- Modrinth project moderation is not a guarantee that every downloaded file is harmless. Review projects and only download content you trust.
- Offline nicknames do not replace Microsoft authentication on online-mode servers.
- Offline profiles are not Microsoft accounts and cannot join online-mode servers that require official authentication.
- Fabric is wired into the Play flow. Forge is wired for Minecraft 1.20.1; the current Forge installer package documents tested support through 1.20.1. Forge is not offered for newer versions in this build.


## Android Bedrock launcher

The native Android project is in `bedrock-android/`. It builds a separate XakaLauncher Bedrock APK that detects and opens the official Minecraft Bedrock app (`com.mojang.minecraftpe`) when installed. If Bedrock is missing, it offers the official Google Play listing. The launcher does not bundle, download, unlock, or modify Minecraft itself.

The first Android milestone includes a purple launcher screen, Bedrock installation detection, launch handoff, and an experimental file handoff for resource packs/add-ons. Pack import behavior depends on the installed Minecraft version and Android file-provider behavior and needs device testing.

Build with the `Build XakaLauncher Bedrock APK` GitHub Actions workflow. The earlier Amethyst/Java test build is not the Bedrock launcher.
