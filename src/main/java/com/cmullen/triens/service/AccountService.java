package com.cmullen.triens.service;

import com.cmullen.triens.config.TriensProperties;
import com.cmullen.triens.dto.CreateBankAccountRequest;
import com.cmullen.triens.dto.CreateInterestPolicyRequest;
import com.cmullen.triens.dto.CreateInvestmentAccountRequest;
import com.cmullen.triens.dto.CreateLoanAccountRequest;
import com.cmullen.triens.dto.CreateRevolvingCreditAccount;
import com.cmullen.triens.model.BankAccount;
import com.cmullen.triens.model.InterestPolicy;
import com.cmullen.triens.model.InvestmentAccount;
import com.cmullen.triens.model.LoanAccount;
import com.cmullen.triens.model.RevolvingCreditAccount;
import com.cmullen.triens.repository.LedgerAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccountService {
  LedgerAccountRepository ledgerAccountRepository;
  TriensProperties config;

  public AccountService(LedgerAccountRepository ledgerAccountRepository, TriensProperties config) {
    this.ledgerAccountRepository = ledgerAccountRepository;
    this.config = config;
  }

  private InterestPolicy resolveInterestPolicy(
      CreateInterestPolicyRequest createInterestPolicyRequest) {
    return new InterestPolicy(
        createInterestPolicyRequest.type(), createInterestPolicyRequest.annualRate());
  }

  public BankAccount createBankAccount(CreateBankAccountRequest createBankAccountRequest) {
    InterestPolicy interestPolicy =
        resolveInterestPolicy(createBankAccountRequest.createInterestPolicyRequest());
    return ledgerAccountRepository.save(
        new BankAccount(
            createBankAccountRequest.name(),
            createBankAccountRequest.description(),
            createBankAccountRequest.overdraftLimit(),
            interestPolicy));
  }

  public InvestmentAccount createInvestmentAccount(
      CreateInvestmentAccountRequest createInvestmentAccountRequest) {
    InterestPolicy interestPolicy =
        resolveInterestPolicy(createInvestmentAccountRequest.createInterestPolicyRequest());
    return ledgerAccountRepository.save(
        new InvestmentAccount(
            createInvestmentAccountRequest.name(),
            createInvestmentAccountRequest.description(),
            interestPolicy));
  }

  public LoanAccount createLoanAccount(CreateLoanAccountRequest createLoanAccountRequest) {
    InterestPolicy interestPolicy =
        resolveInterestPolicy(createLoanAccountRequest.createInterestPolicyRequest());
    return ledgerAccountRepository.save(
        new LoanAccount(
            createLoanAccountRequest.name(),
            createLoanAccountRequest.description(),
            interestPolicy));
  }

  public RevolvingCreditAccount createRevolvingCreditAccount(
      CreateRevolvingCreditAccount createRevolvingCreditAccount) {
    InterestPolicy interestPolicy =
        resolveInterestPolicy(createRevolvingCreditAccount.createInterestPolicyRequest());
    return ledgerAccountRepository.save(
        new RevolvingCreditAccount(
            createRevolvingCreditAccount.name(),
            createRevolvingCreditAccount.description(),
            interestPolicy,
            createRevolvingCreditAccount.creditLimit(),
            createRevolvingCreditAccount.defaultPaymentAccount(),
            createRevolvingCreditAccount.statementClosingDay(),
            createRevolvingCreditAccount.statementDueDay()));
  }
}
