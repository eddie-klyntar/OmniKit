package com.example.domain

import java.math.BigInteger
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Base64

enum class EncodingAlgorithm(
  val title: String,
  val group: String,
  val reversible: Boolean = true,
  val requiresKey: Boolean = false,
  val keyHint: String = "",
  val explanation: String,
) {
  ASCII("ASCII Decimal", "Character & Numeric", explanation = "Converts each 7-bit/8-bit byte to decimal codes separated by spaces."),
  UTF8_HEX("UTF-8 Hex Bytes", "Character & Numeric", explanation = "Inspects exact UTF-8 byte sequence in hexadecimal."),
  UNICODE_POINTS("Unicode Code Points", "Character & Numeric", explanation = "Displays U+XXXX code points for every character including emoji."),
  BINARY("Binary (8-bit)", "Character & Numeric", explanation = "Encodes UTF-8 bytes into 8-bit binary groups."),
  OCTAL("Octal", "Character & Numeric", explanation = "Encodes UTF-8 bytes into 3-digit octal values."),
  DECIMAL("Decimal Bytes", "Character & Numeric", explanation = "Encodes UTF-8 bytes as decimal integers."),
  HEXADECIMAL("Hexadecimal (Base16)", "Common Encodings", explanation = "Reversible hex encoding. Not encryption."),
  BASE32("Base32 (RFC 4648)", "Common Encodings", explanation = "Reversible 5-bit alphabet A-Z, 2-7. Not encryption."),
  BASE32_HEX("Base32hex (RFC 4648)", "Common Encodings", explanation = "Extended hex Base32 alphabet 0-9, A-V. Not encryption."),
  BASE36("Base36 (BigInt)", "Common Encodings", explanation = "Encodes UTF-8 byte integer in radix 36 (0-9, a-z)."),
  BASE58("Base58 (Bitcoin alphabet)", "Common Encodings", explanation = "Reversible encoding omitting 0, O, I, l for readability."),
  BASE64("Base64", "Common Encodings", explanation = "Standard Base64 encoding. Not secure encryption."),
  BASE64_URL("Base64 URL-Safe", "Common Encodings", explanation = "URL/filename-safe Base64 using '-' and '_'."),
  URL("URL Percent-Encoding", "Common Encodings", explanation = "Percent-encodes text for URI query/path safety."),
  HTML_ENTITY("HTML Entities", "Common Encodings", explanation = "Escapes <, >, &, \", ' and non-ASCII chars as HTML entities."),
  JSON_ESCAPE("JSON String Escape", "Common Encodings", explanation = "Escapes quotes, newlines, tabs, and backslashes for JSON strings."),
  UNICODE_ESCAPE("Unicode Escape (\\uXXXX)", "Common Encodings", explanation = "Escapes non-ASCII / control characters as \\uXXXX."),
  ROT13("ROT13", "Ciphers & Transforms", explanation = "No key needed. Classic 13-letter rotation (self-inverse)."),
  ROT47("ROT47", "Ciphers & Transforms", explanation = "No key needed. Rotates printable ASCII 33..126 by 47."),
  CAESAR("Caesar Cipher", "Ciphers & Transforms", requiresKey = true, keyHint = "Integer shift (e.g., 3)", explanation = "Requires integer shift key. Shifts A-Z and a-z."),
  ATBASH("Atbash Cipher", "Ciphers & Transforms", explanation = "No key needed. Maps A↔Z, B↔Y, etc."),
  MORSE("Morse Code", "Ciphers & Transforms", explanation = "No key needed. Letters/digits to dots & dashes separated by spaces and '/'."),
  BACON("Bacon Cipher", "Ciphers & Transforms", explanation = "No key needed. Maps A-Z to 5-letter A/B codes (26-letter variant)."),
  RAIL_FENCE("Rail Fence Cipher", "Ciphers & Transforms", requiresKey = true, keyHint = "Rails >= 2 (e.g., 3)", explanation = "Requires rail count >= 2. Transposition zig-zag cipher."),
  VIGENERE("Vigenère Cipher", "Ciphers & Transforms", requiresKey = true, keyHint = "Alphabetic key (e.g., SECRET)", explanation = "Requires alphabetic keyword. Polyalphabetic substitution."),
}

