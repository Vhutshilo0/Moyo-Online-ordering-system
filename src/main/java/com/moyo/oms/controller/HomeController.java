package com.moyo.oms.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
   // "/" now serves the web UI from static/index.html; this is a plain API health check.
   @GetMapping({"/api"})
   public String home() {
      return "OMS API is running. Try POST /api/order-events";
   }
}
