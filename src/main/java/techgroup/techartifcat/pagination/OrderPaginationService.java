package techgroup.techartifcat.pagination;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import techgroup.techartifcat.customfunctionalinterface.EmployeePredicateService;
import techgroup.techartifcat.dto.paginationdto.Cursor;
import techgroup.techartifcat.dto.paginationdto.KeysetResponse;
import techgroup.techartifcat.entity.OrderEntity;

import java.util.List;

@Service
public class OrderPaginationService {
    @Autowired
    private OrderPaginationRepository orderPaginationRepository;
    @Autowired
    EmployeePredicateService employeePredicateService;

    private static final int DEFAULT_PAGE_SIZE = 5;

    // 🔹 OFFSET Pagination + Sorting + Filtering
    public Page<OrderEntity> getOrders(int page, int size, String sortBy, String direction, String productName) {

        employeePredicateService.filterEmployeesByName();

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        if (productName != null && !productName.isEmpty()) {
            return orderPaginationRepository.findByProductNameContainingIgnoreCase(productName, pageable);
        }
        return orderPaginationRepository.findAll(pageable);
    }

    // 🔥 Keyset Pagination (Cursor-based)
    public KeysetResponse<OrderEntity> getOrdersByCursor(String cursor) {

        Double lastPrice = null;
        Long lastId = null;

        if (cursor != null) {
            Cursor decoded = CursorUtil.decode(cursor);
            lastPrice = decoded.getLastPrice();
            lastId = decoded.getLastId();
        }

        Pageable pageable = PageRequest.of(0, DEFAULT_PAGE_SIZE);

        List<OrderEntity> orders = orderPaginationRepository.findNextPage(lastPrice, lastId, pageable);

        String nextCursor = null;

        if (!orders.isEmpty()) {
            OrderEntity last = orders.get(orders.size() - 1);

            Cursor next = new Cursor(last.getPrice(), last.getOrderId());
            nextCursor = CursorUtil.encode(next);
        }

        return new KeysetResponse<>(orders, nextCursor);
    }

    // Example of Slice-based Pagination (Spring Data)
    public Slice<OrderEntity> getAllOrdersSlice(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return orderPaginationRepository.findAllSlice(pageable);
    }

    public Slice<OrderEntity> searchOrdersByProductSlice(String productName, int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return orderPaginationRepository.findSliceByProductName(productName, pageable);
    }

}
