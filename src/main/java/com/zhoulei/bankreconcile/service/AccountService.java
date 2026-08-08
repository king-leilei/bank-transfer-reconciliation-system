package com.zhoulei.bankreconcile.service;

import com.zhoulei.bankreconcile.api.dto.CreateAccountRequest;
import com.zhoulei.bankreconcile.domain.Account;
import com.zhoulei.bankreconcile.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    public Account create(CreateAccountRequest request) {
        if (accountRepository.findByAccountNo(request.accountNo()).isPresent()) throw new IllegalArgumentException("账户号已存在");
        return accountRepository.save(new Account(request.accountNo(), request.ownerName(), request.initialBalance()));
    }
    public Account get(String accountNo) { return accountRepository.findByAccountNo(accountNo).orElseThrow(() -> new IllegalArgumentException("账户不存在")); }
}
