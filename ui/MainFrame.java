package ui;

import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Jendela utama: sidebar navigasi + halaman (CardLayout). */
public class MainFrame extends JFrame {

    static final Path FOLDER_DATA = Path.of("data");

    private final PengelolaSampah service;
    private final List<Halaman> halaman = new ArrayList<>();
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final List<JButton> menu = new ArrayList<>();

    public MainFrame(PengelolaSampah service) {
        super("EcoNode - SmartWest Collection System");
        this.service = service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        Runnable ubah = this::dataBerubah;
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(new EmptyBorder(18, 12, 18, 12));
        sidebar.setPreferredSize(new Dimension(220, 0));
        JLabel merek = new JLabel("EcoNode");
        merek.setFont(new Font("SansSerif", Font.BOLD, 24));
        merek.setForeground(Tema.PIST_D);
        merek.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(merek);
        sidebar.add(Box.createVerticalStrut(18));

        tambahHalaman(sidebar, "Dashboard", new DashboardPanel(service, ubah));
        tambahHalaman(sidebar, "Data TPS", new TpsPanel(service, ubah));
        tambahHalaman(sidebar, "Data Kendaraan", new KendaraanPanel(service, ubah));
        tambahHalaman(sidebar, "Data Petugas", new PetugasPanel(service, ubah));
        tambahHalaman(sidebar, "Catat Sampah Masuk", new CatatSampahPanel(service, ubah));
        tambahHalaman(sidebar, "Penugasan", new PenugasanPanel(service, ubah));
        tambahHalaman(sidebar, "Riwayat / Laporan", new RiwayatPanel(service, ubah));

        sidebar.add(Box.createVerticalGlue());
        JButton keluar = Tema.tombol("Keluar", false);
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        keluar.addActionListener(e -> {
            new LoginFrame(service).setVisible(true);
            dispose();
        });
        sidebar.add(keluar);

        add(sidebar, BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);
        tampil(0);
        setSize(1180, 720);
        setLocationRelativeTo(null);
    }

    private void tambahHalaman(JPanel sidebar, String nama, Halaman h) {
        int indeks = halaman.size();
        halaman.add(h);
        isi.add(h, "" + indeks);
        JButton b = new JButton(nama);
        b.setFont(Tema.F_TEBAL);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.addActionListener(e -> tampil(indeks));
        menu.add(b);
        sidebar.add(b);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private void tampil(int indeks) {
        halaman.get(indeks).refresh();
        kartu.show(isi, "" + indeks);
        for (int i = 0; i < menu.size(); i++) {
            boolean aktif = i == indeks;
            menu.get(i).setBackground(aktif ? Tema.DENIM_D : Color.WHITE);
            menu.get(i).setForeground(aktif ? Color.WHITE : Tema.NAVY);
        }
    }

    private void dataBerubah() {
        halaman.forEach(Halaman::refresh);
        try {
            service.simpan(FOLDER_DATA);
        } catch (IOException e) {
            Tema.galat(this, "Data gagal disimpan: " + e.getMessage());
        }
    }
}
