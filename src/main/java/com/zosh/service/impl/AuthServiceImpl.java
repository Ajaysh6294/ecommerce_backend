package com.zosh.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.zosh.config.JwtProvider;
import com.zosh.domain.USER_ROLE;
import com.zosh.modal.Cart;
import com.zosh.modal.Seller;
import com.zosh.modal.User;
import com.zosh.modal.VerificationCode;
import com.zosh.repository.CartRepository;
import com.zosh.repository.SellerRepository;
import com.zosh.repository.UserRepository;
import com.zosh.repository.VerificationCodeRepository;
import com.zosh.request.LoginRequest;
import com.zosh.response.AuthResponse;
import com.zosh.response.SignupRequest;
import com.zosh.service.AuthService;
import com.zosh.service.EmailService;
import com.zosh.utils.OtpUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final JwtProvider jwtProvider;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final CartRepository cartRepository;
	private final VerificationCodeRepository verificationCodeRepository;
	private final EmailService emailService;
	private final CustomUserServiceImpl customUserService;
	private final SellerRepository sellerRepository;

	// Manual Constructor
	public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
			CartRepository cartRepository, JwtProvider jwtProvider,
			VerificationCodeRepository verificationCodeRepository, EmailService emailService,
			CustomUserServiceImpl customUserService, SellerRepository sellerRepository) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.cartRepository = cartRepository;
		this.jwtProvider = jwtProvider;
		this.verificationCodeRepository = verificationCodeRepository;
		this.emailService = emailService;
		this.customUserService = customUserService;
		this.sellerRepository = sellerRepository;

	}

	@Override
	public void sentLoginOtp(String email, USER_ROLE role) throws Exception {
		String SIGNING_PREFIX = "signing_";
// 		String SELLER_PREFIX = "seller_";

		if (email.startsWith(SIGNING_PREFIX)) {
			email = email.substring(SIGNING_PREFIX.length());
			if (role.equals(USER_ROLE.ROLE_SELLER)) {
				Seller seller = sellerRepository.findByEmail(email);
				if (seller == null) {
					throw new Exception("seller not found");
				}

			} else {
				User user = userRepository.findByEmail(email);
				if (user == null) {
					throw new Exception("user not exist with provided email");
				}
			}

			User user = userRepository.findByEmail(email);
			if (user == null) {
				throw new Exception("user not exist with provided email");
			}
		}
		VerificationCode isExist = verificationCodeRepository.findByEmail(email);
		if (isExist != null) {
			verificationCodeRepository.delete(isExist);
		}

		String otp = OtpUtil.generateOtp();
		VerificationCode verificationCode = new VerificationCode();
		verificationCode.setOtp(otp);
		verificationCode.setEmail(email);
		verificationCodeRepository.save(verificationCode);

		String subject = "zosh bazaar login/signup otp";
		String text = "your login /signup otp is - " + otp;

		emailService.sendVerificationOtpEmail(email, otp, subject, text);

	}

	@Override
	public String createUser(SignupRequest req) throws Exception {

		VerificationCode verificationCode = verificationCodeRepository.findByEmail(req.getEmail());

		if (verificationCode == null || !verificationCode.getOtp().equals(req.getOtp())) {
			throw new Exception("wrong otp...");
		}

		User user = userRepository.findByEmail(req.getEmail());
		if (user == null) {
			User createdUser = new User();
			createdUser.setEmail(req.getEmail());
			createdUser.setFullName(req.getFullName());
			createdUser.setRole(USER_ROLE.ROLE_CUSTOMER);
			createdUser.setMobile("8975453251");
			createdUser.setPassword(passwordEncoder.encode(req.getOtp()));

			user = userRepository.save(createdUser);

			Cart cart = new Cart();
			cart.setUser(user);
			cartRepository.save(cart);
		}
		List<GrantedAuthority> authorities = new ArrayList<>();
		authorities.add(new SimpleGrantedAuthority(USER_ROLE.ROLE_CUSTOMER.toString()));

		Authentication authentication = new UsernamePasswordAuthenticationToken(req.getEmail(), authorities);
		SecurityContextHolder.getContext().setAuthentication(authentication);
		return jwtProvider.generateToken(authentication);
	}

	@Override
	public AuthResponse signing(LoginRequest req) {
		String username = req.getEmail();
		String otp = req.getOtp();
		System.out.println("username => " + username + " OTP => " + otp);
		Authentication authentication = authenticate(username, otp);
		// System.out.println("authentication is work => "+authentication);
		SecurityContextHolder.getContext().setAuthentication(authentication);
		// System.out.println("security contextholder => ");
		String token = jwtProvider.generateToken(authentication);
//System.out.println("Generated token => "+token);
		AuthResponse authResponse = new AuthResponse();
		authResponse.setJwt(token);
		authResponse.setMessage("Login success");

		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
		String roleName = authorities.isEmpty() ? null : authorities.iterator().next().getAuthority();

		authResponse.setRole(USER_ROLE.valueOf(roleName));
		return authResponse;
	}

	private Authentication authenticate(String username, String otp) {
		UserDetails userDetails = customUserService.loadUserByUsername(username);

		String SELLER_PREFIX = "seller_";
		if (username.startsWith(SELLER_PREFIX)) {
			username = username.substring(SELLER_PREFIX.length());
		}

		if (userDetails == null) {
			throw new BadCredentialsException("Invalid username or password");
		}
		
		VerificationCode verificationCode = verificationCodeRepository.findByEmail(username);
		
		if (verificationCode == null || !verificationCode.getOtp().equals(otp)) {
			System.out.println("OTP verification block reached");
			System.out.println("DB OTP: " + (verificationCode != null ? verificationCode.getOtp() : "null"));
			System.out.println("Entered OTP: " + otp);

			throw new BadCredentialsException("Wrong otp");
		}
		return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
	}
}
