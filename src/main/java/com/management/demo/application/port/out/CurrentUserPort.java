package com.management.demo.application.port.out;

import com.management.demo.domain.model.UserId;

import java.util.Optional;

public interface CurrentUserPort {

    Optional<UserId> getCurrentUserId();
}
