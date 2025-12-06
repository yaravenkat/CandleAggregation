**Overview**

You are building a backend Java service that listens to a continuous stream of bid/ask
market data, aggregates this data into candlestick (OHLC) chart format, and exposes a
history API to provide this data to frontend charting libraries such as Trading View
Lightweight Charts or custom dashboards. The service should support multiple symbols
and timeframes and be capable of storing and serving historical candle data efficiently.

**Technology Stack**
Java: JDK 21

Framework: Spring Boot 3.x

Build Tool: Maven

Data Structures: H2 database

That's a great start! Mentioning Spring Boot (3.x) and Java 21 immediately tells users the technology stack and demonstrates that the solution uses modern, currently supported versions.


 1. **Technology Stack**
Java: JDK 21

Framework: Spring Boot 3.x

Build Tool: Maven

Data Structures: In-memory H2 database

Testing: JUnit 5 (assuming you will add unit tests)

2. **Project Structure & Core Components**
Briefly describe the role of the main classes:

MarketDataSimulator (Ingestion/Source): Contains the scheduled task (@Scheduled) to generate simulated, high-frequency BidAskEvent ticks. Also enforces data integrity by using BigDecimal to ensure clean, 1-decimal-place price precision.

CandleAggregationService (Core Logic/Store): The thread-safe core responsible for mapping incoming events to the correct time-aligned candle bucket (Symbol + Interval) and updating the OHLCV metrics atomically.

CandleHistoryController (API): Exposes the /history REST endpoint to query aggregated data. Responsible for formatting the stored candle data into the required parallel-array JSON structure.

endpoint (e.g., **GET /history?symbol=BTC-USD&interval=1m&from=1620000000&to=1620000100**).

**Features**

Extensibility: The decoupled architecture allows for easy swapping of the data source (e.g., replacing MarketDataSimulator with a Kafka consumer).

Precision Guarantee: We implemented java.math.BigDecimal rounding in the simulator and controller to guarantee 1-decimal-place precision, fixing floating-point errors, which is critical for financial data integrity.