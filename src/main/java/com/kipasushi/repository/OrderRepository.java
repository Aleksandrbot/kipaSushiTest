package com.kipasushi.repository;

import com.kipasushi.model.Order;
import com.kipasushi.util.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Order findTopByOrderByIdDesc();

    Page<Order> findAll(Pageable pageable);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    // Сортировка по статусу по возрастанию (НОВЫЙ → ОТМЕНЕН)
    @Query("SELECT o FROM Order o ORDER BY " +
            "CASE o.status " +
            "WHEN 'НОВЫЙ' THEN 1 " +
            "WHEN 'ПРИНЯТ' THEN 2 " +
            "WHEN 'ГОТОВИТСЯ' THEN 3 " +
            "WHEN 'В_ДОСТАВКЕ' THEN 4 " +
            "WHEN 'ВЫПОЛНЕН' THEN 5 " +
            "WHEN 'ОТМЕНЕН' THEN 6 " +
            "ELSE 7 END ASC")
    Page<Order> findAllOrderByStatusAsc(Pageable pageable);

    // Сортировка по статусу по убыванию (ОТМЕНЕН → НОВЫЙ)
    @Query("SELECT o FROM Order o ORDER BY " +
            "CASE o.status " +
            "WHEN 'НОВЫЙ' THEN 1 " +
            "WHEN 'ПРИНЯТ' THEN 2 " +
            "WHEN 'ГОТОВИТСЯ' THEN 3 " +
            "WHEN 'В_ДОСТАВКЕ' THEN 4 " +
            "WHEN 'ВЫПОЛНЕН' THEN 5 " +
            "WHEN 'ОТМЕНЕН' THEN 6 " +
            "ELSE 7 END DESC")
    Page<Order> findAllOrderByStatusDesc(Pageable pageable);
}