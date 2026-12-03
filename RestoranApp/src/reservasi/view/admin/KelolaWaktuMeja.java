package reservasi.view.admin;

import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import reservasi.dao.MejaDAO;
import reservasi.dao.WaktuDAO;
import reservasi.model.Meja;
import reservasi.model.Waktu;
import reservasi.util.FormatRupiah;
import reservasi.util.ValidasiTanggal;

/**
 *
 * @author ricor
 */
public class KelolaWaktuMeja extends javax.swing.JFrame {

    private final WaktuDAO waktuDAO = new WaktuDAO();
    private final MejaDAO mejaDAO = new MejaDAO();

    private int idWaktuDipilih = 0;
    private int idMejaDipilih = 0;

    private DefaultTableModel modelTabelWaktu;
    private DefaultTableModel modelTabelMeja;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(KelolaWaktuMeja.class.getName());

    /**
     * Creates new form KelolaWaktuMeja
     */
    public KelolaWaktuMeja() {
        initComponents();

        // Pusatkan jendela dan tutup form ini saja saat tombol X ditekan
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        // Pasang event listener untuk bagian Waktu dan Meja
        pasangEvent();

        // Siapkan kedua tabel, muat data awal, lalu kosongkan input
        siapkanTabelWaktu();
        siapkanTabelMeja();
        tampilDataWaktu();
        tampilDataMeja();
        kosongkanInputWaktu();
        kosongkanInputMeja();
    }

