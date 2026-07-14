package com.scheduling.scheduleWork.service;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PendingRecordRepository extends JpaRepository<PendingRecord, Long> {
    long countByStatus(String status);
    List<PendingRecord> findByStatus(String status);
}
