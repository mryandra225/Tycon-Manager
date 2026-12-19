package com.example.data.catalog

import com.example.data.model.CityNode

/**
 * Complete Indonesian administrative coverage across all 38 provinces
 * (Kota & Kabupaten from Sabang to Merauke), mapped cleanly onto the
 * normalized Nusantara map canvas coordinates.
 */
object IndonesiaRegions {
    private data class ProvinceHub(
        val province: String,
        val island: String,
        val baseCode: String,
        val baseX: Float,
        val baseY: Float,
        val minRep: Int,
        val regions: List<String>,
    )

    private val provinceHubs: List<ProvinceHub> = listOf(
        // === SUMATERA (10 Provinsi) ===
        ProvinceHub(
            "Aceh", "Sumatera", "ACH", 0.085f, 0.16f, 160,
            listOf(
                "Kota Banda Aceh", "Kota Sabang", "Kota Lhokseumawe", "Kota Langsa", "Kota Subulussalam",
                "Kab. Aceh Besar", "Kab. Pidie", "Kab. Pidie Jaya", "Kab. Bireuen", "Kab. Aceh Utara",
                "Kab. Aceh Timur", "Kab. Aceh Tamiang", "Kab. Aceh Tengah", "Kab. Bener Meriah", "Kab. Gayo Lues",
                "Kab. Aceh Tenggara", "Kab. Aceh Jaya", "Kab. Aceh Barat", "Kab. Nagan Raya", "Kab. Aceh Barat Daya",
                "Kab. Aceh Selatan", "Kab. Aceh Singkil", "Kab. Simeulue",
            ),
        ),
        ProvinceHub(
            "Sumatera Utara", "Sumatera", "SUT", 0.135f, 0.26f, 120,
            listOf(
                "Kota Medan", "Kota Binjai", "Kota Tebing Tinggi", "Kota Pematangsiantar", "Kota Tanjungbalai",
                "Kota Sibolga", "Kota Padangsidimpuan", "Kota Gunungsitoli",
                "Kab. Deli Serdang", "Kab. Serdang Bedagai", "Kab. Langkat", "Kab. Karo", "Kab. Simalungun",
                "Kab. Asahan", "Kab. Batu Bara", "Kab. Labuhanbatu", "Kab. Labuhanbatu Utara", "Kab. Labuhanbatu Selatan",
                "Kab. Tapanuli Utara", "Kab. Tapanuli Tengah", "Kab. Tapanuli Selatan", "Kab. Toba", "Kab. Samosir",
                "Kab. Humbang Hasundutan", "Kab. Dairi", "Kab. Pakpak Bharat", "Kab. Mandailing Natal",
                "Kab. Padang Lawas", "Kab. Padang Lawas Utara", "Kab. Nias", "Kab. Nias Selatan", "Kab. Nias Utara", "Kab. Nias Barat",
            ),
        ),
        ProvinceHub(
            "Sumatera Barat", "Sumatera", "SB", 0.165f, 0.48f, 90,
            listOf(
                "Kota Padang", "Kota Bukittinggi", "Kota Payakumbuh", "Kota Solok", "Kota Sawahlunto",
                "Kota Padang Panjang", "Kota Pariaman",
                "Kab. Padang Pariaman", "Kab. Agam", "Kab. Tanah Datar", "Kab. Lima Puluh Kota", "Kab. Solok",
                "Kab. Solok Selatan", "Kab. Sijunjung", "Kab. Dharmasraya", "Kab. Pesisir Selatan",
                "Kab. Pasaman", "Kab. Pasaman Barat", "Kab. Kepulauan Mentawai",
            ),
        ),
        ProvinceHub(
            "Riau", "Sumatera", "RIU", 0.195f, 0.38f, 95,
            listOf(
                "Kota Pekanbaru", "Kota Dumai",
                "Kab. Kampar", "Kab. Pelalawan", "Kab. Siak", "Kab. Bengkalis", "Kab. Rokan Hulu",
                "Kab. Rokan Hilir", "Kab. Indragiri Hulu", "Kab. Indragiri Hilir", "Kab. Kuantan Singingi", "Kab. Kepulauan Meranti",
            ),
        ),
        ProvinceHub(
            "Kepulauan Riau", "Sumatera", "KPR", 0.245f, 0.34f, 170,
            listOf(
                "Kota Batam", "Kota Tanjungpinang",
                "Kab. Bintan", "Kab. Karimun", "Kab. Lingga", "Kab. Natuna", "Kab. Kepulauan Anambas",
            ),
        ),
        ProvinceHub(
            "Jambi", "Sumatera", "JMB", 0.225f, 0.48f, 80,
            listOf(
                "Kota Jambi", "Kota Sungai Penuh",
                "Kab. Muaro Jambi", "Kab. Batanghari", "Kab. Bungo", "Kab. Tebo", "Kab. Sarolangun",
                "Kab. Merangin", "Kab. Kerinci", "Kab. Tanjung Jabung Barat", "Kab. Tanjung Jabung Timur",
            ),
        ),
        ProvinceHub(
            "Sumatera Selatan", "Sumatera", "SSL", 0.26f, 0.56f, 60,
            listOf(
                "Kota Palembang", "Kota Prabumulih", "Kota Lubuklinggau", "Kota Pagar Alam",
                "Kab. Banyuasin", "Kab. Musi Banyuasin", "Kab. Musi Rawas", "Kab. Musi Rawas Utara",
                "Kab. Ogan Ilir", "Kab. Ogan Komering Ilir", "Kab. Ogan Komering Ulu", "Kab. OKU Timur",
                "Kab. OKU Selatan", "Kab. Muara Enim", "Kab. Lahat", "Kab. Empat Lawang", "Kab. Penukal Abab Lematang Ilir",
            ),
        ),
        ProvinceHub(
            "Bangka Belitung", "Sumatera", "BBL", 0.31f, 0.53f, 130,
            listOf(
                "Kota Pangkalpinang", "Kab. Bangka", "Kab. Bangka Barat", "Kab. Bangka Tengah",
                "Kab. Bangka Selatan", "Kab. Belitung", "Kab. Belitung Timur",
            ),
        ),
        ProvinceHub(
            "Bengkulu", "Sumatera", "BKL", 0.215f, 0.59f, 95,
            listOf(
                "Kota Bengkulu", "Kab. Bengkulu Tengah", "Kab. Bengkulu Utara", "Kab. Bengkulu Selatan",
                "Kab. Seluma", "Kab. Kaur", "Kab. Mukomuko", "Kab. Rejang Lebong", "Kab. Kepahiang", "Kab. Lebong",
            ),
        ),
        ProvinceHub(
            "Lampung", "Sumatera", "LPG", 0.295f, 0.66f, 0,
            listOf(
                "Kota Bandar Lampung", "Kota Metro",
                "Kab. Lampung Selatan", "Kab. Lampung Tengah", "Kab. Lampung Utara", "Kab. Lampung Timur",
                "Kab. Lampung Barat", "Kab. Pesawaran", "Kab. Pringsewu", "Kab. Tanggamus", "Kab. Pesisir Barat",
                "Kab. Tulang Bawang", "Kab. Tulang Bawang Barat", "Kab. Mesuji", "Kab. Way Kanan",
            ),
        ),

        // === JAWA (6 Provinsi) ===
        ProvinceHub(
            "Banten", "Jawa", "BTN", 0.315f, 0.72f, 0,
            listOf(
                "Kota Serang", "Kota Cilegon", "Kota Tangerang", "Kota Tangerang Selatan",
                "Kab. Tangerang", "Kab. Serang", "Kab. Pandeglang", "Kab. Lebak",
            ),
        ),
        ProvinceHub(
            "DKI Jakarta", "Jawa", "JKT", 0.34f, 0.72f, 0,
            listOf(
                "Kota Jakarta Pusat", "Kota Jakarta Utara", "Kota Jakarta Barat",
                "Kota Jakarta Selatan", "Kota Jakarta Timur", "Kab. Kepulauan Seribu",
            ),
        ),
        ProvinceHub(
            "Jawa Barat", "Jawa", "JBR", 0.38f, 0.76f, 0,
            listOf(
                "Kota Bandung", "Kota Bekasi", "Kota Bogor", "Kota Depok", "Kota Cimahi",
                "Kota Sukabumi", "Kota Cirebon", "Kota Tasikmalaya", "Kota Banjar",
                "Kab. Bekasi", "Kab. Bogor", "Kab. Karawang", "Kab. Subang", "Kab. Purwakarta",
                "Kab. Bandung", "Kab. Bandung Barat", "Kab. Sumedang", "Kab. Indramayu", "Kab. Cirebon",
                "Kab. Majalengka", "Kab. Kuningan", "Kab. Garut", "Kab. Tasikmalaya", "Kab. Ciamis",
                "Kab. Pangandaran", "Kab. Cianjur", "Kab. Sukabumi",
            ),
        ),
        ProvinceHub(
            "Jawa Tengah", "Jawa", "JTG", 0.44f, 0.75f, 0,
            listOf(
                "Kota Semarang", "Kota Surakarta (Solo)", "Kota Magelang", "Kota Salatiga", "Kota Pekalongan", "Kota Tegal",
                "Kab. Brebes", "Kab. Tegal", "Kab. Pemalang", "Kab. Pekalongan", "Kab. Batang", "Kab. Kendal",
                "Kab. Demak", "Kab. Kudus", "Kab. Jepara", "Kab. Pati", "Kab. Rembang", "Kab. Blora",
                "Kab. Grobogan", "Kab. Semarang", "Kab. Boyolali", "Kab. Klaten", "Kab. Sukoharjo",
                "Kab. Karanganyar", "Kab. Wonogiri", "Kab. Sragen", "Kab. Magelang", "Kab. Temanggung",
                "Kab. Wonosobo", "Kab. Purworejo", "Kab. Kebumen", "Kab. Banyumas", "Kab. Cilacap", "Kab. Purbalingga", "Kab. Banjarnegara",
            ),
        ),
        ProvinceHub(
            "DI Yogyakarta", "Jawa", "DIY", 0.445f, 0.81f, 0,
            listOf("Kota Yogyakarta", "Kab. Sleman", "Kab. Bantul", "Kab. Gunungkidul", "Kab. Kulon Progo"),
        ),
        ProvinceHub(
            "Jawa Timur", "Jawa", "JTM", 0.52f, 0.77f, 0,
            listOf(
                "Kota Surabaya", "Kota Malang", "Kota Batu", "Kota Kediri", "Kota Blitar", "Kota Madiun",
                "Kota Mojokerto", "Kota Pasuruan", "Kota Probolinggo",
                "Kab. Sidoarjo", "Kab. Gresik", "Kab. Lamongan", "Kab. Tuban", "Kab. Bojonegoro",
                "Kab. Mojokerto", "Kab. Jombang", "Kab. Nganjuk", "Kab. Madiun", "Kab. Ngawi",
                "Kab. Magetan", "Kab. Ponorogo", "Kab. Pacitan", "Kab. Kediri", "Kab. Tulungagung",
                "Kab. Trenggalek", "Kab. Blitar", "Kab. Malang", "Kab. Pasuruan", "Kab. Probolinggo",
                "Kab. Lumajang", "Kab. Jember", "Kab. Bondowoso", "Kab. Situbondo", "Kab. Banyuwangi",
                "Kab. Bangkalan", "Kab. Sampang", "Kab. Pamekasan", "Kab. Sumenep",
            ),
        ),

        // === BALI & NUSA TENGGARA (3 Provinsi) ===
        ProvinceHub(
            "Bali", "Bali", "BLI", 0.60f, 0.80f, 40,
            listOf(
                "Kota Denpasar", "Kab. Badung", "Kab. Gianyar", "Kab. Tabanan", "Kab. Jembrana",
                "Kab. Buleleng", "Kab. Bangli", "Kab. Klungkung", "Kab. Karangasem",
            ),
        ),
        ProvinceHub(
            "Nusa Tenggara Barat", "Nusa Tenggara", "NTB", 0.65f, 0.82f, 100,
            listOf(
                "Kota Mataram", "Kota Bima", "Kab. Lombok Barat", "Kab. Lombok Tengah", "Kab. Lombok Timur",
                "Kab. Lombok Utara", "Kab. Sumbawa Barat", "Kab. Sumbawa", "Kab. Dompu", "Kab. Bima",
            ),
        ),
        ProvinceHub(
            "Nusa Tenggara Timur", "Nusa Tenggara", "NTT", 0.74f, 0.84f, 190,
            listOf(
                "Kota Kupang", "Kab. Manggarai Barat", "Kab. Manggarai", "Kab. Manggarai Timur", "Kab. Ngada",
                "Kab. Nagekeo", "Kab. Ende", "Kab. Sikka", "Kab. Flores Timur", "Kab. Lembata", "Kab. Alor",
                "Kab. Sumba Barat Daya", "Kab. Sumba Barat", "Kab. Sumba Tengah", "Kab. Sumba Timur",
                "Kab. Kupang", "Kab. Timor Tengah Selatan", "Kab. Timor Tengah Utara", "Kab. Belu",
                "Kab. Malaka", "Kab. Rote Ndao", "Kab. Sabu Raijua",
            ),
        ),

        // === KALIMANTAN (5 Provinsi) ===
        ProvinceHub(
            "Kalimantan Barat", "Kalimantan", "KBR", 0.42f, 0.43f, 140,
            listOf(
                "Kota Pontianak", "Kota Singkawang", "Kab. Kubu Raya", "Kab. Mempawah", "Kab. Bengkayang",
                "Kab. Sambas", "Kab. Landak", "Kab. Sanggau", "Kab. Sekadau", "Kab. Sintang",
                "Kab. Melawi", "Kab. Kapuas Hulu", "Kab. Kayong Utara", "Kab. Ketapang",
            ),
        ),
        ProvinceHub(
            "Kalimantan Tengah", "Kalimantan", "KTG", 0.49f, 0.50f, 165,
            listOf(
                "Kota Palangka Raya", "Kab. Kotawaringin Barat", "Kab. Kotawaringin Timur", "Kab. Sukamara",
                "Kab. Lamandau", "Kab. Seruyan", "Kab. Katingan", "Kab. Pulang Pisau", "Kab. Kapuas",
                "Kab. Gunung Mas", "Kab. Barito Selatan", "Kab. Barito Timur", "Kab. Barito Utara", "Kab. Murung Raya",
            ),
        ),
        ProvinceHub(
            "Kalimantan Selatan", "Kalimantan", "KSL", 0.55f, 0.55f, 175,
            listOf(
                "Kota Banjarmasin", "Kota Banjarbaru", "Kab. Banjar", "Kab. Barito Kuala", "Kab. Tanah Laut",
                "Kab. Tanah Bumbu", "Kab. Kotabaru", "Kab. Tapin", "Kab. Hulu Sungai Selatan",
                "Kab. Hulu Sungai Tengah", "Kab. Hulu Sungai Utara", "Kab. Balangan", "Kab. Tabalong",
            ),
        ),
        ProvinceHub(
            "Kalimantan Timur", "Kalimantan", "KTM", 0.60f, 0.43f, 200,
            listOf(
                "Kota Samarinda", "Kota Balikpapan", "Kota Bontang", "Kab. Kutai Kartanegara",
                "Kab. Kutai Timur", "Kab. Kutai Barat", "Kab. Mahakam Ulu", "Kab. Penajam Paser Utara",
                "Kab. Paser", "Kab. Berau",
            ),
        ),
        ProvinceHub(
            "Kalimantan Utara", "Kalimantan", "KTR", 0.60f, 0.30f, 240,
            listOf("Kota Tarakan", "Kab. Bulungan", "Kab. Malinau", "Kab. Nunukan", "Kab. Tana Tidung"),
        ),

        // === SULAWESI (6 Provinsi) ===
        ProvinceHub(
            "Sulawesi Utara", "Sulawesi", "SLU", 0.74f, 0.36f, 240,
            listOf(
                "Kota Manado", "Kota Bitung", "Kota Tomohon", "Kota Kotamobagu",
                "Kab. Minahasa", "Kab. Minahasa Utara", "Kab. Minahasa Selatan", "Kab. Minahasa Tenggara",
                "Kab. Bolaang Mongondow", "Kab. Bolmong Utara", "Kab. Bolmong Timur", "Kab. Bolmong Selatan",
                "Kab. Kepulauan Sangihe", "Kab. Kepulauan Siau Tagulandang Biaro", "Kab. Kepulauan Talaud",
            ),
        ),
        ProvinceHub(
            "Gorontalo", "Sulawesi", "GTO", 0.71f, 0.40f, 220,
            listOf(
                "Kota Gorontalo", "Kab. Gorontalo", "Kab. Gorontalo Utara", "Kab. Bone Bolango",
                "Kab. Boalemo", "Kab. Pohuwato",
            ),
        ),
        ProvinceHub(
            "Sulawesi Tengah", "Sulawesi", "SLT", 0.68f, 0.49f, 210,
            listOf(
                "Kota Palu", "Kab. Donggala", "Kab. Sigi", "Kab. Parigi Moutong", "Kab. Poso",
                "Kab. Tojo Una-Una", "Kab. Banggai", "Kab. Banggai Kepulauan", "Kab. Banggai Laut",
                "Kab. Morowali", "Kab. Morowali Utara", "Kab. Toli-Toli", "Kab. Buol",
            ),
        ),
        ProvinceHub(
            "Sulawesi Barat", "Sulawesi", "SLB", 0.66f, 0.55f, 195,
            listOf("Kab. Mamuju", "Kab. Mamuju Tengah", "Kab. Pasangkayu", "Kab. Majene", "Kab. Polewali Mandar", "Kab. Mamasa"),
        ),
        ProvinceHub(
            "Sulawesi Selatan", "Sulawesi", "SLS", 0.675f, 0.62f, 160,
            listOf(
                "Kota Makassar", "Kota Parepare", "Kota Palopo", "Kab. Gowa", "Kab. Maros", "Kab. Takalar",
                "Kab. Jeneponto", "Kab. Bantaeng", "Kab. Bulukumba", "Kab. Kepulauan Selayar", "Kab. Sinjai",
                "Kab. Bone", "Kab. Soppeng", "Kab. Wajo", "Kab. Sidenreng Rappang", "Kab. Pinrang",
                "Kab. Barru", "Kab. Pangkajene dan Kepulauan", "Kab. Enrekang", "Kab. Tana Toraja",
                "Kab. Toraja Utara", "Kab. Luwu", "Kab. Luwu Utara", "Kab. Luwu Timur",
            ),
        ),
        ProvinceHub(
            "Sulawesi Tenggara", "Sulawesi", "SLG", 0.725f, 0.62f, 215,
            listOf(
                "Kota Kendari", "Kota Baubau", "Kab. Konawe", "Kab. Konawe Selatan", "Kab. Konawe Utara",
                "Kab. Konawe Kepulauan", "Kab. Kolaka", "Kab. Kolaka Timur", "Kab. Kolaka Utara",
                "Kab. Bombana", "Kab. Muna", "Kab. Muna Barat", "Kab. Buton", "Kab. Buton Utara",
                "Kab. Buton Tengah", "Kab. Buton Selatan", "Kab. Wakatobi",
            ),
        ),

        // === MALUKU & PAPUA (8 Provinsi) ===
        ProvinceHub(
            "Maluku Utara", "Maluku", "MLU", 0.80f, 0.43f, 270,
            listOf(
                "Kota Ternate", "Kota Tidore Kepulauan", "Kab. Halmahera Barat", "Kab. Halmahera Tengah",
                "Kab. Halmahera Timur", "Kab. Halmahera Selatan", "Kab. Halmahera Utara",
                "Kab. Kepulauan Sula", "Kab. Pulau Morotai", "Kab. Pulau Taliabu",
            ),
        ),
        ProvinceHub(
            "Maluku", "Maluku", "MLK", 0.82f, 0.59f, 290,
            listOf(
                "Kota Ambon", "Kota Tual", "Kab. Maluku Tengah", "Kab. Maluku Tenggara", "Kab. Buru",
                "Kab. Buru Selatan", "Kab. Seram Bagian Barat", "Kab. Seram Bagian Timur",
                "Kab. Kepulauan Tanimbar", "Kab. Kepulauan Aru", "Kab. Maluku Barat Daya",
            ),
        ),
        ProvinceHub(
            "Papua Barat Daya", "Papua", "PBD", 0.865f, 0.51f, 320,
            listOf("Kota Sorong", "Kab. Sorong", "Kab. Sorong Selatan", "Kab. Raja Ampat", "Kab. Maybrat", "Kab. Tambrauw"),
        ),
        ProvinceHub(
            "Papua Barat", "Papua", "PBR", 0.885f, 0.55f, 330,
            listOf("Kab. Manokwari", "Kab. Manokwari Selatan", "Kab. Pegunungan Arfak", "Kab. Teluk Bintuni", "Kab. Teluk Wondama", "Kab. Fakfak", "Kab. Kaimana"),
        ),
        ProvinceHub(
            "Papua", "Papua", "PPA", 0.94f, 0.55f, 350,
            listOf(
                "Kota Jayapura", "Kab. Jayapura", "Kab. Keerom", "Kab. Sarmi", "Kab. Mamberamo Raya",
                "Kab. Biak Numfor", "Kab. Supiori", "Kab. Kepulauan Yapen", "Kab. Waropen",
            ),
        ),
        ProvinceHub(
            "Papua Tengah", "Papua", "PPT", 0.91f, 0.60f, 360,
            listOf("Kab. Nabire", "Kab. Mimika", "Kab. Paniai", "Kab. Deiyai", "Kab. Dogiyai", "Kab. Intan Jaya", "Kab. Puncak", "Kab. Puncak Jaya"),
        ),
        ProvinceHub(
            "Papua Pegunungan", "Papua", "PPG", 0.945f, 0.61f, 370,
            listOf("Kab. Jayawijaya", "Kab. Lanny Jaya", "Kab. Mamberamo Tengah", "Kab. Yalimo", "Kab. Tolikara", "Kab. Nduga", "Kab. Yahukimo", "Kab. Pegunungan Bintang"),
        ),
        ProvinceHub(
            "Papua Selatan", "Papua", "PPS", 0.945f, 0.69f, 380,
            listOf("Kab. Merauke", "Kab. Boven Digoel", "Kab. Mappi", "Kab. Asmat"),
        ),
    )

