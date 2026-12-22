package id.akademigaruda.app.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;

/**
 * Collection: pelatih
 * Fields: id, user_id (FK users.id), no_hp, lisensi
 */
@IgnoreExtraProperties
public class Pelatih implements Serializable {

    private String id;
    private String userId;
    private String noHp;
    private String lisensi;

    // Transient helper fields untuk ditampilkan di UI (tidak disimpan di Firestore)
    private String nama;
    private String email;

    public Pelatih() {
        // Diperlukan oleh Firestore
    }

    public Pelatih(String id, String userId, String noHp, String lisensi) {
        this.id = id;
        this.userId = userId;
        this.noHp = noHp;
        this.lisensi = lisensi;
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

    @PropertyName("no_hp")
    public String getNoHp() {
        return noHp;
    }

    @PropertyName("no_hp")
    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    @PropertyName("lisensi")
    public String getLisensi() {
        return lisensi;
    }

    @PropertyName("lisensi")
    public void setLisensi(String lisensi) {
        this.lisensi = lisensi;
    }

    @Exclude
    public String getNama() {
        return nama != null && !nama.isEmpty() ? nama : "Coach";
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

    @Override
    public String toString() {
        return getNama() + (lisensi != null && !lisensi.isEmpty() ? " (" + lisensi + ")" : "");
    }
}
