package com.ttt.domain.service.impl;

import com.ttt.datasource.model.MyUser;
import com.ttt.datasource.repository.UserRepository;
import com.ttt.domain.model.Role;
import com.ttt.domain.service.UserService;
import com.ttt.web.model.SignUpRequest;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public boolean signUp(SignUpRequest request) {
        String login = request.getLogin();
        String password = request.getPassword();

        Set<Role> roles = new HashSet<>();
        roles.add(Role.USER);

        MyUser myUser = new MyUser(login,password,roles);
        userRepository.save(myUser);


        return true;
    }


    public Optional<MyUser> getUserByLogin(String login) {
        Optional<MyUser> userOptional = userRepository.findByLogin(login);
        return userOptional;
    }

    @Override
    public String getUserLoginByUuid(String uuidAsString) {
        Optional<MyUser> myUserOpt = userRepository.findById(UUID.fromString(uuidAsString));
        MyUser myUser = myUserOpt.get();
        return myUser.getLogin();
    }

    @Override
    public Optional<MyUser> getUserByUuid(UUID uuid) {
        Optional<MyUser> myUserOpt = userRepository.findById(uuid);
        return myUserOpt;
    }
}