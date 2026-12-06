package ui;

import model.TempatPenampungan;
import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Data TPS: tambah, ubah, hapus (FR-01). */
public class TpsPanel extends Halaman {

    private final DefaultTableModel model = Tema.modelTabel("ID", "Nama TPS", "Lokasi", "Kapasitas (kg)", "Terisi (kg)", "Prioritas");
    private final JTable tabel = Tema.tabel(model, 5);
    private final JTextField fNama = Tema.isian(16);
    private final JTextField fLokasi = Tema.isian(20);
    private final JTextField fKapasitas = Tema.isian(8);

    public TpsPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Data TPS");
        setBackground(Tema.BG_APP);
        setOpaque(true);

        JButton tambah = Tema.tombol("Tambah", false, true);
        JButton ubahBtn = Tema.tombol("Ubah terpilih", true);
        JButton hapus = Tema.tombol("Hapus terpilih", false);

        JPanel form = Tema.formDuaBaris(
                new Component[]{
                        Tema.kolomForm("Nama TPS", fNama),
                        Tema.kolomForm("Lokasi", fLokasi),
                        Tema.kolomForm("Kapasitas (kg)", fKapasitas)
                },
                tambah, ubahBtn, hapus
        );
        JPanel kartuForm = Tema.kartu(new BorderLayout(0, 8));
        kartuForm.add(Tema.judulKartu("Tambah / Ubah TPS"), BorderLayout.NORTH);
        kartuForm.add(form, BorderLayout.CENTER);

        JPanel kartuTabel = Tema.kartu(new BorderLayout(0, 10));
        kartuTabel.add(Tema.judulKartu("Daftar TPS"), BorderLayout.NORTH);
        kartuTabel.add(Tema.gulung(tabel), BorderLayout.CENTER);

        JPanel utama = new JPanel(new BorderLayout(0, 16));
        utama.setOpaque(false);
        utama.setBorder(new EmptyBorder(16, 20, 18, 20));
        utama.add(kartuForm, BorderLayout.NORTH);
        utama.add(kartuTabel, BorderLayout.CENTER);
        add(utama, BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> isiFormDariBaris());
        tambah.addActionListener(e -> tambah());
        ubahBtn.addActionListener(e -> ubahTerpilih());
        hapus.addActionListener(e -> hapusTerpilih());
        refresh();
    }

    private String idTerpilih() {
        int r = tabel.getSelectedRow();
        return r < 0 ? null : (String) model.getValueAt(r, 0);
    }

    private void isiFormDariBaris() {
        String id = idTerpilih();
        if (id == null) {
            return;
        }
        TempatPenampungan t = service.ambilTps(id);
        fNama.setText(t.getNama());
        fLokasi.setText(t.getLokasi());
        fKapasitas.setText(String.valueOf(t.getKapasitas()));
    }

    private void tambah() {
        try {
            double kap = Tema.parseAngka(fKapasitas.getText(), "Kapasitas");
            String id = Tema.idBaru("TPS", service.getDaftarTps().stream().map(TempatPenampungan::getId).toList());
            service.tambahTps(new TempatPenampungan(id, fNama.getText(), fLokasi.getText(), kap));
            fNama.setText("");
            fLokasi.setText("");
            fKapasitas.setText("");
            ubah.run();
        } catch (IllegalArgumentException ex) {
            Tema.galat(this, ex.getMessage());
        }
    }

    private void ubahTerpilih() {
        String id = idTerpilih();
        if (id == null) {
            Tema.galat(this, "Pilih satu baris TPS terlebih dulu.");
            return;
        }
        try {
            TempatPenampungan t = service.ambilTps(id);
            double kap = Tema.parseAngka(fKapasitas.getText(), "Kapasitas");
            t.setNama(fNama.getText());
            t.setLokasi(fLokasi.getText());
            t.setKapasitas(kap);
            ubah.run();
        } catch (IllegalArgumentException ex) {
            Tema.galat(this, ex.getMessage());
        }
    }

    private void hapusTerpilih() {
        String id = idTerpilih();
        if (id == null) {
            Tema.galat(this, "Pilih satu baris TPS terlebih dulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus TPS " + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.hapusTps(id);
            ubah.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.galat(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (TempatPenampungan t : service.getDaftarTps()) {
            model.addRow(new Object[]{t.getId(), t.getNama(), t.getLokasi(), t.getKapasitas(),
                    t.getVolumeTerisi(), t.getPrioritas().getLabel()});
        }
    }
}