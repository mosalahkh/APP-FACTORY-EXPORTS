package com.generated.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var num1 by remember { mutableStateOf("") }
            var num2 by remember { mutableStateOf("") }
            var res by remember { mutableStateOf("0") }
            val history = remember { mutableStateListOf<String>() }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF0B0E14)) {
                    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("ادارة المصروفات", color = Color(0xFF38BDF8), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = num1, onValueChange = { num1 = it }, label = { Text("الرقم الأول") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = num2, onValueChange = { num2 = it }, label = { Text("الرقم الثاني") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("+", "-", "×", "÷").forEach { op ->
                                Button(
                                    onClick = {
                                        val a = num1.toDoubleOrNull() ?: 0.0
                                        val b = num2.toDoubleOrNull() ?: 0.0
                                        val out = when (op) {
                                            "+" -> a + b
                                            "-" -> a - b
                                            "×" -> a * b
                                            else -> if (b != 0.0) a / b else 0.0
                                        }
                                        res = out.toString()
                                        history.add(0, "$a $op $b = $res")
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text(op, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                        Surface(color = Color(0xFF151923), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("النتيجة: $res", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { num1 = ""; num2 = ""; res = "0" }) { Text("مسح") }
                            }
                        }
                        history.take(5).forEach { item ->
                            Text(item, color = Color(0xFF94A3B8), fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}