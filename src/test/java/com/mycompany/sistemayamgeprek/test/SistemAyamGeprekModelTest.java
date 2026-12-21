package com.mycompany.sistemayamgeprek.test;

import com.mycompany.sistemayamgeprek.model.menu.GeprekBiasa;
import com.mycompany.sistemayamgeprek.model.exception.PesananTidakDitemukanException;
import com.mycompany.sistemayamgeprek.model.SistemAyamGeprekModel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.After;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;
    
public class SistemAyamGeprekModelTest {

    private Path tempDb;
    private Path tempLog;
    private SistemAyamGeprekModel model;

    @Before
    public void setUp() throws IOException {
        tempDb = Files.createTempFile("test_ayamgeprek_", ".dat");
        tempLog = Files.createTempFile("test_log_transaksi_", ".txt");
        model = new SistemAyamGeprekModel(tempDb.toString(), tempLog.toString());
        model.isiDataAwal();
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempDb);
        Files.deleteIfExists(tempLog);
    }

    @Test
    public void testTambahDanCariPesanan() throws PesananTidakDitemukanException {
        int jumlahAwal = model.getJumlahPesanan();
        model.tambahPesanan(new GeprekBiasa("Geprek Sambal Matah", 18000, "Pedas"));

        assertEquals(jumlahAwal + 1, model.getJumlahPesanan());
        assertEquals("Geprek Sambal Matah", model.cariPesanan("geprek sambal matah").getNama());
    }

    @Test(expected = PesananTidakDitemukanException.class)
    public void testCariPesananTidakAdaMelemparException() throws PesananTidakDitemukanException {
        model.cariPesanan("Menu Gaib");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRatingDiluarRentangDitolak() {
        model.beriRatingPesanan(0, 6);
    }

    @Test
    public void testSimpanDanMuatUlangData() throws IOException, ClassNotFoundException {
        model.simpanDataKeFile();

        SistemAyamGeprekModel modelBaru = new SistemAyamGeprekModel(tempDb.toString(), tempLog.toString());
        modelBaru.muatDataDariFile();

        assertEquals(model.getJumlahPesanan(), modelBaru.getJumlahPesanan());
        assertEquals(model.getJumlahPelanggan(), modelBaru.getJumlahPelanggan());
        assertTrue(modelBaru.getJumlahPesanan() > 0);
    }
}