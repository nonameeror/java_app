package ada.deh.demo.service;

import ada.deh.demo.model.Item;
import ada.deh.demo.model.OutboundTransaction;
import ada.deh.demo.repository.OutboundTransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OutboundTransactionServiceImpl implements OutboundTransactionService {

    private final OutboundTransactionRepository outboundTransactionRepository;
    private final ItemService itemService;

    public OutboundTransactionServiceImpl(OutboundTransactionRepository outboundTransactionRepository,
                                          ItemService itemService) {
        this.outboundTransactionRepository = outboundTransactionRepository;
        this.itemService = itemService;
    }

    @Override
    public OutboundTransaction catatBarangKeluar(String itemId, int jumlah, String penerima, String keterangan) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("ID barang wajib diisi.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang keluar harus lebih dari 0.");
        }

        String normalizedItemId = itemId.trim();
        Item item = itemService.findById(normalizedItemId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Barang dengan ID '" + normalizedItemId + "' tidak ditemukan."));

        int stokSebelum = item.getStok();
        OutboundTransaction transaction = new OutboundTransaction(
                item.getId(),
                item.getKodeBarang(),
                item.getNamaBarang(),
                jumlah,
                stokSebelum,
                stokSebelum,
                normalizeOptional(penerima),
                normalizeOptional(keterangan)
        );

        Item updatedItem = itemService.updateStock(item.getId(), transaction.hitungPerubahanStok());
        transaction.setStokSesudah(updatedItem.getStok());

        return outboundTransactionRepository.save(transaction);
    }

    @Override
    public List<OutboundTransaction> findAll() {
        return outboundTransactionRepository.findAll();
    }

    @Override
    public List<OutboundTransaction> findByItemId(String itemId) {
        return outboundTransactionRepository.findByItemId(itemId);
    }

    @Override
    public Optional<OutboundTransaction> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return outboundTransactionRepository.findById(id.trim());
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
