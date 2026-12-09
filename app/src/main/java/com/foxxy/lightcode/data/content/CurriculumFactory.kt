package com.foxxy.lightcode.data.content

import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.domain.model.AcademicExam
import com.foxxy.lightcode.domain.model.CourseLanguage
import com.foxxy.lightcode.domain.model.Exercise
import com.foxxy.lightcode.domain.model.LearningLevel
import com.foxxy.lightcode.domain.model.LearningTier
import com.foxxy.lightcode.domain.model.LearningTrack
import com.foxxy.lightcode.domain.model.LessonSection
import com.foxxy.lightcode.domain.model.PracticalExam
import com.foxxy.lightcode.domain.model.ProjectDeliverable
import com.foxxy.lightcode.domain.model.ProjectTask
import com.foxxy.lightcode.domain.model.RubricCriterion
import com.foxxy.lightcode.domain.model.TrackTitle
import com.foxxy.lightcode.domain.model.LanguageKind
import java.util.concurrent.ConcurrentHashMap

/**
 * Builds the full 30-level curriculum for a track and language.
 *
 * Level numbers follow the product contract:
 * 1-5 foundation, 6-10 language basics, 11-15 advanced topics,
 * 16-20 evaluation and cases, 21-30 guided projects.
 */
object CurriculumFactory {

    private val cache = ConcurrentHashMap<String, LearningTrack>()

    fun trackIds(): List<String> = TrackSpecData.tracks.map { it.id }

    fun specExists(trackId: String): Boolean = TrackSpecData.tracks.any { it.id == trackId }

    fun languages(trackId: String): List<CourseLanguage> {
        val spec = TrackSpecData.tracks.firstOrNull { it.id == trackId } ?: return emptyList()
        return spec.languages.map {
            CourseLanguage(it.id, it.name, it.kind, it.isDefault)
        }
    }

    fun defaultLanguageId(trackId: String): String =
        languages(trackId).firstOrNull { it.isDefault }?.id
            ?: languages(trackId).firstOrNull()?.id
            ?: "python"

    fun allTracks(): List<LearningTrack> = TrackSpecData.tracks.mapNotNull { spec ->
        track(spec.id, defaultLanguageId(spec.id))
    }

    fun track(trackId: String, languageId: String): LearningTrack? {
        val spec = TrackSpecData.tracks.firstOrNull { it.id == trackId } ?: return null
        val language = spec.languages.firstOrNull { it.id == languageId }
            ?: spec.languages.firstOrNull { it.isDefault }
            ?: spec.languages.firstOrNull()
            ?: return null
        return cache.getOrPut("${spec.id}:${language.id}") { buildTrack(spec, language) }
    }

    private fun buildTrack(spec: TrackSpec, language: LanguageSpec): LearningTrack {
        val languageModel = CourseLanguage(language.id, language.name, language.kind, language.isDefault)
        val levels = buildLevels(spec, languageModel)
        val advancedQuizzes = levels.filter { it.number in 11..15 }
            .mapNotNull { it.exercises.firstOrNull() }
        val evaluationQuestions = levels.filter { it.number in 16..20 }
            .flatMap { it.exercises }
            .distinctBy { it.prompt.id }
        val academicQuestions = (advancedQuizzes + evaluationQuestions)
            .distinctBy { it.prompt.id }
            .take(15)
        val titles = spec.titles.map {
            TrackTitle(
                id = it.id,
                trackId = spec.id,
                name = LText(it.nameId, it.nameEn),
                description = LText(it.descriptionId, it.descriptionEn),
                levelRequired = it.levelRequired,
                tierOrder = it.tierOrder,
                emblemStyle = it.emblemStyle,
            )
        }
        val practical = PracticalExam(
            prompt = LText(spec.practical.promptId, spec.practical.promptEn),
            starterCode = spec.practical.starterCode,
            isCode = spec.practical.isCode,
            rubric = spec.practical.criteria.mapIndexed { index, criterion ->
                RubricCriterion(
                    id = "${spec.id}.practical.${index + 1}",
                    label = LText(criterion.labelId, criterion.labelEn),
                    keywords = criterion.keywords,
                    weight = criterion.weight,
                )
            },
            passScore = 80,
        )
        return LearningTrack(
            id = spec.id,
            name = LText(spec.nameId, spec.nameEn),
            description = LText(spec.descriptionId, spec.descriptionEn),
            tagline = LText(spec.taglineId, spec.taglineEn),
            icon = spec.icon,
            difficulty = spec.difficulty,
            estimatedHours = spec.estimatedHours,
            languages = spec.languages.map { CourseLanguage(it.id, it.name, it.kind, it.isDefault) },
            titles = titles,
            levels = levels,
            academicExam = AcademicExam(academicQuestions, passScore = 80),
            practicalExam = practical,
            colorStart = spec.colorStart,
            colorEnd = spec.colorEnd,
            masterTitleId = titles.lastOrNull()?.id ?: "${spec.id}.master",
        )
    }

    private fun buildLevels(spec: TrackSpec, language: CourseLanguage): List<LearningLevel> {
        val levels = mutableListOf<LearningLevel>()
        levels += foundationLevels(spec)
        levels += basicLevels(spec, language)
        levels += advancedLevels(spec, language)
        levels += evaluationLevels(spec, language, levels)
        levels += projectLevels(spec)
        return levels.sortedBy { it.number }
    }

    // ------------------------------------------------------------------
    // Foundation: 1-5
    // ------------------------------------------------------------------

