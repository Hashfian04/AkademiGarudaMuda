package id.akademigaruda.app.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;

/**
 * Collection: tim
 * Fields: id, pelatih_id (FK pelatih.id), nama_tim, kelompok_umur (U-9 s.d. U-17)
 */
@IgnoreExtraProperties
public class Tim implements Serializable {

    private String id;
    private String pelatihId;
    private String namaTim;
    private String kelompokUmur;

    // Transient helper fields untuk tampilan UI
    private String namaPelatih;
    private int jumlahPemain;

    public Tim() {
        // Diperlukan oleh Firestore
    }

    public Tim(String id, String pelatihId, String namaTim, String kelompokUmur) {
        this.id = id;
        this.pelatihId = pelatihId;
        this.namaTim = namaTim;
        this.kelompokUmur = kelompokUmur;
    }

    @PropertyName("id")
    public String getId() {
        return id;
    }

    @PropertyName("id")
    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("pelatih_id")
    public String getPelatihId() {
        return pelatihId;
    }

    @PropertyName("pelatih_id")
    public void setPelatihId(String pelatihId) {
        this.pelatihId = pelatihId;
    }

    @PropertyName("nama_tim")
    public String getNamaTim() {
        return namaTim;
    }

    @PropertyName("nama_tim")
    public void setNamaTim(String namaTim) {
        this.namaTim = namaTim;
    }

    @PropertyName("kelompok_umur")
    public String getKelompokUmur() {
        return kelompokUmur;
    }

    @PropertyName("kelompok_umur")
    public void setKelompokUmur(String kelompokUmur) {
        this.kelompokUmur = kelompokUmur;
    }

    @Exclude
    public String getNamaPelatih() {
        return namaPelatih != null && !namaPelatih.isEmpty() ? namaPelatih : "Belum ditentukan";
    }

    @Exclude
    public void setNamaPelatih(String namaPelatih) {
        this.namaPelatih = namaPelatih;
    }

    @Exclude
    public int getJumlahPemain() {
        return jumlahPemain;
    }

    @Exclude
    public void setJumlahPemain(int jumlahPemain) {
        this.jumlahPemain = jumlahPemain;
    }

    @Override
    public String toString() {
        return namaTim != null ? namaTim : (kelompokUmur != null ? kelompokUmur : "-");
    }
}
