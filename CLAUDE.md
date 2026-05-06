# ticker-collector

Binance WebSocket -> ClickHouse ingestion microservice.

## Key files
- BinanceWebSocketService.kt - WebSocket connection + ingestion loop
- TickerRepository.kt - ClickHouse write/read
- application.yml - symbols list + ClickHouse connection

## Local dev
```bash
docker-compose -f ../infra/docker-compose.yml up -d
./gradlew bootRun
```

## CI/CD
GitHub Actions -> build + test -> Docker image -> GHCR
