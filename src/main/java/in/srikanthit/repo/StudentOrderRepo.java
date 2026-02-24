package in.srikanthit.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import in.srikanthit.dto.StudentOrder;

@Repository
public interface StudentOrderRepo extends JpaRepository<StudentOrder, Integer>{
	
	public StudentOrder findByRazorpayOrderId(String OrderId);

}
