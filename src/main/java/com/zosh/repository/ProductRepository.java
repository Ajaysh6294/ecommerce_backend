package com.zosh.repository;

import org.springframework.data.domain.Pageable; 
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.zosh.modal.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>,JpaSpecificationExecutor<Product>{

	Page<Product> findAll(Specification<Product> spec,Pageable pageable);
	
	List<Product> findBySellerId(Long id);
	
	@Query("SELECT p FROM Product p " +
		       "WHERE (:query IS NULL OR " +
		       "LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
		       "LOWER(p.category.name) LIKE LOWER(CONCAT('%', :query, '%')))")
		List<Product> searchProduct(@Param("query") String query);

}
