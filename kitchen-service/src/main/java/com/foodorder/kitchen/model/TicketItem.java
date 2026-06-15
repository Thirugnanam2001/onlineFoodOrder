package com.foodorder.kitchen.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ticket_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private KitchenTicket ticket;

    @Column(name = "menu_item_id", length = 36, nullable = false)
    private String menuItemId;

    @Column(nullable = false)
    private Integer quantity;
}
