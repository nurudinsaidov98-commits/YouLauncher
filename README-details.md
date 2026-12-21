<div align="center">

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/banner-light.png">
  <img alt="YouLauncher — Minecraft launcher built on Material 3 Expressive" src="docs/banner-dark.png">
</picture>

<br>

[![Download](https://img.shields.io/github/v/release/nurudinsaidov98-commits/YouLauncher?style=for-the-badge&label=Download&color=3a6a43)](../../releases/latest)
![Windows](https://img.shields.io/badge/Windows-10%20%7C%2011-2f5f8f?style=for-the-badge&logo=windows11&logoColor=white)
[![Ubuntu 24.04](https://img.shields.io/badge/Ubuntu-24.04%20amd64-814568?style=for-the-badge&logo=ubuntu&logoColor=white)](#youlauncher-on-linux)
[![Arch Linux](https://img.shields.io/badge/Arch%20Linux-x86__64-236788?style=for-the-badge&logo=archlinux&logoColor=white)](#youlauncher-on-linux)
![Material 3 Expressive](https://img.shields.io/badge/Material%203-Expressive-8a4fff?style=for-the-badge&logo=materialdesign&logoColor=white)
[![Horizon](https://img.shields.io/badge/Horizon-Minecraft%20in%20Rust-f0795a?style=for-the-badge)](#-new-in-130-minecraft-in-rust)
[![License: MIT](https://img.shields.io/badge/License-MIT-e0a33a?style=for-the-badge)](LICENSE)

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Ely.by](https://img.shields.io/badge/Ely.by-accounts-35a37c?style=flat-square)
![Modrinth](https://img.shields.io/badge/Modrinth-mods-1bd96a?style=flat-square&logo=modrinth&logoColor=white)
![CurseForge](https://img.shields.io/badge/CurseForge-mods-f16436?style=flat-square&logo=curseforge&logoColor=white)

**[English](#-english)** &nbsp;•&nbsp; **[Русский](#-русский)**

<sub>Unofficial launcher, not affiliated with Mojang or Microsoft · Неофициальный лаунчер, не связан с Mojang и Microsoft</sub>

</div>

---

## YouLauncher on Linux

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/cards/arch-release-en-light.png">
  <img alt="YouLauncher 1.3.1 comes to Arch Linux. x86-64, pacman." src="docs/cards/arch-release-en-dark.png" width="100%">
</picture>

**Теперь и на Arch Linux.** На Arch и Ubuntu 24.04 (x86‑64) проверены Vanilla 26.3 и Fabric 1.21.1 с Sodium. Java для лаунчера входит в оба пакета.

**Now on Arch Linux.** Vanilla 26.3 and Fabric 1.21.1 with Sodium were tested on Arch and Ubuntu 24.04 (x86‑64). Both packages include Java for the launcher.

### Скачать 1.3.1 · Download 1.3.1

<table>
  <tr>
    <td width="33%" align="center" valign="top">
      <a href="../../releases/download/v1.3.1/youlauncher-1.3.1-1-x86_64.pkg.tar.zst"><img src="docs/cards/download-arch.png" width="100%" alt="Arch Linux (x86-64)"></a><br>
      <a href="../../releases/download/v1.3.1/youlauncher-1.3.1-1-x86_64.pkg.tar.zst">.pkg.tar.zst</a> · <a href="../../releases/download/v1.3.1/youlauncher-1.3.1-1-x86_64.pkg.tar.zst.sha256">SHA-256</a>
    </td>
    <td width="33%" align="center" valign="top">
      <a href="../../releases/download/v1.3.1/YouLauncher-1.3.1-linux-amd64.deb"><img src="docs/cards/download-ubuntu.png" width="100%" alt="Ubuntu 24.04 (amd64)"></a><br>
      <a href="../../releases/download/v1.3.1/YouLauncher-1.3.1-linux-amd64.deb">.deb</a> · <a href="../../releases/download/v1.3.1/YouLauncher-1.3.1-linux-amd64.deb.sha256">SHA-256</a>
    </td>
    <td width="33%" align="center" valign="top">
      <a href="../../releases/download/v1.3.1/YouLauncher-1.3.1-Setup.exe"><img src="docs/cards/download-windows.png" width="100%" alt="Windows 10 / 11"></a><br>
      <a href="../../releases/download/v1.3.1/YouLauncher-1.3.1-Setup.exe">Installer / .exe</a> · <a href="../../releases/download/v1.3.1/YouLauncher-1.3.1-windows.zip">Portable ZIP</a>
    </td>
  </tr>
</table>

[Страница релиза / Release notes](../../releases/tag/v1.3.1)

<details>
  <summary>Анимация анонса Ubuntu · Ubuntu launch animation</summary>
  <p align="center">
    <img src="docs/cards/linux-release-motion.gif" width="304" alt="The YouLauncher window stays in place as a springy Material 3 transition changes the desktop from Windows to Ubuntu.">
  </p>
</details>

<details>
  <summary>Arch Linux · установка / installation</summary>

Проверьте пакет и установите его через <code>pacman</code>. Verify the download and install it with <code>pacman</code>.

```bash
sha256sum -c youlauncher-1.3.1-1-x86_64.pkg.tar.zst.sha256
sudo pacman -U ./youlauncher-1.3.1-1-x86_64.pkg.tar.zst
```

Откройте **YouLauncher** из меню приложений или командой `youlauncher`. При удалении через `sudo pacman -R youlauncher` миры и настройки сохраняются.

Open **YouLauncher** from the app menu or run `youlauncher`. Removing the package with `sudo pacman -R youlauncher` keeps your worlds and settings. The [PKGBUILD](packaging/arch/PKGBUILD) is available in this repository.

</details>

<details>
  <summary>Ubuntu · установка и совместимость / installation and compatibility</summary>

Verify the download and install it from your downloads folder:

```bash
sha256sum -c YouLauncher-1.3.1-linux-amd64.deb.sha256
sudo apt install ./YouLauncher-1.3.1-linux-amd64.deb
```

Open **YouLauncher** from the app menu. Install a newer package to update. Saved online sessions require an unlocked Secret Service keyring. Microsoft sign-in requires a build with an approved client ID. Horizon, Discord activity, instance shortcuts and the one-click Temurin installer are Windows features.

Откройте **YouLauncher** из меню приложений. Для обновления установите новый пакет поверх текущего. Команда `sudo apt remove youlauncher` сохраняет миры и настройки. Данные и кэш по умолчанию находятся в `~/.local/share/youlauncher` и `~/.cache/youlauncher`. Лаунчер учитывает `XDG_DATA_HOME` и `XDG_CACHE_HOME`. Для сохранения онлайн-сессий нужна разблокированная связка ключей Secret Service. Вход Microsoft доступен в сборках с одобренным ID приложения.

Build on Ubuntu with JDK 21, `fakeroot` and `dpkg-dev` using `./gradlew packageDeb`.

</details>

---

## 🌍 English

### A launcher that feels like a modern Android app

**YouLauncher** is a Minecraft: Java Edition launcher for Windows, Ubuntu and Arch Linux, built with **Material 3 Expressive**. Buttons, cards, menus, indicators and transitions use M3 Expressive components. Colors can follow your wallpaper, the game version or a color you choose.

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/cards/features-en-light.png">
  <img alt="Material 3 Expressive, Horizon in Rust, mods and modpacks, mod load, Discord activity, honest and safe" src="docs/cards/features-en-dark.png" width="100%">
</picture>

### ⚡ New in 1.3.0: Minecraft in Rust

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/cards/horizon-en-light.png">
  <img alt="Minecraft in Rust: Horizon right inside YouLauncher" src="docs/cards/horizon-en-dark.png" width="100%">
</picture>

[Horizon](https://github.com/horizon-rust/horizon) is Minecraft: Java Edition 26.3 rewritten in Rust, and in YouLauncher it is simply another kind of instance.

- **One click away** — pick **Horizon** next to Fabric and NeoForge in the new-instance wizard. The launcher downloads the release, the Minecraft files from Mojang and Java, prepares Horizon's resources once per version and starts the game.
- **Its own mod store** — the Mods tab of a Horizon instance opens Horizon's reviewed registry: Zoom, FPS Counter, Minimap, Keystrokes, Coordinates HUD and more, with what each mod may do written out.
- **Every file checked** — the release by SHA-256, mods by size, SHA-256 and their author's signature; mods taken down from the registry are turned off before launch.

<p align="center">
  <img src="docs/screens/en/horizon-mods-dark.png" width="100%" alt="Horizon's mod store in a Horizon instance">
</p>

<sub>Horizon is a young project by its own authors: Java mods don't run in it and FPS is still lower than in regular Minecraft. YouLauncher only installs and starts it.</sub>

### 🆕 Also new in 1.2

<p align="center">
  <img src="docs/screens/en/accent-picker-dark.png" width="100%" alt="Custom accent color picker with shimmer">
</p>

- 🎨 **Your own accent color** — the palette button at the end of the accent row opens a picker; turn on **Shimmer** and the whole theme slowly flows between two colors.
- 🎮 **Discord activity** — your profile shows the modpack you play or what you browse in the launcher.
- 📦 **Modpacks in one click**, 💾 **games stay on the drive you choose**, 🔔 **update right from the notice**, 🐞 **Report a bug** with versions filled in.

### ✨ Material 3 Expressive, all the way

<table>
<tr>
<td width="50%" valign="top">

**🌀 Springy motion**<br>
Every animation is a physical spring from the M3 motion scheme. Pick how bouncy it feels: *Standard*, *Bouncy* or *Jelly*.

**🔷 Shape morphing**<br>
Buttons change shape when pressed, loading indicators morph between M3 shapes, progress bars are wavy.

**🎨 Dynamic color**<br>
The whole palette is built from one seed color — a preset or any color from the palette picker, even shimmering between two — from your wallpaper, or from the game version you pick.

</td>
<td width="50%" valign="top">

**🖌️ Your color for every element**<br>
All 35 color roles of the M3 scheme can be set individually: tonal palettes, HCT sliders, HEX, live WCAG contrast check.

**🌄 Living backgrounds**<br>
28 built-in wallpapers and live backgrounds drawn by code, depth parallax, blur, your own pictures — even a separate one for each instance.

**🏷️ Version emblems**<br>
The key feature of each Minecraft update is drawn as a composition of M3 shapes in the version picker.

</td>
</tr>
</table>

<div align="center">
  <img src="docs/screens/en/wizard-dark.png" width="49%" alt="Version picker with emblem">
  <img src="docs/screens/en/settings-colors-dark.png" width="49%" alt="Custom colors for every element">
  <img src="docs/screens/en/settings-background-dark.png" width="49%" alt="Live backgrounds">
  <img src="docs/screens/en/profile-dark.png" width="49%" alt="Profile panel">
</div>

### 🎮 Everything for playing

- **Any version** — releases, snapshots and old versions, downloaded only from official Mojang servers and verified with SHA-1.
- **Mod loaders** — Fabric, Quilt, Forge and NeoForge, with version choice and one-click loader updates.
- **Mods, resource packs, shaders and modpacks** from **Modrinth** and **CurseForge**: a dependency window before installing, multi-select with one *Install all* dialog, update checks, mod sets.
- **Modpacks** — install any modpack from the catalog with one click as a new instance; import `.mrpack`, CurseForge and MultiMC/Prism; export to `.mrpack` and Prism.
- **Accounts** — offline, **Ely.by** (skins, two-factor sign-in) and **Microsoft** (official servers and Realms; the password is entered only on the Microsoft website). Tokens are stored in Windows Credential Manager, the password is never saved.
- **Discord activity** — your profile shows the modpack you play (name, loader, Minecraft version, time in game) or what you browse in the launcher; names can be hidden or the activity turned off.
- **Horizon (Minecraft in Rust)** — create an instance of [Horizon](https://github.com/horizon-rust/horizon), Minecraft Java Edition 26.3 rewritten in Rust: the launcher downloads the release, prepares its resources from the Minecraft files and starts it. Java mods do not run in it; its own mods (minimap, zoom, FPS, keystrokes and more) install from Horizon's reviewed registry.
- **Instances** — change the game version with a mod compatibility check, repair files, scheduled backups, servers from `servers.dat` with ping, screenshots and worlds.
- **Java** — picked automatically for every version, downloaded from Mojang or Eclipse Temurin.
- **Comfort** — command palette (`Ctrl+K`), hotkeys, compact and mini window modes, Windows notifications, auto-update with hash check, English and Russian.
- **Light on memory** — about 250–300 MB of RAM with all the animations on.

<div align="center">
  <img src="docs/screens/en/instance-overview-dark.png" width="49%" alt="Instance page">
  <img src="docs/screens/en/project-light.png" width="49%" alt="Mod page">
  <img src="docs/screens/en/home-live-waves-light.png" width="49%" alt="Light theme">
  <img src="docs/screens/en/palette-dark.png" width="49%" alt="Command palette">
</div>

### 🧩 Instances: installed and catalog side by side

<p align="center">
  <img src="docs/screens/gif/drag-en.gif" width="100%" alt="Dragging a mod from the catalog to install it and back to remove it">
</p>

- **Installed | Catalog** — mods, resource packs and shaders: what you have on the left, the Modrinth or CurseForge catalog of the same type, filtered for the instance, on the right. Drag the divider to resize.
- **Drag and drop** — drag a mod onto the catalog to remove it (with *Undo*), drag a catalog project onto the installed list to install it.
- **Sorters right at the divider** — newest, largest, enabled or with updates first; the catalog by relevance, downloads, follows or date.
- **Pill tabs** in M3 Expressive with a springy indicator, and a separate **Shaders** tab.
- **Mod load** — while you play, the built-in Java profiler shows which mods load the CPU and memory the most, plus average CPU, peak memory and GC pauses. Everything stays on your computer.

<p align="center">
  <img src="docs/screens/gif/tabs-en.gif" width="100%" alt="Pill tabs and the mod load widget">
</p>

### 💿 The installer is Material 3 too

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/screens/setup/en/showcase-light.png">
  <img src="docs/screens/setup/en/showcase-dark.png" width="100%" alt="YouLauncher installer: welcome, choosing a drive, done">
</picture>

Even installing YouLauncher looks like the launcher itself: a living background of M3 shapes and spinning gears, shapes that morph from step to step, springy transitions. **Welcome → What's inside → Pick a drive → Installing → Done.** Under a minute, no admin rights.

### 📥 Download

For Ubuntu 24.04 and Arch Linux on x86‑64, see the [Linux downloads](#youlauncher-on-linux).

<table>
<tr>
<th width="50%">💿 Installer &nbsp;<sup>recommended</sup></th>
<th width="50%">📦 Portable</th>
</tr>
<tr>
<td align="center" valign="top">
<br>
<code>YouLauncher-&lt;version&gt;-Setup.exe</code>
<br><br>
Run it, pick a drive and a folder, done.<br>Shortcuts and an entry in Windows <i>Apps</i> included.
<br><br>
<a href="../../releases/latest"><img src="https://img.shields.io/badge/Download-Installer-3a6a43?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Download the installer"></a>
<br><br>
</td>
<td align="center" valign="top">
<br>
<code>YouLauncher-&lt;version&gt;-windows.zip</code>
<br><br>
Unzip anywhere and run<br><code>YouLauncher-App\YouLauncher.exe</code>.
<br><br>
<a href="../../releases/latest"><img src="https://img.shields.io/badge/Download-Portable%20.zip-8a5a3a?style=for-the-badge&logo=files&logoColor=white" alt="Download the portable zip"></a>
<br><br>
</td>
</tr>
</table>

| | 💿 Installer | 📦 Portable |
|---|:---:|:---:|
| How to start | Material 3 setup wizard | Unzip and run the `.exe` |
| Choose drive and folder | ✅ with a free-space check; games and data stay on the chosen drive | ✅ wherever you unzip it |
| Desktop and Start menu shortcuts | ✅ | — |
| Listed in Windows *Apps*, uninstall from there | ✅ | — (just delete the folder) |
| Admin rights | not needed | not needed |
| Java bundled | ✅ | ✅ |
| Auto-update | ✅ | ✅ |
| Where your data lives | `%APPDATA%\YouLauncher` | `%APPDATA%\YouLauncher`, or a `data` folder beside the `.exe` if you add an empty `portable.txt` |

Uninstalling keeps your instances, worlds and settings unless you tick *Also remove my data*, so a reinstall brings everything back.
<details>
<summary><b>🛠️ Build from source</b></summary>

<br>

Requires JDK 21 (Gradle can download it for you).

```bat
gradlew.bat run          :: run from sources
gradlew.bat test         :: unit tests
gradlew.bat exportApp    :: portable build in YouLauncher-App\YouLauncher.exe
gradlew.bat exportZip    :: YouLauncher-<version>-windows.zip
gradlew.bat packageSetup :: YouLauncher-<version>-Setup.exe (Material 3 installer)
gradlew.bat packageMsi   :: MSI installer
```

| Option | How | Purpose |
|---|---|---|
| CurseForge API key | env `YOULAUNCHER_CURSEFORGE_KEY` | Embeds the key so the CurseForge catalog works for everyone. Without it users can enter their own key in Settings. |
| Update repository | `-PupdateRepo=owner/repo` or env `YOULAUNCHER_UPDATE_REPO` | The launcher checks this repository's releases for updates. |
| Microsoft sign-in | `-PmsClientId=<id>` or env `YOULAUNCHER_MS_CLIENT_ID` | Application (client) ID of your Azure app (personal accounts, public client flows on). Mojang must approve the app for the Minecraft API: [request form](https://aka.ms/mce-reviewappid). Without the ID the Microsoft button is hidden. |
| Version | `-PappVersion=v1.2.0` | Overrides the version from `build.gradle.kts`. |

Launch arguments: `YouLauncher.exe --launch <instance-id>` starts an instance right away (used by desktop shortcuts), `--open <screen>` opens a screen (`home`, `library`, `mods`, `accounts`, `console`, `settings`, `settings:<section>`, `instance:<id>`, `profile`).

</details>

---

## 🌏 Русский

### Лаунчер, который ощущается как современное Android-приложение

**YouLauncher** — лаунчер Minecraft: Java Edition для Windows, Ubuntu и Arch Linux в стиле **Material 3 Expressive**. Кнопки, карточки, меню, индикаторы и переходы используют компоненты M3 Expressive. Палитра может подстраиваться под обои, версию игры или выбранный вами цвет.

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/cards/features-ru-light.png">
  <img alt="Material 3 Expressive, Horizon на Rust, моды и сборки, нагрузка модов, активность в Discord, честно и безопасно" src="docs/cards/features-ru-dark.png" width="100%">
</picture>

### ⚡ Новое в 1.3.0: Minecraft на Rust

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/cards/horizon-ru-light.png">
  <img alt="Minecraft на Rust: Horizon прямо в YouLauncher" src="docs/cards/horizon-ru-dark.png" width="100%">
</picture>

[Horizon](https://github.com/horizon-rust/horizon) — это Minecraft: Java Edition 26.3, переписанный на Rust, и в YouLauncher он просто ещё один вид экземпляра.

- **В одну кнопку** — выберите **Horizon** рядом с Fabric и NeoForge в мастере создания. Лаунчер скачает релиз, файлы Minecraft с серверов Mojang и Java, один раз на версию подготовит ресурсы Horizon и запустит игру.
- **Свой магазин модов** — вкладка «Моды» у экземпляра Horizon открывает его проверяемый реестр: Zoom, FPS Counter, Minimap, Keystrokes, Coordinates HUD и другие, у каждого мода видно, что ему разрешено.
- **Каждый файл проверен** — релиз по SHA-256, моды по размеру, SHA-256 и подписи автора; снятые с реестра моды выключаются перед запуском.

<p align="center">
  <img src="docs/screens/horizon-mods-dark.png" width="100%" alt="Магазин модов Horizon в экземпляре Horizon">
</p>

<sub>Horizon — молодой проект своих авторов: Java-моды в нём не работают, а FPS пока ниже, чем в обычном Minecraft. YouLauncher только устанавливает и запускает его.</sub>

### 🆕 Ещё новое в 1.2

<p align="center">
  <img src="docs/screens/accent-picker-dark.png" width="100%" alt="Свой цвет акцента с переливанием">
</p>

- 🎨 **Свой цвет акцента** — кнопка-мольберт в конце ряда цветов открывает палитру; включите **«Переливание»**, и вся тема будет плавно перетекать между двумя цветами.
- 🎮 **Активность в Discord** — в профиле видно сборку, в которую вы играете, или что вы смотрите в лаунчере.
- 📦 **Сборки одной кнопкой**, 💾 **игры на выбранном диске**, 🔔 **обновление прямо из уведомления**, 🐞 **«Сообщить об ошибке»** с заполненными версиями.

### ✨ Material 3 Expressive от и до

<table>
<tr>
<td width="50%" valign="top">

**🌀 Пружинные анимации**<br>
Каждое движение — физическая пружина из схемы движения M3. Упругость на выбор: *Стандарт*, *Упругие* или *Желе*.

**🔷 Морфинг форм**<br>
Кнопки меняют форму при нажатии, индикаторы загрузки перетекают между формами M3, полосы прогресса волнистые.

**🎨 Динамический цвет**<br>
Вся палитра строится из одного цвета — готового или любого из палитры, даже переливающегося между двумя, — из ваших обоев или из выбранной версии игры.

</td>
<td width="50%" valign="top">

**🖌️ Свой цвет для каждого элемента**<br>
Все 35 цветовых ролей схемы M3 настраиваются по отдельности: тональные палитры, ползунки HCT, HEX, проверка контраста WCAG.

**🌄 Живые фоны**<br>
28 встроенных обоев и живые фоны, нарисованные кодом, параллакс по глубине, размытие, свои картинки — даже отдельные для каждого экземпляра.

**🏷️ Эмблемы версий**<br>
Главная новинка каждого обновления Minecraft нарисована композицией из форм M3 прямо в выборе версии.

</td>
</tr>
</table>

<div align="center">
  <img src="docs/screens/wizard-dark.png" width="49%" alt="Выбор версии с эмблемой">
  <img src="docs/screens/settings-colors-dark.png" width="49%" alt="Свои цвета элементов">
  <img src="docs/screens/settings-background-dark.png" width="49%" alt="Живые фоны">
  <img src="docs/screens/profile-dark.png" width="49%" alt="Панель профиля">
</div>

### 🎮 Всё для игры

- **Любая версия** — релизы, снапшоты и старые версии, только с официальных серверов Mojang, с проверкой SHA-1.
- **Загрузчики модов** — Fabric, Quilt, Forge и NeoForge, выбор версии и обновление загрузчика в один клик.
- **Моды, ресурспаки, шейдеры и сборки** из **Modrinth** и **CurseForge**: окно зависимостей перед установкой, выбор нескольких модов галочками и одно окно «Установить всё», проверка обновлений, наборы модов.
- **Сборки** — любая сборка из каталога ставится одной кнопкой в новый экземпляр; импорт `.mrpack`, CurseForge и MultiMC/Prism; экспорт в `.mrpack` и Prism.
- **Аккаунты** — офлайн, **Ely.by** (скины, двухфакторная защита) и **Microsoft** (официальные серверы и Realms; пароль вводится только на сайте Microsoft). Токены хранятся в диспетчере учётных данных Windows, пароль не сохраняется.
- **Активность в Discord** — в профиле видно сборку, в которую вы играете (название, загрузчик, версия Minecraft, время в игре), или что вы смотрите в лаунчере; названия можно скрыть, активность — выключить.
- **Horizon (Minecraft на Rust)** — экземпляр [Horizon](https://github.com/horizon-rust/horizon), Minecraft Java Edition 26.3, переписанного на Rust: лаунчер скачивает релиз, готовит ресурсы из файлов Minecraft и запускает игру. Java-моды в нём не работают, зато его собственные моды (миникарта, зум, FPS, нажатия клавиш и другие) ставятся из проверяемого реестра Horizon.
- **Экземпляры** — смена версии игры с проверкой модов, починка файлов, резервные копии по расписанию, серверы из `servers.dat` с пингом, скриншоты и миры.
- **Java** — подбирается под каждую версию автоматически, скачивается с серверов Mojang или Eclipse Temurin.
- **Удобство** — палитра команд (`Ctrl+K`), горячие клавиши, компактный и мини-режим окна, уведомления Windows, автообновление с проверкой хеша, русский и английский языки.
- **Лёгкий** — около 250–300 МБ памяти со всеми анимациями.

<div align="center">
  <img src="docs/screens/instance-overview-dark.png" width="49%" alt="Страница экземпляра">
  <img src="docs/screens/project-light.png" width="49%" alt="Страница мода">
  <img src="docs/screens/home-live-waves-light.png" width="49%" alt="Светлая тема">
  <img src="docs/screens/palette-dark.png" width="49%" alt="Палитра команд">
</div>

### 🧩 Экземпляры: установленное и каталог рядом

<p align="center">
  <img src="docs/screens/gif/drag-ru.gif" width="100%" alt="Мод перетаскивается из каталога в установленное и обратно">
</p>

- **Установлено | Каталог** — моды, ресурспаки и шейдеры: слева то, что стоит, справа каталог Modrinth или CurseForge того же типа под версию экземпляра. Разделитель можно тянуть.
- **Перетаскивание** — мод в каталог — удалить (с кнопкой «Отменить»), проект из каталога в установленное — поставить.
- **Сортировщики прямо у разделителя** — сначала новые, тяжёлые, включённые или с обновлениями; каталог по релевантности, загрузкам, подписчикам, дате.
- **Вкладки-таблетки** M3 Expressive с пружинным индикатором и отдельная вкладка **«Шейдеры»**.
- **Нагрузка модов** — во время игры встроенный профилировщик Java показывает, какие моды больше всего нагружают процессор и память, а ещё среднюю загрузку, пик памяти и паузы сборщика. Всё остаётся на вашем компьютере.

<p align="center">
  <img src="docs/screens/gif/tabs-ru.gif" width="100%" alt="Вкладки-таблетки и виджет нагрузки модов">
</p>

### 💿 Установщик тоже в Material 3

<picture>
  <source media="(prefers-color-scheme: light)" srcset="docs/screens/setup/showcase-light.png">
  <img src="docs/screens/setup/showcase-dark.png" width="100%" alt="Установщик YouLauncher: приветствие, выбор диска, готово">
</picture>

Даже установка выглядит как сам лаунчер: живой фон из фигур M3 и вращающихся шестерёнок, фигуры перетекают из шага в шаг, пружинные переходы. **Приветствие → Возможности → Выбор диска → Установка → Готово.** Меньше минуты, без прав администратора.

### 📥 Скачать

Пакеты для Ubuntu 24.04 и Arch Linux на x86‑64 доступны в [разделе Linux](#youlauncher-on-linux).

<table>
<tr>
<th width="50%">💿 Установщик &nbsp;<sup>рекомендуем</sup></th>
<th width="50%">📦 Портативная версия</th>
</tr>
<tr>
<td align="center" valign="top">
<br>
<code>YouLauncher-&lt;версия&gt;-Setup.exe</code>
<br><br>
Запустите, выберите диск и папку — готово.<br>Ярлыки и запись в «Приложениях» Windows в комплекте.
<br><br>
<a href="../../releases/latest"><img src="https://img.shields.io/badge/%D0%A1%D0%BA%D0%B0%D1%87%D0%B0%D1%82%D1%8C-%D0%A3%D1%81%D1%82%D0%B0%D0%BD%D0%BE%D0%B2%D1%89%D0%B8%D0%BA-3a6a43?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Скачать установщик"></a>
<br><br>
</td>
<td align="center" valign="top">
<br>
<code>YouLauncher-&lt;версия&gt;-windows.zip</code>
<br><br>
Распакуйте в любую папку и запустите<br><code>YouLauncher-App\YouLauncher.exe</code>.
<br><br>
<a href="../../releases/latest"><img src="https://img.shields.io/badge/%D0%A1%D0%BA%D0%B0%D1%87%D0%B0%D1%82%D1%8C-%D0%90%D1%80%D1%85%D0%B8%D0%B2%20.zip-8a5a3a?style=for-the-badge&logo=files&logoColor=white" alt="Скачать архив"></a>
<br><br>
</td>
</tr>
</table>

| | 💿 Установщик | 📦 Портативная |
|---|:---:|:---:|
| Как начать | Мастер установки в Material 3 | Распаковать и запустить `.exe` |
| Выбор диска и папки | ✅ с проверкой свободного места; игры и данные остаются на выбранном диске | ✅ куда распакуете |
| Ярлыки на рабочем столе и в «Пуске» | ✅ | — |
| Есть в «Приложениях» Windows, удаление оттуда | ✅ | — (просто удалить папку) |
| Права администратора | не нужны | не нужны |
| Java внутри | ✅ | ✅ |
| Автообновление | ✅ | ✅ |
| Где хранятся данные | `%APPDATA%\YouLauncher` | `%APPDATA%\YouLauncher` или папка `data` рядом с `.exe`, если положить пустой `portable.txt` |

При удалении экземпляры, миры и настройки остаются, если не отметить «Удалить и мои данные», — после переустановки всё вернётся.
<details>
<summary><b>🛠️ Сборка из исходников</b></summary>

<br>

Нужен JDK 21 (Gradle может скачать его сам).

```bat
gradlew.bat run          :: запуск из исходников
gradlew.bat test         :: тесты
gradlew.bat exportApp    :: портативная сборка в YouLauncher-App\YouLauncher.exe
gradlew.bat exportZip    :: архив YouLauncher-<версия>-windows.zip
gradlew.bat packageSetup :: YouLauncher-<версия>-Setup.exe (установщик в Material 3)
gradlew.bat packageMsi   :: установщик MSI
```

| Параметр | Как задать | Зачем |
|---|---|---|
| Ключ CurseForge API | переменная `YOULAUNCHER_CURSEFORGE_KEY` | Ключ встраивается в сборку, и каталог CurseForge работает у всех. Без него пользователь может ввести свой ключ в настройках. |
| Репозиторий обновлений | `-PupdateRepo=владелец/репозиторий` или `YOULAUNCHER_UPDATE_REPO` | Лаунчер проверяет релизы этого репозитория. |
| Вход через Microsoft | `-PmsClientId=<id>` или `YOULAUNCHER_MS_CLIENT_ID` | ID приложения Azure (личные аккаунты, включены public client flows). Mojang должна одобрить приложение для Minecraft API: [форма заявки](https://aka.ms/mce-reviewappid). Без ID кнопки входа через Microsoft нет. |
| Версия | `-PappVersion=v1.2.0` | Вместо версии из `build.gradle.kts`. |

Аргументы запуска: `YouLauncher.exe --launch <id>` сразу запускает экземпляр (так работают ярлыки на рабочем столе), `--open <экран>` открывает экран (`home`, `library`, `mods`, `accounts`, `console`, `settings`, `settings:<раздел>`, `instance:<id>`, `profile`).

</details>

---

<div align="center">

### 🖼️ Gallery · Галерея

<img src="docs/screens/emblems-dark.png" width="92%" alt="Version emblems drawn from M3 shapes · Эмблемы версий из форм M3">
<br><sub>Version emblems drawn from Material 3 shapes · Эмблемы версий из форм Material 3</sub>
<br><br>
<img src="docs/screens/wallpapers-dark.png" width="92%" alt="Built-in wallpapers · Встроенные обои">
<br><sub>Built-in wallpapers, drawn by code · Встроенные обои, нарисованные кодом</sub>

</div>

---

<div align="center">

Made by **[Eroun97](https://github.com/nurudinsaidov98-commits)** together with **[Claude](https://github.com/claude)** (Anthropic) and **[Codex](https://github.com/codex)** (OpenAI).<br>
Создан **[Eroun97](https://github.com/nurudinsaidov98-commits)** вместе с **[Claude](https://github.com/claude)** (Anthropic) и **[Codex](https://github.com/codex)** (OpenAI).

</div>

---

<div align="center">

**License · Лицензия — [MIT](LICENSE)**: use it, change it, build your own launcher on top of it · берите, меняйте и делайте на его основе своё.
Third-party components are listed in [NOTICE](NOTICE) · сторонние компоненты перечислены в [NOTICE](NOTICE).
Icons: Material Symbols (Apache 2.0) · Fonts: Google Sans Flex, Google Sans Code (OFL 1.1).

<sub>“Minecraft” is a trademark of Mojang Synergies AB. YouLauncher is not affiliated with or endorsed by Mojang or Microsoft and does not distribute game files: they are downloaded from official Mojang servers on your computer.<br>
«Minecraft» — товарный знак Mojang Synergies AB. YouLauncher не связан с Mojang и Microsoft и не распространяет файлы игры: они скачиваются с официальных серверов Mojang на вашем компьютере.</sub>

</div>
