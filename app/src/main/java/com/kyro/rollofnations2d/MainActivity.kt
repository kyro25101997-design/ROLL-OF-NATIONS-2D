package com.kyro.rollofnations2d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF101511)
private val Panel = Color(0xFF1B241D)
private val Accent = Color(0xFF9BAF75)
private val Muted = Color(0xFF9AA69A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    CommandScreen()
                }
            }
        }
    }
}

@Composable
private fun CommandScreen() {
    var status by remember { mutableStateOf("SYSTEM ONLINE  •  OFFLINE MODE") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            "ROLL OF NATIONS",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp
        )
        Text(
            "2D STRATEGY EDITION  /  COMMAND CENTER",
            color = Accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(16.dp))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("WORLD STATUS", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("2026  •  GLOBAL STRATEGIC OVERVIEW", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    "The world awaits your leadership.",
                    color = Muted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("MODE", "OFFLINE", Modifier.weight(1f))
                    StatCard("TURN", "01 / 2026", Modifier.weight(1f))
                    StatCard("STATUS", "READY", Modifier.weight(1f))
                }
            }
        }
        Text("COMMAND MODULES", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        ModuleCard("WORLD MAP", "Country selection and global overview")
        ModuleCard("MILITARY", "Armed forces, units and operations")
        ModuleCard("ECONOMY", "National budget, revenue and trade")
        ModuleCard("DIPLOMACY", "Relations, treaties and alliances")
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { status = "PROTOTYPE INITIALIZED  •  GAME SYSTEMS IN DEVELOPMENT" },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("INITIALIZE COMMAND", color = Color(0xFF101510), fontWeight = FontWeight.Black)
        }
        Text(status, color = Muted, fontSize = 10.sp)
        Text("EARLY PROTOTYPE  •  BUILD 0.1.0", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFF273329), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ModuleCard(title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(12.dp))
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(description, color = Muted, fontSize = 11.sp)
        }
    }
}
