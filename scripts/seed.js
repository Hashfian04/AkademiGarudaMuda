/**
 * Script seeder data awal Firestore + Firebase Authentication
 * untuk Akademi Garuda Muda.
 *
 * Catatan:
 * - Dokumen `users` dan akun Auth yang sudah Anda buat (admin, pelatih, pemain, ortu) TIDAK ditimpa.
 * - `pelatih_01` dan `pemain_01` otomatis ditautkan ke UID `pelatih`, `pemain`, dan `ortu`
 *   yang sudah ada di collection `users`.
 * - 2 pelatih tambahan & 7 pemain tambahan akan dibuatkan:
 *   1) Akun login di Firebase Authentication (password default: garuda123)
 *   2) Dokumen profil di collection `users`
 *   3) Data lengkap di `pelatih`, `tim`, `pemain`, `jadwal`, dan `penilaian`
 *
 * Cara pakai:
 * 1. Simpan Service Account JSON sebagai: scripts/serviceAccountKey.json
 * 2. Jalankan di folder scripts/:
 *    npm install
 *    node seed.js
 */

const fs = require('fs');
const path = require('path');
const admin = require('firebase-admin');

const KEY_PATH = path.join(__dirname, 'serviceAccountKey.json');
const DEFAULT_PASSWORD = 'garuda123';

if (!fs.existsSync(KEY_PATH)) {
  console.error('❌ File serviceAccountKey.json belum ditemukan di folder scripts/.');
  console.error('   Unduh dari Firebase Console -> Project Settings -> Service accounts -> Generate new private key,');
  console.error('   lalu simpan sebagai: scripts/serviceAccountKey.json');
  process.exit(1);
}

const serviceAccount = require(KEY_PATH);

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
});

const db = admin.firestore();
const auth = admin.auth();

async function getFirstUidByRole(role) {
  const snap = await db.collection('users').where('role', '==', role).limit(1).get();
  if (snap.empty) {
    console.warn(`⚠️  Tidak ditemukan dokumen di collection 'users' dengan role='${role}'.`);
    return null;
  }
  const doc = snap.docs[0];
  console.log(`✓ Menemukan user ${role} existing: ${doc.id} (${doc.data().nama || doc.data().email || '-'})`);
  return doc.id;
}

async function ensureAuthUser({ uid, email, nama }) {
  try {
    const existing = await auth.getUser(uid);
    console.log(`• Akun Auth sudah ada (${existing.email}) -> UID: ${existing.uid}`);
    return existing.uid;
  } catch (err) {
    if (err.code !== 'auth/user-not-found') throw err;
  }

  try {
    const byEmail = await auth.getUserByEmail(email);
    console.log(`• Email ${email} sudah terdaftar di Auth -> pakai UID: ${byEmail.uid}`);
    return byEmail.uid;
  } catch (err) {
    if (err.code !== 'auth/user-not-found') throw err;
  }

  const created = await auth.createUser({
    uid,
    email,
    password: DEFAULT_PASSWORD,
    displayName: nama,
  });
  console.log(`+ Akun Auth dibuat: ${created.email} (password: ${DEFAULT_PASSWORD})`);
  return created.uid;
}