    private fun foundationLevels(spec: TrackSpec): List<LearningLevel> {
        val contextId = spec.contextId
        val contextEn = spec.contextEn
        return listOf(
            level(
                spec = spec,
                number = 1,
                title = LText("Berpikir seperti problem solver", "Think like a problem solver"),
                summary = LText(
                    "Belajar memecah masalah menjadi langkah kecil yang bisa diuji sebelum menulis kode.",
                    "Learn to break a problem into small, testable steps before writing code.",
                ),
                objective = LText(
                    "Kamu bisa menjelaskan masalah, input, output, dan batasannya.",
                    "You can explain a problem, its inputs, outputs, and constraints.",
                ),
                sections = listOf(
                    section(
                        "Mulai dari masalah, bukan kode", "Start with the problem, not the code",
                        "Ketika membangun $contextId, langkah pertama bukan membuka editor. Tulis dulu apa yang diminta, siapa penggunanya, dan apa yang dianggap berhasil. Masalah yang jelas membuat solusi lebih kecil dan lebih mudah diuji.",
                        "When building $contextEn, the first step is not opening the editor. Write down what is needed, who uses it, and what counts as success. A clear problem makes the solution smaller and easier to test.",
                    ),
                    section(
                        "Input, proses, output", "Input, process, output",
                        "Setiap fitur bisa dibaca sebagai input, proses, dan output. Contoh: input berupa data tugas, proses mengurutkan prioritas, output berupa daftar tugas hari ini. Jika salah satu bagian kabur, tanyakan sebelum menebak.",
                        "Every feature can be read as input, process, and output. Example: input is task data, the process sorts priorities, and output is today's task list. If one part is vague, ask before guessing.",
                        code = CodeSnippetFactory.foundation(CodeSnippetFactory.Concept.ALGORITHM),
                    ),
                    section(
                        "Uji dengan contoh kecil", "Test with a small example",
                        "Sebelum membangun seluruh fitur, uji satu contoh kecil secara manual. Jika logika gagal pada tiga data, ia akan gagal pada tiga ribu data. Contoh kecil adalah alat berpikir, bukan pekerjaan tambahan.",
                        "Before building the whole feature, test one small example by hand. If the logic fails on three items, it will fail on three thousand. A small example is a thinking tool, not extra work.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Apa langkah paling tepat saat menerima masalah baru?", "What is the best first step when receiving a new problem?",
                        listOf(
                            "Menulis semua kode secepat mungkin",
                            "Menjelaskan input, output, dan batasan masalah",
                            "Menambah sebanyak mungkin library",
                            "Mengabaikan pengguna agar desain lebih cepat",
                        ),
                        listOf(
                            "Write all the code as fast as possible",
                            "Clarify inputs, outputs, and constraints",
                            "Add as many libraries as possible",
                            "Ignore users so design is faster",
                        ),
                        1,
                        "Masalah yang jelas lebih berharga daripada kode cepat yang menyelesaikan masalah yang salah.",
                        "A clear problem is more valuable than fast code solving the wrong problem.",
                        "Tanyakan: apa yang masuk, apa yang keluar, dan apa batasannya?",
                        "Ask: what goes in, what comes out, and what are the constraints?",
                    ),
                    exercise(
                        "Mengapa contoh kecil penting sebelum implementasi?", "Why is a small example important before implementation?",
                        listOf(
                            "Agar kode terlihat lebih panjang",
                            "Untuk menemukan kesalahan logika lebih awal",
                            "Supaya tidak perlu menulis pengujian",
                            "Agar aplikasi berjalan tanpa data",
                        ),
                        listOf(
                            "To make the code look longer",
                            "To find logic errors earlier",
                            "So tests are unnecessary",
                            "So the app runs without data",
                        ),
                        1,
                        "Contoh kecil mempercepat umpan balik. Kesalahan logika paling murah diperbaiki sebelum menyebar ke seluruh sistem.",
                        "Small examples shorten feedback. Logic errors are cheapest to fix before they spread through the system.",
                        "Pikirkan biaya memperbaiki kesalahan di awal versus di akhir.",
                        "Think about the cost of fixing a mistake early versus late.",
                    ),
                ),
                xp = 20,
                minutes = 12,
            ),
            level(
                spec = spec,
                number = 2,
                title = LText("Algoritma & pseudocode", "Algorithms & pseudocode"),
                summary = LText(
                    "Menyusun urutan langkah yang jelas, berhenti, dan menghasilkan output yang benar.",
                    "Design a clear, finite sequence of steps that produces the correct output.",
                ),
                objective = LText(
                    "Kamu bisa menulis pseudocode untuk tugas sederhana dan memeriksa urutannya.",
                    "You can write pseudocode for a simple task and check its order.",
                ),
                sections = listOf(
                    section(
                        "Algoritma adalah resep", "An algorithm is a recipe",
                        "Algoritma punya input, langkah yang terbatas, keputusan, dan output. Resep yang baik tidak menyembunyikan langkah penting. Jika dua orang mengikuti pseudocode yang sama dan mendapat hasil berbeda, ada langkah yang belum jelas.",
                        "An algorithm has inputs, finite steps, decisions, and outputs. A good recipe hides no essential step. If two people follow the same pseudocode and get different results, a step is unclear.",
                    ),
                    section(
                        "Tiga struktur dasar", "Three basic structures",
                        "Hampir semua algoritma dibangun dari urutan, percabangan, dan perulangan. Urutan menjalankan langkah berurutan; percabangan memilih; perulangan mengulang selama kondisi benar. Kuasai tiga struktur ini sebelum mengejar trik yang rumit.",
                        "Almost every algorithm is built from sequence, selection, and iteration. Sequence runs steps in order; selection chooses; iteration repeats while a condition holds. Master these three before chasing complex tricks.",
                        code = CodeSnippetFactory.foundation(CodeSnippetFactory.Concept.LOOP),
                    ),
                    section(
                        "Berhenti dan hasilkan", "Terminate and produce",
                        "Setiap perulangan harus punya alasan untuk berhenti. Setiap fungsi harus punya output yang jelas. Algoritma yang benar tetapi tidak pernah berhenti bukan solusi; ia hanya program yang menunggu untuk macet.",
                        "Every loop needs a reason to stop. Every function needs a clear output. A correct algorithm that never terminates is not a solution; it is a program waiting to freeze.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Struktur apa yang dipakai untuk mengulang langkah selama kondisi benar?", "Which structure repeats steps while a condition is true?",
                        listOf("Urutan", "Percabangan", "Perulangan", "Komentar"),
                        listOf("Sequence", "Selection", "Iteration", "Comment"),
                        2,
                        "Perulangan (iteration/loop) mengulang blok selama kondisi masih terpenuhi.",
                        "Iteration (a loop) repeats a block while the condition remains true.",
                        "Cari kata 'selama' atau 'while'.",
                        "Look for the word 'while'.",
                    ),
                    exercise(
                        "Apa risiko perulangan tanpa kondisi berhenti?", "What is the risk of a loop without a stopping condition?",
                        listOf(
                            "Program berhenti terlalu cepat",
                            "Program berjalan tanpa henti dan menghabiskan resource",
                            "Kode menjadi lebih mudah dibaca",
                            "Output selalu benar",
                        ),
                        listOf(
                            "The program stops too early",
                            "The program runs forever and consumes resources",
                            "The code becomes easier to read",
                            "The output is always correct",
                        ),
                        1,
                        "Perulangan tanpa kondisi berhenti dapat menyebabkan hang atau kehabisan memori.",
                        "A loop without a stopping condition can hang or exhaust memory.",
                        "Bayangkan loop yang terus mengulang tanpa pernah bernilai false.",
                        "Imagine a loop that never becomes false.",
                    ),
                ),
                xp = 22,
                minutes = 14,
            ),
            level(
                spec = spec,
                number = 3,
                title = LText("Pola, abstraksi & dekomposisi", "Patterns, abstraction & decomposition"),
                summary = LText(
                    "Melihat kesamaan, menyembunyikan detail yang tidak perlu, dan memecah masalah besar.",
                    "Spot similarities, hide unnecessary detail, and split large problems.",
                ),
                objective = LText(
                    "Kamu bisa memecah fitur besar menjadi bagian yang lebih kecil dan saling jelas.",
                    "You can split a large feature into smaller, clearly related parts.",
                ),
                sections = listOf(
                    section(
                        "Dekomposisi", "Decomposition",
                        "Fitur besar seperti autentikasi bisa dipecah menjadi validasi input, penyimpanan akun, pembuatan sesi, dan pesan error. Setiap bagian punya tanggung jawab yang bisa diuji sendiri. Memecah masalah bukan menambah pekerjaan; ia membuat pekerjaan bisa diselesaikan.",
                        "A large feature like authentication can be split into input validation, account storage, session creation, and error messages. Each part has a responsibility that can be tested alone. Decomposition is not extra work; it makes work finishable.",
                    ),
                    section(
                        "Abstraksi yang sehat", "Healthy abstraction",
                        "Abstraksi menyembunyikan detail di balik nama yang jelas. Fungsi `simpanProgres` boleh menyembunyikan detail database, tetapi pemanggilnya harus tetap tahu apa yang dijamin dan apa yang bisa gagal. Abstraksi yang buruk menyembunyikan terlalu banyak atau memberi janji palsu.",
                        "Abstraction hides detail behind a clear name. A `saveProgress` function may hide database details, but callers must still know what is guaranteed and what can fail. Bad abstraction hides too much or makes false promises.",
                    ),
                    section(
                        "Pola berulang", "Repeated patterns",
                        "Jika kamu menyalin blok yang sama tiga kali, itu tanda ada konsep yang belum diberi nama. Ekstrak hanya ketika polanya benar-benar sama. Terlalu cepat mengabstraksi menghasilkan lapisan yang sulit dipahami.",
                        "If you copy the same block three times, a concept is waiting for a name. Extract only when the pattern is truly the same. Abstracting too early creates layers that are hard to understand.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Kapan sebaiknya kamu mengekstrak fungsi bersama?", "When should you extract a shared function?",
                        listOf(
                            "Setelah blok yang sama muncul beberapa kali dan tujuannya jelas",
                            "Sebelum menulis kode pertama",
                            "Setiap kali ada dua baris yang mirip",
                            "Hanya ketika file sudah sangat besar",
                        ),
                        listOf(
                            "After the same block appears several times with a clear purpose",
                            "Before writing the first line",
                            "Whenever two lines look similar",
                            "Only when the file is very large",
                        ),
                        0,
                        "Pola yang berulang dan stabil adalah sinyal yang lebih aman untuk abstraksi.",
                        "A repeated, stable pattern is a safer signal for abstraction.",
                        "Abstraksi yang baik mengurangi duplikasi tanpa mengaburkan makna.",
                        "Good abstraction reduces duplication without blurring meaning.",
                    ),
                    exercise(
                        "Apa manfaat utama dekomposisi?", "What is the main benefit of decomposition?",
                        listOf(
                            "Membuat file lebih banyak",
                            "Membuat setiap bagian bisa dipahami dan diuji sendiri",
                            "Menghindari semua bug",
                            "Menghilangkan kebutuhan dokumentasi",
                        ),
                        listOf(
                            "Creating more files",
                            "Making each part understandable and testable on its own",
                            "Avoiding every bug",
                            "Removing the need for documentation",
                        ),
                        1,
                        "Bagian yang lebih kecil punya ruang masalah yang lebih sempit sehingga lebih mudah diverifikasi.",
                        "Smaller parts have a narrower problem space, making them easier to verify.",
                        "Pikirkan cara menemukan kesalahan di satu bagian tanpa membaca semuanya.",
                        "Think about finding a fault in one part without reading everything.",
                    ),
                ),
                xp = 24,
                minutes = 15,
            ),
            level(
                spec = spec,
                number = 4,
                title = LText("Logika kondisi & edge case", "Conditional logic & edge cases"),
                summary = LText(
                    "Membuat keputusan yang benar untuk input normal, kosong, ekstrem, dan tidak valid.",
                    "Make correct decisions for normal, empty, extreme, and invalid inputs.",
                ),
                objective = LText(
                    "Kamu bisa menulis kondisi yang lengkap dan menyebutkan edge case penting.",
                    "You can write complete conditions and name important edge cases.",
                ),
                sections = listOf(
                    section(
                        "Kondisi harus saling jelas", "Conditions must be clear",
                        "Rangkaian `if` yang tumpang tindih membuat perilaku sulit diprediksi. Tentukan urutan prioritas dan pastikan setiap cabang punya hasil yang disengaja. Untuk keputusan penting, tulis tabel input dan output sebelum kode.",
                        "Overlapping `if` statements make behavior hard to predict. Define priority order and make every branch intentional. For important decisions, write an input/output table before coding.",
                        code = CodeSnippetFactory.foundation(CodeSnippetFactory.Concept.CONDITION),
                    ),
                    section(
                        "Edge case", "Edge cases",
                        "Data kosong, angka nol, teks sangat panjang, koneksi putus, dan pengguna menekan tombol dua kali adalah contoh edge case. Edge case bukan kasus langka yang bisa diabaikan; ia sering menjadi sumber crash dan data ganda.",
                        "Empty data, zero, very long text, lost connections, and double taps are edge cases. They are not rare cases to ignore; they often cause crashes and duplicate data.",
                    ),
                    section(
                        "Validasi di batas sistem", "Validate at system boundaries",
                        "Validasi input di titik masuk, bukan di tengah logika bisnis. Dengan begitu aturan yang sama berlaku untuk UI, API, dan pengujian. Pesan error harus menjelaskan apa yang salah dan bagaimana memperbaikinya.",
                        "Validate input at entry points, not in the middle of business logic. Then the same rules apply to UI, API, and tests. Error messages should explain what is wrong and how to fix it.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Manakah yang termasuk edge case penting?", "Which is an important edge case?",
                        listOf(
                            "Input normal dengan satu item",
                            "Daftar kosong saat menghitung rata-rata",
                            "Warna tombol utama",
                            "Nama variabel yang panjang",
                        ),
                        listOf(
                            "A normal input with one item",
                            "An empty list when calculating an average",
                            "The primary button color",
                            "A long variable name",
                        ),
                        1,
                        "Rata-rata dari daftar kosong tidak terdefinisi dan harus ditangani secara eksplisit.",
                        "The average of an empty list is undefined and must be handled explicitly.",
                        "Cari input yang membuat operasi matematika atau akses data gagal.",
                        "Find an input that breaks math or data access.",
                    ),
                    exercise(
                        "Di mana validasi input sebaiknya dilakukan?", "Where should input validation happen?",
                        listOf(
                            "Di titik masuk sistem sebelum logika bisnis",
                            "Hanya di tampilan",
                            "Setelah data disimpan",
                            "Tidak perlu jika UI sudah rapi",
                        ),
                        listOf(
                            "At system entry points before business logic",
                            "Only in the UI",
                            "After data is saved",
                            "Not needed if the UI looks clean",
                        ),
                        0,
                        "Validasi di batas sistem memastikan semua jalur masuk memakai aturan yang sama.",
                        "Validation at system boundaries ensures every entry path uses the same rules.",
                        "Pikirkan UI, API, dan impor data sebagai pintu masuk.",
                        "Think of UI, API, and data import as entry doors.",
                    ),
                ),
                xp = 26,
                minutes = 16,
            ),
            level(
                spec = spec,
                number = 5,
                title = LText("Perulangan, efisiensi & debugging awal", "Loops, efficiency & first debugging"),
                summary = LText(
                    "Mengulang pekerjaan dengan aman, mengenali biaya operasi, dan menemukan kesalahan secara sistematis.",
                    "Repeat work safely, recognize operation cost, and find faults systematically.",
                ),
                objective = LText(
                    "Kamu bisa memilih perulangan yang tepat dan melakukan debugging dasar.",
                    "You can choose an appropriate loop and perform basic debugging.",
                ),
                sections = listOf(
                    section(
                        "Pilih perulangan yang tepat", "Choose the right loop",
                        "Gunakan perulangan ketika jumlah item diketahui, dan `while` ketika berhenti berdasarkan kondisi. Selalu pastikan ada perubahan state yang membawa kondisi menuju berhenti. Hindari mengubah koleksi yang sedang diiterasi tanpa aturan yang jelas.",
                        "Use a loop when the item count is known, and `while` when stopping depends on a condition. Always ensure state changes move the condition toward stopping. Avoid mutating a collection while iterating it without clear rules.",
                        code = CodeSnippetFactory.foundation(CodeSnippetFactory.Concept.LOOP),
                    ),
                    section(
                        "Biaya operasi", "Operation cost",
                        "Mencari satu item di daftar yang tidak terurut membutuhkan pemeriksaan satu per satu. Menggunakan map membuat pencarian jauh lebih murah untuk key unik. Efisiensi bukan tentang mikro-optimasi; ia tentang memilih struktur yang sesuai dengan operasi yang sering terjadi.",
                        "Finding an item in an unsorted list requires checking one by one. A map makes lookup much cheaper for unique keys. Efficiency is not micro-optimization; it is choosing a structure that fits frequent operations.",
                    ),
                    section(
                        "Debugging tanpa menebak", "Debug without guessing",
                        "Reproduksi masalah, kecilkan cakupannya, periksa input dan state, lalu ubah satu hal pada satu waktu. Catat hasil setiap percobaan. Debugging yang baik mengurangi ketidakpastian, bukan menambah perubahan acak.",
                        "Reproduce the issue, narrow the scope, inspect inputs and state, then change one thing at a time. Record each attempt. Good debugging reduces uncertainty instead of adding random changes.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Apa langkah pertama debugging yang sehat?", "What is a healthy first debugging step?",
                        listOf(
                            "Mengubah banyak kode sekaligus",
                            "Mereproduksi masalah secara konsisten",
                            "Menghapus semua log",
                            "Menambahkan fitur baru",
                        ),
                        listOf(
                            "Changing lots of code at once",
                            "Reproducing the problem consistently",
                            "Deleting all logs",
                            "Adding a new feature",
                        ),
                        1,
                        "Tanpa reproduksi, kamu tidak bisa memastikan perbaikan benar-benar bekerja.",
                        "Without reproduction, you cannot verify that a fix actually works.",
                        "Bagaimana kamu tahu perbaikan berhasil jika masalah tidak bisa dimunculkan lagi?",
                        "How do you know a fix works if the problem cannot be reproduced?",
                    ),
                    exercise(
                        "Struktur data apa yang paling tepat untuk pencarian berdasarkan username unik?", "Which structure best supports lookup by unique username?",
                        listOf("List", "Map/dictionary", "String panjang", "Array tanpa indeks"),
                        listOf("List", "Map/dictionary", "One long string", "Array without an index"),
                        1,
                        "Map memberi akses cepat berdasarkan key unik seperti username.",
                        "A map provides fast access by a unique key such as a username.",
                        "Pikirkan operasi 'cari berdasarkan key'.",
                        "Think about the operation 'find by key'.",
                    ),
                ),
                xp = 28,
                minutes = 18,
            ),
        )
    }

