package ada.deh.demo.repository;

import ada.deh.demo.model.Item;

import java.util.Optional;

public interface ItemRepository extends CrudRepository<Item, String> {
    Optional<Item> findByKodeBarang(String kodeBarang);
}
