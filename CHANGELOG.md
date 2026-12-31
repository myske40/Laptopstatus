## v1.18.27 — 2026-12-11

Rilis lintas Android dan Windows: Android 1.18.27, aplikasi Windows 2.11.67, dan installer Windows 2.11.67. Host Linux 0.1.0 tidak berubah.

### Panggilan dan tampilan

- Menambahkan panggilan suara dua arah Android ↔ Windows melalui WebRTC, dengan status panggilan, timer, serta kontrol jawab, tolak, dan akhiri.
- Menambahkan layanan foreground Android untuk menjaga sesi audio aktif, notifikasi panggilan aktif, dan perutean audio ke earpiece saat perangkat mendukungnya.
- Menambahkan popup panggilan masuk Windows dengan tombol **Tolak** dan **Angkat**, serta transisi masuk yang ringkas.
- Menambahkan animasi mikro pada layar panggilan, indikator gelombang suara, hitung mundur SICNORP, dan popup tray. UI utama dan fitur tray yang sudah ada tetap dipertahankan.
- Menyamakan aset animasi panggilan Android dan Windows.

### Berkas rilis

- `LaptopStatus-Android-1.18.27.apk`
- `LaptopStatus-Setup-2.11.67.exe`
- Sumber lengkap pada tag `v1.18.27`.
# Changelog

## v1.18.35 — 2026-12-31

Rilis Windows 2.11.78 dan Android 1.18.35. Linux host 0.1.1 tidak dibangun ulang.

### Perubahan

- Memperbaiki judul dan isi notifikasi tray Windows untuk pengingat istirahat serta jadwal daya.
- Menambahkan templat terjemahan untuk pesan jadwal dan penundaan pengingat.
- Memperbarui menu dan tooltip tray saat bahasa diganti.
- Menyesuaikan pembungkusan teks popup dan ukuran tulisan pembuat di sidebar.
- Menyesuaikan splash Android dengan bahasa pilihan dan menjaga huruf Arab tetap tersambung.
- Menggunakan SVG ikon kecerahan dari demo kontrol.
- Menyeragamkan nama pembuat sesuai bahasa.

### Keterbatasan dan alasan

- Pesan sistem dan kesalahan komponen pihak ketiga dapat menggunakan bahasa sistem operasi karena teks dihasilkan di luar antarmuka aplikasi.
- Pesan buatan pengguna tidak diterjemahkan agar isinya tetap sesuai input.
- Pesan dinamis memerlukan templat khusus. Beberapa pesan yang jarang muncul mungkin masih belum memiliki terjemahan.
- Font, arah tulisan Arab, dan skala layar dapat mengubah lebar teks. Dialog panjang masih perlu diperiksa pada berbagai ukuran layar.
- Build berhasil, tetapi pengujian semua dialog pada perangkat fisik dan semua bahasa belum selesai.
- Linux 0.1.1 belum dibangun ulang dalam pembaruan ini.

### Berkas rilis

- `LaptopStatus-Android-1.18.35.apk`
- `LaptopStatus-Windows-Installer-2.11.78.exe`
- `LaptopStatus-Windows-Portable-2.11.78.zip`

## v1.18.31 — 2026-12-31

Rilis Windows 2.11.71 dan Android 1.18.30 dengan aksi RAM jarak jauh dan rincian memori yang diperbarui. Linux host tetap 0.1.1.

- Aksi RAM dari Android meminta password kendali layar LaptopStatus.
- Windows memverifikasi password itu sebelum menjalankan aksi RAM; permintaan tanpa password valid ditolak.
- Halaman Statistik Windows dan halaman Memori Android menampilkan in use (compressed), tersedia, committed, cache, paged pool, dan non-paged pool dari data RAM Windows.
- UI Android berbasis HTML menampilkan data RAM langsung, mempertahankan bar komposisi Aplikasi/Cache/Pool, dan memperbarui bacaan lagi setelah aksi pembersihan memori.
- Versi Android di layar Tentang dan versi aplikasi diperbarui.

Catatan: aksi yang memerlukan hak administrator tetap memerlukan proses Windows yang sudah berjalan elevated. Password kendali layar mengotorisasi permintaan LaptopStatus dan tidak menggantikan izin administrator Windows.

### Berkas rilis

- `LaptopStatus-Android-1.18.30.apk`
- `LaptopStatus-Setup-2.11.71.exe` dan `LaptopStatus-Windows-2.11.71-Portable.zip`
- Linux host 0.1.1: installer dan source ZIP/TAR.GZ.

