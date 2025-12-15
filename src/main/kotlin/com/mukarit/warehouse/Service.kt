package com.mukarit.warehouse

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.sql.Date
import java.time.LocalDate
import kotlin.collections.emptyList

@Service
class IncomeService(
    private val incomeRepo: WarehouseIncomeRepository,
    private val incomeItemRepo: WarehouseIncomeItemRepository,
    private val warehouseRepo: WarehouseRepository,
    private val providerRepo: ProviderRepository,
    private val productRepo: ProductRepository,
    private val unitRepo: UnitRepository
) {
    @Transactional
    fun createIncome(dto: CreateIncomeDto): IncomeResponseDto {
        val warehouse = warehouseRepo.findByIdAndDeletedFalse(dto.warehouseId)
        val provider = providerRepo.findByIdAndDeletedFalse(dto.providerId)
        val incomeNumber = incomeRepo.getNextIncomeNumber()


        val income = WarehouseIncome(
            date = dto.date,
            warehouse_id = warehouse,
            provider_id = provider,
            income_number = incomeNumber,
        )
        incomeRepo.save(income)

        var totalAmount = BigDecimal.ZERO

        dto.items.forEach { itemDto ->
            val product = productRepo.getReferenceById(itemDto.productId)
            val unit = unitRepo.findByIdAndDeletedFalse(itemDto.unitId)

            val item = WarehouseIncomeItem(
                product_id = product,
                unit_id = unit,
                quantity = itemDto.quantity.toDouble(),
                price = itemDto.purchasePrice.toDouble(),
                sale_price = itemDto.sellingPrice.toDouble(),
                expire_date = Date.valueOf(itemDto.expiryDate),
                income_id = income
            )

            incomeItemRepo.save(item)

            totalAmount = totalAmount.add(
                itemDto.purchasePrice.multiply(itemDto.quantity)
            )
        }
        return IncomeResponseDto(
            incomeNumber = income.income_number,
            date = income.date,
            warehouseName = warehouse!!.name,
            providerName = provider!!.name,
            totalAmount = totalAmount
        )
    }

    @Transactional
    fun getIncomeByNumber(incomeNumber: Long): IncomeResponseDto {

        val income = incomeRepo.findByIncomeNumber(incomeNumber)
            ?: throw RuntimeException("Income not found")

        val items = incomeItemRepo.findByIncomeId(income.id!!)

        var totalAmount = BigDecimal.ZERO
        for (item in items) {
            val price = item!!.price.toBigDecimal()
            val quantity = item.quantity.toBigDecimal()
            totalAmount += price*quantity
        }

        return IncomeResponseDto(
            incomeNumber = income.income_number,
            date = income.date,
            warehouseName = income.warehouse_id?.name ?: "Unknown",
            providerName = income.provider_id?.name ?: "Unknown",
            totalAmount = totalAmount
        )
    }

    @Transactional
    fun getAllIncomes(): List<IncomeResponseDto> {

        val incomes = incomeRepo.findAll()

        val responseList = mutableListOf<IncomeResponseDto>()

        for (income in incomes) {
            val items = incomeItemRepo.findByIncomeId(income.id!!)

            var totalAmount = BigDecimal.ZERO
            for (item in items) {
                val price = item!!.price.toBigDecimal()
                val quantity = item.quantity.toBigDecimal()
                totalAmount += price.multiply(quantity)
            }

            val dto = IncomeResponseDto(
                incomeNumber = income.income_number,
                date = income.date,
                warehouseName = income.warehouse_id?.name ?: "Unknown",
                providerName = income.provider_id?.name ?: "Unknown",
                totalAmount = totalAmount
            )

            responseList.add(dto)
        }

        return responseList
    }
}
@Service
class SaleService(
    private val saleRepo: SaleRepository,
    private val saleItemRepo: SaleItemRepository,
    private val warehouseRepo: WarehouseRepository,
    private val productRepo: ProductRepository,
    private val unitRepo: UnitRepository,
    private val stockRepo: StockRepository
) {

    @Transactional
    fun createSale(dto: CreateSaleDto): SaleResponseDto {

        val warehouse = warehouseRepo.getReferenceById(dto.warehouseId)

        val saleNumber = saleRepo.getNextSaleNumber()

        val sale = saleRepo.save(
            Sale(
                date = dto.date,
                warehouse_id = warehouse,
                sale_number = saleNumber,
                invoice_number = dto.invoiceNumber
            )
        )

        var totalAmount = BigDecimal.ZERO

        dto.items.forEach { itemDto ->
            val product = productRepo.getReferenceById(itemDto.productId)
            val unit = unitRepo.getReferenceById(itemDto.unitId)

            // 1️⃣ Stock tekshiramiz
            val stock = stockRepo.findByWarehouseAndProduct(warehouse, product)
                ?: throw RuntimeException("Not enough stock for ${product.name}")

            if (stock.quantity < itemDto.quantity) {
                throw RuntimeException("Insufficient stock for ${product.name}")
            }

            // 2️⃣ Sale item saqlaymiz
            val saleItem = SaleItem(
                sale_id = sale,
                product_id = product,
                unit_id = unit,
                quantity = itemDto.quantity.toDouble(),
                price = itemDto.salePrice.toDouble()
            )
            saleItemRepo.save(saleItem)

            // 3️⃣ Stock kamaytiramiz
            stock.quantity -= itemDto.quantity
            stockRepo.save(stock)

            totalAmount += itemDto.salePrice.multiply(itemDto.quantity)
        }

        return SaleResponseDto(
            saleNumber = sale.sale_number,
            date = sale.date,
            warehouseName = warehouse.name,
            totalAmount = totalAmount
        )
    }

    @Transactional
    fun getSaleByNumber(saleNumber: Long): SaleResponseDto {

        val sale = saleRepo.findBySaleNumber(saleNumber)
            ?: throw RuntimeException("Sale not found")

        val items = saleItemRepo.findBySaleId(sale.id!!)

        var totalAmount = BigDecimal.ZERO
        for (item in items) {
            val price = item!!.price.toBigDecimal()
            val quantity = item.quantity.toBigDecimal()
            totalAmount += price*quantity
        }

        return SaleResponseDto(
            saleNumber = sale.sale_number,
            date = sale.date,
            warehouseName = sale.warehouse_id!!.name,
            totalAmount = totalAmount
        )
    }

    @Transactional
    fun getAllSales(): List<SaleResponseDto> {

        val sales = saleRepo.findAll()
        val responseList = mutableListOf<SaleResponseDto>()

        for (sale in sales) {
            val items = saleItemRepo.findBySaleId(sale.id!!) ?: emptyList()

            var totalAmount = BigDecimal.ZERO
            for (item in items) {
                totalAmount += item!!.price.toBigDecimal()
                    .multiply(item.quantity.toBigDecimal())
            }

            responseList.add(
                SaleResponseDto(
                    saleNumber = sale.sale_number,
                    date = sale.date,
                    warehouseName = sale.warehouse_id!!.name,
                    totalAmount = totalAmount
                )
            )
        }

        return responseList
    }

}

@Service
class DashboardService(
    private val incomeItemRepo: WarehouseIncomeItemRepository,
    private val saleItemRepo: SaleItemRepository,
    private val stockRepo: StockRepository
) {

    fun getDashboard(): DashboardDto {

        val today = LocalDate.now()

        val todayIncomeSum =
            incomeItemRepo.getTodayIncomeSum(today) ?: BigDecimal.ZERO

        val topSoldProducts =
            saleItemRepo.getTopSoldProducts(today)

        // 3️⃣ Yaroqlilik muddati yaqin mahsulotlar soni (masalan 7 kun)
        val expiringProductsCount =
            incomeItemRepo.countExpiringItems(today.plusDays(7))

        return DashboardDto(
            todayIncomeSum = todayIncomeSum,
            topSoldProducts = topSoldProducts,
            expiringProductsCount = expiringProductsCount
        )
    }
}
