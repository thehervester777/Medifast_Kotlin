package com.medget.data

import com.medget.data.api.FakeMedgetApi
import com.medget.data.api.SampleData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CatalogFilterTest {
    private val all = SampleData.products(NOW)
    private fun filter(query: ProductQuery) = FakeMedgetApi.filter(all, query, NOW)

    @Test
    fun searchMatchesNameBrandGenericNameAndCategory() {
        assertEquals(listOf("sun-metformin"), filter(ProductQuery(search = "metformin hydro")).map { it.id })
        assertTrue(filter(ProductQuery(search = "ambee")).all { it.company == "Ambee" })
        assertTrue(filter(ProductQuery(search = "injectables")).all { it.categoryId == "injectables" })
        assertTrue(filter(ProductQuery(search = "zzz-nothing")).isEmpty())
    }

    @Test
    fun goodDiscountIsHalfPriceOrMore() {
        val list = filter(ProductQuery(collection = Collection.GoodDiscount))
        assertTrue(list.isNotEmpty())
        assertTrue(list.all { it.discount >= 50 })
    }

    @Test
    fun newProductsAreFromTheLastThirtyDaysNewestFirst() {
        val list = filter(ProductQuery(collection = Collection.NewArrivals))
        val month = 30L * 24 * 60 * 60 * 1000
        assertTrue(list.all { NOW - it.addedAt <= month })
        assertEquals(list.sortedByDescending { it.addedAt }, list)
    }

    @Test
    fun priceSortKeepsOutOfStockLast() {
        val list = filter(ProductQuery(sort = SortOrder.PriceLowHigh))
        val inStock = list.takeWhile { it.inStock }
        assertEquals(inStock.sortedBy { it.price }, inStock)
        assertTrue(list.dropWhile { it.inStock }.none { it.inStock })
    }

    @Test
    fun discountSortPutsBiggestSavingsFirst() {
        val inStock = filter(ProductQuery(sort = SortOrder.Discount)).filter { it.inStock }
        assertEquals(inStock.sortedByDescending { it.discount }, inStock)
    }

    @Test
    fun categoryBrandAndPriceFiltersCombine() {
        val list = filter(ProductQuery(categories = listOf("medicine"), brands = listOf("sun pharma"), minPrice = 50, maxPrice = 100))
        assertEquals(listOf("sun-omeprazole"), list.map { it.id })
    }

    @Test
    fun filterCountIgnoresSort() {
        assertEquals(0, ProductQuery(sort = SortOrder.Newest).filterCount)
        assertEquals(3, ProductQuery(categories = listOf("a"), brands = listOf("b"), minPrice = 1).filterCount)
    }
}
