package com.mycompany.sistemayamgeprek;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private SistemAyamGeprek sistem;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulApp;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgJenisPesanan;
    @FXML private RadioButton rbGeprekBiasa;
    @FXML private RadioButton rbPaketGeprek;
    @FXML private RadioButton rbGeprekKeju;

    @FXML private TextField tfNamaMenu;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariPesanan;
    @FXML private ListView<String> lvPesanan;

    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPelanggan;
    @FXML private TextField tfEmailPelanggan;
    @FXML private Label lblErrorEmailPelanggan;
    @FXML private CheckBox chkSetujuPelanggan;
    @FXML private Label lblErrorSetujuPelanggan;
    @FXML private ListView<String> lvPelanggan;

    @FXML private TextField tfIdPinjam;
    @FXML private ComboBox<String> cbPilihPesanan;
    @FXML private DatePicker dpTanggalTransaksi;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Pedas", "Original", "Keju", "Paket Hemat", "Spesial");
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalTransaksi.setValue(LocalDate.now());
    }

    public void initData(SistemAyamGeprek sistem, String namaPetugas, Runnable onLogout) {
        this.sistem = sistem;
        this.onLogoutCallback = onLogout;
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbGeprekBiasa.isSelected()) {
            lblKhusus.setText("Level Pedas:");
            tfKhusus.setPromptText("Contoh: Extra Pedas");
        } else if (rbPaketGeprek.isSelected()) {
            lblKhusus.setText("Isi Paket:");
            tfKhusus.setPromptText("Contoh: Nasi dan Es Teh");
        } else {
            lblKhusus.setText("Jenis Keju:");
            tfKhusus.setPromptText("Contoh: Mozzarella");
        }
        tfKhusus.setStyle("");
        lblErrorKhusus.setText("");
    }

    @FXML
    private void handleAksiPesanan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPesanan".equals(sumber.getId())) {
            resetFormPesanan();
            lblStatusBar.setText("Form pesanan dibersihkan.");
        } else if ("btnTambahPesanan".equals(sumber.getId())) {
            prosesTambahPesanan();
        }
    }

    @FXML
    private void handleKeyFormPesanan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahPesanan();
        }
    }

    private void prosesTambahPesanan() {
        bersihkanErrorPesanan();
        boolean isValid = true;

        String nama = tfNamaMenu.getText().trim();
        String teksHarga = tfHarga.getText().trim();
        String kategori = cbKategori.getValue();
        LocalDate tglMasuk = dpTanggalMasuk.getValue();
        String khusus = tfKhusus.getText().trim();

        if (nama.isEmpty()) {
            setErrorField(tfNamaMenu, lblErrorNama, "Nama menu wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaMenu, lblErrorNama, "Nama menu minimal 3 karakter.");
            isValid = false;
        }

        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            isValid = false;
        }

        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Pilih salah satu kategori.");
            isValid = false;
        }

        if (tglMasuk == null) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tglMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (khusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Pesanan Belum Lengkap",
                    "Periksa kembali kolom yang ditandai merah.");
            return;
        }

        try {
            double harga = Double.parseDouble(teksHarga);
            if (harga <= 0) {
                throw new IllegalArgumentException("Harga harus lebih dari 0.");
            }

            AyamGeprek pesananBaru;
            if (rbGeprekBiasa.isSelected()) {
                pesananBaru = new GeprekBiasa(nama, harga, khusus);
            } else if (rbPaketGeprek.isSelected()) {
                pesananBaru = new PaketGeprek(nama, harga, khusus);
            } else {
                pesananBaru = new GeprekKeju(nama, harga, khusus);
            }

            pesananBaru.setKategori(kategori);
            pesananBaru.setTanggalMasuk(tglMasuk);
            pesananBaru.setCatatan(taCatatan.getText().trim());
            pesananBaru.setTersedia(chkTersedia.isSelected());

            sistem.tambahPesanan(pesananBaru);
            resetFormPesanan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pesanan \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Pesanan \"" + nama + "\" berhasil ditambahkan.");
        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Harga harus berupa angka.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException",
                    "Kolom Harga hanya boleh diisi angka.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfHarga, lblErrorHarga, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", e.getMessage());
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListPesanan(tfCariPesanan.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariPesanan.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarPesanan(MouseEvent event) {
        int idxList = lvPesanan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }
        AyamGeprek terpilih = sistem.getDaftarPesanan().get(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Pesanan",
                    terpilih.getNama(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f).",
                    terpilih.getNama(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Pesanan", "Pencarian Nama Menu Tepat",
                "Masukkan nama pesanan:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong",
                        "Nama pesanan tidak boleh kosong.");
                return;
            }
            try {
                AyamGeprek ditemukan = sistem.cariPesanan(namaCari.trim());
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pesanan Ditemukan",
                        ditemukan.getNama(), ditemukan.getDetailLengkap());
            } catch (PesananTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan", e.getMessage());
            }
        });
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        int idxList = lvPesanan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih salah satu pesanan pada daftar terlebih dahulu.");
            return;
        }
        AyamGeprek terpilih = sistem.getDaftarPesanan().get(indeksTampil.get(idxList));
        List<Integer> pilihanBintang = List.of(1, 2, 3, 4, 5);
        Optional<Integer> hasil = DialogHelper.tampilkanPilihan(
                "Beri Rating", "Rating untuk " + terpilih.getNama(),
                "Pilih bintang (1-5):", 5, pilihanBintang);

        hasil.ifPresent(bintang -> {
            terpilih.setRating(bintang);
            lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk " + terpilih.getNama() + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan",
                    "Rating " + bintang + "/5 berhasil disimpan untuk " + terpilih.getNama() + ".");
        });
    }

    @FXML
    private void handleHapusPesanan(ActionEvent event) {
        int idxList = lvPesanan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih pesanan yang ingin dihapus terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idxList);
        AyamGeprek target = sistem.getDaftarPesanan().get(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus", "Hapus Pesanan: " + target.getNama(),
                "Yakin ingin menghapus pesanan ini?");
        if (setuju) {
            sistem.hapusPesanan(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Pesanan \"" + target.getNama() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus",
                    "Pesanan berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            lblStatusBar.setText("Form pelanggan dibersihkan.");
            return;
        }

        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmailPelanggan.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID pelanggan wajib diisi.");
            isValid = false;
        } else if (id.length() < 2) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID minimal 2 karakter.");
            isValid = false;
        } else if (sistem.isPelangganTerdaftar(id)) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID pelanggan sudah terdaftar.");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmailPelanggan, lblErrorEmailPelanggan, "Format email tidak valid.");
            isValid = false;
        }

        if (!chkSetujuPelanggan.isSelected()) {
            lblErrorSetujuPelanggan.setText("Wajib mencentang konfirmasi data.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Periksa kembali kolom yang ditandai merah.");
            return;
        }

        sistem.tambahPelanggan(new Pelanggan(id, nama, email));
        resetFormPelanggan();
        refreshSemuaTampilan();
        lblStatusBar.setText("Pelanggan \"" + nama + "\" berhasil ditambahkan.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                "Pelanggan \"" + nama + "\" berhasil didaftarkan.");
    }

    @FXML
    private void handleProsesTransaksi(ActionEvent event) {
        String idPelanggan = tfIdPinjam.getText().trim();
        int idxPesanan = cbPilihPesanan.getSelectionModel().getSelectedIndex();
        LocalDate tgl = dpTanggalTransaksi.getValue();

        if (idPelanggan.isEmpty() || idxPesanan < 0 || tgl == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Isi ID pelanggan, pilih pesanan, dan pilih tanggal.");
            return;
        }

        Pelanggan pelanggan = sistem.cariPelanggan(idPelanggan);
        if (pelanggan == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pelanggan Tidak Ditemukan",
                    "ID pelanggan \"" + idPelanggan + "\" belum terdaftar.");
            return;
        }

        AyamGeprek pesanan = sistem.getDaftarPesanan().get(idxPesanan);
        String struk = TransaksiPenjualan.prosesTransaksiGUI(pelanggan, pesanan, tgl);
        taLogTransaksi.setText(sistem.getLogTransaksiTeks());
        lblStatusBar.setText("Transaksi tercatat untuk " + pelanggan.getNama() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Transaksi",
                "Transaksi Berhasil", struk);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(sistem.getLogTransaksiTeks());
        lblStatusBar.setText("Log transaksi dimuat ulang.");
    }

    @FXML
    private void handleUbahJudulApp(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Judul", "Pembaruan Judul Aplikasi",
                "Masukkan judul baru:", lblJudulApp.getText());

        hasil.ifPresent(judulBaru -> {
            if (judulBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Terlalu Pendek",
                        "Judul minimal 3 karakter.");
                return;
            }
            lblJudulApp.setText(judulBaru.trim());
            lblStatusBar.setText("Judul aplikasi diubah menjadi: " + judulBaru.trim());
        });
    }

    @FXML
    public void handleSimpanData() {
        sistem.simpanDataKeFile();
        lblStatusBar.setText("Data berhasil disimpan ke data_ayamgeprek.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Tersimpan",
                "Data pesanan dan pelanggan berhasil disimpan ke data_ayamgeprek.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            sistem.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListPesanan(tfCariPesanan.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : sistem.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getId() + " - " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihPesanan.getItems().clear();
        for (AyamGeprek a : sistem.getDaftarPesanan()) {
            cbPilihPesanan.getItems().add(a.getNama() + " - Rp" + String.format("%.0f", a.getHarga()));
        }
        if (!cbPilihPesanan.getItems().isEmpty()) {
            cbPilihPesanan.getSelectionModel().selectFirst();
        }

        taLogTransaksi.setText(sistem.getLogTransaksiTeks());
        lblStatistik.setText("Pesanan: " + sistem.getDaftarPesanan().size()
                + " | Pelanggan: " + sistem.getDaftarPelanggan().size());
    }

    private void muatListPesanan(String filter) {
        lvPesanan.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<AyamGeprek> semua = sistem.getDaftarPesanan();

        for (int i = 0; i < semua.size(); i++) {
            AyamGeprek a = semua.get(i);
            if (kunci.isEmpty() || a.getNama().toLowerCase().contains(kunci)
                    || a.getKategori().toLowerCase().contains(kunci)) {
                lvPesanan.getItems().add((indeksTampil.size() + 1) + ". " + a.getNama()
                        + " | Rp" + String.format("%.0f", a.getHarga())
                        + " [" + a.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorPesanan() {
        tfNamaMenu.setStyle("");
        lblErrorNama.setText("");
        tfHarga.setStyle("");
        lblErrorHarga.setText("");
        cbKategori.setStyle("");
        lblErrorKategori.setText("");
        dpTanggalMasuk.setStyle("");
        lblErrorTanggal.setText("");
        tfKhusus.setStyle("");
        lblErrorKhusus.setText("");
    }

    private void resetFormPesanan() {
        bersihkanErrorPesanan();
        tfNamaMenu.clear();
        tfHarga.clear();
        cbKategori.getSelectionModel().clearSelection();
        dpTanggalMasuk.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle("");
        lblErrorIdPelanggan.setText("");
        tfNamaPelanggan.setStyle("");
        lblErrorNamaPelanggan.setText("");
        tfEmailPelanggan.setStyle("");
        lblErrorEmailPelanggan.setText("");
        lblErrorSetujuPelanggan.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        tfEmailPelanggan.clear();
        chkSetujuPelanggan.setSelected(false);
    }
}