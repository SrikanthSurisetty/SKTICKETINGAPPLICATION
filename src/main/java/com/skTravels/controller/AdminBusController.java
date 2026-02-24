package com.skTravels.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skTravels.entity.Bus;
import com.skTravels.servicesImpl.BusService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/buses")
@RequiredArgsConstructor
public class AdminBusController {

    private final BusService busService;

    // CREATE BUS
    @PostMapping("/create")
    public ResponseEntity<Bus> createBus(@RequestBody Bus bus) {
        return ResponseEntity.ok(busService.createBus(bus));
    }

    // GET ALL BUSES
    @GetMapping
    public ResponseEntity<List<Bus>> getAll() {
        return ResponseEntity.ok(busService.getAllBuses());
    }

    // DEACTIVATE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deactivate(@PathVariable Long id) {
        busService.deactivateBus(id);
        return ResponseEntity.ok("Bus deactivated");
    }
}