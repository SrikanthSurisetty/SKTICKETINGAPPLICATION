package in.srikanthit.dto;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name="student_order")
public class StudentOrder {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private  Integer orderId;
	private String  name;
	private String  email;
	private Long    phno;
	private String  course;
	@Column(name="amount",nullable=false)
	private Integer  amount;
	private String  orderStatus;
	private String razorpayOrderId;
}
