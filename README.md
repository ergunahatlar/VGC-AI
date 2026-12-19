# VGC AI — Android başlangıç projesi

Türkçe ve ücretsiz Android kripto takip/analiz uygulamasının ilk kaynak kodu.

## Açma
1. Android Studio'yu açın.
2. `VGC_AI_Android` klasörünü Open ile seçin.
3. Gradle senkronizasyonunun tamamlanmasını bekleyin.
4. Android cihaz veya emülatörde çalıştırın.

## Bu ilk sürümde
- Binance USDⓈ-M Futures herkese açık 24 saatlik ticker verisini okur.
- BTC, ETH, BNB, SOL, XRP, DOGE, ADA ve LINK fiyatlarını gösterir.
- Basit hedef fiyat alarmı ekranı bulunur (şimdilik uygulama açıkken manuel yenileme ile kontrol).
- Analiz ekranı iskeleti ve coin seçimi bulunur.

## Henüz tamamlanmayanlar
- Gerçek RSI, MACD, destek/direnç için mum verisi hesaplamaları.
- Arka planda çalışan alarm ve Android bildirimleri.
- AI model bağlantısı. Güvenli kullanım için API anahtarı uygulamanın içine gömülmemeli; sunucu tarafında tutulmalıdır.
- Play Store yayın imzalama, gizlilik politikası ve mağaza görselleri.

## Veri ve güvenlik
Uygulama yalnızca Binance'in herkese açık Futures piyasa uç noktasını kullanır. Binance hesabı, API anahtarı veya işlem yetkisi istemez. İşlem açma/kapama özelliği yoktur.

## Güncelleme: manuel 15 coin seçimi
- Coinler sekmesine en fazla 15 coin seçme arayüzü eklendi.
- Bu seçim henüz kalıcı depolamaya ve sinyal motoruna bağlanmış değildir.
- Stop-loss tercihi: pozisyon marjininde %80 zarar hedefi. 20x kaldıraçta basit yaklaşık fiyat hareketi %4'tür; gerçek tetik seviyesi komisyon, fonlama, bakım marjı ve mark-price kurallarına göre hesaplanmalı ve likidasyon öncesinde ayrıca doğrulanmalıdır.

## Güncelleme: Binance Futures'tan isteğe bağlı manuel seçim
- Coin listesi artık sabit 20 sembolden gelmez; Binance USDⓈ-M Futures `exchangeInfo` uç noktasından TRADING durumundaki USDT marjinli PERPETUAL sözleşmeler alınır.
- Kullanıcı arama alanından coin bulup en fazla 15 tanesini seçebilir.
- Hiç seçim yapılmazsa varsayılan takip listesi kullanılır.
- Bu aşamada seçim uygulama belleğinde tutulur; kalıcı kayıt ve sinyal tarama motoru henüz eklenmemiştir.
