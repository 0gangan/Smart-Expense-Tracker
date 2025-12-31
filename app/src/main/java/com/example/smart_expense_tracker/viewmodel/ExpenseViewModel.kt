package com.example.smart_expense_tracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smart_expense_tracker.database.entity.AccountEntity
import com.example.smart_expense_tracker.database.entity.CategoryEntity
import com.example.smart_expense_tracker.database.entity.TransactionEntity
import com.example.smart_expense_tracker.database.entity.BookEntity
import com.example.smart_expense_tracker.network.DeepSeekApiService
import com.example.smart_expense_tracker.repository.ExpenseRepository
import com.example.smart_expense_tracker.repository.TodayStats
import com.example.smart_expense_tracker.database.entity.BudgetEntity
import com.example.smart_expense_tracker.model.AccountItem
import com.example.smart_expense_tracker.repository.MonthlyStats
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.*

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExpenseRepository.getInstance(application)

    private val _todayStats = MutableStateFlow<TodayStats?>(null)
    val todayStats: StateFlow<TodayStats?> = _todayStats.asStateFlow()

    private val _transactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val transactions: StateFlow<List<TransactionEntity>> = _transactions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _monthlyBudget = MutableStateFlow(0L)
    val monthlyBudget: StateFlow<Long> = _monthlyBudget.asStateFlow()

    private val _remainingBudget = MutableStateFlow(0L)
    val remainingBudget: StateFlow<Long> = _remainingBudget.asStateFlow()

    private val _budgetUsage = MutableStateFlow(0f)
    val budgetUsage: StateFlow<Float> = _budgetUsage.asStateFlow()

    private val _accounts = MutableStateFlow<List<AccountEntity>>(emptyList())
    val accounts: StateFlow<List<AccountEntity>> = _accounts.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    val categories: StateFlow<List<CategoryEntity>> = _categories.asStateFlow()

    private val _books = MutableStateFlow<List<BookEntity>>(emptyList())
    val books: StateFlow<List<BookEntity>> = _books.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.initializeDefaultData()
                repository.initializeDefaultCategories()
                loadTodayStats()
                loadRecentTransactions()
                loadBudgetData()
                loadCategories()
                loadAccounts()
                loadBooks()
            } catch (e: Exception) {
                _error.value = "加载数据失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun loadTodayStats() {
        _todayStats.value = repository.getTodayStats()
    }

    private suspend fun loadRecentTransactions() {
        val list = repository.getAllTransactions()
        _transactions.value = list.take(10)
    }

    private suspend fun loadAccounts() {
        val accounts = repository.getAllAccounts()
        _accounts.value = accounts
    }

    private suspend fun loadCategories() {
        val cats = repository.getAllCategories()
        _categories.value = cats
    }

    private suspend fun loadBooks() {
        val books = repository.getAllBooks()
        _books.value = books
    }

    fun addTransaction(
        bookId: Int,
        categoryId: Int,
        accountId: Int,
        amount: Long,
        type: Int, // 0: 支出, 1: 收入, 2: 转账
        remark: String,
        transactionDate: Long? = null // 可选的交易日期
    ) {
        viewModelScope.launch {
            try {
                val transaction = TransactionEntity().apply {
                    this.id = 0
                    this.bookId = bookId
                    this.categoryId = categoryId
                    this.accountId = accountId
                    this.amount = amount
                    this.type = type
                    this.recordTime = transactionDate ?: System.currentTimeMillis()
                    this.remark = remark
                }
                repository.insertTransaction(transaction)
                loadTodayStats()
                loadRecentTransactions()
                loadAccounts() 
                loadBooks() 
                loadBudgetData() 
            } catch (e: Exception) {
                _error.value = "添加交易失败: ${e.message}"
            }
        }
    }


    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            try {
                repository.deleteTransaction(transaction)
                loadTodayStats()
                loadRecentTransactions()
                loadBudgetData()
            } catch (e: Exception) {
                _error.value = "删除交易失败: ${e.message}"
            }
        }
    }

    private suspend fun loadBudgetData() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        
        _monthlyBudget.value = repository.getTotalBudgetByMonth(year, month)
        _remainingBudget.value = repository.getRemainingBudgetByMonth(year, month)
        
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfMonth = cal.timeInMillis
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val endOfMonth = cal.timeInMillis

        val totalBudget = _monthlyBudget.value
        val totalExpense = repository.getTotalExpense(startOfMonth, endOfMonth)

        _budgetUsage.value = if (totalBudget > 0) totalExpense.toFloat() / totalBudget else 0f
    }

    fun refreshData() {
        loadData()
    }

    fun clearError() {
        _error.value = null
    }

    fun addBudget(budgetAmount: Long) {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()
                val year = calendar.get(Calendar.YEAR)
                val month = calendar.get(Calendar.MONTH) + 1
                
                val existing = repository.getBudgetByCategoryAndMonth("总预算", year, month)
                val existingSpent = existing?.spentAmount ?: 0L

                repository.setTotalBudgetForMonth(year, month, budgetAmount, existingSpent)

                loadBudgetData()
            } catch (e: Exception) {
                _error.value = "添加预算失败: ${e.message}"
            }
        }
    }
}

class AssetsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExpenseRepository.getInstance(application)

    private val _accounts = MutableStateFlow<List<AccountItem>>(emptyList())
    val accounts: StateFlow<List<AccountItem>> = _accounts.asStateFlow()

    private val _totalAssets = MutableStateFlow(0.0)
    val totalAssets: StateFlow<Double> = _totalAssets.asStateFlow()

    private val _totalLiabilities = MutableStateFlow(0.0)
    val totalLiabilities: StateFlow<Double> = _totalLiabilities.asStateFlow()

    private val _netAssets = MutableStateFlow(0.0)
    val netAssets: StateFlow<Double> = _netAssets.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadAssetOverview()
    }

    private fun loadAssetOverview() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val overview = repository.getAssetOverview()
                _accounts.value = overview.accounts
                _totalAssets.value = overview.totalAssets / 100.0
                _totalLiabilities.value = overview.totalLiabilities / 100.0
                _netAssets.value = overview.netAssets / 100.0
            } catch (e: Exception) {
                _error.value = "加载资产数据失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addAccount(name: String, balance: Long, category: String) {
        viewModelScope.launch {
            try {
                val account = AccountEntity().apply {
                    this.id = 0
                    this.name = name
                    this.balance = balance
                    this.color = getDefaultColorForCategory(category)
                }
                repository.insertAccount(account)
                loadAssetOverview()
            } catch (e: Exception) {
                _error.value = "添加账户失败: ${e.message}"
            }
        }
    }

    private fun getDefaultColorForCategory(category: String): Int {
        return when (category) {
            "现金" -> 0xFFFF9800.toInt()
            "储蓄卡" -> 0xFF2196F3.toInt()
            "微信" -> 0xFF4CAF50.toInt()
            "支付宝" -> 0xFF2196F3.toInt()
            "信用卡" -> 0xFFF44336.toInt()
            "贷款" -> 0xFFF44336.toInt()
            else -> 0xFF9C27B0.toInt()
        }
    }

    fun deleteAccount(accountId: Long) {
        viewModelScope.launch {
            try {
                repository.deleteAccountById(accountId.toInt())
                loadAssetOverview()
            } catch (e: Exception) {
                _error.value = "删除账户失败: ${e.message}"
            }
        }
    }

    fun updateAccountBalance(accountId: Long, newBalance: Long) {
        viewModelScope.launch {
            try {
                repository.setAccountBalance(accountId.toInt(), newBalance)
                loadAssetOverview()
            } catch (e: Exception) {
                _error.value = "更新账户余额失败: ${e.message}"
            }
        }
    }

    fun refreshAssetOverview() {
        loadAssetOverview()
    }

    fun clearError() {
        _error.value = null
    }
}

class AiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExpenseRepository.getInstance(application)
    private val deepSeekApi = DeepSeekApiService()

    private val _analysisResult = MutableStateFlow("")
    val analysisResult: StateFlow<String> = _analysisResult.asStateFlow()

    private val _spendingInsights = MutableStateFlow("")
    val spendingInsights: StateFlow<String> = _spendingInsights.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadAnalysis()
    }

    private suspend fun buildAnalysisPrompt(): Pair<String, MonthlyStats> {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1

        val monthlyStats = repository.getMonthlyStats(year, month)
        val assetOverview = repository.getAssetOverview()
        val recentTransactions = repository.getAllTransactions().take(20)
        val allCategories = repository.getAllCategories().associateBy { it.id }

        val monthlyData = """
            本月收入: ¥${monthlyStats.income / 100.0}
            本月支出: ¥${monthlyStats.expense / 100.0}
            结余: ¥${monthlyStats.balance / 100.0}
        """.trimIndent()

        val categorySummary = monthlyStats.categoryStats.map { (catId, amount) ->
            val catName = allCategories[catId]?.name ?: "未知"
            "- $catName: ¥${amount / 100.0}"
        }.joinToString("\n")

        val budgetInfo = """
            本月预算: ¥${repository.getTotalBudgetByMonth(year, month) / 100.0}
            剩余预算: ¥${repository.getRemainingBudgetByMonth(year, month) / 100.0}
        """.trimIndent()

        val assetInfo = """
            总资产: ¥${assetOverview.totalAssets / 100.0}
            总负债: ¥${assetOverview.totalLiabilities / 100.0}
            净资产: ¥${assetOverview.netAssets / 100.0}
        """.trimIndent()

        val transactionList = recentTransactions.joinToString("\n") { tx ->
            val catName = allCategories[tx.categoryId ?: -1]?.name ?: "未知"
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(tx.recordTime))
            "- $date, $catName, ${tx.remark}, 金额: ¥${tx.amount / 100.0}"
        }

        val prompt = """
        请根据以下用户的财务数据提供一份详细的个性化理财分析报告。报告应包括消费习惯评估、支出结构洞察、预算执行情况、资产健康状况以及具体的优化建议。请使用Markdown格式，让报告清晰易读。

        ### 1. 财务概览
        **本月收支**
        $monthlyData

        **资产情况**
        $assetInfo

        **预算执行**
        $budgetInfo

        ### 2. 支出分析
        **分类支出摘要**
        $categorySummary

        ### 3. 最近交易记录 (最多20条)
        $transactionList

        ### 4. 分析与建议
        请基于以上所有信息，给出您的分析和建议，包括但不限于：
        - **消费行为评估**: 指出不合理的消费习惯。
        - **储蓄能力分析**: 评估当前的储蓄状况并提出改进建议。
        - **资产配置建议**: 根据资产和负债情况，提供优化建议。
        - **预算建议**: 评估预算设置的合理性，并提出调整建议。
        """
        return prompt to monthlyStats
    }

    private fun loadAnalysis() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val (prompt, monthlyStats) = buildAnalysisPrompt()
                val result = deepSeekApi.analyzeExpenses(prompt)
                if (result.isSuccess) {
                    _analysisResult.value = result.getOrThrow()
                } else {
                    _error.value = "无法生成分析报告，请检查网络连接。"
                }

                val insightPrompt = "基于以下月度数据，提供一句话的理财建议：\n月度支出: ${monthlyStats.expense / 100.0}"
                val insightResult = deepSeekApi.getSpendingInsights(insightPrompt)
                if (insightResult.isSuccess) {
                    _spendingInsights.value = insightResult.getOrThrow()
                } else {
                    _spendingInsights.value = "合理规划支出，开启财富增长之旅。"
                }
            } catch (e: Exception) {
                _error.value = "分析失败，请检查网络连接或稍后重试。: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshAnalysis() {
        loadAnalysis()
    }

    fun clearError() {
        _error.value = null
    }
}

enum class SuggestionType {
    SAVING, BUDGET, INVESTMENT, LIFESTYLE
}

data class SmartSuggestion(
    val id: Long = System.currentTimeMillis(),
    val type: SuggestionType,
    val title: String,
    val subtitle: String,
    val description: String,
    val impact: String
)

data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val content: String,
    val timestamp: Long,
    val isFromUser: Boolean
)