## v1.18.30 — 2026-12-31

Rilis perbaikan koneksi Wi-Fi lokal untuk Android, Windows, dan Linux. Android 1.18.29, Windows dan installer 2.11.70, Linux host 0.1.1.

### Diperbaiki

- Android mendahulukan alamat IP Wi-Fi dari discovery terbaru daripada hostname Cloudflare atau rute lama yang tersimpan, sehingga error DNS pada hostname lama tidak menggagalkan koneksi lokal.
- Aturan firewall installer Windows mengizinkan koneksi TCP LaptopStatus dari subnet lokal saat profil jaringan Windows berstatus Publik, Privat, atau Domain. Aturan tetap dibatasi ke LocalSubnet.
- README Linux menjelaskan bahwa discovery UDP dan API TCP `8765` adalah jalur terpisah, serta cara membatasi izin firewall ke subnet lokal.

### Versi dan berkas rilis

- Android: 1.18.29 (version code 77).
- Windows dan installer: 2.11.70.
- Linux host: 0.1.1.
- Paket rilis mencakup APK Android, installer dan aplikasi Windows portable, serta source Linux ZIP/TAR.GZ.

## v1.18.29 — 2026-12-11

Rilis perbaikan installer Tailscale di Windows. Android 1.18.28 dan Linux 0.1.0 tidak berubah.

### Diperbaiki

- Installer Windows menerima MSI Tailscale resmi hingga 256 MiB (sebelumnya batas 100.000.000 byte menolak paket AMD64 terbaru yang berukuran sekitar 165 MiB).
- Ukuran unduhan dibatasi saat streaming, termasuk ketika server tidak mengirim header Content-Length; checksum SHA-256 resmi dan verifikasi tanda tangan tetap diwajibkan.

### Versi dan berkas rilis

- Windows dan installer: 2.11.69.
- Android: 1.18.28 (tidak berubah).
- Linux host: 0.1.0 (tidak berubah).
- Berkas rilis mencakup APK Android rilis/debug, installer dan aplikasi Windows, portable ZIP, Debug Console, serta source Linux ZIP/TAR.GZ.

## v1.18.28 — 2026-12-11

Rilis perbaikan panggilan dan berbagi file lintas Android dan Windows. Android 1.18.28, Windows/installer 2.11.68; Linux tetap 0.1.0.

### Diperbaiki

- Area seret-lepas Windows sekarang mencegah WebView membuka atau mengunduh file sebagai navigasi browser. File dikirim sebagai potongan data ke antrean berbagi LaptopStatus untuk Android, dengan batas ukuran 25 MB dan pesan progres/kegagalan.
- Popup Angkat dari tray membuka jendela LaptopStatus lebih dahulu agar layar panggilan muncul saat aplikasi sebelumnya tersembunyi atau tertutup ke tray.
- Panggilan suara memulai negosiasi media lebih cepat, dan layanan Android mempertahankan ringtone sistem selama panggilan masuk di latar belakang.
- Aksi RAMMap Windows memberi penanganan penolakan akses yang lebih jelas dan menjalankan permintaan administratif terbatas melalui alur izin Windows.

### Berkas rilis

- `LaptopStatus-Android-1.18.28.apk` (rilis) dan `LaptopStatus-Android-1.18.28-debug.apk`.
- `LaptopStatus-Setup-2.11.68.exe`, `LaptopStatus-Windows-2.11.68-Portable.zip`, dan `LaptopStatus-DebugConsole-2.11.68.exe`.
- `LaptopStatus-Linux-0.1.0-source.zip` dan `LaptopStatus-Linux-0.1.0-source.tar.gz`.
- README, changelog, dan SVG rilis diperbarui.

## Perubahan terbaru pada `main` — 2026-11-10

Perbaikan yang dipush setelah tag rilis v1.18.24. APK Android untuk pemeriksaan memakai version code 72 dan nama versi 1.18.24; perubahan ini belum diberi tag rilis baru.

### Perbaikan koneksi Android

