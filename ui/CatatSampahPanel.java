package ui;

import exception.KapasitasPenuhException;
import model.Sampah;
import model.TempatPenampungan;
import service.PengelolaSampah;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Catat sampah masuk ke TPS (UC-01 / FR-04). */
public class CatatSampahPanel extends Halaman {

    private final JComboBox<TempatPenampungan> cTps = Tema.pilihan();
    private final JComboBox<String> cJenis = Tema.pilihan();
    private final JTextField fVolume = Tema.isian(10);
    private final JLabel info = new JLabel(" ");

    public CatatSampahPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Catat Sampah Masuk");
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
        kiri.setPreferredSize(new Dimension(460, 100));
        add(kiri, BorderLayout.WEST);

        cTps.addActionListener(e -> tampilInfo());
        catat.addActionListener(e -> catat());
        refresh();
    }

    private void tampilInfo() {
        TempatPenampungan t = (TempatPenampungan) cTps.getSelectedItem();
        if (t == null) {
            info.setText("Belum ada TPS.");
            return;
        }
        info.setText(String.format("Terisi %.1f dari %.1f kg (%d%%), sisa %.1f kg. Prioritas: %s",
                t.getVolumeTerisi(), t.getKapasitas(), (int) Math.floor(t.hitungKeterisian() * 100 + 1e-9),
                t.getSisaKapasitas(), t.getPrioritas().getLabel()));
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
