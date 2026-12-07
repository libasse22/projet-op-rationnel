package sn.unchk.po.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.unchk.po.Entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsByClient_Id(Long clientId);
}
