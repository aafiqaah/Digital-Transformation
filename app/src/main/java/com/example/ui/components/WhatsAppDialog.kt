package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DepositStatus
import com.example.model.Order
import com.example.model.PaymentType
import com.example.ui.theme.*
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppDialog(
    order: Order,
    isDelayNotice: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var customDelayReason by remember { mutableStateOf(order.delayReason ?: "Supplier material delivery delay") }
    var customNewDueDate by remember { mutableStateOf(order.dueDate) }

    val cleanPhone = order.phone.replace("-", "").replace(" ", "").let {
        if (it.startsWith("0")) "60" + it.substring(1) else it
    }

    val balanceDue = when {
        order.paymentType == PaymentType.INSTITUTIONAL_PO -> 0.0
        order.depositStatus == DepositStatus.PAID_IN_FULL -> 0.0
        order.depositStatus == DepositStatus.FIFTY_PERCENT -> order.finalPrice * 0.5
        else -> order.finalPrice
    }

    val messageText = if (isDelayNotice) {
        "Salam ${order.customerName}, update from MOST Printing Enterprise regarding order *${order.orderId}* (${order.productType}): due to *${customDelayReason}*, the new estimated completion date is *${customNewDueDate}*. We apologize for the inconvenience and appreciate your patience!"
    } else {
        val paymentNote = if (balanceDue > 0) {
            "Outstanding balance upon pickup: *RM ${String.format(Locale.US, "%.2f", balanceDue)}*."
        } else {
            "Payment status: *Paid in Full*."
        }
        "Salam ${order.customerName}! Your order *${order.orderId}* (${order.productType}, Qty: ${order.quantity}) is *COMPLETED and ready for pickup* at MOST Printing Enterprise! $paymentNote Thank you for choosing MOST Printing!"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(36.dp)
                    .height(5.dp)
                    .background(IOSGrey3, RoundedCornerShape(2.5.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isDelayNotice) "WhatsApp Delay Notice" else "WhatsApp Ready Notice",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                IOSTextButton(text = "Done", onClick = onDismiss)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Inset Group for Inputs / Message
            IOSInsetGroup(header = "Recipient & Order Details") {
                IOSRow(
                    title = "Customer",
                    value = "${order.customerName} (${order.phone})",
                    showSeparator = true
                )
                IOSRow(
                    title = "Order ID",
                    value = order.orderId,
                    showSeparator = isDelayNotice
                )

                if (isDelayNotice) {
                    IOSInputRow(
                        label = "Delay Reason",
                        value = customDelayReason,
                        onValueChange = { customDelayReason = it },
                        showSeparator = true
                    )
                    IOSInputRow(
                        label = "New Due Date",
                        value = customNewDueDate,
                        onValueChange = { customNewDueDate = it },
                        showSeparator = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            IOSInsetGroup(header = "Message Preview") {
                Box(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = messageText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            IOSButton(
                text = "Open in WhatsApp",
                onClick = {
                    try {
                        val encoded = URLEncoder.encode(messageText, StandardCharsets.UTF_8.toString())
                        val waUri = Uri.parse("https://wa.me/$cleanPhone?text=$encoded")
                        val intent = Intent(Intent.ACTION_VIEW, waUri)
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("WhatsApp Message", messageText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied message to clipboard!", Toast.LENGTH_SHORT).show()
                    }
                    onDismiss()
                },
                modifier = Modifier.testTag("send_whatsapp_button")
            )

            Spacer(modifier = Modifier.height(8.dp))

            IOSTextButton(
                text = "Copy Message to Clipboard",
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("WhatsApp Message", messageText)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(context, "Message copied to clipboard", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
