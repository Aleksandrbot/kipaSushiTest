package com.kipasushi.model;

import com.kipasushi.util.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//Хранит информацию о клиенте, адресе, итоговой сумме и статусе заказа.

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String clientName;

    @Column(nullable = false)
    private String clientPhone;

    @Column(nullable = false)
    private String deliveryAddress;

    private String comment;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalSum;

    @Column(nullable = false)
    private String deliveryType; // DELIVERY или PICKUP

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    //связь с OrderItem (OneToMany):
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Column(unique = true, nullable = false)
    private String orderNumber;

    @Transient
    public int getStatusOrder() {
        return status != null ? status.getOrder() : 0;
    }
}
