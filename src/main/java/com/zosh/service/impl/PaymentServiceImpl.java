package com.zosh.service.impl;

import java.util.Iterator;
import java.util.Set;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.razorpay.Payment;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.zosh.domain.PaymentOrderStatus;
import com.zosh.domain.PaymentStatus;
import com.zosh.exception.GlobleException;
import com.zosh.modal.Order;
import com.zosh.modal.PaymentOrder;
import com.zosh.modal.User;
import com.zosh.repository.CategoryRepository;
import com.zosh.repository.OrderItemRepository;
import com.zosh.repository.OrderRepository;
import com.zosh.repository.PaymentOrderRepository;
import com.zosh.service.PaymentService;

@Service
public class PaymentServiceImpl implements PaymentService{

    private final CategoryRepository categoryRepository;

    private final OrderItemRepository orderItemRepository;

    private final GlobleException globleException;

	private final PaymentOrderRepository paymentOrderRepository;
	private final OrderRepository orderRepository;
	
	private final String apiKey = "apiKey";
	private final String apiSecret = "apisecret";
	private final String stripeSecretKey="stripesecretkey";
	
	public PaymentServiceImpl(PaymentOrderRepository paymentOrderRepository, OrderRepository orderRepository, GlobleException globleException, OrderItemRepository orderItemRepository, CategoryRepository categoryRepository) {
		super();
		this.paymentOrderRepository = paymentOrderRepository;
		this.orderRepository = orderRepository;
		this.globleException = globleException;
		this.orderItemRepository = orderItemRepository;
		this.categoryRepository = categoryRepository;
	}

	@Override
	public PaymentOrder createOrder(User user, Set<Order> orders) {
		Long amount = orders.stream().mapToLong(Order::getTotalSellingPrice).sum();
		PaymentOrder paymentOrder = new PaymentOrder();
		paymentOrder.setAmount(amount);
		paymentOrder.setUser(user);
		paymentOrder.setOrders(orders);		
		return paymentOrderRepository.save(paymentOrder);
	}

	@Override
	public PaymentOrder getPaymentOrderById(Long orderId) throws Exception {
		return paymentOrderRepository.findById(orderId).orElseThrow(()->
		new Exception("payment order not found"));
	}

	@Override
	public PaymentOrder getPaymentOrderByPaymentId(String orderId) throws Exception {
		PaymentOrder paymentOrder = paymentOrderRepository.findByPaymentLinkId(orderId);
		if (paymentOrder == null) {
			throw new Exception("payment order not found with provided payment link id ");
		}
		return paymentOrder;
	}

	@Override
	public Boolean ProcessPaymentOrder(PaymentOrder paymentOrder, 
										String papmentId, 
										String paymentLinkId) throws RazorpayException {
		if (paymentOrder.getStatus().equals(PaymentOrderStatus.PENDING)) {
			RazorpayClient razorpayClient = new RazorpayClient(apiKey,apiSecret);
			Payment payment = razorpayClient.payments.fetch(papmentId);
			String status = payment.get("status");
			if (status.equals("captured")) {
				Set<Order> orders = paymentOrder.getOrders();
				for (Order order: orders) {
					order.setPaymentStatus(PaymentStatus.COMPLETED);
					orderRepository.save(order);
					
				}
				paymentOrder.setStatus(PaymentOrderStatus.SUCCESS);
				paymentOrderRepository.save(paymentOrder);
				
				return true;
			}
			paymentOrder.setStatus(PaymentOrderStatus.FAILED);
			paymentOrderRepository.save(paymentOrder);
			return false;
		}
		return false;
	}

	@Override
	public PaymentLink createRazorpayPaymentLink(User user, Long amount, Long orderId) throws RazorpayException {
		amount=amount*100;
		try {
			RazorpayClient razorpayClient = new RazorpayClient(apiKey,apiSecret);
			JSONObject paymentLinkRequest = new JSONObject();
			paymentLinkRequest.put("amout",amount);
			paymentLinkRequest.put("currency", "INR");
			JSONObject customer = new JSONObject();
			customer.put("name", user.getFullName());
			customer.put("email", user.getEmail());
			paymentLinkRequest.put("customer", customer);
			
			JSONObject notify = new JSONObject();
			notify.put("email", true);
			paymentLinkRequest.put("callback_url", 
					"http://localhost:3000/payment-success/"+orderId);
			paymentLinkRequest.put("callback_method", "get");
			PaymentLink paymentLink = razorpayClient.paymentLink.create(paymentLinkRequest);
			
			String paymentLinkUrl=paymentLink.get("short_url");
			String paymentLinkId = paymentLink.get("id"); 
			
			return paymentLink;
		} catch (Exception e) {
			System.out.println(e.getMessage());
			throw new RazorpayException(e.getMessage());
		}
	}

	@Override
	public String createStripePaymentLink(User user, Long amount, Long orderId)throws StripeException {
		Stripe.apiKey = stripeSecretKey;
		SessionCreateParams params = SessionCreateParams.builder()
				.addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
				.setMode(SessionCreateParams.Mode.PAYMENT)
				.setSuccessUrl("http://localhost:3000/payment-success/"+orderId)
				.setCancelUrl("http://localhost:3000/payment-cancel")
				.addLineItem(SessionCreateParams.LineItem.builder()
						.setQuantity(1L)
						.setPriceData(SessionCreateParams.LineItem.PriceData.builder()
								.setCurrency("usd")
								.setUnitAmount(amount*100)
								.setProductData(
										SessionCreateParams
										.LineItem.PriceData.ProductData
										.builder().setName("zosh bazaar payment")
										.build()
										).build()
								).build()
						).build();
		Session session = Session.create(params);
		return session.getUrl();
	}

}
