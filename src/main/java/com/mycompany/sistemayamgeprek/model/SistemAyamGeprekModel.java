package com.mycompany.sistemayamgeprek.model;

import com.mycompany.sistemayamgeprek.model.exception.PesananTidakDitemukanException;
import com.mycompany.sistemayamgeprek.model.menu.AyamGeprek;
import com.mycompany.sistemayamgeprek.model.menu.GeprekBiasa;
import com.mycompany.sistemayamgeprek.model.menu.GeprekKeju;
import com.mycompany.sistemayamgeprek.model.menu.PaketGeprek;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

public class SistemAyamGeprekModel {

    public static final String DEFAULT_FILE_DB = "data_ayamgeprek.dat";
    public static final String DEFAULT_FILE_LOG = TransaksiPenjualan.DEFAULT_FILE_LOG;
    public static final int RATING_MIN = 1;
    public static final int RATING_MAX = 5;

    private final String fileDb;
    private final String fileLog;
    private ArrayList<AyamGeprek> daftarPesanan;
    private HashMap<String, Pelanggan> dataPelanggan;

    public SistemAyamGeprekModel() {
        this(DEFAULT_FILE_DB, DEFAULT_FILE_LOG);
    }

    public SistemAyamGeprekModel(String fileDb, String fileLog) {
        this.fileDb = fileDb;
        this.fileLog = fileLog;
        this.daftarPesanan = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void isiDataAwal() {
        tambahPesanan(new GeprekBiasa("Geprek Original", 15000, "Sedang"));
        tambahPesanan(new PaketGeprek("Paket Hemat", 20000, "Nasi dan Es Teh"));
        tambahPesanan(new GeprekKeju("Geprek Keju", 22000, "Mozzarella"));
        tambahPelanggan(new Pelanggan("P001", "Budi", "budi@unila.ac.id"));
        tambahPelanggan(new Pelanggan("P002", "Siti", "siti@unila.ac.id"));
    }

    public void tambahPesanan(AyamGeprek pesanan) {
        if (pesanan == null) {
            throw new IllegalArgumentException("Pesanan tidak boleh null.");
        }
        daftarPesanan.add(pesanan);
    }

    public void hapusPesanan(int index) {
        if (index < 0 || index >= daftarPesanan.size()) {
            throw new IndexOutOfBoundsException("Indeks pesanan tidak valid.");
        }
        daftarPesanan.remove(index);
    }

    public AyamGeprek getPesanan(int index) {
        if (index < 0 || index >= daftarPesanan.size()) {
            throw new IndexOutOfBoundsException("Indeks pesanan tidak valid.");
        }
        return daftarPesanan.get(index);
    }

    public List<AyamGeprek> getDaftarPesanan() {
        return Collections.unmodifiableList(this.daftarPesanan);
    }

    public int getJumlahPesanan() {
        return this.daftarPesanan.size();
    }

    public AyamGeprek cariPesanan(String nama) throws PesananTidakDitemukanException {
        if (nama == null || nama.isBlank()) {
            throw new PesananTidakDitemukanException("Nama pesanan tidak boleh kosong.");
        }
        for (AyamGeprek a : daftarPesanan) {
            if (a.getNama().equalsIgnoreCase(nama.trim())) {
                return a;
            }
        }
        throw new PesananTidakDitemukanException("Pesanan \"" + nama.trim() + "\" tidak ditemukan.");
    }

    public void beriRatingPesanan(int index, int bintang) {
        if (bintang < RATING_MIN || bintang > RATING_MAX) {
            throw new IllegalArgumentException("Rating harus antara " + RATING_MIN + " sampai " + RATING_MAX + ".");
        }
        AyamGeprek target = getPesanan(index);
        target.setRating(bintang);
    }

    public void tambahPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan tidak boleh null.");
        }
        if (dataPelanggan.containsKey(pelanggan.getId())) {
            throw new IllegalArgumentException("ID pelanggan \"" + pelanggan.getId() + "\" sudah terdaftar.");
        }
        dataPelanggan.put(pelanggan.getId(), pelanggan);
    }

    public Pelanggan cariPelanggan(String id) {
        if (id == null) {
            return null;
        }
        return dataPelanggan.get(id.trim());
    }

    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPelanggan.values()));
    }

    public int getJumlahPelanggan() {
        return this.dataPelanggan.size();
    }

    public String prosesTransaksi(String idPelanggan, int indexPesanan, LocalDate tanggal) throws IOException {
        if (idPelanggan == null || idPelanggan.isBlank() || tanggal == null) {
            throw new IllegalArgumentException("ID pelanggan dan tanggal transaksi wajib diisi.");
        }
        Pelanggan pelanggan = cariPelanggan(idPelanggan);
        if (pelanggan == null) {
            throw new IllegalArgumentException("ID pelanggan \"" + idPelanggan.trim() + "\" belum terdaftar.");
        }
        AyamGeprek pesanan = getPesanan(indexPesanan);
        return TransaksiPenjualan.catatTransaksi(pelanggan, pesanan, tanggal, fileLog);
    }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDb))) {
            oos.writeObject(this.daftarPesanan);
            oos.writeObject(this.dataPelanggan);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File file = new File(fileDb);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            this.daftarPesanan = (ArrayList<AyamGeprek>) ois.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) ois.readObject();
        }
    }

    public String bacaLogTransaksiTeks() {
        File file = new File(fileLog);
        if (!file.exists()) {
            return "Belum ada catatan transaksi pada " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                sb.append(sc.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}