    // ------------------------------------------------------------------
    // Language basics: 6-10
    // ------------------------------------------------------------------

    private fun basicLevels(spec: TrackSpec, language: CourseLanguage): List<LearningLevel> {
        val lang = language.name
        val code = { concept: CodeSnippetFactory.Concept ->
            if (language.kind == LanguageKind.MARKUP || language.kind == LanguageKind.STYLESHEET ||
                language.kind == LanguageKind.QUERY || language.kind == LanguageKind.SHELL
            ) CodeSnippetFactory.snippet(language.id, concept)
            else CodeSnippetFactory.snippet(language.id, concept)
        }
        return listOf(
            level(
                spec = spec,
                number = 6,
                title = LText("Variabel & tipe data di $lang", "Variables & data types in $lang"),
                summary = LText(
                    "Menyimpan nilai dengan nama yang jelas dan memilih tipe yang sesuai.",
                    "Store values with clear names and choose appropriate types.",
                ),
                objective = LText(
                    "Kamu bisa membuat variabel, membedakan tipe, dan menghindari konversi yang tidak aman.",
                    "You can create variables, distinguish types, and avoid unsafe conversion.",
                ),
                sections = listOf(
                    section(
                        "Nama yang menjelaskan isi", "Names that explain content",
                        "Nama seperti `x` tidak memberi petunjuk. `skorTerbaik` atau `bestScore` menjelaskan nilai dan konteksnya. Gunakan gaya penamaan yang konsisten dengan bahasa $lang dan hindari singkatan yang hanya dipahami penulisnya.",
                        "A name like `x` gives no clue. `bestScore` or `skorTerbaik` explains the value and context. Use naming consistent with $lang and avoid abbreviations only the author understands.",
                        code = code(CodeSnippetFactory.Concept.VARIABLES),
                    ),
                    section(
                        "Tipe menentukan operasi", "Types determine operations",
                        "Angka, teks, boolean, dan null punya aturan berbeda. Menjumlahkan teks dengan angka bisa menghasilkan penggabungan atau error tergantung bahasa. Pahami konversi implisit di $lang sebelum mengandalkannya.",
                        "Numbers, text, booleans, and null have different rules. Adding text and a number may concatenate or fail depending on the language. Understand implicit conversion in $lang before relying on it.",
                    ),
                    section(
                        "Konstanta dan mutabilitas", "Constants and mutability",
                        "Gunakan nilai yang tidak berubah sebagai konstanta. Mutabilitas yang berlebihan membuat state sulit dilacak. Di banyak bahasa, `const`, `val`, atau `final` membantu compiler menjaga niatmu.",
                        "Use immutable values where possible. Excessive mutability makes state hard to track. In many languages, `const`, `val`, or `final` let the compiler protect your intent.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Mengapa nama variabel yang jelas penting?", "Why are clear variable names important?",
                        listOf(
                            "Agar kode lebih mudah dipahami dan diubah",
                            "Agar program berjalan lebih cepat",
                            "Agar tidak perlu tipe data",
                            "Agar file lebih kecil",
                        ),
                        listOf(
                            "So code is easier to understand and change",
                            "So the program runs faster",
                            "So types are unnecessary",
                            "So files are smaller",
                        ),
                        0,
                        "Nama adalah dokumentasi yang selalu dibaca. Nama yang baik mengurangi beban memahami kode.",
                        "Names are documentation that is always read. Good names reduce the effort of understanding code.",
                        "Pikirkan pembaca yang melihat kode ini enam bulan lagi.",
                        "Think of a reader seeing this code six months from now.",
                    ),
                    exercise(
                        "Apa yang sebaiknya dilakukan sebelum mengonversi teks menjadi angka?", "What should you do before converting text to a number?",
                        listOf(
                            "Abaikan kemungkinan input salah",
                            "Validasi format dan tangani kegagalan konversi",
                            "Ubah semua angka menjadi teks",
                            "Hapus input yang tidak valid tanpa pesan",
                        ),
                        listOf(
                            "Ignore invalid input",
                            "Validate the format and handle conversion failure",
                            "Turn every number into text",
                            "Silently delete invalid input",
                        ),
                        1,
                        "Konversi bisa gagal. Validasi dan penanganan error mencegah crash serta pesan yang membingungkan.",
                        "Conversion can fail. Validation and error handling prevent crashes and confusing messages.",
                        "Apa yang terjadi jika pengguna mengetik 'abc' pada kolom angka?",
                        "What happens if a user types 'abc' into a number field?",
                    ),
                ),
                xp = 34,
                minutes = 20,
            ),
            level(
                spec = spec,
                number = 7,
                title = LText("Kondisi & validasi di $lang", "Conditions & validation in $lang"),
                summary = LText(
                    "Membuat keputusan yang benar dan menolak input tidak valid dengan pesan jelas.",
                    "Make correct decisions and reject invalid input with clear messages.",
                ),
                objective = LText(
                    "Kamu bisa menulis percabangan, menggabungkan kondisi, dan memvalidasi input.",
                    "You can write branches, combine conditions, and validate input.",
                ),
                sections = listOf(
                    section(
                        "If, else, dan urutan", "If, else, and order",
                        "Kondisi dievaluasi dari atas ke bawah. Letakkan kasus paling spesifik lebih dulu agar tidak tertutup oleh kondisi yang lebih umum. Jika semua cabang punya nilai, gunakan ekspresi agar compiler membantu memeriksa kelengkapan.",
                        "Conditions evaluate top to bottom. Put the most specific case first so a broader condition does not hide it. When every branch yields a value, use an expression so the compiler helps check completeness.",
                        code = code(CodeSnippetFactory.Concept.CONDITION),
                    ),
                    section(
                        "Operator logika", "Logical operators",
                        "Gabungkan kondisi dengan `&&`/`and` dan `||`/`or`, lalu bungkus dengan tanda kurung ketika prioritasnya tidak jelas. Hindari kondisi panjang yang mencampur banyak aturan; pecah menjadi variabel bernama.",
                        "Combine conditions with `&&`/`and` and `||`/`or`, and add parentheses when precedence is unclear. Avoid long conditions mixing many rules; split them into named variables.",
                    ),
                    section(
                        "Validasi yang membantu", "Validation that helps",
                        "Pesan validasi harus menyebut kolom, masalah, dan cara memperbaikinya. 'Input salah' tidak membantu. 'Email harus mengandung @' memberi arah. Validasi juga harus konsisten di UI dan lapisan data.",
                        "Validation messages should name the field, the problem, and how to fix it. 'Invalid input' does not help. 'Email must contain @' gives direction. Validation must also be consistent across UI and data layers.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Mengapa kasus paling spesifik sebaiknya diperiksa lebih dulu?", "Why should the most specific case be checked first?",
                        listOf(
                            "Agar kondisi umum tidak menutupinya",
                            "Agar kode lebih pendek",
                            "Agar tidak perlu else",
                            "Agar program berjalan di background",
                        ),
                        listOf(
                            "So a broad condition does not hide it",
                            "So code is shorter",
                            "So else is unnecessary",
                            "So the program runs in the background",
                        ),
                        0,
                        "Jika kondisi umum dievaluasi lebih dulu, cabang spesifik tidak akan pernah tercapai.",
                        "If a broad condition runs first, the specific branch is never reached.",
                        "Bayangkan kondisi 'usia >= 0' diletakkan sebelum 'usia >= 18'.",
                        "Imagine 'age >= 0' placed before 'age >= 18'.",
                    ),
                    exercise(
                        "Pesan validasi yang baik memuat apa?", "What does a good validation message contain?",
                        listOf(
                            "Kata 'error' saja",
                            "Kolom, masalah, dan cara memperbaiki",
                            "StackTrace lengkap",
                            "Nama developer",
                        ),
                        listOf(
                            "Just the word 'error'",
                            "The field, the problem, and how to fix it",
                            "A full stack trace",
                            "The developer's name",
                        ),
                        1,
                        "Pesan yang spesifik membantu pengguna memperbaiki input tanpa menebak.",
                        "A specific message helps users fix input without guessing.",
                        "Apa yang kamu butuhkan untuk memperbaiki kesalahan pada formulir?",
                        "What do you need to fix a mistake in a form?",
                    ),
                ),
                xp = 36,
                minutes = 21,
            ),
            level(
                spec = spec,
                number = 8,
                title = LText("Perulangan di $lang", "Loops in $lang"),
                summary = LText(
                    "Mengulang pekerjaan untuk banyak data tanpa duplikasi dan tanpa loop tak berujung.",
                    "Repeat work across data without duplication or infinite loops.",
                ),
                objective = LText(
                    "Kamu bisa memilih jenis perulangan dan menghentikannya dengan aman.",
                    "You can choose a loop type and stop it safely.",
                ),
                sections = listOf(
                    section(
                        "Bentuk perulangan", "Loop shapes",
                        "Gunakan `for` untuk koleksi atau jumlah iterasi yang diketahui, dan `while` untuk kondisi yang berubah. Di $lang, perhatikan apakah indeks dimulai dari 0, apakah batas atas inklusif, dan bagaimana cara menghentikan lebih awal.",
                        "Use `for` for collections or known iteration counts, and `while` for changing conditions. In $lang, check whether indexes start at 0, whether the upper bound is inclusive, and how to stop early.",
                        code = code(CodeSnippetFactory.Concept.LOOP),
                    ),
                    section(
                        "Akumulasi yang benar", "Correct accumulation",
                        "Saat menjumlahkan atau mencari nilai maksimum, inisialisasi akumulator dengan nilai netral yang tepat. Untuk total gunakan 0; untuk maksimum gunakan elemen pertama atau nilai yang jelas lebih kecil. Kesalahan inisialisasi menghasilkan jawaban yang tampak masuk akal tetapi salah.",
                        "When summing or finding a maximum, initialize the accumulator with the right neutral value. Use 0 for totals; use the first element or a clearly smaller value for a maximum. Wrong initialization produces plausible but incorrect answers.",
                    ),
                    section(
                        "Hindari loop tak berujung", "Avoid infinite loops",
                        "Pastikan setiap iterasi mengubah kondisi yang diperiksa. Jika memakai `while`, tuliskan kondisi berhenti di komentar bila perlu. Untuk data yang bisa berubah saat diiterasi, salin dulu atau gunakan iterator yang aman.",
                        "Ensure every iteration changes the condition being checked. For `while`, document the stopping condition if needed. For data that may change during iteration, copy it first or use a safe iterator.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Apa nilai awal yang tepat untuk mencari nilai maksimum?", "What is an appropriate initial value for finding a maximum?",
                        listOf(
                            "Selalu 0",
                            "Elemen pertama data atau nilai yang dijamin lebih kecil",
                            "String kosong",
                            "Nilai acak",
                        ),
                        listOf(
                            "Always 0",
                            "The first element or a value guaranteed to be smaller",
                            "An empty string",
                            "A random value",
                        ),
                        1,
                        "Jika semua data negatif, memulai dari 0 akan menghasilkan maksimum yang salah.",
                        "If all data is negative, starting at 0 yields the wrong maximum.",
                        "Bagaimana jika data berisi -5, -2, -9?",
                        "What if the data contains -5, -2, -9?",
                    ),
                    exercise(
                        "Apa syarat agar perulangan while berhenti?", "What makes a while loop stop?",
                        listOf(
                            "Kondisi akhirnya bernilai false",
                            "Loop dijalankan satu kali",
                            "Ada komentar di dalam loop",
                            "Variabel diganti namanya",
                        ),
                        listOf(
                            "The condition eventually becomes false",
                            "The loop runs once",
                            "There is a comment inside",
                            "A variable is renamed",
                        ),
                        0,
                        "Perulangan berhenti ketika kondisi bernilai false; karena itu state harus berubah menuju kondisi tersebut.",
                        "The loop stops when the condition is false; state must therefore move toward that condition.",
                        "Siapa yang mengubah nilai yang diperiksa?",
                        "Who changes the value being checked?",
                    ),
                ),
                xp = 38,
                minutes = 22,
            ),
            level(
                spec = spec,
                number = 9,
                title = LText("Function & modularitas di $lang", "Functions & modularity in $lang"),
                summary = LText(
                    "Membungkus perilaku yang bermakna menjadi unit yang bisa dipanggil dan diuji.",
                    "Wrap meaningful behavior into callable, testable units.",
                ),
                objective = LText(
                    "Kamu bisa menulis fungsi dengan input, output, dan tanggung jawab yang jelas.",
                    "You can write functions with clear inputs, outputs, and responsibilities.",
                ),
                sections = listOf(
                    section(
                        "Satu fungsi, satu tujuan", "One function, one purpose",
                        "Fungsi yang menghitung, menyimpan, dan menampilkan sekaligus sulit diuji. Pisahkan perhitungan dari efek samping. Nama fungsi sebaiknya menjelaskan hasil, misalnya `hitungRataRata`, bukan `proses`.",
                        "A function that calculates, saves, and displays at once is hard to test. Separate computation from side effects. A function name should explain the result, such as `calculateAverage`, not `process`.",
                        code = code(CodeSnippetFactory.Concept.FUNCTION),
                    ),
                    section(
                        "Parameter dan return", "Parameters and returns",
                        "Parameter adalah kontrak input. Batasi jumlahnya; jika terlalu banyak, kelompokkan menjadi objek yang bermakna. Return value harus jelas, termasuk kemungkinan null atau error. Jangan mengandalkan efek samping tersembunyi.",
                        "Parameters are the input contract. Keep them limited; if there are too many, group them into a meaningful object. Return values must be clear, including possible null or error. Do not rely on hidden side effects.",
                    ),
                    section(
                        "Fungsi kecil lebih mudah diuji", "Small functions are easier to test",
                        "Fungsi kecil dengan input dan output eksplisit bisa diuji tanpa UI atau database. Ini mempercepat umpan balik dan membuat bug lebih mudah dilokalisasi. Modularitas bukan tentang jumlah file; ia tentang batas tanggung jawab.",
                        "Small functions with explicit inputs and outputs can be tested without UI or a database. This speeds feedback and localizes bugs. Modularity is not about file count; it is about responsibility boundaries.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Apa tanda fungsi perlu dipecah?", "What signals a function should be split?",
                        listOf(
                            "Fungsinya sangat pendek",
                            "Fungsi melakukan beberapa tanggung jawab yang tidak terkait",
                            "Fungsi punya parameter",
                            "Fungsi mengembalikan nilai",
                        ),
                        listOf(
                            "The function is very short",
                            "The function performs several unrelated responsibilities",
                            "The function has parameters",
                            "The function returns a value",
                        ),
                        1,
                        "Banyak tanggung jawab membuat fungsi sulit dinamai, diuji, dan diubah dengan aman.",
                        "Many responsibilities make a function hard to name, test, and change safely.",
                        "Coba beri nama fungsi itu dalam satu frasa tanpa kata 'dan'.",
                        "Try naming it in one phrase without the word 'and'.",
                    ),
                    exercise(
                        "Mengapa memisahkan perhitungan dari efek samping berguna?", "Why separate computation from side effects?",
                        listOf(
                            "Agar perhitungan bisa diuji secara terisolasi",
                            "Agar kode selalu lebih panjang",
                            "Agar tidak perlu return value",
                            "Agar UI tidak bisa mengakses data",
                        ),
                        listOf(
                            "So computation can be tested in isolation",
                            "So code is always longer",
                            "So return values are unnecessary",
                            "So the UI cannot access data",
                        ),
                        0,
                        "Perhitungan murni mudah diuji dengan berbagai input tanpa menyiapkan database atau layar.",
                        "Pure computation is easy to test with many inputs without setting up a database or screen.",
                        "Apa yang perlu disiapkan untuk menguji fungsi yang langsung menulis ke database?",
                        "What must be set up to test a function that writes directly to a database?",
                    ),
                ),
                xp = 40,
                minutes = 23,
            ),
            level(
                spec = spec,
                number = 10,
                title = LText("Koleksi data di $lang", "Data collections in $lang"),
                summary = LText(
                    "Memilih list, map, set, atau struktur lain sesuai operasi yang dibutuhkan.",
                    "Choose lists, maps, sets, or other structures based on required operations.",
                ),
                objective = LText(
                    "Kamu bisa menyimpan, mencari, dan mengubah kumpulan data dengan tepat.",
                    "You can store, find, and transform collections appropriately.",
                ),
                sections = listOf(
                    section(
                        "Pilih berdasarkan operasi", "Choose by operation",
                        "List menjaga urutan dan cocok untuk data berurutan. Map menghubungkan key unik dengan nilai. Set menjaga keunikan. Jika operasi utama adalah mencari berdasarkan id, map biasanya lebih tepat daripada memindai list.",
                        "Lists preserve order and fit sequential data. Maps connect unique keys to values. Sets enforce uniqueness. If the main operation is lookup by id, a map is usually better than scanning a list.",
                        code = code(CodeSnippetFactory.Concept.COLLECTION),
                    ),
                    section(
                        "Transformasi yang jelas", "Clear transformations",
                        "Operasi `map`, `filter`, dan `reduce` mengekspresikan niat dengan ringkas. Namun rangkaian yang terlalu panjang bisa sulit dibaca. Beri nama hasil antara atau pecah menjadi fungsi kecil ketika logikanya bercabang.",
                        "`map`, `filter`, and `reduce` express intent concisely. But overly long chains can be hard to read. Name intermediate results or split into small functions when logic branches.",
                    ),
                    section(
                        "Salinan dan referensi", "Copies and references",
                        "Beberapa bahasa menyalin nilai, sebagian lain membagikan referensi. Mengubah koleksi di satu tempat bisa memengaruhi tempat lain tanpa disadari. Ketahui model memori $lang dan buat salinan eksplisit bila diperlukan.",
                        "Some languages copy values; others share references. Mutating a collection in one place may affect another unexpectedly. Know $lang's memory model and make explicit copies when needed.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        "Kapan map lebih tepat daripada list?", "When is a map better than a list?",
                        listOf(
                            "Saat urutan adalah satu-satunya hal penting",
                            "Saat data dicari berdasarkan key unik",
                            "Saat semua data berupa angka",
                            "Saat data tidak pernah dibaca",
                        ),
                        listOf(
                            "When order is the only concern",
                            "When data is looked up by a unique key",
                            "When all data is numeric",
                            "When data is never read",
                        ),
                        1,
                        "Map memberi akses berdasarkan key tanpa memindai seluruh koleksi.",
                        "A map provides key-based access without scanning the whole collection.",
                        "Pikirkan operasi 'cari user dengan id ini'.",
                        "Think about 'find the user with this id'.",
                    ),
                    exercise(
                        "Apa risiko berbagi referensi koleksi antar bagian kode?", "What is the risk of sharing a collection reference across code?",
                        listOf(
                            "Perubahan tak terduga di bagian lain",
                            "Koleksi otomatis menjadi map",
                            "Program tidak bisa dikompilasi",
                            "Semua nilai menjadi konstan",
                        ),
                        listOf(
                            "Unexpected changes elsewhere",
                            "The collection automatically becomes a map",
                            "The program cannot compile",
                            "All values become constant",
                        ),
                        0,
                        "Mutasi pada referensi yang sama terlihat oleh semua pemegang referensi tersebut.",
                        "Mutation through the same reference is visible to every holder of that reference.",
                        "Siapa lagi yang memegang referensi ini?",
                        "Who else holds this reference?",
                    ),
                ),
                xp = 42,
                minutes = 24,
            ),
        )
    }

