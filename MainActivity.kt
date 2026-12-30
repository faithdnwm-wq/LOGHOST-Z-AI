package com.loghostz.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private data class ChatMessage(val fromUser: Boolean, val text: String)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val prefs = getSharedPreferences("loghostz", MODE_PRIVATE)
  setContent {
   var key by remember { mutableStateOf(prefs.getString("gemini_key", "") ?: "") }
   var showSettings by remember { mutableStateOf(key.isBlank()) }
   var prompt by remember { mutableStateOf("") }
   var busy by remember { mutableStateOf(false) }
   var notice by remember { mutableStateOf("") }
   val chat = remember { mutableStateListOf<ChatMessage>() }
   val scope = rememberCoroutineScope()
   MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFB66CFF), background = Color(0xFF080910), surface = Color(0xFF171925))) {
    Column(Modifier.fillMaxSize().background(Color(0xFF080910)).padding(14.dp)) {
     Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text("LØGHØST-Z AI", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
      TextButton(onClick = { showSettings = !showSettings }) { Text("الإعدادات") }
     }
     Text("مساعد ذكي للبرمجة والتعلّم", color = Color.LightGray)
     if (showSettings) {
      Spacer(Modifier.height(10.dp))
      Text("Gemini API Key", color = Color.White)
      OutlinedTextField(value = key, onValueChange = { key = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("ألصق مفتاح API هنا") })
      Button(onClick = { prefs.edit().putString("gemini_key", key.trim()).apply(); showSettings = false; notice = "تم حفظ المفتاح على الجهاز" }) { Text("حفظ") }
      Text("أنشئ مفتاحك من aistudio.google.com/app/apikey ولا تشاركه.", color = Color(0xFFFFC978), fontSize = 12.sp)
     }
     Spacer(Modifier.height(8.dp))
     LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (chat.isEmpty()) item { Text("ابدأ محادثة بعد إضافة مفتاح Gemini من الإعدادات.", color = Color.Gray) }
      items(chat) { m ->
       Surface(color = if (m.fromUser) Color(0xFF30213F) else Color(0xFF1A1C29), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
         Text(if (m.fromUser) "أنت" else "LØGHØST-Z", color = Color(0xFFD09BFF), fontWeight = FontWeight.Bold)
         Text(m.text, color = Color.White)
        }
       }
      }
     }
     if (notice.isNotBlank()) Text(notice, color = Color(0xFFFFC978), fontSize = 12.sp)
     OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("اكتب سؤالك...") }, enabled = !busy)
     Button(onClick = {
      val q = prompt.trim()
      if (q.isNotEmpty() && !busy) {
       if (key.isBlank()) { showSettings = true; notice = "أدخل مفتاح Gemini أولاً" }
       else {
        prompt = ""; chat.add(ChatMessage(true, q)); busy = true; notice = ""
        scope.launch {
         try { chat.add(ChatMessage(false, GeminiClient.ask(key.trim(), q))) }
         catch (e: Exception) { notice = "خطأ بالاتصال: ${e.message ?: "غير معروف"}" }
         finally { busy = false }
        }
       }
      }
     }, enabled = !busy, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text(if (busy) "جاري التفكير..." else "إرسال") }
     Text("يتطلب إنترنت ومفتاح Gemini API. هذه نسخة أولية.", color = Color.Gray, fontSize = 11.sp)
    }
   }
  }
 }
}