async function seed() {
  console.log('Memeriksa collection users yang sudah ada...');
  const uidPelatihUtama = (await getFirstUidByRole('pelatih')) || 'seed_user_pelatih_01';
  const uidPemainUtama = (await getFirstUidByRole('pemain')) || 'seed_user_pemain_01';
  const uidOrtuUtama = (await getFirstUidByRole('ortu')) || 'seed_user_ortu_01';

  console.log('\nMembuat akun Firebase Authentication untuk data tambahan...');
  const extraAccounts = [
    { uid: 'seed_user_pelatih_02', email: 'andi.wijaya@akademigaruda.id', nama: 'Coach Andi Wijaya', role: 'pelatih' },
    { uid: 'seed_user_pelatih_03', email: 'teguh.p@akademigaruda.id', nama: 'Coach Teguh Prasetyo', role: 'pelatih' },
    { uid: 'seed_user_pemain_02', email: 'dimas.kusuma@akademigaruda.id', nama: 'Dimas Kusuma', role: 'pemain' },
    { uid: 'seed_user_pemain_03', email: 'fajar.nugroho@akademigaruda.id', nama: 'Fajar Nugroho', role: 'pemain' },
    { uid: 'seed_user_pemain_04', email: 'gilang.ramadhan@akademigaruda.id', nama: 'Gilang Ramadhan', role: 'pemain' },
    { uid: 'seed_user_pemain_05', email: 'rafi.maulana@akademigaruda.id', nama: 'Rafi Maulana', role: 'pemain' },
    { uid: 'seed_user_pemain_06', email: 'ahmad.fauzan@akademigaruda.id', nama: 'Ahmad Fauzan', role: 'pemain' },
    { uid: 'seed_user_pemain_07', email: 'bagas.saputra@akademigaruda.id', nama: 'Bagas Saputra', role: 'pemain' },
    { uid: 'seed_user_pemain_08', email: 'ilham.kurniawan@akademigaruda.id', nama: 'Ilham Kurniawan', role: 'pemain' },
  ];

  const resolvedUid = {};
  for (const acc of extraAccounts) {
    resolvedUid[acc.uid] = await ensureAuthUser(acc);
  }

  const batch = db.batch();

  // Simpan dokumen `users` untuk akun tambahan
  for (const acc of extraAccounts) {
    const finalUid = resolvedUid[acc.uid];
    batch.set(
      db.collection('users').doc(finalUid),
      {
        id: finalUid,
        email: acc.email,
        nama: acc.nama,
        role: acc.role,
      },
      { merge: true }
    );
  }

  // ==================== 1. PELATIH (3 pelatih) ====================
  const pelatihList = [
    { id: 'pelatih_01', user_id: uidPelatihUtama, no_hp: '081288901122', lisensi: 'AFC B' },
    { id: 'pelatih_02', user_id: resolvedUid['seed_user_pelatih_02'], no_hp: '081344556677', lisensi: 'AFC A' },
    { id: 'pelatih_03', user_id: resolvedUid['seed_user_pelatih_03'], no_hp: '085677112233', lisensi: 'AFC C' },
  ];
  for (const p of pelatihList) {
    batch.set(db.collection('pelatih').doc(p.id), p, { merge: true });
  }

  // ==================== 2. TIM (4 kelompok umur) ====================
  const timList = [
    { id: 'tim_u11', pelatih_id: 'pelatih_03', nama_tim: 'Garuda Muda U-11', kelompok_umur: 'U-11' },
    { id: 'tim_u13', pelatih_id: 'pelatih_01', nama_tim: 'Garuda Muda U-13', kelompok_umur: 'U-13' },
    { id: 'tim_u15', pelatih_id: 'pelatih_02', nama_tim: 'Garuda Muda U-15', kelompok_umur: 'U-15' },
    { id: 'tim_u17', pelatih_id: 'pelatih_02', nama_tim: 'Garuda Muda U-17', kelompok_umur: 'U-17' },
  ];
  for (const t of timList) {
    batch.set(db.collection('tim').doc(t.id), t, { merge: true });
  }

  // ==================== 3. PEMAIN (8 pemain lintas tim) ====================
  const pemainList = [
    { id: 'pemain_01', user_id: uidPemainUtama, ortu_id: uidOrtuUtama, tim_id: 'tim_u13', tgl_lahir: '2013-05-14', posisi: 'Penyerang', no_punggung: 10 },
    { id: 'pemain_02', user_id: resolvedUid['seed_user_pemain_02'], ortu_id: uidOrtuUtama, tim_id: 'tim_u13', tgl_lahir: '2013-08-21', posisi: 'Bek', no_punggung: 4 },
    { id: 'pemain_03', user_id: resolvedUid['seed_user_pemain_03'], ortu_id: '', tim_id: 'tim_u13', tgl_lahir: '2013-02-11', posisi: 'Gelandang', no_punggung: 6 },
    { id: 'pemain_04', user_id: resolvedUid['seed_user_pemain_04'], ortu_id: '', tim_id: 'tim_u13', tgl_lahir: '2013-11-03', posisi: 'Penyerang', no_punggung: 11 },
    { id: 'pemain_05', user_id: resolvedUid['seed_user_pemain_05'], ortu_id: uidOrtuUtama, tim_id: 'tim_u11', tgl_lahir: '2015-04-18', posisi: 'Penjaga Gawang', no_punggung: 1 },
    { id: 'pemain_06', user_id: resolvedUid['seed_user_pemain_06'], ortu_id: '', tim_id: 'tim_u15', tgl_lahir: '2011-09-09', posisi: 'Gelandang', no_punggung: 8 },
    { id: 'pemain_07', user_id: resolvedUid['seed_user_pemain_07'], ortu_id: '', tim_id: 'tim_u17', tgl_lahir: '2009-07-25', posisi: 'Penyerang', no_punggung: 9 },
    { id: 'pemain_08', user_id: resolvedUid['seed_user_pemain_08'], ortu_id: '', tim_id: 'tim_u15', tgl_lahir: '2011-12-12', posisi: 'Bek', no_punggung: 5 },
  ];
  for (const p of pemainList) {
    batch.set(db.collection('pemain').doc(p.id), p, { merge: true });
  }

  // ==================== 4. JADWAL (6 sesi latihan & pertandingan) ====================
  const jadwalList = [
    { id: 'jadwal_01', tim_id: 'tim_u13', jenis: 'Latihan', tanggal: '2026-12-24', jam: '16:00', lokasi: 'Lapangan A, Komplek Senayan' },
    { id: 'jadwal_02', tim_id: 'tim_u15', jenis: 'Latihan', tanggal: '2026-12-24', jam: '17:30', lokasi: 'Lapangan B, Komplek Senayan' },
    { id: 'jadwal_03', tim_id: 'tim_u13', jenis: 'Pertandingan', tanggal: '2026-12-26', jam: '08:30', lokasi: 'Stadion Mini Cibubur' },
    { id: 'jadwal_04', tim_id: 'tim_u11', jenis: 'Latihan', tanggal: '2026-12-26', jam: '15:30', lokasi: 'Lapangan A, Komplek Senayan' },
    { id: 'jadwal_05', tim_id: 'tim_u17', jenis: 'Pertandingan', tanggal: '2026-12-27', jam: '09:00', lokasi: 'Stadion Utama Ragunan' },
    { id: 'jadwal_06', tim_id: 'tim_u13', jenis: 'Latihan', tanggal: '2026-12-29', jam: '16:00', lokasi: 'Lapangan A, Komplek Senayan' },
  ];
  for (const j of jadwalList) {
    batch.set(db.collection('jadwal').doc(j.id), j, { merge: true });
  }

  // ==================== 5. PENILAIAN (8 riwayat penilaian) ====================
  const penilaianList = [
    {
      id: 'penilaian_01',
      pemain_id: 'pemain_01',
      pelatih_id: 'pelatih_01',
      jadwal_id: 'jadwal_01',
      tanggal: '2026-10-28',
      teknik: 76,
      fisik: 70,
      disiplin: 86,
      catatan: 'Kehadiran tepat waktu 100%. Latihan passing kaki kiri mulai konsisten.',
    },
    {
      id: 'penilaian_02',
      pemain_id: 'pemain_01',
      pelatih_id: 'pelatih_01',
      jadwal_id: 'jadwal_03',
      tanggal: '2026-11-14',
      teknik: 80,
      fisik: 74,
      disiplin: 89,
      catatan: 'Pergerakan tanpa bola sudah jauh lebih aktif. Pertahankan komunikasi dengan gelandang.',
    },
    {
      id: 'penilaian_03',
      pemain_id: 'pemain_01',
      pelatih_id: 'pelatih_01',
      jadwal_id: 'jadwal_01',
      tanggal: '2026-12-05',
      teknik: 82,
      fisik: 76,
      disiplin: 90,
      catatan: 'Dribbling di ruang sempit meningkat pesat, penyelesaian akhir makin tenang.',
    },
    {
      id: 'penilaian_04',
      pemain_id: 'pemain_01',
      pelatih_id: 'pelatih_01',
      jadwal_id: 'jadwal_06',
      tanggal: '2026-12-20',
      teknik: 85,
      fisik: 79,
      disiplin: 93,
      catatan: 'Kontrol bola dan penyelesaian akhir sangat baik saat sesi finishing. Tingkatkan stamina 15 menit terakhir.',
    },
    {
      id: 'penilaian_05',
      pemain_id: 'pemain_02',
      pelatih_id: 'pelatih_01',
      jadwal_id: 'jadwal_01',
      tanggal: '2026-12-20',
      teknik: 79,
      fisik: 83,
      disiplin: 90,
      catatan: 'Timing tekel bersih dan koordinasi garis pertahanan sangat solid.',
    },
    {
      id: 'penilaian_06',
      pemain_id: 'pemain_03',
      pelatih_id: 'pelatih_01',
      jadwal_id: 'jadwal_01',
      tanggal: '2026-12-20',
      teknik: 83,
      fisik: 81,
      disiplin: 88,
      catatan: 'Visi umpan terobosan bagus, perlu lebih cepat saat transisi bertahan.',
    },
    {
      id: 'penilaian_07',
      pemain_id: 'pemain_04',
      pelatih_id: 'pelatih_01',
      jadwal_id: 'jadwal_03',
      tanggal: '2026-12-21',
      teknik: 81,
      fisik: 84,
      disiplin: 87,
      catatan: 'Kecepatan sprint di sayap sangat membantu serangan balik.',
    },
    {
      id: 'penilaian_08',
      pemain_id: 'pemain_05',
      pelatih_id: 'pelatih_03',
      jadwal_id: 'jadwal_04',
      tanggal: '2026-12-21',
      teknik: 82,
      fisik: 77,
      disiplin: 94,
      catatan: 'Refleks penyelamatan jarak dekat sangat baik dan berani keluar mengantisipasi bola lambung.',
    },
  ];
  for (const n of penilaianList) {
    batch.set(db.collection('penilaian').doc(n.id), n, { merge: true });
  }

  await batch.commit();
  console.log('\n✅ Berhasil mengisi data lengkap + akun Authentication:');
  console.log(`   - ${pelatihList.length} pelatih`);
  console.log(`   - ${timList.length} tim (U-11, U-13, U-15, U-17)`);
  console.log(`   - ${pemainList.length} pemain`);
  console.log(`   - ${jadwalList.length} jadwal`);
  console.log(`   - ${penilaianList.length} penilaian`);
  console.log(`   - Password default akun tambahan: ${DEFAULT_PASSWORD}`);
}

seed()
  .then(() => process.exit(0))
  .catch((err) => {
    console.error('❌ Gagal menjalankan seeder:', err);
    process.exit(1);
  });
