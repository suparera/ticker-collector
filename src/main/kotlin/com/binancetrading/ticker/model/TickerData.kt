package com.binancetrading.ticker.model

data class TickerData(
    val symbol: String,
    val price: Double,
    val volume: Double,
    val eventTime: Long   // epoch ms from Binance
)