- Memperbaiki kesalahan sintaks pada skrip UI Android modern yang sebelumnya mencegah bridge `LaptopStatus` dimuat. UI kini dapat menerima status/telemetri, daftar perangkat ditemukan, riwayat, memori/RAMMap, proses, jadwal/rutinitas, kontrol layar, berbagi file/clipboard, terminal jarak jauh, pengaturan kunci aplikasi, Joke Mode, dan hasil troubleshooting dari host.
- Tombol **Hubungkan** memulai discovery dan menampilkan laptop yang ditemukan untuk dipilih. Dashboard tidak lagi dibuka hanya karena animasi koneksi selesai.
- **Pindai QR** membuka pemindai Android dan **Atur manual** membuka formulir pairing manual; keduanya tidak lagi berpura-pura berhasil menyambung.
- Ketika pencarian selesai, status tombol kembali siap dan daftar dapat dipindai ulang. Koneksi nyata tetap memerlukan host Windows yang aktif dan menyetujui pairing.
- Aksi yang memerlukan host tetap memakai koneksi TLS dan status perangkat nyata: pratinjau/permintaan layar dan sesi shell, transfer file/clipboard, proses, jadwal, keamanan, serta perintah daya. Host offline atau belum dipasangkan menampilkan status/kegagalan, bukan status koneksi palsu.

### Dokumentasi

- README utama sekarang merinci fitur Android, Windows, dan Linux, cara memulai tiap alur utama, batas fitur Linux, dan cara mematikan switch/proteksi.
- Katalog fitur dan petunjuk penggunaan berdasarkan platform tersedia di [README.md](README.md).

## v1.18.24 — 2026-11-10

Rilis fitur keamanan kunci aplikasi, pemulihan kontrol RAMMap Android, dan konsol debug LaptopStatus. Fitur berikut melengkapi koneksi pairing, pemantauan, proses, terminal, kendali layar, berbagi, riwayat, jadwal, dan pengaturan yang dijelaskan di README utama.

### Keamanan aplikasi

- Toggle kunci aplikasi dengan password dan dengan pertanyaan keamanan terpisah di **Android → Detail**. Password dapat memakai kredensial khusus LaptopStatus yang disiapkan di Windows; pertanyaan dan jawaban dapat diatur dari kedua aplikasi.
- Saat berpindah ke aplikasi lain, LaptopStatus meminta salah satu metode yang diaktifkan. Jika keduanya aktif, password atau jawaban dapat membuka kunci. Pilihan tetap tersimpan setelah restart; matikan kedua toggle untuk menonaktifkan kunci aplikasi sepenuhnya.
- Jawaban keamanan disimpan sebagai hash bersalt di laptop; password akses layar juga disimpan dalam bentuk hash dan dilindungi untuk pemulihan lokal.

### RAMMap dan debug

- **Detail → Memori → Bersihkan cache RAM** membuka lima aksi: kosongkan working sets, system working set, modified page list, standby list, atau standby priority 0. Perintah dikirim melalui koneksi TLS yang sudah dipasangkan tanpa dialog UAC; Windows dapat menolak operasi yang dibatasi izin sistem. Windows dapat memuat ulang halaman memori dan terasa lambat sementara setelah beberapa aksi.
- Konsol Debug LaptopStatus menyediakan preset GET untuk status, memori, proses, jadwal/rutinitas, file/clipboard masuk, dan tampilan layar; preset POST meliputi lima aksi RAMMap, kontrol layar, Joke, daya, membuka Notepad/kalkulator, keluar aplikasi, serta memulai terminal. Path dan body JSON dapat disunting. Setiap POST meminta konfirmasi; gunakan hanya terhadap LaptopStatus di perangkat sendiri.

### Versi dan berkas rilis

- Android: 1.18.24
- Windows: 2.11.64
- Installer Windows: 2.11.64
- Linux host: 0.1.0 (tidak berubah)
- Berkas unduhan: APK Android, installer Windows, Windows portable, konsol debug, dan source Linux.

## v1.18.23 — 2026-11-10

Perbaikan terbaru LaptopStatus lintas platform.

### Windows 2.11.60

- Memperbaiki animasi klik yang sebelumnya membuat lebar tombol berubah.
- Memperbaiki pemuatan WebView installer dengan menyimpan UI di dalam installer, agar tidak gagal karena berkas sementara terkunci.
- Memperbaiki kestabilan Statistik dan Rincian perangkat, merapikan troubleshooting, dan menambahkan detail proses serta memori.
- Menambahkan konfirmasi penghentian proses dan pengingat istirahat.

### Android 1.18.22

- Menyertakan APK terbaru yang sudah ditandatangani dari build folder tugas.
- Menambahkan tindakan konfirmasi untuk menutup LaptopStatus di PC dari Android.

### Linux 0.1.0

- Menyertakan ulang paket source host Linux terbaru dengan panduan Ubuntu, Debian, Fedora, dan Arch.

