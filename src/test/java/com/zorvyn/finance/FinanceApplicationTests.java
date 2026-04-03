package com.zorvyn.finance;

import com.zorvyn.finance.dto.AuthDto;
import com.zorvyn.finance.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class FinanceApplicationTests {

    @Autowired
    private AuthService authService;

    @Test
    void testUserRegistrationAndLogin() {
        AuthDto.RegisterRequest regReq = new AuthDto.RegisterRequest();
        regReq.setName("Test User");
        regReq.setEmail("test@example.com");
        regReq.setPassword("password123");

        AuthDto.LoginResponse regRes = authService.register(regReq);
        assertNotNull(regRes.getToken());
        assertEquals("test@example.com", regRes.getEmail());

        AuthDto.LoginRequest loginReq = new AuthDto.LoginRequest();
        loginReq.setEmail("test@example.com");
        loginReq.setPassword("password123");

        AuthDto.LoginResponse loginRes = authService.login(loginReq);
        assertNotNull(loginRes.getToken());
        assertEquals("test@example.com", loginRes.getEmail());
    }
}
