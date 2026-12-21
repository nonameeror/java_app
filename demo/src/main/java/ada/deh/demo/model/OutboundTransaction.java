package ada.deh.demo.model;

/**
 * Representasi transaksi barang keluar (Outbound).
 * Mewarisi StockTransaction dan menambah atribut penerima.
 */
public class OutboundTransaction extends StockTransaction {
    public static final String TIPE_OUTBOUND = "OUTBOUND";

    private String penerima;

    public OutboundTransaction() {
        super();
        setTipeTransaksi(TIPE_OUTBOUND);
    }

    public OutboundTransaction(String itemId, String kodeBarang, String namaBarang,
                               int jumlah, int stokSebelum, int stokSesudah,
                               String penerima, String keterangan) {
        super(itemId, kodeBarang, namaBarang, jumlah, stokSebelum, stokSesudah, keterangan, TIPE_OUTBOUND);
        this.penerima = penerima;
    }

    @Override
    public int hitungPerubahanStok() {
        return -getJumlah();
    }

    public String getPenerima() {
        return penerima;
    }

    public void setPenerima(String penerima) {
        this.penerima = penerima;
    }
}
