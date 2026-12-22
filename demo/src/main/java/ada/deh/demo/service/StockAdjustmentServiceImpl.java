package ada.deh.demo.service;

import ada.deh.demo.model.Item;
import ada.deh.demo.model.StockAdjustmentTransaction;
import ada.deh.demo.repository.StockAdjustmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StockAdjustmentServiceImpl implements StockAdjustmentService {

    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final ItemService itemService;

    public StockAdjustmentServiceImpl(StockAdjustmentRepository stockAdjustmentRepository,
                                      ItemService itemService) {
        this.stockAdjustmentRepository = stockAdjustmentRepository;
        this.itemService = itemService;
    }

    @Override
    public StockAdjustmentTransaction sesuaikanStok(String itemId, int stokFisik, String alasan, String keterangan) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("ID barang wajib diisi.");
        }
        if (stokFisik < 0) {
            throw new IllegalArgumentException("Stok fisik tidak boleh kurang dari 0.");
        }

        String normalizedItemId = itemId.trim();
        Item item = itemService.findById(normalizedItemId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Barang dengan ID '" + normalizedItemId + "' tidak ditemukan."));

        int stokSebelum = item.getStok();
        StockAdjustmentTransaction transaction = new StockAdjustmentTransaction(
                item.getId(),
                item.getKodeBarang(),
                item.getNamaBarang(),
                stokSebelum,
                stokFisik,
                normalizeOptional(alasan),
                normalizeOptional(keterangan)
        );

        // Polymorphic call: mengembalikan selisih positif atau negatif
        Item updatedItem = itemService.updateStock(item.getId(), transaction.hitungPerubahanStok());
        transaction.setStokSesudah(updatedItem.getStok());

        return stockAdjustmentRepository.save(transaction);
    }

    @Override
    public List<StockAdjustmentTransaction> findAll() {
        return stockAdjustmentRepository.findAll();
    }

    @Override
    public List<StockAdjustmentTransaction> findByItemId(String itemId) {
        return stockAdjustmentRepository.findByItemId(itemId);
    }

    @Override
    public Optional<StockAdjustmentTransaction> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return stockAdjustmentRepository.findById(id.trim());
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
