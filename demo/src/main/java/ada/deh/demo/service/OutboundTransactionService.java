package ada.deh.demo.service;

import ada.deh.demo.model.OutboundTransaction;

import java.util.List;
import java.util.Optional;

public interface OutboundTransactionService {
    OutboundTransaction catatBarangKeluar(String itemId, int jumlah, String penerima, String keterangan);
    List<OutboundTransaction> findAll();
    List<OutboundTransaction> findByItemId(String itemId);
    Optional<OutboundTransaction> findById(String id);
}
