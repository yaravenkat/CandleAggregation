package com.yara.api;

import com.yara.model.Candle;
import com.yara.service.CandleStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
public class CandleHistoryController {

    private final CandleStore candleStore;

    public CandleHistoryController(CandleStore candleStore) {
        this.candleStore = candleStore;
    }

    private double round(double value) {
        // Ensures the final JSON output is clean (1 decimal place).
        return BigDecimal.valueOf(value)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getHistory(
            @RequestParam String symbol,
            @RequestParam String interval,
            @RequestParam long from,
            @RequestParam long to) {

        List<Candle> candles = candleStore.getHistory(symbol, interval, from, to);

        if (candles.isEmpty()) {
            return ResponseEntity.ok(Map.of("s", "no_data"));
        }

        Map<String, Object> responseBody = new LinkedHashMap<>();

        List<Long> t = new ArrayList<>();
        List<Double> o = new ArrayList<>();
        List<Double> h = new ArrayList<>();
        List<Double> l = new ArrayList<>();
        List<Double> c = new ArrayList<>();
        List<Long> v = new ArrayList<>();

        for (Candle candle : candles) {
            t.add(candle.time());

            // Apply guaranteed rounding before placing in JSON
            o.add(round(candle.open()));
            h.add(round(candle.high()));
            l.add(round(candle.low()));
            c.add(round(candle.close()));

            v.add(candle.volume());
        }

        responseBody.put("s", "ok");
        responseBody.put("t", t);
        responseBody.put("o", o);
        responseBody.put("h", h);
        responseBody.put("l", l);
        responseBody.put("c", c);
        responseBody.put("v", v);

        return ResponseEntity.ok(responseBody);
    }
}