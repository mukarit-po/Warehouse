package com.mukarit.warehouse

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/incomes")
class IncomeController(
    private val incomeService: IncomeService
) {

    @PostMapping("/create")
    fun createIncome(@RequestBody dto: CreateIncomeDto): IncomeResponseDto {
        return incomeService.createIncome(dto)
    }

    @GetMapping("/{incomeNumber}")
    fun getIncome(@PathVariable incomeNumber: Long): IncomeResponseDto {
        return incomeService.getIncomeByNumber(incomeNumber)
    }

    @GetMapping
    fun getAllIncomes(): List<IncomeResponseDto> {
        return incomeService.getAllIncomes()
    }
}

@RestController
@RequestMapping("/api/sales")
class SaleController(
    private val saleService: SaleService
) {

    @PostMapping
    fun createSale(@RequestBody dto: CreateSaleDto): SaleResponseDto {
        return saleService.createSale(dto)
    }

    @GetMapping("/{saleNumber}")
    fun getSaleByNumber(@PathVariable saleNumber: Long): SaleResponseDto {
        return saleService.getSaleByNumber(saleNumber)
    }

    @GetMapping
    fun getAllSales(): List<SaleResponseDto> {
        return saleService.getAllSales()
    }
}
