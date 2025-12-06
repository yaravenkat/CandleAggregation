package com.yara.model;

public record Candle(
        long time, // The start time of the candle interval (in UNIX seconds)
        double open,
        double high,
        double low,
        double close,
        long volume // Synthetic: Number of ticks
) {}

