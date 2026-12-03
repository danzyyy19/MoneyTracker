package com.danzyyy.moneytracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts ORDER BY sortOrder ASC, name ASC")
    suspend fun getAll(): List<AccountEntity>

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun count(): Int

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: AccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(accounts: List<AccountEntity>)

    @Query("UPDATE accounts SET balance = balance + :delta WHERE id = :id")
    suspend fun adjustBalance(id: String, delta: Long)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM accounts")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CategoryEntity>)

    @Query("UPDATE categories SET budgetCap = :newCap WHERE id = :id")
    suspend fun updateBudgetCap(id: String, newCap: Long)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY occurredAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY occurredAtMillis DESC, id DESC")
    suspend fun getAll(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<TransactionEntity>)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM savings_goals ORDER BY name ASC")
    fun observeAll(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals ORDER BY name ASC")
    suspend fun getAll(): List<SavingsGoalEntity>

    @Query("SELECT * FROM savings_goals WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SavingsGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SavingsGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<SavingsGoalEntity>)

    @Query("UPDATE savings_goals SET savedAmount = savedAmount + :delta WHERE id = :id")
    suspend fun addSaved(id: String, delta: Long)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAll()
}

@Dao
interface RecurringBillDao {
    @Query("SELECT * FROM recurring_bills ORDER BY paid ASC, title ASC")
    fun observeAll(): Flow<List<RecurringBillEntity>>

    @Query("SELECT * FROM recurring_bills ORDER BY paid ASC, title ASC")
    suspend fun getAll(): List<RecurringBillEntity>

    @Query("SELECT * FROM recurring_bills WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): RecurringBillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecurringBillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<RecurringBillEntity>)

    @Query("UPDATE recurring_bills SET paid = :paid WHERE id = :id")
    suspend fun setPaid(id: String, paid: Boolean)

    @Query("UPDATE recurring_bills SET paid = :paid, amount = :amount WHERE id = :id")
    suspend fun markPaidWithAmount(id: String, paid: Boolean, amount: Long)

    @Query("UPDATE recurring_bills SET paid = 0")
    suspend fun resetAllPaid()

    @Query("DELETE FROM recurring_bills WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM recurring_bills")
    suspend fun deleteAll()
}

@Dao
interface DebtDao {
    @Query("SELECT * FROM debt_records ORDER BY settled ASC, personName ASC")
    fun observeAll(): Flow<List<DebtRecordEntity>>

    @Query("SELECT * FROM debt_records ORDER BY settled ASC, personName ASC")
    suspend fun getAll(): List<DebtRecordEntity>

    @Query("SELECT * FROM debt_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DebtRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DebtRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<DebtRecordEntity>)

    @Query("UPDATE debt_records SET paidAmount = :paidAmount, settled = :settled WHERE id = :id")
    suspend fun updatePaymentState(id: String, paidAmount: Long, settled: Boolean)

    @Query("DELETE FROM debt_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM debt_records")
    suspend fun deleteAll()
}

@Dao
interface CreditFacilityDao {
    @Query("SELECT * FROM credit_facilities ORDER BY sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<CreditFacilityEntity>>

    @Query("SELECT * FROM credit_facilities ORDER BY sortOrder ASC, name ASC")
    suspend fun getAll(): List<CreditFacilityEntity>

    @Query("SELECT * FROM credit_facilities WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CreditFacilityEntity?

    @Query("SELECT COUNT(*) FROM credit_facilities")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CreditFacilityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CreditFacilityEntity>)

    @Query("DELETE FROM credit_facilities WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM credit_facilities")
    suspend fun deleteAll()
}

@Dao
interface CreditPlanDao {
    @Query("SELECT * FROM credit_plans ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<CreditPlanEntity>>

    @Query("SELECT * FROM credit_plans ORDER BY createdAtMillis DESC")
    suspend fun getAll(): List<CreditPlanEntity>

    @Query("SELECT * FROM credit_plans WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CreditPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CreditPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CreditPlanEntity>)

    @Query("DELETE FROM credit_plans WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM credit_plans WHERE facilityId = :facilityId")
    suspend fun deleteByFacilityId(facilityId: String)

    @Query("DELETE FROM credit_plans")
    suspend fun deleteAll()
}

@Dao
interface CreditPaymentDao {
    @Query("SELECT * FROM credit_payments ORDER BY paidAtMillis DESC")
    fun observeAll(): Flow<List<CreditPaymentEntity>>

    @Query("SELECT * FROM credit_payments ORDER BY paidAtMillis DESC")
    suspend fun getAll(): List<CreditPaymentEntity>

    @Query("SELECT * FROM credit_payments WHERE transactionId = :txId LIMIT 1")
    suspend fun getByTransactionId(txId: Long): CreditPaymentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CreditPaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CreditPaymentEntity>)

    @Query("DELETE FROM credit_payments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE credit_payments SET amount = :amount, fromAccountId = :fromAccountId WHERE transactionId = :txId")
    suspend fun updateByTransactionId(txId: Long, amount: Long, fromAccountId: String)

    @Query("DELETE FROM credit_payments WHERE transactionId = :txId")
    suspend fun deleteByTransactionId(txId: Long)

    @Query("DELETE FROM credit_payments WHERE facilityId = :facilityId")
    suspend fun deleteByFacilityId(facilityId: String)

    @Query("DELETE FROM credit_payments")
    suspend fun deleteAll()
}

@Dao
interface BillingContactDao {
    @Query("SELECT * FROM billing_contacts ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<BillingContactEntity>>

    @Query("SELECT * FROM billing_contacts ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<BillingContactEntity>

    @Query("SELECT * FROM billing_contacts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BillingContactEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BillingContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<BillingContactEntity>)

    @Query("DELETE FROM billing_contacts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM billing_contacts")
    suspend fun deleteAll()
}
