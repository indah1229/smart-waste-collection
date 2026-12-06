package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.Collection;
import java.util.function.Function;

/** Warna, font, dan fungsi bantu tampilan (palet EcoNode: Pistachio, Frost, Iced Denim). */
public final class Tema {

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

    public static final Font F_BIASA = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font F_TEBAL = new Font("SansSerif", Font.BOLD, 13);
    public static final Font F_JUDUL = new Font("SansSerif", Font.BOLD, 22);

    private Tema() { }

    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(F_JUDUL);
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(F_TEBAL);
        l.setForeground(NAVY);
        return l;
    }

    public static JButton tombol(String teks, boolean utama) {
        JButton b = new JButton(teks);
        b.setFont(F_TEBAL);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (utama) {
            b.setBackground(DENIM_D);
            b.setForeground(Color.WHITE);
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
        t.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE), new EmptyBorder(5, 8, 5, 8)));
        return t;
    }

    public static <T> JComboBox<T> pilihan() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(F_BIASA);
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
                return this;
            }
        });
    }

    /** Panel putih berbingkai tipis (kartu). */
    public static JPanel kartu(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** Tabel bergaya EcoNode; kolomStatus diwarnai sesuai nilainya (Tinggi, Penuh, Rusak, dst). */
    public static JTable tabel(DefaultTableModel model, int... kolomStatus) {
        JTable t = new JTable(model);
        t.setFont(F_BIASA);
        t.setRowHeight(30);
        t.setGridColor(LINE);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(new Color(0xCFE3F6));
        t.setSelectionForeground(NAVY);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(F_TEBAL);
        h.setBackground(FROST);
        h.setForeground(NAVY);
        h.setReorderingAllowed(false);
        for (int k : kolomStatus) {
            t.getColumnModel().getColumn(k).setCellRenderer(new StatusRenderer());
        }
        return t;
    }

    public static JScrollPane gulung(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(new LineBorder(LINE));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            String s = String.valueOf(v);
            setFont(F_TEBAL);
            if (s.equals("Tinggi") || s.equals("Penuh") || s.equals("Rusak")) {
                setForeground(MERAH);
            } else if (s.equals("Sedang") || s.equals("Bertugas")) {
                setForeground(AMBER);
            } else if (s.equals("Dijadwalkan")) {
                setForeground(DENIM_D);
            } else {
                setForeground(HIJAU);
            }
            return this;
        }
    }

    /** Kolom keterisian: nilai Integer 0-100 digambar sebagai progress bar. */
    public static class BarRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            int p = (v instanceof Integer) ? (Integer) v : 0;
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(p);
            bar.setStringPainted(true);
            bar.setString(p + "%");
            bar.setFont(F_TEBAL);
            bar.setBorder(new EmptyBorder(6, 6, 6, 6));
            bar.setBackground(Color.WHITE);
            bar.setForeground(p >= 90 ? MERAH : p >= 60 ? AMBER : PIST_D);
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
