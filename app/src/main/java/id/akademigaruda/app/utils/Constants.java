package id.akademigaruda.app.utils;

public final class Constants {

    private Constants() {
    }

    // Intent extras
    public static final String EXTRA_PEMAIN = "extra_pemain";
    public static final String EXTRA_PEMAIN_ID = "extra_pemain_id";
    public static final String EXTRA_PEMAIN_NAMA = "extra_pemain_nama";
    public static final String EXTRA_PEMAIN_TIM = "extra_pemain_tim";
    public static final String EXTRA_JADWAL = "extra_jadwal";
    public static final String EXTRA_PELATIH = "extra_pelatih";
    public static final String EXTRA_TIM = "extra_tim";
    public static final String EXTRA_ORTU = "extra_ortu";
    public static final String EXTRA_READ_ONLY = "extra_read_only";
    public static final String EXTRA_FROM_ROLE = "extra_from_role";

    // Dropdown options
    public static final String[] POSISI_LIST = {
            "Penjaga Gawang",
            "Bek",
            "Gelandang",
            "Penyerang"
    };

    public static final String[] LISENSI_LIST = {
            "AFC A",
            "AFC B",
            "AFC C",
            "PSSI D"
    };

    public static final String[] KELOMPOK_UMUR_LIST = {
            "U-9",
            "U-11",
            "U-13",
            "U-15",
            "U-17"
    };

    public static final String[] FILTER_PEMAIN_LIST = {
            "Semua",
            "U-11",
            "U-13",
            "U-15",
            "U-17"
    };
}
