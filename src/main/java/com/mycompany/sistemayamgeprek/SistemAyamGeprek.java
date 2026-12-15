package com.mycompany.sistemayamgeprek;

import com.mycompany.sistemayamgeprek.controller.DashboardController;
import com.mycompany.sistemayamgeprek.controller.LoginController;
import com.mycompany.sistemayamgeprek.model.SistemAyamGeprekModel;
import com.mycompany.sistemayamgeprek.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class SistemAyamGeprek extends Application {

    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";
    private static final String PATH_CSS = "/css/geprek.css";

    private SistemAyamGeprekModel model;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.model = new SistemAyamGeprekModel();

        try {
            model.muatDataDariFile();
            if (model.getJumlahPesanan() == 0 && model.getJumlahPelanggan() == 0) {
                model.isiDataAwal();
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal: " + e.getMessage());
            model.isiDataAwal();
        }

        primaryStage.setOnCloseRequest(event -> {
            try {
                model.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                        "Gagal menyimpan data saat menutup aplikasi: " + e.getMessage());
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void terapkanTema(Scene scene) {
        java.net.URL css = getClass().getResource(PATH_CSS);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 420, 300);
            terapkanTema(sceneLogin);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("Sistem Ayam Geprek - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.initData(model, namaPetugas, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 960, 650);
            terapkanTema(sceneDashboard);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData);

            primaryStage.setTitle("Sistem Ayam Geprek - Dashboard Utama");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(820);
            primaryStage.setMinHeight(540);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}