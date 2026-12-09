package com.foxxy.lightcode.presentation.lab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foxxy.lightcode.data.local.LabDao
import com.foxxy.lightcode.data.repository.AuthRepository
import com.foxxy.lightcode.data.repository.LabRepository
import com.foxxy.lightcode.domain.model.CyberLab
import com.foxxy.lightcode.domain.model.LabResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TerminalLine(
    val text: String,
    val kind: Kind = Kind.NORMAL,
) {
    enum class Kind { NORMAL, COMMAND, SUCCESS, ERROR, MUTED }
}

data class LabUiState(
    val lab: CyberLab? = null,
    val lines: List<TerminalLine> = emptyList(),
    val input: String = "",
    val hintsUsed: Int = 0,
    val revealedHints: List<String> = emptyList(),
    val submitting: Boolean = false,
    val result: LabResult? = null,
    val completed: Boolean = false,
    val score: Int = 0,
    val error: String? = null,
)

class LabViewModel(
    private val labId: String,
    private val authRepository: AuthRepository,
    private val labRepository: LabRepository,
    private val labDao: LabDao,
) : ViewModel() {

    private val lab = labRepository.lab(labId)
    private val _state = MutableStateFlow(
        LabUiState(
            lab = lab,
            lines = listOf(
                TerminalLine(
                    lab?.terminalWelcome ?: "Lab tidak ditemukan.",
                    if (lab == null) TerminalLine.Kind.ERROR else TerminalLine.Kind.MUTED,
                ),
            ),
            error = if (lab == null) "LAB_NOT_FOUND" else null,
        ),
    )
    val state: StateFlow<LabUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.currentUser() ?: return@launch
            val attempt = labDao.get(user.id, labId) ?: return@launch
            _state.update {
                it.copy(
                    completed = attempt.completed,
                    score = attempt.score,
                    hintsUsed = attempt.hintsUsed,
                )
            }
        }
    }

    fun updateInput(value: String) = _state.update { it.copy(input = value) }

    fun runCommand() {
        val current = _state.value
        val command = current.input.trim()
        if (command.isBlank()) return
        val lab = current.lab ?: return
        _state.update {
            it.copy(
                input = "",
                lines = (it.lines + TerminalLine("$ $command", TerminalLine.Kind.COMMAND)).takeLast(250),
            )
        }
        when (command.lowercase()) {
            "help" -> append(helpText(), TerminalLine.Kind.MUTED)
            "clear" -> _state.update { it.copy(lines = emptyList()) }
            "ls", "ls -a", "ls -la" -> append(lab.files.keys.joinToString("\n"), TerminalLine.Kind.NORMAL)
            "hint" -> revealHint(lab)
            "whoami" -> append("analyst@lightcode-lab", TerminalLine.Kind.MUTED)
            "pwd" -> append("/home/analyst/$labId", TerminalLine.Kind.MUTED)
            else -> {
                val parts = command.split(Regex("\\s+"))
                when {
                    parts[0].equals("cat", true) -> {
                        val file = parts.getOrNull(1)
                        val content = file?.let { lab.files[it] }
                        if (content != null) append(content, TerminalLine.Kind.NORMAL)
                        else append("cat: ${file ?: "?"}: file tidak ditemukan", TerminalLine.Kind.ERROR)
                    }
                    parts[0].equals("grep", true) -> {
                        val pattern = parts.getOrNull(1)
                        val file = parts.getOrNull(2)
                        val content = file?.let { lab.files[it] }
                        if (pattern == null || content == null) {
                            append("grep: gunakan grep <pola> <file>", TerminalLine.Kind.ERROR)
                        } else {
                            val matches = content.lines().filter { it.contains(pattern, ignoreCase = true) }
                            append(
                                if (matches.isEmpty()) "(tidak ada baris yang cocok)" else matches.joinToString("\n"),
                                if (matches.isEmpty()) TerminalLine.Kind.MUTED else TerminalLine.Kind.NORMAL,
                            )
                        }
                    }
                    parts[0].equals("curl", true) -> {
                        val path = parts.getOrNull(1)
                        val body = path?.let { lab.endpoints[it] }
                        append(
                            body ?: "curl: endpoint ${path ?: "?"} tidak tersedia di simulasi ini",
                            if (body == null) TerminalLine.Kind.ERROR else TerminalLine.Kind.NORMAL,
                        )
                    }
                    parts[0].equals("submit", true) -> {
                        val flag = command.substringAfter("submit", "").trim()
                        submitFlag(flag)
                    }
                    else -> append("Perintah tidak dikenal. Ketik `help`.", TerminalLine.Kind.ERROR)
                }
            }
        }
    }

    fun submitFlag(flag: String) {
        val current = _state.value
        val lab = current.lab ?: return
        if (current.submitting) return
        if (flag.isBlank()) {
            _state.update { it.copy(error = "FLAG_EMPTY") }
            return
        }
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val user = authRepository.currentUser()
            if (user == null) {
                _state.update { it.copy(submitting = false, error = "SESSION_EXPIRED") }
                return@launch
            }
            val result = labRepository.submitFlag(user.id, lab.id, flag, current.hintsUsed)
            if (result.success) {
                _state.update {
                    it.copy(
                        submitting = false,
                        result = result,
                        completed = true,
                        score = maxOf(it.score, result.score),
                        lines = (it.lines + TerminalLine(
                            "FLAG diterima. +${result.xpAwarded} XP. Skor ${result.score}/100.",
                            TerminalLine.Kind.SUCCESS,
                        )).takeLast(250),
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        submitting = false,
                        error = result.message,
                        lines = (it.lines + TerminalLine(
                            "Flag ditolak. Periksa bukti dan format LC{...}.",
                            TerminalLine.Kind.ERROR,
                        )).takeLast(250),
                    )
                }
            }
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    fun revealHint() {
        _state.value.lab?.let { revealHint(it) }
    }

    private fun revealHint(lab: CyberLab) {
        val current = _state.value
        val hint = lab.hints.getOrNull(current.hintsUsed)
        if (hint == null) {
            append("Semua hint sudah terbuka.", TerminalLine.Kind.MUTED)
            return
        }
        val text = hint.resolve("id")
        _state.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                revealedHints = it.revealedHints + text,
                lines = (it.lines + TerminalLine("Hint ${it.hintsUsed + 1}: $text", TerminalLine.Kind.MUTED)).takeLast(250),
            )
        }
    }

    private fun append(text: String, kind: TerminalLine.Kind) = _state.update {
        it.copy(lines = (it.lines + TerminalLine(text, kind)).takeLast(250))
    }

    private fun helpText(): String = """
        Perintah simulasi:
          ls              daftar file
          cat <file>      baca file
          grep <p> <file> cari pola dalam file
          curl <path>     akses endpoint simulasi
          hint            buka hint (mengurangi skor)
          submit <flag>   kirim flag LC{...}
          clear           bersihkan terminal
        Tidak ada koneksi jaringan nyata di lab ini.
    """.trimIndent()
}
