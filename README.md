# MDPL Pluse+ (Android)

Aplikasi pemantau cuaca gunung, kualitas udara, peringatan dini BMKG, dan peta jalur pendakian GeoJSON untuk Indonesia — dibangun ulang secara native menggunakan **Kotlin** dan **Jetpack Compose** dengan estetika **Liquid Glass** gelap.

## Fitur Utama
- **Beranda**: Banner atmosfer, ticker peringatan dini BMKG aktif, ringkasan ekstrem (terdingin, terangin, kondusif), karusel gunung pilihan & favorit.
- **Jelajah**: Pencarian dan filter wilayah/keamanan untuk **30 Gunung Utama** serta tab **Direktori Nusantara** berisi **23.856 puncak Indonesia** (streaming parser offline).
- **Detail Gunung**: Selector cuaca **per pos pendakian** (Basecamp hingga Puncak dari Open-Meteo), grafik tren suhu & peluang hujan 24 jam, prakiraan resmi **BMKG 3-jaman** (25 gunung), indeks kualitas udara (`US AQI`, `PM2.5`, `PM10`), dan rekomendasi perlengkapan.
- **Peta Jalur GeoJSON Interaktif**: Render jalur pendakian dan titik penting (puncak, camp/pos, air, shelter) dengan gestur pan/zoom serta mode **Peta Nusantara** (30 gunung).
- **Peringatan & Udara**: Daftar peringatan dini BMKG aktif, peringkat hembusan angin tertinggi, dan peringkat kualitas udara puncak.

## Data
Seluruh data cuaca, BMKG, kualitas udara, peringatan dini, GeoJSON jalur, dan indeks puncak Nusantara dibundel di `app/src/main/assets/hasil/` dari dataset asli repositori.
