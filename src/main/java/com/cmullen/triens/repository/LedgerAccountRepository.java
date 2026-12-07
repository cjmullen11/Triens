package com.cmullen.triens.repository;

import com.cmullen.triens.model.FinancialAccount;
import com.cmullen.triens.model.LedgerAccount;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, UUID> {
  @Query("SELECT a FROM FinancialAccount a")
  List<FinancialAccount> findAllFinancialAccounts();

  @Query("SELECT a FROM FinancialAccount a WHERE a.active = true")
  List<FinancialAccount> findAllActiveFinancialAccounts();
}