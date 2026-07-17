package com.example.appdevelopment

import com.example.appdevelopment.model.LOW_STOCK_LIMIT
import com.example.appdevelopment.model.NOC_DEALER_MARGIN_RS
import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.model.formatQty
import com.example.appdevelopment.model.formatRs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessRulesTest {

    @Test
    fun formatQty_showsLitreUnit() {
        assertEquals("4,000 Lit", formatQty(4000))
    }

    @Test
    fun formatRs_wholeAmountHasNoDecimals() {
        assertEquals("Rs 380,000", formatRs(380000.0))
    }

    @Test
    fun formatRs_decimalAmountKeepsTwoDecimals() {
        assertEquals("Rs 190.50", formatRs(190.5))
    }

    @Test
    fun productAtFourThousand_isLowStock() {
        val product = ProductModel(quantity = 4000)
        assertTrue(product.quantity <= LOW_STOCK_LIMIT)
    }

    @Test
    fun productAboveFourThousand_isNotLowStock() {
        val product = ProductModel(quantity = 4001)
        assertFalse(product.quantity <= LOW_STOCK_LIMIT)
    }

    @Test
    fun nocPurchaseRate_isFiveBelowSellingRate() {
        val sellingRate = 195.0
        val purchaseRate = sellingRate - NOC_DEALER_MARGIN_RS
        assertEquals(190.0, purchaseRate, 0.0)
    }

    @Test
    fun nocPurchaseTotal_usesPurchaseRate() {
        val quantity = 2000
        val purchaseRate = 195.0 - NOC_DEALER_MARGIN_RS
        assertEquals(380000.0, quantity * purchaseRate, 0.0)
    }

    @Test
    fun addingStock_increasesExistingTotal() {
        val currentStock = 1500
        val addedQuantity = 2000
        assertEquals(3500, currentStock + addedQuantity)
    }
}
