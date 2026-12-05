package com.cmullen.triens.repository;

import com.cmullen.triens.model.TransactionEntry;
import com.cmullen.triens.model.TransactionStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionEntryRepository extends JpaRepository<TransactionEntry, UUID> {

  List<TransactionEntry>
      findByAccount_IdAndTransaction_StatusAndTransaction_EffectiveDateLessThanEqual(
          UUID account, TransactionStatus status, LocalDate date);

  List<TransactionEntry>
      findByAccount_IdAndTransaction_StatusAndTransaction_EffectiveDateLessThanEqualOrderByTransaction_EffectiveDateAsc(
          UUID account, TransactionStatus status, LocalDate date);

  List<TransactionEntry> findByAccount_IdAndTransaction_StatusAndTransaction_EffectiveDateBetween(
      UUID account, TransactionStatus status, LocalDate start, LocalDate end);
}