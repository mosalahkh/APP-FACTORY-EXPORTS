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

data class CreditCard(
    val id: Long,
    val bankName: String,
    val limit: Double,
    val balance: Double,
    val dueDate: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                CardFlowApp()
            }
        }
    }
}

@Composable
fun CardFlowApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("card_flow_prefs", Context.MODE_PRIVATE) }
    val cardList = remember { mutableStateListOf<CreditCard>() }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val data = prefs.getString("cards_json", "[]") ?: "[]"
        val jsonArray = JSONArray(data)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            cardList.add(CreditCard(obj.getLong("id"), obj.getString("bank"), obj.getDouble("limit"), obj.getDouble("balance"), obj.getString("date")))
        }
    }

    fun saveCards() {
        val jsonArray = JSONArray()
        cardList.forEach { 
            val obj = JSONObject().apply { put("id", it.id); put("bank", it.bankName); put("limit", it.limit); put("balance", it.balance); put("date", it.dueDate) }
            jsonArray.put(obj)
        }
        prefs.edit().putString("cards_json", jsonArray.toString()).apply()
    }

    Scaffold(
        containerColor = Color(0xFF0B1020),
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFF8B5CF6)) {
                Text("➕", fontSize = 24.sp)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("تدوير الكروت 💰", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
            
            val totalDebt = cardList.sumOf { it.balance }
            val totalLimit = cardList.sumOf { it.limit }
            
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF182238))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("إجمالي المديونية", color = Color(0xFF94A3B8), fontSize = 14.sp)
                    Text("${String.format("%.2f", totalDebt)} EGP", color = Color(0xFFEF4444), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFF2A3852))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("الرصيد المتاح", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text("${String.format("%.2f", totalLimit - totalDebt)} EGP", color = Color(0xFF22C55E), fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { showExportDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))) {
                            Text("📤 تصدير")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("البطاقات الائتمانية 💳", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(top = 8.dp)) {
                items(cardList) { card ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF202D46))) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(card.bankName, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("تاريخ الاستحقاق: ${card.dueDate}", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                LinearProgressIndicator(
                                    progress = (card.balance / card.limit).toFloat().coerceIn(0f, 1f),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(6.dp),
                                    color = if (card.balance / card.limit > 0.8) Color(0xFFEF4444) else Color(0xFF8B5CF6),
                                    trackColor = Color(0xFF0B1020)
                                )
                                Text("المستخدم: ${card.balance} / ${card.limit}", color = Color.White, fontSize = 11.sp)
                            }
                            IconButton(onClick = { cardList.remove(card); saveCards() }) {
                                Text("🗑️", fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var bank by remember { mutableStateOf("") }
        var limit by remember { mutableStateOf("") }
        var balance by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color(0xFF121A2D),
            title = { Text("إضافة بطاقة جديدة", color = Color.White) },
            text = {
                Column {
                    TextField(value = bank, onValueChange = { bank = it }, label = { Text("اسم البنك") })
                    TextField(value = limit, onValueChange = { limit = it }, label = { Text("الحد الائتماني") })
                    TextField(value = balance, onValueChange = { balance = it }, label = { Text("المديونية الحالية") })
                    TextField(value = date, onValueChange = { date = it }, label = { Text("يوم الاستحقاق (مثلاً 25)") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (bank.isNotBlank()) {
                        cardList.add(CreditCard(System.currentTimeMillis(), bank, limit.toDoubleOrNull() ?: 0.0, balance.toDoubleOrNull() ?: 0.0, date))
                        saveCards()
                        showAddDialog = false
                    }
                }) { Text("حفظ", color = Color(0xFF8B5CF6)) }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = Color(0xFF121A2D),
            title = { Text("ملخص التقرير المالي 📊", color = Color.White) },
            text = {
                val summary = cardList.joinToString("\n") { "${it.bankName}: ${it.balance} EGP" }
                Text("إجمالي البطاقات: ${cardList.size}\n\n$summary", color = Color.White)
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("إغلاق", color = Color(0xFF38BDF8)) }
            }
        )
    }
}