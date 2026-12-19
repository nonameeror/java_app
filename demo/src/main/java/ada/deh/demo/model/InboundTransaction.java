package ada.deh.demo.model;

/**
 * Representasi transaksi barang masuk (Inbound).
 * Mewarisi StockTransaction dan menambah atribut supplier.
 */
public class InboundTransaction extends StockTransaction {
    public static final String TIPE_INBOUND = "INBOUND";

    private String supplier;

    // Wajib ada untuk deserialisasi JSON Jackson.
    public InboundTransaction() {
        super();
        setTipeTransaksi(TIPE_INBOUND);
    }

    public InboundTransaction(String itemId, String kodeBarang, String namaBarang,
                              int jumlah, int stokSebelum, int stokSesudah,
                              String supplier, String keterangan) {
        super(itemId, kodeBarang, namaBarang, jumlah, stokSebelum, stokSesudah, keterangan, TIPE_INBOUND);
        this.supplier = supplier;
    }

    @Override
    public int hitungPerubahanStok() {
        return getJumlah();
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }
}
