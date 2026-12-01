package com.example.data

import com.example.model.MachineGroup
import java.util.Locale

object PriceTable {
    const val DOC_A4_BW = "Document A4 B&W"
    const val DOC_A4_COLOR = "Document A4 colour"
    const val THESIS_HARDBOUND = "Thesis binding hardbound"
    const val BANNER = "Banner"
    const val BUNTING = "Bunting"
    const val LABEL_PACKAGING = "Label/packaging set"
    const val OFFSET_BULK = "Offset bulk order"

    val standardProducts = listOf(
        DOC_A4_BW,
        DOC_A4_COLOR,
        THESIS_HARDBOUND,
        BANNER,
        BUNTING,
        LABEL_PACKAGING,
        OFFSET_BULK
    )

    fun calculateQuote(productType: String, quantity: Int, size: String, urgent: Boolean): Double {
        val qty = if (quantity < 1) 1 else quantity
        val basePrice = when (productType) {
            DOC_A4_BW -> qty * 0.10
            DOC_A4_COLOR -> qty * 0.50
            THESIS_HARDBOUND -> qty * 25.00
            BANNER -> {
                // Size e.g. "10ft x 4ft" or sq ft parsed, default 40 sqft (10x4)
                val sqft = parseSquareFeet(size)
                sqft * 8.00 * qty
            }
            BUNTING -> qty * 60.00
            LABEL_PACKAGING -> qty * 40.00
            OFFSET_BULK -> qty * 0.35
            else -> qty * 1.00
        }
        val total = if (urgent) basePrice * 1.30 else basePrice
        return String.format(Locale.US, "%.2f", total).toDoubleOrNull() ?: total
    }

    private fun parseSquareFeet(sizeStr: String): Double {
        return try {
            val parts = sizeStr.lowercase().replace("ft", "").replace(" ", "").split("x")
            if (parts.size == 2) {
                val w = parts[0].toDoubleOrNull() ?: 10.0
                val h = parts[1].toDoubleOrNull() ?: 4.0
                w * h
            } else {
                40.0 // Default 10ft x 4ft = 40 sqft
            }
        } catch (_: Exception) {
            40.0
        }
    }

    fun determineMachineGroup(productType: String): MachineGroup {
        return when (productType) {
            DOC_A4_BW, DOC_A4_COLOR -> MachineGroup.PHOTOSTAT
            BANNER, BUNTING -> MachineGroup.LARGE_FORMAT
            THESIS_HARDBOUND -> MachineGroup.THESIS
            LABEL_PACKAGING -> MachineGroup.LABEL
            OFFSET_BULK -> MachineGroup.PHOTOSTAT
            else -> MachineGroup.PHOTOSTAT
        }
    }
}
