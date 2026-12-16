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

data class RaceItem(val id: Long, val title: String, val amount: Double, val isReward: Boolean, val category: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFF9800), background = Color(0xFF121212), surface = Color(0xFF1E1E1E))) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        RacingAppScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun RacingAppScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("turbo_rush_data", Context.MODE_PRIVATE) }
    var items by remember { mutableStateOf(loadItems(prefs)) }
    var goalAmount by remember { mutableStateOf(prefs.getFloat("racing_goal", 50000f).toDouble()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    fun save(updated: List<RaceItem>) {
        items = updated
        val array = JSONArray()
        updated.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id); put("title", item.title); put("amount", item.amount)
                put("isReward", item.isReward); put("category", item.category)
            }
            array.put(obj)
        }
        prefs.edit().putString("items_json", array.toString()).apply()
    }

    val totalRewards = items.filter { it.isReward }.sumOf { it.amount }
    val totalCosts = items.filter { !it.isReward }.sumOf { it.amount }
    val currentBalance = totalRewards - totalCosts
    val progress = (currentBalance / goalAmount).coerceIn(0.0, 1.0).toFloat()

    Scaffold(
        topBar = {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("🏎️ سباق سيارات | TURBO RUSH", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                Button(onClick = { showExportDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333))) {
                    Text("📤 تقرير")
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFFFF9800)) {
                Text("➕", fontSize = 20.sp)
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("💰 رصيد الفريق", "$${String.format("%.1f", currentBalance)}", Color(0xFF2E7D32), Modifier.weight(1f))
                    StatCard("🏆 الجوائز", "$${String.format("%.1f", totalRewards)}", Color(0xFF1565C0), Modifier.weight(1f))
                    StatCard("🔧 تكاليف التعديل", "$${String.format("%.1f", totalCosts)}", Color(0xFFC62828), Modifier.weight(1f))
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF252525)), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🎯 هدف سيارة خارقة (Supercar GT)", fontWeight = FontWeight.Bold, color = Color.White)
                            Text("${(progress * 100).toInt()}%", color = Color(0xFFFF9800), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp), color = Color(0xFFFF9800))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("الهدف: $$goalAmount | المتبقي: $${(goalAmount - currentBalance).coerceAtLeast(0.0)}", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            item {
                Text("سجل المعاملات وتطوير السيارات 🏁", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
            }
            items(items) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(item.title, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("${item.category} • ${if (item.isReward) "جائزة 🏆" else "تعديل ⚙️"}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                (if (item.isReward) "+$" else "-$") + item.amount,
                                color = if (item.isReward) Color(0xFF66BB6A) else Color(0xFFEF5350),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { save(items.filter { it.id != item.id }) }) {
                                Text("🗑️", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddRaceItemDialog(onDismiss = { showAddDialog = false }, onAdd = { newItem ->
            save(listOf(newItem) + items)
            showAddDialog = false
        })
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("📊 تقرير سباق سيارات - TURBO RUSH") },
            text = {
                Text("المعاملات: ${items.size}\nإجمالي الجوائز: $$totalRewards\nتكاليف الصيانة والترقيات: $$totalCosts\nصافي الخزينة: $$currentBalance\nنسبة إنجاز السيارة الخارقة: ${(progress * 100).toInt()}%")
            },
            confirmButton = {
                Button(onClick = { showExportDialog = false }) { Text("تم") }
            }
        )
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.25f)), shape = RoundedCornerShape(10.dp)) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, fontSize = 11.sp, color = Color.LightGray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun AddRaceItemDialog(onDismiss: () -> Unit, onAdd: (RaceItem) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var isReward by remember { mutableStateOf(false) }
    val categories = listOf("محرك وتيربو ⚡", "إطارات وفرامل 🛞", "جوائز بطولة 🏆", "صيانة المرآب 🔧", "هيكل وتصميم 🏎️")
    var selectedCat by remember { mutableStateOf(categories[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة معاملة سباق جديدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("البند (مثل: محرك V8 / فوز الجولة)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("المبلغ ($)") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    FilterChip(selected = !isReward, onClick = { isReward = false }, label = { Text("تكلفة تعديل ⚙️") })
                    FilterChip(selected = isReward, onClick = { isReward = true }, label = { Text("جائزة فوز 🏆") })
                }
                Text("الفئة:", fontSize = 12.sp, color = Color.Gray)
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(selectedCat, color = Color(0xFFFF9800), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Button(onClick = {
                        val next = (categories.indexOf(selectedCat) + 1) % categories.size
                        selectedCat = categories[next]
                    }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                        Text("تغيير 🔄", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                if (title.isNotBlank() && amt > 0) {
                    onAdd(RaceItem(System.currentTimeMillis(), title, amt, isReward, selectedCat))
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

fun loadItems(prefs: android.content.SharedPreferences): List<RaceItem> {
    val json = prefs.getString("items_json", null) ?: return listOf(
        RaceItem(1L, "جائزة المركز الأول - حلبة الصحراء", 12000.0, true, "جوائز بطولة 🏆"),
        RaceItem(2L, "تعديل محرك شاحن توربيني مزدوج", 4500.0, false, "محرك وتيربو ⚡"),
        RaceItem(3L, "طقم إطارات درِفت احترافية", 1800.0, false, "إطارات وفرامل 🛞")
    )
    val list = mutableListOf<RaceItem>()
    val array = JSONArray(json)
    for (i in 0 until array.length()) {
        val o = array.getJSONObject(i)
        list.add(RaceItem(o.getLong("id"), o.getString("title"), o.getDouble("amount"), o.getBoolean("isReward"), o.getString("category")))
    }
    return list
}