object EncodingEngine {
  private const val BASE32_ALPHA = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
  private const val BASE32HEX_ALPHA = "0123456789ABCDEFGHIJKLMNOPQRSTUV"
  private const val BASE58_ALPHA = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz"

  private val morseMap = mapOf(
    'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".", 'F' to "..-.",
    'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---", 'K' to "-.-", 'L' to ".-..",
    'M' to "--", 'N' to "-.", 'O' to "---", 'P' to ".--.", 'Q' to "--.-", 'R' to ".-.",
    'S' to "...", 'T' to "-", 'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-",
    'Y' to "-.--", 'Z' to "--..",
    '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
    '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.",
    '.' to ".-.-.-", ',' to "--..--", '?' to "..--..", '!' to "-.-.--", '/' to "-..-.",
    '@' to ".--.-.", '-' to "-....-",
  )
  private val morseReverse = morseMap.entries.associate { it.value to it.key }

  fun encode(algo: EncodingAlgorithm, input: String, key: String = ""): Result<String> = runCatching {
    val bytes = input.toByteArray(Charsets.UTF_8)
    when (algo) {
      EncodingAlgorithm.ASCII -> input.map { it.code }.joinToString(" ")
      EncodingAlgorithm.UTF8_HEX -> bytes.joinToString(" ") { "%02X".format(it) }
      EncodingAlgorithm.UNICODE_POINTS -> buildList {
        var i = 0
        while (i < input.length) {
          val cp = input.codePointAt(i)
          add("U+%04X".format(cp))
          i += Character.charCount(cp)
        }
      }.joinToString(" ")
      EncodingAlgorithm.BINARY -> bytes.joinToString(" ") { Integer.toBinaryString(it.toInt() and 0xFF).padStart(8, '0') }
      EncodingAlgorithm.OCTAL -> bytes.joinToString(" ") { Integer.toOctalString(it.toInt() and 0xFF).padStart(3, '0') }
      EncodingAlgorithm.DECIMAL -> bytes.joinToString(" ") { (it.toInt() and 0xFF).toString() }
      EncodingAlgorithm.HEXADECIMAL -> bytes.joinToString("") { "%02x".format(it) }
      EncodingAlgorithm.BASE32 -> encodeBase32(bytes, BASE32_ALPHA)
      EncodingAlgorithm.BASE32_HEX -> encodeBase32(bytes, BASE32HEX_ALPHA)
      EncodingAlgorithm.BASE36 -> if (bytes.isEmpty()) "" else BigInteger(1, bytes).toString(36)
      EncodingAlgorithm.BASE58 -> encodeBase58(bytes)
      EncodingAlgorithm.BASE64 -> Base64.getEncoder().encodeToString(bytes)
      EncodingAlgorithm.BASE64_URL -> Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
      EncodingAlgorithm.URL -> URLEncoder.encode(input, "UTF-8")
      EncodingAlgorithm.HTML_ENTITY -> encodeHtmlEntities(input)
      EncodingAlgorithm.JSON_ESCAPE -> escapeJson(input)
      EncodingAlgorithm.UNICODE_ESCAPE -> buildString {
        for (ch in input) {
          if (ch.code in 0x20..0x7E && ch != '\\') append(ch)
          else append("\\u%04x".format(ch.code))
        }
      }
      EncodingAlgorithm.ROT13 -> caesar(input, 13)
      EncodingAlgorithm.ROT47 -> buildString {
        for (ch in input) {
          val c = ch.code
          append(if (c in 33..126) (((c - 33 + 47) % 94) + 33).toChar() else ch)
        }
      }
      EncodingAlgorithm.CAESAR -> {
        val shift = key.trim().toIntOrNull() ?: error("Enter an integer shift key (e.g., 3)")
        caesar(input, shift)
      }
      EncodingAlgorithm.ATBASH -> buildString {
        for (ch in input) {
          append(
            when (ch) {
              in 'A'..'Z' -> ('Z'.code - (ch.code - 'A'.code)).toChar()
              in 'a'..'z' -> ('z'.code - (ch.code - 'a'.code)).toChar()
              else -> ch
            },
          )
        }
      }
      EncodingAlgorithm.MORSE -> input.uppercase().trim().split(Regex("\\s+")).joinToString(" / ") { word ->
        word.mapNotNull { morseMap[it] }.joinToString(" ")
      }
      EncodingAlgorithm.BACON -> input.uppercase().filter { it in 'A'..'Z' }.toList().joinToString(" ") { ch ->
        val idx = ch - 'A'
        (4 downTo 0).joinToString("") { bit -> if ((idx shr bit) and 1 == 1) "B" else "A" }
      }
      EncodingAlgorithm.RAIL_FENCE -> {
        val rails = key.trim().toIntOrNull() ?: error("Enter number of rails (>= 2)")
        require(rails >= 2) { "Rails must be at least 2" }
        railFenceEncode(input, rails)
      }
      EncodingAlgorithm.VIGENERE -> {
        val cleanKey = key.filter { it.isLetter() }.uppercase()
        require(cleanKey.isNotEmpty()) { "Enter an alphabetic key (e.g., SECRET)" }
        vigenere(input, cleanKey, decode = false)
      }
    }
  }

