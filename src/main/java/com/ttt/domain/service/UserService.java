package com.ttt.domain.service;

import com.ttt.datasource.model.MyUser;
import com.ttt.web.model.SignUpRequest;

import java.util.Optional;
import java.util.UUID;

public interface UserService {

    boolean signUp(SignUpRequest request);

    Optional<MyUser> getUserByLogin(String login);

    String getUserLoginByUuid(String uuidAsString);

    Optional<MyUser> getUserByUuid(UUID uuid);
}
