package sn.unchk.po.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.unchk.po.Entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
