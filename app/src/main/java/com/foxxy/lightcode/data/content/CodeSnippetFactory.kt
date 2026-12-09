package com.foxxy.lightcode.data.content

/**
 * Small, language-aware examples used inside lessons. Examples are intentionally
 * short so a learner can read them on a phone without horizontal scrolling.
 */
object CodeSnippetFactory {

    enum class Concept {
        HELLO, VARIABLES, CONDITION, LOOP, FUNCTION, COLLECTION,
        CLASS, ERROR, API, TEST, ALGORITHM,
    }

    fun foundation(concept: Concept): String = when (concept) {
        Concept.HELLO -> """
            # MiniScript: bahasa logika LightCode
            print "Halo, LightCode!"
        """.trimIndent()

        Concept.VARIABLES -> """
            let nama = "Ari"
            let skor = 0
            print nama
            print skor + 10
        """.trimIndent()

        Concept.CONDITION -> """
            let skor = 78
            if skor >= 75 {
                print "Lulus"
            } else {
                print "Belajar lagi"
            }
        """.trimIndent()

        Concept.LOOP -> """
            let total = 0
            for i in range(1, 5) {
                total = total + i
            }
            print total
        """.trimIndent()

        Concept.FUNCTION -> """
            function rataRata(a, b) {
                return (a + b) / 2
            }
            print rataRata(80, 90)
        """.trimIndent()

        Concept.ALGORITHM -> """
            # Algoritma mencari nilai terbesar
            let data = [12, 7, 25, 9]
            let terbesar = data[0]
            for nilai in data {
                if nilai > terbesar {
                    terbesar = nilai
                }
            }
            print terbesar
        """.trimIndent()

        else -> foundation(Concept.ALGORITHM)
    }

    fun snippet(languageId: String, concept: Concept): String = when (languageId) {
        "python" -> python(concept)
        "javascript" -> javascript(concept)
        "typescript" -> typescript(concept)
        "kotlin" -> kotlin(concept)
        "java" -> java(concept)
        "c" -> c(concept)
        "cpp" -> cpp(concept)
        "csharp" -> csharp(concept)
        "go" -> go(concept)
        "rust" -> rust(concept)
        "php" -> php(concept)
        "html" -> html(concept)
        "css" -> css(concept)
        "shell" -> shell(concept)
        "sql" -> sql(concept)
        else -> "// ${concept.name.lowercase()}\n// Contoh untuk bahasa ini belum tersedia."
    }

    private fun python(c: Concept): String = when (c) {
        Concept.HELLO -> """
            print("Halo, LightCode!")
        """.trimIndent()
        Concept.VARIABLES -> """
            nama = "Ari"
            skor = 0
            print(nama, skor + 10)
        """.trimIndent()
        Concept.CONDITION -> """
            skor = 78
            if skor >= 75:
                print("Lulus")
            else:
                print("Belajar lagi")
        """.trimIndent()
        Concept.LOOP -> """
            total = 0
            for i in range(1, 5):
                total += i
            print(total)
        """.trimIndent()
        Concept.FUNCTION -> """
            def rata_rata(a, b):
                return (a + b) / 2

            print(rata_rata(80, 90))
        """.trimIndent()
        Concept.COLLECTION -> """
            skor = {"logika": 90, "kode": 85}
            for topik, nilai in skor.items():
                print(topik, nilai)
        """.trimIndent()
        Concept.CLASS -> """
            class Progres:
                def __init__(self, level):
                    self.level = level

                def naik(self):
                    self.level += 1
        """.trimIndent()
        Concept.ERROR -> """
            try:
                nilai = int("abc")
            except ValueError:
                print("Input bukan angka")
        """.trimIndent()
        Concept.API -> """
            # Gunakan library HTTP, jangan simpan API key di client.
            response = client.get("/api/levels")
            response.raise_for_status()
            data = response.json()
        """.trimIndent()
        Concept.TEST -> """
            def test_rata_rata():
                assert rata_rata(80, 90) == 85
        """.trimIndent()
        Concept.ALGORITHM -> """
            def terbesar(data):
                hasil = data[0]
                for nilai in data:
                    if nilai > hasil:
                        hasil = nilai
                return hasil
        """.trimIndent()
    }

