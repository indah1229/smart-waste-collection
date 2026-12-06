package model;

/** Petugas pengangkut. Konsep PBO: Class/Object, Constructor, Encapsulation. */
public class Petugas {

    public static final String PERAN_PENGANGKUT = "Petugas Pengangkut";

    private final String id;
    private String nama;
    private String peran;

    public Petugas(String id, String nama, String peran) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID petugas wajib diisi.");
        }
        this.id = id;
        setNama(nama);
        setPeran(peran);
    }

    public Petugas(String id, String nama) {
        this(id, nama, PERAN_PENGANGKUT);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama petugas wajib diisi.");
        }
        this.nama = nama.trim();
    }

    public String getPeran() {
        return peran;
    }

    public final void setPeran(String peran) {
        if (peran == null || peran.isBlank()) {
            throw new IllegalArgumentException("Peran petugas wajib diisi.");
        }
        this.peran = peran.trim();
    }

    @Override
    public String toString() {
        return nama + " (" + peran + ")";
    }
}
