package ada.deh.demo.model;

/**
 * Representasi transaksi penyesuaian stok (Stock Opname / Adjustment).
 * Mewarisi StockTransaction dan menerapkan polimorfisme untuk selisih positif maupun negatif.
 */
public class StockAdjustmentTransaction extends StockTransaction {
    public static final String TIPE_ADJUSTMENT = "ADJUSTMENT";

    private String alasan;

    public StockAdjustmentTransaction() {
        super();
        setTipeTransaksi(TIPE_ADJUSTMENT);
    }

    public StockAdjustmentTransaction(String itemId, String kodeBarang, String namaBarang,
                                      int stokSebelum, int stokSesudah,
                                      String alasan, String keterangan) {
        super(itemId, kodeBarang, namaBarang,
                hitungJumlahAbsolut(stokSebelum, stokSesudah),
                stokSebelum, stokSesudah, keterangan, TIPE_ADJUSTMENT);
        this.alasan = alasan;
    }

    private static int hitungJumlahAbsolut(int stokSebelum, int stokSesudah) {
        if (stokSesudah < 0) {
            throw new IllegalArgumentException("Stok fisik tidak boleh kurang dari 0.");
        }
        int selisih = stokSesudah - stokSebelum;
        if (selisih == 0) {
            throw new IllegalArgumentException("Tidak ada selisih stok untuk disesuaikan.");
        }
        return Math.abs(selisih);
    }

    @Override
    public int hitungPerubahanStok() {
        return getStokSesudah() - getStokSebelum();
    }

    public String getAlasan() {
        return alasan;
    }

    public void setAlasan(String alasan) {
        this.alasan = alasan;
    }
}