    private fun javascript(c: Concept): String = when (c) {
        Concept.HELLO -> """
            console.log("Halo, LightCode!");
        """.trimIndent()
        Concept.VARIABLES -> """
            const nama = "Ari";
            let skor = 0;
            console.log(nama, skor + 10);
        """.trimIndent()
        Concept.CONDITION -> """
            const skor = 78;
            if (skor >= 75) {
              console.log("Lulus");
            } else {
              console.log("Belajar lagi");
            }
        """.trimIndent()
        Concept.LOOP -> """
            let total = 0;
            for (let i = 1; i < 5; i++) {
              total += i;
            }
            console.log(total);
        """.trimIndent()
        Concept.FUNCTION -> """
            function rataRata(a, b) {
              return (a + b) / 2;
            }
            console.log(rataRata(80, 90));
        """.trimIndent()
        Concept.COLLECTION -> """
            const skor = new Map([
              ["logika", 90],
              ["kode", 85],
            ]);
            for (const [topik, nilai] of skor) {
              console.log(topik, nilai);
            }
        """.trimIndent()
        Concept.CLASS -> """
            class Progres {
              constructor(level) {
                this.level = level;
              }
              naik() {
                this.level += 1;
              }
            }
        """.trimIndent()
        Concept.ERROR -> """
            try {
              const nilai = Number("abc");
              if (Number.isNaN(nilai)) throw new Error("Bukan angka");
            } catch (error) {
              console.error(error.message);
            }
        """.trimIndent()
        Concept.API -> """
            const response = await fetch("/api/levels");
            if (!response.ok) throw new Error("Gagal memuat");
            const data = await response.json();
        """.trimIndent()
        Concept.TEST -> """
            function assertEqual(actual, expected) {
              if (actual !== expected) {
                throw new Error(`Expected ${'$'}{expected}, got ${'$'}{actual}`);
              }
            }
            assertEqual(rataRata(80, 90), 85);
        """.trimIndent()
        Concept.ALGORITHM -> """
            function terbesar(data) {
              let hasil = data[0];
              for (const nilai of data) {
                if (nilai > hasil) hasil = nilai;
              }
              return hasil;
            }
        """.trimIndent()
    }

    private fun typescript(c: Concept): String = when (c) {
        Concept.HELLO -> """
            const pesan: string = "Halo, LightCode!";
            console.log(pesan);
        """.trimIndent()
        Concept.VARIABLES -> """
            type Pengguna = { nama: string; skor: number };
            const pengguna: Pengguna = { nama: "Ari", skor: 10 };
        """.trimIndent()
        Concept.CONDITION -> """
            const skor: number = 78;
            const status: string = skor >= 75 ? "Lulus" : "Belajar lagi";
        """.trimIndent()
        Concept.LOOP -> """
            let total = 0;
            for (let i = 1; i < 5; i++) total += i;
        """.trimIndent()
        Concept.FUNCTION -> """
            function rataRata(a: number, b: number): number {
              return (a + b) / 2;
            }
        """.trimIndent()
        Concept.COLLECTION -> """
            const skor: Record<string, number> = { logika: 90, kode: 85 };
            for (const [topik, nilai] of Object.entries(skor)) {
              console.log(topik, nilai);
            }
        """.trimIndent()
        Concept.CLASS -> """
            class Progres {
              constructor(private level: number) {}
              naik(): void {
                this.level += 1;
              }
            }
        """.trimIndent()
        Concept.ERROR -> """
            try {
              const nilai = Number("abc");
              if (Number.isNaN(nilai)) throw new Error("Bukan angka");
            } catch (error: unknown) {
              console.error(error instanceof Error ? error.message : "Error");
            }
        """.trimIndent()
        Concept.API -> """
            const response = await fetch("/api/levels");
            if (!response.ok) throw new Error("Gagal memuat");
            const data: unknown = await response.json();
        """.trimIndent()
        Concept.TEST -> """
            function assertEqual<T>(actual: T, expected: T): void {
              if (actual !== expected) throw new Error("Test gagal");
            }
        """.trimIndent()
        Concept.ALGORITHM -> """
            function terbesar(data: number[]): number {
              return data.reduce((a, b) => (b > a ? b : a), data[0]);
            }
        """.trimIndent()
    }

