package com.example.core.personalization

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.core.data.omniDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.FileOutputStream

class PersonalizationRepository(private val context: Context) {
  private object Keys {
    val PERSONALIZATION_JSON = stringPreferencesKey("personalization_json_v2")
    val PERSONALIZATION_LAST_VALID_JSON = stringPreferencesKey("personalization_last_valid_v2")
  }

  val stateFlow: Flow<PersonalizationState> = context.omniDataStore.data.map { prefs ->
    val primary = prefs[Keys.PERSONALIZATION_JSON]
    if (!primary.isNullOrBlank()) {
      PersonalizationJsonCodec.decodeState(primary).getOrElse {
        val backup = prefs[Keys.PERSONALIZATION_LAST_VALID_JSON]
        if (!backup.isNullOrBlank()) {
          PersonalizationJsonCodec.decodeState(backup).getOrElse { PersonalizationState() }
        } else {
          PersonalizationState()
        }
      }
    } else {
      PersonalizationState()
    }
  }

  suspend fun updateState(transform: (PersonalizationState) -> PersonalizationState): PersonalizationState {
    var updatedResult = PersonalizationState()
    context.omniDataStore.edit { prefs ->
      val current = prefs[Keys.PERSONALIZATION_JSON]?.let {
        PersonalizationJsonCodec.decodeState(it).getOrNull()
      } ?: prefs[Keys.PERSONALIZATION_LAST_VALID_JSON]?.let {
        PersonalizationJsonCodec.decodeState(it).getOrNull()
      } ?: PersonalizationState()

      val next = transform(current).copy(schemaVersion = PERSONALIZATION_SCHEMA_VERSION)
      val encoded = PersonalizationJsonCodec.encodeState(next)
      prefs[Keys.PERSONALIZATION_JSON] = encoded
      prefs[Keys.PERSONALIZATION_LAST_VALID_JSON] = encoded
      updatedResult = next
    }
    return updatedResult
  }

  suspend fun replaceState(next: PersonalizationState) {
    val normalized = next.copy(schemaVersion = PERSONALIZATION_SCHEMA_VERSION)
    val encoded = PersonalizationJsonCodec.encodeState(normalized)
    context.omniDataStore.edit { prefs ->
      prefs[Keys.PERSONALIZATION_JSON] = encoded
      prefs[Keys.PERSONALIZATION_LAST_VALID_JSON] = encoded
    }
  }

  /**
   * Validates magic header & Typeface loadability of a SAF font (.ttf / .otf),
   * copies into app-private custom_fonts/ and returns a FontFamilyOption.
   */
  fun importFontFromUri(uri: Uri): Result<FontFamilyOption> = runCatching {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
      ?: error("Unable to read selected font file")
    require(bytes.size in 128..(12 * 1024 * 1024)) { "Font size must be under 12 MB" }
    require(hasValidFontHeader(bytes)) { "Unsupported or corrupt font file (requires valid .ttf or .otf)" }

    val displayName = resolveFileName(uri) ?: "Custom Font"
    val cleanLabel = displayName.substringBeforeLast('.').replace('_', ' ').trim().ifBlank { "Imported Font" }
    val safeId = "imported_${System.currentTimeMillis()}"
    val ext = if (displayName.lowercase().endsWith(".otf")) "otf" else "ttf"
    val dir = File(context.filesDir, "custom_fonts").apply { mkdirs() }
    val outFile = File(dir, "$safeId.$ext")
    FileOutputStream(outFile).use { it.write(bytes) }

    // Verify Android Typeface engine can actually parse this font before registering it
    val loaded = runCatching { Typeface.createFromFile(outFile) }.getOrNull()
    if (loaded == null || loaded == Typeface.DEFAULT) {
      outFile.delete()
      error("Android could not render this font file")
    }

    FontFamilyOption(
      id = safeId,
      label = cleanLabel,
      category = "Imported",
      isSystemFont = false,
      isImported = true,
      filePath = outFile.absolutePath,
    )
  }

  private fun hasValidFontHeader(bytes: ByteArray): Boolean {
    if (bytes.size < 4) return false
    val b0 = bytes[0].toInt() and 0xFF
    val b1 = bytes[1].toInt() and 0xFF
    val b2 = bytes[2].toInt() and 0xFF
    val b3 = bytes[3].toInt() and 0xFF
    val isTrueType = (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00)
    val isOpenType = (b0 == 'O'.code && b1 == 'T'.code && b2 == 'T'.code && b3 == 'O'.code)
    val isTrueTag = (b0 == 't'.code && b1 == 'r'.code && b2 == 'u'.code && b3 == 'e'.code)
    val isTyp1 = (b0 == 't'.code && b1 == 'y'.code && b2 == 'p'.code && b3 == '1'.code)
    return isTrueType || isOpenType || isTrueTag || isTyp1
  }

  private fun resolveFileName(uri: Uri): String? {
    runCatching {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) {
          val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          if (idx >= 0) return c.getString(idx)
        }
      }
    }
    return uri.lastPathSegment
  }
}
