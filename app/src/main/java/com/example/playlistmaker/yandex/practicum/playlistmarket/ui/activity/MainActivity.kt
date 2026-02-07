package com.example.playlistmaker.yandex.practicum.playlistmarket.ui.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playlistmaker.PlaylistHost
import com.example.playlistmaker.R

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                PlaylistHost() // Используем навигационный хост
            }
        }
    }
}

@Composable
fun MainScreen(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current

    Column(modifier = Modifier
        .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    color = Color(0xFF3F7BFA),
                    shape = RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 0.dp)
                )
                .padding(start = 16.dp, top = 48.dp)
        ) {
            Text(
                text = "Playlist maker",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 0.dp)
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(vertical = 0.dp)
        ) {
            // Поиск - теперь использует навигацию
            MenuItem(
                iconRes = R.drawable.search,
                title = "Поиск",
                onClick = onSearchClick
            )

            // Плейлисты - пока остается с Toast
            MenuItem(
                iconRes = R.drawable.playlist,
                title = "Плейлисты",
                onClick = { showToast(context, "Плейлисты") }
            )

            // Избранное - пока остается с Toast
            MenuItem(
                iconRes = R.drawable.like,
                title = "Избранное",
                onClick = { showToast(context, "Избранное") }
            )

            // Настройки - теперь использует навигацию
            MenuItem(
                iconRes = R.drawable.settings,
                title = "Настройки",
                onClick = onSettingsClick
            )

            MenuItem(
                iconRes = R.drawable.search,
                title = "FAB Example",
                onClick = {
                    val intent = Intent(context, FabBottomSheetActivity::class.java)
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun MenuItem(
    iconRes: Int,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Filled.ArrowForward,
            contentDescription = null,
            tint = Color(0xFF8E8E93),
            modifier = Modifier.size(20.dp)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))
}

private fun showToast(context: Context, buttonName: String) {
    Toast.makeText(context, "Нажата кнопка \"$buttonName\"", Toast.LENGTH_SHORT).show()
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MaterialTheme {
        MainScreen(
            onSearchClick = {},
            onSettingsClick = {}
        )
    }
}