    private fun kotlin(c: Concept): String = when (c) {
        Concept.HELLO -> """
            fun main() {
                println("Halo, LightCode!")
            }
        """.trimIndent()
        Concept.VARIABLES -> """
            val nama: String = "Ari"
            var skor: Int = 0
            println("${'$'}nama ${'$'}{skor + 10}")
        """.trimIndent()
        Concept.CONDITION -> """
            val skor = 78
            val status = if (skor >= 75) "Lulus" else "Belajar lagi"
            println(status)
        """.trimIndent()
        Concept.LOOP -> """
            var total = 0
            for (i in 1 until 5) {
                total += i
            }
            println(total)
        """.trimIndent()
        Concept.FUNCTION -> """
            fun rataRata(a: Int, b: Int): Double = (a + b) / 2.0

            fun main() = println(rataRata(80, 90))
        """.trimIndent()
        Concept.COLLECTION -> """
            val skor = mapOf("logika" to 90, "kode" to 85)
            skor.forEach { (topik, nilai) ->
                println("${'$'}topik: ${'$'}nilai")
            }
        """.trimIndent()
        Concept.CLASS -> """
            data class Progres(var level: Int) {
                fun naik() {
                    level += 1
                }
            }
        """.trimIndent()
        Concept.ERROR -> """
            val nilai = "abc".toIntOrNull()
                ?: run {
                    println("Input bukan angka")
                    return
                }
        """.trimIndent()
        Concept.API -> """
            // Jalankan di IO dispatcher; jangan blokir main thread.
            val response = client.get("/api/levels")
            require(response.status.isSuccess()) { "Gagal memuat" }
        """.trimIndent()
        Concept.TEST -> """
            @Test
            fun rataRataBenar() {
                assertEquals(85.0, rataRata(80, 90), 0.001)
            }
        """.trimIndent()
        Concept.ALGORITHM -> """
            fun terbesar(data: List<Int>): Int =
                data.reduce { a, b -> if (b > a) b else a }
        """.trimIndent()
    }

    private fun java(c: Concept): String = when (c) {
        Concept.HELLO -> """
            public class Main {
                public static void main(String[] args) {
                    System.out.println("Halo, LightCode!");
                }
            }
        """.trimIndent()
        Concept.VARIABLES -> """
            String nama = "Ari";
            int skor = 0;
            System.out.println(nama + " " + (skor + 10));
        """.trimIndent()
        Concept.CONDITION -> """
            int skor = 78;
            String status = skor >= 75 ? "Lulus" : "Belajar lagi";
        """.trimIndent()
        Concept.LOOP -> """
            int total = 0;
            for (int i = 1; i < 5; i++) {
                total += i;
            }
        """.trimIndent()
        Concept.FUNCTION -> """
            static double rataRata(int a, int b) {
                return (a + b) / 2.0;
            }
        """.trimIndent()
        Concept.COLLECTION -> """
            Map<String, Integer> skor = new HashMap<>();
            skor.put("logika", 90);
            for (var entry : skor.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue());
            }
        """.trimIndent()
        Concept.CLASS -> """
            public record Progres(int level) {
                public Progres naik() {
                    return new Progres(level + 1);
                }
            }
        """.trimIndent()
        Concept.ERROR -> """
            try {
                int nilai = Integer.parseInt("abc");
            } catch (NumberFormatException error) {
                System.out.println("Input bukan angka");
            }
        """.trimIndent()
        Concept.API -> """
            var request = HttpRequest.newBuilder(URI.create("/api/levels")).GET().build();
            var response = client.send(request, BodyHandlers.ofString());
            if (response.statusCode() >= 400) throw new IOException("Gagal memuat");
        """.trimIndent()
        Concept.TEST -> """
            @Test
            void rataRataBenar() {
                assertEquals(85.0, rataRata(80, 90), 0.001);
            }
        """.trimIndent()
        Concept.ALGORITHM -> """
            static int terbesar(List<Integer> data) {
                return Collections.max(data);
            }
        """.trimIndent()
    }

