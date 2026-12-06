package ui;

import service.PengelolaSampah;

import javax.swing.*;
import java.awt.*;

/** Kerangka satu halaman. Setelah data berubah, panggil ubah.run() agar semua halaman diperbarui dan data tersimpan. */
public abstract class Halaman extends JPanel {

    protected final PengelolaSampah service;
    protected final Runnable ubah;

    protected Halaman(PengelolaSampah service, Runnable ubah, String judul) {
        super(new BorderLayout(0, 12));
        this.service = service;
        this.ubah = ubah;
        setBackground(Tema.BG_APP);
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));
    }

    /** Muat ulang isi tabel dan pilihan dari service. */
    public abstract void refresh();
}