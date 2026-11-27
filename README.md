# Claude Client (Forge 1.8.9)

Kisisel, resmi olmayan bir client. Anthropic ile baglantisi yoktur.

## GitHub Actions ile derleme
1. GitHub'da yeni bir depo ac.
2. Zip icindeki `ClaudeClient` klasorunun **icindekileri** deponun kokune yukle.
   `.github` klasoru gizlidir; mutlaka yuklendiginden emin ol (`.github/workflows/build.yml`).
   Komut satiri:
       git init && git add . && git commit -m "Claude Client"
       git branch -M main
       git remote add origin https://github.com/KULLANICI/DEPO.git
       git push -u origin main
3. Actions sekmesi > Build Claude Client > bitince `ClaudeClient-jar` artifact'ini indir.
4. Hata olursa basarisiz adimin logunu kopyalayip gonder.

## Kurulum
Forge 1.8.9 (11.15.1.2318) kur, indirdigin zip'i ac, `ClaudeClient-1.0.0.jar` dosyasini `.minecraft/mods` icine koy.

## Kullanim
- Sag Shift: menu. Sol tik ac/kapat, sag tik ayarlar. Liste ve ayarlar fare tekerlegiyle kayar.
- "HUD duzenle": ogeleri surukle, ESC ile kaydet.
- Her module menuden tus atanabilir.
- Zoom: modul acikken C (ayardan V veya Z) basili tutulur. OptiFine zoom tusuyla cakisabilir.
- Waypoint: `/cwp add ev`, `/cwp remove ev`, `/cwp list` (Waypoints modulu acik olmali).
- Ayarlar: `.minecraft/config/claudeclient.json`

## Skin ve cape
- Yalnizca senin ekraninda gorunur; diger oyuncular gercek skin ve cape'ini gorur.
- Skin: 64x64 veya 64x32 PNG -> `.minecraft/claudeclient/skins/`
- Cape: 64x32 (veya 128x64, 256x128...) PNG -> `.minecraft/claudeclient/capes/` (`claude.png` hazir gelir)
- Gorsel menusunde modulu ac, ayarlardan dosyayi sec. Yeni dosya ekleyince modulu kapat-ac.
- Cape icin oyunun skin ayarlarinda Cape acik olmali. F5 ile bak. OptiFine cape'i cakisabilir.

## Scoreboard Editor
HUD menusunde: gizleme, sayilar, baslik, boyut, arka plan koyulugu.
Tasimak icin "Saga sabitle"yi kapat, sonra "HUD duzenle" ile surukle.

## Sunucu kurallari
Hile modulu yok. Yine de her sunucunun izin verdigi mod listesi farklidir
(ornegin Fullbright, Waypoints, Reach Display). Oynadigin sunucunun kurallarini kontrol et.
