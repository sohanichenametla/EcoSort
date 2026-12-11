package com.ecosort.repository;

import com.ecosort.model.WasteCategory;
import com.ecosort.model.WasteRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface WasteRecordRepository extends JpaRepository<WasteRecord, Long> {
    List<WasteRecord> findAllByOrderByCreatedAtDesc();
    List<WasteRecord> findAllByCreatedAtAfterOrderByCreatedAtAsc(Instant start);
    long countByCategory(WasteCategory category);
}
