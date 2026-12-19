package ada.deh.demo.service;

import ada.deh.demo.model.InboundTransaction;
import ada.deh.demo.model.Item;
import ada.deh.demo.repository.InboundTransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InboundTransactionServiceImpl implements InboundTransactionService {

    private final InboundTransactionRepository inboundTransactionRepository;
    private final ItemService itemService;

    public InboundTransactionServiceImpl(InboundTransactionRepository inboundTransactionRepository,
                                         ItemService itemService) {
        this.inboundTransactionRepository = inboundTransactionRepository;
        this.itemService = itemService;
    }

    @Override
    public InboundTransaction catatBarangMasuk(String itemId, int jumlah, String supplier, String keterangan) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("ID barang wajib diisi.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang masuk harus lebih dari 0.");
        }

        String normalizedItemId = itemId.trim();
        Item item = itemService.findById(normalizedItemId)
                .orElseThrow(() -> new IllegalArgumentException("Barang dengan ID '" + normalizedItemId + "' tidak ditemukan."));

        int stokSebelum = item.getStok();
        InboundTransaction transaction = new InboundTransaction(
                item.getId(),
                item.getKodeBarang(),
                item.getNamaBarang(),
                jumlah,
                stokSebelum,
                stokSebelum,
                normalizeOptional(supplier),
                normalizeOptional(keterangan)
        );

        // Polymorphic call: InboundTransaction.hitungPerubahanStok() mengembalikan nilai positif
        Item updatedItem = itemService.updateStock(item.getId(), transaction.hitungPerubahanStok());
        transaction.setStokSesudah(updatedItem.getStok());

        return inboundTransactionRepository.save(transaction);
    }

    @Override
    public List<InboundTransaction> findAll() {
        return inboundTransactionRepository.findAll();
    }

    @Override
    public List<InboundTransaction> findByItemId(String itemId) {
        return inboundTransactionRepository.findByItemId(itemId);
    }

    @Override
    public Optional<InboundTransaction> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return inboundTransactionRepository.findById(id.trim());
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
