package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.OrderReceipt
import com.example.data.PaymentMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "order_receipts")
data class OrderReceiptEntity(
    @PrimaryKey val referenceCode: String,
    val createdAtLabel: String,
    val createdAtMs: Long,
    val buyerName: String,
    val buyerMobile: String,
    val deliveryAddress: String,
    val shippingLabel: String,
    val paymentMethodName: String,
    val paymentInstructions: String,
    val itemCount: Int,
    val subtotalPhp: Int,
    val shippingPhp: Int,
    val codFeePhp: Int,
    val totalPhp: Int,
    val summaryItems: String,
)

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY updatedAt DESC")
    fun observeCart(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getItem(productId: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun delete(productId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clear()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM order_receipts ORDER BY createdAtMs DESC")
    fun observeOrders(): Flow<List<OrderReceiptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderReceiptEntity)
}

@Database(
    entities = [CartItemEntity::class, OrderReceiptEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nenz_tactical_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class NenzRepository(
    private val cartDao: CartDao,
    private val orderDao: OrderDao,
) {
    val cartItems: Flow<List<CartItemEntity>> = cartDao.observeCart()

    val orderHistory: Flow<List<OrderReceipt>> = orderDao.observeOrders().map { entities ->
        entities.map { entity ->
            OrderReceipt(
                referenceCode = entity.referenceCode,
                createdAtLabel = entity.createdAtLabel,
                buyerName = entity.buyerName,
                buyerMobile = entity.buyerMobile,
                deliveryAddress = entity.deliveryAddress,
                shippingLabel = entity.shippingLabel,
                paymentMethod = runCatching { PaymentMethod.valueOf(entity.paymentMethodName) }
                    .getOrDefault(PaymentMethod.GCASH),
                paymentInstructions = entity.paymentInstructions,
                itemCount = entity.itemCount,
                subtotalPhp = entity.subtotalPhp,
                shippingPhp = entity.shippingPhp,
                codFeePhp = entity.codFeePhp,
                totalPhp = entity.totalPhp,
                summaryItems = entity.summaryItems,
            )
        }
    }

    suspend fun addToCart(productId: String, delta: Int) {
        val current = cartDao.getItem(productId)?.quantity ?: 0
        val next = (current + delta).coerceAtLeast(0)
        if (next == 0) {
            cartDao.delete(productId)
        } else {
            cartDao.upsert(CartItemEntity(productId = productId, quantity = next))
        }
    }

    suspend fun setQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            cartDao.delete(productId)
        } else {
            cartDao.upsert(CartItemEntity(productId = productId, quantity = quantity))
        }
    }

    suspend fun removeFromCart(productId: String) = cartDao.delete(productId)

    suspend fun clearCart() = cartDao.clear()

    suspend fun saveOrder(receipt: OrderReceipt) {
        orderDao.insert(
            OrderReceiptEntity(
                referenceCode = receipt.referenceCode,
                createdAtLabel = receipt.createdAtLabel,
                createdAtMs = System.currentTimeMillis(),
                buyerName = receipt.buyerName,
                buyerMobile = receipt.buyerMobile,
                deliveryAddress = receipt.deliveryAddress,
                shippingLabel = receipt.shippingLabel,
                paymentMethodName = receipt.paymentMethod.name,
                paymentInstructions = receipt.paymentInstructions,
                itemCount = receipt.itemCount,
                subtotalPhp = receipt.subtotalPhp,
                shippingPhp = receipt.shippingPhp,
                codFeePhp = receipt.codFeePhp,
                totalPhp = receipt.totalPhp,
                summaryItems = receipt.summaryItems,
            ),
        )
    }
}
