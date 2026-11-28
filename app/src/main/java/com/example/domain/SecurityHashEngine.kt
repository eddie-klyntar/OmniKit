package com.example.domain

import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.CRC32

enum class HashAlgorithm(
  val title: String,
  val digestName: String,
  val isLegacyWarning: Boolean = false,
) {
  MD5("MD5", "MD5", isLegacyWarning = true),
  SHA1("SHA-1", "SHA-1", isLegacyWarning = true),
  SHA256("SHA-256", "SHA-256"),
  SHA384("SHA-384", "SHA-384"),
  SHA512("SHA-512", "SHA-512"),
  CRC32("CRC32", "CRC32"),
}

object SecurityHashEngine {
  fun hashText(text: String, algo: HashAlgorithm): String =
    hashBytes(text.toByteArray(Charsets.UTF_8), algo)

  fun hashBytes(bytes: ByteArray, algo: HashAlgorithm): String {
    if (algo == HashAlgorithm.CRC32) {
      val crc = CRC32()
      crc.update(bytes)
      return "%08x".format(crc.value)
    }
    val md = MessageDigest.getInstance(algo.digestName)
    val digest = md.digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
  }

  fun hashStream(stream: InputStream, algo: HashAlgorithm): String {
    val buffer = ByteArray(64 * 1024)
    if (algo == HashAlgorithm.CRC32) {
      val crc = CRC32()
      var read: Int
      while (stream.read(buffer).also { read = it } != -1) {
        crc.update(buffer, 0, read)
      }
      return "%08x".format(crc.value)
    }
    val md = MessageDigest.getInstance(algo.digestName)
    var read: Int
    while (stream.read(buffer).also { read = it } != -1) {
      md.update(buffer, 0, read)
    }
    return md.digest().joinToString("") { "%02x".format(it) }
  }

  fun verifyChecksum(actual: String, expected: String): Boolean {
    val a = actual.trim().lowercase()
    val e = expected.trim().lowercase()
    return a.isNotEmpty() && a == e
  }
}