  fun decode(algo: EncodingAlgorithm, input: String, key: String = ""): Result<String> = runCatching {
    val trimmed = input.trim()
    when (algo) {
      EncodingAlgorithm.ASCII -> trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }.map {
        it.toInt().toChar()
      }.joinToString("")
      EncodingAlgorithm.UTF8_HEX -> {
        val clean = trimmed.replace(" ", "")
        require(clean.length % 2 == 0) { "Hex string length must be even" }
        val bytes = ByteArray(clean.length / 2) { clean.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
        bytes.toString(Charsets.UTF_8)
      }
      EncodingAlgorithm.UNICODE_POINTS -> buildString {
        for (tok in trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }) {
          val hex = tok.removePrefix("U+").removePrefix("u+")
          appendCodePoint(hex.toInt(16))
        }
      }
      EncodingAlgorithm.BINARY -> {
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val bytes = ByteArray(tokens.size) { tokens[it].toInt(2).toByte() }
        bytes.toString(Charsets.UTF_8)
      }
      EncodingAlgorithm.OCTAL -> {
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val bytes = ByteArray(tokens.size) { tokens[it].toInt(8).toByte() }
        bytes.toString(Charsets.UTF_8)
      }
      EncodingAlgorithm.DECIMAL -> {
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val bytes = ByteArray(tokens.size) { tokens[it].toInt().toByte() }
        bytes.toString(Charsets.UTF_8)
      }
      EncodingAlgorithm.HEXADECIMAL -> {
        val clean = trimmed.replace(" ", "")
        require(clean.length % 2 == 0) { "Hex input must have even number of digits" }
        val bytes = ByteArray(clean.length / 2) { clean.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
        bytes.toString(Charsets.UTF_8)
      }
      EncodingAlgorithm.BASE32 -> decodeBase32(trimmed, BASE32_ALPHA).toString(Charsets.UTF_8)
      EncodingAlgorithm.BASE32_HEX -> decodeBase32(trimmed, BASE32HEX_ALPHA).toString(Charsets.UTF_8)
      EncodingAlgorithm.BASE36 -> if (trimmed.isEmpty()) "" else BigInteger(trimmed, 36).toByteArray().dropWhile { it == 0.toByte() }.toByteArray().toString(Charsets.UTF_8)
      EncodingAlgorithm.BASE58 -> decodeBase58(trimmed).toString(Charsets.UTF_8)
      EncodingAlgorithm.BASE64 -> Base64.getDecoder().decode(trimmed).toString(Charsets.UTF_8)
      EncodingAlgorithm.BASE64_URL -> Base64.getUrlDecoder().decode(trimmed).toString(Charsets.UTF_8)
      EncodingAlgorithm.URL -> URLDecoder.decode(input, "UTF-8")
      EncodingAlgorithm.HTML_ENTITY -> decodeHtmlEntities(input)
      EncodingAlgorithm.JSON_ESCAPE -> unescapeJson(input)
      EncodingAlgorithm.UNICODE_ESCAPE -> unescapeUnicode(input)
      EncodingAlgorithm.ROT13 -> caesar(input, 13)
      EncodingAlgorithm.ROT47 -> encode(EncodingAlgorithm.ROT47, input).getOrThrow()
      EncodingAlgorithm.CAESAR -> {
        val shift = key.trim().toIntOrNull() ?: error("Enter an integer shift key")
        caesar(input, -shift)
      }
      EncodingAlgorithm.ATBASH -> encode(EncodingAlgorithm.ATBASH, input).getOrThrow()
      EncodingAlgorithm.MORSE -> trimmed.split("/").joinToString(" ") { word ->
        word.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.map { code ->
          morseReverse[code] ?: error("Unknown Morse token '$code'")
        }.joinToString("")
      }
      EncodingAlgorithm.BACON -> trimmed.uppercase().replace(" ", "").chunked(5).joinToString("") { chunk ->
        require(chunk.length == 5 && chunk.all { it == 'A' || it == 'B' }) { "Invalid Bacon code '$chunk'" }
        var idx = 0
        for (c in chunk) idx = (idx shl 1) or (if (c == 'B') 1 else 0)
        require(idx in 0..25) { "Bacon index $idx out of A-Z range" }
        ('A'.code + idx).toChar().toString()
      }
      EncodingAlgorithm.RAIL_FENCE -> {
        val rails = key.trim().toIntOrNull() ?: error("Enter number of rails (>= 2)")
        require(rails >= 2) { "Rails must be at least 2" }
        railFenceDecode(input, rails)
      }
      EncodingAlgorithm.VIGENERE -> {
        val cleanKey = key.filter { it.isLetter() }.uppercase()
        require(cleanKey.isNotEmpty()) { "Enter an alphabetic key" }
        vigenere(input, cleanKey, decode = true)
      }
    }
  }

