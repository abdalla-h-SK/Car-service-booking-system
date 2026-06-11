package com.cars.car_service_booking_system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/booking")
    public String booking() {
        return "booking";
    }

    @GetMapping("/my-bookings")
    public String myBookings() {
        return "my-bookings";
    }

    @GetMapping("/mechanic")
    public String mechanicPanel() {
        return "mechanic-panel";
    }

    @GetMapping("/admin")
    public String adminPanel() {
        return "admin-panel";
    }
}