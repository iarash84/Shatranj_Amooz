package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("about_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column {
                    Text(
                        text = "درباره برنامه",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "هدف، کارکرد و شرایط استفاده از شطرنج‌آموز",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // App identity card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "آکادمی هوشمند شطرنج به زبان فارسی",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "نسخه ۱.۱.۸",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                }
            }

            AboutCard(
                icon = Icons.Filled.School,
                title = "هدف برنامه",
                body = "شطرنج‌آموز برای این ساخته شده که یادگیری شطرنج به زبان فارسی ساده، جذاب و در دسترس باشد. " +
                    "می‌خواهد بدون نیاز به کلاس گران‌قیمت یا کتاب‌های پیچیده، هر کسی از مبتدی تا بازیکن متوسط بتواند " +
                    "قدم‌به‌قدم شطرنج را یاد بگیرد، تمرین کند و پیشرفت خودش را ببیند."
            )

            AboutCard(
                icon = Icons.Filled.AutoAwesome,
                title = "برنامه چه کارهایی انجام می‌دهد؟",
                items = listOf(
                    "بازی با حریف هوشمند در ۵ سطح دشواری، از مبتدی تا استاد",
                    "امتیازدهی هوشمند به حرکات خوب و هشدار وقتی حرکت بهتری را از دست می‌دهی",
                    "۱۰۰ معمای تاکتیکی در سه سطح آسان، متوسط و سخت",
                    "مدرسه مهره‌ها: آموزش حرکت هر مهره، کیش، مات، قلعه و آن‌پاسان",
                    "درس‌های استراتژی و مفاهیم ویژه برای تقویت تفکر شطرنجی",
                    "سیستم امتیاز، سطح، نشان و زنجیره روزانه برای انگیزه بیشتر",
                    "آمار و تاریخچه بازی‌ها روی دستگاه خودت"
                )
            )

            AboutCard(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = "رایگان، بدون تبلیغات و بدون خرید",
                body = "شطرنج‌آموز کاملاً رایگان است. هیچ تبلیغی در آن نمایش داده نمی‌شود و هیچ خرید درون‌برنامه‌ای یا اشتراک پولی ندارد. " +
                    "همه درس‌ها، معماها و امکانات بازی از ابتدا باز هستند. بازی و آموزش اصلی روی خود دستگاه اجرا می‌شود و " +
                    "برای استفاده از آن به اینترنت نیاز نداری. اگر بازی را دوست داشتی، می‌توانی با معرفی آن به دوستانت از پروژه حمایت کنی."
            )

            AboutCard(
                icon = Icons.Filled.Lock,
                title = "حریم خصوصی",
                body = "پیشرفت، امتیازها و تاریخچه بازی‌ها فقط روی دستگاه خودت ذخیره می‌شود. " +
                    "برنامه حسابی نمی‌سازد و اطلاعات شخصی تو را نمی‌فروشد."
            )

            AboutCard(
                icon = Icons.Filled.CheckCircle,
                title = "کد منبع و مجوز",
                body = "کد منبع شطرنج‌آموز در دسترس است و با هدف آموزشی و غیرتجاری منتشر شده است. " +
                    "استفاده شخصی، آموزشی و غیرانتفاعی از آن آزاد است؛ ولی فروش برنامه یا استفاده تجاری و تبلیغاتی از آن " +
                    "بدون اجازه مجاز نیست. نسخه‌های تغییر‌یافته هم باید با همین شرایط منتشر شوند."
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "ساخته‌شده با عشق برای دوستداران شطرنج فارسی‌زبان",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AboutCard(
    icon: ImageVector,
    title: String,
    body: String? = null,
    items: List<String> = emptyList()
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (body != null) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items.forEach { item ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
