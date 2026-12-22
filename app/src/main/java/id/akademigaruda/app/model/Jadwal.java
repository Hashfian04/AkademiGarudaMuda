package id.akademigaruda.app.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;

/**
 * Collection: jadwal
 * Fields: id, tim_id (FK tim.id), jenis ("Latihan" | "Pertandingan"),
 *         tanggal (yyyy-MM-dd), jam (HH:mm), lokasi
 */
@IgnoreExtraProperties
public class Jadwal implements Serializable {

    public static final String JENIS_LATIHAN = "Latihan";
    public static final String JENIS_PERTANDINGAN = "Pertandingan";

    private String id;
    private String timId;
    private String jenis;
    private String tanggal;
    private String jam;
    private String lokasi;

    // Transient helper fields untuk tampilan UI
    private String namaTim;
    private String kelompokUmur;

    public Jadwal() {
        // Diperlukan oleh Firestore
    }

    public Jadwal(String id, String timId, String jenis, String tanggal, String jam, String lokasi) {
        this.id = id;
        this.timId = timId;
        this.jenis = jenis;
        this.tanggal = tanggal;
        this.jam = jam;
        this.lokasi = lokasi;
    }

    @PropertyName("id")
    public String getId() {
        return id;
    }

    @PropertyName("id")
    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("tim_id")
    public String getTimId() {
        return timId;
    }

    @PropertyName("tim_id")
    public void setTimId(String timId) {
        this.timId = timId;
    }

    @PropertyName("jenis")
    public String getJenis() {
        return jenis;
    }

    @PropertyName("jenis")
    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    @PropertyName("tanggal")
    public String getTanggal() {
        return tanggal;
    }

    @PropertyName("tanggal")
    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    @PropertyName("jam")
    public String getJam() {
        return jam;
    }

    @PropertyName("jam")
    public void setJam(String jam) {
        this.jam = jam;
    }

    @PropertyName("lokasi")
    public String getLokasi() {
        return lokasi;
    }

    @PropertyName("lokasi")
    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    @Exclude
    public String getNamaTim() {
        return namaTim != null && !namaTim.isEmpty() ? namaTim : "Tim Akademi";
    }

    @Exclude
    public void setNamaTim(String namaTim) {
        this.namaTim = namaTim;
    }

    @Exclude
    public String getKelompokUmur() {
        return kelompokUmur != null ? kelompokUmur : "";
    }

    @Exclude
    public void setKelompokUmur(String kelompokUmur) {
        this.kelompokUmur = kelompokUmur;
    }

    @Exclude
    public String getDisplayTitle() {
        String j = jenis != null ? jenis : JENIS_LATIHAN;
        return j + " " + getNamaTim();
    }

    @Exclude
    public boolean isPertandingan() {
        return JENIS_PERTANDINGAN.equalsIgnoreCase(jenis);
    }

    @Override
    public String toString() {
        return getDisplayTitle() + " • " + (tanggal != null ? tanggal : "");
    }
}
