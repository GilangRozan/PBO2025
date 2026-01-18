import java.io.Serializable;

public abstract class Barang implements Serializable {
    private String nama;
    private String lokasi;
    private String tanggal;

    public Barang(String nama, String lokasi, String tanggal) {
        this.nama = nama;
        this.lokasi = lokasi;
        this.tanggal = tanggal;
    }

    public abstract String getStatusInfo();

    public String getNama() { return nama; }
    public String getLokasi() { return lokasi; }
    public String getTanggal() { return tanggal; }

    public void setNama(String nama) { this.nama = nama; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
}