Asset installer Windows, paket portable, APK Android, dan source Linux tersedia di bagian **Assets** di bawah changelog ini.

## v1.18.22 — 2026-11-04

Rilis perbaikan crash dan pembaruan Statistik Windows 2.11.40 dengan installer Windows 2.13.28. Aplikasi Android 1.18.19 dan host Linux 0.1.0 tetap tersedia tanpa perubahan.

### Diperbaiki

- Crash pada halaman Statistik dan Rincian perangkat diperbaiki. Pembacaan informasi memori Windows kini memakai struktur native berurutan yang benar.
- Pembaruan telemetri dijaga agar kegagalan pembacaan sensor atau performa tidak menutup aplikasi Windows.
- Data pengecekan Statistik ditata dalam kisi agar bagian troubleshooting lebih mudah dibaca.

### Statistik Windows

- Tab Performa menampilkan grafik dan rincian pemakaian, kecepatan, core, prosesor logis, proses, thread, handle, cache, serta uptime CPU.
- Rincian RAM meliputi kapasitas terpakai/tersedia, modul, kecepatan, dan slot yang terisi bila dilaporkan firmware.
- Rincian GPU dan jaringan meliputi penggunaan, memori grafis, suhu/driver bila tersedia, serta laju unduh dan unggah.

### Berkas rilis

- Installer Windows 2.13.28 dan ZIP installer.
- Aplikasi Windows portable 2.11.40.
- APK Android 1.18.19 dan paket host Linux 0.1.0 tetap disertakan sebagai versi terbaru untuk platform tersebut.

### Versi

- Android: 1.18.19 (tidak berubah)
- Windows: 2.11.40
- Installer Windows: 2.13.28
- Linux host: 0.1.0 (tidak berubah)

## v1.18.21 — 2026-11-04

Rilis perbaikan tampilan Windows 2.11.38 dan installer Windows 2.13.26. Android tetap di 1.18.19.

### Diperbaiki

- Jendela utama Windows kini mengikuti area kerja layar agar tidak terpotong pada layar pendek atau skala DPI besar.
- Drag jendela utama dan installer memakai entry point Windows yang benar, memperbaiki error `SendWindowMessage` dan membuat bar judul dapat digeser.
- Daftar proses Windows kini selaras dengan Android: filter Semua/Bisa dihentikan/Dilindungi, ikon aplikasi, alasan perlindungan, pengurutan RAM/nama, dan hitungan kategori.
- Tombol Hentikan berubah menjadi Yakin? sebelum proses dihentikan; perlindungan proses tetap diperiksa lagi oleh Windows.

### UI baru dan animasi

- UI installer baru mengadaptasi HTML wizard referensi yang diberikan pengguna, termasuk ikon animasi, gerak pada indikator langkah, animasi tombol, dan transisi antar langkah.
- Alur wizard tetap menyediakan pilihan folder pemasangan, opsi koneksi dan pintasan, progres pemasangan, serta layar selesai.
- UI utama Windows memakai halaman penuh dengan bilah judul, navigasi, tema terang/gelap, animasi perpindahan halaman, dan rincian perangkat berbasis ikon.
- Tampilan Windows dan installer dimuat dari berkas lokal; keduanya tidak perlu mengambil HTML atau pustaka antarmuka dari internet saat dibuka.

### Versi

- Android: 1.18.19 (tidak berubah)
- Windows: 2.11.38
- Installer Windows: 2.13.26
- Linux host: 0.1.0 (tidak berubah)

## v1.18.20 — 2026-11-04

Rilis perbaikan Windows 2.11.31 dan installer Windows 2.13.12. Android tetap di 1.18.19.

### Diperbaiki

- Jadwal shutdown, restart, atau sleep yang terlewat saat laptop tidur atau tidak aktif kini dibatalkan; hitung mundur tidak dimulai setelah waktunya lewat.
- Pemulihan jadwal dari Task Scheduler memberi toleransi singkat untuk waktu mulai yang terlambat, lalu memberi notifikasi bahwa jadwal telah terlewat.

### Diperbarui

- Banner AI di README diperbarui dengan keterangan yang lebih jelas tentang alasan penggunaan AI dan peran umpan balik pengguna.

### Versi

- Android: 1.18.19 (tidak berubah)
- Windows: 2.11.31
- Installer Windows: 2.13.12
- Linux host: 0.1.0 (tidak berubah)