  private fun caesar(text: String, shift: Int): String {
    val s = ((shift % 26) + 26) % 26
    return buildString {
      for (ch in text) {
        append(
          when (ch) {
            in 'A'..'Z' -> ('A'.code + (ch.code - 'A'.code + s) % 26).toChar()
            in 'a'..'z' -> ('a'.code + (ch.code - 'a'.code + s) % 26).toChar()
            else -> ch
          },
        )
      }
    }
  }

  private fun vigenere(text: String, key: String, decode: Boolean): String {
    var ki = 0
    return buildString {
      for (ch in text) {
        if (ch in 'A'..'Z' || ch in 'a'..'z') {
          val base = if (ch.isUpperCase()) 'A'.code else 'a'.code
          val kShift = key[ki % key.length].code - 'A'.code
          val delta = if (decode) (26 - kShift) else kShift
          append((base + (ch.code - base + delta) % 26).toChar())
          ki++
        } else {
          append(ch)
        }
      }
    }
  }

  private fun railFenceEncode(text: String, rails: Int): String {
    val builders = Array(rails) { StringBuilder() }
    var rail = 0
    var dir = 1
    for (ch in text) {
      builders[rail].append(ch)
      if (rail == 0) dir = 1 else if (rail == rails - 1) dir = -1
      rail += dir
    }
    return builders.joinToString("")
  }

  private fun railFenceDecode(cipher: String, rails: Int): String {
    if (cipher.isEmpty()) return ""
    val pattern = IntArray(cipher.length)
    var rail = 0
    var dir = 1
    for (i in cipher.indices) {
      pattern[i] = rail
      if (rail == 0) dir = 1 else if (rail == rails - 1) dir = -1
      rail += dir
    }
    val counts = IntArray(rails)
    for (r in pattern) counts[r]++
    val slices = Array(rails) { CharArray(counts[it]) }
    var idx = 0
    for (r in 0 until rails) {
      for (c in 0 until counts[r]) slices[r][c] = cipher[idx++]
    }
    val pos = IntArray(rails)
    return buildString {
      for (r in pattern) append(slices[r][pos[r]++])
    }
  }

  private fun encodeBase32(data: ByteArray, alphabet: String): String {
    if (data.isEmpty()) return ""
    val out = StringBuilder()
    var buffer = 0
    var bitsLeft = 0
    for (b in data) {
      buffer = (buffer shl 8) or (b.toInt() and 0xFF)
      bitsLeft += 8
      while (bitsLeft >= 5) {
        bitsLeft -= 5
        out.append(alphabet[(buffer shr bitsLeft) and 0x1F])
      }
    }
    if (bitsLeft > 0) {
      out.append(alphabet[(buffer shl (5 - bitsLeft)) and 0x1F])
    }
    while (out.length % 8 != 0) out.append('=')
    return out.toString()
  }

