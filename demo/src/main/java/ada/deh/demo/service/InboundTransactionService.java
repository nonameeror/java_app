package ada.deh.demo.service;

import ada.deh.demo.model.InboundTransaction;

import java.util.List;
import java.util.Optional;

public interface InboundTransactionService {
    InboundTransaction catatBarangMasuk(String itemId, int jumlah, String supplier, String keterangan);
    List<InboundTransaction> findAll();
    List<InboundTransaction> findByItemId(String itemId);
    Optional<InboundTransaction> findById(String id);
}
