package com.binancetrading.ticker

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class TickerCollectorApplication

fun main(args: Array<String>) {
    runApplication<TickerCollectorApplication>(*args)
}
