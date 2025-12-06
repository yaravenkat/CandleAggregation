package com.yara.model;

public record BidAskEvent(String symbol, double bid, double ask, long timestamp) {}

