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

data class WakiliItem(val id: Long, val title: String, val amount: Double, val category: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F5F5)) {
                    WakiliApp()
                }
            }
        }
    }
}

@Composable
fun WakiliApp() {
    val context = LocalContext.current
    val items = remember { mutableStateListOf<WakiliItem>() }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var savingsGoal by remember { mutableStateOf(5000.0) }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("wakili_data", Context.MODE_PRIVATE)
        val jsonString = prefs.getString("items", "[]") ?: "[]"
        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            items.add(WakiliItem(obj.getLong("id"), obj.getString("t"), obj.getDouble("a"), obj.getString("c")))
        }
    }

    fun saveItems() {
        val prefs = context.getSharedPreferences("wakili_data", Context.MODE_PRIVATE)
        val jsonArray = JSONArray()
        items.forEach { 
            val obj = JSONObject().apply { put("id", it.id); put("t", it.title); put("a", it.amount); put("c", it.category) }
            jsonArray.put(obj)
        }
        prefs.edit().putString("items", jsonArray.toString()).apply()
    }

    val totalBalance = items.sumOf { if (it.category == "دخل") it.amount else -it.amount }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("وكيلي الذكي 🤖", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A237E))
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF3F51B5))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("إجمالي الرصيد الحالي", color = Color.White, fontSize = 16.sp)
                Text("${String.format("%.2f", totalBalance)} ج.م", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(
                    progress = (totalBalance / savingsGoal).toFloat().coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    color = Color(0xFF8BC34A),
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
                Text("هدف الادخار: $savingsGoal ج.م", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { showAddDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                Text("➕ إضافة")
            }
            Button(onClick = { showExportDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BCD4))) {
                Text("📤 تقرير")
            }
        }

        Text("العمليات الأخيرة 📊", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(items) { item ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (item.category == "دخل") "💰" else "💸", fontSize = 24.sp)
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(item.title, fontWeight = FontWeight.Bold)
                            Text(item.category, fontSize = 12.sp, color = Color.Gray)
                        }
                        Text("${item.amount} ج.م", color = if (item.category == "دخل") Color(0xFF388E3C) else Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                        IconButton(onClick = { items.remove(item); saveItems() }) {
                            Text("🗑️")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("دخل") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة عملية جديدة") },
            text = {
                Column {
                    TextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") })
                    TextField(value = amount, onValueChange = { amount = it }, label = { Text("المبلغ") }, modifier = Modifier.padding(top = 8.dp))
                    Row(modifier = Modifier.padding(top = 8.dp)) {
                        FilterChip(selected = category == "دخل", onClick = { category = "دخل" }, label = { Text("دخل") })
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(selected = category == "مصاريف", onClick = { category = "مصاريف" }, label = { Text("مصاريف") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotEmpty() && amount.toDoubleOrNull() != null) {
                        items.add(0, WakiliItem(System.currentTimeMillis(), title, amount.toDouble(), category))
                        saveItems()
                        showAddDialog = false
                    }
                }) { Text("حفظ") }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("ملخص وكيلي الذكي 📤") },
            text = {
                val income = items.filter { it.category == "دخل" }.sumOf { it.amount }
                val expense = items.filter { it.category == "مصاريف" }.sumOf { it.amount }
                Text("إجمالي الدخل: $income\nإجمالي المصاريف: $expense\nصافي الربح: ${income - expense}\n\nتم التوليد بواسطة وكيلي المحلي.")
            },
            confirmButton = { Button(onClick = { showExportDialog = false }) { Text("إغلاق") } }
        )
    }
}