    data class RegionalStop(
        val id: String,
        val displayName: String,
        val province: String,
        val island: String,
        val code: String,
        val normX: Float,
        val normY: Float,
        val minRep: Int,
    )

    val allStops: List<RegionalStop> by lazy {
        val list = mutableListOf<RegionalStop>()
        provinceHubs.forEach { hub ->
            hub.regions.forEachIndexed { idx, name ->
                val cleanId = "${hub.baseCode}_${idx + 1}"
                val shortCode = buildShortCode(name, hub.baseCode)
                // Tiny deterministic jitter around the provincial hub for visual variety
                val jitterX = ((idx % 5) - 2) * 0.0045f
                val jitterY = (((idx / 5) % 4) - 1.5f) * 0.0045f
                list.add(
                    RegionalStop(
                        id = cleanId,
                        displayName = name,
                        province = hub.province,
                        island = hub.island,
                        code = shortCode,
                        normX = (hub.baseX + jitterX).coerceIn(0.05f, 0.97f),
                        normY = (hub.baseY + jitterY).coerceIn(0.10f, 0.88f),
                        minRep = hub.minRep,
                    ),
                )
            }
        }
        list
    }

    val stopById: Map<String, RegionalStop> by lazy { allStops.associateBy { it.id } }

    val provinceCount: Int get() = provinceHubs.size
    val totalKotaKabupaten: Int get() = allStops.size

