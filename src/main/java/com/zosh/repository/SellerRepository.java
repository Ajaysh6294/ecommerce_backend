package com.zosh.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zosh.domain.AccountStatus;
import com.zosh.modal.Seller;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Long>{

	Seller findByEmail(String email);
	List<Seller> findByAccountStatus(AccountStatus status);
	Object findAllById(Long sellerId);
}
