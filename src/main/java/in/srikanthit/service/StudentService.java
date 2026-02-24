package in.srikanthit.service;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import in.srikanthit.dto.StudentOrder;
import in.srikanthit.repo.StudentOrderRepo;


@Service
public class StudentService {

	@Autowired
	private StudentOrderRepo studentRepo;
	
	@Value("${razorpay.key.id}")
	private String razorPayKey;
	
	@Value("${razorpay.secret.key}")
	private String razorPaySecret;
	
	private RazorpayClient client;
	
	public StudentOrder createOrder(StudentOrder studentorder) throws RazorpayException {

	    if (studentorder.getAmount() == null) {
	        throw new IllegalArgumentException("Amount is null in request payload");
	    }

	    JSONObject orderReq = new JSONObject();
	    orderReq.put("amount", studentorder.getAmount().longValue()*100); 
	    orderReq.put("currency", "INR"); 
	    orderReq.put("receipt", studentorder.getEmail());

	    this.client = new RazorpayClient(razorPayKey, razorPaySecret);

	    // Create order on Razorpay
	    Order razorPayOrder = client.orders.create(orderReq);

	    System.out.println(razorPayOrder);

	    studentorder.setRazorpayOrderId(razorPayOrder.get("id"));
	    studentorder.setOrderStatus(razorPayOrder.get("status"));

	    studentRepo.save(studentorder);

	    return studentorder;
	}
	
	public StudentOrder updateOrder(Map<String , String> responsePayLoad) {
	    
	    String razorpayOrderId = responsePayLoad.get("razorpay_order_id");  

	    if (razorpayOrderId == null) {
	        throw new IllegalArgumentException("Missing razorpay_order_id in the callback payload");
	    }

	    StudentOrder order = studentRepo.findByRazorpayOrderId(razorpayOrderId);

	    if (order == null) {
	        throw new IllegalArgumentException("Order not found for Razorpay order ID: " + razorpayOrderId);
	    }

	    order.setOrderStatus("PAYMENT_COMPLETED");

	    StudentOrder updatedOrder = studentRepo.save(order);

	    return updatedOrder;
	}

}
