import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.Base64
import java.util.concurrent.TimeUnit

plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.compose") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
    id("org.jetbrains.compose") version "1.12.2"
}

val buildOs = System.getProperty("os.name").lowercase()
val buildingOnLinux = buildOs.startsWith("linux")
val buildingOnWindows = buildOs.startsWith("windows")

group = "app.youlauncher"
// Версию релиза можно передать из тега: -PappVersion=v1.2.0 (так делает GitHub Actions).
version = (findProperty("appVersion") as String?)?.removePrefix("v")?.takeIf { it.isNotBlank() } ?: if (buildingOnLinux) "1.3.1-beta.1" else "1.3.0"

// Каталог сборки при не-ASCII пути проекта переносится в settings.gradle.kts (см. комментарий там).

object Versions {
    const val material3 = "1.12.0-alpha03"
    const val compose = "1.12.2"
    const val materialKolor = "5.0.1"
    const val ktor = "3.6.0"
    const val coroutines = "1.11.0"
    const val serialization = "1.12.0"
    const val jna = "5.19.1"
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.compose.material3:material3:${Versions.material3}")
    implementation("org.jetbrains.compose.components:components-resources:${Versions.compose}")
    implementation("com.materialkolor:material-kolor:${Versions.materialKolor}")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:${Versions.coroutines}")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:${Versions.serialization}")
    implementation("io.ktor:ktor-client-core:${Versions.ktor}")
    implementation("io.ktor:ktor-client-java:${Versions.ktor}")
    implementation("io.ktor:ktor-client-content-negotiation:${Versions.ktor}")
    implementation("io.ktor:ktor-serialization-kotlinx-json:${Versions.ktor}")
    // JNA: Windows Credential Manager для токенов и скругление углов окна без рамки через DWM.
    implementation("net.java.dev.jna:jna-platform:${Versions.jna}")
    // Ktor пишет журнал через SLF4J; свои журналы у лаунчера отдельные, поэтому подключаем пустую реализацию.
    runtimeOnly("org.slf4j:slf4j-nop:2.0.17")

    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:${Versions.coroutines}")
    testImplementation("io.ktor:ktor-client-mock:${Versions.ktor}")
    @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
    testImplementation(compose.uiTest)
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
            "androidx.compose.foundation.ExperimentalFoundationApi",
            "androidx.compose.animation.ExperimentalSharedTransitionApi",
            "androidx.compose.ui.ExperimentalComposeUiApi",
            "kotlinx.coroutines.ExperimentalCoroutinesApi",
            "kotlinx.serialization.ExperimentalSerializationApi",
        )
    }
}

// Ключ CurseForge лаунчера встраивается в сборку из переменной окружения YOULAUNCHER_CURSEFORGE_KEY
// на машине, где собирается приложение. В репозиторий и в кэш сборки Gradle он не попадает.
val buildSecretsDir = layout.buildDirectory.dir("generated/build-secrets")
val generateBuildSecrets by tasks.registering {
    group = "youlauncher"
    description = "Встраивает ключ CurseForge из переменной окружения в ресурсы сборки"
    outputs.dir(buildSecretsDir)
    outputs.upToDateWhen { false }
    outputs.cacheIf { false }
    // Версия и репозиторий обновлений тоже идут в ресурс сборки (одна версия для jar, MSI и «О программе»).
    val appVersion = project.version.toString()
    val updateRepo = (project.findProperty("updateRepo") as String?) ?: System.getenv("YOULAUNCHER_UPDATE_REPO")
    val msClientId = (project.findProperty("msClientId") as String?) ?: System.getenv("YOULAUNCHER_MS_CLIENT_ID")
    inputs.property("version", appVersion)
    doLast {
        val dir = buildSecretsDir.get().asFile
        dir.deleteRecursively()
        dir.mkdirs()
        val lines = mutableListOf("version=$appVersion")
        updateRepo?.trim()?.takeIf { Regex("[\\w.-]+/[\\w.-]+").matches(it) }?.let { lines += "updateRepo=$it" }
        // ID приложения Azure для входа через Microsoft: общедоступный клиент, не секрет. Без него кнопки входа нет.
        msClientId?.trim()?.takeIf { Regex("[0-9a-fA-F-]{36}").matches(it) }?.let { lines += "msClientId=$it" }
        // Переменная прежнего названия тоже принимается, чтобы не задавать ключ заново.
        val key = (System.getenv("YOULAUNCHER_CURSEFORGE_KEY") ?: System.getenv("TERRANE_CURSEFORGE_KEY"))?.trim().orEmpty()
        // Сообщения сборки на ASCII: консоль PowerShell по умолчанию не в UTF-8.
        if (key.isEmpty()) {
            logger.lifecycle("CurseForge key NOT embedded: YOULAUNCHER_CURSEFORGE_KEY is not set in this terminal")
        } else {
            // Маска только прячет ключ от поиска по тексту в jar, это не шифрование.
            val mask = "youlauncher-build".toByteArray()
            val bytes = key.toByteArray().mapIndexed { i, b -> (b.toInt() xor mask[i % mask.size].toInt()).toByte() }.toByteArray()
            lines += "curseforge=" + Base64.getEncoder().encodeToString(bytes)
            logger.lifecycle("CurseForge key embedded into the build")
        }
        File(dir, "youlauncher-build.properties").writeText(lines.joinToString("\n") + "\n")
    }
}

