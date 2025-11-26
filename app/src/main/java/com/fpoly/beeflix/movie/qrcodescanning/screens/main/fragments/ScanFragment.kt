package com.fpoly.beeflix.movie.qrcodescanning.screens.main.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.location.LocationManager
import android.net.*
import android.net.wifi.WifiNetworkSpecifier
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.camera.core.*
import androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import androidx.fragment.app.viewModels
import com.fpoly.beeflix.movie.qrcodescanning.base.BaseFragment
import com.fpoly.beeflix.movie.qrcodescanning.databinding.FragmentScanBinding
import com.fpoly.beeflix.movie.qrcodescanning.screens.main.viewmodel.QrHistoryViewModel
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.io.InputStream

class ScanFragment : BaseFragment<FragmentScanBinding>() {

    private val viewModel: QrHistoryViewModel by viewModels()

    private var camera: Camera? = null
    private var processing = false
    private var scanned = false

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkAppPermissions()
//        setupFlash()

        binding.btnPickImage.setOnClickListener { pickImageLauncher.launch("image/*") }
    }

    private val requiredPermissions = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.ACCESS_FINE_LOCATION
    )
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun showWifiDialog(ssid: String, pass: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Mạng WiFi được tìm thấy")
            .setMessage("SSID: $ssid\nMật khẩu: $pass")
            .setPositiveButton("Copy mật khẩu") { _, _ ->
                copyToClipboard(pass)
                showToast("Đã copy mật khẩu!")
            }
            .setNegativeButton("Mở cài đặt WiFi") { _, _ ->
                openWifiSettings()
            }
            .setNeutralButton("Đóng", null)
            .show()
    }
    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("WiFi Password", text)
        clipboard.setPrimaryClip(clip)
    }
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun openWifiSettings() {
        try {
            val intent = Intent(android.provider.Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
            startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)
            startActivity(intent)
        }
    }
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun checkAppPermissions() {
        val missing = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(requireContext(), it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(requireActivity(), missing.toTypedArray(), 123)
        } else {
            startCamera()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        if (requestCode == 123) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startCamera()
            } else {
                showToast("App cần quyền CAMERA & LOCATION để hoạt động")
            }
        }
    }

    // ================================================================
    // PICK IMAGE
    // ================================================================
    @RequiresApi(Build.VERSION_CODES.Q)
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) decodeFromImage(uri)
        else showToast("Không chọn ảnh!")
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun decodeFromImage(uri: Uri) {
        try {
            val bitmap = loadBitmapCompat(uri) ?: return showToast("Không đọc được ảnh")

            val rotation = getRotation(uri)
            val resized = resizeBitmap(bitmap, 1280)

            val image = InputImage.fromBitmap(resized, rotation)
            val scanner = BarcodeScanning.getClient()

            scanner.process(image)
                .addOnSuccessListener { list ->
                    if (list.isEmpty()) {
                        showToast("Ảnh không chứa mã QR!")
                        return@addOnSuccessListener
                    }
                    handleBarcodeSafely(list.first())
                }
                .addOnFailureListener { showToast("Không thể đọc ảnh!") }

        } catch (e: Exception) {
            e.printStackTrace()
            showToast("Lỗi xử lý ảnh!")
        }
    }

    private fun loadBitmapCompat(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(requireContext().contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            } else {
                val input: InputStream? =
                    requireContext().contentResolver.openInputStream(uri)
                BitmapFactory.decodeStream(input)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun getRotation(uri: Uri): Int {
        return try {
            val input = requireContext().contentResolver.openInputStream(uri)
            val exif = ExifInterface(input!!)
            when (exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } catch (e: Exception) {
            0
        }
    }

    private fun resizeBitmap(src: Bitmap, maxSize: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxSize && h <= maxSize) return src

        val ratio = w.toFloat() / h.toFloat()
        val newW: Int
        val newH: Int

        if (ratio > 1) {
            newW = maxSize
            newH = (maxSize / ratio).toInt()
        } else {
            newH = maxSize
            newW = (maxSize * ratio).toInt()
        }
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }

    // ================================================================
    // CAMERA
    // ================================================================
    @RequiresApi(Build.VERSION_CODES.Q)
    @SuppressLint("UnsafeOptInUsageError")
    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(requireContext())

        providerFuture.addListener({
            val provider = providerFuture.get()

            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(binding.previewView.surfaceProvider)

            val selector = CameraSelector.DEFAULT_BACK_CAMERA

            val analyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analyzer.setAnalyzer(
                ContextCompat.getMainExecutor(requireContext())
            ) { img -> processImageProxy(img) }

            provider.unbindAll()
            camera = provider.bindToLifecycle(
                this, selector, preview, analyzer
            )

        }, ContextCompat.getMainExecutor(requireContext()))
    }

    override fun onPause() {
        stopCamera()
        super.onPause()
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onResume() {
        super.onResume()
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) startCamera()
    }

    private fun stopCamera() {
        runCatching {
            val provider = ProcessCameraProvider.getInstance(requireContext()).get()
            provider.unbindAll()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    @OptIn(ExperimentalGetImage::class)
    private fun processImageProxy(imageProxy: ImageProxy) {
        if (processing || scanned) {
            imageProxy.close()
            return
        }

        val img = imageProxy.image ?: run {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(img, imageProxy.imageInfo.rotationDegrees)
        val scanner = BarcodeScanning.getClient()

        processing = true

        scanner.process(image)
            .addOnSuccessListener { list ->
                if (list.isNotEmpty()) {
                    scanned = true
                    handleBarcodeSafely(list.first())
                }
            }
            .addOnCompleteListener {
                processing = false
                imageProxy.close()
            }
    }

    // ================================================================
    // SAFE HANDLER
    // ================================================================
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun handleBarcodeSafely(barcode: Barcode) {
        when (barcode.valueType) {
            Barcode.TYPE_WIFI -> barcode.wifi?.let { handleWifi(it) }
            Barcode.TYPE_URL -> barcode.url?.let { handleUrl(it) }
            Barcode.TYPE_PHONE -> barcode.phone?.let { handlePhone(it) }
            Barcode.TYPE_SMS -> barcode.sms?.let { handleSms(it) }
            Barcode.TYPE_GEO -> barcode.geoPoint?.let { handleGeo(it) }
            Barcode.TYPE_CONTACT_INFO -> barcode.contactInfo?.let { handleContact(it) }
            else -> handleText(barcode.rawValue ?: "")
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun handleWifi(wifi: Barcode.WiFi) {
        val ssid = wifi.ssid ?: return showToast("QR không có SSID!")
        val pass = wifi.password ?: ""

        saveToHistory("WiFi: $ssid / $pass")

        showWifiDialog(ssid, pass)
    }

    private fun isLocationEnabled(): Boolean {
        val lm = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    private fun askEnableLocation() {
        AlertDialog.Builder(requireContext())
            .setMessage("Bạn cần bật vị trí (GPS) để kết nối WiFi.")
            .setPositiveButton("Bật") { _, _ ->
                startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun handleUrl(url: Barcode.UrlBookmark) {
        val link = url.url ?: return showToast("URL không hợp lệ")

        saveToHistory(link)

        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
        } catch (e: Exception) {
            showToast("Không thể mở URL")
        }
    }

    private fun handlePhone(phone: Barcode.Phone) {
        val number = phone.number ?: return showToast("Không có số điện thoại")

        saveToHistory(number)

        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
        } catch (e: Exception) {
            showToast("Không thể mở ứng dụng gọi điện")
        }
    }

    private fun handleSms(sms: Barcode.Sms) {
        val number = sms.phoneNumber ?: return showToast("Không có số điện thoại gửi SMS")
        val message = sms.message ?: ""

        saveToHistory("SMS to: $number")

        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number"))
            intent.putExtra("sms_body", message)
            startActivity(intent)
        } catch (e: Exception) {
            showToast("Không thể mở SMS")
        }
    }

    private fun handleGeo(geo: Barcode.GeoPoint) {
        val lat = geo.lat
        val lng = geo.lng

        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) {
            return showToast("Tọa độ không hợp lệ")
        }

        val uri = "geo:$lat,$lng"
        saveToHistory(uri)

        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
        } catch (e: Exception) {
            showToast("Không tìm thấy app bản đồ")
        }
    }

    private fun handleContact(contact: Barcode.ContactInfo) {
        val name = contact.name?.formattedName ?: "Không tên"
        val phone = contact.phones.firstOrNull()?.number ?: ""

        saveToHistory("Contact: $name - $phone")

        val intent = Intent(Intent.ACTION_INSERT).apply {
            type = ContactsContract.Contacts.CONTENT_TYPE
            putExtra(ContactsContract.Intents.Insert.NAME, name)
            putExtra(ContactsContract.Intents.Insert.PHONE, phone)
        }
        startActivity(intent)
    }

    private fun handleText(text: String) {
        saveToHistory(text)
        showResult(text)
    }

    // ================================================================
    // RESULT + HISTORY
    // ================================================================
    private fun saveToHistory(text: String) {
        viewModel.insert("SCAN", text, null)
    }

    private fun showResult(text: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Kết quả QR")
            .setMessage(text)
            .setPositiveButton("Copy") { _, _ ->
                val clip = android.content.ClipData.newPlainText("QR", text)
                val clipboard = requireContext()
                    .getSystemService(Context.CLIPBOARD_SERVICE)
                        as android.content.ClipboardManager
                clipboard.setPrimaryClip(clip)
            }
            .setNegativeButton("Quét lại") { _, _ ->
                scanned = false
            }
            .show()
    }

    private fun showToast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }
}
