package com.citraproductions.citrapoint.core.ui

/** Jumlah item per halaman untuk semua daftar. */
const val PAGE_SIZE = 12

fun pageCount(itemCount: Int, pageSize: Int = PAGE_SIZE): Int =
    maxOf(1, (itemCount + pageSize - 1) / pageSize)

fun <T> pageItems(list: List<T>, page: Int, pageSize: Int = PAGE_SIZE): List<T> {
    if (page < 1) return emptyList()
    val from = (page - 1) * pageSize
    if (from >= list.size) return emptyList()
    return list.subList(from, minOf(from + pageSize, list.size))
}

fun clampPage(page: Int, itemCount: Int, pageSize: Int = PAGE_SIZE): Int =
    page.coerceIn(1, pageCount(itemCount, pageSize))
