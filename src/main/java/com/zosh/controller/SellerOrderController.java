package com.zosh.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zosh.domain.OrderStatus;
import com.zosh.modal.Order;
import com.zosh.modal.Seller;
import com.zosh.service.OrderService;
import com.zosh.service.SellerService;

@RestController
@RequestMapping("/api/seller/orders")
public class SellerOrderController {

    private final SellerProductController sellerProductController;
	private final OrderService orderService;
	private final SellerService sellerService;
	
	public SellerOrderController(OrderService orderService, SellerService sellerService, SellerProductController sellerProductController) {
		super();
		this.orderService = orderService;
		this.sellerService = sellerService;
		this.sellerProductController = sellerProductController;
	}
	
	 public ResponseEntity<List<Order>> getAllOrdersHander(@RequestHeader("Authorization")String jwt) throws Exception{
		 Seller seller = sellerService.getSellerProfile(jwt);
		 List<Order> orders = orderService.sellersOrder(seller.getId());
		 return new ResponseEntity<>(orders,HttpStatus.ACCEPTED);
	 }
	 
	 public ResponseEntity<Order> updateOrderHandler(@RequestHeader("Authorization")String jwt,
			 @PathVariable Long orderId,
			 @PathVariable OrderStatus orderStatus) throws Exception{
		 Order order=orderService.updateOrderStatus(orderId, orderStatus);
		 return new ResponseEntity<>(order,HttpStatus.ACCEPTED);
	 }
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	 
	
	
}
