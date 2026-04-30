package techgroup.techartifcat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import techgroup.techartifcat.entity.OrderEntity;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

}
