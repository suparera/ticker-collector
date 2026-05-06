package com.binancetrading.ticker.repository

import com.binancetrading.ticker.model.TickerData
import org.slf4j.LoggerFactory
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.Instant

@Repository
class TickerRepository(private val jdbcTemplate: NamedParameterJdbcTemplate) {

    private val log = LoggerFactory.getLogger(TickerRepository::class.java)

    companion object {
        private const val INSERT_SQL = """
            INSERT INTO tickers (symbol, price, volume, event_time)
            VALUES (:symbol, :price, :volume, :eventTime)
        """

        private const val SELECT_BY_SYMBOL_SQL = """
            SELECT symbol, price, volume, toInt64(event_time) AS event_time_ms
            FROM tickers
            WHERE symbol = :symbol
            ORDER BY event_time DESC
            LIMIT :limit
        """
    }

    fun insertTicker(ticker: TickerData) {
        val params = MapSqlParameterSource()
            .addValue("symbol", ticker.symbol)
            .addValue("price", ticker.price)
            .addValue("volume", ticker.volume)
            .addValue("eventTime", Instant.ofEpochMilli(ticker.eventTime))

        jdbcTemplate.update(INSERT_SQL, params)
        log.debug("Inserted ticker: symbol={}, price={}", ticker.symbol, ticker.price)
    }

    fun findBySymbol(symbol: String, limit: Int): List<TickerData> {
        val params = MapSqlParameterSource()
            .addValue("symbol", symbol.uppercase())
            .addValue("limit", limit)

        return jdbcTemplate.query(SELECT_BY_SYMBOL_SQL, params, ::mapRow)
    }

    private fun mapRow(rs: ResultSet, @Suppress("UNUSED_PARAMETER") rowNum: Int): TickerData =
        TickerData(
            symbol = rs.getString("symbol"),
            price = rs.getDouble("price"),
            volume = rs.getDouble("volume"),
            eventTime = rs.getLong("event_time_ms")
        )
}
