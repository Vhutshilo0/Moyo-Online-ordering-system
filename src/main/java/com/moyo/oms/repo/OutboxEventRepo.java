package com.moyo.oms.repo;

import com.moyo.oms.domain.OutboxEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepo extends JpaRepository<OutboxEvent, Long> {
   List<OutboxEvent> findTop50ByStatusOrderByCreatedAtAsc(String status);
}