    private fun c(c: Concept): String = when (c) {
        Concept.HELLO -> """
            #include <stdio.h>
            int main(void) {
                puts("Halo, LightCode!");
                return 0;
            }
        """.trimIndent()
        Concept.VARIABLES -> """
            char nama[] = "Ari";
            int skor = 0;
            printf("%s %d\n", nama, skor + 10);
        """.trimIndent()
        Concept.CONDITION -> """
            int skor = 78;
            if (skor >= 75) puts("Lulus");
            else puts("Belajar lagi");
        """.trimIndent()
        Concept.LOOP -> """
            int total = 0;
            for (int i = 1; i < 5; i++) {
                total += i;
            }
        """.trimIndent()
        Concept.FUNCTION -> """
            double rata_rata(int a, int b) {
                return (a + b) / 2.0;
            }
        """.trimIndent()
        Concept.COLLECTION -> """
            int data[] = {90, 85, 78};
            size_t n = sizeof(data) / sizeof(data[0]);
            for (size_t i = 0; i < n; i++) printf("%d\n", data[i]);
        """.trimIndent()
        Concept.CLASS -> """
            typedef struct {
                int level;
            } Progres;

            void naik(Progres *p) {
                p->level += 1;
            }
        """.trimIndent()
        Concept.ERROR -> """
            int nilai;
            if (scanf("%d", &nilai) != 1) {
                fprintf(stderr, "Input bukan angka\n");
                return 1;
            }
        """.trimIndent()
        Concept.API -> """
            // Panggil API lewat library HTTP; periksa kode status dan body.
            long status = http_get("/api/levels", buffer, sizeof buffer);
            if (status >= 400) fprintf(stderr, "Gagal memuat\n");
        """.trimIndent()
        Concept.TEST -> """
            #include <assert.h>
            assert(rata_rata(80, 90) == 85.0);
        """.trimIndent()
        Concept.ALGORITHM -> """
            int terbesar(const int *data, size_t n) {
                int hasil = data[0];
                for (size_t i = 1; i < n; i++)
                    if (data[i] > hasil) hasil = data[i];
                return hasil;
            }
        """.trimIndent()
    }

    private fun cpp(c: Concept): String = when (c) {
        Concept.HELLO -> """
            #include <iostream>
            int main() {
                std::cout << "Halo, LightCode!\n";
            }
        """.trimIndent()
        Concept.VARIABLES -> """
            std::string nama = "Ari";
            int skor = 0;
            std::cout << nama << " " << skor + 10 << '\n';
        """.trimIndent()
        Concept.CONDITION -> """
            int skor = 78;
            std::cout << (skor >= 75 ? "Lulus" : "Belajar lagi") << '\n';
        """.trimIndent()
        Concept.LOOP -> """
            int total = 0;
            for (int i = 1; i < 5; ++i) total += i;
        """.trimIndent()
        Concept.FUNCTION -> """
            double rataRata(int a, int b) {
                return (a + b) / 2.0;
            }
        """.trimIndent()
        Concept.COLLECTION -> """
            std::map<std::string, int> skor{{"logika", 90}, {"kode", 85}};
            for (const auto& [topik, nilai] : skor)
                std::cout << topik << ": " << nilai << '\n';
        """.trimIndent()
        Concept.CLASS -> """
            class Progres {
            public:
                explicit Progres(int level) : level_(level) {}
                void naik() { ++level_; }
            private:
                int level_;
            };
        """.trimIndent()
        Concept.ERROR -> """
            try {
                int nilai = std::stoi("abc");
            } catch (const std::invalid_argument&) {
                std::cerr << "Input bukan angka\n";
            }
        """.trimIndent()
        Concept.API -> """
            // Periksa status dan tangani error jaringan secara eksplisit.
            auto response = client.Get("/api/levels");
            if (!response || response->status >= 400) {
                std::cerr << "Gagal memuat\n";
            }
        """.trimIndent()
        Concept.TEST -> """
            #include <cassert>
            assert(rataRata(80, 90) == 85.0);
        """.trimIndent()
        Concept.ALGORITHM -> """
            int terbesar(const std::vector<int>& data) {
                return *std::max_element(data.begin(), data.end());
            }
        """.trimIndent()
    }

