# Batak • Dört Masa

Tek cihazda botlarla Türkçe kart oyunu. Eşli İhaleli, İhaleli, Koz Maça ve Gömmeli oynanabilir. Maç dört dağıtımdır. Kural varyantları oyun menüsünde açıklanır. Sayfa yenilenince maç sıfırlanır.

## Yerel kullanım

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
