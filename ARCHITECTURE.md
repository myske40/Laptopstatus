# Peta koneksi LaptopStatus

<div align="center">
  <a href="assets/troll_easter_egg.svg"><img src="assets/troll_easter_egg.svg" width="180" alt="Troll Easter Egg SVG"></a>
  <br><strong>Pusat visual repo</strong><br>
  <a href="assets/troll_easter_egg.svg">Buka SVG untuk easter egg interaktif</a>
</div>

Diagram ini memetakan koneksi fitur lintas platform. SVG troll adalah pusat visual/easter egg dokumentasi; SVG bukan dependensi runtime aplikasi.

```mermaid
flowchart TB
  E["Troll Easter Egg SVG<br/>Pusat visual repo"]
  A["Android controller<br/>Kotlin"]
  W["Windows host<br/>WPF · .NET 8"]
  L["Linux host awal<br/>Python"]
  P["Discovery dan pairing<br/>QR / manual"]
  T["API TLS berpasangan<br/>sertifikat dan fingerprint"]
  C["Panggilan suara<br/>WebRTC"]
  M["Status dan telemetry<br/>CPU · RAM · baterai · hardware"]
  R["Proses dan troubleshooting<br/>daftar proses · log"]
  S["Kontrol layar<br/>pratinjau · sesi kontrol"]
  H["Terminal jarak jauh<br/>hak pengguna Windows"]
  D["Daya dan jadwal<br/>matikan · restart · tidur"]
  F["Tab Android<br/>Perangkat · Riwayat · Detail · Jadwal · Akun"]
  X["Berbagi file dan clipboard"]
  N["Tray dan notifikasi Windows"]

  A <-->|penemuan dan pairing| P
  P <-->|LAN dan TLS| T
  T <-->|perintah dan status| W
  A <-->|signaling dan audio| C
  C <--> W
  T --> M
  T --> R
  T --> S
  T --> H
  T --> D
  T <--> X
  W --> N
  A --> F
  A <-->|TLS manual, fitur terbatas| L
  E -.->|identitas visual saja| A
  E -.->|identitas visual saja| W
```

## Tautan sumber

- **Android:** [aplikasi dan UI](LaptopStatus-AndroidApp/), [aktivitas utama](LaptopStatus-AndroidApp/app/src/main/java/com/example/laptopstatus/MainActivity.kt), [layanan panggilan latar depan](LaptopStatus-AndroidApp/app/src/main/java/com/example/laptopstatus/CallForegroundService.kt), [UI WebRTC](LaptopStatus-AndroidApp/app/src/main/assets/call-voice.js).
- **Windows:** [host WPF](LaptopStatus-WindowsApp/), [jendela utama dan API host](LaptopStatus-WindowsApp/MainWindow.xaml.cs), [kontrol layar](LaptopStatus-WindowsApp/ScreenControlWindows.cs), [terminal jarak jauh](LaptopStatus-WindowsApp/RemoteShellSession.cs), [UI WebRTC](LaptopStatus-WindowsApp/Assets/call-voice.js).
- **Linux:** [host Python](LaptopStatus-LinuxApp/laptopstatus_linux.py), [ikon tray dan pairing manual](LaptopStatus-LinuxApp/laptopstatus_tray.py), [batas fitur Linux](LaptopStatus-LinuxApp/README.md).
- **Dokumentasi dan versi:** [README](README.md), [riwayat perubahan](CHANGELOG.md), [rilis terbaru](https://github.com/myske40/Laptopstatus/releases/latest).

## Alur koneksi sebenarnya

- Android menemukan dan memasangkan laptop Windows melalui QR atau pengaturan manual, lalu bertukar status dan perintah melalui API TLS yang memakai sertifikat perangkat tepercaya.
- Panggilan Android–Windows memakai WebRTC; API host membawa signaling, sementara audio berjalan melalui peer connection WebRTC.
- Sesi layar dan terminal memakai layanan Windows terpisah. Terminal berjalan dengan izin akun Windows biasa.
- Host Linux awal menerima koneksi TLS manual dari Android, tetapi belum menyediakan semua fitur Windows seperti pairing QR, kontrol layar, dan panggilan.

SVG easter egg menampilkan tombol troll dan rahasia kedua pada hidung. Tautan tombol pada SVG adalah bagian dari karya yang kamu kirim; buka SVG langsung untuk melihat interaksinya.
