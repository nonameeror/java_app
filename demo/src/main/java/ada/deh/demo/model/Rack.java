package ada.deh.demo.model;

public class Rack extends BaseEntity {
    private String kodeRak;
    private String keterangan;

    public Rack() {
        super();
    }

    public Rack(String kodeRak, String keterangan) {
        super();
        this.kodeRak = kodeRak;
        this.keterangan = keterangan;
    }

    public String getKodeRak() { return kodeRak; }
    public void setKodeRak(String kodeRak) { this.kodeRak = kodeRak; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}