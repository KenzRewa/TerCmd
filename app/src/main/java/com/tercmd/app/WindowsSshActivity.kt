package com.tercmd.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.*
import com.jcraft.jsch.ChannelShell
import com.jcraft.jsch.JSch
import com.jcraft.jsch.UserInfo
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class WindowsSshActivity : Activity() {
    private lateinit var host: EditText
    private lateinit var username: EditText
    private lateinit var password: EditText
    private lateinit var output: TextView
    private lateinit var command: EditText
    private lateinit var status: TextView
    private var writer: BufferedWriter? = null
    private var channel: ChannelShell? = null
    private var session: com.jcraft.jsch.Session? = null
    private val green = Color.rgb(105, 220, 130)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 16)
            setBackgroundColor(Color.rgb(11, 16, 13))
        }
        root.addView(TextView(this).apply {
            text = "TERCMD / WINDOWS SSH"
            textSize = 21f
            setTextColor(green)
            typeface = Typeface.DEFAULT_BOLD
        })
        host = field("Laptop IP address (contoh 192.168.1.10)", root)
        username = field("Windows username", root)
        password = field("Windows password", root, true)
        root.addView(Button(this).apply {
            text = "CONNECT"
            setOnClickListener { connect() }
        })
        status = TextView(this).apply {
            text = "Belum terhubung"
            setTextColor(Color.LTGRAY)
            setPadding(0, 10, 0, 8)
        }
        root.addView(status)
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(20, 29, 23)) }
        output = TextView(this).apply {
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
            setTextIsSelectable(true)
        }
        scroll.addView(output)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        command = EditText(this).apply {
            hint = "CMD / PowerShell command"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            singleLine = true
            imeOptions = EditorInfo.IME_ACTION_SEND
        }
        row.addView(command, LinearLayout.LayoutParams(0, 52, 1f))
        row.addView(Button(this).apply {
            text = "SEND"
            setOnClickListener { sendCommand() }
        })
        root.addView(row)
        command.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEND || action == EditorInfo.IME_NULL) {
                sendCommand(); true
            } else false
        }
        setContentView(root)
        append("Masukkan IP laptop, username Windows, dan password akun Windows.")
        append("Pastikan HP dan laptop satu jaringan Wi-Fi atau gunakan VPN yang aman.")
    }

    private fun field(hintText: String, root: LinearLayout, secret: Boolean = false): EditText {
        val edit = EditText(this).apply {
            hint = hintText
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            textSize = 14f
            if (secret) inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            singleLine = true
        }
        root.addView(edit, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 52))
        return edit
    }

    private fun connect() {
        val h = host.text.toString().trim()
        val u = username.text.toString().trim()
        val p = password.text.toString()
        if (h.isBlank() || u.isBlank() || p.isBlank()) {
            Toast.makeText(this, "Isi IP, username, dan password.", Toast.LENGTH_SHORT).show()
            return
        }
        status.text = "Menghubungkan..."
        thread(name = "tercmd-ssh-connect") {
            try {
                val jsch = JSch()
                val s = jsch.getSession(u, h, 22)
                s.setPassword(p)
                s.setConfig("StrictHostKeyChecking", "ask")
                s.userInfo = object : UserInfo {
                    override fun getPassword() = p
                    override fun getPassphrase(): String? = null
                    override fun promptPassword(message: String?) = true
                    override fun promptPassphrase(message: String?) = false
                    override fun promptYesNo(message: String?): Boolean {
                        var accepted = false
                        val latch = CountDownLatch(1)
                        runOnUiThread {
                            AlertDialog.Builder(this@WindowsSshActivity)
                                .setTitle("Verifikasi SSH host key")
                                .setMessage((message ?: "Konfirmasi host key") + "\n\nTerima hanya jika IP ini benar-benar laptop milikmu.")
                                .setPositiveButton("Trust this host") { _, _ -> accepted = true; latch.countDown() }
                                .setNegativeButton("Cancel") { _, _ -> latch.countDown() }
                                .setOnCancelListener { latch.countDown() }
                                .show()
                        }
                        latch.await(90, TimeUnit.SECONDS)
                        return accepted
                    }
                    override fun showMessage(message: String?) {
                        runOnUiThread { Toast.makeText(this@WindowsSshActivity, message ?: "", Toast.LENGTH_LONG).show() }
                    }
                }
                s.connect(15000)
                val ch = s.openChannel("shell") as ChannelShell
                ch.setPty(true)
                val out = ch.outputStream
                ch.connect(10000)
                session = s
                channel = ch
                writer = BufferedWriter(OutputStreamWriter(out))
                val reader = BufferedReader(InputStreamReader(ch.inputStream))
                runOnUiThread {
                    status.text = "● SSH CONNECTED: $u@$h"
                    status.setTextColor(green)
                    append("Terhubung ke Windows melalui OpenSSH.")
                    append("Ketik cmd untuk CMD atau powershell untuk PowerShell.")
                }
                val buffer = CharArray(2048)
                while (true) {
                    val count = reader.read(buffer)
                    if (count < 0) break
                    val chunk = String(buffer, 0, count)
                    runOnUiThread { append(chunk, false) }
                }
                runOnUiThread { status.text = "SSH disconnected" }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "● SSH ERROR"
                    append("Koneksi gagal: ${e.message}")
                    append("Periksa IP, kredensial, port 22, firewall, dan OpenSSH Server.")
                }
            }
        }
    }

    private fun sendCommand() {
        val line = command.text.toString()
        if (line.isBlank()) return
        command.text.clear()
        try {
            synchronized(this) {
                val w = writer ?: throw IllegalStateException("Belum terhubung.")
                w.write(line)
                w.newLine()
                w.flush()
            }
        } catch (e: Exception) { append("Input error: ${e.message}") }
    }

    private fun append(text: String, newline: Boolean = true) {
        output.append(text + if (newline) "\n" else "")
    }

    override fun onDestroy() {
        try { channel?.disconnect() } catch (_: Exception) {}
        try { session?.disconnect() } catch (_: Exception) {}
        super.onDestroy()
    }
}
