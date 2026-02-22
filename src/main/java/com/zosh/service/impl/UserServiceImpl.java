package com.zosh.service.impl;

import org.springframework.stereotype.Service;

import com.zosh.config.JwtProvider;
import com.zosh.modal.User;
import com.zosh.repository.UserRepository;
import com.zosh.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final JwtProvider jwtProvider;

	public UserServiceImpl(UserRepository userRepository, JwtProvider jwtProvider) {
		super();
		this.userRepository = userRepository;
		this.jwtProvider = jwtProvider;
	}

	@Override
	public User findUserByJwtToken(String jwt) throws Exception {
		System.out.println("USI me ===================" + jwt);
		String email = jwtProvider.getEmailJwtToken(jwt);
		System.out.println("user is found ===================" + email);
		System.out.println("this is user ---------------------- " + this.findUserByEmail(email));
		return this.findUserByEmail(email);

	}

	@Override
	public User findUserByEmail(String email) throws Exception {
		User user = userRepository.findByEmail(email);
		if (user == null) {
			throw new Exception("user not found with email - " + email);
		}
		return user;
	}

}
