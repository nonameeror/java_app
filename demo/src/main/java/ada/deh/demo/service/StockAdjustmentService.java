package ada.deh.demo.service;

import ada.deh.demo.model.StockAdjustmentTransaction;

import java.util.List;
import java.util.Optional;

public interface StockAdjustmentService {
    StockAdjustmentTransaction sesuaikanStok(String itemId, int stokFisik, String alasan, String keterangan);
    List<StockAdjustmentTransaction> findAll();
    List<StockAdjustmentTransaction> findByItemId(String itemId);
    Optional<StockAdjustmentTransaction> findById(String id);
}
