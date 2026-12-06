package ui;

import exception.KapasitasPenuhException;
import model.Sampah;
import model.TempatPenampungan;
import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Catat sampah masuk ke TPS (UC-01 / FR-04). */
public class CatatSampahPanel extends Halaman {

    private final JComboBox<TempatPenampungan> cTps = Tema.pilihan();
    private final JComboBox<String> cJenis = Tema.pilihan();
    private final JTextField fVolume = Tema.isian(10);
    private final JLabel info = new JLabel(" ");
    private final JLabel detailNama = new JLabel("-");
    private final JLabel detailKapasitas = new JLabel("-");
    private final JLabel detailSisa = new JLabel("-");
    private final JLabel detailPrioritas = new JLabel("-");
    private final JProgressBar barKeterisian = new JProgressBar(0, 100);

    public CatatSampahPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Catat Sampah Masuk");
        setBackground(Tema.BG_APP);
        setOpaque(true);

        cJenis.addItem(Sampah.ORGANIK);
        cJenis.addItem(Sampah.ANORGANIK);
        cJenis.addItem(Sampah.B3);
        cTps.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof TempatPenampungan t) {
                    setText(t.getNama());
                }
                return this;
            }
        });

        info.setFont(Tema.F_BIASA);
        info.setForeground(Tema.MUTED);

        JPanel form = Tema.kartu(new GridLayout(0, 1, 0, 12));
        form.add(Tema.judulKartu("Form Pencatatan"));
        form.add(Tema.kolomForm("Tempat penampungan (TPS)", cTps));
        form.add(Tema.kolomForm("Jenis sampah", cJenis));
        form.add(Tema.kolomForm("Volume (kg)", fVolume));
        form.add(info);

        JButton catat = Tema.tombol("Catat sampah masuk", true);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tombol.setOpaque(false);
        tombol.add(catat);
        form.add(tombol);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.add(form, BorderLayout.NORTH);
        kiri.setPreferredSize(new Dimension(470, 100));

        // Kartu informasi TPS terpilih di sisi kanan sesuai mockup
        JPanel kartuInfo = Tema.kartu(new GridLayout(0, 1, 0, 10));
        kartuInfo.add(Tema.judulKartu("Info TPS Terpilih"));
        kartuInfo.add(barisInfo("Nama TPS", detailNama));
        kartuInfo.add(barisInfo("Kapasitas / Terisi", detailKapasitas));
        kartuInfo.add(barisInfo("Sisa Kapasitas", detailSisa));
        kartuInfo.add(barisInfo("Prioritas Saat Ini", detailPrioritas));

        barKeterisian.setStringPainted(true);
        barKeterisian.setFont(Tema.F_TEBAL);
        barKeterisian.setBackground(Color.WHITE);
        barKeterisian.setForeground(Tema.DENIM_D);
        kartuInfo.add(Tema.kolomForm("Tingkat Keterisian", barKeterisian));

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(kartuInfo, BorderLayout.NORTH);

        JPanel utama = new JPanel(new BorderLayout(16, 0));
        utama.setOpaque(false);
        utama.setBorder(new EmptyBorder(16, 20, 18, 20));
        utama.add(kiri, BorderLayout.WEST);
        utama.add(kanan, BorderLayout.CENTER);
        add(utama, BorderLayout.CENTER);

        cTps.addActionListener(e -> tampilInfo());
        catat.addActionListener(e -> catat());
        refresh();
    }

    private JPanel barisInfo(String judul, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        JLabel lbl = new JLabel(judul);
        lbl.setFont(Tema.F_BIASA);
        lbl.setForeground(Tema.MUTED);
        nilai.setFont(Tema.F_TEBAL);
        nilai.setForeground(Tema.NAVY);
        p.add(lbl, BorderLayout.WEST);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    private void tampilInfo() {
        TempatPenampungan t = (TempatPenampungan) cTps.getSelectedItem();
        if (t == null) {
            info.setText("Belum ada TPS.");
            detailNama.setText("-");
            detailKapasitas.setText("-");
            detailSisa.setText("-");
            detailPrioritas.setText("-");
            barKeterisian.setValue(0);
            barKeterisian.setString("0%");
            return;
        }
        int persen = (int) Math.floor(t.hitungKeterisian() * 100 + 1e-9);
        info.setText(String.format("Terisi %.1f dari %.1f kg (%d%%), sisa %.1f kg. Prioritas: %s",
                t.getVolumeTerisi(), t.getKapasitas(), persen,
                t.getSisaKapasitas(), t.getPrioritas().getLabel()));
        detailNama.setText(t.getNama());
        detailKapasitas.setText(String.format("%.1f / %.1f kg", t.getVolumeTerisi(), t.getKapasitas()));
        detailSisa.setText(String.format("%.1f kg", t.getSisaKapasitas()));
        detailPrioritas.setText(t.getPrioritas().getLabel());
        barKeterisian.setValue(Math.max(0, Math.min(100, persen)));
        barKeterisian.setString(persen + "%");
        barKeterisian.setForeground(persen >= 85 ? Tema.MERAH : persen >= 60 ? Tema.AMBER : Tema.DENIM);
    }

    private void catat() {
        TempatPenampungan t = (TempatPenampungan) cTps.getSelectedItem();
        if (t == null) {
            Tema.galat(this, "Pilih TPS terlebih dulu.");
            return;
        }
        try {
            double vol = Tema.parseAngka(fVolume.getText(), "Volume");
            service.catatSampah(t.getId(), (String) cJenis.getSelectedItem(), vol);
            fVolume.setText("");
            ubah.run();
            Tema.info(this, "Sampah tercatat. Prioritas " + t.getNama() + " sekarang: " + t.getPrioritas().getLabel() + ".");
        } catch (KapasitasPenuhException | IllegalArgumentException ex) {
            Tema.galat(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        Object dipilih = cTps.getSelectedItem();
        String idDipilih = dipilih instanceof TempatPenampungan t ? t.getId() : null;
        cTps.removeAllItems();
        List<TempatPenampungan> semua = service.getDaftarTps();
        for (TempatPenampungan t : semua) {
            cTps.addItem(t);
            if (t.getId().equals(idDipilih)) {
                cTps.setSelectedItem(t);
            }
        }
        tampilInfo();
    }
}