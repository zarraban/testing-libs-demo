package org.example.project.service;

import org.assertj.core.api.SoftAssertions;
import org.example.project.entity.Account;
import org.example.project.log.Logger;
import org.example.project.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.example.project.utils.ApplicationConstants.ERROR_CODE;
import static org.example.project.utils.ApplicationConstants.SUCCESS_CODE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @InjectMocks
    TransferService transferService;

    @Mock
    Logger logger;

    @Mock
    NotificationService notificationService;

    @Mock
    AccountRepository accountRepository;


    @Test
    void transferMoneyTo_shouldSuccess_whenSmallAmount() {
        //given
        Account from = new Account("User1", new BigDecimal("5000"));
        Account to = new Account("User2", new BigDecimal("5000"));
        BigDecimal amountToTransfer = new BigDecimal("2000");
        when(notificationService.sendNotificationMessage()).thenReturn(SUCCESS_CODE);

        //when
        transferService.transferMoneyTo(from, to, amountToTransfer);

        //then
        verify(logger).log("Повідомлення було відправлено успішно");
        verify(logger).log("Переказ успішно завершено");
    }

    @Test
    void transferMoneyTo_shouldThrowException_whenAmountToTransferIsBiggerThatAccountBalance() {
        //given
        Account from = new Account("User1", new BigDecimal("1000"));
        Account to = new Account("User2", new BigDecimal("1000"));
        BigDecimal amount = new BigDecimal("5000");

        //when then
        assertThrows(IllegalStateException.class, () ->
                transferService.transferMoneyTo(from, to, amount)
        );
    }

    @Test
    void transferMoneyTo_shouldLogWithProperMessage_whenAmountToTransferIsEnormous() {
        //given
        Account from = new Account("User1", new BigDecimal("20000"));
        Account to = new Account("User2", new BigDecimal("1000"));
        BigDecimal amount = new BigDecimal("15000");

        when(notificationService.sendNotificationMessage()).thenReturn(ERROR_CODE);

        //when
        transferService.transferMoneyTo(from, to, amount);

        //then
        verify(logger).log("АУДИТ: Проведено великий переказ на суму: " + amount);
    }

    @Test
    void transferMoneyTo_shouldSaveTwoAccountsInfo() {
        // given
        Account from = new Account("User1", new BigDecimal("5000"));
        Account to = new Account("User2", new BigDecimal("1000"));
        BigDecimal amount = new BigDecimal("2000");

        when(notificationService.sendNotificationMessage()).thenReturn(SUCCESS_CODE);

        // when
        transferService.transferMoneyTo(from, to, amount);

        // then
        verify(accountRepository, times(2)).save(any(Account.class));
    }

    @Test
    void transferMoneyTo_shouldNeverSave_whenExceptionOccurrs() {
        // given
        Account from = new Account("User1", new BigDecimal("100"));
        Account to = new Account("User2", new BigDecimal("100"));
        BigDecimal amount = new BigDecimal("500");

        // when
        assertThrows(IllegalStateException.class, () ->
                transferService.transferMoneyTo(from, to, amount)
        );

        // then
        verify(accountRepository, never()).save(any(Account.class));
        verify(logger).log(contains("Спроба переказу: недостатньо коштів"));
    }

    @Test
    void transferMoneyTo_shouldChangeBalanceCorrectly_whenTransactionIsCorrect() {
        // given
        Account from = new Account("User1", new BigDecimal("5000"));
        Account to = new Account("User2", new BigDecimal("1000"));
        BigDecimal amount = new BigDecimal("2000");

        when(notificationService.sendNotificationMessage()).thenReturn(SUCCESS_CODE);

        // when
        transferService.transferMoneyTo(from, to, amount);

        // then
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(from.getMoneyTotal())
                    .as("Баланс відправника має зменшитися на %s", amount)
                    .isEqualTo(new BigDecimal("3000"));

            softly.assertThat(to.getMoneyTotal())
                    .as("Баланс отримувача має збільшитися на %s", amount)
                    .isEqualTo(new BigDecimal("3000"));

            softly.assertThat(from.getUserName())
                    .isEqualTo("User1");
        });
    }

    @Test
    void getAccountList_shouldReturnList() {
        //given
        List<Account> accountInRepo = List.of(
                new Account("User1", new BigDecimal("10000")),
                new Account("User2", new BigDecimal("15000")),
                new Account("User3", new BigDecimal("14000"))
        );

        when(accountRepository.findAll()).thenReturn(accountInRepo);

        //when
        List<Account> resultAccounts = transferService.getAccountList();
        //then
        assertThat(resultAccounts).isNotEmpty().hasSize(3);

        assertThat(resultAccounts)
                .anyMatch(account -> account.getUserName().equals("User1"))
                .allMatch(account -> account.getMoneyTotal().compareTo(BigDecimal.ZERO) > 0);

        assertThat(resultAccounts)
                .extracting(Account::getUserName)
                .containsExactlyInAnyOrder("User1", "User2", "User3");
    }

    @Test
    void testTransfer_MutationSurvives() {
        //given
        Account from = new Account("User1", new BigDecimal("15000"));
        Account to = new Account("User2", new BigDecimal("1000"));
        BigDecimal amount = new BigDecimal("10000"); // Граничне значення

        when(notificationService.sendNotificationMessage()).thenReturn(SUCCESS_CODE);

        // when
        transferService.transferMoneyTo(from, to, amount);

        //then
        verify(logger, times(2)).log(anyString());
    }

    @Test
    void testTransfer_MutationSurvivesIsKilled() {
        //given
        Account from = new Account("User1", new BigDecimal("15000"));
        Account to = new Account("User2", new BigDecimal("1000"));
        BigDecimal amount = new BigDecimal("10000"); // Граничне значення

        when(notificationService.sendNotificationMessage()).thenReturn(SUCCESS_CODE);

        // when
        transferService.transferMoneyTo(from, to, amount);

        //then
        verify(logger).log("АУДИТ: Проведено великий переказ на суму: " + amount);
    }
}