    // ------------------------------------------------------------------
    // Advanced: 11-15
    // ------------------------------------------------------------------

    private fun advancedLevels(spec: TrackSpec, language: CourseLanguage): List<LearningLevel> {
        val concepts = listOf(
            CodeSnippetFactory.Concept.COLLECTION,
            CodeSnippetFactory.Concept.CLASS,
            CodeSnippetFactory.Concept.ERROR,
            CodeSnippetFactory.Concept.API,
            CodeSnippetFactory.Concept.TEST,
        )
        return spec.advanced.take(5).mapIndexed { index, topic ->
            val number = 11 + index
            val code = if (topic.titleEn.contains("Data", ignoreCase = true) ||
                topic.titleId.contains("Struktur", ignoreCase = true)
            ) CodeSnippetFactory.snippet(language.id, CodeSnippetFactory.Concept.COLLECTION)
            else CodeSnippetFactory.snippet(language.id, concepts[index])
            level(
                spec = spec,
                number = number,
                title = LText(topic.titleId, topic.titleEn),
                summary = LText(topic.summaryId, topic.summaryEn),
                objective = LText(
                    "Kamu mampu menjelaskan ${topic.titleId.lowercase()} dan menerapkannya pada konteks ${spec.nameId}.",
                    "You can explain ${topic.titleEn.lowercase()} and apply it in the context of ${spec.nameEn}.",
                ),
                sections = listOf(
                    section(
                        "Konsep inti", "Core concept",
                        topic.detailId,
                        topic.detailEn,
                    ),
                    section(
                        "Contoh nyata", "Real example",
                        topic.exampleId,
                        topic.exampleEn,
                    ),
                    section(
                        "Praktik di ${language.name}", "Practice in ${language.name}",
                        "Contoh berikut menunjukkan bentuk kode yang relevan. Fokus pada struktur dan alasan di baliknya, bukan sekadar menghafal sintaks.",
                        "The example below shows relevant code shape. Focus on structure and reasoning, not memorizing syntax.",
                        code = code,
                    ),
                ),
                exercises = listOf(
                    exercise(
                        topic.quizPromptId, topic.quizPromptEn,
                        listOf(topic.correctId) + topic.wrongId,
                        listOf(topic.correctEn) + topic.wrongEn,
                        0,
                        topic.explanationId,
                        topic.explanationEn,
                        topic.hintId,
                        topic.hintEn,
                    ),
                    exercise(
                        "Langkah pertama sebelum menerapkan ${topic.titleId.lowercase()}?", "First step before applying ${topic.titleEn.lowercase()}?",
                        listOf(
                            "Memahami masalah, batasan, dan bukti yang dibutuhkan",
                            "Langsung menambah dependency baru",
                            "Menulis seluruh implementasi tanpa rencana",
                            "Mengabaikan pengujian agar cepat",
                        ),
                        listOf(
                            "Understand the problem, constraints, and required evidence",
                            "Immediately add a new dependency",
                            "Write the whole implementation without a plan",
                            "Skip testing to move faster",
                        ),
                        0,
                        "Pemahaman masalah menentukan pilihan desain. Tanpa batasan yang jelas, solusi hanya menebak.",
                        "Problem understanding drives design choices. Without clear constraints, a solution is only a guess.",
                        "Tuliskan input, output, dan risiko utama.",
                        "Write down inputs, outputs, and main risks.",
                    ),
                    exercise(
                        "Apa tanda solusi perlu disederhanakan?", "What signals a solution should be simplified?",
                        listOf(
                            "Solusi sulit dijelaskan, diuji, atau diubah",
                            "Solusi memiliki komentar",
                            "Solusi memakai fungsi",
                            "Solusi memiliki lebih dari satu file",
                        ),
                        listOf(
                            "It is hard to explain, test, or change",
                            "It has comments",
                            "It uses functions",
                            "It spans more than one file",
                        ),
                        0,
                        "Kesulitan menjelaskan dan menguji biasanya menandakan batas tanggung jawab yang belum jelas.",
                        "Difficulty explaining and testing usually indicates unclear responsibility boundaries.",
                        "Coba jelaskan solusi dalam tiga kalimat.",
                        "Try explaining the solution in three sentences.",
                    ),
                ),
                xp = 58,
                minutes = 30,
            )
        }
    }

