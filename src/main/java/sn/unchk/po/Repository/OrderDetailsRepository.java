package sn.unchk.po.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.unchk.po.Entity.OrderDetails;

public interface OrderDetailsRepository extends JpaRepository<OrderDetails, Long> {
    boolean existsByOrder_Id(Long orderId);

    boolean existsByProduct_Id(Long productId);
}
