package ui;

import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Halaman login Admin. Akun contoh: admin / admin123 (ganti sesuai laporan). */
public class LoginFrame extends JFrame {

    static final String USERNAME = "admin";
    static final String PASSWORD = "admin123";

    private final JTextField fUser = Tema.isian(18);
    private final JPasswordField fPass = new JPasswordField(18);

    public LoginFrame(PengelolaSampah service) {
        super("EcoNode - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Tema.BG_APP);
        setLayout(new GridBagLayout());

        fPass.setFont(Tema.F_BIASA);
        fPass.setForeground(Tema.NAVY);
        fPass.setBackground(Color.WHITE);
        fPass.setCaretColor(Tema.DENIM_D);
        fPass.setBorder(fUser.getBorder());

        JPanel kartu = Tema.kartu(new BorderLayout(0, 14));
        kartu.setPreferredSize(new Dimension(390, 430));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                kartu.getBorder(),
                new EmptyBorder(8, 10, 8, 10)
        ));

        // Header logo EcoNode & judul masuk sesuai mockup
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JComponent logo = Tema.logoEcoNode(36);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel masukJudul = new JLabel("Masuk", SwingConstants.CENTER);
        masukJudul.setFont(Tema.F_JUDUL);
        masukJudul.setForeground(Tema.NAVY);
        masukJudul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Silakan login untuk mengelola pengangkutan sampah.", SwingConstants.CENTER);
        sub.setFont(Tema.F_KECIL);
        sub.setForeground(Tema.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(10));
        header.add(masukJudul);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);

        // Form input & tombol Masuk (logika autentikasi tetap sama)
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JPanel blokUser = Tema.kolomForm("Username / Email", fUser);
        blokUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JPanel blokPass = Tema.kolomForm("Password", fPass);
        blokPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JButton masuk = Tema.tombol("Masuk", true);
        masuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        form.add(blokUser);
        form.add(Box.createVerticalStrut(12));
        form.add(blokPass);
        form.add(Box.createVerticalStrut(16));
        form.add(masuk);

        // Catatan peran bawah kartu sesuai mockup
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);

        JLabel infoSistem = new JLabel("Pengelolaan pengangkutan sampah berbasis prioritas TPS", SwingConstants.CENTER);
        infoSistem.setFont(Tema.F_KECIL);
        infoSistem.setForeground(Tema.MUTED);
        infoSistem.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel infoPeran = new JLabel("Peran pengguna (Admin / Petugas) ditentukan saat login", SwingConstants.CENTER);
        infoPeran.setFont(Tema.F_KECIL);
        infoPeran.setForeground(Tema.MUTED);
        infoPeran.setAlignmentX(Component.CENTER_ALIGNMENT);

        footer.add(infoSistem);
        footer.add(Box.createVerticalStrut(2));
        footer.add(infoPeran);

        kartu.add(header, BorderLayout.NORTH);
        kartu.add(form, BorderLayout.CENTER);
        kartu.add(footer, BorderLayout.SOUTH);
        add(kartu);

        Runnable proses = () -> {
            if (USERNAME.equals(fUser.getText().trim()) && PASSWORD.equals(new String(fPass.getPassword()))) {
                new MainFrame(service).setVisible(true);
                dispose();
            } else {
                Tema.galat(this, "Username atau password salah.");
                fPass.setText("");
            }
        };
        masuk.addActionListener(e -> proses.run());
        fPass.addActionListener(e -> proses.run());
        getRootPane().setDefaultButton(masuk);

        setSize(560, 540);
        setLocationRelativeTo(null);
    }
}