package com.zosh.service;

import org.springframework.stereotype.Service;

import com.zosh.domain.USER_ROLE;
import com.zosh.request.LoginRequest;
import com.zosh.response.AuthResponse;
import com.zosh.response.SignupRequest;

@Service
public interface AuthService {
	
	void sentLoginOtp(String email, USER_ROLE role) throws Exception;
	String createUser(SignupRequest req) throws Exception;

	AuthResponse signing(LoginRequest req);
}
