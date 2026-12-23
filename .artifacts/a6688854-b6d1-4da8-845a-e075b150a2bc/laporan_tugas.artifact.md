# LAPORAN TUGAS PEMROGRAMAN ANDROID
## Aplikasi Prakiraan Cuaca BMKG (Weather BMKG)

---

### A. Identitas
- **Nama Lengkap**: [Nama Lengkap Anda]
- **NIM**: [NIM Anda]
- **Kelas**: [Kelas Anda]
- **Mata Kuliah**: [Mata Kuliah Anda]

---

### B. Penjelasan Program

#### 1. Gambaran Umum Aplikasi
**Weather BMKG** adalah aplikasi Android berbasis Java yang dikembangkan untuk menyajikan informasi prakiraan cuaca secara real-time maupun offline berdasarkan kode wilayah administratif (*adm4*) resmi dari Badan Meteorologi, Klimatologi, dan Geofisika (BMKG). Aplikasi ini memanfaatkan REST API publik BMKG, melakukan *parsing* data JSON bersarang (*nested JSON*), serta menampilkannya secara terstruktur menggunakan `RecyclerView`.

#### 2. Penjelasan Fungsi File Utama
- **[AndroidManifest.xml](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/AndroidManifest.xml)**: Berisi konfigurasi dasar aplikasi, tema, deklarasi aktivitas utama (`MainActivity`), serta perizinan penting seperti `android.permission.INTERNET` agar aplikasi dapat berkomunikasi dengan server eksternal.
- **[WeatherResponse.java](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/WeatherResponse.java)**: Kelas model data POJO (*Plain Old Java Object*) yang memanfaatkan anotasi Gson (`@SerializedName`) untuk memetakan respons JSON bersarang dari BMKG (mencakup data lokasi provinsi/kabupaten/kecamatan/desa serta struktur berlapis data cuaca).
- **[BMKGApiServices.java](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/BMKGApiServices.java)**: *Interface* Retrofit yang mendefinisikan *endpoint* REST API `publik/prakiraan-cuaca` beserta parameter query `adm4` (`kodeWilayah`).
- **[RetrofitClient.java](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/RetrofitClient.java)**: Kelas singleton yang menginisialisasi pustaka Retrofit dengan *Base URL* (`https://api.bmkg.go.id/`), dilengkapi integrasi **OkHttp Cache** (10 MB) dan *Interceptor* kustom untuk mendukung pembukaan data secara *offline* dari *cache* lokal.
- **[WeatherAdapter.java](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/WeatherAdapter.java)**: Kelas `RecyclerView.Adapter` yang bertugas menghubungkan daftar objek `WeatherResponse.Cuaca` dengan tata letak item UI (`item_cuaca.xml`), menampilkan waktu, deskripsi cuaca, suhu, dan kelembapan.
- **[MainActivity.java](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/MainActivity.java)**: Aktivitas utama aplikasi yang menginisialisasi komponen antarmuka, memicu pengambilan data cuaca berdasarkan kode wilayah (*adm4*), mengatur visibilitas `ProgressBar`, serta menangani respons sukses maupun gagal (*Toast* error koneksi).

---

### C. Cara Kerja Program (Workflow)

#### 1. Alur Kerja Aplikasi (*Workflow*)
Berikut adalah diagram alur kerja (*workflow*) aplikasi Weather BMKG mulai dari aplikasi dijalankan hingga data cuaca tampil pada antarmuka:

```mermaid
graph TD
    A[MainActivity.onCreate] -->|Memanggil| B[ambilDataCuaca kode adm4]
    B -->|Tampilkan| C[ProgressBar Visible]
    B -->|Request via Retrofit| D[RetrofitClient & OkHttp Cache]
    D -->|GET /publik/prakiraan-cuaca| E[BMKG REST API Server]
    E -->|JSON Response| F[.enqueue Asynchronous Network Call]
    F -->|Parsing Nested JSON| G[WeatherResponse POJO & Gson]
    G -->|onResponse Success| H[Sembunyikan ProgressBar]
    H -->|Set Lokasi & Flatten Data| I[WeatherAdapter]
    I -->|Bind & Render Data| J[RecyclerView Tampil di Layar]
    F -->|onFailure / Offline| K[Cek OkHttp Cache / Toast Error]
```

