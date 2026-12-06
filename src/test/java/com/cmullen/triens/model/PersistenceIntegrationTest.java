package com.cmullen.triens.model;

import static org.junit.jupiter.api.Assertions.*;

import com.cmullen.triens.repository.LedgerAccountRepository;
import com.cmullen.triens.repository.SecurityRepository;
import com.cmullen.triens.repository.TransactionRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("dev")
class PersistenceIntegrationTest {

  @Autowired private LedgerAccountRepository accounts;

  @Autowired private TransactionRepository transactions;

  @Autowired private SecurityRepository securities;

  @Autowired private EntityManager em;

  @Test
  void testBankAccount() {
    BankAccount account = createBankAccount("Checking");

    UUID id = (UUID) ReflectionTestUtils.getField(account, "id");

    em.clear();

    LedgerAccount loaded = accounts.findById(id).orElseThrow();

    assertInstanceOf(BankAccount.class, loaded);
    assertEquals("Checking", ReflectionTestUtils.getField(loaded, "name"));
    assertNotNull(ReflectionTestUtils.getField(loaded, "interestPolicy"));
  }

  @Test
  void testSecurity() {
    Security security = new Security();

    ReflectionTestUtils.setField(security, "ticker", "AAPL");
    ReflectionTestUtils.setField(security, "name", "Apple Inc.");
    ReflectionTestUtils.setField(security, "active", true);

    securities.saveAndFlush(security);

    UUID id = (UUID) ReflectionTestUtils.getField(security, "id");

    em.clear();

    Security loaded = securities.findById(id).orElseThrow();

    assertEquals("AAPL", ReflectionTestUtils.getField(loaded, "ticker"));
    assertEquals("Apple Inc.", ReflectionTestUtils.getField(loaded, "name"));
  }

  @Test
  void testTransactionEntries() {
    BankAccount checking = createBankAccount("Checking");
    BankAccount savings = createBankAccount("Savings");

    LedgerEntry debit =
        new LedgerEntry(checking, new BigDecimal("-100.00"), LedgerEntryType.GENERAL);

    LedgerEntry credit =
        new LedgerEntry(savings, new BigDecimal("100.00"), LedgerEntryType.GENERAL);

    Transaction transaction =
        new Transaction(
            "Account transfer",
            TransactionType.ACCOUNT_TRANSFER,
            TransactionStatus.INITIATED,
            LocalDate.now(),
            List.of(debit, credit),
            null);

    transactions.saveAndFlush(transaction);
    UUID id = (UUID) ReflectionTestUtils.getField(transaction, "id");

    em.clear();

    Transaction loaded = transactions.findById(id).orElseThrow();

    List<?> entries = (List<?>) ReflectionTestUtils.getField(loaded, "entries");

    assertEquals(2, entries.size());
  }

  private BankAccount createBankAccount(String name) {
    InterestPolicy policy = new InterestPolicy(InterestType.NONE, BigDecimal.ZERO);
    ReflectionTestUtils.setField(policy, "annualRate", BigDecimal.ZERO);

    BankAccount account = new BankAccount();

    ReflectionTestUtils.setField(account, "name", name);
    ReflectionTestUtils.setField(account, "currency", Currency.getInstance("USD"));
    ReflectionTestUtils.setField(account, "interestPolicy", policy);

    return (BankAccount) accounts.saveAndFlush(account);
  }
}
