package com.generated.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0B0E14)
                ) {
                    MoneyWiseApp()
                }
            }
        }
    }
}

data class Transaction(
    val id: String,
    val title: String,
    val amount: Double,
    val type: String, // "دخل" or "مصروف"
    val category: String,
    val date: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyWiseApp() {
    val context = LocalContext.current
    var transactions by remember { mutableStateOf(loadTransactions(context)) }
    var selectedTab by remember { mutableStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    // Save transactions whenever they change
    fun save(list: List<Transaction>) {
        transactions = list
        saveTransactions(context, list)
    }

    // Calculations
    val totalIncome = transactions.filter { it.type == "دخل" }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == "مصروف" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    Scaffold(
        containerColor = Color(0xFF0B0E14),
        topBar = {
            TopAppBar(
                title = { Text("مصروفاتي (MoneyWise)", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF151923)),
                actions = {
                    IconButton(onClick = { 
                        // Reset demo data
                        save(listOf(
                            Transaction("1", "راتب شهر مارس", 12000.0, "دخل", "الراتب", "2023-10-01"),
                            Transaction("2", "سوبرماركت", 450.0, "مصروف", "الطعام والشراب", "2023-10-02")
                        ))
                    }) {
                        Text("🔄", fontSize = 18.sp)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF151923)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("📊", fontSize = 20.sp) },
                    label = { Text("الرئيسية", color = Color.White) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("💳", fontSize = 20.sp) },
                    label = { Text("المعاملات", color = Color.White) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text("⚙️", fontSize = 20.sp) },
                    label = { Text("الإعدادات", color = Color.White) }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF3B82F6),
                contentColor = Color.White
            ) {
                Text("➕", fontSize = 24.sp)
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (selectedTab) {
                0 -> DashboardScreen(totalIncome, totalExpense, netBalance, transactions)
                1 -> TransactionsScreen(transactions, onDelete = { id ->
                    save(transactions.filter { it.id != id })
                })
                2 -> SettingsScreen(onClearAll = { save(emptyList()) })
            }

            if (showAddDialog) {
                AddTransactionDialog(
                    onDismiss = { showAddDialog = false },
                    onAdd = { newTx ->
                        save(listOf(newTx) + transactions)
                        showAddDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(income: Double, expense: Double, balance: Double, transactions: List<Transaction>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Net Balance Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151923)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("إجمالي الرصيد الحالي", color = Color.Gray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$balance ج.م", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("الدخل الشهري 💰", color = Color.Green, fontSize = 12.sp)
                            Text("+$income ج.م", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("المصروفات الشهرية 💸", color = Color.Red, fontSize = 12.sp)
                            Text("-$expense ج.م", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("آخر العمليات", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        if (transactions.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("لا توجد معاملات مسجلة بعد", color = Color.Gray)
                }
            }
        } else {
            items(transactions.take(5)) { tx ->
                TransactionItem(tx, onDelete = {})
            }
        }
    }
}

@Composable
fun TransactionsScreen(transactions: List<Transaction>, onDelete: (String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = transactions.filter { it.title.contains(searchQuery) || it.category.contains(searchQuery) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("بحث في المعاملات") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF3B82F6),
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Color(0xFF3B82F6),
                unfocusedTextColor = Color.White,
                focusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered) { tx ->
                TransactionItem(tx, onDelete = onDelete)
            }
        }
    }
}

@Composable
fun TransactionItem(tx: Transaction, onDelete: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151923)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (tx.type == "دخل") Color.Green.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (tx.type == "دخل") "📈" else "📉", fontSize = 18.sp)
                }