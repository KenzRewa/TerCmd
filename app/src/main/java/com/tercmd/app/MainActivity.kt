package com.tercmd.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.File

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var input: EditText
    private lateinit var scroll: ScrollView
    private lateinit var prompt: TextView
    private var currentDir: File? = null
    private val history = mutableListOf<String>()
    private val green = Color.rgb(91, 190, 112)
    private val bg = Color.rgb(15, 20, 17)
    private val panel = Color.rgb(24, 32, 27)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentDir = filesDir
        buildUi()
        printLine("TERCMD 0.1.0 — Professional Linux Terminal")
        printLine("Android shell mode • tanpa root • sandbox aplikasi")
        printLine("Ketik 'help' untuk daftar perintah.")
        printLine("Catatan: ini shell Android, bukan Ubuntu/WSL.")
        updatePrompt()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(14), dp(12), dp(14), dp(10))
        }
        root.addView(TextView(this).apply {
            text = "TERCMD  /  TERMINAL"
            textSize = 18f
            setTextColor(green)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "LOCAL ANDROID SHELL  •  NO ROOT"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(4), 0, dp(10))
        })
        scroll = ScrollView(this).apply { setBackgroundColor(panel); isFillViewport = true }
        output = TextView(this).apply {
            setTextColor(Color.rgb(220, 230, 222))
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        scroll.addView(output)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        prompt = TextView(this).apply {
            setTextColor(green); textSize = 12f; typeface = Typeface.MONOSPACE
            setPadding(0, dp(10), 0, dp(3))
        }
        root.addView(prompt)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        input = EditText(this).apply {
            setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
            hint = "Masukkan perintah..."; textSize = 14f
            typeface = Typeface.MONOSPACE; singleLine = true
            imeOptions = EditorInfo.IME_ACTION_SEND
            setPadding(dp(10), dp(8), dp(10), dp(8)); setBackgroundColor(panel)
        }
        row.addView(input, LinearLayout.LayoutParams(0, dp(48), 1f))
        row.addView(Button(this).apply {
            text = "RUN"; setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(39, 115, 63))
            setOnClickListener { runCommand() }
        }, LinearLayout.LayoutParams(dp(82), dp(48)))
        root.addView(row)
        input.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEND) { runCommand(); true } else false
        }
        setContentView(root)
    }

    private fun runCommand() {
        val command = input.text.toString().trim()
        if (command.isEmpty()) return
        input.text.clear()
        history.add(command)
        printLine("${prompt.text} $command")
        when {
            command == "clear" || command == "cls" -> output.text = ""
            command == "help" -> showHelp()
            command == "pwd" -> printLine(currentDir?.absolutePath ?: filesDir.absolutePath)
            command == "whoami" -> printLine("app_${android.os.Process.myUid()}")
            command == "uname" || command == "uname -a" ->
                printLine("Android ${android.os.Build.VERSION.RELEASE} (${android.os.Build.SUPPORTED_ABIS.joinToString()})")
            command.startsWith("cd ") || command == "cd" -> changeDirectory(command)
            command == "history" -> history.forEachIndexed { i, s -> printLine("${i + 1}  $s") }
            else -> executeShell(command)
        }
        updatePrompt()
    }

    private fun changeDirectory(command: String) {
        val target = command.removePrefix("cd").trim()
        val next = when {
            target.isEmpty() || target == "~" -> filesDir
            target == ".." -> currentDir?.parentFile ?: filesDir
            target.startsWith("/") -> File(target)
            else -> File(currentDir, target)
        }
        if (next.exists() && next.isDirectory) currentDir = next.canonicalFile
        else printLine("cd: direktori tidak ditemukan: $target")
    }

    private fun executeShell(command: String) {
        Thread {
            try {
                val proc = ProcessBuilder("/system/bin/sh", "-c", command)
                    .directory(currentDir ?: filesDir).redirectErrorStream(true).start()
                val reader = BufferedReader(InputStreamReader(proc.inputStream))
                val result = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) result.append(line).append('\n')
                val code = proc.waitFor()
                runOnUiThread {
                    if (result.isNotEmpty()) printLine(result.toString().trimEnd())
                    if (code != 0) printLine("[exit code: $code]")
                }
            } catch (e: Exception) {
                runOnUiThread { printLine("TERCMD: ${e.message}") }
            }
        }.start()
    }

    private fun showHelp() {
        printLine("""
Perintah bawaan:
  help          tampilkan bantuan
  clear / cls   bersihkan layar
  pwd           tampilkan direktori aktif
  cd <folder>   pindah direktori
  whoami        tampilkan UID aplikasi
  uname -a      info Android dan arsitektur
  history       riwayat perintah

Perintah shell Android yang mungkin tersedia:
  ls, cat, echo, mkdir, cp, mv, rm, find, grep

Batasan:
  - Akses file dibatasi sandbox Android.
  - Tidak ada akses root atau Windows CMD asli.
  - apt/pkg/WSL belum disediakan dalam versi awal.
""".trimIndent())
    }

    private fun printLine(value: String) {
        output.append(value); output.append("\n")
        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }
    private fun updatePrompt() {
        prompt.text = "tercmd:${currentDir?.absolutePath ?: "/"} $"
    }
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
