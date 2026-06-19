package org.example.project.repository;

import org.example.project.entity.Account;

import java.util.List;

public interface AccountRepository {
    void save(Account account);

    List<Account> findAll();
}
