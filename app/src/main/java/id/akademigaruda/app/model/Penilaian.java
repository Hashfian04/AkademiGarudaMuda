package id.akademigaruda.app.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;

/**
 * Collection: penilaian
 * Fields: id, pemain_id (FK pemain.id), pelatih_id (FK pelatih.id),
 *         jadwal_id (FK jadwal.id, opsional), tanggal (yyyy-MM-dd),
 *         teknik (1-100), fisik (1-100), disiplin (1-100), catatan
 */
@IgnoreExtraProperties
public class Penilaian implements Serializable {

    private String id;
    private String pemainId;
    private String pelatihId;
    private String jadwalId;
    private String tanggal;
    private int teknik;
    private int fisik;
    private int disiplin;
    private String catatan;

    // Transient helper fields untuk ditampilkan di UI
    private String namaPemain;
    private String namaPelatih;
    private String namaJadwal;

    public Penilaian() {
        // Diperlukan oleh Firestore
    }

    public Penilaian(String id, String pemainId, String pelatihId, String jadwalId,
                     String tanggal, int teknik, int fisik, int disiplin, String catatan) {
        this.id = id;
        this.pemainId = pemainId;
        this.pelatihId = pelatihId;
        this.jadwalId = jadwalId;
        this.tanggal = tanggal;
        this.teknik = teknik;
        this.fisik = fisik;
        this.disiplin = disiplin;
        this.catatan = catatan;
    }

    @PropertyName("id")
    public String getId() {
        return id;
    }

    @PropertyName("id")
    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("pemain_id")
    public String getPemainId() {
        return pemainId;
    }

    @PropertyName("pemain_id")
    public void setPemainId(String pemainId) {
        this.pemainId = pemainId;
    }

    @PropertyName("pelatih_id")
    public String getPelatihId() {
        return pelatihId;
    }

    @PropertyName("pelatih_id")
    public void setPelatihId(String pelatihId) {
        this.pelatihId = pelatihId;
    }

    @PropertyName("jadwal_id")
    public String getJadwalId() {
        return jadwalId;
    }

    @PropertyName("jadwal_id")
    public void setJadwalId(String jadwalId) {
        this.jadwalId = jadwalId;
    }

    @PropertyName("tanggal")
    public String getTanggal() {
        return tanggal;
    }

    @PropertyName("tanggal")
    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    @PropertyName("teknik")
    public int getTeknik() {
        return teknik;
    }

    @PropertyName("teknik")
    public void setTeknik(int teknik) {
        this.teknik = teknik;
    }

    @PropertyName("fisik")
    public int getFisik() {
        return fisik;
    }

    @PropertyName("fisik")
    public void setFisik(int fisik) {
        this.fisik = fisik;
    }

    @PropertyName("disiplin")
    public int getDisiplin() {
        return disiplin;
    }

    @PropertyName("disiplin")
    public void setDisiplin(int disiplin) {
        this.disiplin = disiplin;
    }

    @PropertyName("catatan")
    public String getCatatan() {
        return catatan;
    }

    @PropertyName("catatan")
    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    @Exclude
    public int getRataRata() {
        return Math.round((teknik + fisik + disiplin) / 3f);
    }

    @Exclude
    public String getNamaPemain() {
        return namaPemain != null ? namaPemain : "";
    }

    @Exclude
    public void setNamaPemain(String namaPemain) {
        this.namaPemain = namaPemain;
    }

    @Exclude
    public String getNamaPelatih() {
        return namaPelatih != null && !namaPelatih.isEmpty() ? namaPelatih : "Pelatih Akademi";
    }

    @Exclude
    public void setNamaPelatih(String namaPelatih) {
        this.namaPelatih = namaPelatih;
    }

    @Exclude
    public String getNamaJadwal() {
        return namaJadwal != null && !namaJadwal.isEmpty() ? namaJadwal : "Evaluasi Berkala";
    }

    @Exclude
    public void setNamaJadwal(String namaJadwal) {
        this.namaJadwal = namaJadwal;
    }
}