    val majorHubNames: List<String> by lazy {
        listOf(
            "Kota Surabaya", "Kota Jakarta Pusat", "Kota Bandung", "Kota Semarang", "Kota Yogyakarta",
            "Kota Medan", "Kota Banda Aceh", "Kota Palembang", "Kota Bandar Lampung", "Kota Padang",
            "Kota Pekanbaru", "Kota Denpasar", "Kota Mataram", "Kota Kupang", "Kota Pontianak",
            "Kota Banjarmasin", "Kota Balikpapan", "Kota Samarinda", "Kota Makassar", "Kota Palu",
            "Kota Manado", "Kota Kendari", "Kota Ternate", "Kota Ambon", "Kota Sorong", "Kota Jayapura", "Kab. Merauke",
        )
    }

    fun resolveNode(idOrCode: String): CityNode {
        // 1. Check exact major city hub
        NusantaraCatalog.cityById[idOrCode]?.let { return it }
        // 2. Check full Kota/Kabupaten stop map
        stopById[idOrCode]?.let { s ->
            return CityNode(
                id = s.id,
                name = s.displayName,
                code = s.code,
                island = s.island,
                normX = s.normX,
                normY = s.normY,
                minRep = s.minRep,
            )
        }
        // 3. Fallback safe node
        return CityNode(id = idOrCode, name = idOrCode, code = idOrCode.take(3).uppercase(), island = "Nusantara", normX = 0.5f, normY = 0.7f)
    }

    private fun buildShortCode(fullName: String, fallback: String): String {
        val stripped = fullName
            .removePrefix("Kota ")
            .removePrefix("Kab. ")
            .replace("Kepulauan ", "")
            .replace("(", "")
            .replace(")", "")
            .trim()
        val words = stripped.split(" ").filter { it.isNotBlank() }
        return when {
            words.size >= 2 -> (words[0].take(2) + words[1].take(1)).uppercase()
            stripped.length >= 3 -> stripped.take(3).uppercase()
            else -> fallback
        }
    }
}
