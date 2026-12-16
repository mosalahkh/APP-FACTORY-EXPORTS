package com.generated.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import org.json.JSONArray
import org.json.JSONObject

data class Transaction(val id: Long, val title: String, val amount: Double, val isIncome: Boolean, val category: String)
data class Goal(val name: String, val target: Double, val current: Double)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF81C784), secondary = Color(0xFF64B5F6))) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FinanceApp()
                }
            }
        }
    }
}

@Composable
fun FinanceApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("finance_data", Context.MODE_PRIVATE) }
    val transactions = remember { mutableStateListOf<Transaction>() }
    val goals = remember { mutableStateListOf<Goal>() }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val txJson = prefs.getString("txs", "[]") ?: "[]"
        val txArray = JSONArray(txJson)
        for (i in 0 until txArray.length()) {
            val o = txArray.getJSONObject(i)
            transactions.add(Transaction(o.getLong("id"), o.getString("t"), o.getDouble("a"), o.getBoolean("i"), o.getString("c")))
        }
        val gJson = prefs.getString("goals", "[]") ?: "[]"
        val gArray = JSONArray(gJson)
        for (i in 0 until gArray.length()) {
            val o = gArray.getJSONObject(i)
            goals.add(Goal(o.getString("n"), o.getDouble("t"), o.getDouble("c")))
        }
        if (goals.isEmpty()) goals.add(Goal("صندوق الطوارئ", 5000.0, 1200.0))
    }

    fun save() {
        val txArray = JSONArray()
        transactions.forEach { txArray.put(JSONObject().put("id", it.id).put("t", it.title).put("a", it.amount).put("i", it.isIncome).put("c", it.category)) }
        val gArray = JSONArray()
        goals.forEach { gArray.put(JSONObject().put("n", it.name).put("t", it.target).put("c", it.current)) }
        prefs.edit().putString("txs", txArray.toString()).putString("goals", gArray.toString()).apply()
    }

    val income = transactions.filter { it.isIncome }.sumOf { it.amount }
    val expense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val balance = income - expense

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Text("➕", fontSize = 24.sp)
            }
        },
        topBar = {
            SmallTopAppBar(title = { Text("مصروفاتي الذكية", fontWeight = FontWeight.Bold) }, 
                actions = { Text("📤", Modifier.clickable { showExportDialog = true }.padding(16.dp), fontSize = 20.sp) })
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            item {
                BalanceCard(balance, income, expense)
                Spacer(modifier = Modifier.height(20.dp))
                Text("الأهداف الادخارية 🎯", style = MaterialTheme.typography.titleLarge)
                goals.forEach { goal -> GoalItem(goal) }
                Spacer(modifier = Modifier.height(20.dp))
                Text("آخر العمليات 📝", style = MaterialTheme.typography.titleLarge)
            }
            items(transactions.reversed()) { tx ->
                TransactionItem(tx) { transactions.remove(tx); save() }
            }
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(onDismiss = { showAddDialog = false }) { t, a, inc, cat ->
            transactions.add(Transaction(System.currentTimeMillis(), t, a, inc, cat))
            save(); showAddDialog = false
        }
    }

    if (showExportDialog) {
        AlertDialog(onDismissRequest = { showExportDialog = false },
            title = { Text("تصدير البيانات") },
            text = { Text("إجمالي الدخل: $income\nإجمالي المصروفات: $expense\nالرصيد: $balance\nعدد العمليات: ${transactions.size}") },
            confirmButton = { Button(onClick = { showExportDialog = false }) { Text("تم") } }
        )
    }
}

@Composable
fun BalanceCard(balance: Double, inc: Double, exp: Double) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("إجمالي الرصيد الحالي", style = MaterialTheme.typography.bodyMedium)
            Text("${String.format("%.2f", balance)} $", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatItem("دخل 💰", inc, Color(0xFF81C784))
                StatItem("صرف 📉", exp, Color(0xFFE57373))
            }
        }
    }
}

@Composable
fun StatItem(label: String, amount: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text("${String.format("%.1f", amount)}", fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun GoalItem(goal: Goal) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), border = BorderStroke(1.dp, Color.Gray)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(goal.name, fontWeight = FontWeight.Bold)
                Text("${(goal.current / goal.target * 100).toInt()}%")
            }
            LinearProgressIndicator(progress = (goal.current / goal.target).toFloat(), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), color = Color(0xFF64B5F6))
            Text("${goal.current} / ${goal.target} $", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun TransactionItem(tx: Transaction, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(if (tx.isIncome) Color(0xFF2E7D32) else Color(0xFFC62828), CircleShape), contentAlignment = Alignment.Center) {
                Text(if (tx.isIncome) "💰" else "🛒")
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(tx.title, fontWeight = FontWeight.Bold)
                Text(tx.category, style = MaterialTheme.typography.bodySmall)
            }
            Text("${if (tx.isIncome) "+" else "-"}${tx.amount}", color = if (tx.isIncome) Color(0xFF81C784) else Color(0xFFE57373), fontWeight = FontWeight.Bold)
            Text(" 🗑️", modifier = Modifier.clickable { onDelete() }.padding(start = 8.dp))
        }
    }
}

@Composable
fun AddTransactionDialog(onDismiss: () -> Unit, onAdd: (String, Double, Boolean, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf("عام") }

    AlertDialog(onDismissRequest = onDismiss,
        title = { Text("إضافة عملية جديدة") },
        text = {
            Column {
                TextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") })
                TextField(value = amount, onValueChange = { amount = it }, label = { Text("المبلغ") }, modifier = Modifier.padding(top = 8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Text("مصروف")
                    Switch(checked = isIncome, onCheckedChange = { isIncome = it }, modifier = Modifier.padding(horizontal = 8.dp))
                    Text("دخل")
                }
                TextField(value = category, onValueChange = { category = it }, label = { Text("التصنيف") }, modifier = Modifier.padding(top = 8.dp))
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank() && amount.isNotBlank()) onAdd(title, amount.toDoubleOrNull() ?: 0.0, isIncome, category) }) {
                Text("إضافة")
            }
        }
    )
}