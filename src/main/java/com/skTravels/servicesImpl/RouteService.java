package com.skTravels.servicesImpl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.skTravels.entity.Route;
import com.skTravels.repository.RouteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;

    // ADMIN create route
    public Route createRoute(Route route) {

        if (routeRepository.existsBySourceAndDestination(
                route.getSource(),
                route.getDestination())) {

            throw new RuntimeException("Route already exists");
        }

        return routeRepository.save(route);
    }

    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    public void deactivateRoute(Long id) {

        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));

        route.setActive(false);
        routeRepository.save(route);
    }
}