    private fun csharp(c: Concept): String = when (c) {
        Concept.HELLO -> """
            Console.WriteLine("Halo, LightCode!");
        """.trimIndent()
        Concept.VARIABLES -> """
            string nama = "Ari";
            int skor = 0;
            Console.WriteLine($"{nama} {skor + 10}");
        """.trimIndent()
        Concept.CONDITION -> """
            int skor = 78;
            string status = skor >= 75 ? "Lulus" : "Belajar lagi";
        """.trimIndent()
        Concept.LOOP -> """
            int total = 0;
            for (int i = 1; i < 5; i++) total += i;
        """.trimIndent()
        Concept.FUNCTION -> """
            static double RataRata(int a, int b) => (a + b) / 2.0;
        """.trimIndent()
        Concept.COLLECTION -> """
            var skor = new Dictionary<string, int> {
                ["logika"] = 90,
                ["kode"] = 85,
            };
            foreach (var (topik, nilai) in skor)
                Console.WriteLine($"{topik}: {nilai}");
        """.trimIndent()
        Concept.CLASS -> """
            public record Progres(int Level) {
                public Progres Naik() => this with { Level = Level + 1 };
            }
        """.trimIndent()
        Concept.ERROR -> """
            try {
                int nilai = int.Parse("abc");
            } catch (FormatException) {
                Console.WriteLine("Input bukan angka");
            }
        """.trimIndent()
        Concept.API -> """
            var response = await httpClient.GetAsync("/api/levels");
            response.EnsureSuccessStatusCode();
            var json = await response.Content.ReadAsStringAsync();
        """.trimIndent()
        Concept.TEST -> """
            Assert.Equal(85.0, RataRata(80, 90), 3);
        """.trimIndent()
        Concept.ALGORITHM -> """
            static int Terbesar(IEnumerable<int> data) => data.Max();
        """.trimIndent()
    }

    private fun go(c: Concept): String = when (c) {
        Concept.HELLO -> """
            package main

            import "fmt"

            func main() {
                fmt.Println("Halo, LightCode!")
            }
        """.trimIndent()
        Concept.VARIABLES -> """
            nama := "Ari"
            skor := 0
            fmt.Println(nama, skor+10)
        """.trimIndent()
        Concept.CONDITION -> """
            skor := 78
            if skor >= 75 {
                fmt.Println("Lulus")
            } else {
                fmt.Println("Belajar lagi")
            }
        """.trimIndent()
        Concept.LOOP -> """
            total := 0
            for i := 1; i < 5; i++ {
                total += i
            }
        """.trimIndent()
        Concept.FUNCTION -> """
            func rataRata(a, b int) float64 {
                return float64(a+b) / 2
            }
        """.trimIndent()
        Concept.COLLECTION -> """
            skor := map[string]int{"logika": 90, "kode": 85}
            for topik, nilai := range skor {
                fmt.Println(topik, nilai)
            }
        """.trimIndent()
        Concept.CLASS -> """
            type Progres struct {
                Level int
            }

            func (p *Progres) Naik() {
                p.Level++
            }
        """.trimIndent()
        Concept.ERROR -> """
            nilai, err := strconv.Atoi("abc")
            if err != nil {
                fmt.Println("Input bukan angka")
                return
            }
        """.trimIndent()
        Concept.API -> """
            resp, err := http.Get("/api/levels")
            if err != nil || resp.StatusCode >= 400 {
                log.Fatal("Gagal memuat")
            }
            defer resp.Body.Close()
        """.trimIndent()
        Concept.TEST -> """
            func TestRataRata(t *testing.T) {
                if got := rataRata(80, 90); got != 85 {
                    t.Fatalf("got %v", got)
                }
            }
        """.trimIndent()
        Concept.ALGORITHM -> """
            func terbesar(data []int) int {
                hasil := data[0]
                for _, nilai := range data {
                    if nilai > hasil {
                        hasil = nilai
                    }
                }
                return hasil
            }
        """.trimIndent()
    }

