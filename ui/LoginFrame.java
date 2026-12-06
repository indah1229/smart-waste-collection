package ui;

import service.PengelolaSampah;

import javax.swing.*;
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
        getContentPane().setBackground(Tema.FROST);
        setLayout(new GridBagLayout());

        fPass.setFont(Tema.F_BIASA);
        fPass.setBorder(fUser.getBorder());

        JPanel kartu = Tema.kartu(new GridLayout(0, 1, 0, 12));
        kartu.setPreferredSize(new Dimension(360, 330));
        JLabel merek = new JLabel("EcoNode", SwingConstants.CENTER);
        merek.setFont(new Font("SansSerif", Font.BOLD, 30));
        merek.setForeground(Tema.PIST_D);
        JLabel sub = new JLabel("SmartWest Collection System", SwingConstants.CENTER);
        sub.setFont(Tema.F_BIASA);
        sub.setForeground(Tema.MUTED);
        kartu.add(merek);
        kartu.add(sub);
        kartu.add(Tema.kolomForm("Username", fUser));
        kartu.add(Tema.kolomForm("Password", fPass));
        JButton masuk = Tema.tombol("Masuk", true);
        kartu.add(masuk);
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

        setSize(520, 480);
        setLocationRelativeTo(null);
    }
}
