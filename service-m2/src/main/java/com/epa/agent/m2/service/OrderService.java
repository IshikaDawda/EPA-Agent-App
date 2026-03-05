package com.epa.agent.m2.service;

import com.epa.agent.m2.model.Order;
import com.epa.agent.m2.model.Order.OrderStatus;
import com.epa.agent.m2.repository.OrderRepository;
import com.epa.agent.m2.util.LatencySimulator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private LatencySimulator latencySimulator;

    public List<Order> getAllOrders() {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();
        return orderRepository.findById(id);
    }

    public Optional<Order> getOrderByOrderNumber(String orderNumber) {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();
        return orderRepository.findByOrderNumber(orderNumber);
    }

    @Transactional
    public Order createOrder(Order order) {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrder(Long id, Order orderDetails) {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setCustomerName(orderDetails.getCustomerName());
        order.setCustomerEmail(orderDetails.getCustomerEmail());
        order.setAmount(orderDetails.getAmount());
        order.setStatus(orderDetails.getStatus());

        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrderStatus(Long id, OrderStatus status) {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        latencySimulator.simulateLatency();
        orderRepository.deleteById(id);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();
        return orderRepository.findByStatus(status);
    }

    public List<Order> getOrdersByCustomerEmail(String email) {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();
        return orderRepository.findByCustomerEmailIgnoreCase(email);
    }

    public List<Order> getOrdersBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        latencySimulator.simulateLatency();
        latencySimulator.simulateDatabaseLatency();
        return orderRepository.findOrdersBetweenDates(startDate, endDate);
    }

    public String getLatencyStatus() {
        return latencySimulator.getLatencyStatus();
    }
}
