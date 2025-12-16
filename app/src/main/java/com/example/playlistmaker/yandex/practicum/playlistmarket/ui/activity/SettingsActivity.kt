package com.example.playlistmaker.yandex.practicum.playlistmarket.ui.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playlistmaker.R

@Composable
fun SettingsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // Заголовок с иконкой стрелки назад
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.Black
                )
            }

            Text(
                text = stringResource(R.string.settings_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        // Настройки
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            SettingsItem(
                title = stringResource(R.string.dark_theme),
                rightIcon = R.drawable.off,
                onClick = { }
            )

            Spacer(modifier = Modifier.height(16.dp))

            SettingsItem(
                title = stringResource(R.string.share_app),
                rightIcon = R.drawable.share,
                onClick = { shareApp(context) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            SettingsItem(
                title = stringResource(R.string.write_to_support),
                rightIcon = R.drawable.support,
                onClick = { writeToSupport(context) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            SettingsItem(
                title = stringResource(R.string.user_agreement),
                rightIcon = R.drawable.arrow2,
                onClick = { openUserAgreement(context) }
            )
        }
    }
}

@Composable
fun SettingsItem(
    title: String,
    rightIcon: Int,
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


        Spacer(modifier = Modifier.width(12.dp))

        // Текст
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Icon(
            painter = painterResource(id = rightIcon),
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(24.dp)
        )
    }
}

// Функция для шаринга приложения
private fun shareApp(context: Context) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_app_subject))
        putExtra(
            Intent.EXTRA_TEXT,
            context.getString(R.string.share_app_text)
        )
    }
    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.share_app_chooser_title)))
}

// Функция для отправки письма в поддержку
private fun writeToSupport(context: Context) {
    val email = context.getString(R.string.support_email) // Ваш email
    val subject = context.getString(R.string.support_email_subject)
    val body = context.getString(R.string.support_email_body)

    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }

    try {
        context.startActivity(emailIntent)
    } catch (e: Exception) {

    }
}

// Функция для открытия пользовательского соглашения
private fun openUserAgreement(context: Context) {
    val agreementUrl = context.getString(R.string.user_agreement_url)
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(agreementUrl))
    context.startActivity(intent)
}
