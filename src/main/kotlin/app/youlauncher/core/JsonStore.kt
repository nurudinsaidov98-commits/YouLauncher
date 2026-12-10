package app.youlauncher.core

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

val YouLauncherJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    prettyPrint = true
    explicitNulls = false
    coerceInputValues = true
}

/** Атомарная запись: сначала во временный файл рядом, затем перемещение поверх. */
fun Path.writeTextAtomic(text: String) {
    val target = toAbsolutePath()
    val directory = target.parent.createDirectories()
    val tmp = Files.createTempFile(directory, ".youlauncher-", ".tmp")
    try {
        tmp.writeText(text, Charsets.UTF_8)
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING)
        }
    } finally {
        Files.deleteIfExists(tmp)
    }
}

fun <T> Path.readJsonOrNull(serializer: KSerializer<T>, json: Json = YouLauncherJson): T? =
    if (!exists()) null else runCatching { json.decodeFromString(serializer, readText(Charsets.UTF_8)) }.getOrNull()

fun <T> Path.writeJson(serializer: KSerializer<T>, value: T, json: Json = YouLauncherJson) =
    writeTextAtomic(json.encodeToString(serializer, value))
