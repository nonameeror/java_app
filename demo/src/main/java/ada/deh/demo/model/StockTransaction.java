package ada.deh.demo.model;

/**
 * Kelas abstrak dasar untuk transaksi pergerakan stok (Inbound, Outbound, Adjustment).
 * Menerapkan prinsip OOP: Abstraction, Inheritance, dan Encapsulation.
 */
public abstract class StockTransaction extends BaseEntity {
    private String itemId;
    private String kodeBarang;
    private String namaBarang;
    private int jumlah;
    private int stokSebelum;
    private int stokSesudah;
    private String keterangan;
    private String tipeTransaksi;

    public StockTransaction() {
        super();
    }

    public StockTransaction(String itemId, String kodeBarang, String namaBarang,
                            int jumlah, int stokSebelum, int stokSesudah,
                            String keterangan, String tipeTransaksi) {
        super();
        this.itemId = itemId;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        setJumlah(jumlah);
        this.stokSebelum = stokSebelum;
        this.stokSesudah = stokSesudah;
        this.keterangan = keterangan;
        this.tipeTransaksi = tipeTransaksi;
    }

    /**
     * Polymorphic method: setiap jenis transaksi menentukan sendiri
     * bagaimana ia mengubah stok barang (positif untuk masuk, negatif untuk keluar).
     */
    public abstract int hitungPerubahanStok();

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah transaksi harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public int getStokSebelum() {
        return stokSebelum;
    }

    public void setStokSebelum(int stokSebelum) {
        this.stokSebelum = stokSebelum;
    }

    public int getStokSesudah() {
        return stokSesudah;
    }

    public void setStokSesudah(int stokSesudah) {
        this.stokSesudah = stokSesudah;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public String getTipeTransaksi() {
        return tipeTransaksi;
    }

    public void setTipeTransaksi(String tipeTransaksi) {
        this.tipeTransaksi = tipeTransaksi;
    }
}
