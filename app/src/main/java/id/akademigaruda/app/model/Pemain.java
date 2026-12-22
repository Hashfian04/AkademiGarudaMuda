package id.akademigaruda.app.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;

/**
 * Collection: pemain
 * Fields: id, user_id (FK users.id), ortu_id (FK users.id), tim_id (FK tim.id),
 *         tgl_lahir (yyyy-MM-dd), posisi, no_punggung
 */
@IgnoreExtraProperties
public class Pemain implements Serializable {

    private String id;
    private String userId;
    private String ortuId;
    private String timId;
    private String tglLahir;
    private String posisi;
    private int noPunggung;

    // Transient helper fields untuk ditampilkan di UI
    private String nama;
    private String email;
    private String namaTim;
    private String kelompokUmur;
    private String namaOrtu;

    public Pemain() {
        // Diperlukan oleh Firestore
    }

    public Pemain(String id, String userId, String ortuId, String timId,
                  String tglLahir, String posisi, int noPunggung) {
        this.id = id;
        this.userId = userId;
        this.ortuId = ortuId;
        this.timId = timId;
        this.tglLahir = tglLahir;
        this.posisi = posisi;
        this.noPunggung = noPunggung;
    }

    @PropertyName("id")
    public String getId() {
        return id;
    }

    @PropertyName("id")
    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("user_id")
    public String getUserId() {
        return userId;
    }

    @PropertyName("user_id")
    public void setUserId(String userId) {
        this.userId = userId;
    }

    @PropertyName("ortu_id")
    public String getOrtuId() {
        return ortuId;
    }

    @PropertyName("ortu_id")
    public void setOrtuId(String ortuId) {
        this.ortuId = ortuId;
    }

    @PropertyName("tim_id")
    public String getTimId() {
        return timId;
    }

    @PropertyName("tim_id")
    public void setTimId(String timId) {
        this.timId = timId;
    }

    @PropertyName("tgl_lahir")
    public String getTglLahir() {
        return tglLahir;
    }

    @PropertyName("tgl_lahir")
    public void setTglLahir(String tglLahir) {
        this.tglLahir = tglLahir;
    }

    @PropertyName("posisi")
    public String getPosisi() {
        return posisi;
    }

    @PropertyName("posisi")
    public void setPosisi(String posisi) {
        this.posisi = posisi;
    }

    @PropertyName("no_punggung")
    public int getNoPunggung() {
        return noPunggung;
    }

    @PropertyName("no_punggung")
    public void setNoPunggung(int noPunggung) {
        this.noPunggung = noPunggung;
    }

    @Exclude
    public String getNama() {
        return nama != null && !nama.isEmpty() ? nama : "Pemain";
    }

    @Exclude
    public void setNama(String nama) {
        this.nama = nama;
    }

    @Exclude
    public String getEmail() {
        return email != null ? email : "";
    }

    @Exclude
    public void setEmail(String email) {
        this.email = email;
    }

    @Exclude
    public String getNamaTim() {
        return namaTim != null && !namaTim.isEmpty() ? namaTim : "-";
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
    public String getNamaOrtu() {
        return namaOrtu != null ? namaOrtu : "";
    }

    @Exclude
    public void setNamaOrtu(String namaOrtu) {
        this.namaOrtu = namaOrtu;
    }

    @Exclude
    public String getDropdownLabel() {
        return getNama() + " (#" + noPunggung + " • " + (posisi != null ? posisi : "-") + ")";
    }

    @Override
    public String toString() {
        return getDropdownLabel();
    }
}
