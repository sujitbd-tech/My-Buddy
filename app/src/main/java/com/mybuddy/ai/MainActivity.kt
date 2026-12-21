package com.mybuddy.ai

import android.os.Bundle
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { BuddyHome(this) } }
}
private data class Feature(val title:String,val detail:String,val icon:ImageVector)

@Composable
fun BuddyHome(activity: Activity) {
 var availableUpdate by remember { mutableStateOf<BuddyUpdate?>(null) }
 LaunchedEffect(Unit) {
  AppUpdater.check(activity) { result -> availableUpdate = result }
 }
 if (availableUpdate != null) {
  AlertDialog(
   onDismissRequest = { availableUpdate = null },
   title = { Text("My Buddy update available") },
   text = { Text("Version ${availableUpdate!!.versionName} is ready. Download and install it now?") },
   confirmButton = {
    TextButton(onClick = {
     val update = availableUpdate!!
     availableUpdate = null
     AppUpdater.downloadAndInstall(activity, update)
    }) { Text("Update Now") }
   },
   dismissButton = { TextButton(onClick = { availableUpdate = null }) { Text("Later") } }
  )
 }
 var bn by remember { mutableStateOf(true) }
 var message by remember { mutableStateOf("") }
 var response by remember { mutableStateOf("") }
 val features = listOf(
  Feature(if(bn)"আমার নোট" else "My Notes",if(bn)"নোট সংরক্ষণ" else "Save notes",Icons.Default.EditNote),
  Feature(if(bn)"প্ল্যানার" else "Planner",if(bn)"কাজ ও পরিকল্পনা" else "Tasks & plans",Icons.Default.CalendarMonth),
  Feature(if(bn)"খরচের হিসাব" else "Expenses",if(bn)"আয়-ব্যয় ট্র্যাক" else "Track spending",Icons.Default.AccountBalanceWallet),
  Feature(if(bn)"রিমাইন্ডার" else "Reminders",if(bn)"সময়মতো মনে করাবে" else "Stay on schedule",Icons.Default.NotificationsActive),
  Feature(if(bn)"মেমোরি" else "Memory",if(bn)"গুরুত্বপূর্ণ তথ্য" else "Useful context",Icons.Default.Psychology),
  Feature(if(bn)"ফোন টুলস" else "Phone Tools",if(bn)"দ্রুত নিয়ন্ত্রণ" else "Quick controls",Icons.Default.PhoneAndroid)
 )
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF78DCCB),background=Color(0xFF0B1220),surface=Color(0xFF151F30))) {
  Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) {
   Column(Modifier.fillMaxSize().padding(20.dp)) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
     Column {
      Text("MY BUDDY",color=Color(0xFF78DCCB),fontWeight=FontWeight.Bold,letterSpacing=2.sp)
      Text(if(bn)"তোমার ব্যক্তিগত সহকারী" else "Your personal assistant",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
     }
     TextButton(onClick={bn=!bn}) { Text(if(bn)"EN" else "বাং") }
    }
    Spacer(Modifier.height(20.dp))
    Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF1C3040))) {
     Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally) {
      Box(Modifier.size(72.dp).background(Color(0xFF244B55),CircleShape),contentAlignment=Alignment.Center) { Icon(Icons.Default.AutoAwesome,null,tint=Color(0xFF78DCCB),modifier=Modifier.size(36.dp)) }
      Spacer(Modifier.height(10.dp))
      Text(if(bn)"হ্যালো! আমি My Buddy" else "Hello! I'm My Buddy",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
      Text(if(bn)"কীভাবে সাহায্য করতে পারি?" else "How can I help you today?",color=Color(0xFFB9C7D8))
      Spacer(Modifier.height(12.dp))
      FilledTonalButton(onClick={response=if(bn)"ভয়েস ফিচার পরবর্তী ধাপে যুক্ত হবে।" else "Voice support is coming in the next phase."}) { Icon(Icons.Default.Mic,null); Spacer(Modifier.width(8.dp)); Text(if(bn)"কথা বলুন" else "Talk to Buddy") }
     }
    }
    Spacer(Modifier.height(18.dp))
    Text(if(bn)"তোমার স্পেস" else "YOUR SPACE",color=Color(0xFF91A5BC),fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
    Spacer(Modifier.height(10.dp))
    LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
     items(features) { f -> Card(shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF151F30))) {
      Column(Modifier.fillMaxWidth().padding(15.dp)) { Icon(f.icon,null,tint=Color(0xFF78DCCB),modifier=Modifier.size(27.dp)); Spacer(Modifier.height(12.dp)); Text(f.title,color=Color.White,fontWeight=FontWeight.SemiBold); Text(f.detail,color=Color(0xFF91A5BC),fontSize=11.sp) }
     } }
    }
    OutlinedTextField(value=message,onValueChange={message=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text(if(bn)"Buddy-কে কিছু লিখুন..." else "Message Buddy...")},trailingIcon={IconButton(onClick={if(message.isNotBlank()){response=if(bn)"চ্যাট ইঞ্জিন পরবর্তী ধাপে যুক্ত হবে।" else "Chat engine will be added in the next phase.";message=""}}){Icon(Icons.Default.Send,"Send")}})
    if(response.isNotBlank()) Text(response,color=Color(0xFF78DCCB),fontSize=12.sp,modifier=Modifier.padding(top=6.dp))
   }
  }
 }
}
