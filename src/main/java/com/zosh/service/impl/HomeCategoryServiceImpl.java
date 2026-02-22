package com.zosh.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery;
import org.springframework.stereotype.Service;

import com.zosh.modal.HomeCategory;
import com.zosh.repository.HomeCategoryRepository;
import com.zosh.service.HomeCategoryService;

@Service
public class HomeCategoryServiceImpl implements HomeCategoryService{
	private final HomeCategoryRepository homeCategoryRepository;

	public HomeCategoryServiceImpl(HomeCategoryRepository homeCategoryRepository) {
		super();
		this.homeCategoryRepository = homeCategoryRepository;
	}

	@Override
	public HomeCategory createHomeCategory(HomeCategory homeCategory) {
		return homeCategoryRepository.save(homeCategory);
	}

	@Override
	public List<HomeCategory> createCategories(List<HomeCategory> homeCategories) {
		if (homeCategoryRepository.findAll().isEmpty()) {
			return homeCategoryRepository.saveAll(homeCategories);
		}
		return homeCategoryRepository.findAll();
	}

	@Override
	public HomeCategory updateHomeCategory(HomeCategory homeCategory, Long id) throws Exception {
		HomeCategory existingCategory = homeCategoryRepository.findById(id).orElseThrow(()->new Exception("category not found"));
		if (homeCategory.getImage()!=null) {
			existingCategory.setImage(homeCategory.getImage());
			
		}
		if (homeCategory.getCategoryId()!=null) {
			existingCategory.setCategoryId(homeCategory.getCategoryId());
		}
		return homeCategoryRepository.save(existingCategory);
	}

	@Override
	public List<HomeCategory> getAllHomeCategories() {
		return homeCategoryRepository.findAll();
	}
	
	
	
	

}
