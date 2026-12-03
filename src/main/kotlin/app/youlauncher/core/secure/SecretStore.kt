package app.youlauncher.core.secure

import java.io.IOException

class SecretStoreUnavailableException(message: String) : IOException(message)

/** Хранилище секретов: Credential Manager в Windows, Secret Service в Linux, память в тестах. */
interface SecretStore {
    fun read(name: String): String?
    fun write(name: String, secret: String)
    fun delete(name: String)
}

class InMemorySecretStore : SecretStore {
    private val map = mutableMapOf<String, String>()
    override fun read(name: String): String? = synchronized(map) { map[name] }
    override fun write(name: String, secret: String) = synchronized(map) { map[name] = secret }
    override fun delete(name: String) { synchronized(map) { map.remove(name) } }
}
