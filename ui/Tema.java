package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.Collection;
import java.util.function.Function;

/** Warna, font, dan fungsi bantu tampilan (palet EcoNode: Pistachio, Frost, Iced Denim). */
public final class Tema {

    public static final Color BG_APP = new Color(0xEEF4FA);
    public static final Color FROST = new Color(0xE6F1FA);
    public static final Color DENIM = new Color(0x5798D7);
    public static final Color DENIM_D = new Color(0x2F6DB0);
    public static final Color PIST = new Color(0xB9C255);
    public static final Color PIST_D = new Color(0x6F7C12);
    public static final Color NAVY = new Color(0x1B3A5C);
    public static final Color MUTED = new Color(0x4F6580);
    public static final Color LINE = new Color(0xCFE0F1);
    public static final Color MERAH = new Color(0xC0392B);
    public static final Color AMBER = new Color(0xB7791F);
    public static final Color HIJAU = new Color(0x4F7A12);

    public static final Color SOFT_MERAH = new Color(0xFDECEC);
    public static final Color SOFT_AMBER = new Color(0xFEF6E4);
    public static final Color SOFT_BIRU = new Color(0xE7F1FC);
    public static final Color SOFT_HIJAU = new Color(0xEEF6E4);
    public static final Color SOFT_ABU = new Color(0xEEF2F6);

    public static final Font F_BIASA = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font F_TEBAL = new Font("SansSerif", Font.BOLD, 13);
    public static final Font F_KARTU = new Font("SansSerif", Font.BOLD, 15);
    public static final Font F_JUDUL = new Font("SansSerif", Font.BOLD, 22);
    public static final Font F_KECIL = new Font("SansSerif", Font.PLAIN, 11);

