package ada.deh.demo.model;

public class Item extends BaseEntity {
    private String kodeBarang;
    private String namaBarang;
    private String categoryId;
    private String rackId;
    private int stok;
    private int minStok;
    private String satuan;

    // Wajib ada untuk deserialisasi JSON Jackson.
    // Nilai -1 menandai field stok yang tidak dikirim saat pembaruan parsial.
    public Item() {
        super();
        this.stok = -1;
        this.minStok = -1;
    }

    public Item(String kodeBarang, String namaBarang, String categoryId,
                String rackId, int stok, int minStok, String satuan) {
        super();
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.categoryId = categoryId;
        this.rackId = rackId;
        setStok(stok);
        setMinStok(minStok);
        this.satuan = satuan;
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

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getRackId() {
        return rackId;
    }

    public void setRackId(String rackId) {
        this.rackId = rackId;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok barang tidak boleh kurang dari 0.");
        }
        this.stok = stok;
    }

    public int getMinStok() {
        return minStok;
    }

    public void setMinStok(int minStok) {
        if (minStok < 0) {
            throw new IllegalArgumentException("Minimum stok tidak boleh kurang dari 0.");
        }
        this.minStok = minStok;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }
}
