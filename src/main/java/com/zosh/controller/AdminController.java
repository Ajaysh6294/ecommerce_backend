package com.zosh.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zosh.domain.AccountStatus;
import com.zosh.exception.SellerException;
import com.zosh.modal.Seller;
import com.zosh.service.SellerService;

@RestController
@RequestMapping("/api")
public class AdminController {

	private final SellerService sellerService;

	public AdminController(SellerService sellerService) {
		super();
		this.sellerService = sellerService;
	}
	
	public ResponseEntity<Seller> updateSellerStatus(@PathVariable Long id,
			@PathVariable AccountStatus status) throws Exception{
		Seller updateSeller = sellerService.updateSellerAccountStatus(id, status);
		return ResponseEntity.ok(updateSeller);
	}
	
}
