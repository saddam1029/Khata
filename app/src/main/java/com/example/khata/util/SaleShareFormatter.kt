package com.example.khata.util

import com.example.khata.domain.model.Sale

object SaleShareFormatter {

    fun format(sale: Sale, appName: String): String = buildString {
        appendLine("$appName – Sale Receipt")
        appendLine()
        appendLine("Customer: ${sale.customerName}")
        appendLine("Date: ${DateFormatUtils.format(sale.createdAt)}")
        appendLine()
        appendLine("Kapray ki Detail:")
        appendLine(sale.itemsDescription)
        appendLine()
        appendLine("Total Cost: ${MoneyFormat.rs(sale.totalCost)}")
        appendLine("Selling Price: ${MoneyFormat.rs(sale.sellingPrice)}")
        appendLine("Received Amount: ${MoneyFormat.rs(sale.receivedAmount)}")
        appendLine("Remaining Amount: ${MoneyFormat.rs(sale.remainingAmount)}")
        appendLine()
        appendLine("Total Profit: ${MoneyFormat.rs(sale.profit)}")
        appendLine()
        append("Thank you!")
    }
}