**Penjelasan Tahapan Alur Kerja:**
1. Saat aplikasi dijalankan, `[MainActivity](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/MainActivity.java)` memanggil metode `onCreate()` yang menginisialisasi komponen UI (`TextView`, `ProgressBar`, `RecyclerView`).
2. Metode `ambilDataCuaca("35.78.03.1001")` dipanggil, menampilkan indikator `ProgressBar` dan memulai permintaan jaringan melalui `[RetrofitClient](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/RetrofitClient.java)`.
3. Permintaan dikirim ke REST API BMKG menggunakan *endpoint* yang didefinisikan pada `[BMKGApiServices](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/BMKGApiServices.java)`.
4. Server BMKG mengembalikan data berformat JSON bersarang. Gson secara otomatis memetakan respons tersebut ke dalam objek `[WeatherResponse](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/WeatherResponse.java)`.
5. Data lokasi (`lokasi`) ditampilkan pada `tvLokasi`, dan daftar jadwal cuaca diratakan (*flatten*) lalu diserahkan ke `[WeatherAdapter](file:///C:/Users/fasya/AndroidStudioProjects/WeatherBMKG/app/src/main/java/com/example/weatherbmkg/WeatherAdapter.java)` untuk dirender ke dalam `RecyclerView`.

#### 2. Penjelasan Penggunaan `.enqueue()` (Asinkron)
Proses pengambilan data jaringan menggunakan metode `.enqueue()` pada objek Retrofit `Call`. Penggunaan `.enqueue()` menjalankan operasi jaringan secara **asinkron (*asynchronous*) di luar Main Thread (Background Thread)**. Hal ini sangat penting agar aplikasi tidak mengalami *freeze* atau *Application Not Responding* (ANR) saat menunggu respons dari server. Setelah data berhasil diunduh dan diproses, Retrofit secara otomatis mengembalikan eksekusi ke **Main Thread** pada metode `onResponse()` atau `onFailure()` untuk memperbarui antarmuka pengguna secara aman.

---

### D. Skenario & Hasil Pengujian (Test Case)

| No | Skenario Pengujian | Input / Kondisi | Hasil yang Diharapkan | Hasil Aktual | Status |
|----|--------------------|-----------------|------------------------|--------------|--------|
| 1 | Muat data cuaca (Normal) | Koneksi internet aktif, kode adm4 valid (`35.78.03.1001`) | Nama wilayah & daftar cuaca per 3 jam tampil lengkap | Data lokasi & jadwal cuaca tampil dengan sukses di RecyclerView | **Lulus** |
| 2 | Muat data tanpa internet | Mode pesawat aktif / Wi-Fi & data seluler dimatikan | Aplikasi tidak force close, memuat dari cache lokal atau menampilkan pesan error koneksi (Toast) | Aplikasi tetap menampilkan data dari *cache* lokal (jika pernah online) atau menampilkan Toast error koneksi | **Lulus** |
| 3 | Kode wilayah tidak valid | Kode adm4 salah / tidak terdaftar | Aplikasi menangani error HTTP dengan baik dan menampilkan pesan gagal memuat | Menampilkan Toast penanganan gagal memuat (respons error code) | **Lulus** |
| 4 | Caching & Mekanisme Offline | Membuka aplikasi dalam kondisi offline setelah sebelumnya sukses mengambil data | Data cuaca tersimpan di OkHttp Cache dan berhasil dimuat kembali tanpa internet | Data berhasil dimuat kembali secara offline berkat OkHttp Cache | **Lulus** |

---

### E. Lampiran / Tautan
- **Screenshot Antarmuka Aplikasi**: Berhasil diambil langsung dari emulator (menampilkan informasi lokasi *"Kalirungkut, Rungkut, Kota Surabaya"* beserta daftar jadwal prakiraan cuaca lengkap dengan waktu, deskripsi cuaca, suhu, dan kelembapan di dalam `RecyclerView`).
- **Tautan Repositori GitHub / GDrive**: [Masukkan tautan repository GitHub / Google Drive Anda di sini]
