@file:OptIn(ExperimentalMaterial3Api::class)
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

data class Tx(val id: Long, val title: String, val amount: Double, val isIncome: Boolean, val category: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF1976D2), secondary = Color(0xFF388E3C))) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MasroofatiApp()
                }
            }
        }
    }
}

@Composable
fun MasroofatiApp() {
    val ctx = LocalContext.current
    val sp = remember { ctx.getSharedPreferences("masroofati_prefs", Context.MODE_PRIVATE) }
    val txList = remember { mutableStateListOf<Tx>() }
    var targetGoal by remember { mutableStateOf(sp.getFloat("goal_t", 5000f).toDouble()) }
    var savedGoal by remember { mutableStateOf(sp.getFloat("goal_s", 1500f).toDouble()) }
    var showAdd by remember { mutableStateOf(false) }
    var showExport by remember { mutableStateOf(false) }
    var showGoal by remember { mutableStateOf(false) }

    fun loadData() {
        txList.clear()
        val arr = JSONArray(sp.getString("tx_data", "[]") ?: "[]")
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            txList.add(Tx(o.getLong("id"), o.getString("title"), o.getDouble("amount"), o.getBoolean("isIncome"), o.getString("category")))
        }
    }

    fun saveData() {
        val arr = JSONArray()
        txList.forEach { arr.put(JSONObject().apply { put("id", it.id); put("title", it.title); put("amount", it.amount); put("isIncome", it.isIncome); put("category", it.category) }) }
        sp.edit().putString("tx_data", arr.toString()).apply()
    }

    LaunchedEffect(Unit) { loadData() }

    val income = txList.filter { it.isIncome }.sumOf { it.amount }
    val expense = txList.filter { !it.isIncome }.sumOf { it.amount }
    val balance = income - expense
    val goalRatio = if (targetGoal > 0) (savedGoal / targetGoal).toFloat().coerceIn(0f, 1f) else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مصروفاتي 💰", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = { showGoal = true }) { Text("🎯 الهدف") }
                    TextButton(onClick = { showExport = true }) { Text("📤 تقرير") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Text("➕", fontSize = 24.sp, color = Color.White)
            }
        }
    ) { pad ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("صافي الرصيد الحالي", color = Color(0xFF94A3B8), fontSize = 14.sp)
                        Text(String.format("%.2f ر.س", balance), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("📥 دخل: ${String.format("%.2f", income)}", color = Color(0xFF4ADE80), fontWeight = FontWeight.SemiBold)
                            Text("📤 صرف: ${String.format("%.2f", expense)}", color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("هدف الادخار 🎯", fontWeight = FontWeight.Bold)
                            Text("${(goalRatio * 100).toInt()}%")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(progress = goalRatio, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = Color(0xFF388E3C))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${String.format("%.0f", savedGoal)} من ${String.format("%.0f", targetGoal)} ر.س", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
            item {
                Text("العمليات الأخيرة (${txList.size})", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            if (txList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("لا توجد عمليات مضافة بعد، اضغط ➕ للبدء", color = Color.Gray)
                    }
                }
            }
            items(txList, key = { it.id }) { tx ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tx.category, fontSize = 24.sp, modifier = Modifier.padding(end = 12.dp))
                            Column {
                                Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(if (tx.isIncome) "دخل" else "مصروف", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                (if (tx.isIncome) "+ " else "- ") + String.format("%.2f ر.س", tx.amount),
                                fontWeight = FontWeight.Bold,
                                color = if (tx.isIncome) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { txList.remove(tx); saveData() }) {
                                Text("🗑️", fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var isIncome by remember { mutableStateOf(false) }
        var selectedCat by remember { mutableStateOf("🍔") }
        val cats = if (isIncome) listOf("💵", "💼", "🎁", "📈") else listOf("🍔", "🚗", "🛍️", "📄", "💊", "🎉")

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إضافة معاملة جديدة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        FilterChip(selected = !isIncome, onClick = { isIncome = false; selectedCat = "🍔" }, label = { Text("مصروف") })
                        FilterChip(selected = isIncome, onClick = { isIncome = true; selectedCat = "💵" }, label = { Text("دخل") })
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("الوصف أو البيان") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("المبلغ (ر.س)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("اختر التصنيف:", fontSize = 13.sp)
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        cats.forEach { cat ->
                            InputChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat, fontSize = 20.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val num = amount.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && num > 0) {
                        txList.add(0, Tx(System.currentTimeMillis(), title, num, isIncome, selectedCat))
                        saveData()
                        showAdd = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }

    if (showGoal) {
        var tStr by remember { mutableStateOf(targetGoal.toString()) }
        var sStr by remember { mutableStateOf(savedGoal.toString()) }
        AlertDialog(
            onDismissRequest = { showGoal = false },
            title = { Text("تعديل هدف الادخار 🎯") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tStr, onValueChange = { tStr = it }, label = { Text("المبلغ المستهدف") }, singleLine = true)
                    OutlinedTextField(value = sStr, onValueChange = { sStr = it }, label = { Text("المبلغ المدخر حالياً") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    targetGoal = tStr.toDoubleOrNull() ?: targetGoal
                    savedGoal = sStr.toDoubleOrNull() ?: savedGoal
                    sp.edit().putFloat("goal_t", targetGoal.toFloat()).putFloat("goal_s", savedGoal.toFloat()).apply()
                    showGoal = false
                }) { Text("تحديث") }
            },
            dismissButton = { TextButton(onClick = { showGoal = false }) { Text("إلغاء") } }
        )
    }

    if (showExport) {
        AlertDialog(
            onDismissRequest = { showExport = false },
            title = { Text("تقرير الحساب المالي 📊") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("إجمالي العمليات: ${txList.size}")
                    Text("إجمالي الإيرادات: ${String.format("%.2f", income)} ر.س")
                    Text("إجمالي النفقات: ${String.format("%.2f", expense)} ر.س")
                    Text("الرصيد المتبقي: ${String.format("%.2f", balance)} ر.س", fontWeight = FontWeight.Bold)
                    Text("حالة الادخار: ${(goalRatio * 100).toInt()}% من الهدف")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("البيانات مخزنة بأمان محلياً في جهازك بدون اتصال بالإنترنت.", fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = { Button(onClick = { showExport = false }) { Text("تم") } }
        )
    }
}