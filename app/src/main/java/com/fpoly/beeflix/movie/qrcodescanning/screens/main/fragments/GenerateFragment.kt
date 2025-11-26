package com.fpoly.beeflix.movie.qrcodescanning.screens.main.fragments

//noinspection SuspiciousImport
import android.R
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import com.fpoly.beeflix.movie.qrcodescanning.base.BaseFragment
import com.fpoly.beeflix.movie.qrcodescanning.databinding.FragmentGenerateBinding
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import androidx.core.graphics.set
import androidx.core.graphics.createBitmap
import androidx.fragment.app.viewModels
import com.fpoly.beeflix.movie.qrcodescanning.screens.main.viewmodel.QrHistoryViewModel
import java.io.File
import java.io.FileOutputStream
import kotlin.getValue


class GenerateFragment : BaseFragment<FragmentGenerateBinding>() {
    private val viewModel: QrHistoryViewModel by viewModels()
    private var generatedBitmap: Bitmap? = null
    private val STORAGE_PERMISSION = android.Manifest.permission.WRITE_EXTERNAL_STORAGE
    private val qrTypes = listOf(
        "TEXT", "URL", "WIFI", "PHONE", "SMS", "EMAIL", "GEO", "CONTACT"
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        setupTypeSelector()
        setupWifiSpinner()
    }
    private fun setupWifiSpinner() {
        val wifiTypes = listOf("WPA", "WEP", "nopass")

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            wifiTypes
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spWifiType.adapter = adapter
    }

    private fun setupTypeSelector() {
        val adapter = ArrayAdapter(requireContext(), R.layout.simple_spinner_item, qrTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spQrType.adapter = adapter

        binding.spQrType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                showForm(qrTypes[pos])
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun showForm(type: String) {
        binding.edtText.visibility = if (type == "TEXT") View.VISIBLE else View.GONE
        binding.edtUrl.visibility = if (type == "URL") View.VISIBLE else View.GONE

        binding.layoutWifi.visibility = if (type == "WIFI") View.VISIBLE else View.GONE
        binding.edtPhone.visibility = if (type == "PHONE") View.VISIBLE else View.GONE
        binding.layoutSms.visibility = if (type == "SMS") View.VISIBLE else View.GONE
        binding.layoutEmail.visibility = if (type == "EMAIL") View.VISIBLE else View.GONE
        binding.layoutGeo.visibility = if (type == "GEO") View.VISIBLE else View.GONE
        binding.layoutContact.visibility = if (type == "CONTACT") View.VISIBLE else View.GONE
    }

    private fun buildQrContent(type: String): String {
        return when (type) {
            "TEXT" -> binding.edtText.text.toString().trim()

            "URL" -> binding.edtUrl.text.toString().trim()

            "WIFI" -> {
                val ssid = binding.edtWifiSsid.text.toString()
                val pass = binding.edtWifiPass.text.toString()
                val security = binding.spWifiType.selectedItem.toString()

                "WIFI:T:$security;S:$ssid;P:$pass;;"
            }

            "PHONE" -> "tel:${binding.edtPhone.text}"

            "SMS" -> {
                val phone = binding.edtSmsPhone.text.toString()
                val msg = binding.edtSmsContent.text.toString()
                "SMSTO:$phone:$msg"
            }

            "EMAIL" -> {
                val to = binding.edtEmailTo.text.toString()
                val sub = binding.edtEmailSubject.text.toString()
                val body = binding.edtEmailBody.text.toString()
                "MATMSG:TO:$to;SUB:$sub;BODY:$body;;"
            }

            "GEO" -> {
                val lat = binding.edtGeoLat.text.toString()
                val lng = binding.edtGeoLng.text.toString()
                "geo:$lat,$lng"
            }

            "CONTACT" -> {
                val name = binding.edtContactName.text.toString()
                val phone = binding.edtContactPhone.text.toString()
                val email = binding.edtContactEmail.text.toString()
                """
            BEGIN:VCARD
            VERSION:3.0
            FN:$name
            TEL:$phone
            EMAIL:$email
            END:VCARD
            """.trimIndent()
            }

            else -> ""
        }
    }


    private fun checkStoragePermission(onGranted: () -> Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            // Android 10 trở lên: KHÔNG cần quyền
            onGranted()
            return
        }

        // Android 9 trở xuống: Phải xin quyền
        if (requireContext().checkSelfPermission(STORAGE_PERMISSION)
            == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {

            onGranted()
        } else {
            requestPermissions(arrayOf(STORAGE_PERMISSION), 2000)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 2000 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {

            saveQrToGallery()
        } else {
            Toast.makeText(requireContext(), "Bạn phải cấp quyền để lưu ảnh!", Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun initViews() {
        binding.btnGenerate.setOnClickListener {
            generateQr()
        }
        binding.btnSave.setOnClickListener {
            checkStoragePermission {
                saveQrToGallery()
            }
        }

        binding.btnShare.setOnClickListener {
            shareQrImage()
        }
    }

    private fun saveQrToGallery() {
        val bitmap = generatedBitmap ?: run {
            Toast.makeText(requireContext(), "Chưa có QR để lưu", Toast.LENGTH_SHORT).show()
            return
        }

        val filename = "QR_${System.currentTimeMillis()}.png"

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val picturesDir =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val folder = File(picturesDir, "QRCodeScanning")

            if (!folder.exists()) folder.mkdirs()

            val file = File(folder, filename)

            try {
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }

                // Báo cho gallery biết có ảnh mới
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DATA, file.absolutePath)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                }
                requireContext().contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values
                )

                Toast.makeText(requireContext(), "Đã lưu vào thư viện!", Toast.LENGTH_SHORT).show()

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Lưu thất bại: ${e.message}", Toast.LENGTH_SHORT)
                    .show()
            }

            return
        }

        val resolver = requireContext().contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/QRCodeScanning"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: run {
                Toast.makeText(requireContext(), "Không thể tạo file!", Toast.LENGTH_SHORT).show()
                return
            }

        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        contentValues.clear()
        contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, contentValues, null, null)

