package com.zosh.service.impl;

import java.util.Iterator;

import org.springframework.stereotype.Service;

import com.zosh.modal.Cart;
import com.zosh.modal.CartItem;
import com.zosh.modal.Product;
import com.zosh.modal.User;
import com.zosh.repository.CartItemRepository;
import com.zosh.repository.CartRepository;
import com.zosh.service.CartService;

@Service
public class CartServiceImpl implements CartService {

	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;

	public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository) {
		super();
		this.cartRepository = cartRepository;
		this.cartItemRepository = cartItemRepository;
	}

	@Override
	public CartItem addCartItem(User user, Product product, String size, int quantity) {
		Cart cart = findUserCart(user);
		CartItem isPresent = cartItemRepository.findByCartAndProductAndSize(cart, product, size);
		if (isPresent == null) {
			CartItem cartItem = new CartItem();
			cartItem.setProduct(product);
			cartItem.setQuantity(quantity);
			cartItem.setUserId(user.getId());
			cartItem.setSize(size);
			int totalPrice = quantity * product.getSellingPrice();
			cartItem.setSellingPrice(totalPrice);
			cartItem.setMrpPrice(quantity*product.getMrpPrice());

			cart.getCartItems().add(cartItem);
			cartItem.setCart(cart);

			return cartItemRepository.save(cartItem);
		}
		return isPresent;
	}

	@Override
	public Cart findUserCart(User user) {
		Cart cart = cartRepository.findByUserId(user.getId());
		int totalPrice = 0;
		int totalDiscountedPrice = 0;
		int totalItem = 0;
		for (CartItem cartItem : cart.getCartItems()) {
			totalPrice += cartItem.getMrpPrice();
			totalDiscountedPrice += cartItem.getSellingPrice();
			totalItem += cartItem.getQuantity();

		}
		cart.setTotalMrpPrice(totalItem);
		cart.setTotalItem(totalItem);
		cart.setTotalSellingPrice(totalDiscountedPrice);
		cart.setDiscount(calculateDiscountPercentage(totalPrice, totalDiscountedPrice));

		return cart;
	}

	private int calculateDiscountPercentage(int mrpPrice, int sellingPrice) {
		if (mrpPrice <= 0) {
			return 0;
		}
		double discount = mrpPrice - sellingPrice;
		double discountPercentage = (discount / mrpPrice) * 100;

		return (int) discountPercentage;
	}

}
