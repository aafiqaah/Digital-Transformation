package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.IOSTextPrimaryLight

/**
 * iOS Status Bar with 9:41 time, signal bars, wifi, battery indicator, and Dynamic Island pill
 */
@Composable
fun IOSStatusBar(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(top = 6.dp, bottom = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Time 9:41 on left
            Text(
                text = "9:41",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.align(Alignment.CenterStart)
            )

            // Dynamic Island Pill in Center
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Black,
                modifier = Modifier
                    .width(115.dp)
                    .height(28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Camera lens
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1C1C1E))
                    )
                    // Sensor
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0D0D10))
                    )
                }
            }

            // Icons on right: Signal bars, Wi-Fi, Battery
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Signal bars (4 bars)
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                    Box(modifier = Modifier.size(width = 3.dp, height = 4.dp).background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(0.5.dp)))
                    Box(modifier = Modifier.size(width = 3.dp, height = 6.dp).background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(0.5.dp)))
                    Box(modifier = Modifier.size(width = 3.dp, height = 8.dp).background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(0.5.dp)))
                    Box(modifier = Modifier.size(width = 3.dp, height = 10.dp).background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(0.5.dp)))
                }

                // Wi-Fi
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = "Wi-Fi",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp)
                )

                // Battery pill icon
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(width = 20.dp, height = 10.dp)
                            .background(Color.Transparent, RoundedCornerShape(3.dp))
                            .clip(RoundedCornerShape(3.dp))
                    ) {
                        Surface(
                            shape = RoundedCornerShape(2.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.85f)
                        ) {}
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 1.5.dp, height = 4.dp)
                            .background(MaterialTheme.colorScheme.onSurface, RoundedCornerShape(1.dp))
                    )
                }
            }
        }
    }
}

/**
 * iOS Home Indicator Bar at the bottom
 */
@Composable
fun IOSHomeIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(134.dp)
                .height(5.dp)
                .background(Color(0xFF8E8E93).copy(alpha = 0.5f), RoundedCornerShape(2.5.dp))
        )
    }
}
