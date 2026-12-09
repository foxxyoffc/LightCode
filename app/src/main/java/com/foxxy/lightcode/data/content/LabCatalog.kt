package com.foxxy.lightcode.data.content

import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.domain.model.CyberLab
import com.foxxy.lightcode.domain.model.Difficulty

/**
 * Fully simulated, offline security labs. Nothing here touches a real network
 * or a real target. Flags are synthetic and exist only inside this app.
 */
object LabCatalog {

    val all: List<CyberLab> = listOf(
        CyberLab(
            id = "log_bruteforce",
            title = LText("Jejak di Log Akses", "Traces in the Access Log"),
            story = LText(
                "Kamu menjadi analis jaga malam di NusaCloud. Sebuah layanan internal melaporkan lonjakan percobaan login. Kamu menerima salinan log akses dan diminta menemukan alamat IP yang paling mencurigakan.",
                "You are the night-shift analyst at NusaCloud. An internal service reports a spike in login attempts. You receive a copy of the access log and must identify the most suspicious IP address.",
            ),
            objective = LText(
                "Temukan IP dengan percobaan login gagal berulang, lalu submit flag berbentuk LC{BRUTE_FORCE_IP}.",
                "Find the IP with repeated failed logins, then submit a flag in the form LC{BRUTE_FORCE_IP}.",
            ),
            difficulty = Difficulty.BEGINNER,
            minutes = 8,
            flag = "LC{BRUTE_FORCE_10_0_0_7}",
            explanation = LText(
                "IP 10.0.0.7 muncul berkali-kali dengan status 401 dalam waktu singkat, lalu mencoba beberapa akun. Pola ini konsisten dengan credential stuffing atau brute force. Tindakan berikutnya adalah rate limiting, pemantauan, dan pemeriksaan apakah ada login yang berhasil.",
                "IP 10.0.0.7 appears repeatedly with 401 status in a short window, then tries several accounts. This pattern is consistent with credential stuffing or brute force. Next steps are rate limiting, monitoring, and checking whether any login succeeded.",
            ),
            hints = listOf(
                LText("Mulai dengan `ls`, lalu baca README.txt.", "Start with `ls`, then read README.txt."),
                LText("Gunakan `cat access.log` atau `grep 401 access.log`.", "Use `cat access.log` or `grep 401 access.log`."),
                LText("Hitung IP yang paling sering muncul pada baris 401.", "Count the IP that appears most often on 401 lines."),
            ),
            files = mapOf(
                "README.txt" to """
                    NusaCloud - Latihan Analisis Log
                    ================================
                    Tujuan: temukan IP yang melakukan percobaan login gagal berulang.
                    Flag: LC{BRUTE_FORCE_IP_TANPA_TITIK_DIGANTI_UNDERSCORE}
                    Contoh format: LC{BRUTE_FORCE_10_0_0_7}

                    Perintah: ls, cat <file>, grep <pola> <file>, curl <path>, hint, submit <flag>
                    Semua data sintetis. Tidak ada jaringan nyata.
                """.trimIndent(),
                "access.log" to """
                    10.0.0.7 - - [12/Mar/2026:01:02:11] "POST /login" 401 214
                    10.0.0.7 - - [12/Mar/2026:01:02:13] "POST /login" 401 214
                    10.0.0.7 - - [12/Mar/2026:01:02:15] "POST /login" 401 214
                    10.0.0.12 - - [12/Mar/2026:01:03:02] "GET /health" 200 19
                    10.0.0.7 - - [12/Mar/2026:01:03:20] "POST /login" 401 214
                    10.0.0.7 - - [12/Mar/2026:01:03:22] "POST /login" 401 214
                    10.0.0.19 - - [12/Mar/2026:01:04:01] "GET /dashboard" 200 8842
                    10.0.0.7 - - [12/Mar/2026:01:04:40] "POST /login" 401 214
                    10.0.0.7 - - [12/Mar/2026:01:05:11] "POST /login" 200 3921
                    10.0.0.7 - - [12/Mar/2026:01:05:44] "GET /admin" 403 122
                """.trimIndent(),
                "notes.txt" to """
                    Catatan shift:
                    - Lonjakan dimulai sekitar 01:02.
                    - Banyak percobaan memakai username berbeda.
                    - Ada satu respons 200 setelah rentetan 401. Perlu ditindaklanjuti.
                """.trimIndent(),
            ),
            endpoints = mapOf(
                "/health" to "status: ok\nuptime: 42 days",
                "/admin" to "403 Forbidden\nAnda tidak memiliki izin.",
            ),
            terminalWelcome = "NusaCloud secure shell (simulasi). Ketik `help` untuk melihat perintah.",
            score = 100,
        ),
        CyberLab(
            id = "env_exposure",
            title = LText("Rahasia yang Terbuka", "The Exposed Secret"),
            story = LText(
                "Sebuah endpoint statis tidak sengaja menyajikan file konfigurasi. Kamu diminta memastikan apakah ada rahasia yang bocor dan memberi rekomendasi perbaikan.",
                "A static endpoint accidentally serves a configuration file. You are asked to confirm whether secrets leaked and recommend a fix.",
            ),
            objective = LText(
                "Temukan file konfigurasi yang terbuka dan submit flag LC{ENV_FILE_EXPOSED}.",
                "Find the exposed configuration file and submit the flag LC{ENV_FILE_EXPOSED}.",
            ),
            difficulty = Difficulty.BEGINNER,
            minutes = 7,
            flag = "LC{ENV_FILE_EXPOSED}",
            explanation = LText(
                "File .env berisi kredensial dan tidak boleh dapat diakses publik. Perbaikannya: blokir akses ke dotfile, pindahkan rahasia ke secret manager, rotasi kredensial yang bocor, dan tambahkan pemeriksaan deployment. Jangan menyalin nilai rahasia ke tiket atau log.",
                "A .env file contains credentials and must never be publicly accessible. Fix by blocking dotfiles, moving secrets to a secret manager, rotating leaked credentials, and adding deployment checks. Never copy secret values into tickets or logs.",
            ),
            hints = listOf(
                LText("Coba `ls -a` untuk melihat file tersembunyi.", "Try `ls -a` to see hidden files."),
                LText("Periksa `/.env` melalui `curl /.env`.", "Check `/.env` with `curl /.env`."),
                LText("Jangan menyebarkan nilai rahasia; cukup buktikan filenya terbuka.", "Do not spread secret values; prove the file is exposed."),
            ),
            files = mapOf(
                "README.txt" to """
                    Latihan: Paparan Konfigurasi
                    ===========================
                    Ada laporan bahwa server statis menyajikan file yang seharusnya tidak publik.
                    Tugasmu: buktikan paparan dan submit flag LC{ENV_FILE_EXPOSED}.
                    Nilai di dalam file adalah data sintetis.
                """.trimIndent(),
                ".env" to """
                    APP_ENV=production
                    DB_HOST=db.internal.nusacloud.example
                    DB_USER=app_reader
                    DB_PASSWORD=SYNTHETIC_ONLY_do_not_use
                    PAYMENT_API_KEY=sk_demo_synthetic_123
                    SESSION_SECRET=synthetic_session_secret
                """.trimIndent(),
                "server.conf" to """
                    root /var/www/public
                    autoindex off
                    # TODO: blokir dotfile sebelum production
                """.trimIndent(),
            ),
            endpoints = mapOf(
                "/" to "NusaCloud static site\n200 OK",
                "/.env" to """
                    APP_ENV=production
                    DB_PASSWORD=SYNTHETIC_ONLY_do_not_use
                    PAYMENT_API_KEY=sk_demo_synthetic_123
                """.trimIndent(),
                "/server.conf" to "403 Forbidden",
            ),
            terminalWelcome = "Static web shell (simulasi). Ketik `help` untuk melihat perintah.",
            score = 100,
        ),
        CyberLab(
            id = "sql_injection",
            title = LText("Pintu Masuk yang Salah", "The Wrong Door"),
            story = LText(
                "Tim support menemukan akun yang bisa masuk tanpa password yang benar. Log autentikasi menunjukkan input aneh pada formulir login. Analisis bukti dan tentukan jenis serangan yang paling mungkin.",
                "The support team found an account that could sign in without the correct password. Authentication logs show unusual input in the login form. Analyze the evidence and identify the most likely attack type.",
            ),
            objective = LText(
                "Identifikasi pola serangan pada log dan submit flag LC{SQL_INJECTION_LOGIN}.",
                "Identify the attack pattern in the log and submit the flag LC{SQL_INJECTION_LOGIN}.",
            ),
            difficulty = Difficulty.INTERMEDIATE,
            minutes = 10,
            flag = "LC{SQL_INJECTION_LOGIN}",
            explanation = LText(
                "Input `' OR '1'='1` adalah upaya SQL injection yang memanfaatkan query yang tidak memakai parameter. Perbaikan: gunakan prepared statement/parameterized query, validasi input, batasi hak akses database, dan audit query. Jangan hanya memfilter karakter; parameterisasi adalah pertahanan utama.",
                "The input `' OR '1'='1` is a SQL injection attempt exploiting a query without parameters. Fix by using prepared statements/parameterized queries, validating input, limiting database privileges, and auditing queries. Do not only filter characters; parameterization is the primary defense.",
            ),
            hints = listOf(
                LText("Baca auth.log dan cari input yang tidak wajar.", "Read auth.log and look for unusual input."),
                LText("Perhatikan tanda kutip dan kondisi OR yang selalu benar.", "Notice the quote and an OR condition that is always true."),
                LText("Gunakan `grep OR auth.log`.", "Use `grep OR auth.log`."),
            ),
            files = mapOf(
                "README.txt" to """
                    Latihan: Investigasi Autentikasi
                    ================================
                    Ada laporan login tidak sah. Periksa auth.log.
                    Flag: LC{SQL_INJECTION_LOGIN}
                """.trimIndent(),
                "auth.log" to """
                    2026-03-12T02:11:04Z user=admin ip=10.0.0.31 input="admin" result=FAIL reason=bad_password
                    2026-03-12T02:11:31Z user=admin ip=10.0.0.31 input="admin' OR '1'='1" result=SUCCESS query="SELECT * FROM users WHERE username='admin' OR '1'='1'"
                    2026-03-12T02:12:02Z user=admin ip=10.0.0.31 action=view_audit result=SUCCESS
                    2026-03-12T02:12:40Z user=admin ip=10.0.0.31 action=export_users result=SUCCESS
                """.trimIndent(),
                "fix_notes.txt" to """
                    Kandidat perbaikan:
                    A. Ganti nama tabel
                    B. Gunakan parameterized query + least privilege
                    C. Sembunyikan halaman login
                    D. Hapus semua log
                """.trimIndent(),
            ),
            endpoints = mapOf(
                "/login" to "POST /login\nForm: username, password",
                "/audit" to "403 Forbidden untuk sesi saat ini",
            ),
            terminalWelcome = "Incident shell (simulasi). Ketik `help` untuk melihat perintah.",
            score = 100,
        ),
        CyberLab(
            id = "phishing_header",
            title = LText("Email yang Berpura-pura", "The Pretending Email"),
            story = LText(
                "Seorang karyawan menerima email yang tampak berasal dari tim keamanan. Email meminta verifikasi akun melalui tautan eksternal. Kamu diminta memeriksa header dan menentukan indikator phishing.",
                "An employee received an email that appears to come from the security team. It asks for account verification through an external link. You are asked to inspect the headers and identify phishing indicators.",
            ),
            objective = LText(
                "Temukan ketidaksesuaian header utama dan submit flag LC{REPLY_TO_MISMATCH}.",
                "Find the main header mismatch and submit the flag LC{REPLY_TO_MISMATCH}.",
            ),
            difficulty = Difficulty.INTERMEDIATE,
            minutes = 9,
            flag = "LC{REPLY_TO_MISMATCH}",
            explanation = LText(
                "Alamat Reply-To berbeda dari domain pengirim dan mengarah ke domain eksternal. Tautan juga memakai domain yang menyerupai brand. Tindakan: jangan klik, laporkan ke tim keamanan, periksa autentikasi SPF/DKIM/DMARC, dan verifikasi melalui kanal resmi.",
                "The Reply-To address differs from the sender domain and points to an external domain. The link also uses a lookalike brand domain. Actions: do not click, report to security, check SPF/DKIM/DMARC authentication, and verify through an official channel.",
            ),
            hints = listOf(
                LText("Baca email.eml dan bandingkan From dengan Reply-To.", "Read email.eml and compare From with Reply-To."),
                LText("Periksa juga domain pada tautan.", "Also check the link domain."),
                LText("Gunakan `grep Reply-To email.eml`.", "Use `grep Reply-To email.eml`."),
            ),
            files = mapOf(
                "README.txt" to """
                    Latihan: Analisis Email
                    =======================
                    Periksa email.eml. Cari indikator phishing yang paling jelas.
                    Flag: LC{REPLY_TO_MISMATCH}
                """.trimIndent(),
                "email.eml" to """
                    From: "LightCode Security" <security@lightcode-support.example>
                    To: employee@nusacloud.example
                    Reply-To: helpdesk@lightcode-verify.example
                    Subject: [ACTION REQUIRED] Verifikasi akun dalam 24 jam
                    Date: Thu, 12 Mar 2026 03:14:00 +0000
                    Authentication-Results: spf=softfail dkim=none dmarc=fail

                    Tim Keamanan LightCode mendeteksi aktivitas mencurigakan.
                    Verifikasi akun Anda sekarang:
                    https://lightcode-verify.example/login?token=SYNTHETIC

                    Jika tidak, akun akan dinonaktifkan.
                """.trimIndent(),
                "indicators.txt" to """
                    - Pengirim memakai domain lookalike.
                    - Ada tekanan waktu 24 jam.
                    - Tautan mengarah ke domain eksternal.
                    - Header autentikasi email tidak lulus.
                """.trimIndent(),
            ),
            endpoints = mapOf(
                "/login" to "Halaman verifikasi sintetis. Jangan memasukkan kredensial nyata.",
            ),
            terminalWelcome = "Mail analysis shell (simulasi). Ketik `help` untuk melihat perintah.",
            score = 100,
        ),
        CyberLab(
            id = "least_privilege",
            title = LText("Kunci yang Terlalu Besar", "The Key That Is Too Large"),
            story = LText(
                "Sebuah layanan memiliki izin baca ke seluruh bucket penyimpanan, termasuk data pelanggan. Tim meminta audit kebijakan akses dan rekomendasi perbaikan.",
                "A service has read access to every storage bucket, including customer data. The team requests an access policy audit and remediation recommendation.",
            ),
            objective = LText(
                "Temukan masalah utama pada policy.json dan submit flag LC{LEAST_PRIVILEGE_REQUIRED}.",
                "Find the main issue in policy.json and submit the flag LC{LEAST_PRIVILEGE_REQUIRED}.",
            ),
            difficulty = Difficulty.ADVANCED,
            minutes = 12,
            flag = "LC{LEAST_PRIVILEGE_REQUIRED}",
            explanation = LText(
                "Policy memberi aksi dan resource wildcard, sehingga layanan dapat membaca seluruh bucket. Prinsip least privilege menuntut izin minimum: batasi aksi ke objek yang dibutuhkan, batasi resource ke bucket tertentu, dan tinjau akses secara berkala. Wildcard pada produksi adalah sinyal risiko tinggi.",
                "The policy grants wildcard actions and resources, letting the service read every bucket. Least privilege requires minimum permissions: restrict actions to what is needed, restrict resources to specific buckets, and review access regularly. Wildcards in production are a high-risk signal.",
            ),
            hints = listOf(
                LText("Baca policy.json dan cari tanda bintang.", "Read policy.json and look for asterisks."),
                LText("Bandingkan izin yang diminta dengan kebutuhan layanan.", "Compare requested permissions with the service's needs."),
                LText("Gunakan `grep '*' policy.json`.", "Use `grep '*' policy.json`."),
            ),
            files = mapOf(
                "README.txt" to """
                    Latihan: Audit IAM
                    ==================
                    Layanan `reporting-service` hanya perlu membaca bucket `reports-public`.
                    Audit policy.json dan submit flag LC{PRINSIP_KEAMANAN_YANG_DILANGGAR}.
                """.trimIndent(),
                "policy.json" to """
                    {
                      "Version": "2026-01-01",
                      "Statement": [
                        {
                          "Effect": "Allow",
                          "Action": "*",
                          "Resource": "*"
                        }
                      ]
                    }
                """.trimIndent(),
                "service.txt" to """
                    Name: reporting-service
                    Needs: read objects in bucket reports-public
                    Runs: nightly at 02:00 UTC
                """.trimIndent(),
            ),
            endpoints = mapOf(
                "/buckets" to "reports-public\ncustomer-backups\ninternal-audit",
            ),
            terminalWelcome = "Cloud audit shell (simulasi). Ketik `help` untuk melihat perintah.",
            score = 100,
        ),
    )

    fun byId(id: String): CyberLab? = all.firstOrNull { it.id == id }
}
