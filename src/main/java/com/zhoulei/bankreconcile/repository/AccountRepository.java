package com.zhoulei.bankreconcile.repository;

import com.zhoulei.bankreconcile.domain.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNo(String accountNo);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.accountNo = :accountNo")
    Optional<Account> findForUpdate(@Param("accountNo") String accountNo);
}
