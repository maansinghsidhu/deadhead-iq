# Kebijakan Privasi — DeadheadIQ (Indonesian)

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (`Maani Singh`)  
**Alamat Bisnis Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**URL Kebijakan Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. Utamakan Offline &amp; Tanpa Akun Wajib
DeadheadIQ (`com.northfield.deadheadiq`) berfungsi sepenuhnya secara offline tanpa dinding pendaftaran wajib. Kalkulasi muatan, profil biaya truk, kuotasi tersimpan, dan buku besar pajak bahan bakar IFTA kuartalan disimpan secara lokal di penyimpanan Room / DataStore perangkat Anda.

## 2. Izin &amp; Penanganan Media
- **Nol Izin Runtime Sensitif:** DeadheadIQ tidak meminta izin lokasi, kamera, kontak, mikrofon, atau penyimpanan yang luas.
- **Pemilih Dokumen &amp; Foto:** Saat Anda memilih untuk memindai PDF konfirmasi tarif atau foto resi bahan bakar, pemilih sistem Android hanya memberikan akses baca sementara ke file yang Anda pilih.

## 3. Google Sign-In Opsional, Sinkronisasi Awan &amp; Fitur AI Gemini (Pro)
- **Google Sign-In Opsional &amp; Sinkronisasi Firestore:** Hanya jika Anda secara eksplisit masuk dengan Google di Pengaturan, DeadheadIQ akan menggunakan Firebase Authentication (`deadheadiq-6blxc` / `deadhead-iq-6blxc`) dan Cloud Firestore (`deadhead-iq`) untuk menyinkronkan kuotasi muatan dan perhentian bahan bakar IFTA di perangkat Anda. Anda dapat keluar kapan saja dan terus menggunakan aplikasi secara offline.
- **Ekstraksi AI Tarif-Kon &amp; Resi:** Hanya ketika Anda mengetuk **Pindai PDF** atau **Pindai Foto** (Pro), dokumen yang dipilih diproses melalui Firebase AI Logic (`gemini-2.5-flash`) untuk mengekstrak mil, bayaran jalur utama (linehaul), galon, kode negara bagian, dan harga bahan bakar.

## 4. Pembelian &amp; Penagihan
Langganan dalam aplikasi dan peningkatan seumur hidup (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) diproses secara eksklusif oleh Google Play Billing. DeadheadIQ tidak mengumpulkan atau menyimpan nomor kartu pembayaran.

## 5. Ekspor &amp; Kontrol Anda
File CSV IFTA, laporan PDF akuntan, dan cadangan JSON dibuat hanya saat Anda mengetuk Ekspor dan dibagikan semata-mata melalui target Android yang Anda pilih. Anda dapat menghapus kuotasi muatan atau perhentian bahan bakar yang disimpan di aplikasi, atau menghapus semua data lokal dengan menghapus instalasi aplikasi.

## 6. Kontak
Untuk pertanyaan privasi atau permintaan penghapusan data, hubungi **maanindersinghsidhu@gmail.com**.
