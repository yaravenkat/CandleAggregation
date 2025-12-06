package com.yara.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Entity
@Table(name = "CANDLE_HISTORY")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
// Defines the composite primary key class
@IdClass(CandleEntity.CandleId.class)
public class CandleEntity {

    // --- Composite Primary Key Class (Requires @Data for hashCode/equals/getters) ---
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CandleId implements Serializable {
        private String symbolInterval;
        private long time;
    }

    // Symbol + Interval (e.g., "BTC-USD_1m")
    @Id
    private String symbolInterval;

    // Start time of the candle, in UNIX seconds
    @Id
    private long time;

    private double open;
    private double high;
    private double low;
    private double close;
    private long volume;
}