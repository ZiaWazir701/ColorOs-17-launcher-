package com.zia.launcher

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

data class AppInfo(val name: String, val pkg: String, val icon: ImageBitmap)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val apps = loadApps()
        setContent { HomeScreen(apps) { pkg ->
            packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) }
        } }
    }

    fun loadApps(): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .map {
                AppInfo(
                    it.loadLabel(packageManager).toString(),
                    it.activityInfo.packageName,
                    it.loadIcon(packageManager).toBitmap()
                )
            }.distinctBy { it.pkg }.sortedBy { it.name.lowercase() }
    }
}

fun Drawable.toBitmap(): ImageBitmap {
    val bmp = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bmp.asImageBitmap()
}

@Composable
fun HomeScreen(apps: List<AppInfo>, onClick: (String) -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xFF0B1026))) {
        Column(Modifier.fillMaxSize().padding(top = 48.dp)) {
            Text("ColorOS 17", color = Color.White, fontSize = 28.sp,
                modifier = Modifier.padding(start = 20.dp))
            Spacer(Modifier.height(20.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                contentPadding = PaddingValues(bottom = 110.dp)
            ) {
                items(apps) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp).clickable { onClick(app.pkg) }
                    ) {
                        Image(app.icon, null,
                            Modifier.size(60.dp).clip(RoundedCornerShape(18.dp)))
                        Spacer(Modifier.height(4.dp))
                        Text(app.name, color = Color.White, fontSize = 11.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center)
                    }
                }
            }
        }

        // Frosted Glass Dock
        Row(
            Modifier.align(Alignment.BottomCenter)
                .padding(16.dp).fillMaxWidth().height(84.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(32.dp))
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.take(4).forEach { app ->
                Image(app.icon, null,
                    Modifier.size(58.dp).clip(RoundedCornerShape(18.dp))
                        .clickable { onClick(app.pkg) })
            }
        }
    }
}
