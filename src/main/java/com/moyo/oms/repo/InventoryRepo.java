package com.moyo.oms.repo;

import com.moyo.oms.domain.Inventory;
import com.moyo.oms.domain.Vendor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryRepo extends JpaRepository<Inventory, Long> {
   @Query("SELECT i FROM Inventory i WHERE i.productCode = :productCode AND i.quantity >= :quantity")
   Optional<Inventory> findVendorWithAvailableProduct(@Param("productCode") String productCode, @Param("quantity") Integer quantity);

   Optional<Inventory> findByVendor_IdAndProductCode(Long vendorId, String productCode);

   @Modifying
   @Query("UPDATE Inventory i SET i.quantity = i.quantity - :qty WHERE i.vendor.id = :vendorId AND i.productCode = :productCode AND i.quantity >= :qty")
   int decrementInventory(@Param("vendorId") Long vendorId, @Param("productCode") String productCode, @Param("qty") int qty);

   Optional<Vendor> findByVendorAndProductCode(Vendor v, String productCode);
}
