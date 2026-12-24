# WA Status HD Uploader v3

## Fitur
- Halaman utama native Android.
- Tombol petunjuk login QR.
- Tombol petunjuk login nomor telepon / Pairing Code resmi.
- Pemilih media Android untuk foto dan video.
- Pratinjau foto terpilih.
- Media yang dipilih dapat diberikan ke dialog upload WhatsApp Web ketika halaman meminta file.
- WebView dan fallback Chrome.

## Batasan penting
- Dua tombol login tidak memanggil dua API login terpisah. Keduanya membuka WhatsApp Web resmi dengan petunjuk berbeda. WhatsApp sendiri menentukan apakah pilihan "Link with phone number instead" tersedia.
- Pairing code dibuat oleh WhatsApp, bukan aplikasi. Jangan masukkan OTP atau pairing code ke aplikasi pihak ketiga.
- WhatsApp Web mungkin menolak WebView tertanam atau tidak berfungsi optimal di ponsel. Gunakan tombol Chrome jika halaman gagal dimuat atau metode nomor tidak muncul.
- Pemilih media bawaan tidak mengunggah otomatis. Setelah media dipilih, buka WhatsApp Web, masuk ke chat diri sendiri, lalu tekan lampiran. Ketika situs meminta file, aplikasi meneruskan URI media yang sudah dipilih.
- Bagikan ke Status dilakukan manual dari antarmuka WhatsApp. Tidak ada API privat atau otomasi klik.
- Aplikasi tidak mengubah file sumber, tetapi WhatsApp tetap dapat mengompresi media saat mengirim dan mempublikasikan status.

## Build GitHub dari HP
1. Ekstrak ZIP.
2. Buat repository baru di GitHub.
3. Upload semua isi folder proyek ke root repository.
4. Buka Actions dan aktifkan workflow jika diminta.
5. Jalankan `Build Android APK` → `Run workflow`.
6. Setelah selesai, unduh artifact `WA-Status-HD-Uploader-v3`.
7. Ekstrak ZIP artifact dan instal `app-debug.apk`.

## Build AndroidIDE
- Gunakan JDK 17 dan Android Gradle Plugin 8.7.3.
- Jalankan task `:app:assembleDebug`.
- Hasil APK: `app/build/outputs/apk/debug/app-debug.apk`.
