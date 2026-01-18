public class BarangHilang extends Barang {
    private String ciriCiri;

    public BarangHilang(String nama, String lokasi, String tanggal, String ciriCiri) {
        super(nama, lokasi, tanggal);
        this.ciriCiri = ciriCiri;
    }

    @Override
    public String getStatusInfo() {
        return "[DICARI] Ciri: " + ciriCiri;
    }

    public void setCiriCiri(String ciriCiri) { this.ciriCiri = ciriCiri; }
    public String getCiriCiri() { return ciriCiri; }
}