package com.example.appdevelopment.View

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.appdevelopment.DashboardActivity

data class NavTab(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val screen: Class<*>,
)

// bottom navigation used on the four main pages
@Composable
fun BottomNavBar(current: String) {
    val context = LocalContext.current
    val activity = context as Activity

    val tabs = listOf(
        NavTab("home", "Home", Icons.Outlined.Home, DashboardActivity::class.java),
        NavTab("sales", "Sales", Icons.AutoMirrored.Outlined.ReceiptLong, SalesActivity::class.java),
        NavTab("inventory", "Inventory", Icons.Outlined.Inventory2, StockActivity::class.java),
        NavTab("more", "More", Icons.Outlined.GridView, MoreActivity::class.java),
    )

    Column {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = current == tab.key,
                    onClick = {
                        if (current != tab.key) {
                            val intent = Intent(context, tab.screen)
                            // home stays at the bottom of the stack so back always returns there
                            if (tab.key == "home") intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            context.startActivity(intent)
                            if (current != "home") activity.finish()
                        }
                    },
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = { Text(tab.label) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
