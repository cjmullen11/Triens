package com.cmullen.triens.service;

import com.cmullen.triens.config.TriensProperties;
import com.cmullen.triens.dto.CreateLedgerEntryRequest;
import com.cmullen.triens.dto.CreateRecurringTransactionEventRequest;
import com.cmullen.triens.dto.CreateSecurityEntryRequest;
import com.cmullen.triens.dto.CreateTransactionEntryRequest;
import com.cmullen.triens.model.DailyBalance;
import com.cmullen.triens.model.FinancialAccount;
import com.cmullen.triens.model.InterestEvent;
import com.cmullen.triens.model.InterestPeriod;
import com.cmullen.triens.model.LedgerAccount;
import com.cmullen.triens.model.LedgerEntry;
import com.cmullen.triens.model.Recurrence;
import com.cmullen.triens.model.RecurringTransactionEvent;
import com.cmullen.triens.model.RevolvingCreditAccount;
import com.cmullen.triens.model.ScheduledEvent;
import com.cmullen.triens.model.Security;
import com.cmullen.triens.model.SecurityEntry;
import com.cmullen.triens.model.TransactionEntry;
import com.cmullen.triens.model.TransactionStatus;
import com.cmullen.triens.model.TransactionType;
import com.cmullen.triens.repository.LedgerAccountRepository;
import com.cmullen.triens.repository.ScheduledEventRepository;
import com.cmullen.triens.repository.SecurityRepository;
import com.cmullen.triens.repository.TransactionEntryRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.Hibernate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduledEventService {

  private final TriensProperties config;
  private final ScheduledEventRepository scheduledEventRepository;
  private final TransactionService transactionService;
  private final BalanceService balanceService;
  private final LedgerAccountRepository ledgerAccountRepository;
  private final SecurityRepository securityRepository;
  private final TransactionEntryRepository transactionEntryRepository;

  // Constructor injection
  public ScheduledEventService(
      ScheduledEventRepository scheduledEventRepository,
      TransactionService transactionService,
      BalanceService balanceService,
      LedgerAccountRepository ledgerAccountRepository,
      SecurityRepository securityRepository,
      TransactionEntryRepository transactionEntryRepository,
      TriensProperties config) {
    this.scheduledEventRepository = scheduledEventRepository;
    this.transactionService = transactionService;
    this.balanceService = balanceService;
    this.ledgerAccountRepository = ledgerAccountRepository;
    this.securityRepository = securityRepository;
    this.transactionEntryRepository = transactionEntryRepository;
    this.config = config;
  }

  // Event creation
  @Transactional
  public RecurringTransactionEvent createRecurringTransactionEvent(
      CreateRecurringTransactionEventRequest dto) {
    if (dto.leadDays() < 0 || dto.leadDays() > config.scheduling().maxLeadDays()) {
      throw new IllegalArgumentException("Invalid lead days");
    }

    return scheduledEventRepository.save(
        new RecurringTransactionEvent(
            dto.description(),
            dto.type(),
            dto.entries(),
            dto.nextRun(),
            dto.recurrence(),
            dto.name(),
            dto.leadDays()));
  }

  @Transactional
  public InterestEvent createInterestEvent(
      Recurrence recurrence, LocalDate nextRun, FinancialAccount account) {
    return scheduledEventRepository.save(new InterestEvent(recurrence, nextRun, account, 0));
  }

  // Event management
  @Transactional
  public void cancelScheduledEvent(UUID eventId) {
    ScheduledEvent event = scheduledEventRepository.findById(eventId).orElseThrow();
    event.cancel();
  }

  @Transactional
  public void updateScheduledEvent() {}

  // Scheduled execution
  // max leadDays = 7
  @Scheduled(cron = "${triens.scheduling.cron}", zone = "${triens.time-zone}")
  @Transactional
  public void processDueEvents() {
    LocalDate today = LocalDate.now(config.timeZone());
    List<ScheduledEvent> dueEvents =
        scheduledEventRepository.findByActiveTrueAndNextRunLessThanEqual(
            today.plusDays(config.scheduling().maxLeadDays()));

    for (ScheduledEvent event : dueEvents) {
      if (!event.getNextRun().minusDays(event.getLeadDays()).isAfter(today)) {
        executeEvent(event);
      }
    }
  }

  // Event dispatch
  private void executeEvent(ScheduledEvent event) {
    if (event instanceof RecurringTransactionEvent) {
      executeRecurringTransactionEvent((RecurringTransactionEvent) event);
    } else if (event instanceof InterestEvent) {
      executeInterestEvent((InterestEvent) event);
    } else {
      throw new IllegalArgumentException("Unsupported event type");
    }
    updateNextRun(event);
  }

  private List<TransactionEntry> resolveTransactionEntries(
      List<CreateTransactionEntryRequest> entries) {
    List<TransactionEntry> transactionEntires = new ArrayList<>();
    for (CreateTransactionEntryRequest req : entries) {

      if (req instanceof CreateSecurityEntryRequest) {
        CreateSecurityEntryRequest securityEntryRequest = (CreateSecurityEntryRequest) req;
        LedgerAccount account =
            ledgerAccountRepository.findById(securityEntryRequest.accountId()).orElseThrow();
        Security security =
            securityRepository.findById(securityEntryRequest.securityId()).orElseThrow();
        SecurityEntry securityEntry =
            new SecurityEntry(
                account,
                security,
                securityEntryRequest.quantity(),
                securityEntryRequest.executionPrice());
        transactionEntires.add(securityEntry);
      } else if (req instanceof CreateLedgerEntryRequest) {
        CreateLedgerEntryRequest ledgerEntryRequest = (CreateLedgerEntryRequest) req;
        LedgerAccount account =
            ledgerAccountRepository.findById(ledgerEntryRequest.accountId()).orElseThrow();
        LedgerEntry ledgerEntry =
            new LedgerEntry(account, ledgerEntryRequest.amount(), ledgerEntryRequest.type());
        transactionEntires.add(ledgerEntry);
      }
    }

    return transactionEntires;
  }

  // Event-specific execution
  private void executeRecurringTransactionEvent(RecurringTransactionEvent event) {
    List<CreateTransactionEntryRequest> entires = event.getEntryRequests();
    List<TransactionEntry> transactionEntries = resolveTransactionEntries(entires);

    transactionService.proposeTransaction(
        event.getDescription(), event.getType(), event.getNextRun(), transactionEntries, event);
  }

  private void executeInterestEvent(InterestEvent event) {
    FinancialAccount account = (FinancialAccount) Hibernate.unproxy(event.getAccount());
    if (account instanceof RevolvingCreditAccount) {
      RevolvingCreditAccount revolvingCreditAccount = (RevolvingCreditAccount) account;
      InterestPeriod period = account.getInterestPeriod(event.getNextRun());

      InterestPeriod lastPeriod = account.getInterestPeriod(period.start().minusDays(1));
      DailyBalance statementBalance =
          balanceService.getBalance(revolvingCreditAccount.getUUID(), lastPeriod.end());

      List<TransactionEntry> entries =
          transactionEntryRepository
              .findByAccount_IdAndTransaction_StatusAndTransaction_EffectiveDateBetween(
                  revolvingCreditAccount.getUUID(),
                  TransactionStatus.INITIATED,
                  lastPeriod.end().plusDays(1),
                  revolvingCreditAccount.getPaymentDueDate(lastPeriod.end()));

      if (revolvingCreditAccount.isGracePeriodEligible(statementBalance, entries)) {
        return;
      }
    }

    InterestPeriod period = account.getInterestPeriod(event.getNextRun());
    List<DailyBalance> dailyBalances =
        balanceService.getBalances(account.getUUID(), period.start(), period.end());
    BigDecimal interestAmount =
        account.calculateInterest(dailyBalances).setScale(2, RoundingMode.HALF_EVEN);

    if (interestAmount.signum() == 0) {
      return;
    }
    List<TransactionEntry> interestEntries = new ArrayList<>() {};
    interestEntries.add(new LedgerEntry(account, interestAmount, account.getInterestEntryType()));

    transactionService.proposeTransaction(
        event.getDescription(),
        TransactionType.INTEREST_CHARGE,
        event.getNextRun(),
        interestEntries,
        event);
  }

  // Scheduling utilities
  private void updateNextRun(ScheduledEvent event) {
    if (event.getRecurrence() == Recurrence.ONCE) {
      deactivateScheduledEvent(event);
      return;
    }

    LocalDate nextRun = event.getNextRun();

    nextRun =
        switch (event.getRecurrence()) {
          case DAILY -> nextRun.plusDays(1);
          case WEEKLY -> nextRun.plusWeeks(1);
          case BIWEEKLY -> nextRun.plusWeeks(2);
          case MONTHLY -> nextRun.plusMonths(1);
          case QUARTERLY -> nextRun.plusMonths(3);
          case ANNUALLY -> nextRun.plusYears(1);
          case LAST_OF_MONTH -> getMonthEnd(nextRun.plusMonths(1));
          case SECOND_LAST_OF_MONTH -> getMonthEnd(nextRun.plusMonths(1)).minusDays(1);
          case THIRD_LAST_OF_MONTH -> getMonthEnd(nextRun.plusMonths(1)).minusDays(2);
          default ->
              throw new IllegalArgumentException("Unexpected value: " + event.getRecurrence());
        };

    event.setNextRun(nextRun);
  }

  @Transactional
  public void deactivateScheduledEvent(UUID id) {
    scheduledEventRepository.findById(id).orElseThrow().deactivate();
  }

  private void deactivateScheduledEvent(ScheduledEvent event) {
    event.deactivate();
  }

  private LocalDate getMonthEnd(LocalDate date) {
    return date.withDayOfMonth(date.lengthOfMonth());
  }

  public void reactivateInterestEvent(FinancialAccount account) {
    LocalDate today = LocalDate.now(config.timeZone());
    InterestEvent event =
        scheduledEventRepository.findInterestEventByAccountId(account.getUUID()).orElseThrow();

    event.activate();

    while (event.getNextRun().isBefore(today)) {
      updateNextRun(event);
    }
  }

  public void updateInterestEventRecurrence(
      FinancialAccount account,
      Optional<String> name,
      Optional<String> description,
      Optional<Recurrence> recurrence) {
    InterestEvent event =
        scheduledEventRepository.findInterestEventByAccountId(account.getUUID()).orElseThrow();

    if (name.isPresent()) {
      event.setName(name.get());
    }
    if (description.isPresent()) {
      event.setDescription(description.get());
    }
    if (recurrence.isPresent()) {
      event.setRecurrence(recurrence.get());
    }
  }

  public void deactivateInterestEvent(FinancialAccount account) {
    InterestEvent event =
        scheduledEventRepository.findInterestEventByAccountId(account.getUUID()).orElseThrow();

    event.deactivate();
  }
}