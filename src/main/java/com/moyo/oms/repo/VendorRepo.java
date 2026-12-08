package com.moyo.oms.repo;

import com.moyo.oms.domain.Vendor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepo extends JpaRepository<Vendor, Long> {
   Optional<Vendor> findByName(String name);
}
