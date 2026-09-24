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
 * DeviceClientLobbyScreen
 * ============================================================
 *
 * صفحه‌ی انتظار کلاینت.
 *
 * کلاینت منتظر می‌مونه که میزبان بازی رو شروع کنه.
 */
@Composable
fun DeviceClientLobbyScreen(
    hostIp: String,
    playerName: String,
    joinedPlayers: List<String>,
    onBack: () -> Unit
) {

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
                text = "در انتظار میزبان",
                color = Caramel,
                fontFamily = NazaninFont,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            StatusCard(
                playerName = playerName,
                hostIp = hostIp
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "بازیکنان در لابی",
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
                    text = "در حال بارگذاری...",
                    color = Caramel.copy(alpha = 0.6f),
                    fontFamily = NazaninFont,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(20.dp)
                )

            } else {

                joinedPlayers.forEachIndexed { index, name ->

                    PlayerRow(
                        index = index + 1,
                        name = name,
                        isYou = name == playerName
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "منتظر شروع بازی توسط میزبان...",
                color = Caramel.copy(alpha = 0.75f),
                fontFamily = NazaninFont,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(28.dp)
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
private fun StatusCard(
    playerName: String,
    hostIp: String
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
            text = "متصل شدی",
            color = Caramel,
            fontFamily = NazaninFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "نام: $playerName",
            color = Caramel,
            fontFamily = NazaninFont,
            fontSize = 15.sp
        )

        Text(
            text = "میزبان: $hostIp",
            color = Caramel.copy(alpha = 0.8f),
            fontFamily = NazaninFont,
            fontSize = 14.sp
        )
    }
}


@Composable
private fun PlayerRow(
    index: Int,
    name: String,
    isYou: Boolean
) {

    val shape = RoundedCornerShape(14.dp)

    val backgroundColor =
        if (isYou) {
            Brush.verticalGradient(
                colors = listOf(
                    Caramel.copy(alpha = 0.9f),
                    WoodMedium.copy(alpha = 0.9f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    WoodMedium.copy(alpha = 0.92f),
                    WoodDark.copy(alpha = 0.92f)
                )
            )
        }

    val textColor =
        if (isYou) {
            WoodDark
        } else {
            Caramel
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor)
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
            color = textColor.copy(alpha = 0.7f),
            fontFamily = NazaninFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.padding(6.dp)
        )

        Text(
            text = name,
            color = textColor,
            fontFamily = NazaninFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        if (isYou) {

            Spacer(
                modifier = Modifier.padding(4.dp)
            )

            Text(
                text = "(تو)",
                color = textColor.copy(alpha = 0.7f),
                fontFamily = NazaninFont,
                fontSize = 13.sp
            )
        }
    }
}