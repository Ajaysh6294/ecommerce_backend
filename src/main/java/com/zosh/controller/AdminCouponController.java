package com.zosh.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zosh.modal.Cart;
import com.zosh.modal.Coupon;
import com.zosh.modal.User;
import com.zosh.repository.CartRepository;
import com.zosh.service.CouponService;
import com.zosh.service.UserService;

@RestController
@RequestMapping("/api/coupons")
public class AdminCouponController {
	private final CouponService couponService;
	private final UserService userService;
	private final CartRepository cartRepository;
	
	public AdminCouponController(CouponService couponService, UserService userService, CartRepository cartRepository) {
		super();
		this.couponService = couponService;
		this.userService = userService;
		this.cartRepository = cartRepository;
	}
	
	@PostMapping("/apply")
	public ResponseEntity<Cart> applyCoupon(@RequestParam String apply,
			@RequestParam String code,
			@RequestParam double orderValue,
			@RequestHeader("Authorization")String jwt) throws Exception{
		User user = userService.findUserByJwtToken(jwt);
		Cart cart;
		if (apply.equals("true")) {
			cart = couponService.applyCoupon(code, orderValue, user);
			
		}
		else {
			cart = couponService.removeCoupon(code, user);
		}
		return ResponseEntity.ok(cart);
	}
	
	@PostMapping("/admin/create")
	public ResponseEntity<Coupon> createCoupon(@RequestBody Coupon coupon){
		Coupon createCoupon = couponService.createCoupon(coupon);
		return ResponseEntity.ok(createCoupon);
		
	}
	@DeleteMapping("/admin/delete/{id}")
	public ResponseEntity<?> deleteCoupon(@PathVariable Long id) throws Exception{
		couponService.deleteCoupon(id);
		return ResponseEntity.ok("Coupon deleted successfully");
		}
	@GetMapping("/admin/all")
	public ResponseEntity<List<Coupon>> getAllCoupons(){
		List<Coupon> coupons = couponService.findAllCoupons();
		return ResponseEntity.ok(coupons);
	}

}

















