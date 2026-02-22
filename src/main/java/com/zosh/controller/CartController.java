package com.zosh.controller;

import org.springframework.web.bind.annotation.RestController;

import com.zosh.modal.Cart;
import com.zosh.modal.CartItem;
import com.zosh.modal.Product;
import com.zosh.modal.User;
import com.zosh.request.AddItemRequest;
import com.zosh.response.ApiResponse;
import com.zosh.service.CartItemService;
import com.zosh.service.CartService;
import com.zosh.service.ProductService;
import com.zosh.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController
@RequestMapping("/api/cart")
public class CartController {

  
	private final CartService cartService;
	private final CartItemService cartItemService;
	private final UserService userService;
	private final ProductService productService;
	public CartController(CartService cartService, CartItemService cartItemService, UserService userService, ProductService productService) {
		super();
		this.cartService = cartService;
		this.cartItemService = cartItemService;
		this.userService = userService;
		this.productService = productService;

	}
	
	@GetMapping
	public ResponseEntity<Cart> findUserCartHandler(@RequestHeader("Authorization") String jwt) throws Exception{
		System.out.println("enter in block statement=============================");
		User user = userService.findUserByJwtToken(jwt);
		System.out.println("jwt =----------"+jwt);
		Cart cart = cartService.findUserCart(user);
		System.out.println("cartservice =------------------"+cart);
		return new ResponseEntity<Cart>(cart,HttpStatus.OK);
	}
	
	@PutMapping("/add")
	public ResponseEntity<CartItem> addItemToCart(@RequestBody 
			AddItemRequest req,@RequestHeader("Authorization") 
	String jwt) throws Exception{
		User user =userService.findUserByJwtToken(jwt);
		Product product = productService.findProductById(req.getProductId());
	
		CartItem item = cartService.addCartItem(user, 
				product, 
				req.getSize(), 
				req.getQuantity());
		ApiResponse res = new ApiResponse();
		res.setMessage("Item Added To Cart Successfully");
		
		return new ResponseEntity<CartItem>(item,HttpStatus.ACCEPTED);
				
	}
	
	@DeleteMapping("/item/{cartItemId}")
	public ResponseEntity<ApiResponse> deleteCartItemHandler(@PathVariable Long cartItemId,
			@RequestHeader("Authorization")String jwt) throws Exception{
		User user = userService.findUserByJwtToken(jwt);
		cartItemService.removeCartItem(user.getId(), cartItemId);
		ApiResponse res = new ApiResponse();
		res.setMessage("Item Remove From Cart");
		return new ResponseEntity<>(res,HttpStatus.ACCEPTED);
	}
	
	@PutMapping("/item/{cartItemId}")
	public ResponseEntity<CartItem> updateCartItemHandler(
			@PathVariable Long cartItemId,
			@RequestBody CartItem cartItem,
			@RequestHeader("Authorization") String jwt
			) throws Exception{
		User user = userService.findUserByJwtToken(jwt);
		CartItem updateCartItem = null;
		if (cartItem.getQuantity()>0) {
			updateCartItem = cartItemService.updateCartItem(user.getId(), cartItemId,cartItem);
		}
		return new ResponseEntity<>(updateCartItem,HttpStatus.ACCEPTED);
	}
}
