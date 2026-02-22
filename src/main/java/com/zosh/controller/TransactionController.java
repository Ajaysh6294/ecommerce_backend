package com.zosh.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zosh.modal.Seller;
import com.zosh.modal.Transaction;
import com.zosh.service.SellerService;
import com.zosh.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
	
	private final TransactionService transactionService;
	private final SellerService sellerService;
	public TransactionController(TransactionService transactionService, SellerService sellerService) {
		super();
		this.transactionService = transactionService;
		this.sellerService = sellerService;
	}
	
	@GetMapping("/seller")
	public ResponseEntity<List<Transaction>> getTransactionBySeller(@RequestHeader("Authorization") String jwt)
			throws Exception{
		Seller seller = sellerService.getSellerProfile(jwt);
		List<Transaction> transaction = transactionService.getTransactionBySellerId(seller);
		return ResponseEntity.ok(transaction);
	}

	public ResponseEntity<List<Transaction>> getAllTransactions(){
		List<Transaction> transaction = transactionService.getAllTransactions();
		return ResponseEntity.ok(transaction);
	}
}
