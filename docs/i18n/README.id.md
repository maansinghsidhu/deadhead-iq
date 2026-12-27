# DeadheadIQ — Terminal Tarif Per Mil (RPM) &amp; Pengiriman IFTA (Indonesian)

**Ketahui RPM deadhead (kosong) yang sebenarnya sebelum Anda memesan muatan.**

DeadheadIQ (`com.northfield.deadheadiq`) adalah kalkulator laba muatan offline-first, pemecah penawaran balik broker, dan buku besar pajak bahan bakar IFTA kuartalan yang dirancang untuk pengemudi independen (owner-operator), pengemudi hotshot, dan pengangkut mobil.

## Sorotan

- **Engine RPM All-In &amp; Deadhead Sebenarnya:** Menghitung laba bersih, CPM titik impas, RPM all-in efektif, pembakaran bahan bakar, overhead harian tetap, biaya anjak piutang, dan bongkar muat/tol secara offline dengan nol hambatan pendaftaran.
- **Tachometer Laba Interaktif (`Canvas`):** Tachometer Laba Busur Terpisah Langsung yang membandingkan CPM Titik Impas vs. RPM All-In yang Ditawarkan dengan jarum penawar balik broker yang dapat digeser.
- **Buku Besar Garis Negara Bagian IFTA Kuartalan:** Melacak mil negara bagian dan perhentian bahan bakar diesel dengan matematika selisih tarif pajak IFTA bawaan dan ekspor CSV yang aman format.
- **Widget Sekilas Layar Utama:** Menampilkan RPM All-In 7 hari bergulir, batas bawah CPM Titik Impas, dan pintasan `+ Catat BBM` satu ketukan.
- **Tingkat Pro (Google Play Billing v8):** Parser multimodal konfirmasi tarif &amp; resi diesel Gemini 2.5 Flash, bundel PDF + CSV IFTA &amp; Laba Rugi siap akuntan, analitik profitabilitas jalur multi-tahun tak terbatas, preset CPM truk kustom, dan sinkronisasi awan Google Sign-In + Firestore opsional.

## Membangun &amp; Memverifikasi (Cloud CI / Lokal)

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privasi &amp; Lisensi

- **Nol izin runtime sensitif** — hanya menggunakan Pemilih Foto/Dokumen Android.
- **Kebijakan Privasi:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **Lisensi:** Apache-2.0 (`LICENSE`)
