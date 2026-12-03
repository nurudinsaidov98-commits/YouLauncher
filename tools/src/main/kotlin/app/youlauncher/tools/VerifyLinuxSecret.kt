package app.youlauncher.tools

import app.youlauncher.core.secure.SecretStoreUnavailableException
import app.youlauncher.data.secure.LinuxSecretStore
import java.nio.file.Path

fun main(args: Array<String>) {
    val root = Path.of(args[1])
    val store = LinuxSecretStore(root)
    val key = "ci-test"
    val initial = "test token / тестовый токен"
    val updated = "updated test token"
    when (args[0]) {
        "write" -> {
            check(store.read(key) == null)
            store.write(key, initial)
        }
        "update" -> {
            check(store.read(key) == initial)
            check(LinuxSecretStore(root.resolveSibling("other-profile")).read(key) == null)
            store.write(key, updated)
        }
        "locked" -> {
            val result = runCatching { store.read(key) }
            check(result.exceptionOrNull() is SecretStoreUnavailableException) { "A locked keyring must report an error" }
        }
        "delete" -> {
            check(store.read(key) == updated)
            store.delete(key)
        }
        "read" -> check(store.read(key) == null)
        else -> error("Unknown Secret Service verification phase")
    }
    println("Secret Service: ${args[0]} passed")
}
