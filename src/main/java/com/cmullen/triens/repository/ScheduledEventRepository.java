package com.cmullen.triens.repository;

import com.cmullen.triens.model.InterestEvent;
import com.cmullen.triens.model.ScheduledEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScheduledEventRepository extends JpaRepository<ScheduledEvent, UUID> {

  List<ScheduledEvent> findByActiveTrueAndNextRunLessThanEqual(LocalDate date);

  @Query("SELECT e FROM InterestEvent e WHERE e.account.id = :accountId")
  Optional<InterestEvent> findInterestEventByAccountId(@Param("accountId") UUID accountId);
}
