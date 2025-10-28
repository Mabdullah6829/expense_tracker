package com.abdullah.expensetracker
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*
class MainActivity : AppCompatActivity() {
    private lateinit var etDescription: TextInputEditText
    private lateinit var etAmount: TextInputEditText
    private lateinit var btnAddIncome: MaterialButton
    private lateinit var btnAddExpense: MaterialButton
    private lateinit var tvBalance: TextView
    private lateinit var rvTransactions: RecyclerView
    private val transactions = mutableListOf<Transaction>()
    private lateinit var adapter: TransactionAdapter
    private var balance = 0.0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initViews()
        setupRecyclerView()
        setupListeners()
        updateBalance()
    }
    private fun initViews() {
        etDescription = findViewById(R.id.etDescription)
        etAmount = findViewById(R.id.etAmount)
        btnAddIncome = findViewById(R.id.btnAddIncome)
        btnAddExpense = findViewById(R.id.btnAddExpense)
        tvBalance = findViewById(R.id.tvBalance)
        rvTransactions = findViewById(R.id.rvTransactions)
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(transactions) { transaction ->
            deleteTransaction(transaction)
        }
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = adapter
    }
    private fun setupListeners() {
        btnAddIncome.setOnClickListener {
            addTransaction(TransactionType.INCOME)
        }
        btnAddExpense.setOnClickListener {
            addTransaction(TransactionType.EXPENSE)
        }
    }
    private fun addTransaction(type: TransactionType) {
        val description = etDescription.text.toString().trim()
        val amountStr = etAmount.text.toString().trim()
        if (description.isEmpty()) {
            Toast.makeText(this, "Please enter a description", Toast.LENGTH_SHORT).show()
            return
        }
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
            return
        }
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            return
        }
        val transaction = Transaction(
            id = System.currentTimeMillis(),
            description = description,
            amount = amount,
            type = type,

            date = getCurrentDate()
        )
        transactions.add(0, transaction)
        adapter.notifyItemInserted(0)
        rvTransactions.smoothScrollToPosition(0)
        updateBalance()
        clearInputs()
        val message = if (type == TransactionType.INCOME) "Income added" else "Expense added"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    private fun deleteTransaction(transaction: Transaction) {
        val position = transactions.indexOf(transaction)
        if (position != -1) {
            transactions.removeAt(position)
            adapter.notifyItemRemoved(position)
            updateBalance()
            Toast.makeText(this, "Transaction deleted", Toast.LENGTH_SHORT).show()
        }
    }
    private fun updateBalance() {
        balance = transactions.sumOf {
            if (it.type == TransactionType.INCOME) it.amount else -it.amount
        }
        tvBalance.text = String.format("$%.2f", balance)
    }
    private fun clearInputs() {
        etDescription.text?.clear()
        etAmount.text?.clear()
        etDescription.requestFocus()
    }
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date())
    }
}

// Data Classes
data class Transaction(
    val id: Long,
    val description: String,
    val amount: Double,
    val type: TransactionType,
    val date: String
)
enum class TransactionType {
    INCOME, EXPENSE
}
// RecyclerView Adapter
class TransactionAdapter(
    private val transactions: List<Transaction>,
    private val onDeleteClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {
    class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDescription: TextView = view.findViewById(R.id.tvTransactionDesc)
        val tvAmount: TextView = view.findViewById(R.id.tvTransactionAmount)
        val tvDate: TextView = view.findViewById(R.id.tvTransactionDate)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDelete)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }
    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.tvDescription.text = transaction.description
        holder.tvDate.text = transaction.date
        val amountText = String.format("$%.2f", transaction.amount)
        holder.tvAmount.text = if (transaction.type == TransactionType.INCOME) {
            "+$amountText"
        } else {
            "-$amountText"

        }
        val color = if (transaction.type == TransactionType.INCOME) {
            Color.parseColor("#4CAF50")
        } else {
            Color.parseColor("#F44336")
        }
        holder.tvAmount.setTextColor(color)
        holder.btnDelete.setOnClickListener {
            onDeleteClick(transaction)
        }
    }
    override fun getItemCount() = transactions.size}