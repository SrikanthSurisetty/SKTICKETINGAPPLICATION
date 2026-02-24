package com.skTravels.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skTravels.entity.BusSeat;

@Repository
public interface BusSeatRepository extends JpaRepository<BusSeat, Long> {

    List<BusSeat> findByBusId(Long busId);
}
