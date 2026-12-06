package ui;

import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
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
    private final List<String> judulHalaman = new ArrayList<>();
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final List<JButton> menu = new ArrayList<>();
    private final JLabel lblJudulAtas = new JLabel("Dashboard");

    public MainFrame(PengelolaSampah service) {
        super("EcoNode - SmartWest Collection System");
        this.service = service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Tema.BG_APP);

        Runnable ubah = this::dataBerubah;
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.LINE),
                new EmptyBorder(18, 12, 18, 12)
        ));
        sidebar.setPreferredSize(new Dimension(225, 0));

        JComponent logo = Tema.logoEcoNode(28);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel wrapLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        wrapLogo.setOpaque(false);
        wrapLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapLogo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        wrapLogo.add(logo);
        sidebar.add(wrapLogo);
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

        // Panel kanan: header bar + area CardLayout
        JPanel panelKanan = new JPanel(new BorderLayout());
        panelKanan.setBackground(Tema.BG_APP);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINE),
                new EmptyBorder(12, 22, 12, 22)
        ));

        lblJudulAtas.setFont(Tema.F_JUDUL);
        lblJudulAtas.setForeground(Tema.NAVY);
        topBar.add(lblJudulAtas, BorderLayout.WEST);

        JPanel profilBadge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        profilBadge.setOpaque(false);
        JLabel avatar = new JLabel("AD", SwingConstants.CENTER);
        avatar.setFont(Tema.F_TEBAL);
        avatar.setForeground(Tema.NAVY);
        avatar.setBackground(Tema.SOFT_BIRU);
        avatar.setOpaque(true);
        avatar.setPreferredSize(new Dimension(32, 32));
        avatar.setBorder(new LineBorder(Tema.LINE, 1, true));
        JLabel namaRole = new JLabel("Admin");
        namaRole.setFont(Tema.F_TEBAL);
        namaRole.setForeground(Tema.NAVY);
        profilBadge.add(avatar);
        profilBadge.add(namaRole);
        topBar.add(profilBadge, BorderLayout.EAST);

        isi.setBackground(Tema.BG_APP);
        panelKanan.add(topBar, BorderLayout.NORTH);
        panelKanan.add(isi, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(panelKanan, BorderLayout.CENTER);
        tampil(0);
        setSize(1240, 760);
        setLocationRelativeTo(null);
    }

    private void tambahHalaman(JPanel sidebar, String nama, Halaman h) {
        int indeks = halaman.size();
        halaman.add(h);
        judulHalaman.add(nama);
        isi.add(h, "" + indeks);
        JButton b = new JButton(nama);
        b.setFont(Tema.F_TEBAL);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> tampil(indeks));
        menu.add(b);
        sidebar.add(b);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private void tampil(int indeks) {
        halaman.get(indeks).refresh();
        kartu.show(isi, "" + indeks);
        lblJudulAtas.setText(judulHalaman.get(indeks));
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