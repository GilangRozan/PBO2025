import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class AplikasiUtama extends JFrame {
  private JTextField inputNama, inputLokasi, inputTanggal, inputExtra, inputCari;
  private JComboBox<String> comboJenis;
  private JLabel labelExtra, lblTotal, lblHilang, lblTemu;
  private JTable tabelData;
  private DefaultTableModel modelTabel;
  private JButton btnSimpan, btnEdit, btnHapus, btnReset;

  private ArrayList<Barang> database = new ArrayList<>();
  private final String NAMA_FILE = "data_kampus.dat";
  private int indexEdit = -1;

  public AplikasiUtama() {
    setTitle("Lost & Found System");
    setSize(900, 600);
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(null);
    getContentPane().setBackground(new Color(245, 247, 250));

    JPanel header = new JPanel(null);
    header.setBounds(0, 0, 900, 80);
    header.setBackground(new Color(25, 42, 86));
    add(header);

    JLabel judul = new JLabel("DASHBOARD LOST & FOUND");
    judul.setFont(new Font("Segoe UI", Font.BOLD, 24));
    judul.setForeground(Color.WHITE);
    judul.setBounds(30, 20, 400, 40);
    header.add(judul);

    lblTotal = buatKartu(header, "Total", 400);
    lblHilang = buatKartu(header, "Hilang", 550);
    lblTemu = buatKartu(header, "Ditemukan", 700);

    JPanel panelForm = new JPanel(null);
    panelForm.setBounds(20, 100, 320, 440);
    panelForm.setBackground(Color.WHITE);
    panelForm.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    add(panelForm);

    buatLabel(panelForm, "Form Input Data", 20, 10, 16);
    buatLabel(panelForm, "Jenis Laporan:", 20, 50, 12);

    String[] opsi = {"Kehilangan", "Penemuan"};
    comboJenis = new JComboBox<>(opsi);
    comboJenis.setBounds(20, 75, 280, 30);
    panelForm.add(comboJenis);

    inputNama = buatInput(panelForm, "Nama Barang:", 115);
    inputLokasi = buatInput(panelForm, "Lokasi:", 180);
    inputTanggal = buatInput(panelForm, "Tanggal:", 245);

    labelExtra = new JLabel("Ciri-ciri:");
    labelExtra.setBounds(20, 285, 200, 20);
    panelForm.add(labelExtra);

    inputExtra = new JTextField();
    inputExtra.setBounds(20, 310, 280, 30);
    panelForm.add(inputExtra);

    comboJenis.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (comboJenis.getSelectedIndex() == 0) labelExtra.setText("Ciri-ciri:");
        else labelExtra.setText("Nama Penemu:");
      }
    });

    btnSimpan = buatTombol(panelForm, "SIMPAN", 20, 360, new Color(46, 204, 113));
    btnEdit = buatTombol(panelForm, "EDIT", 115, 360, new Color(243, 156, 18));
    btnHapus = buatTombol(panelForm, "HAPUS", 210, 360, new Color(231, 76, 60));

    btnEdit.setEnabled(false);
    btnHapus.setEnabled(false);

    btnReset = new JButton("Reset");
    btnReset.setBounds(20, 400, 280, 25);
    panelForm.add(btnReset);

    JLabel lblCari = new JLabel("Cari Barang:");
    lblCari.setBounds(360, 100, 100, 30);
    add(lblCari);

    inputCari = new JTextField();
    inputCari.setBounds(460, 100, 300, 30);
    add(inputCari);

    String[] col = {"Jenis", "Nama", "Lokasi", "Info"};
    modelTabel = new DefaultTableModel(col, 0);
    tabelData = new JTable(modelTabel);

    tabelData.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
      public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String status = (String) table.getValueAt(row, 0);
        if (status.equals("Hilang")) c.setForeground(Color.RED);
        else c.setForeground(new Color(0, 128, 0));

        if (isSelected) c.setBackground(new Color(230, 240, 255));
        else c.setBackground(Color.WHITE);
        return c;
      }
    });

    JScrollPane scroll = new JScrollPane(tabelData);
    scroll.setBounds(360, 140, 500, 400);
    add(scroll);

    bacaFile();
    hitungStatistik();

    btnSimpan.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        simpanData();
      }
    });

    btnEdit.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        updateData();
      }
    });

    btnHapus.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        hapusData();
      }
    });

    btnReset.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        resetForm();
      }
    });

    tabelData.addMouseListener(new MouseAdapter() {
      public void mouseClicked(MouseEvent e) {
        pilihBaris();
      }
    });

    inputCari.addKeyListener(new KeyAdapter() {
      public void keyReleased(KeyEvent e) {
        filterData();
      }
    });

    addWindowListener(new WindowAdapter() {
      public void windowClosing(WindowEvent e) {
        simpanFile();
      }
    });

    setVisible(true);
  }

  private void simpanData() {
    if (inputNama.getText().isEmpty()) {
      JOptionPane.showMessageDialog(this, "Nama harus diisi!");
      return;
    }
    database.add(buatObjek());
    aksiSelesai("Data Disimpan!");
  }

  private void updateData() {
    if (indexEdit != -1) {
      database.set(indexEdit, buatObjek());
      aksiSelesai("Data Diupdate!");
    }
  }

  private void hapusData() {
    if (indexEdit != -1) {
      int jawab = JOptionPane.showConfirmDialog(this, "Yakin hapus?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
      if (jawab == JOptionPane.YES_OPTION) {
        database.remove(indexEdit);
        aksiSelesai("Data Dihapus!");
      }
    }
  }

  private Barang buatObjek() {
    String n = inputNama.getText();
    String l = inputLokasi.getText();
    String t = inputTanggal.getText();
    String x = inputExtra.getText();

    if (comboJenis.getSelectedIndex() == 0) return new BarangHilang(n, l, t, x);
    else return new BarangTemuan(n, l, t, x);
  }

  private void aksiSelesai(String msg) {
    simpanFile();
    refreshTabel("");
    hitungStatistik();
    resetForm();
    JOptionPane.showMessageDialog(this, msg);
  }

  private void pilihBaris() {
    int row = tabelData.getSelectedRow();
    if (row != -1) {
      String nama = (String) modelTabel.getValueAt(row, 1);
      for (int i = 0; i < database.size(); i++) {
        if (database.get(i).getNama().equals(nama)) {
          indexEdit = i;
          isiForm(database.get(i));
          break;
        }
      }
      btnSimpan.setEnabled(false);
      btnEdit.setEnabled(true);
      btnHapus.setEnabled(true);
    }
  }

  private void isiForm(Barang b) {
    inputNama.setText(b.getNama());
    inputLokasi.setText(b.getLokasi());
    inputTanggal.setText(b.getTanggal());
    if (b instanceof BarangHilang) {
      comboJenis.setSelectedIndex(0);
      inputExtra.setText(((BarangHilang) b).getCiriCiri());
    } else {
      comboJenis.setSelectedIndex(1);
      inputExtra.setText(((BarangTemuan) b).getNamaPenemu());
    }
  }

  private void refreshTabel(String cari) {
    modelTabel.setRowCount(0);
    for (Barang b : database) {
      if (cari.isEmpty() || b.getNama().toLowerCase().contains(cari.toLowerCase())) {
        String jenis = (b instanceof BarangHilang) ? "Hilang" : "Temu";
        String info = (b instanceof BarangHilang) ? ((BarangHilang)b).getCiriCiri() : ((BarangTemuan)b).getNamaPenemu();
        modelTabel.addRow(new Object[]{jenis, b.getNama(), b.getLokasi(), info});
      }
    }
  }

  private void filterData() {
    refreshTabel(inputCari.getText());
  }

  private void hitungStatistik() {
    int total = database.size();
    int hilang = 0;
    for (Barang b : database) {
      if (b instanceof BarangHilang) hilang++;
    }
    lblTotal.setText("<html><center>Total<br><h2>" + total + "</h2></center></html>");
    lblHilang.setText("<html><center>Hilang<br><h2 style='color:red'>" + hilang + "</h2></center></html>");
    lblTemu.setText("<html><center>Temu<br><h2 style='color:green'>" + (total - hilang) + "</h2></center></html>");
  }

  private void resetForm() {
    inputNama.setText(""); inputLokasi.setText("");
    inputTanggal.setText(""); inputExtra.setText("");
    indexEdit = -1;
    btnSimpan.setEnabled(true);
    btnEdit.setEnabled(false);
    btnHapus.setEnabled(false);
    refreshTabel("");
  }

  private void buatLabel(JPanel p, String text, int x, int y, int size) {
    JLabel l = new JLabel(text);
    l.setBounds(x, y, 200, 20);
    l.setFont(new Font("Segoe UI", Font.BOLD, size));
    p.add(l);
  }

  private JTextField buatInput(JPanel p, String text, int y) {
    buatLabel(p, text, 20, y, 12);
    JTextField t = new JTextField();
    t.setBounds(20, y + 25, 280, 30);
    p.add(t);
    return t;
  }

  private JButton buatTombol(JPanel p, String text, int x, int y, Color color) {
    JButton b = new JButton(text);
    b.setBounds(x, y, 90, 40);
    b.setBackground(color);
    b.setForeground(Color.WHITE);
    p.add(b);
    return b;
  }

  private JLabel buatKartu(JPanel p, String judul, int x) {
    JLabel l = new JLabel("<html><center>" + judul + "<br>0</center></html>");
    l.setBounds(x, 15, 120, 50);
    l.setOpaque(true);
    l.setBackground(Color.WHITE);
    l.setHorizontalAlignment(SwingConstants.CENTER);
    p.add(l);
    return l;
  }

  private void simpanFile() {
    try {
      ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(NAMA_FILE));
      oos.writeObject(database);
      oos.close();
    } catch (Exception e) {}
  }

  private void bacaFile() {
    File f = new File(NAMA_FILE);
    if (f.exists()) {
      try {
        ObjectInputStream ois = new ObjectInputStream(new FileInputStream(NAMA_FILE));
        database = (ArrayList<Barang>) ois.readObject();
        ois.close();
        refreshTabel("");
      } catch (Exception e) {}
    }
  }

  public static void main(String[] args) {
    new AplikasiUtama();
  }
}