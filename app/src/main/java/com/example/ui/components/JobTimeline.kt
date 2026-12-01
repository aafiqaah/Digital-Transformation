package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.JobEvent
import com.example.ui.theme.*

@Composable
fun JobTimeline(
    events: List<JobEvent>,
    modifier: Modifier = Modifier
) {
    if (events.isEmpty()) {
        IOSInsetGroup(modifier = modifier) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No history recorded yet.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = IOSTextSecondaryLight)
                )
            }
        }
        return
    }

    IOSInsetGroup(header = "Audit History (${events.size})", modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            events.forEachIndexed { index, event ->
                JobTimelineRow(
                    event = event,
                    isFirst = index == 0,
                    isLast = index == events.size - 1
                )
            }
        }
    }
}

/**
 * Reusable single audit event row for LazyColumn virtual items or embedded timeline
 */
@Composable
fun JobTimelineRow(
    event: JobEvent,
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Left Node column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = if (isFirst) IOSBlue else IOSGrey,
                        shape = CircleShape
                    )
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(44.dp)
                        .background(IOSGrey4)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Event Details
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (!isLast) 10.dp else 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IOSStatusBadge(status = event.status)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "by ${event.changedBy.label}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = IOSTextSecondaryLight,
                            fontSize = 12.sp
                        )
                    )
                }
                Text(
                    text = event.timestamp.takeLast(11),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = IOSTextSecondaryLight,
                        fontSize = 11.sp
                    )
                )
            }

            if (!event.reasonCode.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Reason: ${event.reasonCode}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = IOSRed,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                )
            }

            if (!event.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = event.note,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp,
                        lineHeight = 17.sp
                    )
                )
            }
        }
    }
}