    // ------------------------------------------------------------------
    // Evaluation and cases: 16-20
    // ------------------------------------------------------------------

    private fun evaluationLevels(
        spec: TrackSpec,
        language: CourseLanguage,
        previous: List<LearningLevel>,
    ): List<LearningLevel> {
        val pool = previous.flatMap { it.exercises }.distinctBy { it.prompt.id }
        val advancedPool = previous.filter { it.number in 11..15 }.flatMap { it.exercises }
            .distinctBy { it.prompt.id }
        val caseStudy = spec.caseStudy
        val debugCase = spec.debugCase

        return listOf(
            level(
                spec = spec,
                number = 16,
                title = LText("Evaluasi fondasi & dasar", "Foundation & basics evaluation"),
                summary = LText(
                    "Menguji pemahaman logika, algoritma, dan dasar bahasa sebelum masuk ke topik lanjutan.",
                    "Assess logic, algorithms, and language basics before advanced topics.",
                ),
                objective = LText(
                    "Kamu membuktikan kesiapan untuk topik menengah dengan skor minimal 70.",
                    "Prove readiness for intermediate topics with a score of at least 70.",
                ),
                sections = listOf(
                    section(
                        "Cara evaluasi", "How evaluation works",
                        "Lima pertanyaan dipilih dari fondasi dan dasar bahasa. Jawab dengan teliti; setelah selesai kamu akan melihat penjelasan setiap jawaban. Evaluasi ini lokal dan tidak mengirim data ke server.",
                        "Five questions are drawn from foundation and language basics. Answer carefully; explanations appear after completion. This evaluation is local and sends no data to a server.",
                    ),
                    section(
                        "Fokus yang diuji", "What is assessed",
                        "Fokusnya adalah penalaran: mengenali input/output, memilih struktur, menangani edge case, dan menjelaskan alasan. Hafalan sintaks tanpa pemahaman akan terlihat pada pertanyaan skenario.",
                        "The focus is reasoning: identifying inputs/outputs, choosing structures, handling edge cases, and explaining why. Memorized syntax without understanding shows up in scenario questions.",
                    ),
                ),
                exercises = pool.shuffledStable(16).take(5).ifEmpty {
                    fallbackExercises("evaluasi fondasi", "foundation evaluation")
                },
                xp = 70,
                minutes = 25,
                isEvaluation = true,
            ),
            level(
                spec = spec,
                number = 17,
                title = LText("Evaluasi topik menengah", "Intermediate topics evaluation"),
                summary = LText(
                    "Menguji kemampuan menghubungkan konsep menengah dengan keputusan desain.",
                    "Assess the ability to connect intermediate concepts with design decisions.",
                ),
                objective = LText(
                    "Kamu bisa memilih pendekatan yang tepat dan menjelaskan trade-off.",
                    "You can choose an appropriate approach and explain trade-offs.",
                ),
                sections = listOf(
                    section(
                        "Dari konsep ke keputusan", "From concept to decision",
                        "Pertanyaan menengah tidak hanya bertanya 'apa', tetapi 'kapan' dan 'mengapa'. Pilihan jawaban sering terlihat masuk akal; cari yang paling sesuai dengan batasan dan bukti.",
                        "Intermediate questions ask not only 'what', but 'when' and 'why'. Options often look plausible; find the one that best fits constraints and evidence.",
                    ),
                    section(
                        "Tinjau kembali", "Review",
                        "Jika skor belum mencapai 70, kembali ke level 11-15 dan baca ulang bagian contoh nyata. Praktikkan menjelaskan konsep dengan kata-katamu sendiri sebelum mencoba lagi.",
                        "If your score is below 70, return to levels 11-15 and reread the real examples. Practice explaining each concept in your own words before retrying.",
                    ),
                ),
                exercises = advancedPool.shuffledStable(17).take(5).ifEmpty {
                    fallbackExercises("evaluasi menengah", "intermediate evaluation")
                },
                xp = 80,
                minutes = 28,
                isEvaluation = true,
            ),
            level(
                spec = spec,
                number = 18,
                title = LText(caseStudy.titleId, caseStudy.titleEn),
                summary = LText(
                    "Menganalisis skenario nyata, memilih tindakan, dan menjelaskan alasannya.",
                    "Analyze a realistic scenario, choose an action, and explain why.",
                ),
                objective = LText(
                    "Kamu bisa menghubungkan bukti pada skenario dengan tindakan yang paling tepat.",
                    "You can connect evidence in a scenario with the most appropriate action.",
                ),
                sections = listOf(
                    section(
                        "Skenario", "Scenario",
                        caseStudy.scenarioId,
                        caseStudy.scenarioEn,
                    ),
                    section(
                        "Analisis", "Analysis",
                        caseStudy.analysisId,
                        caseStudy.analysisEn,
                    ),
                    section(
                        "Cara berpikir", "How to think",
                        "Baca skenario dua kali. Pisahkan fakta dari asumsi. Cari bukti yang paling langsung menjelaskan gejala, lalu pilih tindakan yang bisa diuji. Hindari solusi yang hanya menambah perubahan tanpa hipotesis.",
                        "Read the scenario twice. Separate facts from assumptions. Find the evidence that most directly explains the symptom, then choose a testable action. Avoid changes without a hypothesis.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        caseStudy.promptId, caseStudy.promptEn,
                        listOf(caseStudy.correctId) + caseStudy.wrongId,
                        listOf(caseStudy.correctEn) + caseStudy.wrongEn,
                        0,
                        caseStudy.explanationId,
                        caseStudy.explanationEn,
                        "Pisahkan fakta dari asumsi, lalu pilih tindakan yang bisa diuji.",
                        "Separate facts from assumptions, then choose a testable action.",
                    ),
                    exercise(
                        "Apa yang harus dilakukan setelah memilih tindakan?", "What should happen after choosing an action?",
                        listOf(
                            "Menguji hasil dan membandingkan dengan bukti awal",
                            "Menganggap masalah selesai tanpa verifikasi",
                            "Menambah lebih banyak perubahan sekaligus",
                            "Menghapus catatan analisis",
                        ),
                        listOf(
                            "Test the result and compare it with the initial evidence",
                            "Assume the problem is solved without verification",
                            "Add more changes at once",
                            "Delete the analysis notes",
                        ),
                        0,
                        "Tindakan harus diikuti verifikasi agar pembelajaran dan perbaikan tidak menjadi tebakan.",
                        "An action must be followed by verification so learning and fixes are not guesses.",
                        "Bagaimana kamu tahu tindakan berhasil?",
                        "How do you know the action worked?",
                    ),
                    exercise(
                        "Mengapa asumsi berbahaya dalam analisis kasus?", "Why are assumptions dangerous in case analysis?",
                        listOf(
                            "Asumsi bisa mengarahkan solusi menjauh dari penyebab sebenarnya",
                            "Asumsi selalu salah",
                            "Asumsi membuat kode lebih cepat",
                            "Asumsi menghilangkan kebutuhan bukti",
                        ),
                        listOf(
                            "Assumptions can steer the solution away from the real cause",
                            "Assumptions are always wrong",
                            "Assumptions make code faster",
                            "Assumptions remove the need for evidence",
                        ),
                        0,
                        "Asumsi yang tidak diperiksa dapat menjadi hipotesis palsu dan menghasilkan perbaikan yang tidak relevan.",
                        "Unchecked assumptions can become false hypotheses and produce irrelevant fixes.",
                        "Tandai kalimat yang belum didukung data.",
                        "Mark statements not supported by data.",
                    ),
                ),
                xp = 90,
                minutes = 30,
                isEvaluation = true,
            ),
            level(
                spec = spec,
                number = 19,
                title = LText(debugCase.titleId, debugCase.titleEn),
                summary = LText(
                    "Mendiagnosis kegagalan dengan bukti, hipotesis, dan eksperimen kecil.",
                    "Diagnose failure with evidence, hypotheses, and small experiments.",
                ),
                objective = LText(
                    "Kamu bisa memilih langkah diagnosis yang paling informatif.",
                    "You can choose the most informative diagnostic step.",
                ),
                sections = listOf(
                    section(
                        "Kasus debug", "Debug case",
                        debugCase.scenarioId,
                        debugCase.scenarioEn,
                    ),
                    section(
                        "Analisis", "Analysis",
                        debugCase.analysisId,
                        debugCase.analysisEn,
                    ),
                    section(
                        "Protokol diagnosis", "Diagnosis protocol",
                        "Reproduksi, isolasi, ukur, ubah satu variabel, lalu verifikasi. Catat hasil setiap langkah. Jika bukti tidak mendukung hipotesis, revisi hipotesis—bukan menambah perubahan acak.",
                        "Reproduce, isolate, measure, change one variable, then verify. Record each step. If evidence does not support the hypothesis, revise the hypothesis instead of adding random changes.",
                    ),
                ),
                exercises = listOf(
                    exercise(
                        debugCase.promptId, debugCase.promptEn,
                        listOf(debugCase.correctId) + debugCase.wrongId,
                        listOf(debugCase.correctEn) + debugCase.wrongEn,
                        0,
                        debugCase.explanationId,
                        debugCase.explanationEn,
                        "Cari bukti yang paling dekat dengan gejala.",
                        "Find the evidence closest to the symptom.",
                    ),
                    exercise(
                        "Mengapa mengubah satu variabel pada satu waktu penting?", "Why change one variable at a time?",
                        listOf(
                            "Agar penyebab perubahan hasil bisa dikaitkan dengan jelas",
                            "Agar debugging terasa lebih lama",
                            "Agar tidak perlu mencatat",
                            "Agar semua bug hilang sekaligus",
                        ),
                        listOf(
                            "So the cause of a result change can be attributed clearly",
                            "To make debugging take longer",
                            "So notes are unnecessary",
                            "So every bug disappears at once",
                        ),
                        0,
                        "Mengubah banyak hal sekaligus mengaburkan hubungan sebab-akibat.",
                        "Changing many things at once obscures cause and effect.",
                        "Jika hasil berubah, perubahan mana yang bertanggung jawab?",
                        "If the result changes, which change is responsible?",
                    ),
                    exercise(
                        "Apa yang dilakukan jika bukti tidak mendukung hipotesis?", "What should you do when evidence does not support the hypothesis?",
                        listOf(
                            "Revisi hipotesis berdasarkan bukti",
                            "Abaikan bukti",
                            "Tambah perubahan acak",
                            "Hapus log",
                        ),
                        listOf(
                            "Revise the hypothesis based on evidence",
                            "Ignore the evidence",
                            "Add random changes",
                            "Delete logs",
                        ),
                        0,
                        "Hipotesis adalah alat sementara. Bukti yang bertentangan harus mengubah arah diagnosis.",
                        "A hypothesis is a temporary tool. Contradicting evidence must change the diagnosis direction.",
                        "Siapa yang harus menyesuaikan diri: bukti atau hipotesis?",
                        "Which should adapt: evidence or hypothesis?",
                    ),
                ),
                xp = 95,
                minutes = 30,
                isEvaluation = true,
            ),
            level(
                spec = spec,
                number = 20,
                title = LText("Evaluasi pro & kesiapan ujian", "Pro evaluation & exam readiness"),
                summary = LText(
                    "Menggabungkan seluruh konsep menengah dan pro sebelum ujian akademik serta praktik.",
                    "Combine intermediate and pro concepts before the academic and practical exams.",
                ),
                objective = LText(
                    "Kamu siap menghadapi ujian akademik dengan skor minimal 80.",
                    "You are ready for the academic exam with a score of at least 80.",
                ),
                sections = listOf(
                    section(
                        "Persiapan ujian", "Exam preparation",
                        "Ujian akademik berisi 15 pertanyaan dan membutuhkan skor 80. Ujian praktik dinilai dengan rubrik. Kembali ke level yang sulit, baca ulang penjelasan, dan tulis ringkasan singkat untuk setiap topik.",
                        "The academic exam has 15 questions and requires 80. The practical exam is rubric-scored. Revisit difficult levels, reread explanations, and write a short summary for each topic.",
                    ),
                    section(
                        "Mengelola waktu", "Managing time",
                        "Baca pertanyaan sampai habis sebelum memilih. Tandai pertanyaan yang meragukan, lalu kembali setelah pertanyaan lain selesai. Untuk ujian praktik, rencanakan struktur jawaban sebelum menulis.",
                        "Read each question fully before choosing. Mark uncertain questions and return after finishing others. For the practical exam, plan the answer structure before writing.",
                    ),
                    section(
                        "Etika & batasan", "Ethics & limits",
                        "Aplikasi ini menilai secara lokal. Tidak ada klaim sertifikasi resmi. Gunakan hasil sebagai umpan balik belajar, bukan pengganti pengalaman kerja nyata.",
                        "This app scores locally. There is no official certification claim. Use results as learning feedback, not a substitute for real work experience.",
                    ),
                ),
                exercises = pool.shuffledStable(20).take(5).ifEmpty {
                    fallbackExercises("evaluasi pro", "pro evaluation")
                },
                xp = 110,
                minutes = 32,
                isEvaluation = true,
            ),
        )
    }

