package techgroup.techartifcat.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import techgroup.techartifcat.dto.order.OrderDetailsResponse;
import techgroup.techartifcat.dto.order.OrderRequestDto;
import techgroup.techartifcat.dto.order.UserOrderDetailsResponse;
import techgroup.techartifcat.entity.OrderEntity;
import techgroup.techartifcat.repository.OrderRepository;

import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    public OrderDetailsResponse saveProduct(OrderRequestDto orderRequestDto) {

        OrderEntity orderEntity = OrderEntity.builder()
                //.orderId(orderRequestDto.getOrderId())
                .productName(orderRequestDto.getProductName())
                .quantity(orderRequestDto.getQuantity())
                .price(orderRequestDto.getPrice())
                .quantity(orderRequestDto.getQuantity())
                .build();

        OrderEntity orderEntityResponse = orderRepository.save(orderEntity);

        return OrderDetailsResponse.builder()
                .orderId(orderEntityResponse.getOrderId())
                .productName(orderEntityResponse.getProductName())
                .quantity(orderEntityResponse.getQuantity())
                .price(orderEntityResponse.getPrice())
                .build();
    }

    public OrderDetailsResponse getOrderDetailsByOrderId(Long orderId) {
        OrderEntity orderEntityResponse = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        return OrderDetailsResponse.builder()
                .orderId(orderEntityResponse.getOrderId())
                .productName(orderEntityResponse.getProductName())
                .quantity(orderEntityResponse.getQuantity())
                .price(orderEntityResponse.getPrice())
                .build();
    }

    public List<OrderDetailsResponse> getAllOrderDetails() {
        List<OrderEntity> orderEntities = orderRepository.findAll();

        return orderEntities.stream()
                .map(orderEntity -> OrderDetailsResponse.builder()
                        .orderId(orderEntity.getOrderId())
                        .productName(orderEntity.getProductName())
                        .quantity(orderEntity.getQuantity())
                        .price(orderEntity.getPrice())
                        .build())
                .toList();
    }
}
