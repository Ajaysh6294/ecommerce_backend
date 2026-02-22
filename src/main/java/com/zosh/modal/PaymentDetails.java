package com.zosh.modal;

import com.zosh.domain.PaymentStatus;

import lombok.Data;

@Data
public class PaymentDetails {

	private String paymentId;
	private String razorpayPaymentLinked;
	private String razorpayPaymentLinkedReferenceId;
	private String razorpayPaymentLinkStatus;
	private String razorpayPaymentId;
	private PaymentStatus status;
	public String getPaymentId() {
		return paymentId;
	}
	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}
	public String getRazorpayPaymentLinked() {
		return razorpayPaymentLinked;
	}
	public void setRazorpayPaymentLinked(String razorpayPaymentLinked) {
		this.razorpayPaymentLinked = razorpayPaymentLinked;
	}
	public String getRazorpayPaymentLinkedReferenceId() {
		return razorpayPaymentLinkedReferenceId;
	}
	public void setRazorpayPaymentLinkedReferenceId(String razorpayPaymentLinkedReferenceId) {
		this.razorpayPaymentLinkedReferenceId = razorpayPaymentLinkedReferenceId;
	}
	public String getRazorpayPaymentLinkStatus() {
		return razorpayPaymentLinkStatus;
	}
	public void setRazorpayPaymentLinkStatus(String razorpayPaymentLinkStatus) {
		this.razorpayPaymentLinkStatus = razorpayPaymentLinkStatus;
	}
	public String getRazorpayPaymentId() {
		return razorpayPaymentId;
	}
	public void setRazorpayPaymentId(String razorpayPaymentId) {
		this.razorpayPaymentId = razorpayPaymentId;
	}
	public PaymentStatus getStatus() {
		return status;
	}
	public void setStatus(PaymentStatus status) {
		this.status = status;
	}
	
	
	
}
