package com.ttt.di;

import com.ttt.datasource.mapper.GameEntityMapper;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.impl.GameRepositoryImpl;
import com.ttt.datasource.repository.GameRepositoryPostgre;
import com.ttt.datasource.repository.UserRepository;
import com.ttt.di.security.AuthFilter;
import com.ttt.di.security.PlainTextPasswordEncoder;
import com.ttt.domain.service.impl.AuthService;
import com.ttt.domain.service.impl.GameServiceImpl;
import com.ttt.domain.service.impl.MinimaxService;
import com.ttt.web.mapper.WebGameMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SpringConfiguration {

    private final AuthService authService;
    private final AuthFilter authFilter;

    public SpringConfiguration(AuthService authService, AuthFilter authFilter) {
        this.authService = authService;
        this.authFilter = authFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .addFilterAfter(authFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PlainTextPasswordEncoder();
    }

    @Bean
    public GameServiceImpl gameService(GameRepository gameRepository, UserRepository userRepository, MinimaxService minimaxService) {
        return new GameServiceImpl(gameRepository, userRepository, minimaxService);
    }

    @Bean
    public GameRepository gameRepository(GameRepositoryPostgre gameRepositoryPostgre, GameEntityMapper gameEntityMapper) {
        return new GameRepositoryImpl(gameRepositoryPostgre, gameEntityMapper);
    }

    @Bean
    public GameEntityMapper gameEntityMapper() {
        return new GameEntityMapper();
    }

    @Bean
    public WebGameMapper webGameMapper() {
        return new WebGameMapper();
    }
}
