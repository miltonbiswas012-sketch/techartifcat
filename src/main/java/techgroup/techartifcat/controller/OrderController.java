package techgroup.techartifcat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import techgroup.techartifcat.dto.LoginRequestDto;
import techgroup.techartifcat.dto.order.OrderDetailsResponse;
import techgroup.techartifcat.dto.order.OrderRequestDto;
import techgroup.techartifcat.dto.order.UserOrderDetailsResponse;
import techgroup.techartifcat.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/addproduct")
    public ResponseEntity<OrderDetailsResponse> addProduct(@RequestBody OrderRequestDto orderRequestDto) {
        return ResponseEntity.ok(orderService.saveProduct(orderRequestDto));
    }

    // get order details by order id
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailsResponse> getOrderDetailsByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderDetailsByOrderId(orderId));
    }

    // get all order details
    @GetMapping("/allorders")
    public ResponseEntity<List<OrderDetailsResponse>> getAllOrderDetails() {
        return ResponseEntity.ok(orderService.getAllOrderDetails());
    }
}
