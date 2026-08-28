package com.swordfish.lemuroid.app.shared.cheevos

data class CignuroidCheevosEvent(
    val type: Int,
    val title: String,
    val description: String,
    val badgeUrl: String,
    val points: Int
)
