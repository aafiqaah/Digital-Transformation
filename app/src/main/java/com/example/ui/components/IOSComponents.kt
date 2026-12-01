package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DepositStatus
import com.example.model.OrderStatus
import com.example.model.PaymentType
import com.example.ui.theme.*

/**
 * iOS Inset Grouped Section Card
 */
@Composable
fun IOSInsetGroup(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (header != null) {
            Text(
                text = header.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = IOSTextSecondaryLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.5.sp
                ),
                modifier = Modifier.padding(start = 16.dp, bottom = 6.dp, end = 16.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }

        if (footer != null) {
            Text(
                text = footer,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = IOSTextSecondaryLight,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                modifier = Modifier.padding(start = 16.dp, top = 6.dp, end = 16.dp)
            )
        }
    }
}

/**
 * iOS Standard List Row (Minimum 44dp height with optional chevron and inset separator)
 */
@Composable
fun IOSRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = IOSBlue,
    showChevron: Boolean = false,
    showSeparator: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed && onClick != null) 0.98f else 1f, label = "scale")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = iconTint,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp
                    )
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = IOSTextSecondaryLight,
                            fontSize = 13.sp
                        )
                    )
                }
            }

            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = IOSTextSecondaryLight,
                        fontSize = 15.sp
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (showChevron) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = IOSGrey,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        if (showSeparator) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline,
                thickness = 0.5.dp,
                modifier = Modifier.padding(start = if (icon != null) 56.dp else 16.dp)
            )
        }
    }
}

/**
 * iOS Form Input Row (Label on left, text field on right)
 */
@Composable
fun IOSInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    showSeparator: Boolean = true,
    readOnly: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.width(120.dp)
            )

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                readOnly = readOnly,
                textStyle = TextStyle(
                    color = if (readOnly) IOSTextSecondaryLight else MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp
                ),
                cursorBrush = SolidColor(IOSBlue),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                decorationBox = { innerTextField ->
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = TextStyle(color = IOSGrey2, fontSize = 16.sp)
                        )
                    }
                    innerTextField()
                }
            )
        }

        if (showSeparator) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline,
                thickness = 0.5.dp,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}

/**
 * iOS Primary Full-Width Button (12px rounded, scale on press, no ripple)
 */
@Composable
fun IOSButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed && enabled) 0.97f else 1f, label = "button_press")

    val bgColor = if (isDestructive) IOSRed else IOSBlue
    val containerColor = if (enabled) bgColor else IOSGrey3

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                fontSize = 17.sp
            )
        )
    }
}

/**
 * iOS Plain Text Button
 */
@Composable
fun IOSTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = IOSBlue,
    fontSize: Int = 16,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed && enabled) 0.96f else 1f, label = "text_press")

    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge.copy(
            color = if (enabled) color else IOSGrey,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize.sp
        ),
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(4.dp)
    )
}

/**
 * iOS Segmented Control
 */
@Composable
fun <T> IOSSegmentedControl(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0x1F767680), // 12% grey
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .padding(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = item == selectedItem
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) Color.White else Color.Transparent)
                        .clickable { onItemSelected(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(item),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) Color.Black else IOSTextSecondaryLight,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * iOS Switch Toggle (Green when checked)
 */
@Composable
fun IOSSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = IOSGreen,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = IOSGrey4,
            uncheckedBorderColor = Color.Transparent
        ),
        modifier = modifier
    )
}

/**
 * iOS Search Bar
 */
@Composable
fun IOSSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = Color(0x1F767680),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = IOSGrey,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp
                    ),
                    cursorBrush = SolidColor(IOSBlue),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = TextStyle(color = IOSGrey, fontSize = 15.sp)
                            )
                        }
                        innerTextField()
                    }
                )
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = "Clear",
                        tint = IOSGrey,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onQueryChange("") }
                    )
                }
            }
        }

        if (query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            IOSTextButton(
                text = "Cancel",
                onClick = onCancel,
                color = IOSBlue
            )
        }
    }
}

/**
 * iOS Status Capsule Badge
 */
@Composable
fun IOSStatusBadge(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    val (color, label) = when (status) {
        OrderStatus.RECEIVED -> Pair(IOSStatusReceived, "Received")
        OrderStatus.FILE_CHECKED -> Pair(IOSStatusFileChecked, "File Checked")
        OrderStatus.QUOTED -> Pair(IOSStatusQuoted, "Quoted")
        OrderStatus.APPROVED -> Pair(IOSStatusApproved, "Approved")
        OrderStatus.RELEASED -> Pair(IOSStatusReleased, "Released")
        OrderStatus.IN_PRODUCTION -> Pair(IOSStatusInProd, "In Production")
        OrderStatus.COMPLETED -> Pair(IOSStatusCompleted, "Completed")
        OrderStatus.HANDED_OVER -> Pair(IOSStatusHandedOver, "Handed Over")
        OrderStatus.ON_HOLD -> Pair(IOSStatusOnHold, "On Hold")
        OrderStatus.REWORK -> Pair(IOSStatusRework, "Rework")
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = color,
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun IOSUrgentBadge(modifier: Modifier = Modifier) {
    Surface(
        color = IOSRed.copy(alpha = 0.15f),
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = "URGENT",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = IOSRed,
                fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun IOSOverdueBadge(modifier: Modifier = Modifier) {
    Surface(
        color = IOSRed,
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = "OVERDUE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun IOSPaymentBadge(
    depositStatus: DepositStatus,
    paymentType: PaymentType,
    modifier: Modifier = Modifier
) {
    val (color, label) = when {
        paymentType == PaymentType.INSTITUTIONAL_PO -> Pair(IOSBlue, "Institutional PO")
        depositStatus == DepositStatus.PAID_IN_FULL -> Pair(IOSGreen, "Paid in Full")
        depositStatus == DepositStatus.FIFTY_PERCENT -> Pair(IOSOrange, "50% Paid")
        else -> Pair(IOSRed, "Unpaid")
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = color,
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
