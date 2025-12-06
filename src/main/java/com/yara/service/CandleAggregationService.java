package com.yara.service;

import com.yara.model.CandleEntity;
import com.yara.model.BidAskEvent;
import com.yara.model.Candle;
import com.yara.repository.CandleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class CandleAggregationService implements CandleStore {

    private final CandleRepository candleRepository;

    // Stores in-progress candles per "SYMBOL_INTERVAL"
    private final ConcurrentMap<String, Candle> inProgressCandles = new ConcurrentHashMap<>();

    // Supported intervals in seconds
    private static final Map<String, Long> INTERVAL_DURATIONS = Map.of(
            "1s", 1L,
            "5s", 5L,
            "1m", 60L,
            "15m", 900L,
            "1h", 3600L
    );

    public CandleAggregationService(CandleRepository candleRepository) {
        this.candleRepository = candleRepository;
    }

    /**
     * Ingest a BidAsk event, update candle, and save completed candles to DB.
     */
    public void ingestEvent(BidAskEvent event, String interval) {
        if (!INTERVAL_DURATIONS.containsKey(interval)) return;

        long intervalDurationSeconds = INTERVAL_DURATIONS.get(interval);

        // CRITICAL: Convert event time (MS) to seconds (S) for alignment calculation
        long eventTimeSec = event.timestamp() / 1000;

        // Calculate the candle's starting timestamp (e.g., 1620000000)
        long candleStartTime = (eventTimeSec / intervalDurationSeconds) * intervalDurationSeconds;

        double midPrice = (event.bid() + event.ask()) / 2.0;
        String key = event.symbol() + "_" + interval;

        // Use key.intern() for efficient synchronization on the specific symbol/interval string
        synchronized (key.intern()) {
            Candle currentCandle = inProgressCandles.get(key);

            if (currentCandle == null || currentCandle.time() != candleStartTime) {
                // 1. New time interval started (or first event)

                if (currentCandle != null) {
                    // Save the completed candle from the previous interval
                    saveCompletedCandle(key, currentCandle);
                }

                // Create the new candle
                Candle newCandle = new Candle(
                        candleStartTime,
                        midPrice, midPrice, midPrice, midPrice, // O=H=L=C=midPrice for the first tick
                        1 // volume starts at 1
                );
                inProgressCandles.put(key, newCandle);

            } else {
                // 2. Continue aggregation for the current interval
                Candle updatedCandle = new Candle(
                        currentCandle.time(),
                        currentCandle.open(),
                        Math.max(currentCandle.high(), midPrice), // Update High
                        Math.min(currentCandle.low(), midPrice),  // Update Low
                        midPrice, // Update Close
                        currentCandle.volume() + 1
                );
                inProgressCandles.put(key, updatedCandle);
            }
        }
    }

    /**
     * Persists a completed candle to the database.
     */
    private void saveCompletedCandle(String symbolInterval, Candle candle) {
        // Build the JPA Entity from the Candle Record
        CandleEntity entity = CandleEntity.builder()
                .symbolInterval(symbolInterval)
                .time(candle.time())
                .open(candle.open())
                .high(candle.high())
                .low(candle.low())
                .close(candle.close())
                .volume(candle.volume())
                .build();
        candleRepository.save(entity);
    }

    /**
     * Implementation of the CandleStore interface to fetch history.
     */
    @Override
    public List<Candle> getHistory(String symbol, String interval, long from, long to) {
        String symbolInterval = symbol + "_" + interval;

        List<CandleEntity> entities = candleRepository.findAllBySymbolIntervalAndTimeBetweenOrderByTimeAsc(
                symbolInterval,
                from,
                to
        );

        // Convert List<CandleEntity> to List<Candle> (Model)
        return entities.stream()
                .map(e -> new Candle(
                        e.getTime(),
                        e.getOpen(),
                        e.getHigh(),
                        e.getLow(),
                        e.getClose(),
                        e.getVolume()
                ))
                .toList();
    }
}