// NOTICE со списком лицензий кладётся в ресурсы приложения (экран «О программе»).
tasks.processResources {
    from(layout.projectDirectory.file("NOTICE")) { rename { "NOTICE.txt" } }
    from(generateBuildSecrets)
}

tasks.test {
    useJUnitPlatform()
    // Тесты не ходят в сеть и не трогают реальный AppData.
    systemProperty("youlauncher.home", layout.buildDirectory.dir("test-home").get().asFile.absolutePath)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "app.youlauncher.resources"
    generateResClass = always
}

// Иконка и лицензия копируются в каталог сборки, чтобы путь к ним в @argfile jpackage был ASCII.
val stagePackaging by tasks.registering(Copy::class) {
    from(
        layout.projectDirectory.file("packaging/youlauncher.ico"),
        layout.projectDirectory.file("packaging/youlauncher.png"),
        layout.projectDirectory.file("NOTICE"),
    )
    into(layout.buildDirectory.dir("packaging"))
    rename("NOTICE", "NOTICE.txt")
}

tasks.withType<org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask>().configureEach {
    dependsOn(stagePackaging)
    if (targetFormat == TargetFormat.Deb) {
        // Compose writes freeArgs verbatim to jpackage's argument file.
        // gnome-menus provides /usr/share/desktop-directories for xdg-desktop-menu in the Debian postinst.
        freeArgs.addAll("--linux-package-deps", "\"libsecret-1-0, xdg-utils, gnome-menus, libgl1, libasound2t64 | libasound2\"")
    }
}

// Образ рантайма не кладём в кэш сборки: восстановленная из кэша пустая папка ломала упаковку.
tasks.matching { it.name == "createRuntimeImage" }.configureEach { outputs.cacheIf { false } }

val jdk21Home: Provider<String> = javaToolchains.launcherFor {
    languageVersion = JavaLanguageVersion.of(21)
}.map { it.metadata.installationPath.asFile.absolutePath }

