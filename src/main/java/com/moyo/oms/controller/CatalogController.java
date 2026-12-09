package com.moyo.oms.controller;

import com.moyo.oms.domain.Inventory;
import com.moyo.oms.domain.Price;
import com.moyo.oms.repo.InventoryRepo;
import com.moyo.oms.repo.PriceRepo;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read-only listings of stock and prices across all vendors. */
@RestController
@RequestMapping({"/api"})
public class CatalogController {
   private final InventoryRepo inventoryRepo;
   private final PriceRepo priceRepo;

   public CatalogController(InventoryRepo inventoryRepo, PriceRepo priceRepo) {
      this.inventoryRepo = inventoryRepo;
      this.priceRepo = priceRepo;
   }

   @GetMapping({"/inventory"})
   public List<Inventory> inventory() {
      return this.inventoryRepo.findAll(Sort.by("productCode", "id"));
   }

   @GetMapping({"/prices"})
   public List<Price> prices() {
      return this.priceRepo.findAll(Sort.by("productCode", "id"));
   }
}
