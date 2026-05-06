package com.binancetrading.ticker

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.TestPropertySource

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(
    properties = [
        "clickhouse.url=jdbc:clickhouse://localhost:8123/binance",
        "clickhouse.username=default",
        "clickhouse.password=",
        "binance.symbols=btcusdt",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
    ]
)
class TickerCollectorApplicationTests {

    @Test
    fun contextLoads() {
        // Verifies the Spring application context starts successfully
    }
}
