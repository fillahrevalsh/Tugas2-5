package com.mycompany.sistemayamgeprek;

import java.io.Serializable;

public abstract class AyamGeprek implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nama;
    private double harga;
    private static int jumlahPesanan = 0;
    protected String kategori = "Umum";
    protected java.time.LocalDate tanggalMasuk;
    protected String catatan = "-";
    protected boolean tersedia = true;
    protected int rating = 0;

    public String getKategori() {
        return (kategori == null || kategori.isBlank()) ? "Umum" : kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public java.time.LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(java.time.LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getCatatan() {
        return (catatan == null || catatan.isBlank()) ? "-" : catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getDetailLengkap() {
        String tgl = (tanggalMasuk != null) ? tanggalMasuk.toString() : "-";
        String status = tersedia ? "Tersedia" : "Habis / Tidak Tersedia";
        String infoRating = (rating > 0) ? (rating + "/5") : "Belum ada";
        return "Menu     : " + getNama()
                + "\nHarga    : Rp" + String.format("%.0f", getHarga())
                + "\nKategori : " + getKategori()
                + "\nTgl Masuk: " + tgl
                + "\nStatus   : " + status
                + "\nRating   : " + infoRating
                + "\nCatatan  : " + getCatatan();
    }
    
    
    
    public AyamGeprek(String nama, double harga) {
        this.nama = nama;
        this.harga = harga;
        jumlahPesanan++;
    }

    public String getNama() {
        return nama;
    }

    public double getHarga() {
        return harga;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public static int getJumlahPesanan() {
        return jumlahPesanan;
    }

    public void tampilkanInfo() {
        System.out.println("Nama Pesanan: " + nama);
        System.out.println("Harga: Rp" + String.format("%.0f", harga));
    }

    public void caraPesan() {
        System.out.println("Pesanan diproses oleh sistem.");
    }

    public abstract void deskripsiKhusus();
}
