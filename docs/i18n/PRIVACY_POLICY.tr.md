# Gizlilik Politikası — DeadheadIQ

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`Maani Singh`)  
**Kayıtlı İş Adresi:** 89 Queens Head Road, Birmingham, UK  
**İletişim E-postası:** maanindersinghsidhu@gmail.com  
**Web Politika URL\'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. Çevrimdışı Öncelikli ve Zorunlu Hesap Yok
DeadheadIQ (`com.northfield.deadheadiq`), zorunlu kayıt duvarı olmaksızın tamamen çevrimdışı çalışır. Yük hesaplamaları, tır maliyet profilleri, kaydedilen teklifler ve üç aylık IFTA yakıt vergisi defterleri, cihazınızda yerel olarak Room/DataStore içinde saklanır.

## 2. İzinler ve Medya İşleme
- **Hassas Çalışma Zamanı İzni Yok:** DeadheadIQ konum, kamera, kişiler, mikrofon veya geniş depolama izinleri istemez.
- **Belge ve Fotoğraf Seçici:** Bir rate-con PDF'i veya yakıt fişi fotoğrafı taramayı seçtiğinizde, Android sistem seçicisi yalnızca seçtiğiniz dosyaya geçici okuma izni verir.

## 3. İsteğe Bağlı Google ile Oturum Açma, Bulut Senkronizasyonu ve Gemini AI Özellikleri (Pro)
- **İsteğe Bağlı Google Girişi ve Firestore Eşitleme:** Ayarlar'da açıkça Google ile oturum açtığınız takdirde DeadheadIQ, yük tekliflerinizi ve IFTA duraklarınızı cihazlarınız arasında senkronize etmek için Firebase Authentication (`deadhead-iq-6blxc`) ve Cloud Firestore (`deadhead-iq`) kullanır. İstediğiniz zaman oturumu kapatıp uygulamayı çevrimdışı kullanmaya devam edebilirsiniz.
- **AI Rate-Con ve Fiş Çıkarma:** Yalnızca **PDF Tara** veya **Fotoğraf Tara** (Pro) öğesine dokunduğunuzda, seçilen belge mil, hat ücreti, galon, eyalet kodu ve yakıt fiyatını çıkarmak için Firebase AI Logic (`gemini-2.5-flash`) aracılığıyla işlenir.

## 4. Satın Alımlar ve Faturalandırma
Uygulama içi abonelikler ve ömür boyu yükseltmeler (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) yalnızca Google Play Billing aracılığıyla işlenir. DeadheadIQ ödeme kartı numaralarını toplamaz veya saklamaz.

## 5. Dışa Aktarımlar ve Kontrolünüz
IFTA CSV dosya raporları, muhasebeci PDF raporları ve JSON yedeklemeleri yalnızca Dışa Aktar'a dokunduğunuzda oluşturulur ve yalnızca seçtiğiniz Android hedefi üzerinden paylaşılır. Uygulamadaki herhangi bir yük teklifini veya yakıt durağını silebilir ya da uygulamayı kaldırarak tüm yerel verileri temizleyebilirsiniz.

## 6. İletişim
Gizlilik soruları veya veri silme talepleri için **maanindersinghsidhu@gmail.com** adresine başvurun.
