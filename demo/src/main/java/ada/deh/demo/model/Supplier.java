package ada.deh.demo.model;

/**
 * Representasi Master Data Supplier.
 * Mewarisi BaseEntity (id, createdAt, updatedAt).
 */
public class Supplier extends BaseEntity {
    private String kodeSupplier;
    private String namaSupplier;
    private String kontak;
    private String alamat;

    public Supplier() {
        super();
    }

    public Supplier(String kodeSupplier, String namaSupplier, String kontak, String alamat) {
        super();
        this.kodeSupplier = kodeSupplier;
        this.namaSupplier = namaSupplier;
        this.kontak = kontak;
        this.alamat = alamat;
    }

    public String getKodeSupplier() {
        return kodeSupplier;
    }

    public void setKodeSupplier(String kodeSupplier) {
        this.kodeSupplier = kodeSupplier;
    }

    public String getNamaSupplier() {
        return namaSupplier;
    }

    public void setNamaSupplier(String namaSupplier) {
        this.namaSupplier = namaSupplier;
    }

    public String getKontak() {
        return kontak;
    }

    public void setKontak(String kontak) {
        this.kontak = kontak;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}
