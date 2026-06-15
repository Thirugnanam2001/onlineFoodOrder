package com.foodorder.kitchen.repository;

import com.foodorder.kitchen.model.KitchenTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KitchenTicketRepository extends JpaRepository<KitchenTicket, String> {
    Optional<KitchenTicket> findByOrderId(String orderId);
}
