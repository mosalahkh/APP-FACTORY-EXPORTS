@file:OptIn(ExperimentalMaterial3Api::class)
package com.generated.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import org.json.JSONArray
import org.json.JSONObject

data class Transaction(val id: Long, val title: String, val amount: Double, val isIncome: Boolean, val category: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF4CAF50), surface = Color(0xFF121212))) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        MoneyWiseApp()
                    }
                }
            }
        }
    }
}

@Composable
fun MoneyWiseApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("finance_prefs", Context.MODE_PRIVATE) }
    val transactions = remember { mutableStateListOf<Transaction>() }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val saved = prefs.getString("tx_data", "[]") ?: "[]"
        val json = JSONArray(saved)
        for (i in 0 until json.length()) {
            val obj = json.getJSONObject(i)
            transactions.add(Transaction(obj.getLong("id"), obj.getString("t"), obj.getDouble("a"), obj.getBoolean("i"), obj.getString("c")))
        }
    }

    fun save() {
        val array = JSONArray()
        transactions.forEach { 
            array.put(JSONObject().put("id", it.id).put("t", it.title).put("a", it.amount).put("i", it.isIncome).put("c", it.category))
        }
        prefs.edit().putString("tx_data", array.toString()).apply()
    }

    val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    Scaffold(
        topBar = { 
            SmallTopAppBar(title = { Text("مصروفاتي PRO 💰", fontWeight = FontWeight.Bold) }, 
            actions = { TextButton(onClick = { showExportDialog = true }) { Text("📤 تصدير", color = Color.White) } }) 
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFF4CAF50)) {
                Text("➕", fontSize = 24.sp)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("الرصيد الإجمالي", color = Color.Gray, fontSize = 14.sp)
                    Text("${String.format("%.2f", balance)} ر.س", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = if (balance >= 0) Color.Green else Color.Red)
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        SummaryItem("دخل", totalIncome, Color(0xFF81C784))
                        SummaryItem("مصروف", totalExpense, Color(0xFFE57373))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            Text("الأهداف الادخارية 🎯", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            GoalTracker(balance)

            Spacer(modifier = Modifier.height(20.dp))
            Text("آخر العمليات 📊", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            transactions.reversed().forEach { tx ->
                TransactionRow(tx) { 
                    transactions.remove(tx)
                    save()
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(onDismiss = { showAddDialog = false }) { title, amount, isIncome, cat ->
            transactions.add(Transaction(System.currentTimeMillis(), title, amount, isIncome, cat))
            save()
            showAddDialog = false
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("تصدير البيانات") },
            text = { Text("سيتم حفظ ملخص العمليات (${transactions.size}) في سجلات النظام.") },
            confirmButton = { TextButton(onClick = { showExportDialog = false }) { Text("تم") } }
        )
    }
}

@Composable
fun SummaryItem(label: String, amount: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text("${String.format("%.2f", amount)}", color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun GoalTracker(balance: Double) {
    val target = 5000.0
    val progress = (balance.coerceAtLeast(0.0) / target).coerceIn(0.0, 1.0).toFloat()
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF252525))) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("صندوق الطوارئ", fontSize = 14.sp)
                Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), color = Color(0xFF4CAF50))
            Text("الهدف: 5,000 ر.س", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun TransactionRow(tx: Transaction, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (tx.isIncome) "💰" else "💸", fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, fontWeight = FontWeight.Bold)
                Text(tx.category, fontSize = 12.sp, color = Color.Gray)
            }
            Text("${if (tx.isIncome) "+" else "-"}${tx.amount}", color = if (tx.isIncome) Color.Green else Color.Red, fontWeight = FontWeight.Bold)
            IconButton(onClick = onDelete) { Text("🗑️") }
        }
    }
}

@Composable
fun AddTransactionDialog(onDismiss: () -> Unit, onAdd: (String, Double, Boolean, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf("عام") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة عملية جديدة") },
        text = {
            Column {
                TextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, modifier = Modifier.fillMaxWidth())
                TextField(value = amount, onValueChange = { amount = it }, label = { Text("المبلغ") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    RadioButton(selected = !isIncome, onClick = { isIncome = false })
                    Text("مصروف")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(selected = isIncome, onClick = { isIncome = true })
                    Text("دخل")
                }
                val cats = listOf("طعام", "تسوق", "سكن", "راتب", "أخرى")
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 8.dp)) {
                    cats.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) }, modifier = Modifier.padding(4.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if(title.isNotBlank() && amount.toDoubleOrNull() != null) onAdd(title, amount.toDouble(), isIncome, category) }) {
                Text("حفظ")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}