package com.moyo.oms.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
   @GetMapping({"/"})
   public String home() {
      return "\ud83d\ude80 OMS API is running. Try POST /api/events/order-created";
   }
}
