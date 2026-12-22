package id.akademigaruda.app.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;

/**
 * Collection: users
 * Fields: id, email, nama, role ("admin" | "pelatih" | "pemain" | "ortu")
 */
@IgnoreExtraProperties
public class User implements Serializable {

    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_PELATIH = "pelatih";
    public static final String ROLE_PEMAIN = "pemain";
    public static final String ROLE_ORTU = "ortu";

    private String id;
    private String email;
    private String nama;
    private String role;

    public User() {
        // Diperlukan oleh Firestore
    }

    public User(String id, String email, String nama, String role) {
        this.id = id;
        this.email = email;
        this.nama = nama;
        this.role = role;
    }

    @PropertyName("id")
    public String getId() {
        return id;
    }

    @PropertyName("id")
    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("email")
    public String getEmail() {
        return email;
    }

    @PropertyName("email")
    public void setEmail(String email) {
        this.email = email;
    }

    @PropertyName("nama")
    public String getNama() {
        return nama;
    }

    @PropertyName("nama")
    public void setNama(String nama) {
        this.nama = nama;
    }

    @PropertyName("role")
    public String getRole() {
        return role;
    }

    @PropertyName("role")
    public void setRole(String role) {
        this.role = role;
    }

    @Exclude
    public String getDisplayLabel() {
        if (nama != null && !nama.isEmpty() && email != null && !email.isEmpty()) {
            return nama + " (" + email + ")";
        }
        return nama != null ? nama : (email != null ? email : "-");
    }

    @Override
    public String toString() {
        return getDisplayLabel();
    }
}