    // ------------------------------------------------------------------
    // Projects: 21-30
    // ------------------------------------------------------------------

    private fun projectLevels(spec: TrackSpec): List<LearningLevel> {
        return spec.projects.take(10).mapIndexed { index, project ->
            val number = 21 + index
            val rubric = projectRubric(spec)
            level(
                spec = spec,
                number = number,
                title = LText(project.titleId, project.titleEn),
                summary = LText(project.briefId, project.briefEn),
                objective = LText(
                    "Kamu menghasilkan artefak yang bisa ditinjau, bukan hanya ringkasan teori.",
                    "You produce a reviewable artifact, not just a theory summary.",
                ),
                sections = listOf(
                    section(
                        "Brief proyek", "Project brief",
                        project.briefId,
                        project.briefEn,
                    ),
                    section(
                        "Deliverable", "Deliverables",
                        "Tuliskan masalah, pendekatan, implementasi atau contoh, bukti pengujian, risiko, dan refleksi. Sertakan potongan kode atau skenario nyata yang relevan dengan ${spec.nameId}.",
                        "Write the problem, approach, implementation or example, test evidence, risks, and reflection. Include code snippets or realistic scenarios relevant to ${spec.nameEn}.",
                    ),
                    section(
                        "Penilaian lokal", "Local scoring",
                        "Penilaian menggunakan rubrik kata kunci yang transparan. Skor bukan sertifikasi resmi dan tidak dikirim ke server. Panjang minimum jawaban membantu memastikan ada cukup konteks untuk dinilai.",
                        "Scoring uses a transparent keyword rubric. The score is not an official certification and is not sent to a server. A minimum answer length ensures enough context for review.",
                    ),
                ),
                exercises = emptyList(),
                project = ProjectTask(
                    brief = LText(project.briefId, project.briefEn),
                    deliverables = listOf(
                        ProjectDeliverable("$number.problem", LText("Rumusan masalah dan tujuan", "Problem statement and goals")),
                        ProjectDeliverable("$number.design", LText("Pendekatan dan alasan desain", "Approach and design reasoning")),
                        ProjectDeliverable("$number.evidence", LText("Implementasi atau contoh + bukti uji", "Implementation or example + test evidence")),
                        ProjectDeliverable("$number.reflection", LText("Risiko, trade-off, dan refleksi", "Risks, trade-offs, and reflection")),
                    ),
                    rubric = rubric,
                    minimumResponseLength = 160,
                ),
                xp = 150,
                minutes = 75,
            )
        }
    }

