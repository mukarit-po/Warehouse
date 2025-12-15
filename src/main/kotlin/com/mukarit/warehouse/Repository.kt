package com.mukarit.warehouse

import jakarta.persistence.EntityManager
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.support.JpaEntityInformation
import org.springframework.data.jpa.repository.support.SimpleJpaRepository
import org.springframework.data.repository.NoRepositoryBean
import org.springframework.data.repository.findByIdOrNull
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate


@NoRepositoryBean
interface BaseRepository<T : BaseEntity> : JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    fun findByIdAndDeletedFalse(id: Long): T?
    fun trash(id: Long): T?
    fun trashList(ids: List<Long>): List<T?>
    fun findAllNotDeleted(): List<T>
    fun findAllNotDeleted(pageable: Pageable): Page<T>
}


class BaseRepositoryImpl<T : BaseEntity>(
    entityInformation: JpaEntityInformation<T, Long>, entityManager: EntityManager
) : SimpleJpaRepository<T, Long>(entityInformation, entityManager), BaseRepository<T> {

    val isNotDeletedSpecification = Specification<T> { root, _, cb -> cb.equal(root.get<Boolean>("deleted"), false) }

    override fun findByIdAndDeletedFalse(id: Long) = findByIdOrNull(id)?.run { if (deleted) null else this }

    @Transactional
    override fun trash(id: Long): T? = findByIdOrNull(id)?.run {
        deleted = true
        save(this)
    }

    override fun findAllNotDeleted(): List<T> = findAll(isNotDeletedSpecification)
    override fun findAllNotDeleted(pageable: Pageable): Page<T> = findAll(isNotDeletedSpecification, pageable)
    override fun trashList(ids: List<Long>): List<T?> = ids.map { trash(it) }
}

@Repository
interface StaffRepository : BaseRepository<Staff>

@Repository
interface WarehouseRepository : BaseRepository<Warehouse>

@Repository
interface ProductRepository : BaseRepository<Product>

@Repository
interface CategoryRepository : BaseRepository<Category>

@Repository
interface UnitRepository : BaseRepository<Unit> {
    fun findByName(name: String): Unit?
    fun getReferenceById(id: Long?)
}

@Repository
interface ProviderRepository : BaseRepository<Provider>

@Repository
interface WarehouseIncomeRepository : BaseRepository<WarehouseIncome> {
    @Query(value = "SELECT nextval('income_seq')", nativeQuery = true)
    fun getNextIncomeNumber(): Long

    fun findByIncomeNumber(incomeNumber: Long): WarehouseIncome?


}

@Repository
interface WarehouseIncomeItemRepository : BaseRepository<WarehouseIncomeItem> {
    fun findByIncomeId(incomeId: Long): List<WarehouseIncomeItem?>

    @Query("""
        SELECT SUM(i.quantity * i.price)
        FROM WarehouseIncomeItem i
        JOIN i.income_id inc
        WHERE DATE(inc.date) = :today
    """)
    fun getTodayIncomeSum(@Param("today") today: LocalDate): Double?

    // in WarehouseIncomeItemRepository
    @Query(
        """
    SELECT COUNT(i)
    FROM WarehouseIncomeItem i
    WHERE i.expire_date <= :limitDate
"""
    )
    fun countExpiringItems(limitDate: LocalDate?): Long

}

@Repository
interface SaleRepository : BaseRepository<Sale> {
    @Query(value = "SELECT nextval('sale_seq')", nativeQuery = true)
    fun getNextSaleNumber(): Long

    fun findBySaleNumber(saleNumber: Long): Sale?

}

@Repository
interface SaleItemRepository : BaseRepository<SaleItem> {
    fun findBySaleId(saleId: Long): List<SaleItem?>

    @Query("""
        SELECT new com.mukarit.warehouse.TopProductDto(
            p.name,
            SUM(si.quantity)
        )
        FROM SaleItem si
        JOIN si.sale_id s
        JOIN si.product_id p
        WHERE DATE(s.date) = :today
        GROUP BY p.name
        ORDER BY SUM(si.quantity) DESC
    """)
    fun getTopSoldProducts(@Param("today") today: LocalDate): List<TopProductDto>

}

@Repository
interface StockRepository : BaseRepository<Stock> {
    fun findByWarehouseAndProduct(
        warehouse: Warehouse,
        product: Product
    ): Stock?

}