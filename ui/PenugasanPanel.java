package ui;

import exception.KendaraanTidakSesuaiException;
import model.Kendaraan;
import model.Penugasan;
import model.Petugas;
import model.TempatPenampungan;
import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** Penugasan kendaraan (UC-02) dan penyelesaian pengangkutan (UC-03). */
public class PenugasanPanel extends Halaman {

    private final JComboBox<TempatPenampungan> cTps = Tema.pilihan();
    private final JComboBox<Kendaraan> cKendaraan = Tema.pilihan();
    private final JComboBox<Petugas> cPetugas = Tema.pilihan();
    private final JTextField fTanggal = Tema.isian(9);
    private final JTextField fJam = Tema.isian(5);
    private final JTextField fVolume = Tema.isian(8);
    private final DefaultTableModel model =
            Tema.modelTabel("ID", "TPS", "Kendaraan", "Petugas", "Jadwal", "Status", "Terangkut (kg)");
    private final JTable tabel = Tema.tabel(model, 5);

    public PenugasanPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Penugasan");
        setBackground(Tema.BG_APP);
        setOpaque(true);

        Tema.teks(cTps, t -> t.getNama() + " (" + t.getPrioritas().getLabel() + ", "
                + String.format("%.0f", t.getVolumeTerisi()) + " kg)");
        Tema.teks(cKendaraan, k -> k.getPlatNomor() + " - " + k.getJenisKendaraan() + " (" + String.format("%.0f", k.getKapasitas()) + " kg)");
        Tema.teks(cPetugas, Petugas::getNama);
        fTanggal.setText(LocalDate.now().toString());
        fJam.setText("08:00");

        JPanel form = Tema.kartu(new GridLayout(2, 1, 0, 12));
        form.add(Tema.judulKartu("Buat Penugasan Baru"));
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        baris1.setOpaque(false);
        baris1.add(Tema.kolomForm("TPS (terurut prioritas)", cTps));
        baris1.add(Tema.kolomForm("Kendaraan tersedia", cKendaraan));
        baris1.add(Tema.kolomForm("Petugas", cPetugas));

        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        baris2.setOpaque(false);
        baris2.add(Tema.kolomForm("Tanggal (yyyy-MM-dd)", fTanggal));
        baris2.add(Tema.kolomForm("Jam (HH:mm)", fJam));
        JButton tugaskan = Tema.tombol("Tugaskan", true);
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        bungkus.add(Box.createVerticalStrut(18), BorderLayout.NORTH);
        bungkus.add(tugaskan, BorderLayout.CENTER);
        baris2.add(bungkus);

        JPanel kontenForm = new JPanel(new GridLayout(2, 1, 0, 10));
        kontenForm.setOpaque(false);
        kontenForm.add(baris1);
        kontenForm.add(baris2);
        form.add(kontenForm);

        JPanel kartuTabel = Tema.kartu(new BorderLayout(0, 10));
        kartuTabel.add(Tema.judulKartu("Daftar Penugasan"), BorderLayout.NORTH);
        kartuTabel.add(Tema.gulung(tabel), BorderLayout.CENTER);

        JPanel selesai = Tema.kartu(new FlowLayout(FlowLayout.LEFT, 12, 4));
        selesai.add(Tema.label("Selesaikan penugasan terpilih. Volume terangkut (kg):"));
        selesai.add(fVolume);
        JButton btnSelesai = Tema.tombol("Selesaikan pengangkutan", false, true);
        selesai.add(btnSelesai);

        JPanel utama = new JPanel(new BorderLayout(0, 16));
        utama.setOpaque(false);
        utama.setBorder(new EmptyBorder(16, 20, 18, 20));
        utama.add(form, BorderLayout.NORTH);
        utama.add(kartuTabel, BorderLayout.CENTER);
        utama.add(selesai, BorderLayout.SOUTH);
        add(utama, BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            int r = tabel.getSelectedRow();
            if (r >= 0 && Penugasan.DIJADWALKAN.equals(model.getValueAt(r, 5))) {
                fVolume.setText(String.valueOf(service.ambilPenugasan((String) model.getValueAt(r, 0)).getTps().getVolumeTerisi()));
            }
        });
        tugaskan.addActionListener(e -> tugaskan());
        btnSelesai.addActionListener(e -> selesaikan());
        refresh();
    }

    private void tugaskan() {
        TempatPenampungan t = (TempatPenampungan) cTps.getSelectedItem();
        Kendaraan k = (Kendaraan) cKendaraan.getSelectedItem();
        Petugas p = (Petugas) cPetugas.getSelectedItem();
        if (t == null || k == null || p == null) {
            Tema.galat(this, "Pilih TPS, kendaraan, dan petugas terlebih dulu.");
            return;
        }
        try {
            LocalDate tgl = LocalDate.parse(fTanggal.getText().trim());
            LocalTime jam = LocalTime.parse(fJam.getText().trim());
            service.buatPenugasan(t.getId(), k.getId(), p.getId(), tgl, jam);
            ubah.run();
        } catch (DateTimeParseException ex) {
            Tema.galat(this, "Format tanggal yyyy-MM-dd dan jam HH:mm harus benar.");
        } catch (KendaraanTidakSesuaiException | IllegalArgumentException | IllegalStateException ex) {
            Tema.galat(this, ex.getMessage());
        }
    }

    private void selesaikan() {
        int r = tabel.getSelectedRow();
        if (r < 0 || !Penugasan.DIJADWALKAN.equals(model.getValueAt(r, 5))) {
            Tema.galat(this, "Pilih penugasan berstatus Dijadwalkan.");
            return;
        }
        try {
            double vol = Tema.parseAngka(fVolume.getText(), "Volume terangkut");
            service.selesaikanPengangkutan((String) model.getValueAt(r, 0), vol);
            fVolume.setText("");
            ubah.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.galat(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        cTps.removeAllItems();
        for (TempatPenampungan t : service.urutkanPrioritas()) {
            if (!t.getDaftarSampah().isEmpty()) {
                cTps.addItem(t);
            }
        }
        cKendaraan.removeAllItems();
        for (Kendaraan k : service.getDaftarKendaraan()) {
            if (k.isTersedia()) {
                cKendaraan.addItem(k);
            }
        }
        cPetugas.removeAllItems();
        for (Petugas p : service.getDaftarPetugas()) {
            cPetugas.addItem(p);
        }
        model.setRowCount(0);
        for (Penugasan p : service.getDaftarPenugasan()) {
            model.addRow(new Object[]{p.getId(), p.getTps().getNama(), p.getKendaraan().getPlatNomor(),
                    p.getPetugas().getNama(), p.getJadwal().getTanggal() + " " + p.getJadwal().getJam(),
                    p.getStatus(), p.getVolumeTerangkut()});
        }
    }
}