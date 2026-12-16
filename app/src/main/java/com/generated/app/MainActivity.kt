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

data class AIProject(val id: String, val title: String, val style: String, val creditsUsed: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ThumbnailAIScreen()
            }
        }
    }
}

@Composable
fun ThumbnailAIScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("ai_studio_prefs", Context.MODE_PRIVATE) }
    
    var credits by remember { mutableStateOf(prefs.getInt("credits", 500)) }
    val projects = remember { mutableStateListOf<AIProject>() }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val saved = prefs.getString("projects_json", "[]") ?: "[]"
        val jsonArray = JSONArray(saved)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            projects.add(AIProject(obj.getString("id"), obj.getString("title"), obj.getString("style"), obj.getInt("credits")))
        }
    }

    fun saveAll() {
        val array = JSONArray()
        projects.forEach { 
            val obj = JSONObject().apply { put("id", it.id); put("title", it.title); put("style", it.style); put("credits", it.creditsUsed) }
            array.put(obj)
        }
        prefs.edit().putString("projects_json", array.toString()).putInt("credits", credits).apply()
    }

    Scaffold(
        topBar = {
            SmallTopAppBar(title = { Text("ثامبنيل AI Studio", fontWeight = FontWeight.Bold) }, 
                actions = { Text("💰 $credits", modifier = Modifier.padding(16.dp), color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold) })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFF6200EE)) {
                Text("➕", fontSize = 24.sp)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("المشاريع", "${projects.size}", Modifier.weight(1f), Color(0xFFBB86FC))
                StatCard("الرصيد المتبقي", "$credits", Modifier.weight(1f), Color(0xFF03DAC6))
            }

            Text("التصنيفات الشائعة", modifier = Modifier.padding(vertical = 16.dp), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("🎮 ألعاب", "💻 تقنية", "🎬 فلوج", "🍳 طبخ", "📉 تجارة").forEach { cat ->
                    Surface(shape = RoundedCornerShape(20.dp), color = Color.LightGray.copy(alpha = 0.2f)) {
                        Text(cat, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مشاريعك الأخيرة", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { showExportDialog = true }) { Text("📤 تصدير التقرير") }
            }

            projects.forEach { project ->
                ProjectItem(project, onDelete = {
                    projects.remove(project)
                    saveAll()
                })
            }
            
            if (projects.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("لا توجد مشاريع حالياً. ابدأ بإنشاء أول صورة مصغرة! ✨", color = Color.Gray)
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var style by remember { mutableStateOf("Cinematic") }
        AlertDialog(onDismissRequest = { showAddDialog = false },
            title = { Text("إنشاء تصميم جديد") },
            text = {
                Column {
                    TextField(value = title, onValueChange = { title = it }, label = { Text("عنوان الفيديو") })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("اختر النمط الفني:")
                    val styles = listOf("Cinematic", "Anime", "3D Render", "Minimalist")
                    styles.forEach { s ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { style = s }) {
                            RadioButton(selected = style == s, onClick = { style = s })
                            Text(s)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (credits >= 10) {
                        projects.add(0, AIProject(System.currentTimeMillis().toString(), title, style, 10))
                        credits -= 10
                        saveAll()
                        showAddDialog = false
                    }
                }) { Text("توليد بالذكاء الاصطناعي (10 💰)") }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(onDismissRequest = { showExportDialog = false },
            title = { Text("تصدير ملخص الاستهلاك") },
            text = { Text("سيتم تصدير قائمة تحتوي على ${projects.size} مشروعاً. إجمالي الاستهلاك: ${projects.sumOf { it.creditsUsed }} نقطة.") },
            confirmButton = { Button(onClick = { showExportDialog = false }) { Text("موافق") } }
        )
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier, color: Color) {
    Card(modifier = modifier, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f))) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProjectItem(project: AIProject, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), shape = RoundedCornerShape(12.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(60.dp).background(Color.DarkGray, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Text("🖼️", fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(project.title, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("النمط: ${project.style}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            IconButton(onClick = onDelete) { Text("🗑️") }
        }
    }
}