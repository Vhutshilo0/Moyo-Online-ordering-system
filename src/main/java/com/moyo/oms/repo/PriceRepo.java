package com.moyo.oms.repo;

import com.moyo.oms.domain.Price;
import com.moyo.oms.domain.Vendor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceRepo extends JpaRepository<Price, Long> {
   Optional<Price> findByVendorAndProductCode(Vendor vendor, String productCode);

   List<Price> findByProductCode(String productCode);
}