    private Tema() { }

    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(F_JUDUL);
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel judulKartu(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(F_KARTU);
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(F_TEBAL);
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel keterangan(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(F_KECIL);
        l.setForeground(MUTED);
        return l;
    }

    public static JButton tombol(String teks, boolean utama) {
        return tombol(teks, utama, false);
    }

    public static JButton tombol(String teks, boolean utama, boolean aksen) {
        JButton b = new JButton(teks);
        b.setFont(F_TEBAL);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (aksen) {
            b.setBackground(PIST);
            b.setForeground(NAVY);
            b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(PIST_D), new EmptyBorder(7, 15, 7, 15)));
        } else if (utama) {
            b.setBackground(DENIM_D);
            b.setForeground(Color.WHITE);
            b.setBorder(new EmptyBorder(8, 16, 8, 16));
        } else {
            b.setBackground(Color.WHITE);
            b.setForeground(DENIM_D);
            b.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE), new EmptyBorder(7, 15, 7, 15)));
        }
        return b;
    }

    public static JTextField isian(int lebar) {
        JTextField t = new JTextField(lebar);
        t.setFont(F_BIASA);
        t.setForeground(NAVY);
        t.setBackground(Color.WHITE);
        t.setCaretColor(DENIM_D);
        t.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE), new EmptyBorder(6, 10, 6, 10)));
        return t;
    }

    public static <T> JComboBox<T> pilihan() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(F_BIASA);
        c.setForeground(NAVY);
        c.setBackground(Color.WHITE);
        return c;
    }

    /** Kartu form dua baris: isian di atas, tombol di bawah. */
    public static JPanel formDuaBaris(Component[] isian, JButton... tombol) {
        JPanel kartu = kartu(new GridLayout(2, 1, 0, 12));
        JPanel b1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        b1.setOpaque(false);
        for (Component c : isian) {
            b1.add(c);
        }
        JPanel b2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        b2.setOpaque(false);
        for (JButton t : tombol) {
            b2.add(t);
        }
        kartu.add(b1);
        kartu.add(b2);
        return kartu;
    }

    /** Atur teks yang tampil di combo box. */
    public static <T> void teks(JComboBox<T> c, Function<T, String> f) {
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean fo) {
                super.getListCellRendererComponent(l, v, i, s, fo);
                setText(v == null ? "" : f.apply((T) v));
                setFont(F_BIASA);
                return this;
            }
        });
    }

    /** Panel putih berbingkai tipis (kartu). */
    public static JPanel kartu(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    /** Panel latar halaman utama sesuai mockup. */
    public static JPanel latarHalaman(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(BG_APP);
        p.setBorder(new EmptyBorder(18, 20, 18, 20));
        return p;
    }

    /** Komponen logo EcoNode dengan dukungan classpath resource, file lokal, dan teks branding. */
    public static JComponent logoEcoNode(int tinggi) {
        JComponent ikonLogo = null;
        String[] namaFile = {
                "logo-econode.png",
                "logo-econode.jpg",
                "logo-econode.jpeg",
                "EcoNode_smart_waste_logo_design_92dac1de_2K.jpg.jpeg"
        };

        for (String nama : namaFile) {
            URL url = Tema.class.getResource("/" + nama);
            if (url != null) {
                ikonLogo = buatLabelLogo(new ImageIcon(url), tinggi);
                if (ikonLogo != null) break;
            }
        }

        if (ikonLogo == null) {
            String[] pathLokal = {"resources", "src/resources", "../resources", "assets"};
            for (String folder : pathLokal) {
                for (String nama : namaFile) {
                    File f = new File(folder, nama);
                    if (f.exists() && f.isFile()) {
                        ikonLogo = buatLabelLogo(new ImageIcon(f.getAbsolutePath()), tinggi);
                        if (ikonLogo != null) break;
                    }
                }
                if (ikonLogo != null) break;
            }
        }

        JPanel box = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        box.setOpaque(false);
        if (ikonLogo != null) {
            box.add(ikonLogo);
        }

        int ukuranTeks = Math.max(15, Math.min(24, tinggi - 8));
        JLabel eco = new JLabel("Eco");
        eco.setFont(new Font("SansSerif", Font.BOLD, ukuranTeks));
        eco.setForeground(PIST_D);
        JLabel node = new JLabel("Node");
        node.setFont(new Font("SansSerif", Font.BOLD, ukuranTeks));
        node.setForeground(DENIM_D);
        box.add(eco);
        box.add(node);
        return box;
    }

    private static JComponent buatLabelLogo(ImageIcon raw, int tinggi) {
        if (raw == null || raw.getIconWidth() <= 0 || raw.getIconHeight() <= 0) {
            return null;
        }
        int lebar = Math.max(1, (int) Math.round((double) raw.getIconWidth() * tinggi / raw.getIconHeight()));
        Image scaled = raw.getImage().getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
        JLabel label = new JLabel(new ImageIcon(scaled));
        label.setOpaque(false);
        return label;
    }

    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** Tabel bergaya EcoNode; kolomStatus diwarnai sesuai nilainya. */
    public static JTable tabel(DefaultTableModel model, int... kolomStatus) {
        JTable t = new JTable(model);
        t.setFont(F_BIASA);
        t.setRowHeight(34);
        t.setGridColor(LINE);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(FROST);
        t.setSelectionForeground(NAVY);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(F_TEBAL);
        h.setBackground(FROST);
        h.setForeground(NAVY);
        h.setReorderingAllowed(false);
        for (int k : kolomStatus) {
            if (k >= 0 && k < t.getColumnModel().getColumnCount()) {
                t.getColumnModel().getColumn(k).setCellRenderer(new StatusRenderer());
            }
        }
        return t;
    }

    public static JScrollPane gulung(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(new LineBorder(LINE, 1, true));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            String s = String.valueOf(v == null ? "" : v);
            setFont(F_TEBAL);
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);

            if (s.equalsIgnoreCase("Kritis") || s.equalsIgnoreCase("Tinggi")
                    || s.equalsIgnoreCase("Penuh") || s.equalsIgnoreCase("Rusak")) {
                setForeground(MERAH);
                setBackground(SOFT_MERAH);
            } else if (s.equalsIgnoreCase("Sedang") || s.equalsIgnoreCase("Bertugas")
                    || s.equalsIgnoreCase("Menunggu") || s.equalsIgnoreCase("Perawatan")) {
                setForeground(AMBER);
                setBackground(SOFT_AMBER);
            } else if (s.equalsIgnoreCase("Dijadwalkan") || s.equalsIgnoreCase("Berjalan")) {
                setForeground(DENIM_D);
                setBackground(SOFT_BIRU);
            } else if (s.equalsIgnoreCase("Nonaktif")) {
                setForeground(MUTED);
                setBackground(SOFT_ABU);
            } else {
                setForeground(HIJAU);
                setBackground(SOFT_HIJAU);
            }
            return this;
        }
    }

    /** Kolom keterisian: nilai Integer 0-100 digambar sebagai progress bar. */
    public static class BarRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            int p = (v instanceof Integer) ? Math.max(0, Math.min(100, (Integer) v)) : 0;
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(p);
            bar.setStringPainted(true);
            bar.setString(p + "%");
            bar.setFont(F_TEBAL);
            bar.setOpaque(true);
            bar.setBorder(new EmptyBorder(6, 6, 6, 6));
            bar.setBackground(Color.WHITE);
            bar.setForeground(p >= 85 ? MERAH : p >= 60 ? AMBER : DENIM);
            return bar;
        }
    }

    public static double parseAngka(String teks, String namaKolom) {
        try {
            return Double.parseDouble(teks.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(namaKolom + " harus berupa angka.");
        }
    }

    public static String idBaru(String awalan, Collection<String> sudahAda) {
        int n = sudahAda.size() + 1;
        String id;
        do {
            id = String.format("%s-%03d", awalan, n++);
        } while (sudahAda.contains(id));
        return id;
    }

    public static void galat(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Tidak dapat diproses", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Baris form: label di atas isian. */
    public static JPanel kolomForm(String label, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(label(label), BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }
}