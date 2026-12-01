package com.banking;

public interface AccountService {

    boolean accountExists(Long accountId);

    double getBalance(Long accountId);

    void withdraw(Long accountId, double amount);

    void deposit(Long accountId, double amount);
}