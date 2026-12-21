package com.mycompany.sistemayamgeprek.controller;

import com.mycompany.sistemayamgeprek.model.Pelanggan;
import com.mycompany.sistemayamgeprek.model.SistemAyamGeprekModel;
import com.mycompany.sistemayamgeprek.model.exception.PesananTidakDitemukanException;
import com.mycompany.sistemayamgeprek.model.menu.AyamGeprek;
import com.mycompany.sistemayamgeprek.model.menu.GeprekBiasa;
import com.mycompany.sistemayamgeprek.model.menu.GeprekKeju;
import com.mycompany.sistemayamgeprek.model.menu.PaketGeprek;
import com.mycompany.sistemayamgeprek.view.DialogHelper;
import java.io.IOException;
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

    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";
    private static final int MIN_TEKS = 3;
    private static final List<String> DAFTAR_KATEGORI = List.of("Pedas", "Original", "Keju", "Paket Hemat", "Spesial");

    private SistemAyamGeprekModel model;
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
        cbKategori.getItems().addAll(DAFTAR_KATEGORI);
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalTransaksi.setValue(LocalDate.now());
    }

    public void initData(SistemAyamGeprekModel model, String namaPetugas, Runnable onLogout) {
        this.model = model;
        this.onLogoutCallback = onLogout;
        if (lblPetugasAktif != null) {
            lblPetugasAktif.setText("Petugas: " + namaPetugas);
        }
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbGeprekBiasa != null && rbGeprekBiasa.isSelected()) {
            lblKhusus.setText("Level Pedas:");
            tfKhusus.setPromptText("Contoh: Extra Pedas");
        } else if (rbPaketGeprek != null && rbPaketGeprek.isSelected()) {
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
        if (!(event.getSource() instanceof Button sumber)) {
            return;
        }
        if ("btnResetPesanan".equals(sumber.getId())) {
            resetFormPesanan();
            lblStatusBar.setText("Form pesanan dibersihkan.");
        } else {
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
        if (!validasiInputPesanan()) {
            return;
        }
        try {
            AyamGeprek pesananBaru = buatPesananDariForm();
            model.tambahPesanan(pesananBaru);
            resetFormPesanan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pesanan \"" + pesananBaru.getNama() + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Pesanan \"" + pesananBaru.getNama() + "\" berhasil ditambahkan.");
        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Harga harus berupa angka.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "Kolom Harga hanya boleh diisi angka.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfHarga, lblErrorHarga, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", e.getMessage());
        }
    }

    private boolean validasiInputPesanan() {
        bersihkanErrorPesanan();
        boolean valid = true;

        String nama = tfNamaMenu.getText().trim();
        if (nama.isEmpty()) {
            setErrorField(tfNamaMenu, lblErrorNama, "Nama menu wajib diisi.");
            valid = false;
        } else if (nama.length() < MIN_TEKS) {
            setErrorField(tfNamaMenu, lblErrorNama, "Nama menu minimal " + MIN_TEKS + " karakter.");
            valid = false;
        }

        if (tfHarga.getText().trim().isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            valid = false;
        }

        if (cbKategori.getValue() == null) {
            cbKategori.setStyle(STYLE_ERROR_BORDER);
            lblErrorKategori.setText("Pilih salah satu kategori.");
            valid = false;
        }

        LocalDate tglMasuk = dpTanggalMasuk.getValue();
        if (tglMasuk == null) {
            dpTanggalMasuk.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            valid = false;
        } else if (tglMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            valid = false;
        }

        if (tfKhusus.getText().trim().isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Periksa kembali kolom yang ditandai merah.");
        }
        return valid;
    }

    private AyamGeprek buatPesananDariForm() {
        String nama = tfNamaMenu.getText().trim();
        double harga = Double.parseDouble(tfHarga.getText().trim());
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        String khusus = tfKhusus.getText().trim();

        AyamGeprek pesanan;
        if (rbGeprekBiasa != null && rbGeprekBiasa.isSelected()) {
            pesanan = new GeprekBiasa(nama, harga, khusus);
        } else if (rbPaketGeprek != null && rbPaketGeprek.isSelected()) {
            pesanan = new PaketGeprek(nama, harga, khusus);
        } else {
            pesanan = new GeprekKeju(nama, harga, khusus);
        }

        pesanan.setKategori(cbKategori.getValue());
        pesanan.setTanggalMasuk(dpTanggalMasuk.getValue());
        pesanan.setCatatan(taCatatan.getText().trim());
        pesanan.setTersedia(chkTersedia.isSelected());
        return pesanan;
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
        AyamGeprek terpilih = model.getPesanan(indeksTampil.get(idxList));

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
            try {
                AyamGeprek ditemukan = model.cariPesanan(namaCari);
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
        int idxAsli = indeksTampil.get(idxList);
        AyamGeprek terpilih = model.getPesanan(idxAsli);
        List<Integer> pilihanBintang = List.of(1, 2, 3, 4, 5);
        Optional<Integer> hasil = DialogHelper.tampilkanPilihan(
                "Beri Rating", "Rating untuk " + terpilih.getNama(),
                "Pilih bintang (1-5):", 5, pilihanBintang);

        hasil.ifPresent(bintang -> {
            try {
                model.beriRatingPesanan(idxAsli, bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk " + terpilih.getNama() + ".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan",
                        "Rating " + bintang + "/5 berhasil disimpan untuk " + terpilih.getNama() + ".");
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memberi Rating", e.getMessage());
            }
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
        AyamGeprek target = model.getPesanan(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus", "Hapus Pesanan: " + target.getNama(),
                "Yakin ingin menghapus pesanan ini?");
        if (setuju) {
            model.hapusPesanan(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Pesanan \"" + target.getNama() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Pesanan berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        if (event.getSource() instanceof Button sumber && "btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            lblStatusBar.setText("Form pelanggan dibersihkan.");
            return;
        }

        if (!validasiFormPelanggan()) {
            return;
        }

        try {
            Pelanggan baru = new Pelanggan(
                    tfIdPelanggan.getText().trim(),
                    tfNamaPelanggan.getText().trim(),
                    tfEmailPelanggan.getText().trim());
            model.tambahPelanggan(baru);
            resetFormPelanggan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pelanggan \"" + baru.getNama() + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Pelanggan \"" + baru.getNama() + "\" berhasil didaftarkan.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pendaftaran Ditolak", e.getMessage());
        }
    }

    private boolean validasiFormPelanggan() {
        bersihkanErrorPelanggan();
        boolean valid = true;

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmailPelanggan.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID pelanggan wajib diisi.");
            valid = false;
        } else if (id.length() < 2) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID minimal 2 karakter.");
            valid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama wajib diisi.");
            valid = false;
        } else if (nama.length() < MIN_TEKS) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama minimal " + MIN_TEKS + " karakter.");
            valid = false;
        }

        if (!email.matches(Pelanggan.POLA_EMAIL)) {
            setErrorField(tfEmailPelanggan, lblErrorEmailPelanggan, "Format email tidak valid.");
            valid = false;
        }

        if (!chkSetujuPelanggan.isSelected()) {
            lblErrorSetujuPelanggan.setText("Wajib mencentang konfirmasi data.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Periksa kembali kolom yang ditandai merah.");
        }
        return valid;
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

        try {
            String struk = model.prosesTransaksi(idPelanggan, idxPesanan, tgl);
            taLogTransaksi.setText(model.bacaLogTransaksiTeks());
            lblStatusBar.setText("Transaksi tercatat untuk ID " + idPelanggan + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Transaksi",
                    "Transaksi Berhasil", struk);
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Transaksi Ditolak", e.getMessage());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menulis Log", e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(model.bacaLogTransaksiTeks());
        lblStatusBar.setText("Log transaksi dimuat ulang.");
    }

    @FXML
    private void handleUbahJudulApp(ActionEvent event) {
        String judulSaatIni = (lblJudulApp != null) ? lblJudulApp.getText() : "SISTEM PENJUALAN AYAM GEPREK";
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Judul", "Pembaruan Judul Aplikasi",
                "Masukkan judul baru:", judulSaatIni);

        hasil.ifPresent(judulBaru -> {
            if (judulBaru.trim().length() < MIN_TEKS) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Terlalu Pendek",
                        "Judul minimal " + MIN_TEKS + " karakter.");
                return;
            }
            if (lblJudulApp != null) {
                lblJudulApp.setText(judulBaru.trim());
            }
            lblStatusBar.setText("Judul aplikasi diubah menjadi: " + judulBaru.trim());
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            model.simpanDataKeFile();
            lblStatusBar.setText("Data berhasil disimpan ke " + SistemAyamGeprekModel.DEFAULT_FILE_DB + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Tersimpan",
                    "Data pesanan dan pelanggan berhasil disimpan ke " + SistemAyamGeprekModel.DEFAULT_FILE_DB + ".");
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan", e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            try {
                model.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan", e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListPesanan(tfCariPesanan.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : model.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getId() + " - " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihPesanan.getItems().clear();
        for (AyamGeprek a : model.getDaftarPesanan()) {
            cbPilihPesanan.getItems().add(a.getNama() + " - Rp" + String.format("%.0f", a.getHarga()));
        }
        if (!cbPilihPesanan.getItems().isEmpty()) {
            cbPilihPesanan.getSelectionModel().selectFirst();
        }

        taLogTransaksi.setText(model.bacaLogTransaksiTeks());
        lblStatistik.setText("Pesanan: " + model.getJumlahPesanan()
                + " | Pelanggan: " + model.getJumlahPelanggan());
    }

    private void muatListPesanan(String filter) {
        lvPesanan.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<AyamGeprek> semua = model.getDaftarPesanan();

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
        field.setStyle(STYLE_ERROR_BORDER);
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