package com.tercmd.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.*
import android.content.Intent
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var input: EditText
    private lateinit var scroll: ScrollView
    private lateinit var status: TextView
    private var shell: Process? = null
    private var shellWriter: BufferedWriter? = null
    private val history = mutableListOf<String>()
    private var historyIndex = 0
    private val green = Color.rgb(105, 220, 130)
    private val background = Color.rgb(11, 16, 13)
    private val panel = Color.rgb(20, 29, 23)
    private val maxOutputChars = 60000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        append("TERCMD 0.2.0")
        append("Android command-line environment • no root")
        append("Ketik help untuk bantuan. Perintah berjalan sebagai UID aplikasi.")
        startShell()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(background)
            setPadding(dp(12), dp(12), dp(12), dp(10))
        }
        root.addView(TextView(this).apply {
            text = "TERCMD"
            textSize = 23f
            setTextColor(green)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "LINUX + WINDOWS REMOTE  /  v0.3.0"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(2), 0, dp(10))
        })
        root.addView(Button(this).apply {
            text = "CONNECT TO WINDOWS LAPTOP VIA SSH"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(38, 92, 145))
            setOnClickListener { startActivity(Intent(this@MainActivity, WindowsSshActivity::class.java)) }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46)))
        scroll = ScrollView(this).apply {
            setBackgroundColor(panel)
            isFillViewport = true
        }
        output = TextView(this).apply {
            setTextColor(Color.rgb(222, 232, 224))
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        scroll.addView(output)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        status = TextView(this).apply {
            text = "● SHELL STARTING"
            textSize = 11f
            setTextColor(green)
            setPadding(0, dp(8), 0, dp(5))
        }
        root.addView(status)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        input = EditText(this).apply {
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            hint = "command..."
            textSize = 14f
            typeface = Typeface.MONOSPACE
            singleLine = true
            imeOptions = EditorInfo.IME_ACTION_SEND
            setPadding(dp(10), dp(7), dp(10), dp(7))
            setBackgroundColor(panel)
        }
        row.addView(input, LinearLayout.LayoutParams(0, dp(48), 1f))
        row.addView(Button(this).apply {
            text = "RUN"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(38, 125, 66))
            setOnClickListener { submitCommand() }
        }, LinearLayout.LayoutParams(dp(76), dp(48)))
        root.addView(row)

        val shortcuts = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        listOf("↑", "↓", "HISTORY", "CLEAR").forEach { key ->
            shortcuts.addView(TextView(this).apply {
                text = key
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(Color.LTGRAY)
                setPadding(dp(8), dp(10), dp(8), dp(5))
                setOnClickListener {
                    when (key) {
                        "↑" -> navigateHistory(-1)
                        "↓" -> navigateHistory(1)
                        "HISTORY" -> history.forEachIndexed { index, item -> append("${index + 1}  $item") }
                        "CLEAR" -> output.text = ""
                    }
                }
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        root.addView(shortcuts)
        input.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEND || action == EditorInfo.IME_NULL) {
                submitCommand()
                true
            } else false
        }
        setContentView(root)
    }

    private fun startShell() {
        thread(name = "tercmd-shell-start") {
            try {
                val process = ProcessBuilder("/system/bin/sh")
                    .directory(filesDir)
                    .redirectErrorStream(true)
                    .start()
                shell = process
                shellWriter = BufferedWriter(OutputStreamWriter(process.outputStream))
                val reader = BufferedReader(InputStreamReader(process.inputStream))
                runOnUiThread {
                    status.text = "● SHELL CONNECTED  •  UID ${android.os.Process.myUid()}"
                    status.setTextColor(green)
                    append("Shell aktif. Direktori awal: ${filesDir.absolutePath}")
                }
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val text = line ?: continue
                    runOnUiThread { append(text) }
                }
                val code = process.waitFor()
                runOnUiThread {
                    status.text = "● SHELL STOPPED (exit $code)"
                    status.setTextColor(Color.YELLOW)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "● SHELL ERROR"
                    status.setTextColor(Color.RED)
                    append("Gagal memulai shell: ${e.message}")
                }
            }
        }
    }

    private fun submitCommand() {
        val command = input.text.toString()
        if (command.isBlank()) return
        input.text.clear()
        history.add(command)
        historyIndex = history.size
        append("tercmd $ $command")
        when (command.trim()) {
            "clear", "cls" -> output.text = ""
            "help" -> showHelp()
            "history" -> history.forEachIndexed { index, item -> append("${index + 1}  $item") }
            "exit" -> {
                append("Gunakan tombol kembali untuk menutup aplikasi; shell tetap dikelola aplikasi.")
                sendToShell("exit")
            }
            else -> sendToShell(command)
        }
    }

    private fun sendToShell(value: String) {
        thread(name = "tercmd-shell-input") {
            try {
                val writer = shellWriter
                if (writer == null) {
                    runOnUiThread { append("Shell belum siap atau sudah berhenti.") }
                    return@thread
                }
                synchronized(writer) {
                    writer.write(value)
                    if (!value.endsWith("\n") && value != "\u0003" && value != "\t") writer.newLine()
                    writer.flush()
                }
            } catch (e: Exception) {
                runOnUiThread { append("Input error: ${e.message}") }
            }
        }
    }

    private fun navigateHistory(direction: Int) {
        if (history.isEmpty()) return
        historyIndex = (historyIndex + direction).coerceIn(0, history.size)
        input.setText(if (historyIndex == history.size) "" else history[historyIndex])
        input.setSelection(input.text.length)
    }

    private fun showHelp() {
        append(
            """
Perintah aplikasi:
  help       bantuan
  clear      bersihkan layar
  history    tampilkan riwayat perintah
  exit       hentikan shell

Perintah shell Android (tergantung perangkat):
  pwd, cd, ls, cat, echo, mkdir, cp, mv, rm, grep, find
  id, uname, getprop, df, ps

Catatan:
  • Ini shell Android, bukan Windows CMD atau WSL.
  • Akses file dibatasi sandbox Android.
  • Tidak berjalan sebagai root.
  • Ubuntu/Debian memerlukan PRoot + rootfs (belum tersedia).
  • CTRL+C/TAB memerlukan dukungan terminal perangkat.
""".trimIndent()
        )
    }

    private fun append(line: String) {
        output.append(line)
        output.append("\n")
        if (output.length() > maxOutputChars) {
            output.text = output.text.substring(output.length() - maxOutputChars / 2)
        }
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    override fun onDestroy() {
        try { shellWriter?.close() } catch (_: Exception) {}
        shell?.destroy()
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
