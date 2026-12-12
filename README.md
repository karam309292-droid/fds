# AI Buddy Bridge (Forge 1.20.1)

Yapay zeka arkadaşının **gerçek bir Minecraft istemcisini** kullanmasını sağlayan istemci tarafı mod.
Böylece modların eklediği bloklar, eşyalar ve canavarlar (korku modları dahil) sorunsuz görünür.

- Minecraft **1.20.1**, Forge **47.x** (Java 17)
- Sadece istemcide çalışır; sunucuya kurman gerekmez
- Uygulamaya `127.0.0.1:25570` üzerinden bağlanır (satır tabanlı JSON)
- İsteğe bağlı: **Baritone** (1.20.1 Forge) kuruluysa yol bulma ve madencilik için otomatik kullanılır

## .jar dosyasını elde etmek

### Yol A — GitHub ile (bilgisayara bir şey kurmadan)
1. github.com'da ücretsiz hesap aç, yeni bir **boş depo (repository)** oluştur.
2. Bu klasörün **içindekileri** (`build.gradle`, `src`, `.github` vb.) depoya yükle ("Add file → Upload files").
   `.github` klasörü gizli olabilir; sürükle-bırakta görünmüyorsa "Show hidden files" aç.
3. Depoda **Actions** sekmesine gir → "build" çalışması yeşil olunca tıkla → altta **Artifacts** içinden
   `aibuddy-bridge-mod` dosyasını indir, zip'ten `.jar` çıkar.

### Yol B — Bilgisayarda
JDK 17 + Gradle 8.5 kur, bu klasörde `gradle build` çalıştır. Jar: `build/libs/aibuddy-bridge-0.1.0.jar`.

## Kurulum
Buddy için **ikinci bir Minecraft penceresi** gerekir (aşağıya bak). O örneğin `mods` klasörüne şunları koy:
1. Senin korku modun/modpack'in (ana oyunla aynı modlar ve sürümler)
2. `aibuddy-bridge-0.1.0.jar`
3. (Önerilir) Baritone — 1.20.1 Forge sürümü

## İkinci pencere (Buddy'nin oyunu)
Buddy kendi Minecraft istemcisini kullanır, yani aynı anda iki oyun açık olur:
1. **Prism Launcher**'ı kur (prismlauncher.org). Microsoft hesabını ekle, ardından "Add offline account" ile
   `Buddy` adında çevrimdışı bir hesap ekle.
2. Modpack'inin 1.20.1 Forge kopyasından yeni bir örnek (instance) oluştur; içine yukarıdaki 3 dosyayı koy.
   Bu örneğe 3-4 GB RAM ver, grafik ayarlarını düşür (görüş mesafesi 4-6) ki bilgisayar yorulmasın.
3. Ana oyunda dünyanı aç → `Esc` → **Open to LAN**; çıkan port numarasını not et.
4. Yapay zeka uygulamasında **Beden: Oyun içi mod** seç ve **▶ Play together**'a bas ("Oyun modu bekleniyor" yazar).
5. Buddy örneğini `Buddy` hesabıyla başlat → **Multiplayer → Direct Connection** → `localhost:PORT`.
   Mod bağlanır, uygulamada "Oyun modu bağlandı" yazar ve Buddy selam verir.

Sorun giderme: Buddy penceresi arka planda kalsa da çalışır (mod duraklamayı kapatır). Mod bağlanmıyorsa
uygulamanın açık olduğundan ve 25570 portunun başka program tarafından kullanılmadığından emin ol.

Bu derleme burada test edilemedi; ilk derlemede hata çıkarsa Actions günlüğünü bana gönder.