compose.desktop {
    application {
        mainClass = "app.youlauncher.MainKt"
        javaHome = jdk21Home.get()
        // Память: живых данных у лаунчера десятки мегабайт, поэтому сборщик Serial (у G1 около 50 МБ служебных структур),
        // куча растёт по мере нужды и отдаётся системе после сборки, потолок 768 МБ. Кэш GPU-ресурсов Skia 96 МБ.
        // Отзывчивость: стартовая куча 64 МБ и пороги метаданных классов и кэша кода с запасом, иначе в первые минуты
        // идут полные сборки мусора по 50–80 мс («Metadata/CodeCache GC Threshold»). Кэш классов (AppCDS) собирается
        // на компьютере пользователя (см. ClassCache); без архива Java работает как обычно.
        jvmArgs += listOf(
            "-Dfile.encoding=UTF-8", "-Xss2m",
            "-XX:+UseSerialGC", "-Xms64m", "-Xmx768m", "-XX:MinHeapFreeRatio=10", "-XX:MaxHeapFreeRatio=25",
            "-XX:MetaspaceSize=128m", "-XX:ReservedCodeCacheSize=128m",
            // Без -Xshare:auto (оно и так по умолчанию): иначе оно перебило бы -Xshare:dump при сборке архива.
            // Прямой слэш: jpackage читает опции из файла аргументов, где обратный слэш экранирует символ.
            "-Dskiko.gpu.resourceCacheLimit=100663296",
        )
        if (buildingOnWindows) {
            jvmArgs += listOf("-XX:SharedArchiveFile=\$APPDIR/youlauncher.jsa", "-Xlog:cds=off", "-Xlog:cds+dynamic=off")
        }
        nativeDistributions {
            if (buildingOnLinux) targetFormats(TargetFormat.Deb)
            if (buildingOnWindows) targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "YouLauncher"
            // Установщики Windows принимают только числовую версию, суффикс пре-релиза (-beta.1) отбрасывается.
            val releaseVersion = project.version.toString()
            packageVersion = releaseVersion.substringBefore('-')
            // Только ASCII: эти строки уходят в @argfile jpackage.
            description = "YouLauncher - unofficial Minecraft Java Edition launcher"
            vendor = "YouLauncher"
            copyright = "Unofficial launcher, not affiliated with Mojang or Microsoft"
            licenseFile = layout.buildDirectory.file("packaging/NOTICE.txt").get().asFile
            // Встроенная Java внутри приложения: пользователю ничего ставить не нужно. Только нужные модули
            // (раньше были все, включая компилятор и отладчик: на 60 МБ больше и дольше проверка антивирусом при запуске).
            // Список от suggestRuntimeModules плюс то, что нужно по ходу работы: DNS для SRV-записей серверов,
            // русская локаль, кодировки, сертификаты Windows, zip-файловая система, специальные возможности.
            modules(
                "java.instrument", "java.naming", "java.net.http", "jdk.management", "jdk.unsupported",
                "jdk.naming.dns", "jdk.localedata", "jdk.charsets", "jdk.crypto.ec",
                "jdk.zipfs", "jdk.accessibility",
                // Чтение записи JFR после игры: статистика нагрузки модов.
                "jdk.jfr",
            )
            if (buildingOnWindows) modules("jdk.crypto.mscapi")
            linux {
                iconFile = layout.buildDirectory.file("packaging/youlauncher.png").get().asFile
                packageName = "youlauncher"
                shortcut = true
                appCategory = "games"
                menuGroup = "Game"
                debPackageVersion = releaseVersion.replaceFirst('-', '~')
            }
            windows {
                iconFile = layout.buildDirectory.file("packaging/youlauncher.ico").get().asFile
                shortcut = true
                menu = true
                menuGroup = "YouLauncher"
                perUserInstall = true
                dirChooser = true
                upgradeUuid = "5f3c9b0e-7a51-4c1e-9c7e-3d2a6b8f41a7"
            }
        }
        buildTypes.release.proguard {
            isEnabled = false
        }
    }
}

// Портативная сборка: после `gradlew.bat exportApp` в папке проекта появится YouLauncher-App\YouLauncher.exe,
// его можно запускать двойным кликом или перенести на другой компьютер вместе с папкой.
// Список классов для кэша классов Java: собранная программа один раз проходит по всем экранам на демо-данных
// (на экране мелькнёт окно примерно на полминуты) и записывает загруженные классы в app/classes.lst.
// Сам архив собирается уже у пользователя (пути в нём абсолютные). -PnoCds пропускает шаг.
val cdsClassList by tasks.registering {
    group = "distribution"
    description = "Готовит список классов для кэша классов Java (AppCDS) тренировочным запуском программы"
    dependsOn("createDistributable")
    onlyIf { !project.hasProperty("noCds") && buildingOnWindows }
    val dist = layout.buildDirectory.dir("compose/binaries/main/app/YouLauncher")
    doLast {
        val dir = dist.get().asFile
        val list = File(dir, "app/classes.lst").apply { delete() }
        val train = File(dir, "cds-train").apply { deleteRecursively() }
        // Пути относительно папки программы: JAVA_TOOL_OPTIONS не переносит пробелы и кириллицу.
        val pb = ProcessBuilder(File(dir, "YouLauncher.exe").path).directory(dir).redirectErrorStream(true)
            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
        pb.environment()["JAVA_TOOL_OPTIONS"] = "-XX:DumpLoadedClassList=app\\classes.lst -Dyoulauncher.home=cds-train\\home " +
            "-Dyoulauncher.demo=true -Dyoulauncher.benchNavigation=cds-train\\report.txt"
        val p = pb.start()
        val done = p.waitFor(4, TimeUnit.MINUTES)
        if (!done) p.destroyForcibly()
        val report = File(train, "report.txt")
        if (done && list.length() > 0 && report.exists()) {
            logger.lifecycle("CDS class list: ${list.readLines().size} classes")
        } else {
            list.delete()
            logger.warn("CDS class list NOT created (training run failed), the app will start without the class cache")
        }
        train.deleteRecursively()
    }
}

