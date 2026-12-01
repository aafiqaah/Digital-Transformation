package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Apple iOS System Colors (Human Interface Guidelines)
val IOSBlue = Color(0xFF007AFF)              // Primary tint (Light)
val IOSBlueDark = Color(0xFF0A84FF)          // Primary tint (Dark)
val IOSGreen = Color(0xFF34C759)             // Success
val IOSOrange = Color(0xFFFF9500)            // Warning
val IOSRed = Color(0xFFFF3B30)               // Destructive / Error
val IOSGrey = Color(0xFF8E8E93)              // Secondary / Inactive
val IOSGrey2 = Color(0xFFAEAEB2)
val IOSGrey3 = Color(0xFFC7C7CC)
val IOSGrey4 = Color(0xFFD1D1D6)
val IOSGrey5 = Color(0xFFE5E5EA)
val IOSGrey6 = Color(0xFFF2F2F7)             // Inset grouped table background

// Surfaces
val IOSBackgroundLight = Color(0xFFF2F2F7)   // Grouped background
val IOSCardLight = Color(0xFFFFFFFF)         // Table cell / card fill
val IOSSeparatorLight = Color(0x4DC6C6C8)    // 0.33px - 0.5dp separator
val IOSTextPrimaryLight = Color(0xFF000000)
val IOSTextSecondaryLight = Color(0x993C3C43) // 60% opacity secondary label
val IOSTertiaryLabelLight = Color(0x4D3C3C43)
val IOSBarBackgroundLight = Color(0xF5F9F9F9) // Frosted glass nav & tab bar

// Dark Mode
val IOSBackgroundDark = Color(0xFF000000)
val IOSGroupedDark = Color(0xFF1C1C1E)
val IOSCardDark = Color(0xFF2C2C2E)
val IOSSeparatorDark = Color(0x54545865)
val IOSTextPrimaryDark = Color(0xFFFFFFFF)
val IOSTextSecondaryDark = Color(0x99EBEBF5)

// Status colors using iOS tint palette
val IOSStatusReceived = IOSGrey
val IOSStatusFileChecked = Color(0xFF32ADE6) // Cyan
val IOSStatusQuoted = IOSBlue
val IOSStatusApproved = Color(0xFF5856D6)    // Purple / Indigo
val IOSStatusReleased = Color(0xFFAF52DE)    // Purple
val IOSStatusInProd = IOSOrange
val IOSStatusCompleted = IOSGreen
val IOSStatusHandedOver = Color(0xFF00C7BE)  // Mint / Teal
val IOSStatusOnHold = Color(0xFFFF9500)      // Amber
val IOSStatusRework = IOSRed