    private fun rust(c: Concept): String = when (c) {
        Concept.HELLO -> """
            fn main() {
                println!("Halo, LightCode!");
            }
        """.trimIndent()
        Concept.VARIABLES -> """
            let nama = "Ari";
            let mut skor = 0;
            skor += 10;
            println!("{} {}", nama, skor);
        """.trimIndent()
        Concept.CONDITION -> """
            let skor = 78;
            let status = if skor >= 75 { "Lulus" } else { "Belajar lagi" };
        """.trimIndent()
        Concept.LOOP -> """
            let mut total = 0;
            for i in 1..5 {
                total += i;
            }
        """.trimIndent()
        Concept.FUNCTION -> """
            fn rata_rata(a: i32, b: i32) -> f64 {
                (a + b) as f64 / 2.0
            }
        """.trimIndent()
        Concept.COLLECTION -> """
            use std::collections::HashMap;
            let mut skor = HashMap::from([("logika", 90), ("kode", 85)]);
            for (topik, nilai) in &skor {
                println!("{}: {}", topik, nilai);
            }
        """.trimIndent()
        Concept.CLASS -> """
            struct Progres { level: u32 }
            impl Progres {
                fn naik(&mut self) { self.level += 1; }
            }
        """.trimIndent()
        Concept.ERROR -> """
            let nilai: i32 = "abc".parse().unwrap_or_else(|_| {
                eprintln!("Input bukan angka");
                0
            });
        """.trimIndent()
        Concept.API -> """
            // Gunakan Result dan ? untuk meneruskan error dengan jelas.
            let response = client.get("/api/levels").send()?;
            let data = response.error_for_status()?.text()?;
        """.trimIndent()
        Concept.TEST -> """
            #[test]
            fn rata_rata_benar() {
                assert_eq!(rata_rata(80, 90), 85.0);
            }
        """.trimIndent()
        Concept.ALGORITHM -> """
            fn terbesar(data: &[i32]) -> i32 {
                *data.iter().max().unwrap_or(&0)
            }
        """.trimIndent()
    }

    private fun php(c: Concept): String = when (c) {
        Concept.HELLO -> """
            <?php
            echo "Halo, LightCode!";
        """.trimIndent()
        Concept.VARIABLES -> """
            <?php
            ${'$'}nama = "Ari";
            ${'$'}skor = 0;
            echo "${'$'}nama " . (${'$'}skor + 10);
        """.trimIndent()
        Concept.CONDITION -> """
            <?php
            ${'$'}skor = 78;
            echo ${'$'}skor >= 75 ? "Lulus" : "Belajar lagi";
        """.trimIndent()
        Concept.LOOP -> """
            <?php
            ${'$'}total = 0;
            for (${'$'}i = 1; ${'$'}i < 5; ${'$'}i++) {
                ${'$'}total += ${'$'}i;
            }
        """.trimIndent()
        Concept.FUNCTION -> """
            <?php
            function rataRata(int ${'$'}a, int ${'$'}b): float {
                return (${'$'}a + ${'$'}b) / 2;
            }
        """.trimIndent()
        Concept.COLLECTION -> """
            <?php
            ${'$'}skor = ["logika" => 90, "kode" => 85];
            foreach (${'$'}skor as ${'$'}topik => ${'$'}nilai) {
                echo "${'$'}topik: ${'$'}nilai\n";
            }
        """.trimIndent()
        Concept.CLASS -> """
            <?php
            final class Progres {
                public function __construct(private int ${'$'}level) {}
                public function naik(): void {
                    ${'$'}this->level++;
                }
            }
        """.trimIndent()
        Concept.ERROR -> """
            <?php
            try {
                ${'$'}nilai = (int) "abc";
                if (${'$'}nilai === 0 && "abc" !== "0") {
                    throw new InvalidArgumentException("Bukan angka");
                }
            } catch (InvalidArgumentException ${'$'}e) {
                error_log(${'$'}e->getMessage());
            }
        """.trimIndent()
        Concept.API -> """
            <?php
            ${'$'}response = ${'$'}client->get("/api/levels");
            if (${'$'}response->getStatusCode() >= 400) {
                throw new RuntimeException("Gagal memuat");
            }
        """.trimIndent()
        Concept.TEST -> """
            <?php
            assert(rataRata(80, 90) === 85.0);
        """.trimIndent()
        Concept.ALGORITHM -> """
            <?php
            function terbesar(array ${'$'}data): int {
                return max(${'$'}data);
            }
        """.trimIndent()
    }

