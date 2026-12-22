package ada.deh.demo.repository;

import ada.deh.demo.model.StockAdjustmentTransaction;

import java.util.List;

public interface StockAdjustmentRepository extends CrudRepository<StockAdjustmentTransaction, String> {
    List<StockAdjustmentTransaction> findByItemId(String itemId);
}
