public class BarangTemuan extends Barang {
    private String namaPenemu;

    public BarangTemuan(String nama, String lokasi, String tanggal, String namaPenemu) {
        super(nama, lokasi, tanggal);
        this.namaPenemu = namaPenemu;
    }

    @Override
    public String getStatusInfo() {
        return "[AMAN] Penemu: " + namaPenemu;
    }

    public void setNamaPenemu(String namaPenemu) { this.namaPenemu = namaPenemu; }
    public String getNamaPenemu() { return namaPenemu; }
}