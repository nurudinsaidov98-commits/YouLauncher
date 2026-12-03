package app.youlauncher.data.secure

import app.youlauncher.core.secure.SecretStore
import app.youlauncher.core.secure.SecretStoreUnavailableException
import com.sun.jna.Function
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat

/** Secret Service в пользовательской D-Bus сессии, через libsecret. Вызывать на потоке ввода-вывода. */
class LinuxSecretStore(root: Path) : SecretStore {
    private val profile = HexFormat.of().formatHex(
        MessageDigest.getInstance("SHA-256").digest(
            runCatching { root.toRealPath() }.getOrElse { root.toAbsolutePath().normalize() }.toString().toByteArray(),
        ),
    )
    private val bindings by lazy {
        try {
            Bindings()
        } catch (_: LinkageError) {
            throw unavailable()
        }
    }

    override fun read(name: String): String? = usingAttributes(name) { api, attrs ->
        // Загрузка без запроса разблокировки: фоновая проверка не открывает системный диалог.
        val items = api.checked { api.secret.secret_service_search_sync(null, null, attrs, LOAD_SECRETS, null, it) }
            ?: return@usingAttributes null
        try {
            val value = api.secret.secret_item_get_secret(items.getPointer(0)) ?: throw unavailable()
            try {
                api.secret.secret_value_get_text(value)?.getString(0, "UTF-8") ?: throw unavailable()
            } finally {
                api.secret.secret_value_unref(value)
            }
        } finally {
            api.freeItems(items)
        }
    }

    override fun write(name: String, secret: String) = usingAttributes<Unit>(name) { api, attrs ->
        val saved = api.checked { api.secret.secret_password_storev_sync(null, attrs, null, "YouLauncher: $name", secret, null, it) }
        if (saved == 0) throw unavailable()
    }

    override fun delete(name: String) = usingAttributes<Unit>(name) { api, attrs ->
        val items = api.checked { api.secret.secret_service_search_sync(null, null, attrs, SEARCH_ALL, null, it) }
            ?: return@usingAttributes
        try {
            var node: Pointer? = items
            while (node != null) {
                val item = node.getPointer(0)
                if (api.secret.secret_item_get_locked(item) != 0) throw unavailable()
                node = node.getPointer(Native.POINTER_SIZE.toLong())
            }
            if (api.checked { api.secret.secret_password_clearv_sync(null, attrs, null, it) } == 0) throw unavailable()
        } finally {
            api.freeItems(items)
        }
    }

    private fun <T> usingAttributes(name: String, use: (Bindings, Pointer) -> T): T {
        val api = bindings
        val attrs = api.glib.g_hash_table_new_full(api.glibLibrary.getFunction("g_str_hash"), api.glibLibrary.getFunction("g_str_equal"), api.free, api.free)
        try {
            for ((key, value) in mapOf("application" to "app.youlauncher", "profile" to profile, "name" to name)) {
                api.glib.g_hash_table_insert(attrs, api.glib.g_strdup(key), api.glib.g_strdup(value))
            }
            return use(api, attrs)
        } finally {
            api.glib.g_hash_table_unref(attrs)
        }
    }

    private class Bindings {
        val glibLibrary = NativeLibrary.getInstance(GLIB)
        val free = glibLibrary.getFunction("g_free")
        private val unref = NativeLibrary.getInstance("libgobject-2.0.so.0").getFunction("g_object_unref")
        val glib: Glib = Native.load(GLIB, Glib::class.java, encoding)
        val secret: LibSecret = Native.load("libsecret-1.so.0", LibSecret::class.java, encoding)

        fun freeItems(items: Pointer) = glib.g_list_free_full(items, unref)

        fun <T> checked(call: (PointerByReference) -> T): T {
            val error = PointerByReference()
            val result = call(error)
            error.value?.let {
                glib.g_error_free(it)
                throw unavailable()
            }
            return result
        }
    }

    private interface Glib : Library {
        fun g_hash_table_new_full(hash: Function, equal: Function, freeKey: Function, freeValue: Function): Pointer
        fun g_strdup(value: String): Pointer
        fun g_hash_table_insert(table: Pointer, key: Pointer, value: Pointer): Int
        fun g_hash_table_unref(table: Pointer)
        fun g_error_free(error: Pointer)
        fun g_list_free_full(list: Pointer, free: Function)
    }

    private interface LibSecret : Library {
        fun secret_service_search_sync(service: Pointer?, schema: Pointer?, attributes: Pointer, flags: Int, cancellable: Pointer?, error: PointerByReference): Pointer?
        fun secret_item_get_secret(item: Pointer): Pointer?
        fun secret_item_get_locked(item: Pointer): Int
        fun secret_value_get_text(value: Pointer): Pointer?
        fun secret_value_unref(value: Pointer)
        fun secret_password_storev_sync(schema: Pointer?, attributes: Pointer, collection: String?, label: String, secret: String, cancellable: Pointer?, error: PointerByReference): Int
        fun secret_password_clearv_sync(schema: Pointer?, attributes: Pointer, cancellable: Pointer?, error: PointerByReference): Int
    }

    private companion object {
        const val GLIB = "libglib-2.0.so.0"
        const val SEARCH_ALL = 2
        const val LOAD_SECRETS = 8
        val encoding = mapOf(Library.OPTION_STRING_ENCODING to "UTF-8")
        fun unavailable() = SecretStoreUnavailableException(
            "Linux Secret Service is unavailable or locked. Start or unlock your desktop keyring and try again.",
        )
    }
}
