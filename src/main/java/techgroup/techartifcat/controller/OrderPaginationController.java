package techgroup.techartifcat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import techgroup.techartifcat.dto.paginationdto.KeysetResponse;
import techgroup.techartifcat.entity.OrderEntity;
import techgroup.techartifcat.pagination.OrderPaginationService;

@RestController
@RequestMapping("/orderpagination")
public class OrderPaginationController {

    @Autowired
    private OrderPaginationService orderPaginationService;

    @GetMapping("/offset")
    public Page<OrderEntity> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "orderId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String productName
    ) {
        return orderPaginationService.getOrders(page, size, sortBy, direction, productName);
    }

    // 🔥 Keyset Pagination API
    @GetMapping("/cursor")
    public KeysetResponse<OrderEntity> getOrdersByCursor(
            @RequestParam(required = false) String cursor
    ) {
        return orderPaginationService.getOrdersByCursor(cursor);
    }
}
