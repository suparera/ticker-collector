package com.binancetrading.ticker.controller

import com.binancetrading.ticker.model.TickerData
import com.binancetrading.ticker.repository.TickerRepository
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/tickers")
class TickerController(private val tickerRepository: TickerRepository) {

    private val log = LoggerFactory.getLogger(TickerController::class.java)

    @GetMapping("/{symbol}")
    fun getTickersBySymbol(
        @PathVariable symbol: String,
        @RequestParam(defaultValue = "100") limit: Int
    ): ResponseEntity<List<TickerData>> {
        val clampedLimit = limit.coerceIn(1, 1000)
        log.debug("Fetching tickers: symbol={}, limit={}", symbol, clampedLimit)
        val tickers = tickerRepository.findBySymbol(symbol.uppercase(), clampedLimit)
        return ResponseEntity.ok(tickers)
    }
}
