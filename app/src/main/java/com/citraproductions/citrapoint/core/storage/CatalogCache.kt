package com.citraproductions.citrapoint.core.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.citraproductions.citrapoint.core.model.Faq
import com.citraproductions.citrapoint.core.model.Product
import com.citraproductions.citrapoint.core.model.ProductCategory
import com.google.gson.Gson
import kotlinx.coroutines.flow.first

/** Katalog yang tersimpan agar layar tetap terisi saat jaringan putus. */
data class CachedCatalog(
    val categories: List<ProductCategory>,
    val products: List<Product>,
    val faqs: List<Faq>
)

interface CatalogCache {
    suspend fun read(): CachedCatalog?
    suspend fun write(snapshot: CachedCatalog)
}

class PrefsCatalogCache(context: Context) : CatalogCache {
    private val ctx = context.applicationContext
    private val gson = Gson()
    private val keyCategories = stringPreferencesKey("cache_categories")
    private val keyProducts = stringPreferencesKey("cache_products")
    private val keyFaqs = stringPreferencesKey("cache_faqs")

    override suspend fun read(): CachedCatalog? {
        val p = ctx.citraStore.data.first()
        val categories = p[keyCategories] ?: return null
        val products = p[keyProducts] ?: return null
        val faqs = p[keyFaqs] ?: return null
        return try {
            CachedCatalog(
                categories = gson.fromJson(categories, Array<ProductCategory>::class.java).toList(),
                products = gson.fromJson(products, Array<Product>::class.java).toList(),
                faqs = gson.fromJson(faqs, Array<Faq>::class.java).toList()
            )
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun write(snapshot: CachedCatalog) {
        ctx.citraStore.edit {
            it[keyCategories] = gson.toJson(snapshot.categories)
            it[keyProducts] = gson.toJson(snapshot.products)
            it[keyFaqs] = gson.toJson(snapshot.faqs)
        }
    }
}
