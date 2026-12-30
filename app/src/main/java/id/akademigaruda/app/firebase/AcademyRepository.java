package id.akademigaruda.app.firebase;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import id.akademigaruda.app.AkademiGarudaApp;
import id.akademigaruda.app.model.Jadwal;
import id.akademigaruda.app.model.Pelatih;
import id.akademigaruda.app.model.Pemain;
import id.akademigaruda.app.model.Penilaian;
import id.akademigaruda.app.model.Tim;
import id.akademigaruda.app.model.User;
import id.akademigaruda.app.utils.DateUtils;

/**
 * Repository terpusat untuk semua operasi Cloud Firestore Akademi Garuda Muda.
 */
public class AcademyRepository {

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public interface VoidCallback {
        void onSuccess();
        void onError(String message);
    }

    public static class AdminSummary {
        public int totalPemain;
        public int totalPelatih;
        public int totalTim;
        public int totalJadwalPekanIni;
        public Jadwal sesiTerdekat;
    }

    private final FirebaseFirestore db;

    public AcademyRepository() {
        this.db = AkademiGarudaApp.isFirebaseReady() ? FirebaseFirestore.getInstance() : null;
    }

    private boolean ensureReady(VoidCallback cb) {
        if (db == null) {
            cb.onError("Firebase belum terkonfigurasi.");
            return false;
        }
        return true;
    }

    private <T> boolean ensureReady(DataCallback<T> cb) {
        if (db == null) {
            cb.onError("Firebase belum terkonfigurasi.");
            return false;
        }
        return true;
    }

    // ==================== RINGKASAN ADMIN ====================