        Toast.makeText(requireContext(), "Đã lưu vào thư viện!", Toast.LENGTH_SHORT).show()
    }


    private fun shareQrImage() {
        val bitmap = generatedBitmap ?: run {
            Toast.makeText(requireContext(), "Chưa có QR để chia sẻ", Toast.LENGTH_SHORT).show()
            return
        }

        // Tạo file tạm trong cache
        val file = java.io.File(requireContext().cacheDir, "qr_share.png")
        val outputStream = java.io.FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        outputStream.flush()
        outputStream.close()

        // Lấy URI từ FileProvider
        val uri = androidx.core.content.FileProvider.getUriForFile(
            requireContext(),
            requireContext().packageName + ".provider",
            file
        )

        val shareIntent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            type = "image/png"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(android.content.Intent.createChooser(shareIntent, "Chia sẻ QR Code"))
    }

    private fun generateQr() {
        val type = binding.spQrType.selectedItem.toString()
        val content = buildQrContent(type)

        if (content.isBlank()) {
            Toast.makeText(requireContext(), "Vui lòng nhập nội dung", Toast.LENGTH_SHORT).show()
            return
        }

        val bitmap = createQrBitmap(content)

        if (bitmap != null) {
            generatedBitmap = bitmap
            binding.imgQr.setImageBitmap(bitmap)
            binding.imgQr.visibility = View.VISIBLE
            binding.layoutActions.visibility = View.VISIBLE

            viewModel.insert("GENERATE_$type", content)
        } else {
            Toast.makeText(requireContext(), "Tạo QR thất bại", Toast.LENGTH_SHORT).show()
        }
    }


    private fun createQrBitmap(content: String): Bitmap? {
        return try {
            val size = 512

            val hints = hashMapOf<EncodeHintType, Any>().apply {
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
                put(EncodeHintType.MARGIN, 1)
            }

            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints)

            val bmp = createBitmap(size, size, Bitmap.Config.RGB_565)

            for (x in 0 until size) {
                for (y in 0 until size) {
                    bmp[x, y] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                }
            }
            bmp
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

}