package com.moyo.oms.controller;

import com.moyo.oms.domain.Inventory;
import com.moyo.oms.domain.Price;
import com.moyo.oms.domain.Vendor;
import com.moyo.oms.dto.InventoryRequest;
import com.moyo.oms.dto.PriceRequest;
import com.moyo.oms.dto.VendorRequest;
import com.moyo.oms.repo.InventoryRepo;
import com.moyo.oms.repo.PriceRepo;
import com.moyo.oms.repo.VendorRepo;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/vendors"})
public class VendorController {
   private final VendorRepo vendorRepo;
   private final PriceRepo priceRepo;
   private final InventoryRepo inventoryRepo;

   public VendorController(VendorRepo vendorRepo, PriceRepo priceRepo, InventoryRepo inventoryRepo) {
      this.vendorRepo = vendorRepo;
      this.priceRepo = priceRepo;
      this.inventoryRepo = inventoryRepo;
   }

   @GetMapping
   public List<Vendor> listVendors() {
      return this.vendorRepo.findAll(Sort.by("name"));
   }

   @PostMapping
   public ResponseEntity<?> createVendor(@RequestBody @Valid VendorRequest req) {
      Vendor v = new Vendor();
      v.setName(req.name());
      v = (Vendor)this.vendorRepo.save(v);
      return ResponseEntity.created(URI.create("/api/vendors/" + String.valueOf(v.getId()))).body(v);
   }

   @PostMapping({"/{vendorId}/prices"})
   public ResponseEntity<?> setPrice(@PathVariable Long vendorId, @RequestBody @Valid PriceRequest req) {
      Vendor v = (Vendor)this.vendorRepo.findById(vendorId).orElseThrow();
      Price p = (Price)this.priceRepo.findByVendorAndProductCode(v, req.productCode()).orElseGet(() -> {
         Price newPrice = new Price();
         newPrice.setVendor(v);
         newPrice.setProductCode(req.productCode());
         return newPrice;
      });
      p.setUnitPrice(req.unitPrice());
      p.setCurrency(req.currency());
      return ResponseEntity.ok((Price)this.priceRepo.save(p));
   }

   @PostMapping({"/{vendorId}/inventory"})
   public ResponseEntity<?> setInventory(@PathVariable Long vendorId, @RequestBody @Valid InventoryRequest req) {
      Vendor v = (Vendor)this.vendorRepo.findById(vendorId).orElseThrow();
      Inventory inv = (Inventory)this.inventoryRepo.findByVendor_IdAndProductCode(vendorId, req.productCode()).orElseGet(() -> {
         Inventory newInv = new Inventory();
         newInv.setVendor(v);
         newInv.setProductCode(req.productCode());
         return newInv;
      });
      inv.setQuantity(req.quantity());
      return ResponseEntity.ok((Inventory)this.inventoryRepo.save(inv));
   }
}