    private fun html(c: Concept): String = when (c) {
        Concept.HELLO -> """
            <!doctype html>
            <html lang="id">
              <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Halo LightCode</title>
              </head>
              <body>
                <main><h1>Halo, LightCode!</h1></main>
              </body>
            </html>
        """.trimIndent()
        Concept.VARIABLES -> """
            <label for="nama">Nama</label>
            <input id="nama" name="nama" autocomplete="name" required>
        """.trimIndent()
        Concept.CONDITION -> """
            <button type="button" aria-pressed="false" id="toggle">
              Aktifkan mode fokus
            </button>
        """.trimIndent()
        Concept.LOOP -> """
            <ul>
              <li>Logika</li>
              <li>Kode</li>
              <li>Proyek</li>
            </ul>
        """.trimIndent()
        Concept.FUNCTION -> """
            <form action="/api/progress" method="post">
              <label for="skor">Skor</label>
              <input id="skor" name="skor" type="number" min="0" max="100">
              <button type="submit">Simpan</button>
            </form>
        """.trimIndent()
        Concept.COLLECTION -> """
            <nav aria-label="Navigasi utama">
              <a href="/home">Home</a>
              <a href="/learn">Learn</a>
              <a href="/quest">Quest</a>
            </nav>
        """.trimIndent()
        Concept.CLASS -> """
            <section aria-labelledby="judul-proyek">
              <h2 id="judul-proyek">Proyek</h2>
              <article>
                <h3>Portofolio</h3>
                <p>Halaman responsif dan aksesibel.</p>
              </article>
            </section>
        """.trimIndent()
        Concept.ERROR -> """
            <p role="alert">Data gagal dimuat. Coba lagi.</p>
            <button type="button">Coba lagi</button>
        """.trimIndent()
        Concept.API -> """
            <script type="module">
              const response = await fetch("/api/levels");
              if (!response.ok) throw new Error("Gagal memuat");
              const data = await response.json();
            </script>
        """.trimIndent()
        Concept.TEST -> """
            <button type="button" data-testid="mulai">Mulai</button>
        """.trimIndent()
        Concept.ALGORITHM -> """
            <main>
              <h1>Belajar terstruktur</h1>
              <ol>
                <li>Pahami masalah</li>
                <li>Rancang langkah</li>
                <li>Uji hasil</li>
              </ol>
            </main>
        """.trimIndent()
    }

    private fun css(c: Concept): String = when (c) {
        Concept.HELLO -> """
            :root {
              --bg: #061024;
              --text: #f2f7ff;
              --accent: #2f7bff;
            }
            body {
              background: var(--bg);
              color: var(--text);
              font-family: system-ui, sans-serif;
            }
        """.trimIndent()
        Concept.VARIABLES -> """
            :root {
              --space-2: 0.5rem;
              --space-4: 1rem;
              --radius: 1rem;
            }
        """.trimIndent()
        Concept.CONDITION -> """
            .card { padding: 1rem; }
            @media (min-width: 48rem) {
              .card { padding: 2rem; }
            }
        """.trimIndent()
        Concept.LOOP -> """
            .stack > * + * {
              margin-block-start: 1rem;
            }
        """.trimIndent()
        Concept.FUNCTION -> """
            .button {
              min-height: 48px;
              padding-inline: 1.25rem;
              border-radius: 999px;
              transition: transform 180ms ease;
            }
            .button:active { transform: scale(0.97); }
        """.trimIndent()
        Concept.COLLECTION -> """
            .grid {
              display: grid;
              grid-template-columns: repeat(auto-fit, minmax(16rem, 1fr));
              gap: 1rem;
            }
        """.trimIndent()
        Concept.CLASS -> """
            .card {
              background: rgb(255 255 255 / 0.06);
              border: 1px solid rgb(255 255 255 / 0.12);
              backdrop-filter: blur(16px);
            }
        """.trimIndent()
        Concept.ERROR -> """
            .error {
              color: #ff8d9e;
              border: 1px solid currentColor;
              padding: 0.75rem 1rem;
              border-radius: 0.75rem;
            }
        """.trimIndent()
        Concept.API -> """
            .skeleton {
              background: linear-gradient(90deg, #102646, #193459, #102646);
              background-size: 200% 100%;
              animation: shimmer 1.4s infinite;
            }
        """.trimIndent()
        Concept.TEST -> """
            @media (prefers-reduced-motion: reduce) {
              *, *::before, *::after {
                animation-duration: 0.01ms !important;
                transition-duration: 0.01ms !important;
              }
            }
        """.trimIndent()
        Concept.ALGORITHM -> """
            .layout {
              display: flex;
              flex-wrap: wrap;
              gap: 1rem;
              align-items: center;
              justify-content: space-between;
            }
        """.trimIndent()
    }

