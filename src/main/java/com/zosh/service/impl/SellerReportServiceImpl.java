package com.zosh.service.impl;

import org.springframework.stereotype.Service;

import com.zosh.modal.Seller;
import com.zosh.modal.SellerReport;
import com.zosh.repository.SellerRepostRepository;
import com.zosh.service.SellerReportService;

@Service
public class SellerReportServiceImpl  implements SellerReportService{
 
	private final SellerRepostRepository sellerRepostRepository;
	
	
	
	public SellerReportServiceImpl(SellerRepostRepository sellerRepostRepository) {
		super();
		this.sellerRepostRepository = sellerRepostRepository;
	}

	@Override
	public SellerReport getSellerReport(Seller seller) {
		SellerReport sr = sellerRepostRepository.findBySellerId(seller.getId());
		if (sr==null) {
			SellerReport newReport = new SellerReport();
			newReport.setSeller(seller);
			return sellerRepostRepository.save(newReport);
		}
		
		return sr;
	}

	@Override
	public SellerReport updateSellerReport(SellerReport sellerReport) {
	return sellerRepostRepository.save(sellerReport);
	}

}
