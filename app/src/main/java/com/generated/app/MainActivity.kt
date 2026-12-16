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

data class CarItem(val id: Long, val name: String, val speed: Int, val price: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
                    RacingGameApp()
                }
            }
        }
    }
}

@Composable
fun RacingGameApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("turbo_rush_prefs", Context.MODE_PRIVATE) }
    
    var balance by remember { mutableStateOf(prefs.getInt("balance", 1000)) }
    var garageJson = remember { mutableStateOf(prefs.getString("garage", "[]") ?: "[]") }
    var garageList = remember { mutableStateListOf<CarItem>().apply { addAll(parseGarage(garageJson.value)) } }
    var showExport by remember { mutableStateOf(false) }
    var isRacing by remember { mutableStateOf(false) }

    fun save() {
        val array = JSONArray()
        garageList.forEach { 
            val obj = JSONObject()
            obj.put("id", it.id); obj.put("name", it.name); obj.put("speed", it.speed); obj.put("price", it.price)
            array.put(obj)
        }
        prefs.edit().putInt("balance", balance).putString("garage", array.toString()).apply()
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("🏎️ توربو راش: سباق المحترفين", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Card(modifier = Modifier.weight(1f).padding(4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E88E5))) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("الرصيد الحالي", color = Color.White, fontSize = 12.sp)
                    Text("💰 $balance", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
            Card(modifier = Modifier.weight(1f).padding(4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF43A047))) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("عدد السيارات", color = Color.White, fontSize = 12.sp)
                    Text("🚘 ${garageList.size}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (isRacing) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(8.dp).padding(vertical = 8.dp), color = Color.Yellow)
            Text("جاري السباق... 🏁", color = Color.Yellow, modifier = Modifier.align(Alignment.CenterHorizontally))
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                val win = (200..500).random()
                balance += win
                isRacing = false
                save()
            }
        } else {
            Button(onClick = { isRacing = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                Text("ابدأ سباق سريع 🏁", fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("🛠️ المرآب الخاص بك", fontSize = 18.sp, color = Color.LightGray)
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(garageList) { car ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C))) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🏎️", fontSize = 30.sp)
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(car.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("السرعة: ${car.speed} كم/س", color = Color.Gray, fontSize = 12.sp)
                        }
                        IconButton(onClick = { garageList.remove(car); save() }) { Text("🗑️") }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (balance >= 500) {
                    balance -= 500
                    garageList.add(CarItem(System.currentTimeMillis(), "سيارة رياضية ${garageList.size + 1}", (200..350).random(), 500))
                    save()
                }
            }, modifier = Modifier.weight(1f)) { Text("➕ شراء سيارة") }
            
            Button(onClick = { showExport = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)) {
                Text("📤 ملخص")
            }
        }
    }

    if (showExport) {
        AlertDialog(
            onDismissRequest = { showExport = false },
            title = { Text("تقرير السباق") },
            text = { Text("إجمالي الرصيد: $balance\nعدد السيارات: ${garageList.size}\nأسرع سيارة: ${garageList.maxByOrNull { it.speed }?.name ?: "لا يوجد"}") },
            confirmButton = { TextButton(onClick = { showExport = false }) { Text("إغلاق") } }
        )
    }
}

fun parseGarage(json: String): List<CarItem> {
    val list = mutableListOf<CarItem>()
    try {
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(CarItem(obj.getLong("id"), obj.getString("name"), obj.getInt("speed"), obj.getInt("price")))
        }
    } catch (e: Exception) { }
    return list
}