    private fun shell(c: Concept): String = when (c) {
        Concept.HELLO -> """
            echo "Halo, LightCode!"
        """.trimIndent()
        Concept.VARIABLES -> """
            nama="Ari"
            skor=0
            echo "${'$'}nama ${'$'}((skor + 10))"
        """.trimIndent()
        Concept.CONDITION -> """
            skor=78
            if [ "${'$'}skor" -ge 75 ]; then
              echo "Lulus"
            else
              echo "Belajar lagi"
            fi
        """.trimIndent()
        Concept.LOOP -> """
            total=0
            for i in 1 2 3 4; do
              total=${'$'}((total + i))
            done
            echo "${'$'}total"
        """.trimIndent()
        Concept.FUNCTION -> """
            rata_rata() {
              echo ${'$'}(( (${'$'}1 + ${'$'}2) / 2 ))
            }
            rata_rata 80 90
        """.trimIndent()
        Concept.COLLECTION -> """
            for topik in logika kode proyek; do
              echo "${'$'}topik"
            done
        """.trimIndent()
        Concept.CLASS -> """
            case "${'$'}1" in
              status) echo "aktif" ;;
              reset) echo "reset" ;;
              *) echo "perintah tidak dikenal" ;;
            esac
        """.trimIndent()
        Concept.ERROR -> """
            if ! grep -q "flag" laporan.txt; then
              echo "Data tidak ditemukan" >&2
              exit 1
            fi
        """.trimIndent()
        Concept.API -> """
            status=${'$'}(curl -s -o response.json -w "%{http_code}" https://example.com/api)
            if [ "${'$'}status" -ge 400 ]; then
              echo "Gagal memuat" >&2
            fi
        """.trimIndent()
        Concept.TEST -> """
            hasil=${'$'}(rata_rata 80 90)
            [ "${'$'}hasil" -eq 85 ] && echo "OK" || echo "GAGAL"
        """.trimIndent()
        Concept.ALGORITHM -> """
            terbesar=${'$'}(printf '%s\n' 12 7 25 9 | sort -n | tail -1)
            echo "${'$'}terbesar"
        """.trimIndent()
    }

    private fun sql(c: Concept): String = when (c) {
        Concept.HELLO -> """
            SELECT 'Halo, LightCode!' AS pesan;
        """.trimIndent()
        Concept.VARIABLES -> """
            SELECT id, nama, skor
            FROM pengguna
            WHERE skor >= 75;
        """.trimIndent()
        Concept.CONDITION -> """
            SELECT nama,
                   CASE WHEN skor >= 75 THEN 'Lulus' ELSE 'Belajar lagi' END AS status
            FROM pengguna;
        """.trimIndent()
        Concept.LOOP -> """
            SELECT tanggal, SUM(xp) AS total_xp
            FROM aktivitas
            GROUP BY tanggal
            ORDER BY tanggal;
        """.trimIndent()
        Concept.FUNCTION -> """
            CREATE FUNCTION rata_rata(a NUMERIC, b NUMERIC)
            RETURNS NUMERIC LANGUAGE SQL AS $$
              SELECT (a + b) / 2;
            $$;
        """.trimIndent()
        Concept.COLLECTION -> """
            SELECT p.nama, COUNT(l.id) AS level_selesai
            FROM pengguna p
            LEFT JOIN progres l ON l.user_id = p.id AND l.selesai = TRUE
            GROUP BY p.id, p.nama;
        """.trimIndent()
        Concept.CLASS -> """
            CREATE TABLE progres (
              user_id UUID NOT NULL,
              level INT NOT NULL,
              selesai BOOLEAN NOT NULL DEFAULT FALSE,
              PRIMARY KEY (user_id, level)
            );
        """.trimIndent()
        Concept.ERROR -> """
            BEGIN;
            UPDATE saldo SET jumlah = jumlah - 100 WHERE id = 1;
            -- Jika ada error, ROLLBACK; jika sukses, COMMIT.
            COMMIT;
        """.trimIndent()
        Concept.API -> """
            SELECT id, nama
            FROM pengguna
            WHERE aktif = TRUE
            ORDER BY dibuat_pada DESC
            LIMIT 20;
        """.trimIndent()
        Concept.TEST -> """
            SELECT COUNT(*) AS jumlah
            FROM progres
            WHERE user_id = 'demo' AND selesai = TRUE;
            """.trimIndent()
        Concept.ALGORITHM -> """
            SELECT nama, skor,
                   RANK() OVER (ORDER BY skor DESC) AS peringkat
            FROM pengguna;
        """.trimIndent()
    }
}
