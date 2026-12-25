package com.example.wastatushduploader

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var root: LinearLayout
    private lateinit var webView: WebView
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var selectedMediaUri: Uri? = null

    private val PICK_MEDIA = 5101
    private val WHATSAPP_WEB = "https://web.whatsapp.com/"

    private val green = 0xFF075E54.toInt()
    private val dark = 0xFF202124.toInt()
    private val gray = 0xFF5F6368.toInt()
    private val pale = 0xFFE8F5E9.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun makeText(value: String, size: Float, color: Int = dark): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
        }
    }

    private fun makeButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { onClick() }
        }
    }

    private fun baseLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
    }

    private fun showHome() {
        root = baseLayout()

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(24), dp(18), dp(24))
            setBackgroundColor(green)
        }
        hero.addView(makeText("WA STATUS HD", 24f, 0xFFFFFFFF.toInt()).apply {
            gravity = Gravity.CENTER
        })
        hero.addView(makeText("Uploader", 17f, 0xFFE0F2F1.toInt()).apply {
            gravity = Gravity.CENTER
        })
        hero.addView(makeText("Pilih media • Hubungkan WhatsApp • Bagikan ke Status", 12f, 0xFFFFFFFF.toInt()).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        })

        content.addView(hero)
        content.addView(makeText("1. Pilih metode login", 18f).apply {
            setPadding(0, dp(22), 0, dp(6))
        })
        content.addView(makeText(
            "Kedua tombol membuka WhatsApp Web resmi. Metode penautan yang tersedia ditentukan oleh WhatsApp.",
            13f, gray
        ))

        content.addView(makeButton("Login dengan QR Code") {
            launchWhatsApp("qr")
        })
        content.addView(makeButton("Login dengan nomor telepon / Pairing Code") {
            launchWhatsApp("phone")
        })

        content.addView(makeText("2. Pilih media dari galeri", 18f).apply {
            setPadding(0, dp(22), 0, dp(6))
        })
        content.addView(makeText(
            "Pilih satu foto atau video. File dipertahankan apa adanya oleh aplikasi; WhatsApp tetap dapat memproses media saat dikirim.",
            13f, gray
        ))
        content.addView(makeButton("Pilih foto / video") {
            openMediaPicker()
        })

        val preview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = View.GONE
            contentDescription = "Pratinjau media terpilih"
        }
        content.addView(preview)

        val selectedLabel = makeText("Belum ada media dipilih.", 13f, gray).apply {
            setPadding(0, dp(8), 0, dp(8))
        }
        content.addView(selectedLabel)

        val continueButton = makeButton("Buka WhatsApp Web untuk upload") {
            if (selectedMediaUri == null) {
                Toast.makeText(this, "Pilih foto atau video terlebih dahulu.", Toast.LENGTH_SHORT).show()
            } else {
                launchWhatsApp("selected")
            }
        }
        content.addView(continueButton)

        if (selectedMediaUri != null) {
            selectedLabel.text = "Media sudah dipilih. Buka WhatsApp Web, masuk ke chat diri sendiri, lalu lampirkan media."
            preview.visibility = View.VISIBLE
            try {
                contentResolver.openInputStream(selectedMediaUri!!)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) preview.setImageBitmap(bitmap)
                    else preview.visibility = View.GONE
                }
            } catch (_: Exception) {
                preview.visibility = View.GONE
            }
        }

        content.addView(makeText(
            "Catatan: setelah media terkirim ke chat diri sendiri, buka media dan gunakan Bagikan → Status Saya jika opsi tersebut tersedia. Periksa pratinjau dan publikasikan secara manual.",
            12f, gray
        ).apply { setPadding(0, dp(18), 0, 0) })

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun openMediaPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try {
            startActivityForResult(intent, PICK_MEDIA)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Pemilih media tidak tersedia.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchWhatsApp(mode: String) {
        showWeb()
        val note = when (mode) {
            "qr" -> "Login QR: pindai QR dari WhatsApp di HP. Jika halaman menawarkan pilihan lain, ikuti petunjuk WhatsApp."
            "phone" -> "Login nomor: pilih 'Link with phone number instead' di halaman WhatsApp Web jika opsi itu tersedia. WhatsApp akan membuat pairing code resmi."
            else -> "Media sudah dipilih di aplikasi. Di WhatsApp Web, buka chat diri sendiri dan tekan lampiran. Jika pemilih file muncul, aplikasi akan menawarkan media terpilih."
        }
        Toast.makeText(this, note, Toast.LENGTH_LONG).show()
    }

    private fun showWeb() {
        root = baseLayout()

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(green)
        }
        toolbar.addView(makeText("WA Status HD Uploader", 18f, 0xFFFFFFFF.toInt()))
        toolbar.addView(makeText(
            "Untuk pairing nomor, pilih 'Link with phone number instead' jika tersedia.",
            11f, 0xFFE0F2F1.toInt()
        ))

        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(makeButton("Beranda") { showHome() }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        buttons.addView(makeButton("Muat ulang") { webView.reload() }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        buttons.addView(makeButton("Chrome") { openInChrome() }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(false)
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.userAgentString =
                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url ?: return false
                    val host = url.host ?: return false
                    val allowed = host == "whatsapp.com" || host.endsWith(".whatsapp.com")
                    if (url.scheme == "https" && allowed) return false
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, url))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(this@MainActivity, "Tidak ada aplikasi untuk membuka tautan.", Toast.LENGTH_SHORT).show()
                    }
                    return true
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    view: WebView?,
                    callback: ValueCallback<Array<Uri>>?,
                    params: FileChooserParams?
                ): Boolean {
                    filePathCallback?.onReceiveValue(null)
                    filePathCallback = callback

                    val chosen = selectedMediaUri
                    if (chosen != null) {
                        filePathCallback?.onReceiveValue(arrayOf(chosen))
                        filePathCallback = null
                        selectedMediaUri = null
                        Toast.makeText(this@MainActivity, "Media terpilih diserahkan ke WhatsApp Web.", Toast.LENGTH_SHORT).show()
                        return true
                    }

                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                        putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    return try {
                        startActivityForResult(intent, PICK_MEDIA)
                        true
                    } catch (_: ActivityNotFoundException) {
                        filePathCallback = null
                        Toast.makeText(this@MainActivity, "Pemilih file tidak tersedia.", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
            }
        }

        root.addView(toolbar)
        root.addView(buttons)
        root.addView(webView)
        setContentView(root)
        webView.loadUrl(WHATSAPP_WEB)
    }

    private fun openInChrome() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(WHATSAPP_WEB)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Browser tidak ditemukan.", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Deprecated in Android API, retained for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_MEDIA) {
            val uri = if (resultCode == Activity.RESULT_OK) data?.data else null
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) { }
                if (filePathCallback != null) {
                    filePathCallback?.onReceiveValue(arrayOf(uri))
                    filePathCallback = null
                    Toast.makeText(this, "Media dipilih.", Toast.LENGTH_SHORT).show()
                } else {
                    selectedMediaUri = uri
                    showHome()
                }
            } else {
                filePathCallback?.onReceiveValue(null)
                filePathCallback = null
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else showHome()
    }

    override fun onDestroy() {
        filePathCallback?.onReceiveValue(null)
        filePathCallback = null
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
