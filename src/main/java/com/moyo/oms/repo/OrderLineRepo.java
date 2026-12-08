package com.moyo.oms.repo;

import com.moyo.oms.domain.OrderLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderLineRepo extends JpaRepository<OrderLine, Long> {
}
