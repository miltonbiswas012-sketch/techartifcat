package techgroup.techartifcat.pagination;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import techgroup.techartifcat.entity.OrderEntity;

import java.util.List;

@Repository
public interface OrderPaginationRepository extends JpaRepository<OrderEntity, Long> {

    // Pagination + Sorting (default)
    Page<OrderEntity> findAll(Pageable pageable);

    // Filtering + Pagination
    Page<OrderEntity> findByProductNameContainingIgnoreCase(
            String productName,
            Pageable pageable
    );

    // Keyset Pagination (advanced)
    @Query("""
        SELECT o FROM OrderEntity o
        WHERE (:lastPrice IS NULL OR
              (o.price < :lastPrice OR
              (o.price = :lastPrice AND o.orderId < :lastId)))
        ORDER BY o.price DESC, o.orderId DESC
    """)
    List<OrderEntity> findNextPage(
            @Param("lastPrice") Double lastPrice,
            @Param("lastId") Long lastId,
            Pageable pageable
    );

    // Example of Slice-based Pagination (Spring Data)

    @Query("SELECT o FROM OrderEntity o")
    Slice<OrderEntity> findAllSlice(Pageable pageable);

    Slice<OrderEntity> findSliceByProductName(
            String productName,
            Pageable pageable
    );
}


