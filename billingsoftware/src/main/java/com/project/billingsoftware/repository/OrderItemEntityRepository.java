package com.project.billingsoftware.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.billingsoftware.entity.OrderItemEntity;

public interface OrderItemEntityRepository extends JpaRepository<OrderItemEntity, Long> {
}
