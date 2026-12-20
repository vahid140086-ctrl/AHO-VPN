package com.aho.vpn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

private val Neon = Color(0xFFC5FF43)
private val Dark = Color(0xFF080808)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AhoApp()
        }
    }
}

@Composable
fun AhoApp() {
    var connected by remember { mutableStateOf(false) }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Dark)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(35.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "AHO VPN",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("A", color = Neon, fontSize = 35.sp,
                    fontWeight = FontWeight.ExtraBold)
            }

            Spacer(Modifier.height(65.dp))

            Text(
                "SECURE YOUR CONNECTION",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(35.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(Color(0xFF111111), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("AHO", color = Neon, fontSize = 55.sp,
                        fontWeight = FontWeight.Black)
                    Text(
                        if (connected) "CONNECTED" else "READY TO CONNECT",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            Text("🇩🇪   Germany   •   VMess",
                color = Color.White, fontSize = 17.sp)

            Spacer(Modifier.height(35.dp))

            Button(
                onClick = { connected = !connected },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(75.dp),
                shape = RoundedCornerShape(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Neon,
                    contentColor = Color.Black
                )
            ) {
                Text(
                    if (connected) "DISCONNECT" else "CONNECT",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(35.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatCard("DOWNLOAD", "0 KB/s")
                StatCard("UPLOAD", "0 KB/s")
            }

            Spacer(Modifier.weight(1f))

            Text("AHO VPN • FAST AND SECURE",
                color = Color.Gray, fontSize = 11.sp)

            Spacer(Modifier.height(15.dp))
        }
    }
}

@Composable
fun StatCard(title: String, value: String) {
    Column(
        modifier = Modifier
            .width(150.dp)
            .background(Color(0xFF151515), RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Text(title, color = Color.Gray, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
        Text(value, color = Color.White, fontSize = 19.sp,
            fontWeight = FontWeight.Bold)
    }
}