## v1.18.19 — 2026-11-03

Rilis Android 1.18.19, Windows 2.11.30, dan installer Windows 2.13.11.

### Ditambahkan

- Riwayat Windows kini memakai tampilan timeline dengan filter Semua/Koneksi/Baterai, penyimpanan lokal 20 aktivitas terbaru, catatan koneksi Android, baterai rendah, serta putus/sambung kembali.
- README menampilkan lisensi MIT, banner AI, alasan penggunaan AI, dan ringkasan transkrip proses pengembangan.

### Diperbaiki

- Klik kiri dan kanan ikon tray kini sama-sama membuka tray baru. Menu tray lama hanya aktif sebagai fallback saat tray baru gagal atau dipilih dari dalam flyout.
- Polling status Android setiap 5 detik tidak lagi memunculkan toast koneksi berulang; notifikasi hanya muncul saat koneksi baru atau tersambung kembali setelah terputus.
- Toast tray bisa diklik untuk membuka Riwayat Perangkat, tombol tutup dibuat lebih besar dan kontras, dan riwayat aktivitas Windows tersimpan setelah aplikasi dibuka ulang.
- Tombol “Keluar dari LaptopStatus” dan opsi Keluar di tray kini menutup aplikasi utama beserta layanan dan koneksi Android, sehingga proses LaptopStatus tidak tertinggal di Task Manager. Aplikasi lain tidak ikut ditutup.
- Menu tray Windows lama tersedia sebagai fallback otomatis saat tray baru gagal dibuka, serta dapat dipilih manual dari menu klik kanan.
- Log Windows menunjukkan tray diperbarui sebelum ikon siap dan tray popup gagal saat transform diterapkan pada Window; popup kini menunggu tray siap, mengikuti DPI monitor yang dipilih, dan notifikasi dibatasi agar tetap utuh di layar.
- Notifikasi tetap Android kini menunjukkan status koneksi, CPU, RAM, dan baterai. Aktivasi pemantauan meminta izin notifikasi dan memberi jalan ke pengaturan sistem bila notifikasi dimatikan.
- Nama PT HAHA NASIONAL kini ditampilkan pada halaman Tentang Android dan jendela installer. Installer ditandatangani agar UAC menampilkan penerbit pada komputer yang mempercayai sertifikat tersebut.
- Installer Windows uji menyertakan .NET runtime, sehingga bisa dijalankan pada laptop tanpa .NET 8 terpasang.

- Crash tray Windows akibat transform pada objek Window diperbaiki; pembacaan sensor dan pemulihan jadwal kini berjalan di latar agar jendela utama lebih cepat tampil.
- Animasi ikon Windows berhenti saat status idle dan sertifikat TLS lokal dilindungi DPAPI.
- WebView Android kini dibuat hanya saat dipakai, memakai WebViewAssetLoader, memblokir navigasi ke luar asset aplikasi, dan tidak ikut mencadangkan kredensial koneksi.
- Host Linux membatasi koneksi serentak, percobaan autentikasi, ukuran input terminal, jumlah dan umur sesi shell, serta membersihkan proses shell saat tray keluar.
- Statistik CPU Linux tidak lagi menunggu tambahan 80 ms per permintaan; pemindaian proses membaca data memori dengan lebih ringan.
- Installer Linux mengutip lokasi executable, mendaftarkan aplikasi di autostart, dan host tidak lagi mencetak token pairing atau password terminal ke output.

### Dioptimalkan

- Penyegaran terminal Android ditunda sampai UI awal tampil; WebView tidak dimuat pada mode native.
- Sertifikat Linux memakai ECDSA P-256 untuk mempercepat pembuatan sertifikat pertama.
- Aturan firewall LAN Windows kini hanya berlaku pada profil Private/Domain; jalur Tailscale tetap dibatasi ke rentang alamat Tailscale.
- Build uji sebelumnya: Android 1.18.18 (version code 66), Windows 2.11.26, installer Windows 2.13.7.
- Versi rilis: Android 1.18.19 (version code 67), Windows 2.11.30, installer Windows 2.13.11, Linux 0.1.0.

### Diperbaiki

- Startup Windows tidak lagi memperbarui ikon tray sebelum ikon tersebut dibuat.
- Ukuran installer kini mengikuti ruang layar yang tersedia; halaman wizard dapat discroll pada layar pendek.
- Tombol navigasi installer otomatis berpindah ke baris tambahan ketika ruang footer sempit.

### Diperbarui

