package com.foxxy.lightcode.presentation.playground

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.domain.logic.MiniScript
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PlaygroundUiState(
    val code: String = SAMPLE,
    val running: Boolean = false,
    val output: List<String> = emptyList(),
    val error: String? = null,
    val errorLine: Int? = null,
    val steps: Int = 0,
    val hasRun: Boolean = false,
)

class PlaygroundViewModel : ViewModel() {

    private val _state = MutableStateFlow(PlaygroundUiState())
    val state: StateFlow<PlaygroundUiState> = _state.asStateFlow()

    fun updateCode(code: String) = _state.update { it.copy(code = code) }

    fun loadSample(index: Int) {
        val sample = SAMPLES.getOrElse(index) { SAMPLES.first() }
        _state.update {
            it.copy(code = sample.code, output = emptyList(), error = null, errorLine = null, hasRun = false, steps = 0)
        }
    }

    fun run() {
        val current = _state.value
        if (current.running) return
        _state.update { it.copy(running = true, error = null, errorLine = null, output = emptyList(), hasRun = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { MiniScript.run(current.code) }
            _state.update {
                it.copy(
                    running = false,
                    output = result.output,
                    error = result.error,
                    errorLine = result.errorLine,
                    steps = result.steps,
                )
            }
        }
    }

    fun clearOutput() = _state.update {
        it.copy(output = emptyList(), error = null, errorLine = null, hasRun = false, steps = 0)
    }

    companion object {
        val SAMPLES = listOf(
            Sample(
                "Dasar",
                "Basics",
                """
                # MiniScript berjalan sepenuhnya di perangkat.
                let nama = "Foxxy"
                let skor = 85
                print "Halo, " + nama
                if skor >= 75 {
                    print "Lulus dengan skor " + skor
                } else {
                    print "Perlu belajar lagi"
                }
                """.trimIndent(),
            ),
            Sample(
                "Perulangan",
                "Loops",
                """
                let total = 0
                for i in range(1, 6) {
                    total = total + i * 10
                    print "Langkah " + i + " => " + total
                }
                print "Total akhir: " + total
                """.trimIndent(),
            ),
            Sample(
                "Fungsi",
                "Functions",
                """
                function nilaiAkhir(tugas, ujian) {
                    return tugas * 0.4 + ujian * 0.6
                }
                let hasil = nilaiAkhir(88, 92)
                print "Nilai akhir: " + hasil
                if hasil >= 80 {
                    print "Target tercapai"
                }
                """.trimIndent(),
            ),
        )
    }
}

data class Sample(
    val titleId: String,
    val titleEn: String,
    val code: String,
)

private val SAMPLE = PlaygroundViewModel.SAMPLES.first().code
