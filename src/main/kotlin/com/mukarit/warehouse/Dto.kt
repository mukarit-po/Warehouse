package com.mukarit.warehouse

import java.math.BigDecimal
import java.time.LocalDate
import java.util.Date


data class CreateIncomeDto(
    val date: Date,
    val warehouseId: Long,
    val providerId: Long,
    val invoiceNumber: String,
    val incomeNumber: String,
    val items: List<CreateIncomeItemDto>
)

data class CreateIncomeItemDto(
    val productId: Long,
    val quantity: BigDecimal,
    val purchasePrice: BigDecimal,
    val sellingPrice: BigDecimal,
    val expiryDate: LocalDate,
    val unitId: Long
)

data class IncomeResponseDto(
    val incomeNumber: Long,
    val date: Date,
    val warehouseName: String,
    val providerName: String,
    val totalAmount: BigDecimal
)

data class CreateSaleItemDto(
    val productId: Long,
    val quantity: BigDecimal,
    val sellingPrice: BigDecimal,
    val expiryDate: LocalDate,
    val unitId: Long,
    val salePrice: BigDecimal
)

data class CreateSaleDto(
    val date: Date,
    val warehouseId: Long,
    val saleNumber: String,
    val items: List<CreateSaleItemDto>,
    val invoiceNumber: String
)

data class SaleResponseDto(
    val saleNumber: Long,
    val date: Date,
    val warehouseName: String,
    val totalAmount: BigDecimal
)

data class ProductDto(
    val id: Long,
    val name: String,
    val categoryName: String,
    val stockQuantity: BigDecimal
)

data class CategoryDto(
    val id: Long,
    val name: String,
    val parentId: Long?,
    val active: Boolean
)

data class WarehouseDto(
    val id: Long,
    val name: String,
    val location: String
)

data class SupplierDto(
    val id: Long,
    val name: String,
    val contactInfo: String
)

data class StockDto(
    val productName: String,
    val warehouseName: String,
    val quantity: BigDecimal,
    val expiryDate: LocalDate
)

data class StockUpdateDto(
    val productId: Long,
    val warehouseId: Long,
    val quantity: BigDecimal
)

data class DashboardDto(
    val todayIncomeSum: Any?,
    val topSoldProducts: List<TopProductDto>,
    val expiringProductsCount: Long
)

data class TopProductDto(
    val productName: String,
    val quantity: Double
)


data class ExpiringProductDto(
    val productName: String,
    val warehouseName: String,
    val quantity: BigDecimal,
    val expiryDate: LocalDate
)

data class SearchProductDto(
    val name: String?,
    val categoryId: Long?,
    val minStock: BigDecimal?,
    val maxStock: BigDecimal?
)