package com.mycompany.sistemayamgeprek.model;

import com.mycompany.sistemayamgeprek.model.menu.AyamGeprek;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiPenjualan {

    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";

    public void prosesTransaksi(Pelanggan pelanggan, AyamGeprek pesanan) {
        System.out.println("\n=== TRANSAKSI PENJUALAN ===");
        System.out.println("\nData Pelanggan:");
        pelanggan.tampilkanInfo();
        System.out.println("\nData Pesanan:");
        pesanan.tampilkanInfo();
        pesanan.deskripsiKhusus();
        System.out.println("\nTotal Pembayaran: Rp" + String.format("%.0f", pesanan.getHarga()));
        System.out.println("Status: Transaksi berhasil!");

        try {
            catatTransaksi(pelanggan, pesanan, LocalDate.now(), DEFAULT_FILE_LOG);
            System.out.println("Riwayat transaksi berhasil disimpan.");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan log: " + e.getMessage());
        }
    }

    public static String catatTransaksi(Pelanggan pelanggan, AyamGeprek pesanan,
            LocalDate tanggal, String pathLog) throws IOException {
        if (pelanggan == null || pesanan == null || tanggal == null) {
            throw new IllegalArgumentException("Data transaksi tidak boleh kosong.");
        }

        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pelanggan.getId()).append(" - ").append(pelanggan.getNama()).append("\n");
        struk.append("Pesanan   : ").append(pesanan.getNama()).append("\n");
        struk.append("Harga     : Rp").append(String.format("%.0f", pesanan.getHarga())).append("\n");
        struk.append("Tanggal   : ").append(tanggal).append("\n");
        struk.append("Status    : Berhasil dicatat.\n");

        try (FileWriter fw = new FileWriter(pathLog, true)) {
            fw.write("[" + tanggal + "] Pelanggan: " + pelanggan.getId() + " - " + pelanggan.getNama()
                    + " | Menu: " + pesanan.getNama()
                    + " | Total: Rp" + String.format("%.0f", pesanan.getHarga()) + "\n");
        }
        return struk.toString();
    }
}