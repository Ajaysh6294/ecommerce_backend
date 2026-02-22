package com.zosh.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zosh.modal.Wishlist;

public interface WishListRepository extends JpaRepository<Wishlist, Long>{

	Wishlist findByUserId(Long userId);
}
