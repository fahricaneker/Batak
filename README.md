# Batak • Dört Masa

Tek cihazda botlarla Türkçe kart oyunu. Eşli İhaleli, İhaleli, Koz Maça ve Gömmeli oynanabilir. Kural varyantları oyun menüsünde açıklanır.

## Android

0.8 sürümünde dikey masa, renkli kart atışları, dağıtım bazında skor tablosu ve masa ayarları bulunur. Maça başlamadan önce 4, 8 veya 12 dağıtım seçebilirsiniz.

El geçmişi, mevcut dağıtımda tamamlanmış elleri atış sırasıyla gösterir. Yeni dağıtımda geçmiş sıfırlanır. Hedef göstergesi eşli oyunda takımın toplamını kullanır. İstatistikler menüsü her masa için biten maçları, liderlikleri ve en yüksek maç puanını cihazda saklar. Eşit birincilikler liderlik sayılır. Kurallar, açık el ve skor gibi pencereler açıkken oyun duraklar.

Eşli İhaleli’de koz seçilince ihaleyi kazananın ortağının kalan kartları herkes için açılır. Açık el kendi koltuğunda kalır. İhaleyi siz kazandıysanız ortağınızın sırası geldiğinde üstte aydınlanan kartlardan birini seçin. Rakiplerden biri kazandığında ortağının kartları kendi tarafında açılır. Açık elin üzerine veya kart seçimi sırasında Can’ın adına dokunarak eli inceleyebilirsiniz. İhaleyi ortağınız aldıysa sizin kartlarınızı o oynar. Ayarlarda oyun seslerini ve görsel efektleri ayrı ayrı kapatabilirsiniz.

Varsayılan sıra soldaki oyuncu, sen, sağdaki oyuncu ve karşıdaki oyuncu şeklindedir. Yön ve dağıtım sayısı yeni maçta uygulanır. Bot zorluğu maç içinde de değiştirilebilir. Zor ve Çok zor seviyelerinde botlar kendi ellerini, açık kartları ve önceki hamlelerden çıkardıkları bilgileri kullanarak olası dağılımları değerlendirir. Gömmeli’de sadece ihaleyi alan bot kendi gömdüğü kartları bilir.

Ana uygulama Java ile yazıldı. Android 7 ve üstünde çalışmak üzere yapılandırıldı. Paket adı `com.fahricaneker.batak`. Oyun yerel çalışır ve ağ izni istemez. Ekran döndürülürse maçın durumu korunur. Uygulamayı kapatmak maçı sonlandırabilir.

Android Studio ile `android` klasörünü açın. JDK 17, Android SDK 36 ve Gradle 8.11.1 ile proje kökünde derleme komutu aşağıdadır.

    gradle -p android :app:assembleDebug

GitHub Actions içindeki **Android APK** iş akışı Java testlerini çalıştırır ve başarılı derlemeyi Batak-Android adıyla saklar. İmzasız AAB çıktısı Batak-Unsigned-Bundle olarak saklanır. Mağaza yüklemesinden önce geliştiricinin yükleme anahtarı ile imzalanmalıdır. Deneme APK’ları farklı imzalarla oluşturulabilir. Google Play sürümü için ayrı ve kalıcı bir yayın anahtarı gerekir.

## İlk web prototipi

public/index.html dosyasını tarayıcıda açın. Node.js 22 veya 24 ile test ve Firebase Hosting emülatörü için aşağıdaki komutları proje klasöründe çalıştırın.

    npm ci
    npm test
    npm start

Yerel adres http://127.0.0.1:5000

## GitHub ve Firebase Hosting


GitHub Actions her gönderimde oyun motorunu test eder. Yayın için Firebase hesabında bu oyuna özel boş proje oluşturun. Aşağıdaki son komutta PROJE_KIMLIGI yerine gerçek kimliği yazın. Komut seçilen projenin varsayılan Hosting sitesini günceller.

    npx firebase login
    npx firebase projects:list
    npm run deploy -- --project PROJE_KIMLIGI

Firebase Hosting yalnızca statik dosyaları sunar. Çevrim içi odalar, hesap yönetimi, reklam ve ödeme entegrasyonu bu sürümde yoktur.
