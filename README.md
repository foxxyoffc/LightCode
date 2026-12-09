<p align="center">
  <img src="assets/hero.svg" alt="LightCode — animated banner" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/foxxyoffc/LightCode">
    <img src="https://img.shields.io/badge/GITHUB-foxxyoffc%2FLightCode-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub repository" />
  </a>
  <img src="https://img.shields.io/badge/ANDROID-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/KOTLIN-2.2.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin 2.2.20" />
  <img src="https://img.shields.io/badge/UI-JETPACK%20COMPOSE-4285F4?style=for-the-badge" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/STORAGE-ROOM%20%2B%20DATASTORE-00A98F?style=for-the-badge" alt="Room and DataStore" />
  <img src="https://img.shields.io/badge/VERSION-1.0.0%20DEBUG-FFC857?style=for-the-badge" alt="Version 1.0.0 debug" />
  <img src="https://img.shields.io/badge/MODE-OFFLINE--FIRST-00E5FF?style=for-the-badge" alt="Offline-first" />
</p>

<h3 align="center">Belajar teknologi. Naik level. Kuasai masa depan.</h3>

<p align="center">
  <strong>LightCode</strong> adalah aplikasi Android native untuk belajar programming &amp; teknologi dengan rasa game.
  <br />
  Materi, latihan, lab, dan tantangan berjalan <strong>offline-first</strong> langsung di perangkat.
</p>

<p align="center">
  <a href="#-tentang-lightcode">Tentang</a> ·
  <a href="#-fitur-utama">Fitur</a> ·
  <a href="#-preview-aplikasi">Preview</a> ·
  <a href="#-learning-path">Learning Path</a> ·
  <a href="#-track-belajar">Track</a> ·
  <a href="#-apk-dan-install">APK</a> ·
  <a href="#-developer">Developer</a> ·
  <a href="#-kontak">Kontak</a>
</p>

| 🎯 **10 Track** | 🧩 **300 Level** | 🏆 **23 Achievement** | 🧪 **5 Cyber Lab** | 🌐 **ID + EN** |
| :---: | :---: | :---: | :---: | :---: |
| Programming → Network | Foundation → Master | Quest, title, rarity | Simulasi aman | Bilingual UI |

<img src="assets/divider.svg" alt="" width="100%" />

## 🚀 Tentang LightCode

**LightCode** adalah platform belajar programming dan teknologi berbentuk aplikasi Android native. Dibuat dengan pendekatan **local-first**: kurikulum, progres, ujian, quest, achievement, dan lab disimpan serta diproses di perangkat, sehingga aplikasi tetap bisa dipakai tanpa koneksi internet.

Aplikasi ini bukan sekadar kumpulan materi. Setiap track punya level, latihan interaktif, project dengan rubrik, ujian akademik, ujian praktik, XP, title, dan reward. Tujuannya sederhana: membuat proses belajar terasa seperti naik level di dalam game, bukan membaca dinding teks.

