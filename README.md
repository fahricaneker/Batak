# Batak • Dört Masa

Botlarla, internetten veya yerel ağda oynanan Türkçe kart oyunu. Eşli İhaleli, İhaleli, Koz Maça ve Gömmeli oynanabilir. Kural varyantları oyun menüsünde açıklanır.

## Android

0.13 sürümünde dikey masa, renkli kart atışları, dağıtım bazında skor tablosu ve masa ayarları bulunur. Maça başlamadan önce 4, 8 veya 12 dağıtım seçebilirsiniz.

El geçmişi, mevcut dağıtımda tamamlanmış elleri atış sırasıyla gösterir. Yeni dağıtımda geçmiş sıfırlanır. Hedef göstergesi eşli oyunda takımın toplamını kullanır. İstatistikler menüsü her masa için biten maçları, liderlikleri ve en yüksek maç puanını cihazda saklar. Eşit birincilikler liderlik sayılır. Kurallar, açık el ve skor gibi pencereler açıkken oyun duraklar.

Eşli İhaleli’de koz seçilince ihaleyi kazananın ortağının kalan kartları herkes için açılır. Açık el kendi koltuğunda kalır. İhaleyi siz kazandıysanız ortağınızın sırası geldiğinde üstte aydınlanan kartlardan birini seçin. Rakiplerden biri kazandığında ortağının kartları kendi tarafında açılır. Açık elin üzerine veya kart seçimi sırasında Can’ın adına dokunarak eli inceleyebilirsiniz. İhaleyi ortağınız aldıysa sizin kartlarınızı o oynar. Ayarlarda oyun seslerini ve görsel efektleri ayrı ayrı kapatabilirsiniz.

Varsayılan sıra soldaki oyuncu, sen, sağdaki oyuncu ve karşıdaki oyuncu şeklindedir. Yön ve dağıtım sayısı yeni maçta uygulanır. Bot zorluğu maç içinde de değiştirilebilir. Zor ve Çok zor seviyelerinde botlar kendi ellerini, açık kartları ve önceki hamlelerden çıkardıkları bilgileri kullanarak olası dağılımları değerlendirir. Gömmeli’de sadece ihaleyi alan bot kendi gömdüğü kartları bilir.

Ana uygulama Java ile yazıldı. Android 7 ve üstünde çalışmak üzere yapılandırıldı. Paket adı `com.fahricaneker.batak`. Çevrimdışı oyun için hesap gerekmez. Çok oyunculu masalar ağ izni kullanır. Botlu maçlar için bir yerel kayıt yuvası vardır.

Android Studio ile `android` klasörünü açın. JDK 17, Android SDK 36 ve Gradle 8.11.1 ile proje kökünde derleme komutu aşağıdadır.

    gradle -p android :app:assembleDebug

GitHub Actions içindeki **Android APK** iş akışı Java testlerini çalıştırır ve başarılı derlemeyi Batak-Android adıyla saklar. İmzasız AAB çıktısı Batak-Unsigned-Bundle olarak saklanır. Mağaza yüklemesinden önce geliştiricinin yükleme anahtarı ile imzalanmalıdır. Deneme APK’ları farklı imzalarla oluşturulabilir. Google Play sürümü için ayrı ve kalıcı bir yayın anahtarı gerekir.

## Kulüp ve oyun türleri

Profil adı, fotoğraf, XP, altın, rozetler, günlük görevler, seçilen kozmetikler ve kayıtlar bu cihazda saklanır. Altının nakit karşılığı yoktur. Hızlı maç tek dağıtım sürer. Çok zor turnuvada ikinci ve dördüncü dağıtımı lider bitirenler ilerler. Sekizinci dağıtımın sonunda lider kupayı alır. Eşit liderlik yeterlidir. Rövanş aynı modda yeni bir maç başlatır. Oyun içinde kendi avatarına dokunarak tepki gönder.

## İnternetten oyna

Açılışta misafir ya da Google hesabını seç. Online oyna bölümünde Sahil, Konak veya Saray salonundan birine gir. Facebook seçeneği Meta bağlantısı kurulana kadar kapalıdır. 10 haneli kodun hesabına bağlıdır. Arkadaşlarım menüsünden istek gönder, gelen isteği kabul et veya reddet. Listeyi yenileyerek yeni davetleri görebilirsin.

**Hemen eşleş** hızlı oda arar, bulamazsa bir oda açar. 15 saniye sonra boş koltuklar botlarla dolar. Açık odalar listelenir. Özel odalar listelenmez, 8 haneli kodu bilen giriş yapmış kullanıcılar katılabilir. Oda sahibi arkadaşlarını davet edebilir. İlk katılanı eş veya rakip seçebilir, zorluğu ayarlayıp **Bot ekle ve başlat** ile 1–3 kişi oynayabilirsin. Dört kişi olduğunda tek dağıtımlık Eşli İhaleli maçı otomatik başlar. İnternet için ortak Wi-Fi gerekmez.

