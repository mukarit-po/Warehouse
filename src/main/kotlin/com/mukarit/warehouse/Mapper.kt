package com.mukarit.warehouse

import java.math.BigDecimal

object IncomeMapper {

    fun toDto(income: WarehouseIncome, totalAmount: BigDecimal): IncomeResponseDto {
        return IncomeResponseDto(
            incomeNumber = income.income_number,
            date = income.date,
            warehouseName = income.warehouse_id!!.name,
            providerName = income.provider_id!!.name,
            totalAmount = totalAmount
        )
    }
}

object SaleMapper {

    fun toDto(sale: Sale, totalAmount: BigDecimal): SaleResponseDto {
        return SaleResponseDto(
            saleNumber = sale.sale_number,
            date = sale.date,
            warehouseName = sale.warehouse_id!!.name,
            totalAmount = totalAmount
        )
    }
}
