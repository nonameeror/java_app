package ada.deh.demo.model;

public class Category extends BaseEntity {
    private String namaKategori;

    public Category() {
        super();
    }

    public Category(String namaKategori) {
        super();
        this.namaKategori = namaKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }
}
