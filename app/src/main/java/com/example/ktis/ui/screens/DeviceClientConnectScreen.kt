package com.example.ktis.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ktis.R
import com.example.ktis.ui.components.WoodenButton
import com.example.ktis.ui.theme.Caramel
import com.example.ktis.ui.theme.NazaninFont
import com.example.ktis.ui.theme.WoodDark


/*
 * ============================================================
 * DeviceClientConnectScreen
 * ============================================================
 *
 * صفحه‌ی اتصال کلاینت.
 *
 * کاربر IP میزبان رو وارد می‌کنه و روی
 * «اتصال» می‌زنه.
 *
 * فعلاً network واقعی نیست.
 */
@Composable
fun DeviceClientConnectScreen(
    onConnect: (hostIp: String, playerName: String) -> Unit,
    onBack: () -> Unit
) {

    var hostIp by remember {
        mutableStateOf("")
    }

    var playerName by remember {
        mutableStateOf("")
    }

    val canConnect =
        hostIp.trim().isNotEmpty() &&
                playerName.trim().isNotEmpty()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(
                id = R.drawable.menu_wood_background
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.12f),
                            Color.Black.copy(alpha = 0.5f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 28.dp,
                    vertical = 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "KTIS",
                color = Caramel,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = "اتصال به میزبان",
                color = Caramel,
                fontFamily = NazaninFont,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            Text(
                text = "نام خودت رو وارد کن",
                color = Caramel,
                fontFamily = NazaninFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = playerName,
                onValueChange = { playerName = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                label = {
                    Text(
                        text = "نام بازیکن",
                        fontFamily = NazaninFont
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Caramel,
                    unfocusedTextColor = Caramel.copy(alpha = 0.85f),
                    focusedBorderColor = Caramel,
                    unfocusedBorderColor = Caramel.copy(alpha = 0.4f),
                    focusedLabelColor = Caramel,
                    unfocusedLabelColor = Caramel.copy(alpha = 0.6f),
                    cursorColor = Caramel,
                    focusedContainerColor = WoodDark.copy(alpha = 0.25f),
                    unfocusedContainerColor = WoodDark.copy(alpha = 0.18f)
                )
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "IP میزبان",
                color = Caramel,
                fontFamily = NazaninFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = hostIp,
                onValueChange = { hostIp = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                label = {
                    Text(
                        text = "مثلاً 192.168.1.5",
                        fontFamily = NazaninFont
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Caramel,
                    unfocusedTextColor = Caramel.copy(alpha = 0.85f),
                    focusedBorderColor = Caramel,
                    unfocusedBorderColor = Caramel.copy(alpha = 0.4f),
                    focusedLabelColor = Caramel,
                    unfocusedLabelColor = Caramel.copy(alpha = 0.6f),
                    cursorColor = Caramel,
                    focusedContainerColor = WoodDark.copy(alpha = 0.25f),
                    unfocusedContainerColor = WoodDark.copy(alpha = 0.18f)
                )
            )

            Spacer(
                modifier = Modifier.height(30.dp)
            )

            WoodenButton(
                text = "اتصال",
                enabled = canConnect,
                highlighted = true,
                onClick = {
                    onConnect(
                        hostIp.trim(),
                        playerName.trim()
                    )
                }
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            WoodenButton(
                text = "بازگشت",
                onClick = onBack
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}