package com.moyo.oms.repo;

import com.moyo.oms.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderHeaderRepo extends JpaRepository<Order, Long> {
   boolean existsByExternalOrderId(String externalOrderId);
}