> **Repo:** [github.com/foxxyoffc/LightCode](https://github.com/foxxyoffc/LightCode) · **Package:** `com.foxxy.lightcode` · **Versi:** `1.0.0` debug · **Min Android:** 8.0 (API 26)

<details>
<summary><strong>📚 Daftar isi lengkap</strong></summary>

- [Tentang LightCode](#-tentang-lightcode)
- [Fitur Utama](#-fitur-utama)
- [Preview Aplikasi](#-preview-aplikasi)
- [Learning Path](#-learning-path)
- [Track Belajar](#-track-belajar)
- [Tech Stack](#-tech-stack)
- [APK dan Install](#-apk-dan-install)
- [Developer](#-developer)
- [Kontak](#-kontak)
- [Arsitektur](#-arsitektur)
- [Build dari Source](#-build-dari-source)
- [Status Proyek](#-status-proyek)
- [FAQ](#-faq)
- [Lisensi dan Aset](#-lisensi-dan-aset)

</details>

## ✨ Fitur Utama

| 🎓 **Belajar** | 🎮 **Gamifikasi** | 🔒 **Local-first** |
| --- | --- | --- |
| **10 learning track × 30 level**<br>Foundation, Basic, Medium, Pro, Master | **XP, level, dan streak**<br>Progres terasa nyata setiap sesi | **Room + DataStore**<br>Data utama tetap di perangkat |
| **Quiz, exam, dan project**<br>Academic exam 15 soal + practical exam berbasis rubrik | **Quest dan achievement**<br>23 achievement, title per track, reward | **Tanpa kredensial backend**<br>Build ini tidak mengirim data ke server |
| **Playground dan lab**<br>MiniScript sandbox + 5 simulasi Cyber Security Lab | **Leaderboard lokal**<br>Jujur diberi label device-only | **Password aman**<br>PBKDF2 hash untuk password dan recovery code |

<details>
<summary><strong>Lihat daftar fitur lengkap</strong></summary>

- Splash, onboarding, registrasi, login, reset password lewat recovery code, sesi persisten, edit profil, ganti password, dan logout.
- 10 learning track × 30 level, terbagi ke tier Foundation, Basic, Medium, Pro, dan Master.
- Setiap track mendukung bahasa pemrograman yang relevan dan menyimpan pilihan bahasa per track.
- Lesson check interaktif, hint, project dengan rubrik, academic exam 15 soal, dan practical exam dengan rubrik keyword transparan.
- Coding playground memakai interpreter **MiniScript** bawaan yang sandboxed: tanpa filesystem perangkat, network, reflection, atau shell native.
- 5 simulasi **Cyber Security Lab** dengan terminal, hint, flag, scoring, dan tanpa akses jaringan nyata.
- **Logic Challenge** 15 soal dari bank lokal, lengkap dengan attempt, best score, review, dan XP.
- Quest harian, mingguan, learning, challenge, dan master; 23 achievement; title per track dengan equip/unequip.
- Leaderboard lokal dengan label "device-only", notifikasi in-app, dan reminder belajar lokal opsional.
- Developer panel dengan diagnostik lokal, statistik database, status verifikasi role, dan aksi destruktif yang dikunci.
- Light/dark mode, tema Default navy/electric blue/cyan dan Liquid Glass, toggle animasi dan suara, izin notifikasi Android 13+, serta layout nyaman untuk phone/tablet.
- UI default Bahasa Indonesia dengan switch penuh ke English.

</details>

## 📱 Preview Aplikasi

<p align="center">
  <img src="assets/app-preview.svg" alt="Animated LightCode app preview" width="92%" />
</p>

<p align="center">
  <sub>Mockup animasi antarmuka LightCode: XP, progress track, daily quest, achievement, streak, dan local-first mode.</sub>
</p>

Tampilan di atas adalah ilustrasi UI, bukan screenshot mentah. Animasi di README ini memakai SVG lokal yang tersimpan di folder [`assets/`](assets/), jadi tetap bergerak saat README dibuka di browser/GitHub.

## 🧭 Learning Path

<p align="center">
  <img src="assets/journey.svg" alt="Animated LightCode learning path" width="100%" />
</p>

| Tier | Level | Fokus | Output |
| --- | :---: | --- | --- |
| 🌱 **Foundation** | 1–5 | Logika, kosakata teknologi, konsep inti | Fondasi siap pakai |
| 🧱 **Basic** | 6–10 | Pola, praktik terarah, problem solving | Kebiasaan belajar terbentuk |
| ⚡ **Medium** | 11–15 | Sistem, project, studi kasus | Portofolio kecil |
| 🚀 **Pro** | 16–20 | Arsitektur, performa, keamanan | Project yang lebih matang |
| 👑 **Master** | 21–30 | Capstone, ujian, dan penguasaan track | Title master + pencapaian |

Setiap track punya 30 level. Totalnya **300 level** dengan **10 dunia belajar** yang berbeda.

## 🧩 Track Belajar

| # | Track | Fokus utama | Bahasa | Estimasi |
| :---: | --- | --- | --- | :---: |
| 01 | 💻 **Programmer** | Logika, algoritma, struktur data, software engineering | Python, JS, TS, Kotlin, Java, C, C++, C#, Go, Rust, PHP | ±42 jam |
| 02 | 🌐 **Web Developer** | HTML, CSS, JavaScript, TypeScript, aksesibilitas, web performance | HTML, CSS, JS, TS | ±38 jam |
| 03 | 🛡️ **Cyber Security** | Defensive security, jaringan, web security, kriptografi, forensik | Python, Shell, JS | ±46 jam |
| 04 | 🎮 **Game Development** | Game loop, fisika, gameplay system, grafis, audio, optimasi | C#, C++ | ±44 jam |
| 05 | 📱 **Android Development** | Kotlin, Compose, state, Room, arsitektur, testing | Kotlin, Java | ±45 jam |
| 06 | ⚙️ **Software Engineering** | Desain sistem, testing, maintainability, performance audit | Java, Kotlin, Python, TS | ±40 jam |
| 07 | 📊 **Data Science** | Data cleaning, analisis, visualisasi, validasi, etika data | Python, SQL | ±41 jam |
| 08 | 🧠 **Artificial Intelligence** | Data, feature, evaluasi model, deployment, tanggung jawab | Python | ±48 jam |
| 09 | 🗄️ **Database Engineering** | Skema, index, transaksi, konsistensi, data warehouse | SQL, Python | ±39 jam |
| 10 | 🛰️ **Network Engineering** | Layer jaringan, routing, DNS, keamanan, troubleshooting | Shell, Python | ±40 jam |

> Semua lab keamanan bersifat **simulasi lokal**. Tidak ada serangan ke jaringan nyata, tidak ada filesystem atau shell bebas dari dalam interpreter playground.

## 🧰 Tech Stack

<p align="center">
  <img src="assets/tech-marquee.svg" alt="Animated LightCode tech stack" width="100%" />
</p>

<details>
<summary><strong>Lihat detail dependency</strong></summary>

| Layer | Teknologi |
| --- | --- |
| Bahasa | Kotlin 2.2.20 |
| UI | Jetpack Compose + Material 3 |
| Arsitektur | MVVM + unidirectional state flow |
| Database | Room 2.8.3 |
| Preferensi | DataStore 1.1.7 |
| Async | Kotlin Coroutines 1.10.2 |
| Navigasi | Navigation Compose 2.9.5 |
| Serialization | kotlinx.serialization 1.8.1 |
| Build | AGP 8.13.2 + Gradle wrapper + JDK 17 |
| Backend opsional | Supabase URL + anon key via `local.properties` / environment |

</details>

## 📦 APK dan Install

**LightCode.apk** adalah APK aplikasi Android untuk belajar programming & teknologi dengan sistem gamifikasi. Build yang dihasilkan repo ini adalah **debug build**, bukan APK production yang sudah ditandatangani untuk Play Store.

| Item | Detail |
| --- | --- |
| 📦 Nama file | `LightCode.apk` |
| 🧩 Package | `com.foxxy.lightcode` |
| 🔢 Versi | `1.0.0` · `versionCode 1` |
| 🏷️ Build | `debug` |
| 📏 Ukuran | ±22 MB |
| 📱 Minimum | Android 8.0 (API 26) |
| 🎯 Target | Android 15 (API 35) · compileSdk 36 |
| 🌐 Bahasa | Indonesia (default) + English |
| 🎨 Tema | Navy / electric blue / cyan + Liquid Glass |
| 🔒 Data | Local-first · tanpa kredensial backend |
| 🛠️ Output build | `app/build/outputs/apk/debug/app-debug.apk` |

### Cara install

1. Build APK dari source, atau gunakan file APK debug yang sudah kamu miliki.
2. Aktifkan **Install unknown apps** untuk file manager/browser yang dipakai.
3. Buka `LightCode.apk` dan pilih **Install**.
4. Jalankan aplikasi, selesaikan onboarding, lalu daftar akun baru.
5. Izin notifikasi bersifat opsional dan baru diminta di Android 13+.

> **Penting:** debug build menyertakan akun demo developer lokal untuk keperluan testing. Akun ini tidak ada di release build dan role-nya tidak diverifikasi backend.

> **Download:** repo ini belum mengunggah APK ke GitHub Releases. Build sendiri dengan perintah di bawah, atau hubungi owner untuk distribusi APK debug.

<details>
<summary><strong>🔐 Akun demo developer (khusus debug)</strong></summary>

| Field | Value |
| --- | --- |
| Username | `foxxy.dev` |
| Password | `LightCode#Demo2026` |
| Recovery code | `LC-DEMO-DEV1-LOCAL` |
| Role | `DEVELOPER` (local demo only) |

Login screen menandai akun ini sebagai demo lokal. Aksi destruktif di developer panel tetap membutuhkan verifikasi backend; role lokal saja tidak dianggap bukti production.

</details>

## 👤 Developer

<table>
  <tr>
    <td width="130" align="center" valign="middle">
      <img src="assets/foxxy.png" width="104" alt="Foxxy Offc" />
    </td>
    <td valign="middle">
      <h3>Foxxy Offc <img src="assets/verified.svg" width="22" height="22" alt="Verified owner" /></h3>
      <p>
        <strong>Founder, Owner &amp; Android Developer</strong><br />
        FoxxyOffc-Project · Canada<br />
        Membangun LightCode sebagai aplikasi Android native yang local-first, rapi, dan bisa dipakai tanpa internet.
      </p>
      <p>
        <a href="https://github.com/foxxyoffc"><img src="https://img.shields.io/badge/GitHub-foxxyoffc-181717?style=flat-square&logo=github" alt="GitHub" /></a>
        <a href="https://foxxynime.my.id"><img src="https://img.shields.io/badge/Website-foxxynime.my.id-2F7BFF?style=flat-square" alt="Website" /></a>
        <a href="https://wa.me/6281997149736"><img src="https://img.shields.io/badge/WhatsApp-chat-25D366?style=flat-square&logo=whatsapp&logoColor=white" alt="WhatsApp" /></a>
      </p>
    </td>
  </tr>
</table>

> ✅ **Verified owner:** akun GitHub [@foxxyoffc](https://github.com/foxxyoffc) adalah pemilik repository LightCode dan pengembang aplikasi ini.

## 💬 Kontak

| Kanal | Kontak | Kegunaan |
| --- | --- | --- |
| 📧 **Email** | [mzakifarel@gmail.com](mailto:mzakifarel@gmail.com) | Kontak utama untuk kerja sama, pertanyaan, dan laporan serius |
| 💬 **WhatsApp** | [+62 819-9714-9736](https://wa.me/6281997149736) | Chat cepat untuk komunikasi langsung |
| 🐙 **GitHub** | [@foxxyoffc](https://github.com/foxxyoffc) | Source code, profil, dan repository lain |
| 🐞 **GitHub Issues** | [LightCode Issues](https://github.com/foxxyoffc/LightCode/issues) | Bug report dan feature request |
| 🎵 **TikTok** | [@foxxy_prst](https://tiktok.com/foxxy_prst) | Konten dan update singkat |
| 🌐 **Website** | [foxxynime.my.id](https://foxxynime.my.id) | Website utama Foxxy Offc |
| 👤 **About** | [about-foxxy.vercel.app](https://about-foxxy.vercel.app) | Halaman profil dan tautan lainnya |

Untuk laporan bug, sebaiknya sertakan: versi Android, tipe perangkat, langkah reproduksi, dan screenshot/error log jika ada.

## 🧱 Arsitektur

```text
app/src/main/java/com/foxxy/lightcode/
  core/          design system, localization, security, notifications, utilities
  data/          Room, DataStore, content catalogs, repositories, optional remote gateway
  domain/        models, validation, progression, XP, rubric scoring, MiniScript
  di/            AppContainer and Compose composition locals
  presentation/  screens, view models, navigation, reusable Compose components
  MainActivity.kt, LightCodeApplication.kt
```

- Single-activity app dengan **Jetpack Compose**.
- **MVVM** dengan unidirectional state flow.
- **Room** untuk user, progress, exam, quest, achievement, title, lab attempt, logic attempt, notification, dan activity event.
- **DataStore** untuk settings, session, bahasa, dan preferensi bahasa per track.
- **MiniScript interpreter** diisolasi dari filesystem, network, reflection, dan native shell.
- Debug seeding bersifat eksplisit dan diberi label; tidak ada service-role key atau secret yang ditanam di aplikasi.

<details>
<summary><strong>☁️ Status backend dan sinkronisasi</strong></summary>

Build ini **local-first** dan tidak mengklaim remote authentication, cross-device sync, atau global leaderboard. `SUPABASE_URL` dan `SUPABASE_ANON_KEY` bisa diisi lewat `local.properties` atau environment variable.

Jika dikonfigurasi, gateway opsional dapat memverifikasi role developer melalui Supabase Edge Function. Method global leaderboard dan sync sudah mengikuti kontrak yang didokumentasikan, tetapi belum disambungkan ke UI local-only.

Lihat [docs/backend.md](docs/backend.md) dan [docs/supabase-schema.sql](docs/supabase-schema.sql) untuk kontrak backend dan checklist deployment.

</details>

## 🔧 Build dari Source

### Prasyarat

- JDK 17
- Android SDK 36
- Gradle wrapper sudah disertakan di repo

```bash
git clone https://github.com/foxxyoffc/LightCode.git
cd LightCode
./gradlew :app:assembleDebug --console=plain
```

APK debug dihasilkan di:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Di environment Termux, task `assembleDebug` juga menyalin APK ke:

```text
/sdcard/Download/LightCode.apk
```

### Unit test

```bash
./gradlew :app:testDebugUnitTest --console=plain
```

<details>
<summary><strong>Catatan Termux / AAPT2</strong></summary>

`gradle.properties` sengaja mempertahankan:

```properties
android.aapt2FromMavenOverride=/data/data/com.termux/files/usr/bin/aapt2
```

Binary AAPT2 dari SDK bersifat x86-64 dan tidak bisa berjalan di host ARM64 Termux. Hapus baris itu hanya jika build dilakukan di setup SDK x86-64/ARM yang konvensional.

</details>

<details>
<summary><strong>Release build</strong></summary>

Build type `release` sudah mengaktifkan minify dan resource shrinking, tetapi repo ini belum menyertakan signing config production. Untuk distribusi, buat keystore sendiri, konfigurasikan signing, lalu build `assembleRelease`.

</details>

## 🚧 Status Proyek

| Status | Item |
| :---: | --- |
| ✅ | 10 learning track × 30 level, quiz, exam, project, dan rubrik |
| ✅ | XP, quest, 23 achievement, title, leaderboard lokal, reminder |
| ✅ | Playground MiniScript sandbox dan 5 Cyber Security Lab simulasi |
| ✅ | Room + DataStore, local-first, tanpa kredensial backend |
| ✅ | Debug APK `1.0.0` dan unit test domain |
| ⏳ | Global leaderboard & cross-device sync (butuh Supabase terkonfigurasi) |
| ⏳ | APK release bertanda tangan dan listing Play Store |

## ❓ FAQ

<details>
<summary><strong>Apakah LightCode butuh internet?</strong></summary>

Tidak untuk fitur utama. Kurikulum, progres, quest, achievement, lab, dan leaderboard lokal berjalan di perangkat. Internet hanya relevan jika backend Supabase dikonfigurasi untuk fitur global.
</details>

<details>
<summary><strong>Apakah data saya dikirim ke server?</strong></summary>

Tidak pada build ini. Password disimpan sebagai hash PBKDF2, recovery code juga di-hash, dan tidak ada kredensial backend yang ditanam. Data bisa dihapus lewat reset progres di developer panel atau dengan menghapus data aplikasi.
</details>

<details>
<summary><strong>Kenapa leaderboard hanya lokal?</strong></summary>

Karena build ini tidak memakai backend terkonfigurasi. LightCode memberi label **device-only** secara jujur daripada menampilkan leaderboard palsu.
</details>

<details>
<summary><strong>Apakah APK ini production?</strong></summary>

Bukan. Ini debug build `1.0.0` untuk testing. Release build memerlukan signing config dan verifikasi backend untuk aksi developer.
</details>

<details>
<summary><strong>Apakah bisa jalan di Android 8.0?</strong></summary>

Ya. Minimum SDK adalah API 26 (Android 8.0), target API 35, dan compileSdk 36.
</details>

<details>
<summary><strong>Bahasa apa saja yang tersedia?</strong></summary>

Bahasa Indonesia adalah default, dengan switch penuh ke English. Beberapa track juga mendukung beberapa bahasa pemrograman dan menyimpan pilihan bahasa per track.
</details>

<details>
<summary><strong>Di mana source code dan kontak developer?</strong></summary>

Source code ada di [github.com/foxxyoffc/LightCode](https://github.com/foxxyoffc/LightCode). Kontak lengkap ada di bagian [Kontak](#-kontak).
</details>

## 📄 Lisensi dan Aset

- **Manrope** dan **JetBrains Mono** digunakan di bawah **SIL Open Font License 1.1**. Teks lisensi ada di folder [`licenses/`](licenses/).
- Branding, kurikulum, dan konten LightCode dibuat untuk proyek ini. © 2026 **Foxxy Offc**.
- Repo ini belum menyertakan file `LICENSE` untuk kode aplikasi. Untuk penggunaan ulang, distribusi, atau kerja sama komersial, hubungi owner terlebih dahulu.

<details>
<summary><strong>🇬🇧 English summary</strong></summary>

**LightCode** is a native Android learning and gamification app built with Kotlin and Jetpack Compose. It is local-first and offline-capable: 10 learning tracks × 30 levels, interactive lessons, rubric-scored projects, academic and practical exams, a sandboxed MiniScript playground, five simulated Cyber Security Labs, a 15-question Logic Challenge, quests, 23 achievements, per-track titles, a device-only leaderboard, and local reminders.

The app stores data with Room and DataStore. Passwords and recovery codes are hashed with PBKDF2. This build ships without backend credentials and does not claim remote auth, cross-device sync, or a global leaderboard. Supabase can be configured optionally for developer-role verification and future sync.

- **Package:** `com.foxxy.lightcode`
- **Version:** `1.0.0` debug
- **Minimum Android:** 8.0 (API 26)
- **Target:** Android 15 (API 35), compileSdk 36
- **Developer / Owner:** Foxxy Offc — [@foxxyoffc](https://github.com/foxxyoffc)
- **Contact:** [mzakifarel@gmail.com](mailto:mzakifarel@gmail.com) · [WhatsApp](https://wa.me/6281997149736) · [Website](https://foxxynime.my.id)

</details>

<img src="assets/divider.svg" alt="" width="100%" />

<p align="center">
  <img src="assets/footer.svg" alt="LightCode animated footer" width="100%" />
</p>

<p align="center">
  <sub> Dibuat dengan ❤️ oleh <strong>Foxxy Offc</strong> · LightCode v1.0.0 · Native Android · Offline-first </sub>
</p>
