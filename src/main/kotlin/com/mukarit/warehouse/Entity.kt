package com.mukarit.warehouse

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.MappedSuperclass
import jakarta.persistence.SequenceGenerator
import jakarta.persistence.Temporal
import jakarta.persistence.TemporalType
import org.hibernate.annotations.ColumnDefault
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.math.BigDecimal
import java.util.Date


@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
abstract class BaseEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
    @CreatedDate @Temporal(TemporalType.TIMESTAMP) var createdDate: Date? = null,
    @LastModifiedDate @Temporal(TemporalType.TIMESTAMP) var modifiedDate: Date? = null,
    @CreatedBy var createdBy: String? = null,
    @LastModifiedBy var lastModifiedBy: String? = null,
    @Column(nullable = false) @ColumnDefault(value = "false") var deleted: Boolean = false,
)

@Entity
class Staff(
    var name: String,
    var surname: String,
    var phone_number: String,
    var password: String,
    @ManyToOne
    var warehouse_id: Warehouse,
    var status: Status
):BaseEntity()

@Entity
class Warehouse(
    var name: String,
    var status: Status,
): BaseEntity()

@Entity
class Product(
    var name: String,
    @ManyToOne
    var category_id: Category,
):BaseEntity()

@Entity
class Category(
    var name: String,
    @ManyToOne
    var parent_id: Category?,
    var status: Status
): BaseEntity()

@Entity
class Unit(
    var name: String,
    var status: Status
): BaseEntity()

@Entity
class Provider(
    var name: String,
    var phone_number: String
):BaseEntity()

@Entity
class WarehouseIncomeItem(
    @ManyToOne
    var product_id: Product,
    @ManyToOne
    var unit_id: Unit?,
    var quantity: Double,
    var price: Double,
    var sale_price: Double,
    var expire_date: Date,
    @ManyToOne
    var income_id: WarehouseIncome
):BaseEntity()

@Entity
class WarehouseIncome(
    var date: Date,
    @ManyToOne
    var warehouse_id: Warehouse?,
    @ManyToOne
    var provider_id: Provider?,
    @Column(unique = true, nullable = false)
    @SequenceGenerator(name = "inc_seq", sequenceName = "income_seq")
    var income_number: Long
):BaseEntity()

@Entity
class SaleItem(
    @ManyToOne
    var product_id: Product,
    @ManyToOne
    var sale_id: Sale,
    @ManyToOne
    var unit_id: Unit,
    var quantity: Double,
    var price: Double
):BaseEntity()

@Entity
class Sale(
    var date: Date,
    @ManyToOne
    var warehouse_id: Warehouse?,
    var invoice_number: String,
    @SequenceGenerator(name = "sale_seq", sequenceName = "sale_seq")
    var sale_number: Long
):BaseEntity()

@Entity
class Stock(

    @ManyToOne(optional = false)
    @JoinColumn(name = "warehouse_id")
    var warehouse: Warehouse,

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    var product: Product,

    @Column(nullable = false)
    var quantity: BigDecimal = BigDecimal.ZERO

) : BaseEntity()
