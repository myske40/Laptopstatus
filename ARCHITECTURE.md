# Peta koneksi LaptopStatus

<div align="center">
  <a href="assets/troll_easter_egg.svg"><img src="assets/troll_easter_egg.svg" width="180" alt="Troll Easter Egg SVG"></a>
  <br><strong>Pusat visual repo</strong><br>
  <a href="assets/troll_easter_egg.svg">Buka SVG untuk easter egg interaktif</a>
</div>

Diagram ini memetakan koneksi fitur lintas platform. SVG troll adalah pusat visual/easter egg dokumentasi; SVG bukan dependensi runtime aplikasi.

```mermaid
flowchart TD
  subgraph group_visual_core["Pusat visual repo"]
    node_troll_svg["Troll Easter Egg SVG<br/>bukan dependensi runtime"]
    node_architecture_doc["Peta arsitektur<br/>ARCHITECTURE.md"]
    node_troll_svg -->|ditampilkan di| node_architecture_doc
  end

  subgraph group_android_client["Android controller"]
    node_android_main["Android main app<br/>MainActivity.kt"]
    node_android_monitor["Background monitor<br/>MonitorService.kt"]
    node_android_pinned_tls["Pinned TLS<br/>PinnedTls.kt"]
    node_android_call["Call foreground service<br/>CallForegroundService.kt"]
    node_android_call_ui["WebRTC call UI<br/>call-voice.js"]
  end

  subgraph group_windows_host["Windows host core"]
    node_windows_app["Windows app startup<br/>App.xaml.cs"]
    node_windows_main["Windows main host<br/>MainWindow.xaml.cs"]
    node_hardware_telemetry["Hardware telemetry"]
    node_performance_telemetry["Performance telemetry"]
    node_qr_pairing["QR pairing<br/>QrPairingWindow.cs"]
    node_pairing_limiter["Pairing rate limiter"]
    node_onboarding["Onboarding guide"]
    node_cloudflare_setup["Cloudflare setup"]
    node_tray_popup["System tray and call popup"]
    node_windows_call_ui["WebRTC call UI<br/>call-voice.js"]
  end

  subgraph group_windows_control["Windows control actions"]
    node_privileged_actions["Privileged actions"]
    node_process_kill_helper["Process kill helper"]
    node_rammap_actions["RAMMap actions<br/>RamMapActions.cs"]
    node_remote_shell["Remote shell session"]
    node_screen_control["Screen control"]
    node_power_countdown["Power countdown"]
    node_power_password_dialog["Power cancel password"]
    node_break_reminder["Break reminder"]
    node_joke_window["Joke mode window"]
    node_user_lock["User lock"]
  end

  subgraph group_linux_host["Linux host"]
    node_linux_host["Linux host daemon"]
    node_linux_tray["Linux tray"]
  end

  subgraph group_windows_debug["Windows debug tools"]
    node_debug_console["Windows debug console"]
  end

  node_android_user(("Android user"))
  node_cloudflare_tunnel["Cloudflare Tunnel"]
  node_tailscale_network["Tailscale network"]

  node_android_user -->|controls via| node_android_main
  node_android_main -->|pairs and controls| node_windows_main
  node_android_main -.->|polls telemetry| node_linux_host
  node_android_main -.->|delegates background monitoring to| node_android_monitor
  node_android_main -.->|verifies TLS with| node_android_pinned_tls
  node_android_main -->|keeps calls active in background| node_android_call
  node_android_main -->|shows call controls| node_android_call_ui
  node_android_call_ui <-->|WebRTC signaling and audio| node_windows_call_ui
  node_windows_main -->|hosts call UI| node_windows_call_ui
  node_windows_app -->|starts| node_windows_main
  node_windows_app -->|delegates to| node_privileged_actions
  node_windows_app -->|shows| node_onboarding
  node_windows_main -->|reads| node_hardware_telemetry
  node_windows_main -->|reads| node_performance_telemetry
  node_windows_main -->|delegates pairing to| node_qr_pairing
  node_windows_main -->|limits pairing with| node_pairing_limiter
  node_windows_main -->|delegates process kill to| node_privileged_actions
  node_windows_main -->|delegates RAM actions to| node_rammap_actions
  node_windows_main -->|delegates terminal to| node_remote_shell
  node_windows_main -->|delegates power UI to| node_power_countdown
  node_windows_main -->|shows| node_break_reminder
  node_windows_main -->|shows| node_joke_window
  node_windows_main -->|locks with| node_user_lock
  node_windows_main -->|configures tunnel with| node_cloudflare_setup
  node_windows_main -->|presents onboarding via| node_onboarding
  node_privileged_actions -->|checks with| node_process_kill_helper
  node_power_countdown -->|prompts via| node_power_password_dialog
  node_windows_main -.->|streams screen via| node_screen_control
  node_windows_main -.->|shows tray via| node_tray_popup
  node_cloudflare_setup -.->|creates tunnel via| node_cloudflare_tunnel
  node_windows_main -.->|reachable via| node_tailscale_network
  node_linux_host -.->|shows tray via| node_linux_tray
  node_windows_main -.->|tested via| node_debug_console
  node_troll_svg -.->|visual easter egg only| node_android_main
  node_troll_svg -.->|visual easter egg only| node_windows_main

  click node_troll_svg "https://github.com/myske40/Laptopstatus/blob/main/assets/troll_easter_egg.svg"
  click node_architecture_doc "https://github.com/myske40/Laptopstatus/blob/main/ARCHITECTURE.md"
  click node_android_main "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-AndroidApp/app/src/main/java/com/example/laptopstatus/MainActivity.kt"
  click node_android_monitor "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-AndroidApp/app/src/main/java/com/example/laptopstatus/MonitorService.kt"
  click node_android_pinned_tls "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-AndroidApp/app/src/main/java/com/example/laptopstatus/PinnedTls.kt"
  click node_android_call "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-AndroidApp/app/src/main/java/com/example/laptopstatus/CallForegroundService.kt"
  click node_android_call_ui "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-AndroidApp/app/src/main/assets/call-voice.js"
  click node_windows_app "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/App.xaml.cs"
  click node_windows_main "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/MainWindow.xaml.cs"
  click node_hardware_telemetry "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/HardwareTelemetry.cs"
  click node_performance_telemetry "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/PerformanceTelemetry.cs"
  click node_qr_pairing "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/QrPairingWindow.cs"
  click node_pairing_limiter "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/PairingRateLimiter.cs"
  click node_onboarding "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/OnboardingGuideWindow.cs"
  click node_cloudflare_setup "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/CloudflareAccountSetup.cs"
  click node_tray_popup "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/TrayPopupWindows.cs"
  click node_windows_call_ui "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/Assets/call-voice.js"
  click node_privileged_actions "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/PrivilegedActionRunner.cs"
  click node_process_kill_helper "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/ProcessKillHelper.cs"
  click node_rammap_actions "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/RamMapActions.cs"
  click node_remote_shell "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/RemoteShellSession.cs"
  click node_screen_control "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/ScreenControlWindows.cs"
  click node_power_countdown "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/PowerCountdownWindow.cs"
  click node_power_password_dialog "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/PowerCancellationPasswordDialog.cs"
  click node_break_reminder "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/BreakReminderWindow.cs"
  click node_joke_window "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/JokeWindow.cs"
  click node_user_lock "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-WindowsApp/UserLockWindow.cs"
  click node_linux_host "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-LinuxApp/laptopstatus_linux.py"
  click node_linux_tray "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-LinuxApp/laptopstatus_tray.py"
  click node_debug_console "https://github.com/myske40/Laptopstatus/blob/main/LaptopStatus-DebugApp/MainWindow.xaml.cs"

  classDef toneBlue fill:#dbeafe,stroke:#2563eb,stroke-width:1.5px,color:#172554
  classDef toneAmber fill:#fef3c7,stroke:#d97706,stroke-width:1.5px,color:#78350f
  classDef toneMint fill:#dcfce7,stroke:#16a34a,stroke-width:1.5px,color:#14532d
  classDef toneRose fill:#ffe4e6,stroke:#e11d48,stroke-width:1.5px,color:#881337
  classDef toneIndigo fill:#e0e7ff,stroke:#4f46e5,stroke-width:1.5px,color:#312e81
  classDef toneTeal fill:#ccfbf1,stroke:#0f766e,stroke-width:1.5px,color:#134e4a
  classDef toneTroll fill:#1e1b3a,stroke:#ffd84d,stroke-width:3px,color:#fff
  class node_troll_svg,node_architecture_doc toneTroll
  class node_android_main,node_android_monitor,node_android_pinned_tls,node_android_call,node_android_call_ui,node_android_user toneBlue
  class node_windows_app,node_windows_main,node_hardware_telemetry,node_performance_telemetry,node_qr_pairing,node_pairing_limiter,node_onboarding,node_cloudflare_setup,node_tray_popup,node_windows_call_ui toneAmber
  class node_privileged_actions,node_process_kill_helper,node_rammap_actions,node_remote_shell,node_screen_control,node_power_countdown,node_power_password_dialog,node_break_reminder,node_joke_window,node_user_lock toneMint
  class node_linux_host,node_linux_tray,node_debug_console toneRose
  class node_cloudflare_tunnel,node_tailscale_network toneIndigo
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
