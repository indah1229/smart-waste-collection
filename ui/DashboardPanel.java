package ui;

import model.Kendaraan;
import model.Penugasan;
import model.TempatPenampungan;
import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/** Dashboard: ringkasan dan daftar TPS terurut prioritas (FR-05). */
public class DashboardPanel extends Halaman {

    static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JLabel nTps = angka(Tema.DENIM_D);
    private final JLabel nPenuh = angka(Tema.MERAH);
    private final JLabel nKendaraan = angka(Tema.PIST_D);
    private final JLabel nJadwal = angka(Tema.DENIM_D);
    private final DefaultTableModel model =
            Tema.modelTabel("No", "TPS", "Lokasi", "Keterisian", "Jenis sampah", "Prioritas", "Status", "Terakhir diangkut");

    public DashboardPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Dashboard");
        setBackground(Tema.BG_APP);
        setOpaque(true);

        JPanel atas = new JPanel(new GridLayout(1, 4, 14, 0));
        atas.setOpaque(false);
        atas.add(statistik("Total TPS", nTps, Tema.DENIM_D));
        atas.add(statistik("TPS penuh (≥ 90%)", nPenuh, Tema.MERAH));
        atas.add(statistik("Kendaraan tersedia", nKendaraan, Tema.PIST_D));
        atas.add(statistik("Penugasan dijadwalkan", nJadwal, Tema.DENIM));

        JTable tabel = Tema.tabel(model, 5, 6);
        tabel.setRowHeight(36);
        tabel.getColumnModel().getColumn(3).setCellRenderer(new Tema.BarRenderer());
        tabel.getColumnModel().getColumn(0).setMaxWidth(50);
        int[] lebar = {50, 190, 190, 140, 110, 95, 85, 150};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.setBorder(new EmptyBorder(16, 20, 18, 20));
        isi.add(atas, BorderLayout.NORTH);

        JPanel kartu = Tema.kartu(new BorderLayout(0, 10));
        kartu.add(Tema.judulKartu("Urutan pengambilan (prioritas tertinggi di atas)"), BorderLayout.NORTH);
        kartu.add(Tema.gulung(tabel), BorderLayout.CENTER);
        isi.add(kartu, BorderLayout.CENTER);

        add(isi, BorderLayout.CENTER);
        refresh();
    }

    private static JLabel angka(Color warna) {
        JLabel l = new JLabel("0");
        l.setFont(new Font("SansSerif", Font.BOLD, 30));
        l.setForeground(warna);
        return l;
    }

    private static JPanel statistik(String judul, JLabel angka, Color warnaAksen) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        Border garisBawah = new LineBorder(Tema.LINE, 1, true);
        Border aksenAtas = BorderFactory.createMatteBorder(3, 0, 0, 0, warnaAksen);
        p.setBorder(new CompoundBorder(garisBawah, new CompoundBorder(aksenAtas, new EmptyBorder(12, 16, 12, 16))));

        JLabel j = new JLabel(judul);
        j.setFont(Tema.F_BIASA);
        j.setForeground(Tema.MUTED);
        p.add(j, BorderLayout.NORTH);
        p.add(angka, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
        nTps.setText(String.valueOf(service.getDaftarTps().size()));
        nPenuh.setText(String.valueOf(service.getDaftarTps().stream().filter(TempatPenampungan::isPenuh).count()));
        nKendaraan.setText(String.valueOf(service.getDaftarKendaraan().stream().filter(Kendaraan::isTersedia).count()));
        nJadwal.setText(String.valueOf(service.getDaftarPenugasan().stream()
                .filter(p -> Penugasan.DIJADWALKAN.equals(p.getStatus())).count()));
        model.setRowCount(0);
        int no = 1;
        for (TempatPenampungan t : service.urutkanPrioritas()) {
            model.addRow(new Object[]{
                    no++, t.getNama(), t.getLokasi(), (int) Math.floor(t.hitungKeterisian() * 100 + 1e-9),
                    t.getJenisSampah().isEmpty() ? "-" : String.join(", ", t.getJenisSampah()),
                    t.getPrioritas().getLabel(), t.isPenuh() ? "Penuh" : "Normal",
                    t.getTerakhirDiangkut() == null ? "-" : t.getTerakhirDiangkut().format(FORMAT_WAKTU)});
        }
    }
}