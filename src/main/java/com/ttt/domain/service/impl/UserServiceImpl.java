package com.ttt.domain.service.impl;

import com.ttt.datasource.model.MyUser;
import com.ttt.datasource.repository.UserRepository;
import com.ttt.domain.service.UserService;
import com.ttt.web.model.SignUpRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;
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

        MyUser myUser = new MyUser(login,password);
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
}