    private fun projectRubric(spec: TrackSpec): List<RubricCriterion> = listOf(
        RubricCriterion(
            id = "${spec.id}.project.problem",
            label = LText("Masalah & tujuan jelas", "Clear problem & goals"),
            keywords = listOf("masalah", "problem", "tujuan", "goal", "kebutuhan", "requirement"),
            weight = 20,
        ),
        RubricCriterion(
            id = "${spec.id}.project.design",
            label = LText("Pendekatan & alasan desain", "Approach & design reasoning"),
            keywords = listOf("desain", "design", "langkah", "step", "arsitektur", "architecture", "algoritma", "algorithm", "pendekatan", "approach"),
            weight = 25,
        ),
        RubricCriterion(
            id = "${spec.id}.project.evidence",
            label = LText("Implementasi & bukti pengujian", "Implementation & test evidence"),
            keywords = listOf("kode", "code", "contoh", "example", "hasil", "result", "uji", "test", "assert", "output"),
            weight = 30,
        ),
        RubricCriterion(
            id = "${spec.id}.project.risk",
            label = LText("Risiko & trade-off", "Risks & trade-offs"),
            keywords = listOf("risiko", "risk", "trade-off", "tradeoff", "alternatif", "alternative", "batasan", "constraint"),
            weight = 15,
        ),
        RubricCriterion(
            id = "${spec.id}.project.reflection",
            label = LText("Dokumentasi & refleksi", "Documentation & reflection"),
            keywords = listOf("dokumentasi", "documentation", "refleksi", "reflection", "kesimpulan", "conclusion", "pelajaran", "lesson"),
            weight = 10,
        ),
    )

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private fun level(
        spec: TrackSpec,
        number: Int,
        title: LText,
        summary: LText,
        objective: LText,
        sections: List<LessonSection>,
        exercises: List<Exercise>,
        xp: Int,
        minutes: Int,
        isEvaluation: Boolean = false,
        project: ProjectTask? = null,
    ): LearningLevel = LearningLevel(
        id = "${spec.id}.l$number",
        number = number,
        tier = LearningTier.of(number),
        title = title,
        summary = summary,
        objective = objective,
        sections = sections,
        exercises = exercises,
        project = project,
        xpReward = xp,
        estimatedMinutes = minutes,
        isEvaluation = isEvaluation,
    )

