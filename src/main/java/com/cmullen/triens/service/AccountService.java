package com.cmullen.triens.service;

import com.cmullen.triens.config.TriensProperties;
import com.cmullen.triens.dto.CreateBankAccountRequest;
import com.cmullen.triens.dto.CreateInterestPolicyRequest;
import com.cmullen.triens.dto.CreateInvestmentAccountRequest;
import com.cmullen.triens.dto.CreateLoanAccountRequest;
import com.cmullen.triens.dto.CreateRevolvingCreditAccountRequest;
import com.cmullen.triens.model.BankAccount;
import com.cmullen.triens.model.FinancialAccount;
import com.cmullen.triens.model.InterestPolicy;
import com.cmullen.triens.model.InvestmentAccount;
import com.cmullen.triens.model.LedgerAccount;
import com.cmullen.triens.model.LoanAccount;
import com.cmullen.triens.model.Recurrence;
import com.cmullen.triens.model.RevolvingCreditAccount;
import com.cmullen.triens.repository.LedgerAccountRepository;
import com.cmullen.triens.repository.ScheduledEventRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccountService {
  LedgerAccountRepository ledgerAccountRepository;
  TriensProperties config;
  ScheduledEventService scheduledEventService;
  ScheduledEventRepository scheduledEventRepository;

  public AccountService(
      LedgerAccountRepository ledgerAccountRepository,
      TriensProperties config,
      ScheduledEventService scheduledEventService,
      ScheduledEventRepository scheduledEventRepository) {
    this.ledgerAccountRepository = ledgerAccountRepository;
    this.config = config;
    this.scheduledEventService = scheduledEventService;
    this.scheduledEventRepository = scheduledEventRepository;
  }

  private InterestPolicy resolveInterestPolicy(
      CreateInterestPolicyRequest createInterestPolicyRequest) {
    return new InterestPolicy(
        createInterestPolicyRequest.type(),
        createInterestPolicyRequest.annualRate(),
        createInterestPolicyRequest.recurrence(),
        createInterestPolicyRequest.postingDelayNumDays());
  }

  @Transactional
  public BankAccount createBankAccount(CreateBankAccountRequest createBankAccountRequest) {
    InterestPolicy interestPolicy =
        resolveInterestPolicy(createBankAccountRequest.createInterestPolicyRequest());
    BankAccount account =
        ledgerAccountRepository.save(
            new BankAccount(
                createBankAccountRequest.name(),
                createBankAccountRequest.description(),
                createBankAccountRequest.overdraftLimit(),
                interestPolicy));

    initializeInterestEvent(
        createBankAccountRequest.interestRecurrence(),
        createBankAccountRequest.interestFirstRun(),
        account);
    return account;
  }

  @Transactional
  public InvestmentAccount createInvestmentAccount(
      CreateInvestmentAccountRequest createInvestmentAccountRequest) {
    InterestPolicy interestPolicy =
        resolveInterestPolicy(createInvestmentAccountRequest.createInterestPolicyRequest());

    InvestmentAccount account =
        ledgerAccountRepository.save(
            new InvestmentAccount(
                createInvestmentAccountRequest.name(),
                createInvestmentAccountRequest.description(),
                interestPolicy));
    initializeInterestEvent(
        createInvestmentAccountRequest.interestRecurrence(),
        createInvestmentAccountRequest.interestFirstRun(),
        account);
    return account;
  }

  @Transactional
  public LoanAccount createLoanAccount(CreateLoanAccountRequest createLoanAccountRequest) {
    InterestPolicy interestPolicy =
        resolveInterestPolicy(createLoanAccountRequest.createInterestPolicyRequest());

    LoanAccount account =
        ledgerAccountRepository.save(
            new LoanAccount(
                createLoanAccountRequest.name(),
                createLoanAccountRequest.description(),
                interestPolicy));
    initializeInterestEvent(
        createLoanAccountRequest.interestRecurrence(),
        createLoanAccountRequest.interestFirstRun(),
        account);
    return account;
  }

  @Transactional
  public RevolvingCreditAccount createRevolvingCreditAccount(
      CreateRevolvingCreditAccountRequest createRevolvingCreditAccountRequest) {
    InterestPolicy interestPolicy =
        resolveInterestPolicy(createRevolvingCreditAccountRequest.createInterestPolicyRequest());

    LedgerAccount defaultPaymentAccount =
        ledgerAccountRepository
            .findById(createRevolvingCreditAccountRequest.defaultPaymentAccountUUID())
            .orElseThrow();

    if (!(defaultPaymentAccount instanceof BankAccount)) {
      throw new IllegalArgumentException("Unsupport type of default payment account");
    }

    RevolvingCreditAccount account =
        ledgerAccountRepository.save(
            new RevolvingCreditAccount(
                createRevolvingCreditAccountRequest.name(),
                createRevolvingCreditAccountRequest.description(),
                interestPolicy,
                createRevolvingCreditAccountRequest.creditLimit(),
                (BankAccount) defaultPaymentAccount,
                createRevolvingCreditAccountRequest.statementClosingDay(),
                createRevolvingCreditAccountRequest.statementDueDay()));

    initializeInterestEvent(
        createRevolvingCreditAccountRequest.interestRecurrence(),
        createRevolvingCreditAccountRequest.interestFirstRun(),
        account);
    return account;
  }

  private void initializeInterestEvent(
      Recurrence recurrence, LocalDate nextRun, FinancialAccount account) {
    scheduledEventService.createInterestEvent(recurrence, nextRun, account);
  }

  // Account retrieval
  @Transactional(readOnly = true)
  public LedgerAccount getAccount(UUID accountId) {
    return ledgerAccountRepository.findById(accountId).orElseThrow();
  }

  @Transactional(readOnly = true)
  public List<FinancialAccount> getFinancialAccounts() {
    return ledgerAccountRepository.findAllFinancialAccounts();
  }

  @Transactional(readOnly = true)
  public List<FinancialAccount> getActiveFinancialAccounts() {
    return ledgerAccountRepository.findAllActiveFinancialAccounts();
  }

  // Common account modifications
  @Transactional
  public void renameAccount(UUID accountId, String name) {
    getAccount(accountId).setName(name);
  }

  @Transactional
  public void archiveAccount(UUID accountId) {
    LedgerAccount account = getAccount(accountId);
    getAccount(accountId).deactivate();
    if (account instanceof FinancialAccount) {
      scheduledEventService.deactivateInterestEvent((FinancialAccount) account);
    }
  }

  @Transactional
  public void restoreAccount(UUID accountId) {
    LedgerAccount account = getAccount(accountId);
    getAccount(accountId).setActive();
    if (account instanceof FinancialAccount) {
      scheduledEventService.reactivateInterestEvent((FinancialAccount) account);
    }
  }

  // Financial account modifications
  @Transactional
  public void updateInterestPolicy(UUID accountId, CreateInterestPolicyRequest request) {
    LedgerAccount account = getAccount(accountId);
    if (!(account instanceof FinancialAccount)) {
      throw new IllegalArgumentException("Unsupported account type");
    }
    InterestPolicy policy = resolveInterestPolicy(request);
    ((FinancialAccount) account).setInterestPolicy(policy);
  }

  @Transactional
  public void updateOverdraftLimit(UUID accountId, BigDecimal overdraftLimit) {
    LedgerAccount account = getAccount(accountId);
    if (!(account instanceof BankAccount)) {
      throw new IllegalArgumentException("Unsupported account type");
    }
    ((BankAccount) account).setOverdraftLimit(overdraftLimit);
  }

  @Transactional
  public void updateCreditLimit(UUID accountId, BigDecimal creditLimit) {
    LedgerAccount account = getAccount(accountId);
    if (!(account instanceof RevolvingCreditAccount)) {
      throw new IllegalArgumentException("Unsupported account type");
    }
    ((RevolvingCreditAccount) account).setCreditLimit(creditLimit);
  }

  @Transactional
  public void updateStatementSchedule(
      UUID accountId, int statementClosingDay, int statementDueDay) {
    LedgerAccount account = getAccount(accountId);
    if (!(account instanceof RevolvingCreditAccount)) {
      throw new IllegalArgumentException("Unsupported account type");
    }
    ((RevolvingCreditAccount) account).setStatementClosingDay(statementClosingDay);
    ((RevolvingCreditAccount) account).setStatementDueDay(statementDueDay);
  }
}