    // Menghubungkan event komponen tanpa mengubah initComponents()
    private void pasangEvent() {
        btnTambahWaktu.addActionListener(evt -> tambahWaktu());
        btnUbahWaktu.addActionListener(evt -> ubahWaktu());
        btnHapusWaktu.addActionListener(evt -> hapusWaktu());
        btnBersihkanWaktu.addActionListener(evt -> kosongkanInputWaktu());

        tblWaktu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblWaktuMouseClicked(evt);
            }
        });

        btnTambahMeja.addActionListener(evt -> tambahMeja());
        btnUbahMeja.addActionListener(evt -> ubahMeja());
        btnHapusMeja.addActionListener(evt -> hapusMeja());
        btnBersihkanMeja.addActionListener(evt -> kosongkanInputMeja());

        tblMeja.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMejaMouseClicked(evt);
            }
        });

        jButton1.addActionListener(evt -> dispose());
    }

    private void tambahWaktu() {
        if (!cekInputWaktuValid()) {
            return;
        }
        if (waktuDAO.insert(ambilDataWaktuForm(0))) {
            JOptionPane.showMessageDialog(this, "Slot waktu berhasil ditambah.");
            tampilDataWaktu();
            kosongkanInputWaktu();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambah slot waktu.");
        }
    }

    private void ubahWaktu() {
        if (idWaktuDipilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih slot waktu di tabel terlebih dahulu.");
            return;
        }
        if (!cekInputWaktuValid()) {
            return;
        }
        if (waktuDAO.update(ambilDataWaktuForm(idWaktuDipilih))) {
            JOptionPane.showMessageDialog(this, "Slot waktu berhasil diubah.");
            tampilDataWaktu();
            kosongkanInputWaktu();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah slot waktu.");
        }
    }

    private void hapusWaktu() {
        if (idWaktuDipilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih slot waktu di tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus slot waktu ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (jawab == JOptionPane.YES_OPTION) {
            if (waktuDAO.delete(idWaktuDipilih)) {
                JOptionPane.showMessageDialog(this, "Slot waktu berhasil dihapus.");
                tampilDataWaktu();
                kosongkanInputWaktu();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus slot waktu (mungkin sedang dipakai reservasi).");
            }
        }
    }

    private void tblWaktuMouseClicked(java.awt.event.MouseEvent evt) {
        int baris = tblWaktu.getSelectedRow();
        if (baris == -1) {
            return;
        }
        int barisModel = tblWaktu.convertRowIndexToModel(baris);
        int id = Integer.parseInt(modelTabelWaktu.getValueAt(barisModel, 0).toString());
        Waktu w = waktuDAO.getById(id);
        if (w != null) {
            idWaktuDipilih = w.getId();
            cmcNamaSesi.setSelectedItem(w.getNamaSesi());
            txtJamMulai.setText(w.getJamMulai());
            txtJamSelesai.setText(w.getJamSelesai());
            txtBiaya.setText(String.valueOf(w.getBiaya()));

            btnTambahWaktu.setEnabled(false);
            btnUbahWaktu.setEnabled(true);
            btnHapusWaktu.setEnabled(true);
        }
    }

    private void tambahMeja() {
        if (!cekInputMejaValid()) {
            return;
        }
        if (mejaDAO.insert(ambilDataMejaForm(0))) {
            JOptionPane.showMessageDialog(this, "Data meja berhasil ditambah.");
            tampilDataMeja();
            kosongkanInputMeja();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambah data meja.");
        }
    }

    private void ubahMeja() {
        if (idMejaDipilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih data meja di tabel terlebih dahulu.");
            return;
        }
        if (!cekInputMejaValid()) {
            return;
        }
        if (mejaDAO.update(ambilDataMejaForm(idMejaDipilih))) {
            JOptionPane.showMessageDialog(this, "Data meja berhasil diubah.");
            tampilDataMeja();
            kosongkanInputMeja();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data meja.");
        }
    }

    private void hapusMeja() {
        if (idMejaDipilih == 0) {
            JOptionPane.showMessageDialog(this, "Pilih data meja di tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus meja ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (jawab == JOptionPane.YES_OPTION) {
            if (mejaDAO.delete(idMejaDipilih)) {
                JOptionPane.showMessageDialog(this, "Data meja berhasil dihapus.");
                tampilDataMeja();
                kosongkanInputMeja();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus meja (mungkin sedang dipakai reservasi).");
            }
        }
    }

    private void tblMejaMouseClicked(java.awt.event.MouseEvent evt) {
        int baris = tblMeja.getSelectedRow();
        if (baris == -1) {
            return;
        }
        int barisModel = tblMeja.convertRowIndexToModel(baris);
        int id = Integer.parseInt(modelTabelMeja.getValueAt(barisModel, 0).toString());
        Meja m = mejaDAO.getById(id);
        if (m != null) {
            idMejaDipilih = m.getId();
            txtNomorMeja.setText(m.getNomorMeja());
            txtKapasitas.setText(String.valueOf(m.getKapasitas()));
            jComboBox1.setSelectedItem(m.getStatus());

            btnTambahMeja.setEnabled(false);
            btnUbahMeja.setEnabled(true);
            btnHapusMeja.setEnabled(true);
        }
    }

    // Menyiapkan kolom tabel slot waktu
    private void siapkanTabelWaktu() {
        String[] kolom = {"ID", "Sesi", "Mulai", "Selesai", "Biaya"};
        modelTabelWaktu = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        tblWaktu.setModel(modelTabelWaktu);
    }

    // Menampilkan semua slot waktu dari WaktuDAO ke tblWaktu
    private void tampilDataWaktu() {
        modelTabelWaktu.setRowCount(0);
        List<Waktu> daftarWaktu = waktuDAO.getAll();
        for (Waktu w : daftarWaktu) {
            Object[] baris = {
                w.getId(),
                w.getNamaSesi(),
                w.getJamMulai(),
                w.getJamSelesai(),
                FormatRupiah.keRupiah(w.getBiaya())
            };
            modelTabelWaktu.addRow(baris);
        }
    }

    // Mengosongkan input waktu dan mengembalikan tombol ke mode tambah
    private void kosongkanInputWaktu() {
        idWaktuDipilih = 0;
        if (cmcNamaSesi.getItemCount() > 0) {
            cmcNamaSesi.setSelectedIndex(0);
        }
        txtJamMulai.setText("");
        txtJamSelesai.setText("");
        txtBiaya.setText("");
        tblWaktu.clearSelection();

        btnTambahWaktu.setEnabled(true);
        btnUbahWaktu.setEnabled(false);
        btnHapusWaktu.setEnabled(false);
    }

    // Mengecek validitas input slot waktu
    private boolean cekInputWaktuValid() {
        String sesi = cmcNamaSesi.getSelectedItem() != null
                ? cmcNamaSesi.getSelectedItem().toString().trim()
                : "";

        String mulai = txtJamMulai.getText().trim();
        if (!ValidasiTanggal.jamValid(mulai)) {
            JOptionPane.showMessageDialog(this, "Jam mulai tidak valid. Gunakan format HH:mm atau HH:mm:ss.");
            txtJamMulai.requestFocus();
            return false;
        }

        String selesai = txtJamSelesai.getText().trim();
        if (!ValidasiTanggal.jamValid(selesai)) {
            JOptionPane.showMessageDialog(this, "Jam selesai tidak valid. Gunakan format HH:mm atau HH:mm:ss.");
            txtJamSelesai.requestFocus();
            return false;
        }

        if (!ValidasiTanggal.jamSelesaiSetelahMulai(mulai, selesai)) {
            JOptionPane.showMessageDialog(this, "Jam selesai harus lebih besar dari jam mulai.");
            txtJamSelesai.requestFocus();
            return false;
        }

        int biaya = FormatRupiah.keAngka(txtBiaya.getText().trim());
        if (txtBiaya.getText().trim().isEmpty() || biaya < 0) {
            JOptionPane.showMessageDialog(this, "Biaya sesi harus berupa angka 0 atau lebih.");
            txtBiaya.requestFocus();
            return false;
        }

        // Cegah duplikat slot waktu pada baris lain (baris yang sedang diedit dilewati)
        for (Waktu w : waktuDAO.getAll()) {
            if (w.getId() == idWaktuDipilih) {
                continue;
            }
            boolean samaSesi = w.getNamaSesi() != null && w.getNamaSesi().equalsIgnoreCase(sesi);
            boolean samaJam = mulai.equals(w.getJamMulai()) && selesai.equals(w.getJamSelesai());
            if (samaSesi && samaJam) {
                JOptionPane.showMessageDialog(
                        this,
                        "Slot waktu dengan sesi dan jam tersebut sudah ada pada data lain.",
                        "Duplikat Slot Waktu",
                        JOptionPane.WARNING_MESSAGE
                );
                return false;
            }
        }

        return true;
    }

    // Membungkus input waktu menjadi objek Waktu
    private Waktu ambilDataWaktuForm(int id) {
        Waktu w = new Waktu();
        w.setId(id);
        w.setNamaSesi(cmcNamaSesi.getSelectedItem() != null ? cmcNamaSesi.getSelectedItem().toString() : "Siang");
        w.setJamMulai(txtJamMulai.getText().trim());
        w.setJamSelesai(txtJamSelesai.getText().trim());
        w.setBiaya(FormatRupiah.keAngka(txtBiaya.getText().trim()));
        return w;
    }

    // Menyiapkan kolom tabel meja
    private void siapkanTabelMeja() {
        String[] kolom = {"ID", "No. Meja", "Kapasitas", "Status"};
        modelTabelMeja = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        tblMeja.setModel(modelTabelMeja);
    }

    // Menampilkan semua data meja dari MejaDAO ke tblMeja
    private void tampilDataMeja() {
        modelTabelMeja.setRowCount(0);
        List<Meja> daftarMeja = mejaDAO.getAll();
        for (Meja m : daftarMeja) {
            Object[] baris = {
                m.getId(),
                m.getNomorMeja(),
                m.getKapasitas() + " kursi",
                m.getStatus()
            };
            modelTabelMeja.addRow(baris);
        }
    }

    // Mengosongkan input meja dan mengembalikan tombol ke mode tambah
    private void kosongkanInputMeja() {
        idMejaDipilih = 0;
        txtNomorMeja.setText("");
        txtKapasitas.setText("");
        if (jComboBox1.getItemCount() > 0) {
            jComboBox1.setSelectedIndex(0);
        }
        tblMeja.clearSelection();

        btnTambahMeja.setEnabled(true);
        btnUbahMeja.setEnabled(false);
        btnHapusMeja.setEnabled(false);
    }

    // Mengecek validitas input meja
    private boolean cekInputMejaValid() {
        if (txtNomorMeja.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nomor meja tidak boleh kosong.");
            txtNomorMeja.requestFocus();
            return false;
        }

        int kapasitas = FormatRupiah.keAngka(txtKapasitas.getText().trim());
        if (txtKapasitas.getText().trim().isEmpty() || kapasitas <= 0) {
            JOptionPane.showMessageDialog(this, "Kapasitas meja harus berupa angka lebih dari 0.");
            txtKapasitas.requestFocus();
            return false;
        }

        return true;
    }

    // Membungkus input meja menjadi objek Meja
    private Meja ambilDataMejaForm(int id) {
        Meja m = new Meja();
        m.setId(id);
        m.setNomorMeja(txtNomorMeja.getText().trim());
        m.setKapasitas(FormatRupiah.keAngka(txtKapasitas.getText().trim()));
        m.setStatus(jComboBox1.getSelectedItem() != null ? jComboBox1.getSelectedItem().toString() : "aktif");
        return m;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblWaktu = new javax.swing.JTable();
        cmcNamaSesi = new javax.swing.JComboBox<>();
        txtJamMulai = new javax.swing.JTextField();
        txtJamSelesai = new javax.swing.JTextField();
        txtBiaya = new javax.swing.JTextField();
        btnTambahWaktu = new javax.swing.JButton();
        btnUbahWaktu = new javax.swing.JButton();
        btnHapusWaktu = new javax.swing.JButton();
        btnBersihkanWaktu = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtNomorMeja = new javax.swing.JTextField();
        txtKapasitas = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblMeja = new javax.swing.JTable();
        btnTambahMeja = new javax.swing.JButton();
        btnUbahMeja = new javax.swing.JButton();
        btnHapusMeja = new javax.swing.JButton();
        btnBersihkanMeja = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Atur Waktu");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Atur Meja");

        jLabel3.setText("Sesi:");

        jLabel4.setText("Jam Mulai:");

        jLabel5.setText("Jam Selesai:");

        jLabel6.setText("Harga:");

        tblWaktu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Sesi", "Mulai", "Selesai", "Harga"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblWaktu);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 232, Short.MAX_VALUE)
        );

        cmcNamaSesi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Siang", "Sore", "Malam" }));

        txtJamMulai.addActionListener(this::txtJamMulaiActionPerformed);

        btnTambahWaktu.setText("Tambah");

        btnUbahWaktu.setText("Ubah");

        btnHapusWaktu.setText("Hapus");

        btnBersihkanWaktu.setText("Bersihkan");

        jLabel7.setText("Nomor Meja:");

        jLabel8.setText("Kapasitas:");

        jLabel9.setText("Status");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "aktif", "nonaktif" }));
        jComboBox1.addActionListener(this::jComboBox1ActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 232, Short.MAX_VALUE)
        );

        tblMeja.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "No. Meja", "Kapasitas", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblMeja);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 231, Short.MAX_VALUE)
        );

        btnTambahMeja.setText("Tambah");
        btnTambahMeja.addActionListener(this::btnTambahMejaActionPerformed);

        btnUbahMeja.setText("Ubah");

        btnHapusMeja.setText("Hapus");

        btnBersihkanMeja.setText("Bersihkan");

        jSeparator1.setOrientation(javax.swing.SwingConstants.VERTICAL);

        jButton1.setText("Keluar");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addComponent(jLabel4)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addComponent(jLabel6)
                                        .addGap(26, 26, 26))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel3)
                                        .addGap(38, 38, 38)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmcNamaSesi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(txtJamMulai, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(19, 19, 19)
                                            .addComponent(jLabel5))
                                        .addComponent(txtBiaya)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtJamSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnTambahWaktu)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnUbahWaktu)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnHapusWaktu)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnBersihkanWaktu))
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel8)
                                    .addComponent(jLabel9))
                                .addGap(24, 24, 24)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtKapasitas)
                                    .addComponent(txtNomorMeja))
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnTambahMeja)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbahMeja)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapusMeja)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnBersihkanMeja, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(cmcNamaSesi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(txtJamMulai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtJamSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txtBiaya, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnTambahWaktu)
                            .addComponent(btnUbahWaktu)
                            .addComponent(btnHapusWaktu)
                            .addComponent(btnBersihkanWaktu)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel2)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txtNomorMeja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(txtKapasitas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(38, 38, 38)
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(btnTambahMeja)
                                    .addComponent(btnUbahMeja)
                                    .addComponent(btnHapusMeja)
                                    .addComponent(btnBersihkanMeja))))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1)
                .addContainerGap(8, Short.MAX_VALUE))
            .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtJamMulaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtJamMulaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtJamMulaiActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void btnTambahMejaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahMejaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTambahMejaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new KelolaWaktuMeja().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBersihkanMeja;
    private javax.swing.JButton btnBersihkanWaktu;
    private javax.swing.JButton btnHapusMeja;
    private javax.swing.JButton btnHapusWaktu;
    private javax.swing.JButton btnTambahMeja;
    private javax.swing.JButton btnTambahWaktu;
    private javax.swing.JButton btnUbahMeja;
    private javax.swing.JButton btnUbahWaktu;
    private javax.swing.JComboBox<String> cmcNamaSesi;
    private javax.swing.JButton jButton1;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTable tblMeja;
    private javax.swing.JTable tblWaktu;
    private javax.swing.JTextField txtBiaya;
    private javax.swing.JTextField txtJamMulai;
    private javax.swing.JTextField txtJamSelesai;
    private javax.swing.JTextField txtKapasitas;
    private javax.swing.JTextField txtNomorMeja;
    // End of variables declaration//GEN-END:variables
}