    private fun section(
        titleId: String,
        titleEn: String,
        bodyId: String,
        bodyEn: String,
        code: String? = null,
    ) = LessonSection(LText(titleId, titleEn), LText(bodyId, bodyEn), code)

    private fun exercise(
        promptId: String,
        promptEn: String,
        optionId: List<String>,
        optionEn: List<String>,
        correctIndex: Int,
        explanationId: String,
        explanationEn: String,
        hintId: String,
        hintEn: String,
    ) = Exercise(
        prompt = LText(promptId, promptEn),
        options = optionId.zip(optionEn).map { (id, en) -> LText(id, en) },
        correctIndex = correctIndex.coerceIn(0, optionId.lastIndex),
        explanation = LText(explanationId, explanationEn),
        hint = LText(hintId, hintEn),
    )

    private fun fallbackExercises(topicId: String, topicEn: String): List<Exercise> = listOf(
        exercise(
            "Apa kebiasaan yang paling membantu dalam $topicId?",
            "Which habit helps most in $topicEn?",
            listOf(
                "Menguji pemahaman dengan contoh kecil",
                "Menghafal tanpa mencoba",
                "Melewati penjelasan error",
                "Menambah fitur sebelum stabil",
            ),
            listOf(
                "Testing understanding with small examples",
                "Memorizing without practice",
                "Skipping error explanations",
                "Adding features before stability",
            ),
            0,
            "Praktik dengan contoh kecil mempercepat pemahaman dan menemukan kesalahan lebih awal.",
            "Practice with small examples speeds understanding and finds mistakes earlier.",
            "Pilih kebiasaan yang menghasilkan umpan balik.",
            "Choose the habit that produces feedback.",
        ),
    )

    /**
     * Deterministic shuffle so content is stable between app launches.
     */
    private fun List<Exercise>.shuffledStable(seed: Int): List<Exercise> {
        val copy = toMutableList()
        var state = seed * 7919 + 17
        for (i in copy.lastIndex downTo 1) {
            state = state * 1103515245 + 12345
            val j = (state ushr 8) % (i + 1)
            val tmp = copy[i]
            copy[i] = copy[j]
            copy[j] = tmp
        }
        return copy
    }
}
