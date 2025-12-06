package com.yara.repository;

import com.yara.model.CandleEntity;
import com.yara.model.CandleEntity.CandleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandleRepository extends JpaRepository<CandleEntity, CandleId> {

    /**
     * Fetches all candles for a specific symbol/interval between 'from' and 'to' timestamps.
     * Spring Data JPA creates this query automatically based on the method name.
     */
    List<CandleEntity> findAllBySymbolIntervalAndTimeBetweenOrderByTimeAsc(
            String symbolInterval,
            long from,
            long to
    );
}