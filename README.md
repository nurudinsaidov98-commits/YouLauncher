<div align="center">

<picture><source media="(prefers-color-scheme: light)" srcset="docs/readme/hero-light.svg"><img src="docs/readme/hero-dark.svg" alt="YouLauncher — Minecraft launcher with Material 3 Expressive" width="100%"></picture>

[![Latest release](https://img.shields.io/github/v/release/nurudinsaidov98-commits/YouLauncher?style=flat-square&color=3A714E&label=Release)](../../releases/latest)
[![Stars](https://img.shields.io/github/stars/nurudinsaidov98-commits/YouLauncher?style=flat-square&color=3A714E)](../../stargazers)
[![License](https://img.shields.io/badge/license-MIT-8B6236?style=flat-square)](LICENSE)

**[Download · Скачать](#download--скачать)** · **[Interface · Интерфейс](#interface--интерфейс)** · **[Features · Возможности](#features--возможности)** · **[Documentation · Документация](README-details.md)** · **[Changelog](CHANGELOG.md)**

[English documentation](README-details.md#-english) · [Документация на русском](README-details.md#-русский)

Minecraft: Java Edition launcher for Windows and Linux, built with Kotlin and Compose Multiplatform.

Лаунчер Minecraft: Java Edition для Windows и Linux на Kotlin и Compose Multiplatform.

</div>

## Download · Скачать

<div align="center">
<a href="../../releases/download/v1.3.1/YouLauncher-1.3.1-Setup.exe"><picture><source media="(prefers-color-scheme: light)" srcset="docs/readme/windows-light.svg"><img src="docs/readme/windows-dark.svg" alt="Download Windows installer" width="32%"></picture></a>
<a href="../../releases/download/v1.3.1/YouLauncher-1.3.1-linux-amd64.deb"><picture><source media="(prefers-color-scheme: light)" srcset="docs/readme/ubuntu-light.svg"><img src="docs/readme/ubuntu-dark.svg" alt="Download Ubuntu package" width="32%"></picture></a>
<a href="../../releases/download/v1.3.1/youlauncher-1.3.1-1-x86_64.pkg.tar.zst"><picture><source media="(prefers-color-scheme: light)" srcset="docs/readme/arch-light.svg"><img src="docs/readme/arch-dark.svg" alt="Download Arch Linux package" width="32%"></picture></a>
</div>

| Platform · Платформа | Packages · Пакеты |
| :--- | :--- |
| Windows 10 / 11 | [Installer (.exe)](../../releases/download/v1.3.1/YouLauncher-1.3.1-Setup.exe) · [Portable ZIP](../../releases/download/v1.3.1/YouLauncher-1.3.1-windows.zip) |
| Ubuntu 24.04 (amd64) | [DEB](../../releases/download/v1.3.1/YouLauncher-1.3.1-linux-amd64.deb) · [SHA-256](../../releases/download/v1.3.1/YouLauncher-1.3.1-linux-amd64.deb.sha256) |
| Arch Linux (x86-64) | [Package](../../releases/download/v1.3.1/youlauncher-1.3.1-1-x86_64.pkg.tar.zst) · [SHA-256](../../releases/download/v1.3.1/youlauncher-1.3.1-1-x86_64.pkg.tar.zst.sha256) |

[Latest release · Последний релиз](../../releases/latest) · [Installation and compatibility · Установка и совместимость](README-details.md#youlauncher-on-linux)

## Interface · Интерфейс

<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/home-light.png"><img src="docs/screens/en/home-dark.png" alt="Actual YouLauncher home screen" width="100%"></picture>

Your instances, play time and shortcuts are together on the home screen. Switch to a compact window or use the command palette with `Ctrl+K`.

На главном экране собраны экземпляры, время игры и быстрые действия. Доступны компактный режим и палитра команд `Ctrl+K`.

<div align="center">
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/instance-overview-light.png"><img src="docs/screens/en/instance-overview-dark.png" alt="Instance overview" width="49%"></picture>
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/library-light.png"><img src="docs/screens/en/library-dark.png" alt="Library" width="49%"></picture>
</div>

## Material You

<picture><source media="(prefers-color-scheme: light)" srcset="docs/readme/design-light.svg"><img src="docs/readme/design-dark.svg" alt="Dynamic color, spring motion and shape morphing" width="100%"></picture>

Expressive motion, dynamic color, shape morphing and 35 customizable color roles.  
Пружинные анимации, динамические цвета, морфинг форм и 35 настраиваемых цветовых ролей.

<div align="center">
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/settings-colors-light.png"><img src="docs/screens/en/settings-colors-dark.png" alt="Color customization" width="49%"></picture>
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/wizard-light.png"><img src="docs/screens/en/wizard-dark.png" alt="Material shapes in the version picker" width="49%"></picture>
</div>

### Personalize every detail · Настройте каждую деталь

<picture><source media="(prefers-color-scheme: light)" srcset="docs/readme/highlights-light.svg"><img src="docs/readme/highlights-dark.svg" alt="Living backgrounds, version emblems and mod load" width="100%"></picture>

The theme can follow a wallpaper, Minecraft version or a manually selected color. Choose Standard, Bouncy or Jelly motion; configure individual color roles with contrast checks and use separate backgrounds for instances.

Палитра может зависеть от обоев, версии Minecraft или выбранного цвета. Выбирайте характер анимаций, настраивайте цветовые роли с проверкой контраста и отдельные фоны для экземпляров.

<div align="center">
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/settings-background-light.png"><img src="docs/screens/en/settings-background-dark.png" alt="Background customization" width="49%"></picture>
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/home-live-waves-light.png"><img src="docs/screens/en/home-live-waves-dark.png" alt="Living backgrounds" width="49%"></picture>
</div>

## Features · Возможности

| | |
| :--- | :--- |
| **Material 3 Expressive**<br>Dynamic color, living backgrounds and spring animations.<br>Динамический цвет, живые фоны и пружинные анимации. | **Mods & modpacks**<br>Modrinth, CurseForge, dependencies and import/export.<br>Моды, сборки, зависимости и импорт/экспорт. |
| **Instances · Экземпляры**<br>Fabric, Quilt, Forge, NeoForge, backups and repair.<br>Загрузчики, резервные копии и восстановление. | **Mod load · Нагрузка модов**<br>Local CPU and memory profiling.<br>Локальный профилировщик CPU и памяти. |
| **Accounts · Аккаунты**<br>Offline, Ely.by and Microsoft in approved builds.<br>Офлайн, Ely.by и Microsoft в одобренных сборках. | **Horizon**<br>Install and launch the independent Rust project on Windows.<br>Установка и запуск независимого Rust-проекта на Windows. |

| **Java & versions**<br>Automatic Java selection; releases, snapshots and older versions.<br>Автоподбор Java, релизы, снапшоты и старые версии. | **Comfort · Удобство**<br>Hotkeys, compact modes and updates with hash checks.<br>Горячие клавиши, компактные режимы и проверка хешей обновлений. |

## Mods & modpacks · Моды и сборки

Discover projects from Modrinth and CurseForge, install compatible dependencies, import and export packs and manage installed content beside the catalog.

Находите проекты на Modrinth и CurseForge, устанавливайте зависимости, импортируйте и экспортируйте сборки и управляйте установленным контентом рядом с каталогом.

<div align="center">
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/instance-mods-light.png"><img src="docs/screens/en/instance-mods-dark.png" alt="Installed mods and catalog" width="49%"></picture>
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/project-light.png"><img src="docs/screens/en/project-dark.png" alt="Mod project page" width="49%"></picture>
</div>

### Mod load · Нагрузка модов

<img src="docs/screens/en/modload-dark.png" alt="Local Java profiler and mod load statistics" width="100%">

CPU, memory and garbage collection statistics are processed locally during gameplay.  
Статистика процессора, памяти и сборщика мусора обрабатывается локально во время игры.

## Horizon · Minecraft in Rust

<img src="docs/screens/en/horizon-mods-dark.png" alt="Horizon mod registry inside YouLauncher" width="100%">

[Horizon](https://github.com/horizon-rust/horizon) is an independent Rust project available as a separate instance type on Windows. YouLauncher installs and launches it. Java mods do not run in Horizon.

[Horizon](https://github.com/horizon-rust/horizon) — независимый проект на Rust, доступный как отдельный тип экземпляра на Windows. YouLauncher устанавливает и запускает его. Java-моды в Horizon не поддерживаются.

## Motion showcase · Демонстрация анимаций

<details>
<summary><b>Motion showcase · Демонстрация анимаций</b></summary>

<img src="docs/screens/gif/drag-en.gif" alt="Drag and drop mods" width="100%">

<img src="docs/screens/gif/tabs-en.gif" alt="Spring motion and mod load widget" width="100%">

</details>

## Installer · Установщик

<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/setup/en/showcase-light.png"><img src="docs/screens/setup/en/showcase-dark.png" alt="Material 3 installer" width="100%"></picture>

The Windows setup wizard shares the launcher’s expressive design and lets you choose where to install it. Linux packages use the native package managers.

Мастер установки Windows использует тот же выразительный дизайн и позволяет выбрать место установки. Пакеты Linux устанавливаются штатными менеджерами пакетов.

## Gallery · Галерея

<div align="center">
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/profile-light.png"><img src="docs/screens/en/profile-dark.png" alt="Profile" width="49%"></picture>
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/palette-light.png"><img src="docs/screens/en/palette-dark.png" alt="Command palette" width="49%"></picture>
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/emblems-light.png"><img src="docs/screens/emblems-dark.png" alt="Version emblems based on Material shapes" width="49%"></picture>
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/wallpapers-light.png"><img src="docs/screens/wallpapers-dark.png" alt="Built-in backgrounds" width="49%"></picture>
</div>

## What's new · Что нового

**1.3.1 — Arch Linux and Ubuntu 24.04**

Vanilla 26.3 and Fabric 1.21.1 with Sodium were tested on both Linux distributions according to the release documentation. Both packages bundle Java for the launcher. Horizon, Discord activity, instance shortcuts and the one-click Temurin installer are Windows features.

Vanilla 26.3 и Fabric 1.21.1 с Sodium проверены на обоих дистрибутивах согласно документации релиза. Java для лаунчера включена в оба пакета. Horizon, активность Discord, ярлыки экземпляров и установка Temurin одной кнопкой доступны на Windows.

[Release notes · Примечания к релизу](docs/releases/v1.3.1.md) · [Full changelog · Все изменения](CHANGELOG.md)

## Documentation · Документация

[English](README-details.md#-english) · [Русский](README-details.md#-русский) · [Linux installation](README-details.md#youlauncher-on-linux) · [Gallery · Галерея](README-details.md#-gallery--галерея) · [Report a bug · Сообщить об ошибке](../../issues)

---

<div align="center">

Made by **[Eroun97](https://github.com/nurudinsaidov98-commits)** together with **[Claude](https://github.com/claude)** (Anthropic) and **[Codex](https://github.com/codex)** (OpenAI).<br>
Создан **[Eroun97](https://github.com/nurudinsaidov98-commits)** вместе с **[Claude](https://github.com/claude)** (Anthropic) и **[Codex](https://github.com/codex)** (OpenAI).

[MIT License](LICENSE) · [Third-party notices](NOTICE)

Icons: Material Symbols (Apache 2.0) · Fonts: Google Sans Flex, Google Sans Code (OFL 1.1).

<sub>Unofficial Minecraft launcher, not affiliated with Mojang or Microsoft. Game files are downloaded from official Mojang servers.<br>Неофициальный лаунчер, не связан с Mojang и Microsoft. Файлы игры скачиваются с официальных серверов Mojang.</sub>

</div>