    public void loadAdminSummary(DataCallback<AdminSummary> callback) {
        if (!ensureReady(callback)) return;

        Task<QuerySnapshot> tPemain = db.collection(FirestoreCollections.PEMAIN).get();
        Task<QuerySnapshot> tPelatih = db.collection(FirestoreCollections.PELATIH).get();
        Task<QuerySnapshot> tTim = db.collection(FirestoreCollections.TIM).get();
        Task<QuerySnapshot> tJadwal = db.collection(FirestoreCollections.JADWAL).get();

        Tasks.whenAllSuccess(tPemain, tPelatih, tTim, tJadwal)
                .addOnSuccessListener(results -> {
                    QuerySnapshot sPemain = (QuerySnapshot) results.get(0);
                    QuerySnapshot sPelatih = (QuerySnapshot) results.get(1);
                    QuerySnapshot sTim = (QuerySnapshot) results.get(2);
                    QuerySnapshot sJadwal = (QuerySnapshot) results.get(3);

                    Map<String, Tim> timMap = new HashMap<>();
                    for (DocumentSnapshot d : sTim.getDocuments()) {
                        Tim t = d.toObject(Tim.class);
                        if (t != null) {
                            if (t.getId() == null) t.setId(d.getId());
                            timMap.put(t.getId(), t);
                        }
                    }

                    AdminSummary summary = new AdminSummary();
                    summary.totalPemain = sPemain.size();
                    summary.totalPelatih = sPelatih.size();
                    summary.totalTim = sTim.size();

                    String today = DateUtils.todayIso();
                    List<Jadwal> upcoming = new ArrayList<>();
                    int pekanIni = 0;

                    for (DocumentSnapshot d : sJadwal.getDocuments()) {
                        Jadwal j = d.toObject(Jadwal.class);
                        if (j == null) continue;
                        if (j.getId() == null) j.setId(d.getId());
                        Tim t = timMap.get(j.getTimId());
                        if (t != null) {
                            j.setNamaTim(t.getNamaTim());
                            j.setKelompokUmur(t.getKelompokUmur());
                        }
                        if (DateUtils.isWithinCurrentWeek(j.getTanggal())) {
                            pekanIni++;
                        }
                        if (j.getTanggal() != null && j.getTanggal().compareTo(today) >= 0) {
                            upcoming.add(j);
                        }
                    }

                    Collections.sort(upcoming, (a, b) -> {
                        int c = safe(a.getTanggal()).compareTo(safe(b.getTanggal()));
                        return c != 0 ? c : safe(a.getJam()).compareTo(safe(b.getJam()));
                    });

                    summary.totalJadwalPekanIni = pekanIni;
                    summary.sesiTerdekat = upcoming.isEmpty() ? null : upcoming.get(0);
                    callback.onSuccess(summary);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat ringkasan: " + e.getLocalizedMessage()));
    }

    // ==================== USERS ====================

    public void getUsersByRole(String role, DataCallback<List<User>> callback) {
        if (!ensureReady(callback)) return;
        db.collection(FirestoreCollections.USERS)
                .whereEqualTo("role", role)
                .get()
                .addOnSuccessListener(snap -> {
                    List<User> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        User u = d.toObject(User.class);
                        if (u != null) {
                            if (u.getId() == null) u.setId(d.getId());
                            list.add(u);
                        }
                    }
                    Collections.sort(list, Comparator.comparing(u -> safe(u.getNama()).toLowerCase()));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat data user: " + e.getLocalizedMessage()));
    }

    public void saveOrtu(User ortu, String password, DataCallback<User> callback) {
        if (!ensureReady(callback)) return;
        ortu.setRole(User.ROLE_ORTU);
        boolean newUser = ortu.getId() == null || ortu.getId().isEmpty();
        if (newUser) {
            FirebaseAuthHelper.createAuthAccount(ortu.getEmail(), password, new FirebaseAuthHelper.CreateAccountCallback() {
                @Override
                public void onSuccess(String uid) {
                    ortu.setId(uid);
                    db.collection(FirestoreCollections.USERS)
                            .document(uid)
                            .set(ortu)
                            .addOnSuccessListener(v -> callback.onSuccess(ortu))
                            .addOnFailureListener(e -> callback.onError("Akun login dibuat, namun gagal menyimpan profil orang tua: " + e.getLocalizedMessage()));
                }

                @Override
                public void onError(String message) {
                    callback.onError(message);
                }
            });
        } else {
            db.collection(FirestoreCollections.USERS)
                    .document(ortu.getId())
                    .set(ortu)
                    .addOnSuccessListener(v -> callback.onSuccess(ortu))
                    .addOnFailureListener(e -> callback.onError("Gagal memperbarui data orang tua: " + e.getLocalizedMessage()));
        }
    }

    public void deleteOrtu(String ortuId, VoidCallback callback) {
        if (!ensureReady(callback)) return;
        db.collection(FirestoreCollections.USERS)
                .document(ortuId)
                .delete()
                .addOnSuccessListener(v -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError("Gagal menghapus orang tua: " + e.getLocalizedMessage()));
    }

    // ==================== PELATIH ====================

    public void getAllPelatih(DataCallback<List<Pelatih>> callback) {
        if (!ensureReady(callback)) return;

        Task<QuerySnapshot> tPelatih = db.collection(FirestoreCollections.PELATIH).get();
        Task<QuerySnapshot> tUsers = db.collection(FirestoreCollections.USERS).get();

        Tasks.whenAllSuccess(tPelatih, tUsers)
                .addOnSuccessListener(results -> {
                    Map<String, User> userMap = mapUsers((QuerySnapshot) results.get(1));
                    List<Pelatih> list = new ArrayList<>();
                    for (DocumentSnapshot d : ((QuerySnapshot) results.get(0)).getDocuments()) {
                        Pelatih p = d.toObject(Pelatih.class);
                        if (p == null) continue;
                        if (p.getId() == null) p.setId(d.getId());
                        User u = userMap.get(p.getUserId());
                        if (u != null) {
                            p.setNama(u.getNama());
                            p.setEmail(u.getEmail());
                        }
                        list.add(p);
                    }
                    Collections.sort(list, Comparator.comparing(p -> safe(p.getNama()).toLowerCase()));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat pelatih: " + e.getLocalizedMessage()));
    }

    public void getPelatihByUserId(String userId, DataCallback<Pelatih> callback) {
        if (!ensureReady(callback)) return;
        db.collection(FirestoreCollections.PELATIH)
                .whereEqualTo("user_id", userId)
                .limit(1)
                .get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) {
                        callback.onSuccess(null);
                        return;
                    }
                    DocumentSnapshot d = snap.getDocuments().get(0);
                    Pelatih p = d.toObject(Pelatih.class);
                    if (p != null && p.getId() == null) p.setId(d.getId());
                    callback.onSuccess(p);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat profil pelatih: " + e.getLocalizedMessage()));
    }

    public void savePelatih(Pelatih pelatih, String nama, String email, VoidCallback callback) {
        savePelatih(pelatih, nama, email, null, callback);
    }

    public void savePelatih(Pelatih pelatih, String nama, String email, String password, VoidCallback callback) {
        if (!ensureReady(callback)) return;

        boolean isNew = pelatih.getId() == null || pelatih.getId().isEmpty();
        DocumentReference pelatihRef = isNew
                ? db.collection(FirestoreCollections.PELATIH).document()
                : db.collection(FirestoreCollections.PELATIH).document(pelatih.getId());
        pelatih.setId(pelatihRef.getId());

        String userId = pelatih.getUserId();
        boolean newUser = userId == null || userId.isEmpty();
        if (newUser) {
            FirebaseAuthHelper.createAuthAccount(email, password, new FirebaseAuthHelper.CreateAccountCallback() {
                @Override
                public void onSuccess(String uid) {
                    pelatih.setUserId(uid);
                    DocumentReference userRef = db.collection(FirestoreCollections.USERS).document(uid);
                    User user = new User(uid, email, nama, User.ROLE_PELATIH);
                    Tasks.whenAll(userRef.set(user), pelatihRef.set(pelatih))
                            .addOnSuccessListener(v -> callback.onSuccess())
                            .addOnFailureListener(e -> callback.onError("Akun login dibuat, namun gagal menyimpan pelatih: " + e.getLocalizedMessage()));
                }

                @Override
                public void onError(String message) {
                    callback.onError(message);
                }
            });
        } else {
            DocumentReference userRef = db.collection(FirestoreCollections.USERS).document(userId);
            User user = new User(userId, email, nama, User.ROLE_PELATIH);
            Tasks.whenAll(userRef.set(user), pelatihRef.set(pelatih))
                    .addOnSuccessListener(v -> callback.onSuccess())
                    .addOnFailureListener(e -> callback.onError("Gagal menyimpan pelatih: " + e.getLocalizedMessage()));
        }
    }

    public void deletePelatih(String pelatihId, VoidCallback callback) {
        if (!ensureReady(callback)) return;
        db.collection(FirestoreCollections.PELATIH)
                .document(pelatihId)
                .delete()
                .addOnSuccessListener(v -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError("Gagal menghapus pelatih: " + e.getLocalizedMessage()));
    }

    // ==================== TIM ====================

    public void getAllTim(DataCallback<List<Tim>> callback) {
        if (!ensureReady(callback)) return;

        Task<QuerySnapshot> tTim = db.collection(FirestoreCollections.TIM).get();
        Task<QuerySnapshot> tPelatih = db.collection(FirestoreCollections.PELATIH).get();
        Task<QuerySnapshot> tUsers = db.collection(FirestoreCollections.USERS).get();
        Task<QuerySnapshot> tPemain = db.collection(FirestoreCollections.PEMAIN).get();

        Tasks.whenAllSuccess(tTim, tPelatih, tUsers, tPemain)
                .addOnSuccessListener(results -> {
                    Map<String, User> userMap = mapUsers((QuerySnapshot) results.get(2));
                    Map<String, String> pelatihNamaMap = new HashMap<>();
                    for (DocumentSnapshot d : ((QuerySnapshot) results.get(1)).getDocuments()) {
                        Pelatih p = d.toObject(Pelatih.class);
                        if (p == null) continue;
                        String id = p.getId() != null ? p.getId() : d.getId();
                        User u = userMap.get(p.getUserId());
                        pelatihNamaMap.put(id, u != null ? u.getNama() : "Coach");
                    }

                    Map<String, Integer> countMap = new HashMap<>();
                    for (DocumentSnapshot d : ((QuerySnapshot) results.get(3)).getDocuments()) {
                        String timId = d.getString("tim_id");
                        if (timId != null) {
                            countMap.put(timId, countMap.getOrDefault(timId, 0) + 1);
                        }
                    }

                    List<Tim> list = new ArrayList<>();
                    for (DocumentSnapshot d : ((QuerySnapshot) results.get(0)).getDocuments()) {
                        Tim t = d.toObject(Tim.class);
                        if (t == null) continue;
                        if (t.getId() == null) t.setId(d.getId());
                        t.setNamaPelatih(pelatihNamaMap.get(t.getPelatihId()));
                        t.setJumlahPemain(countMap.getOrDefault(t.getId(), 0));
                        list.add(t);
                    }
                    Collections.sort(list, Comparator.comparing(t -> safe(t.getKelompokUmur())));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat tim: " + e.getLocalizedMessage()));
    }

    public void saveTim(Tim tim, VoidCallback callback) {
        if (!ensureReady(callback)) return;
        DocumentReference ref = (tim.getId() == null || tim.getId().isEmpty())
                ? db.collection(FirestoreCollections.TIM).document()
                : db.collection(FirestoreCollections.TIM).document(tim.getId());
        tim.setId(ref.getId());
        ref.set(tim)
                .addOnSuccessListener(v -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError("Gagal menyimpan tim: " + e.getLocalizedMessage()));
    }

    public void deleteTim(String timId, VoidCallback callback) {
        if (!ensureReady(callback)) return;
        db.collection(FirestoreCollections.TIM)
                .document(timId)
                .delete()
                .addOnSuccessListener(v -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError("Gagal menghapus tim: " + e.getLocalizedMessage()));
    }

    // ==================== PEMAIN ====================

    public void getAllPemain(DataCallback<List<Pemain>> callback) {
        if (!ensureReady(callback)) return;

        Task<QuerySnapshot> tPemain = db.collection(FirestoreCollections.PEMAIN).get();
        Task<QuerySnapshot> tUsers = db.collection(FirestoreCollections.USERS).get();
        Task<QuerySnapshot> tTim = db.collection(FirestoreCollections.TIM).get();

        Tasks.whenAllSuccess(tPemain, tUsers, tTim)
                .addOnSuccessListener(results -> {
                    Map<String, User> userMap = mapUsers((QuerySnapshot) results.get(1));
                    Map<String, Tim> timMap = mapTim((QuerySnapshot) results.get(2));
                    List<Pemain> list = enrichPemainList(((QuerySnapshot) results.get(0)).getDocuments(), userMap, timMap);
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat pemain: " + e.getLocalizedMessage()));
    }

    public void getPemainByTim(String timId, DataCallback<List<Pemain>> callback) {
        if (!ensureReady(callback)) return;
        Task<QuerySnapshot> tPemain = db.collection(FirestoreCollections.PEMAIN)
                .whereEqualTo("tim_id", timId).get();
        Task<QuerySnapshot> tUsers = db.collection(FirestoreCollections.USERS).get();
        Task<QuerySnapshot> tTim = db.collection(FirestoreCollections.TIM).get();

        Tasks.whenAllSuccess(tPemain, tUsers, tTim)
                .addOnSuccessListener(results -> {
                    Map<String, User> userMap = mapUsers((QuerySnapshot) results.get(1));
                    Map<String, Tim> timMap = mapTim((QuerySnapshot) results.get(2));
                    callback.onSuccess(enrichPemainList(((QuerySnapshot) results.get(0)).getDocuments(), userMap, timMap));
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat pemain tim: " + e.getLocalizedMessage()));
    }

    public void getPemainForOrtuOrPlayer(String userId, String role, DataCallback<List<Pemain>> callback) {
        if (!ensureReady(callback)) return;
        String field = User.ROLE_ORTU.equalsIgnoreCase(role) ? "ortu_id" : "user_id";

        Task<QuerySnapshot> tPemain = db.collection(FirestoreCollections.PEMAIN)
                .whereEqualTo(field, userId).get();
        Task<QuerySnapshot> tTim = db.collection(FirestoreCollections.TIM).get();

        Tasks.whenAllSuccess(tPemain, tTim)
                .addOnSuccessListener(results -> {
                    QuerySnapshot pemainSnap = (QuerySnapshot) results.get(0);
                    Map<String, Tim> timMap = mapTim((QuerySnapshot) results.get(1));
                    List<DocumentSnapshot> docs = pemainSnap.getDocuments();
                    if (docs.isEmpty()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }

                    List<Task<DocumentSnapshot>> userTasks = new ArrayList<>();
                    for (DocumentSnapshot d : docs) {
                        Pemain p = d.toObject(Pemain.class);
                        if (p != null && p.getUserId() != null && !p.getUserId().isEmpty()) {
                            userTasks.add(db.collection(FirestoreCollections.USERS)
                                    .document(p.getUserId()).get()
                                    .continueWith(task -> task.isSuccessful() ? task.getResult() : null));
                        }
                    }

                    if (userTasks.isEmpty()) {
                        callback.onSuccess(enrichPemainList(docs, new HashMap<>(), timMap));
                        return;
                    }

                    Tasks.whenAllSuccess(userTasks)
                            .addOnSuccessListener(userResults -> {
                                Map<String, User> userMap = new HashMap<>();
                                for (Object obj : userResults) {
                                    DocumentSnapshot uDoc = (DocumentSnapshot) obj;
                                    if (uDoc != null && uDoc.exists()) {
                                        User u = uDoc.toObject(User.class);
                                        if (u != null) {
                                            if (u.getId() == null) u.setId(uDoc.getId());
                                            userMap.put(u.getId(), u);
                                        }
                                    }
                                }
                                callback.onSuccess(enrichPemainList(docs, userMap, timMap));
                            })
                            .addOnFailureListener(e -> callback.onSuccess(enrichPemainList(docs, new HashMap<>(), timMap)));
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat profil pemain: " + e.getLocalizedMessage()));
    }

    public void savePemain(Pemain pemain, String nama, String email, VoidCallback callback) {
        savePemain(pemain, nama, email, null, callback);
    }

    public void savePemain(Pemain pemain, String nama, String email, String password, VoidCallback callback) {
        if (!ensureReady(callback)) return;

        boolean isNew = pemain.getId() == null || pemain.getId().isEmpty();
        DocumentReference pemainRef = isNew
                ? db.collection(FirestoreCollections.PEMAIN).document()
                : db.collection(FirestoreCollections.PEMAIN).document(pemain.getId());
        pemain.setId(pemainRef.getId());

        String userId = pemain.getUserId();
        boolean newUser = userId == null || userId.isEmpty();
        if (newUser) {
            FirebaseAuthHelper.createAuthAccount(email, password, new FirebaseAuthHelper.CreateAccountCallback() {
                @Override
                public void onSuccess(String uid) {
                    pemain.setUserId(uid);
                    DocumentReference userRef = db.collection(FirestoreCollections.USERS).document(uid);
                    User user = new User(uid, email, nama, User.ROLE_PEMAIN);
                    Tasks.whenAll(userRef.set(user), pemainRef.set(pemain))
                            .addOnSuccessListener(v -> callback.onSuccess())
                            .addOnFailureListener(e -> callback.onError("Akun login dibuat, namun gagal menyimpan pemain: " + e.getLocalizedMessage()));
                }

                @Override
                public void onError(String message) {
                    callback.onError(message);
                }
            });
        } else {
            DocumentReference userRef = db.collection(FirestoreCollections.USERS).document(userId);
            User user = new User(userId, email, nama, User.ROLE_PEMAIN);
            Tasks.whenAll(userRef.set(user), pemainRef.set(pemain))
                    .addOnSuccessListener(v -> callback.onSuccess())
                    .addOnFailureListener(e -> callback.onError("Gagal menyimpan pemain: " + e.getLocalizedMessage()));
        }
    }

    public void deletePemain(String pemainId, VoidCallback callback) {
        if (!ensureReady(callback)) return;
        db.collection(FirestoreCollections.PEMAIN)
                .document(pemainId)
                .delete()
                .addOnSuccessListener(v -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError("Gagal menghapus pemain: " + e.getLocalizedMessage()));
    }

    // ==================== JADWAL ====================

    public void getAllJadwal(DataCallback<List<Jadwal>> callback) {
        if (!ensureReady(callback)) return;

        Task<QuerySnapshot> tJadwal = db.collection(FirestoreCollections.JADWAL).get();
        Task<QuerySnapshot> tTim = db.collection(FirestoreCollections.TIM).get();

        Tasks.whenAllSuccess(tJadwal, tTim)
                .addOnSuccessListener(results -> {
                    Map<String, Tim> timMap = mapTim((QuerySnapshot) results.get(1));
                    List<Jadwal> list = new ArrayList<>();
                    for (DocumentSnapshot d : ((QuerySnapshot) results.get(0)).getDocuments()) {
                        Jadwal j = d.toObject(Jadwal.class);
                        if (j == null) continue;
                        if (j.getId() == null) j.setId(d.getId());
                        Tim t = timMap.get(j.getTimId());
                        if (t != null) {
                            j.setNamaTim(t.getNamaTim());
                            j.setKelompokUmur(t.getKelompokUmur());
                        }
                        list.add(j);
                    }
                    Collections.sort(list, (a, b) -> {
                        int c = safe(a.getTanggal()).compareTo(safe(b.getTanggal()));
                        return c != 0 ? c : safe(a.getJam()).compareTo(safe(b.getJam()));
                    });
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat jadwal: " + e.getLocalizedMessage()));
    }

    public void getJadwalByTim(String timId, DataCallback<List<Jadwal>> callback) {
        getAllJadwal(new DataCallback<List<Jadwal>>() {
            @Override
            public void onSuccess(List<Jadwal> data) {
                List<Jadwal> filtered = new ArrayList<>();
                for (Jadwal j : data) {
                    if (timId == null || timId.isEmpty() || timId.equals(j.getTimId())) {
                        filtered.add(j);
                    }
                }
                callback.onSuccess(filtered);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void saveJadwal(Jadwal jadwal, VoidCallback callback) {
        if (!ensureReady(callback)) return;
        DocumentReference ref = (jadwal.getId() == null || jadwal.getId().isEmpty())
                ? db.collection(FirestoreCollections.JADWAL).document()
                : db.collection(FirestoreCollections.JADWAL).document(jadwal.getId());
        jadwal.setId(ref.getId());
        ref.set(jadwal)
                .addOnSuccessListener(v -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError("Gagal menyimpan jadwal: " + e.getLocalizedMessage()));
    }

    public void deleteJadwal(String jadwalId, VoidCallback callback) {
        if (!ensureReady(callback)) return;
        db.collection(FirestoreCollections.JADWAL)
                .document(jadwalId)
                .delete()
                .addOnSuccessListener(v -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError("Gagal menghapus jadwal: " + e.getLocalizedMessage()));
    }

    // ==================== PENILAIAN ====================

    public void savePenilaian(Penilaian penilaian, VoidCallback callback) {
        if (!ensureReady(callback)) return;
        DocumentReference ref = (penilaian.getId() == null || penilaian.getId().isEmpty())
                ? db.collection(FirestoreCollections.PENILAIAN).document()
                : db.collection(FirestoreCollections.PENILAIAN).document(penilaian.getId());
        penilaian.setId(ref.getId());
        ref.set(penilaian)
                .addOnSuccessListener(v -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError("Gagal menyimpan penilaian: " + e.getLocalizedMessage()));
    }

    public void getPenilaianByPemain(String pemainId, DataCallback<List<Penilaian>> callback) {
        if (!ensureReady(callback)) return;

        Task<QuerySnapshot> tNilai = db.collection(FirestoreCollections.PENILAIAN)
                .whereEqualTo("pemain_id", pemainId).get();
        Task<QuerySnapshot> tPelatih = db.collection(FirestoreCollections.PELATIH).get();
        Task<QuerySnapshot> tUsers = db.collection(FirestoreCollections.USERS).get()
                .continueWith(task -> task.isSuccessful() ? task.getResult() : null);
        Task<QuerySnapshot> tJadwal = db.collection(FirestoreCollections.JADWAL).get();
        Task<QuerySnapshot> tTim = db.collection(FirestoreCollections.TIM).get();

        Tasks.whenAllSuccess(tNilai, tPelatih, tUsers, tJadwal, tTim)
                .addOnSuccessListener(results -> {
                    QuerySnapshot usersSnap = (QuerySnapshot) results.get(2);
                    Map<String, User> userMap = usersSnap != null ? mapUsers(usersSnap) : new HashMap<>();
                    Map<String, Tim> timMap = mapTim((QuerySnapshot) results.get(4));

                    Map<String, String> pelatihMap = new HashMap<>();
                    for (DocumentSnapshot d : ((QuerySnapshot) results.get(1)).getDocuments()) {
                        Pelatih p = d.toObject(Pelatih.class);
                        if (p == null) continue;
                        String id = p.getId() != null ? p.getId() : d.getId();
                        User u = userMap.get(p.getUserId());
                        String label = (u != null && u.getNama() != null && !u.getNama().isEmpty())
                                ? u.getNama()
                                : (p.getLisensi() != null && !p.getLisensi().isEmpty()
                                        ? "Pelatih (" + p.getLisensi() + ")"
                                        : "Pelatih Akademi");
                        pelatihMap.put(id, label);
                    }

                    Map<String, String> jadwalMap = new HashMap<>();
                    for (DocumentSnapshot d : ((QuerySnapshot) results.get(3)).getDocuments()) {
                        Jadwal j = d.toObject(Jadwal.class);
                        if (j == null) continue;
                        String id = j.getId() != null ? j.getId() : d.getId();
                        Tim t = timMap.get(j.getTimId());
                        if (t != null) j.setNamaTim(t.getNamaTim());
                        jadwalMap.put(id, j.getDisplayTitle());
                    }

                    List<Penilaian> list = new ArrayList<>();
                    for (DocumentSnapshot d : ((QuerySnapshot) results.get(0)).getDocuments()) {
                        Penilaian n = d.toObject(Penilaian.class);
                        if (n == null) continue;
                        if (n.getId() == null) n.setId(d.getId());
                        n.setNamaPelatih(pelatihMap.get(n.getPelatihId()));
                        if (n.getJadwalId() != null && !n.getJadwalId().isEmpty()) {
                            n.setNamaJadwal(jadwalMap.get(n.getJadwalId()));
                        }
                        list.add(n);
                    }

                    // Urutkan terbaru dulu
                    Collections.sort(list, (a, b) -> safe(b.getTanggal()).compareTo(safe(a.getTanggal())));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError("Gagal memuat penilaian: " + e.getLocalizedMessage()));
    }

    // ==================== HELPER MAPPING ====================

    private Map<String, User> mapUsers(QuerySnapshot snap) {
        Map<String, User> map = new HashMap<>();
        for (DocumentSnapshot d : snap.getDocuments()) {
            User u = d.toObject(User.class);
            if (u != null) {
                if (u.getId() == null) u.setId(d.getId());
                map.put(u.getId(), u);
            }
        }
        return map;
    }

    private Map<String, Tim> mapTim(QuerySnapshot snap) {
        Map<String, Tim> map = new HashMap<>();
        for (DocumentSnapshot d : snap.getDocuments()) {
            Tim t = d.toObject(Tim.class);
            if (t != null) {
                if (t.getId() == null) t.setId(d.getId());
                map.put(t.getId(), t);
            }
        }
        return map;
    }

    private List<Pemain> enrichPemainList(List<DocumentSnapshot> docs,
                                          Map<String, User> userMap,
                                          Map<String, Tim> timMap) {
        List<Pemain> list = new ArrayList<>();
        for (DocumentSnapshot d : docs) {
            Pemain p = d.toObject(Pemain.class);
            if (p == null) continue;
            if (p.getId() == null) p.setId(d.getId());
            User u = userMap.get(p.getUserId());
            if (u != null) {
                p.setNama(u.getNama());
                p.setEmail(u.getEmail());
            } else {
                String docNama = d.getString("nama");
                if (docNama != null && !docNama.isEmpty()) {
                    p.setNama(docNama);
                }
            }
            User ortu = userMap.get(p.getOrtuId());
            if (ortu != null) {
                p.setNamaOrtu(ortu.getNama());
            }
            Tim t = timMap.get(p.getTimId());
            if (t != null) {
                p.setNamaTim(t.getNamaTim());
                p.setKelompokUmur(t.getKelompokUmur());
            }
            list.add(p);
        }
        Collections.sort(list, Comparator.comparing(p -> safe(p.getNama()).toLowerCase()));
        return list;
    }

    private String safe(String s) {
        return s != null ? s : "";
    }
}
