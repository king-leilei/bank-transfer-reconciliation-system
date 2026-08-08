package com.zhoulei.bankreconcile.api;

import com.zhoulei.bankreconcile.api.dto.CreateAccountRequest;
import com.zhoulei.bankreconcile.domain.Account;
import com.zhoulei.bankreconcile.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/accounts") @RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    @PostMapping public ResponseEntity<Account> create(@Valid @RequestBody CreateAccountRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request)); }
    @GetMapping("/{accountNo}") public Account get(@PathVariable String accountNo) { return accountService.get(accountNo); }
}
