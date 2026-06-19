package org.example.project.service;

import lombok.RequiredArgsConstructor;
import org.example.project.entity.Account;
import org.example.project.log.Logger;
import org.example.project.repository.AccountRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.example.project.utils.ApplicationConstants.SUCCESS_CODE;

@RequiredArgsConstructor
public class TransferService {
    private final AccountRepository accountRepository;
    private final Logger logger;
    private final NotificationService notificationService;

    public void transferMoneyTo(Account from, Account to, BigDecimal amount){
        if (amount.compareTo(BigDecimal.ZERO) <= 0 ) {
            throw new IllegalArgumentException("Сума переказу повинна бути більшою за нуль");
        }

        if (from.getMoneyTotal().compareTo(amount) < 0) {
            logger.log("Спроба переказу: недостатньо коштів на рахунку " + from.getUserName());
            throw new IllegalStateException("Недостатньо коштів");
        }

        from.setMoneyTotal(from.getMoneyTotal().subtract(amount));
        to.setMoneyTotal(to.getMoneyTotal().add(amount));

        try {
            accountRepository.save(from);
            accountRepository.save(to);
        } catch (Exception e){
            logger.log("Помилка сталася під час транщації");
            throw new RuntimeException("Помилка сталася під час транзації збереження");
        }

        if(notificationService.sendNotificationMessage().equals(SUCCESS_CODE)){
            logger.log("Повідомлення було відправлено успішно");
        } else {
            logger.log("Виникла помилка при відправці повідомлення");
        }

        if (amount.compareTo(new BigDecimal("10000")) >= 0) {
            logger.log("АУДИТ: Проведено великий переказ на суму: " + amount);
        } else {
            logger.log("Переказ успішно завершено");
        }
    }

    public List<Account> getAccountList(){
        return accountRepository.findAll();
    }
}