- Desain tray Windows mengikuti referensi baru: flyout status, kartu koneksi Android, jadwal daya, metrik CPU/RAM/baterai, dan tombol aplikasi.
- Ikon tray kini beranimasi sesuai status layanan, koneksi, jadwal, atau koneksi yang ditolak.
- Notifikasi tray memakai kartu animasi yang dapat ditutup, bertumpuk, dan menampilkan waktu tampil.
- Animasi pada ikon, flyout, dan notifikasi mengikuti pengaturan animasi gerak aplikasi.

## v1.18.17 — 2026-11-03

### Diperbaiki

- Notifikasi jadwal daya kini muncul sebagai pemberitahuan di layar Windows, selain notifikasi ikon tray yang dapat disembunyikan Windows.

### Versi

- Android: 1.18.15 (version code 65; tidak berubah)
- Windows: 2.11.23
- Installer Windows: 2.13.3
- Linux host: 0.1.0

## v1.18.16 — 2026-11-03

### Diperbaiki

- Windows memberi notifikasi ketika jadwal shutdown, restart, atau sleep dibuat.
- Jadwal dibatalkan jika Windows baru dinyalakan setelah waktu target, sehingga hitung mundur tidak berjalan tiba-tiba.
- Dokumentasi jadwal Windows dan Android disesuaikan dengan perilaku pemulihan terbaru.

### Versi

- Android: 1.18.15 (version code 65; tidak berubah)
- Windows: 2.11.22
- Installer Windows: 2.13.2
- Linux host: 0.1.0

## v1.18.15 — 2026-11-01

### Diperbaiki

- Judul output terminal dipaksa satu baris agar tidak terjepit oleh pesan status panjang.
- Status terminal dibatasi menjadi label pendek; rincian kegagalan tetap disampaikan melalui notifikasi.

### Versi

- Android: 1.18.15 (version code 65)
- Windows: 2.11.21
- Installer Windows: 2.13.1
- Host Linux: 0.1.0

## v1.18.14 — 2026-11-01

### Diperbaiki

- Keterangan hak shell dihapus dari layout terminal agar tidak menyisakan teks di atas output.
- Informasi tersebut kini muncul sebagai notifikasi singkat saat sesi terminal dimulai.
- Area output terminal diperbesar untuk memanfaatkan ruang yang tersedia.

### Versi

- Android: 1.18.14 (version code 64)
- Windows: 2.11.21
- Installer Windows: 2.13.1
- Host Linux: 0.1.0

## v1.18.13 — 2026-11-01

### Diperbaiki

- Area output terminal kini lebih besar dan menyesuaikan tinggi layar.
- Pesan status dan kegagalan singkat ditampilkan sebagai status/toast, bukan ditambahkan ke log output.
- Rincian error PowerShell seperti `CategoryInfo` dan `FullyQualifiedErrorId` ditampilkan lebih kecil dan redup agar hasil perintah utama lebih mudah dibaca.
- README menambahkan tutorial pemasangan Android, Windows, dan Linux.

### Versi

- Android: 1.18.13 (version code 63)
- Windows: 2.11.21
- Installer Windows: 2.13.1
- Host Linux: 0.1.0

## v1.18.12 — 2026-11-01

### Ditambahkan

- Host Linux awal dengan ikon tray, sambungan TLS manual dari Android, pemantauan CPU/RAM/baterai, daftar proses, kontrol daya, dan terminal.
- Dokumentasi dan pemasang awal untuk Ubuntu, Debian, Fedora, Arch Linux, dan distro desktop berbasis systemd.

### Perbaikan UI

- Tombol keyboard terminal Android diperbesar menjadi 40 dp dan teksnya diperbesar; tinggi panel output dikurangi agar keyboard tetap muat dan bisa digulir utuh.

### Perbaikan

- Android mengenali host Linux, menampilkan pilihan terminal Bash/POSIX, dan menyembunyikan kontrol layar serta Mode Joke yang belum tersedia di Linux.

## v1.18.11 — 2026-11-01

### Diperbaiki

- Mode Joke Windows kini hanya mengaktifkan simulasi di laptop. Pemicu Android dipisahkan agar ponsel tidak ikut menampilkan overlay.
- Panel terminal Android dapat digulir pada layar pendek agar seluruh tombol keyboard tetap bisa dijangkau.

### Versi

- Android: 1.18.12 (version code 62)
- Windows: 2.11.21
- Installer Windows: 2.13.1
- Host Linux: 0.1.0
