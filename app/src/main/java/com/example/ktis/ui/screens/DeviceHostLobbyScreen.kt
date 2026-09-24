package com.example.ktis.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ktis.ui.theme.WoodMedium


/*
 * ============================================================
 * DeviceHostLobbyScreen
 * ============================================================
 *
 * صفحه‌ی میزبان بازی چنددستگاهی.
 *
 * میزبان IP و پورت خودش رو می‌بینه، منتظر می‌مونه
 * تا کلاینت‌ها join بشن، و بعد بازی رو شروع می‌کنه.
 *
 * فعلاً network واقعی نیست، فقط UI.
 */
@Composable
fun DeviceHostLobbyScreen(
    hostIp: String,
    hostPort: Int,
    joinedPlayers: List<String>,
    onStartGame: () -> Unit,
    onBack: () -> Unit
) {

    val canStart =
        joinedPlayers.isNotEmpty()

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
                text = "میزبان بازی چنددستگاهی",
                color = Caramel,
                fontFamily = NazaninFont,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            /*
             * کارت اطلاعات اتصال
             */
            InfoCard(
                title = "اطلاعات اتصال",
                items = listOf(
                    "IP: $hostIp",
                    "پورت: $hostPort"
                )
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Text(
                text = "این اطلاعات رو به بازیکن‌های دیگه بده",
                color = Caramel.copy(alpha = 0.75f),
                fontFamily = NazaninFont,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            /*
             * لیست بازیکنان
             */
            Text(
                text = "بازیکنان متصل",
                color = Caramel,
                fontFamily = NazaninFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            if (joinedPlayers.isEmpty()) {

                Text(
                    text = "هنوز کسی وصل نشده...",
                    color = Caramel.copy(alpha = 0.6f),
                    fontFamily = NazaninFont,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(20.dp)
                )

            } else {

                joinedPlayers.forEachIndexed { index, name ->

                    PlayerRow(
                        index = index + 1,
                        name = name
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            WoodenButton(
                text = "شروع بازی",
                enabled = canStart,
                highlighted = true,
                onClick = onStartGame
            )

            Spacer(
                modifier = Modifier.height(10.dp)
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


@Composable
private fun InfoCard(
    title: String,
    items: List<String>
) {

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WoodMedium.copy(alpha = 0.92f),
                        WoodDark.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Caramel.copy(alpha = 0.35f),
                shape = shape
            )
            .padding(
                horizontal = 20.dp,
                vertical = 16.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = title,
            color = Caramel,
            fontFamily = NazaninFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        items.forEach { item ->

            Text(
                text = item,
                color = Caramel,
                fontFamily = NazaninFont,
                fontSize = 16.sp
            )
        }
    }
}


@Composable
private fun PlayerRow(
    index: Int,
    name: String
) {

    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WoodMedium.copy(alpha = 0.92f),
                        WoodDark.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Caramel.copy(alpha = 0.35f),
                shape = shape
            )
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {

        Text(
            text = "$index.",
            color = Caramel.copy(alpha = 0.7f),
            fontFamily = NazaninFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.padding(6.dp)
        )

        Text(
            text = name,
            color = Caramel,
            fontFamily = NazaninFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}