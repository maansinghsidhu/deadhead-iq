# DeadheadIQ — Tır Mil Başına Kazanç (RPM) & IFTA Sevkıyat Terminali

**Yükü almadan önce gerçek boş mil (deadhead) RPM\'inizi bilin.**

DeadheadIQ (`com.northfield.deadheadiq`), bağımsız tır sahipleri (owner-operator), hotshot sürücüleri ve araç taşıyıcıları için çevrimdışı çalışan bir yük kârlılık hesaplayıcısı, broker karşı teklif çözücüsü ve üç aylık IFTA yakıt vergisi defteridir.

## Öne Çıkanlar

- **Gerçek Her Şey Dahil RPM & Boş Mil Motoru:** Kayıt duvarı olmadan çevrimdışı net kârı, başa baş CPM'i, etkili her şey dahil RPM'i, yakıt tüketimini, günlük sabit giderleri, faktoring ücretlerini ve lumper/geçiş ücretlerini hesaplar.
- **İnteraktif Kâr Takometresi (`Canvas`):** Başa baş CPM ile teklif edilen her şey dahil RPM'i karşılaştıran, sürüklenebilir broker karşı teklif iğnesine sahip canlı Bölünmüş Yaylı Kâr Takometresi.
- **Üç Aylık Eyalet Bazında IFTA Defteri:** Yerleşik IFTA vergi oranı matematiği ve formül güvenli CSV dışa aktarımı ile eyalet milini ve dizel yakıt duraklarını takip eder.
- **Ana Ekran Widget\'ı:** Kayan 7 günlük All-In RPM'i, başa baş CPM tabanını ve `+ Yakıt Gir` için tek dokunuşla kısayolu görüntüler.
- **Pro Sürüm (Google Play Billing v8):** Gemini 2.5 Flash rate-con ve dizel fişi çok modlu tarayıcısı, muhasebeci onaylı IFTA & P&L PDF + CSV paketi, sınırsız çok yıllı hat kârlılığı analitiği, özel tır-CPM ön ayarları ve isteğe bağlı Google Sign-In + Firestore bulut senkronizasyonu.

## Derleme & Doğrulama

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Gizlilik ve Lisans

- **Hassas çalışma zamanı izni yok** — yalnızca Android Fotoğraf ve Belge Seçicisi'ni kullanır.
- **Gizlilik Politikası:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **Lisans:** Apache-2.0 (`LICENSE`)
