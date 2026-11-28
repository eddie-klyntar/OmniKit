package com.example.domain

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

enum class QrMode(val label: String) {
  TEXT("Text"),
  URL("URL"),
  CONTACT("Contact (vCard)"),
  WIFI("Wi-Fi"),
  EMAIL("Email"),
  PHONE_SMS("Phone & SMS"),
  LOCATION("Location"),
  CALENDAR("Calendar Event"),
  IMAGE("Image Payload / URL"),
}

enum class QrEcLevel(val label: String, val zxing: ErrorCorrectionLevel) {
  L("L (7%)", ErrorCorrectionLevel.L),
  M("M (15%)", ErrorCorrectionLevel.M),
  Q("Q (25%)", ErrorCorrectionLevel.Q),
  H("H (30%)", ErrorCorrectionLevel.H),
}

enum class SupportedBarcodeFormat(val label: String, val format: BarcodeFormat, val hint: String) {
  CODE_128("Code 128", BarcodeFormat.CODE_128, "Any ASCII text"),
  CODE_39("Code 39", BarcodeFormat.CODE_39, "Uppercase A-Z, 0-9, -. $/+%"),
  EAN_13("EAN-13", BarcodeFormat.EAN_13, "12 or 13 digits"),
  EAN_8("EAN-8", BarcodeFormat.EAN_8, "7 or 8 digits"),
  UPC_A("UPC-A", BarcodeFormat.UPC_A, "11 or 12 digits"),
  ITF("ITF", BarcodeFormat.ITF, "Even number of digits"),
  PDF_417("PDF417", BarcodeFormat.PDF_417, "2D text or ID payload"),
  AZTEC("Aztec", BarcodeFormat.AZTEC, "Compact 2D text"),
  DATA_MATRIX("Data Matrix", BarcodeFormat.DATA_MATRIX, "Compact 2D text"),
}

object QrBarcodeEngine {
  fun buildWifiPayload(ssid: String, security: String, password: String, hidden: Boolean): String {
    val escSsid = ssid.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,").replace(":", "\\:")
    val escPass = password.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,").replace(":", "\\:")
    return "WIFI:T:$security;S:$escSsid;P:$escPass;H:$hidden;;"
  }

  fun buildVCardPayload(name: String, phone: String, email: String, org: String): String = buildString {
    appendLine("BEGIN:VCARD")
    appendLine("VERSION:3.0")
    appendLine("FN:$name")
    if (org.isNotBlank()) appendLine("ORG:$org")
    if (phone.isNotBlank()) appendLine("TEL:$phone")
    if (email.isNotBlank()) appendLine("EMAIL:$email")
    append("END:VCARD")
  }

  fun buildEmailPayload(to: String, subject: String, body: String): String {
    val params = listOfNotNull(
      subject.takeIf { it.isNotBlank() }?.let { "subject=${java.net.URLEncoder.encode(it, "UTF-8").replace("+", "%20")}" },
      body.takeIf { it.isNotBlank() }?.let { "body=${java.net.URLEncoder.encode(it, "UTF-8").replace("+", "%20")}" },
    )
    return if (params.isEmpty()) "mailto:$to" else "mailto:$to?${params.joinToString("&")}"
  }

  fun buildPhoneSmsPayload(isSms: Boolean, number: String, message: String): String =
    if (!isSms) "tel:$number"
    else if (message.isBlank()) "smsto:$number" else "smsto:$number:$message"

  fun buildGeoPayload(lat: String, lon: String, label: String): String =
    if (label.isBlank()) "geo:$lat,$lon" else "geo:$lat,$lon?q=$lat,$lon(${java.net.URLEncoder.encode(label, "UTF-8")})"

  fun buildCalendarPayload(title: String, startIsoCompact: String, endIsoCompact: String, location: String): String = buildString {
    appendLine("BEGIN:VEVENT")
    appendLine("SUMMARY:$title")
    if (startIsoCompact.isNotBlank()) appendLine("DTSTART:$startIsoCompact")
    if (endIsoCompact.isNotBlank()) appendLine("DTEND:$endIsoCompact")
    if (location.isNotBlank()) appendLine("LOCATION:$location")
    append("END:VEVENT")
  }

  fun generateQrBitmap(
    payload: String,
    sizePx: Int = 512,
    ecLevel: QrEcLevel = QrEcLevel.M,
    marginModules: Int = 2,
    fgColor: Int = AndroidColor.BLACK,
    bgColor: Int = AndroidColor.WHITE,
  ): Result<Bitmap> = runCatching {
    require(payload.isNotEmpty()) { "QR payload cannot be empty" }
    require(payload.toByteArray(Charsets.UTF_8).size <= 2953) {
      "Payload exceeds maximum standard QR capacity (~2,953 bytes)"
    }
    val hints = mapOf(
      EncodeHintType.CHARACTER_SET to "UTF-8",
      EncodeHintType.ERROR_CORRECTION to ecLevel.zxing,
      EncodeHintType.MARGIN to marginModules.coerceIn(0, 8),
    )
    val matrix = MultiFormatWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val w = matrix.width
    val h = matrix.height
    val pixels = IntArray(w * h)
    for (y in 0 until h) {
      val offset = y * w
      for (x in 0 until w) {
        pixels[offset + x] = if (matrix.get(x, y)) fgColor else bgColor
      }
    }
    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
      setPixels(pixels, 0, w, 0, 0, w, h)
    }
  }

  fun verifyQrReadability(bitmap: Bitmap): Result<String> = runCatching {
    val w = bitmap.width
    val h = bitmap.height
    val pixels = IntArray(w * h)
    bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
    val source = RGBLuminanceSource(w, h, pixels)
    val binary = BinaryBitmap(HybridBinarizer(source))
    QRCodeReader().decode(binary).text
  }

  fun generateBarcodeBitmap(
    payload: String,
    format: SupportedBarcodeFormat,
    widthPx: Int = 720,
    heightPx: Int = 280,
  ): Result<Bitmap> = runCatching {
    require(payload.isNotBlank()) { "Barcode payload cannot be empty" }
    val matrix = MultiFormatWriter().encode(payload, format.format, widthPx, heightPx)
    val w = matrix.width
    val h = matrix.height
    val pixels = IntArray(w * h)
    for (y in 0 until h) {
      val offset = y * w
      for (x in 0 until w) {
        pixels[offset + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
      }
    }
    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
      setPixels(pixels, 0, w, 0, 0, w, h)
    }
  }
}
