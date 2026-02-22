package com.zosh.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zosh.modal.Product;
import com.zosh.modal.User;
import com.zosh.modal.Wishlist;
import com.zosh.service.ProductService;
import com.zosh.service.UserService;
import com.zosh.service.WishListService;

@RestController
@RequestMapping("/api/wishlist")
public class WishListController {
	
	private final WishListService wishListService;
	private final ProductService productService;
	private final UserService userService;
	
	public WishListController(WishListService wishListService, ProductService productService, UserService userService) {
		super();
		this.wishListService = wishListService;
		this.productService = productService;
		this.userService = userService;
	}
	@GetMapping()
	public ResponseEntity<Wishlist> getWishlistByUserId(
			@RequestHeader("Authorization")String jwt) throws Exception{
		
		User user = userService.findUserByJwtToken(jwt);
		Wishlist wishlist = wishListService.getWishListByUserId(user);
		return ResponseEntity.ok(wishlist);
	}
	@PostMapping("/add-product/{productId}")
	public ResponseEntity<Wishlist> addProductToWishlist(
			@PathVariable Long productId,
			@RequestHeader("Authorization")String jwt) throws Exception{
		Product product = productService.findProductById(productId);
		User user = userService.findUserByJwtToken(jwt);
		Wishlist updateWishlist = wishListService.addProductToWishlist(user, product);
		return ResponseEntity.ok(updateWishlist);
	}

	
	
	
	
	
	
	
}
