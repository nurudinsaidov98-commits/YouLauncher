<div align="center">

<picture><source media="(prefers-color-scheme: light)" srcset="docs/readme/hero-light.svg"><img src="docs/readme/hero-dark.svg" alt="YouLauncher — Minecraft launcher with Material 3 Expressive" width="100%"></picture>

[![Latest release](https://img.shields.io/github/v/release/nurudinsaidov98-commits/YouLauncher?style=flat-square&color=6750A4&label=Release)](../../releases/latest)
[![Stars](https://img.shields.io/github/stars/nurudinsaidov98-commits/YouLauncher?style=flat-square&color=6750A4)](../../stargazers)
[![License](https://img.shields.io/badge/license-MIT-625B71?style=flat-square)](LICENSE)

**[Download · Скачать](#download--скачать)** · **[Features · Возможности](#features--возможности)** · **[Documentation · Документация](README-details.md)** · **[Changelog](CHANGELOG.md)**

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

## Material You

<picture><source media="(prefers-color-scheme: light)" srcset="docs/readme/design-light.svg"><img src="docs/readme/design-dark.svg" alt="Dynamic color, spring motion and shape morphing" width="100%"></picture>

<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/home-light.png"><img src="docs/screens/en/home-dark.png" alt="Actual YouLauncher home screen" width="100%"></picture>

Expressive motion, dynamic color, shape morphing and 35 customizable color roles.  
Пружинные анимации, динамические цвета, морфинг форм и 35 настраиваемых цветовых ролей.

<div align="center">
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/settings-colors-light.png"><img src="docs/screens/en/settings-colors-dark.png" alt="Color customization" width="49%"></picture>
<picture><source media="(prefers-color-scheme: light)" srcset="docs/screens/en/wizard-light.png"><img src="docs/screens/en/wizard-dark.png" alt="Material shapes in the version picker" width="49%"></picture>
</div>

## Features · Возможности

| | |
| :--- | :--- |
| **Material 3 Expressive**<br>Dynamic color, living backgrounds and spring animations.<br>Динамический цвет, живые фоны и пружинные анимации. | **Mods & modpacks**<br>Modrinth, CurseForge, dependencies and import/export.<br>Моды, сборки, зависимости и импорт/экспорт. |
| **Instances · Экземпляры**<br>Fabric, Quilt, Forge, NeoForge, backups and repair.<br>Загрузчики, резервные копии и восстановление. | **Mod load · Нагрузка модов**<br>Local CPU and memory profiling.<br>Локальный профилировщик CPU и памяти. |
| **Accounts · Аккаунты**<br>Offline, Ely.by and Microsoft in approved builds.<br>Офлайн, Ely.by и Microsoft в одобренных сборках. | **Horizon**<br>Install and launch the independent Rust project on Windows.<br>Установка и запуск независимого Rust-проекта на Windows. |

<details>
<summary><b>Motion showcase · Демонстрация анимаций</b></summary>

<img src="docs/screens/gif/drag-en.gif" alt="Drag and drop mods" width="100%">

<img src="docs/screens/gif/tabs-en.gif" alt="Spring motion and mod load widget" width="100%">

</details>

## What's new · Что нового

**1.3.1 — Arch Linux and Ubuntu 24.04**

Vanilla 26.3 and Fabric 1.21.1 with Sodium were tested on both Linux distributions according to the release documentation. Both packages bundle Java for the launcher. Horizon, Discord activity, instance shortcuts and the one-click Temurin installer are Windows features.

Vanilla 26.3 и Fabric 1.21.1 с Sodium проверены на обоих дистрибутивах согласно документации релиза. Java для лаунчера включена в оба пакета. Horizon, активность Discord, ярлыки экземпляров и установка Temurin одной кнопкой доступны на Windows.

[Release notes · Примечания к релизу](docs/releases/v1.3.1.md) · [Full changelog · Все изменения](CHANGELOG.md)

## Documentation · Документация

[English](README-details.md#-english) · [Русский](README-details.md#-русский) · [Linux installation](README-details.md#youlauncher-on-linux) · [Gallery · Галерея](README-details.md#-gallery--галерея) · [Report a bug · Сообщить об ошибке](../../issues)

---

<div align="center">

Made by **Eroun97** together with **Claude** (Anthropic).

[MIT License](LICENSE) · [Third-party notices](NOTICE)

Icons: Material Symbols (Apache 2.0) · Fonts: Google Sans Flex, Google Sans Code (OFL 1.1).

<sub>Unofficial Minecraft launcher, not affiliated with Mojang or Microsoft. Game files are downloaded from official Mojang servers.<br>Неофициальный лаунчер, не связан с Mojang и Microsoft. Файлы игры скачиваются с официальных серверов Mojang.</sub>

</div>
