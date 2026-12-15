package com.generated.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var count by remember { mutableStateOf(0) }
            val azkar = listOf("سبحان الله", "الحمد لله", "الله أكبر", "أستغفر الله")
            var index by remember { mutableStateOf(0) }

            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("مسبحه", fontSize = 22.sp)
                Spacer(Modifier.height(16.dp))
                Text(azkar[index], fontSize = 28.sp)
                Spacer(Modifier.height(12.dp))
                Text("العدد: $count", fontSize = 36.sp)
                Spacer(Modifier.height(24.dp))
                Button(onClick = { count++ }) { Text("تسبيح +1") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = {
                    count = 0
                    index = (index + 1) % azkar.size
                }) { Text("الذكر التالي") }
            }
        }
    }
}