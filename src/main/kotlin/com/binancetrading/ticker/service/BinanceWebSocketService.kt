package com.binancetrading.ticker.service

import com.binancetrading.ticker.model.TickerData
import com.binancetrading.ticker.repository.TickerRepository
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.socket.WebSocketMessage
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient
import reactor.core.publisher.Mono
import reactor.util.retry.Retry
import java.net.URI
import java.time.Duration

@Service
class BinanceWebSocketService(
    private val tickerRepository: TickerRepository,
    private val objectMapper: ObjectMapper
) {

    private val log = LoggerFactory.getLogger(BinanceWebSocketService::class.java)
    private val wsClient = ReactorNettyWebSocketClient()

    @Value("\${binance.symbols}")
    private lateinit var symbols: List<String>

    @Value("\${binance.websocket.base-url:wss://stream.binance.com:9443/ws}")
    private lateinit var baseUrl: String

    @PostConstruct
    fun startSubscriptions() {
        symbols.forEach { symbol ->
            subscribeToSymbol(symbol.lowercase())
        }
    }

    private fun subscribeToSymbol(symbol: String) {
        val uri = URI.create("$baseUrl/${symbol}@ticker")
        log.info("Connecting to Binance WebSocket stream: {}", uri)

        wsClient.execute(uri) { session ->
            session.receive()
                .map(WebSocketMessage::getPayloadAsText)
                .flatMap { payload -> processMessage(symbol, payload) }
                .then()
        }
        .retryWhen(
            Retry.backoff(Long.MAX_VALUE, Duration.ofSeconds(1))
                .maxBackoff(Duration.ofSeconds(30))
                .doBeforeRetry { signal ->
                    log.warn(
                        "WebSocket disconnected for symbol={}, retrying (attempt {}): {}",
                        symbol,
                        signal.totalRetries() + 1,
                        signal.failure().message
                    )
                }
        )
        .doOnError { e -> log.error("Fatal WebSocket error for symbol={}: {}", symbol, e.message) }
        .subscribe()
    }

    private fun processMessage(symbol: String, payload: String): Mono<Void> {
        return try {
            val event = objectMapper.readValue(payload, BinanceTickerEvent::class.java)
            val ticker = TickerData(
                symbol = event.symbol,
                price = event.lastPrice.toDoubleOrNull() ?: 0.0,
                volume = event.totalTradedBaseAssetVolume.toDoubleOrNull() ?: 0.0,
                eventTime = event.eventTime
            )
            tickerRepository.insertTicker(ticker)
            log.debug("Processed ticker: symbol={}, price={}", ticker.symbol, ticker.price)
            Mono.empty()
        } catch (e: Exception) {
            log.warn("Failed to process message for symbol={}: {}", symbol, e.message)
            Mono.empty()
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    data class BinanceTickerEvent(
        @JsonProperty("e") val eventType: String = "",
        @JsonProperty("E") val eventTime: Long = 0L,
        @JsonProperty("s") val symbol: String = "",
        @JsonProperty("c") val lastPrice: String = "0",
        @JsonProperty("v") val totalTradedBaseAssetVolume: String = "0"
    )
}