Oda sahibi oyunu telefonunda yönetir. Firebase Realtime Database masaları, arkadaşlıkları, davetleri, hamleleri ve oyunculara özel el verilerini taşır. Ayrılan oyuncunun yerine bot geçer. Aynı hesaptan Masaya dön veya oda koduyla geri katılabilirsin. Oda sahibi menüye dönebilir ancak uygulaması açık ve internete bağlı kalmalıdır. Bağlantısı kesilirse diğer oyuncular en fazla 90 saniye bekler. Özel masanın kodunu yalnızca katılmasını istediğin kişilerle paylaş. Bu yapı bağımsız bir hakem sunucusu sağlamaz ve dereceli sıralamaya puan yazmaz.

## Yerel ağda arkadaşlarla

Aynı güvenilir Wi-Fi ağına bağlı dört telefondan birinde **Arkadaşlarla → Wi-Fi masası kur** seç. Diğerlerinde katıl seçeneğine ekrandaki adresi ve kodu birlikte yaz. Örneğin `192.168.1.5 #123456`. Masa tek dağıtım Eşli İhaleli oynatır. Bağlantı koparsa masa kapanır. Yerel ağ trafiği şifresizdir, masa sahibi oyunu yönetir. Yönlendiricide cihaz izolasyonu açıksa bağlantı kurulamayabilir. İnternete port açma. Profil fotoğrafı cihazdan çıkmaz. Masa adı, sohbet ve el bilgisi oyuncular arasında paylaşılır. Açık el dışında rakip kartları istemciye yollanmaz.

## İnternet ve Google hizmetleri

Standart çevrimdışı derlemede Google servisleri kapalıdır. 0.13 bağlı APK, internet masaları için Firebase kullanır. Play ürünleri ve sıralama için ayrıca Relay gerekir. Bağlı sürümü oluşturmak için şu adımları izle.

1. Firebase Android uygulamasında paket ve imza parmak izlerini kaydet. Google ile girişi aç ve güncel `google-services.json` dosyasını `android/app/` dizinine koy. Gizli anahtarları depoya ekleme.
2. Firebase Realtime Database için europe-west1 bölgesindeki varsayılan veritabanını kullan ve database.rules.json dosyasını uygula. İsteğe bağlı sıralama ve ödeme sunucusu için JDK 17 ile `gradle -p server installDist` çalıştır. Firebase Admin için Application Default Credentials, Firestore, Play Android Publisher erişimi ve alan adına ait TLS anahtar deposunu yalnızca sunucu ortamında yapılandır. JVM varsayılan TLS sunucu soketi 24891 numaralı TCP portunu kullanır. İstemciye yönetici anahtarı verme. Firestore trWins koleksiyonuna doğrudan istemci erişimini kapat. Sıralamaya sadece rastgele eşleşme galibiyetleri yazılır. Ülke konum doğrulaması yapılmaz. Davetli masalar puan kazandırmaz.
3. Play Console’da batak_premium aboneliğini ve batak_saray tek seferlik ürününü tanımla. Sunucu satın alma durumunu Google Play ile doğrular. AdMob uygulaması ve ödüllü reklam birimi ile izin mesajlarını yapılandır.
4. `gradle -p android -Pconnected -PrelayHost=ALAN_ADI -PadsApp=UYGULAMA_KIMLIGI -PrewardUnit=REKLAM_BIRIMI :app:bundleRelease` ile derle. Canlı yayından önce kapalı testte hesap, abonelik yenileme ve iptal, reklam izni, ürün iadesi, bağlantı kesintileri ve gizlilik akışlarını kontrol et. Üretime geçmeden sohbet için engelleme, bildirim ve moderasyon, sunucu hız sınırları ve hesap silme süreçleri gerekir.
5. GitHub Actions standart çıktıları üretir. Bağlı istemci ve sunucu için ayrıca derleme kontrolü yapar. Canlı altyapı dağıtımı yapmaz.

## İnternet testleri

Oyun motoru testlerinin sınıflarıyla birlikte checks/CloudGameTest.java dosyasını derle ve java -ea ile com.fahricaneker.batak.CloudGameTest çalıştır. Yerel 9104 portunda demo-batak veritabanı emülatörünü başlat. @firebase/rules-unit-testing ile firebase npm paketleri yüklüyken proje kökünde node checks/rooms.cjs komutu erişim kurallarını test eder.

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
