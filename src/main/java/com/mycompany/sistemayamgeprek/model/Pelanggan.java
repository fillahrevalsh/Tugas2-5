package com.mycompany.sistemayamgeprek.model;

import java.io.Serializable;

public class Pelanggan implements Serializable {
    
    private static final long serialVersionUID = 1L;
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    
    private String id;
    private String nama;
    private String email;

    public Pelanggan(String id, String nama, String email) {
        this.id = id;
        this.nama = nama;
        this.email = email;
    }

    public String getEmail() {
        return (email == null || email.isBlank()) ? "-" : email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    
    
    public Pelanggan(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void tampilkanInfo() {
        System.out.println("ID Pelanggan: " + id);
        System.out.println("Nama Pelanggan: " + nama);
    }
}