  private fun decodeBase32(input: String, alphabet: String): ByteArray {
    val clean = input.uppercase().trimEnd('=')
    if (clean.isEmpty()) return ByteArray(0)
    val out = mutableListOf<Byte>()
    var buffer = 0
    var bitsLeft = 0
    for (ch in clean) {
      val idx = alphabet.indexOf(ch)
      require(idx >= 0) { "Invalid Base32 character '$ch'" }
      buffer = (buffer shl 5) or idx
      bitsLeft += 5
      if (bitsLeft >= 8) {
        bitsLeft -= 8
        out += ((buffer shr bitsLeft) and 0xFF).toByte()
      }
    }
    return out.toByteArray()
  }

  private fun encodeBase58(input: ByteArray): String {
    if (input.isEmpty()) return ""
    var zeros = 0
    while (zeros < input.size && input[zeros] == 0.toByte()) zeros++
    var num = BigInteger(1, input)
    val sb = StringBuilder()
    val base = BigInteger.valueOf(58)
    while (num > BigInteger.ZERO) {
      val divRem = num.divideAndRemainder(base)
      num = divRem[0]
      sb.append(BASE58_ALPHA[divRem[1].toInt()])
    }
    repeat(zeros) { sb.append('1') }
    return sb.reverse().toString()
  }

  private fun decodeBase58(input: String): ByteArray {
    if (input.isEmpty()) return ByteArray(0)
    var zeros = 0
    while (zeros < input.length && input[zeros] == '1') zeros++
    var num = BigInteger.ZERO
    val base = BigInteger.valueOf(58)
    for (ch in input) {
      val idx = BASE58_ALPHA.indexOf(ch)
      require(idx >= 0) { "Invalid Base58 character '$ch'" }
      num = num.multiply(base).add(BigInteger.valueOf(idx.toLong()))
    }
    val raw = num.toByteArray().let { if (it.isNotEmpty() && it[0] == 0.toByte()) it.copyOfRange(1, it.size) else it }
    return ByteArray(zeros) + raw
  }

  fun encodeHtmlEntities(input: String): String = buildString {
    for (ch in input) {
      when (ch) {
        '&' -> append("&amp;")
        '<' -> append("&lt;")
        '>' -> append("&gt;")
        '"' -> append("&quot;")
        '\'' -> append("&#39;")
        else -> if (ch.code > 127) append("&#${ch.code};") else append(ch)
      }
    }
  }

  fun decodeHtmlEntities(input: String): String {
    var s = input
      .replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&quot;", "\"")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace("&nbsp;", "\u00A0")
    s = Regex("&#(\\d+);").replace(s) { m ->
      val code = m.groupValues[1].toIntOrNull() ?: return@replace m.value
      String(Character.toChars(code))
    }
    s = Regex("&#x([0-9a-fA-F]+);").replace(s) { m ->
      val code = m.groupValues[1].toIntOrNull(16) ?: return@replace m.value
      String(Character.toChars(code))
    }
    return s.replace("&amp;", "&")
  }

  fun escapeJson(input: String): String = buildString {
    for (ch in input) {
      when (ch) {
        '"' -> append("\\\"")
        '\\' -> append("\\\\")
        '\b' -> append("\\b")
        '\u000C' -> append("\\f")
        '\n' -> append("\\n")
        '\r' -> append("\\r")
        '\t' -> append("\\t")
        else -> if (ch.code < 0x20) append("\\u%04x".format(ch.code)) else append(ch)
      }
    }
  }

  fun unescapeJson(input: String): String = unescapeUnicode(
    input.replace("\\\"", "\"")
      .replace("\\n", "\n")
      .replace("\\r", "\r")
      .replace("\\t", "\t")
      .replace("\\b", "\b")
      .replace("\\f", "\u000C")
      .replace("\\/", "/")
      .replace("\\\\", "\\"),
  )

  private fun unescapeUnicode(input: String): String =
    Regex("\\\\u([0-9a-fA-F]{4})").replace(input) { m ->
      m.groupValues[1].toInt(16).toChar().toString()
    }
}
