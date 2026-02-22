package com.zosh.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.zosh.domain.USER_ROLE;
import com.zosh.modal.User;
import com.zosh.response.AuthResponse;
import com.zosh.response.SignupRequest;
import com.zosh.service.UserService;

@RestController
public class UserController {
	
	private final UserService userService;
	
	
	public UserController(UserService userService) {
		super();
		this.userService = userService;
	}


	@GetMapping("/users/profile")
	public ResponseEntity<User> createUserHandler(
			@RequestHeader("Authorization") String jwt
			)throws Exception{
		
		User user = userService.findUserByJwtToken(jwt);
		return ResponseEntity.ok(user);
	}

}
