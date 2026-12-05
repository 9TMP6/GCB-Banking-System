package com.example.Project2.repository;

import com.example.Project2.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {
    Optional<Account> findByNumberAccountAndDeleteAtIsNull(String numberAccount);

    List<Account> findAllByNumberAccount(String numberAccount);

    boolean existsByNumberAccountAndDeleteAtIsNull(String numberAccount);

    boolean existsByEmailAndDeleteAtIsNull(String email);
}
