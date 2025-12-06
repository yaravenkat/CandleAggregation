package com.yara.service;

import com.yara.model.Candle;
import java.util.List;

public interface CandleStore {
    List<Candle> getHistory(String symbol, String interval, long from, long to);
}