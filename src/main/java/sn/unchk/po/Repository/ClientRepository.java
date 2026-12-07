package sn.unchk.po.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.unchk.po.Entity.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