val exportApp by tasks.registering(Sync::class) {
    group = "distribution"
    description = "Собирает портативное приложение в папку YouLauncher-App (YouLauncher.exe со встроенной Java)"
    dependsOn("createDistributable", cdsClassList)
    from(layout.buildDirectory.dir("compose/binaries/main/app/YouLauncher"))
    into(layout.projectDirectory.dir("YouLauncher-App"))
}

tasks.register<Zip>("exportZip") {
    group = "distribution"
    description = "Упаковывает портативную сборку в YouLauncher-<версия>-windows.zip (этот файл ищет автообновление в релизах)"
    dependsOn(exportApp)
    from(layout.projectDirectory.dir("YouLauncher-App")) { into("YouLauncher-App") }
    archiveFileName = "YouLauncher-${project.version}-windows.zip"
    destinationDirectory = layout.projectDirectory
}

// Установщик YouLauncher-<версия>-Setup.exe: самораспаковщик (packaging/setup/SetupStub.cs, компилятор C# из .NET Framework 4,
// он есть в каждой Windows) плюс архив портативной сборки. Окно установщика рисует сама программа (YouLauncher.exe --setup).
tasks.register("packageSetup") {
    group = "distribution"
    description = "Собирает установщик YouLauncher-<версия>-Setup.exe в стиле Material 3 (без прав администратора)"
    dependsOn("exportZip")
    onlyIf { System.getProperty("os.name").startsWith("Windows") }
    val zip = layout.projectDirectory.file("YouLauncher-${project.version}-windows.zip")
    val out = layout.projectDirectory.file("YouLauncher-${project.version}-Setup.exe")
    val source = layout.projectDirectory.file("packaging/setup/SetupStub.cs")
    val icon = layout.projectDirectory.file("packaging/youlauncher.ico")
    val stub = layout.buildDirectory.file("setup/SetupStub.exe")
    doLast {
        val csc = File(System.getenv("WINDIR") ?: "C:/Windows", "Microsoft.NET/Framework64/v4.0.30319/csc.exe")
        check(csc.exists()) { "C# compiler not found: $csc" }
        val stubFile = stub.get().asFile.apply { parentFile.mkdirs() }
        val p = ProcessBuilder(
            csc.path, "/nologo", "/target:winexe", "/optimize+", "/out:${stubFile.path}", "/win32icon:${icon.asFile.path}",
            "/r:System.IO.Compression.dll", "/r:System.IO.Compression.FileSystem.dll", "/r:System.Windows.Forms.dll", "/r:System.Drawing.dll",
            source.asFile.path,
        ).redirectErrorStream(true).start()
        val log = p.inputStream.bufferedReader().readText()
        check(p.waitFor() == 0) { "csc failed:\n$log" }
        val payload = zip.asFile
        val target = out.asFile
        target.outputStream().buffered().use { o ->
            stubFile.inputStream().use { it.copyTo(o) }
            payload.inputStream().use { it.copyTo(o) }
            val len = payload.length()
            // Хвост: длина zip (8 байт, little-endian) и метка YLSETUP1.
            o.write(ByteArray(8) { i -> (len ushr (8 * i)).toByte() })
            o.write("YLSETUP1".toByteArray(Charsets.US_ASCII))
        }
        logger.lifecycle("Setup: ${target.name} (${target.length() / (1024 * 1024)} MB)")
    }
}
