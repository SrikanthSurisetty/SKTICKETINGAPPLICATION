package com.skTravels.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skTravels.entity.Route;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    boolean existsBySourceAndDestination(String source, String destination);
}