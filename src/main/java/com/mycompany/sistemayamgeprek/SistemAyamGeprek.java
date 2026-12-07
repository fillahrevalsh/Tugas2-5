package com.mycompany.sistemayamgeprek;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SistemAyamGeprek extends Application {

    private ArrayList<AyamGeprek> daftarPesanan;
    private HashMap<String, Pelanggan> dataPelanggan;
    private Dapur dapur;
    private Scanner input;

    // Komponen Stage & Multi-Scene
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // Komponen Dashboard yang diperbarui dinamis
    private Label lblKasirAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarPesanan;
    private TextField tfCari;
    private ComboBox<String> cbPelanggan;
    private ComboBox<String> cbPilihPesanan;

    public ArrayList<AyamGeprek> getDaftarPesanan() {
        return this.daftarPesanan;
    }

    public ArrayList<Pelanggan> getDaftarPelanggan() {
        return new ArrayList<>(this.dataPelanggan.values());
    }

    public boolean isPelangganTerdaftar(String id) {
        return dataPelanggan.containsKey(id);
    }

    public void hapusPesanan(int index) {
        if (index < 0 || index >= daftarPesanan.size()) {
            throw new IndexOutOfBoundsException("Indeks pesanan tidak valid.");
        }
        daftarPesanan.remove(index);
    }

    public String getLogTransaksiTeks() {
        return bacaLogTransaksiTeks();
    }

    public javafx.scene.Parent muatSceneDashboardFXML(String namaPetugas, Runnable onLogout) throws java.io.IOException {
        java.net.URL fxmlUrl = getClass().getResource("/com/mycompany/sistemayamgeprek/DashboardView.fxml");
        if (fxmlUrl == null) {
            throw new java.io.FileNotFoundException("File DashboardView.fxml tidak ditemukan di resources/com/mycompany/sistemayamgeprek/");
        }
        javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(fxmlUrl);
        javafx.scene.Parent root = loader.load();
        DashboardController controller = loader.getController();
        controller.initData(this, namaPetugas, onLogout);
        return root;
    }

    public SistemAyamGeprek() {
        daftarPesanan = new ArrayList<>();
        dataPelanggan = new HashMap<>();
        dapur = new Dapur("Dapur Utama Ayam Geprek", 50);
        input = new Scanner(System.in);
    }

    // ==================== AGGREGATION: PESANAN ====================

    public void tambahPesanan(AyamGeprek pesanan) {
        daftarPesanan.add(pesanan);
        System.out.println("Pesanan berhasil ditambahkan!");
    }

    public void tampilkanPesanan() {
        System.out.println("\n=== DAFTAR PESANAN AYAM GEPREK ===");
        if (daftarPesanan.isEmpty()) {
            System.out.println("Belum ada pesanan.");
            return;
        }
        for (int i = 0; i < daftarPesanan.size(); i++) {
            System.out.println("\nNomor Pesanan: " + (i + 1));
            daftarPesanan.get(i).tampilkanInfo();
            daftarPesanan.get(i).deskripsiKhusus();
        }
    }

    // ==================== PENCARIAN PESANAN ====================

    public AyamGeprek cariPesanan(String nama) throws PesananTidakDitemukanException {
        for (AyamGeprek pesanan : daftarPesanan) {
            if (pesanan.getNama().equalsIgnoreCase(nama)) {
                return pesanan;
            }
        }
        throw new PesananTidakDitemukanException(
                "Pesanan dengan nama \"" + nama + "\" tidak ditemukan.");
    }

    public AyamGeprek cariPesanan(double harga) throws PesananTidakDitemukanException {
        for (AyamGeprek pesanan : daftarPesanan) {
            if (pesanan.getHarga() == harga) {
                return pesanan;
            }
        }
        throw new PesananTidakDitemukanException(
                "Pesanan dengan harga tersebut tidak ditemukan.");
    }

    // ==================== AGGREGATION: PELANGGAN ====================

    public void tambahPelanggan(Pelanggan pelanggan) {
        if (dataPelanggan.containsKey(pelanggan.getId())) {
            System.out.println("ID pelanggan sudah digunakan.");
        } else {
            dataPelanggan.put(pelanggan.getId(), pelanggan);
            System.out.println("Pelanggan berhasil ditambahkan!");
        }
    }

    public Pelanggan cariPelanggan(String id) {
        if (dataPelanggan.containsKey(id)) {
            return dataPelanggan.get(id);
        }
        return null;
    }

    public void tampilkanPelanggan() {
        System.out.println("\n=== DAFTAR PELANGGAN ===");
        if (dataPelanggan.isEmpty()) {
            System.out.println("Belum ada pelanggan.");
            return;
        }
        for (Pelanggan pelanggan : dataPelanggan.values()) {
            pelanggan.tampilkanInfo();
            System.out.println("------------------------");
        }
    }

    // ==================== COMPOSITION: DAPUR ====================

    public void tampilkanDapur() {
        System.out.println("\n=== INFORMASI DAPUR ===");
        dapur.tampilkanInfo();
    }

    // ==================== POLYMORPHISM DAN INTERFACE ====================

    public void prosesPesanan(AyamGeprek pesanan) {
        System.out.println("\n=== PROSES PEMESANAN ===");
        pesanan.tampilkanInfo();
        pesanan.caraPesan();
        if (pesanan instanceof BisaDipesan) {
            BisaDipesan dapatDipesan = (BisaDipesan) pesanan;
            dapatDipesan.prosesPemesanan();
        }
        if (pesanan instanceof BisaDiberiTopping) {
            BisaDiberiTopping dapatTopping = (BisaDiberiTopping) pesanan;
            dapatTopping.tambahTopping();
        }
        System.out.println("Proses pemesanan selesai.");
    }

    // ==================== SERIALIZATION & DESERIALIZATION ====================

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_ayamgeprek.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            mesinPembeku.writeObject(daftarPesanan);
            mesinPembeku.writeObject(dataPelanggan);
            mesinPembeku.close();
            System.out.println("\nData pesanan dan pelanggan berhasil disimpan!");
            System.out.println("File: data_ayamgeprek.dat");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            FileInputStream fileMasuk = new FileInputStream("data_ayamgeprek.dat");
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);
            daftarPesanan = (ArrayList<AyamGeprek>) mesinPembangkit.readObject();
            dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();
            mesinPembangkit.close();
            System.out.println("\nData pesanan berhasil dimuat!");
            System.out.println("Data pelanggan berhasil dimuat!");
        } catch (FileNotFoundException e) {
            System.out.println("File data belum tersedia.");
        } catch (IOException e) {
            System.out.println("Gagal membaca data: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Class tidak ditemukan: " + e.getMessage());
        }
    }

    // ==================== MEMBACA LOG TRANSAKSI ====================

    public void bacaLogTransaksi() {
        try {
            File fileLog = new File("log_transaksi.txt");
            Scanner mesinBaca = new Scanner(fileLog);
            System.out.println("\n=== RIWAYAT TRANSAKSI ===");
            while (mesinBaca.hasNextLine()) {
                String barisTeks = mesinBaca.nextLine();
                System.out.println(barisTeks);
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("File log transaksi belum ditemukan.");
        }
    }

    // ==================== DATA AWAL ====================

    public void isiDataAwal() {
        tambahPesanan(new GeprekBiasa("Geprek Original", 15000, "Sedang"));
        tambahPesanan(new PaketGeprek("Paket Hemat", 20000, "Nasi dan Es Teh"));
        tambahPesanan(new GeprekKeju("Geprek Keju", 22000, "Mozzarella"));
        tambahPesanan(new GeprekBiasa("Geprek Pedas", 17000, "Pedas"));
        tambahPesanan(new PaketGeprek("Paket Komplit", 25000, "Nasi dan Minuman"));

        tambahPelanggan(new Pelanggan("P001", "Budi"));
        tambahPelanggan(new Pelanggan("P002", "Siti"));
        tambahPelanggan(new Pelanggan("P003", "Andi"));
    }

    // ==================== HELPER TEKS UNTUK GUI ====================

    private String formatPesananGUI(AyamGeprek p) {
        return p.getNama() + " | Rp" + String.format("%.0f", p.getHarga())
                + " | Jenis: " + p.getClass().getSimpleName();
    }

    private String getSemuaPesananTeks() {
        if (daftarPesanan.isEmpty()) {
            return "Belum ada pesanan yang tersimpan.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            sb.append(i + 1).append(". ").append(formatPesananGUI(daftarPesanan.get(i))).append("\n");
        }
        return sb.toString();
    }

    private String cariPesananLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaPesananTeks();
        }
        String key = kataKunci.trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (AyamGeprek p : daftarPesanan) {
            if (formatPesananGUI(p).toLowerCase().contains(key)) {
                sb.append(nomor++).append(". ").append(formatPesananGUI(p)).append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada pesanan yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    private String bacaLogTransaksiTeks() {
        File fileLog = new File("log_transaksi.txt");
        if (!fileLog.exists()) {
            return "File log transaksi belum ditemukan.";
        }
        StringBuilder sb = new StringBuilder("=== RIWAYAT TRANSAKSI ===\n");
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "File log transaksi belum ditemukan.";
        }
        return sb.toString();
    }

    // ==================== JAVAFX STAGE & SCENE ====================

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        muatDataDariFile();
        if (daftarPesanan.isEmpty() && dataPelanggan.isEmpty()) {
            System.out.println("\nMemasukkan data awal...");
            isiDataAwal();
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Sistem Ayam Geprek - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #fff7ed;");

        Label lblJudul = new Label("SISTEM PENJUALAN AYAM GEPREK");
        lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #9a3412;");

        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #57534e;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #ea580c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e7e5e4; -fx-text-fill: #1c1917;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 430, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                try {
                    javafx.scene.Parent rootDashboard = muatSceneDashboardFXML(user, () -> {
                        primaryStage.setTitle("Sistem Ayam Geprek - Login Petugas");
                        primaryStage.setScene(sceneLogin);
                        primaryStage.setResizable(false);
                        primaryStage.setMinWidth(430);
                        primaryStage.setMinHeight(320);
                        primaryStage.setWidth(430);
                        primaryStage.setHeight(330);
                        primaryStage.centerOnScreen();
                    });

                    Scene sceneDashboardFXML = new Scene(rootDashboard, 960, 650);
                    primaryStage.setTitle("Sistem Ayam Geprek - Dashboard Utama");
                    primaryStage.setScene(sceneDashboardFXML);
                    primaryStage.setResizable(true);
                    primaryStage.setMinWidth(880);
                    primaryStage.setMinHeight(580);
                    primaryStage.centerOnScreen();

                    tfUsername.clear();
                    pfPassword.clear();
                    lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                    lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");
                } catch (IOException e) {
                    DialogHelper.tampilkanAlert(
                            AlertType.ERROR,
                            "Gagal Memuat FXML",
                            "DashboardView.fxml tidak dapat dimuat: " + e.getMessage());
                }
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // 1. ActionEvent
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");
        });

        // 2. MouseEvent (Hover)
        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #c2410c; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #ea580c; -fx-text-fill: white; -fx-font-weight: bold;"));

        // 3. KeyEvent (Shortcut ESC)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    // SCENE 2: DASHBOARD UTAMA (BorderPane, HBox, VBox, GridPane)
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // ZONA TOP: Navbar (HBox)
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #9a3412;");

        Label lblAppTitle = new Label("SISTEM PENJUALAN AYAM GEPREK - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblKasirAktif = new Label("Petugas: -");
        lblKasirAktif.setStyle("-fx-text-fill: #ffedd5; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblKasirAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // ZONA LEFT: Sidebar Ringkasan, Transaksi & Aksi File (VBox)
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(240);
        sidebar.setStyle("-fx-background-color: #ffedd5; -fx-border-color: #fed7aa; -fx-border-width: 0 1 0 0;");

        Label lblPanel = new Label("RINGKASAN & DAPUR");
        lblPanel.setStyle("-fx-font-weight: bold; -fx-text-fill: #9a3412;");

        lblStatistik = new Label();
        lblStatistik.setWrapText(true);
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #292524;");

        Label lblTransaksi = new Label("TRANSAKSI PENJUALAN");
        lblTransaksi.setStyle("-fx-font-weight: bold; -fx-text-fill: #9a3412; -fx-padding: 6 0 0 0;");

        cbPelanggan = new ComboBox<>();
        cbPelanggan.setMaxWidth(Double.MAX_VALUE);

        cbPilihPesanan = new ComboBox<>();
        cbPilihPesanan.setMaxWidth(Double.MAX_VALUE);

        Button btnProsesTransaksi = new Button("Proses Transaksi");
        btnProsesTransaksi.setMaxWidth(Double.MAX_VALUE);
        btnProsesTransaksi.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnLihatLog = new Button("Lihat Log Transaksi");
        btnLihatLog.setMaxWidth(Double.MAX_VALUE);

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHint = new Label("Tip: Klik ganda area daftar pesanan untuk refresh cepat.");
        lblHint.setWrapText(true);
        lblHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");

        sidebar.getChildren().addAll(
                lblPanel, lblStatistik,
                lblTransaksi, new Label("Pelanggan:"), cbPelanggan,
                new Label("Pesanan:"), cbPilihPesanan,
                btnProsesTransaksi, btnLihatLog, btnSimpanFile, btnRefresh, lblHint
        );
        rootDashboard.setLeft(sidebar);

        // ZONA CENTER: Form Tambah Pesanan, Search & Daftar Pesanan (VBox + GridPane + HBox)
        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(16));

        Label lblFormHeader = new Label("Tambah Pesanan Ayam Geprek");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #9a3412;");

        GridPane gridPesanan = new GridPane();
        gridPesanan.setHgap(10);
        gridPesanan.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Geprek Biasa", "Paket Geprek", "Geprek Keju");
        cbJenis.setValue("Geprek Biasa");
        cbJenis.setPrefWidth(230);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Geprek Sambal Matah");
        tfNama.setPrefWidth(230);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 18000");

        Label lblKhusus = new Label("Level Pedas:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: Extra Pedas");

        Button btnTambah = new Button("Tambah Pesanan");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridPesanan.add(new Label("Jenis Pesanan:"), 0, 0);
        gridPesanan.add(cbJenis, 1, 0);
        gridPesanan.add(new Label("Nama Pesanan:"), 0, 1);
        gridPesanan.add(tfNama, 1, 1);
        gridPesanan.add(new Label("Harga (Rp):"), 0, 2);
        gridPesanan.add(tfHarga, 1, 2);
        gridPesanan.add(lblKhusus, 0, 3);
        gridPesanan.add(tfKhusus, 1, 3);
        gridPesanan.add(btnTambah, 1, 4);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama pesanan / harga / jenis untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Pesanan:"), tfCari);

        taDaftarPesanan = new TextArea();
        taDaftarPesanan.setEditable(false);
        taDaftarPesanan.setPrefRowCount(10);
        taDaftarPesanan.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarPesanan, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridPesanan, barCari, taDaftarPesanan);
        rootDashboard.setCenter(kontenUtama);

        // ZONA BOTTOM: Status Bar (HBox)
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f5f5f4; -fx-border-color: #d6d3d1; -fx-border-width: 1 0 0 0;");

        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #292524;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // ==================== EVENT HANDLER DASHBOARD ====================

        // 1. ActionEvent: Ubah label & prompt sesuai jenis pesanan
        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Geprek Biasa".equals(jenis)) {
                lblKhusus.setText("Level Pedas:");
                tfKhusus.setPromptText("Contoh: Extra Pedas");
            } else if ("Paket Geprek".equals(jenis)) {
                lblKhusus.setText("Isi Paket:");
                tfKhusus.setPromptText("Contoh: Nasi dan Es Teh");
            } else {
                lblKhusus.setText("Jenis Keju:");
                tfKhusus.setPromptText("Contoh: Mozzarella");
            }
        });

        // 2. ActionEvent: Tambah Pesanan
        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                String khusus = tfKhusus.getText().trim();

                if (nama.isEmpty() || tfHarga.getText().trim().isEmpty() || khusus.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                double harga = Double.parseDouble(tfHarga.getText().trim());
                if (harga <= 0) {
                    lblStatusBar.setText("Gagal: Harga harus lebih dari 0!");
                    return;
                }

                if ("Geprek Biasa".equals(jenis)) {
                    tambahPesanan(new GeprekBiasa(nama, harga, khusus));
                } else if ("Paket Geprek".equals(jenis)) {
                    tambahPesanan(new PaketGeprek(nama, harga, khusus));
                } else {
                    tambahPesanan(new GeprekKeju(nama, harga, khusus));
                }

                tfNama.clear();
                tfHarga.clear();
                tfKhusus.clear();
                perbaruiTampilanGUI();
                lblStatusBar.setText("Sukses: Pesanan \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga harus berupa angka!");
            }
        });

        // 3. ActionEvent: Proses Transaksi Penjualan & simpan log
        btnProsesTransaksi.setOnAction(event -> {
            int idxPelanggan = cbPelanggan.getSelectionModel().getSelectedIndex();
            int idxPesanan = cbPilihPesanan.getSelectionModel().getSelectedIndex();

            if (idxPelanggan < 0 || idxPesanan < 0 || daftarPesanan.isEmpty()) {
                lblStatusBar.setText("Gagal: Pilih pelanggan dan pesanan terlebih dahulu.");
                return;
            }

            ArrayList<Pelanggan> listPelanggan = new ArrayList<>(dataPelanggan.values());
            Pelanggan pelanggan = listPelanggan.get(idxPelanggan);
            AyamGeprek pesanan = daftarPesanan.get(idxPesanan);

            prosesPesanan(pesanan);
            TransaksiPenjualan transaksi = new TransaksiPenjualan();
            transaksi.prosesTransaksi(pelanggan, pesanan);

            taDaftarPesanan.setText(
                    "TRANSAKSI BERHASIL\n"
                    + "Pelanggan : " + pelanggan.getId() + " - " + pelanggan.getNama() + "\n"
                    + "Pesanan   : " + formatPesananGUI(pesanan) + "\n"
                    + "Total     : Rp" + String.format("%.0f", pesanan.getHarga()) + "\n\n"
                    + "=== DAFTAR PESANAN TERKINI ===\n"
                    + getSemuaPesananTeks()
            );
            lblStatusBar.setText("Transaksi berhasil & tersimpan ke log_transaksi.txt.");
        });

        // 4. ActionEvent: Lihat Log, Simpan Data, Refresh, Logout
        btnLihatLog.setOnAction(event -> {
            taDaftarPesanan.setText(bacaLogTransaksiTeks());
            lblStatusBar.setText("Menampilkan riwayat dari log_transaksi.txt.");
        });

        btnSimpanFile.setOnAction(event -> {
            simpanDataKeFile();
            lblStatusBar.setText("Data pesanan dan pelanggan berhasil disimpan ke data_ayamgeprek.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanGUI();
            lblStatusBar.setText("Daftar pesanan berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            simpanDataKeFile();
            primaryStage.setTitle("Sistem Ayam Geprek - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(430);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(430);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        // 5. KeyEvent: Live Search
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarPesanan.setText(cariPesananLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // 6. MouseEvent: Hover tombol & Double-click TextArea
        btnTambah.setOnMouseEntered(event ->
                btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarPesanan.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanGUI();
                lblStatusBar.setText("Double-click terdeteksi: Daftar pesanan disegarkan.");
            }
        });

        return new Scene(rootDashboard, 900, 600);
    }

    private void perbaruiTampilanGUI() {
        taDaftarPesanan.setText(getSemuaPesananTeks());
        lblStatistik.setText(
                "Dapur: Dapur Utama Ayam Geprek\n"
                + "Total Pesanan   : " + daftarPesanan.size() + "\n"
                + "Total Pelanggan : " + dataPelanggan.size()
        );

        cbPelanggan.getItems().clear();
        for (Pelanggan p : dataPelanggan.values()) {
            cbPelanggan.getItems().add(p.getId() + " - " + p.getNama());
        }
        if (!cbPelanggan.getItems().isEmpty()) {
            cbPelanggan.getSelectionModel().selectFirst();
        }

        cbPilihPesanan.getItems().clear();
        for (AyamGeprek a : daftarPesanan) {
            cbPilihPesanan.getItems().add(a.getNama() + " (Rp" + String.format("%.0f", a.getHarga()) + ")");
        }
        if (!cbPilihPesanan.getItems().isEmpty()) {
            cbPilihPesanan.getSelectionModel().selectFirst();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}