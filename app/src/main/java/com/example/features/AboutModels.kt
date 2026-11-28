package com.example.features

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.catalog.ToolCategory
import com.example.core.catalog.ToolDefinition
import com.example.core.catalog.ToolRegistry

object OmniBrandIdentity {
  const val APP_NAME = "OmniKit"
  const val TAGLINE = "Everything you need. All in one kit."
  val ALTERNATIVE_TAGLINES = listOf(
    "One app. Endless utilities.",
    "Your everyday digital toolbox.",
    "More tools. Less hassle.",
    "The toolkit for everything.",
  )
  const val SHORT_SUMMARY =
    "A comprehensive collection of everyday utilities, productivity tools, calculators, converters, creative tools and device utilities."
  const val PHILOSOPHY_DESCRIPTION =
    "OmniKit aims to reduce the need to install dozens of separate applications by providing an extensive collection of useful tools inside one cohesive, customizable Android experience."
  const val CREATOR_NAME = "cuntfucker"
  val CREATOR_RESPONSIBILITIES = listOf(
    "Original product concept",
    "Product direction",
    "Feature planning",
    "Utility catalogue planning",
    "Product requirements",
    "Customization philosophy",
    "Overall application vision",
  )
}

@Immutable
data class ContributorProfile(
  val id: Int,
  val name: String,
  val role: String,
  val discipline: String,
  val responsibilities: List<String>,
  val description: String,
) {
  val initials: String
    get() = name.split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
}

object ContributorDirectory {
  const val FICTIONAL_DISCLAIMER =
    "Note: The contributor directory below consists of fictional project personas representing OmniKit's engineering, design, testing, and documentation disciplines. They do not represent real-world external individuals, employment histories, or third-party endorsements."

  val contributors: List<ContributorProfile> = listOf(
    // Product and leadership
    ContributorProfile(
      1, "Adrian Mitchell", "Product Architecture and Technical Direction", "Product and Leadership",
      listOf("Modular domain engines", "Cross-feature consistency", "Platform API boundaries"),
      "Guides clean separation between domain calculation engines and Jetpack Compose presentation layers.",
    ),
    ContributorProfile(
      2, "Mira Sen", "Product Strategy and Experience Planning", "Product and Leadership",
      listOf("Dashboard workflows", "Search discovery", "Customization ergonomics"),
      "Shapes how quick shortcuts, categories, and instant search connect 102 tools cleanly.",
    ),
    ContributorProfile(
      3, "Rohan Malhotra", "Application Systems Design", "Product and Leadership",
      listOf("State persistence flows", "Local storage schemas", "Failure resilience"),
      "Designs deterministic state synchronization across Room, DataStore, and live timers.",
    ),
    // Android Engineering
    ContributorProfile(
      4, "Arjun Mehta", "Senior Android Engineering", "Android Engineering",
      listOf("Core runtime stability", "Kotlin coroutines", "Memory-safe processing"),
      "Oversees offline-first execution guarantees and background-safe computation.",
    ),
    ContributorProfile(
      5, "Ishita Kapoor", "Kotlin and Jetpack Compose Development", "Android Engineering",
      listOf("Material 3 UI", "Adaptive layouts", "Reusable styled components"),
      "Crafts Compose layouts that adapt seamlessly across compact phones, foldables, and tablets.",
    ),
    ContributorProfile(
      6, "Daniel Foster", "Application Architecture and Navigation", "Android Engineering",
      listOf("Navigation Compose", "Backstack hygiene", "Route mapping"),
      "Maintains clean single-activity navigation across all tools, categories, and settings pages.",
    ),
    ContributorProfile(
      7, "Karan Sharma", "Performance and Platform Integration", "Android Engineering",
      listOf("CameraX pipelines", "WorkManager", "Monotonic timer precision"),
      "Ensures hardware sensors, CameraX scanning, and timers stay responsive without battery drain.",
    ),
    ContributorProfile(
      8, "Elena Petrov", "Storage and Data Architecture", "Android Engineering",
      listOf("Room database", "DataStore Preferences", "SAF & MediaStore"),
      "Builds zero-permission Photo Picker and Storage Access Framework file pipelines.",
    ),
    // UI/UX and Visual Design
    ContributorProfile(
      9, "Sofia Laurent", "Creative Direction", "UI/UX and Visual Design",
      listOf("Brand aesthetic", "Style × Theme separation", "Visual hierarchy"),
      "Establishes OmniKit's cohesive modern visual language across 50 styles and 32 themes.",
    ),
    ContributorProfile(
      10, "Aanya Verma", "UI/UX Design", "UI/UX and Visual Design",
      listOf("Tool ergonomics", "Form clarity", "Copy-action flows"),
      "Focuses on uncluttered input forms and immediate, copyable utility outputs.",
    ),
    ContributorProfile(
      11, "Marcus Reed", "Interaction and Motion Design", "UI/UX and Visual Design",
      listOf("Spring transitions", "Canvas dial motion", "Haptic touch timing"),
      "Designs purposeful micro-interactions with reduced-motion accessibility support.",
    ),
    ContributorProfile(
      12, "Nisha Rao", "Design Systems and Accessibility", "UI/UX and Visual Design",
      listOf("WCAG contrast", "High-contrast themes", "48dp touch targets"),
      "Ensures readable typography scaling, TalkBack descriptions, and high-contrast palettes.",
    ),
    ContributorProfile(
      13, "Oliver Bennett", "Visual Identity and Iconography", "UI/UX and Visual Design",
      listOf("Adaptive app icon", "Department emblems", "Canvas patterns"),
      "Crafts custom adaptive launcher iconography and background pattern geometry.",
    ),
    // Utilities and Feature Development
    ContributorProfile(
      14, "Vikram Khanna", "Calculator and Financial Utilities", "Utilities and Feature Development",
      listOf("Expression parser", "Loan amortization", "Unit & currency logic"),
      "Implements precedence-accurate math, scientific functions, and transparent financial breakdowns.",
    ),
    ContributorProfile(
      15, "Meera Iyer", "Text Processing and Document Utilities", "Utilities and Feature Development",
      listOf("Unicode styling", "55+ language Lorem", "PDF & DOCX inspection"),
      "Develops grapheme-safe text tools, LCS diffs, and local PDF/DOCX duplicate detection.",
    ),
    ContributorProfile(
      16, "Lucas Ferreira", "Image Processing and Media Tools", "Utilities and Feature Development",
      listOf("Target-KB compression", "Interactive cropping", "EXIF stripping"),
      "Builds local bitmap compression, format conversion, metadata inspection, and privacy scrubbing.",
    ),
    ContributorProfile(
      17, "Chloe Martin", "Encoding and Security Utilities", "Utilities and Feature Development",
      listOf("25 encoding ciphers", "Streaming SHA/CRC32", "Password entropy"),
      "Implements Base/cipher encoders, streaming checksums, and local password strength auditing.",
    ),
    ContributorProfile(
      18, "Ethan Brooks", "Sensors and Hardware Integration", "Utilities and Feature Development",
      listOf("Compass & level", "Sound dB meter", "Torch & device specs"),
      "Connects magnetometer, accelerometer, microphone PCM, camera flash, and codec telemetry.",
    ),
    ContributorProfile(
      19, "Dev Patel", "Random Generators and Productivity Tools", "Utilities and Feature Development",
      listOf("SecureRandom RNG", "Biased & fair games", "Pomodoro & HIIT"),
      "Delivers cryptographically backed RNG modes, balanced team picks, and interval timers.",
    ),
    // Quality Assurance and Research
    ContributorProfile(
      20, "Ananya Desai", "Quality Assurance", "Quality Assurance and Research",
      listOf("Edge-case validation", "Input boundary testing", "Offline parity"),
      "Audits invalid inputs, zero-division guards, and clear limitation messaging.",
    ),
    ContributorProfile(
      21, "Noah Williams", "Automated Testing", "Quality Assurance and Research",
      listOf("JUnit domain suites", "Robolectric UI flows", "Regression checks"),
      "Maintains automated verification for math precision, encodings, hashing, and UI navigation.",
    ),
    ContributorProfile(
      22, "Priya Nair", "Accessibility Testing", "Quality Assurance and Research",
      listOf("Font scale 1.35×", "Content descriptions", "Pure OLED themes"),
      "Verifies comfortable legibility and screen-reader semantics across every utility screen.",
    ),
    ContributorProfile(
      23, "Samuel Clarke", "Reliability and Performance Testing", "Quality Assurance and Research",
      listOf("Recomposition profiling", "Large file streaming", "Timer drift tests"),
      "Validates monotonic elapsed-time accuracy and low-memory streaming file hashes.",
    ),
    // Documentation and Community
    ContributorProfile(
      24, "Riya Chatterjee", "Technical Documentation", "Documentation and Community",
      listOf("Permission rationale", "Architecture notes", "Hardware disclaimers"),
      "Documents how every feature works locally, including honest sensor and format limitations.",
    ),
    ContributorProfile(
      25, "Thomas Walker", "Developer Documentation and Release Notes", "Documentation and Community",
      listOf("Changelog structure", "Dependency licences", "Build guides"),
      "Maintains transparent release records, build commands, and open-source attributions.",
    ),
  )
}

@Immutable
data class FeatureDepartment(
  val id: String,
  val title: String,
  val description: String,
  val icon: ImageVector,
  val targetCategory: ToolCategory,
  val tools: List<ToolDefinition>,
)

object FeatureDepartmentRegistry {
  private val toolDepartmentMap: Map<String, String> = mapOf(
    // 1. Calculation and Mathematics
    "standard_calculator" to "calc_math",
    "percentage_calculator" to "calc_math",
    "discount_calculator" to "calc_math",
    "tip_calculator" to "calc_math",
    "age_calculator" to "calc_math",
    "date_difference" to "calc_math",
    "ratio_calculator" to "calc_math",
    "fraction_calculator" to "calc_math",
    "statistics_calculator" to "calc_math",
    "variance_stddev" to "calc_math",
    "gpa_calculator" to "calc_math",
    "exam_marks_calc" to "calc_math",
    "aspect_ratio_calc" to "calc_math",
    "ppi_dpi_calc" to "calc_math",
    "print_size_calc" to "calc_math",

    // 2. Conversion and Measurement
    "unit_converter" to "conv_measure",
    "currency_converter" to "conv_measure",
    "unit_price_comparator" to "conv_measure",
    "data_transfer_time" to "conv_measure",
    "file_size_converter" to "conv_measure",
    "video_file_size" to "conv_measure",
    "audio_file_size" to "conv_measure",
    "json_formatter" to "conv_measure",
    "xml_formatter" to "conv_measure",
    "csv_viewer" to "conv_measure",
    "csv_to_json" to "conv_measure",
    "xml_to_json" to "conv_measure",
    "timestamp_converter" to "conv_measure",
    "url_inspector" to "conv_measure",

    // 3. Financial Utilities
    "loan_emi" to "finance",
    "savings_goal" to "finance",
    "interest_calculator" to "finance",
    "tax_calculator" to "finance",
    "bill_splitter" to "finance",
    "fuel_cost_calc" to "finance",
    "electricity_bill" to "finance",

    // 4. Text and Language Processing
    "word_counter" to "text_lang",
    "unicode_styler" to "text_lang",
    "case_converter" to "text_lang",
    "text_reverser" to "text_lang",
    "find_and_replace" to "text_lang",
    "lorem_ipsum" to "text_lang",
    "text_byte_size" to "text_lang",
    "text_diff" to "text_lang",
    "line_sorter" to "text_lang",
    "line_deduplicator" to "text_lang",
    "whitespace_cleaner" to "text_lang",
    "slug_generator" to "text_lang",
    "html_entity_converter" to "text_lang",
    "unicode_explorer" to "text_lang",
    "char_frequency" to "text_lang",
    "word_frequency" to "text_lang",
    "reading_speaking_time" to "text_lang",
    "regex_tester" to "text_lang",

    // 5. Document Management
    "duplicate_document_finder" to "documents",
    "pdf_info_viewer" to "documents",
    "pdf_page_reorder" to "documents",
    "pdf_merge_split" to "documents",

    // 6. Image Studio
    "image_compressor" to "images",
    "image_resizer" to "images",
    "image_converter" to "images",
    "image_cropper" to "images",
    "image_base64" to "images",
    "exif_viewer" to "images",
    "exif_remover" to "images",

    // 7. Colour and Design Studio
    "color_picker" to "colour_design",
    "photo_color_picker" to "colour_design",
    "image_palette_generator" to "colour_design",
    "random_palette_generator" to "colour_design",
    "gradient_generator" to "colour_design",
    "contrast_checker" to "colour_design",
    "color_blindness_sim" to "colour_design",

    // 8. Random Generation
    "basic_dice" to "random",
    "advanced_dice" to "random",
    "basic_coin" to "random",
    "advanced_coin" to "random",
    "random_number" to "random",
    "password_generator" to "random",
    "username_generator" to "random",
    "team_generator" to "random",
    "decision_maker" to "random",
    "uuid_generator" to "random",

    // 9. Productivity and Time Management
    "countdown_timer" to "productivity",
    "stopwatch" to "productivity",
    "pomodoro_timer" to "productivity",
    "hiit_timer" to "productivity",
    "timezone_converter" to "productivity",
    "world_clock" to "productivity",
    "business_day_calc" to "productivity",
    "weekday_doy_finder" to "productivity",

    // 10. Sensors and Hardware
    "digital_compass" to "sensors",
    "bubble_level" to "sensors",
    "sound_level" to "sensors",
    "flashlight_screen_light" to "sensors",
    "screen_ruler" to "sensors",
    "device_info" to "sensors",

    // 11. Encoding and Security
    "encoding_toolkit" to "encoding_security",
    "hash_checksum" to "encoding_security",
    "password_strength" to "encoding_security",

    // 12. QR and Barcode Utilities
    "qr_generator" to "qr_barcode",
    "barcode_generator" to "qr_barcode",
    "qr_barcode_scanner" to "qr_barcode",
  )

  fun departments(): List<FeatureDepartment> {
    val all = ToolRegistry.tools
    fun toolsIn(deptId: String) = all.filter { toolDepartmentMap[it.id] == deptId }
    return listOf(
      FeatureDepartment("calc_math", "Calculation and Mathematics", "Scientific math, percentages, ratios, statistics, academic & display geometry", Icons.Default.Calculate, ToolCategory.CALCULATORS, toolsIn("calc_math")),
      FeatureDepartment("conv_measure", "Conversion and Measurement", "17 measurement categories, currencies, unit prices, file sizes & data formats", Icons.Default.SwapHoriz, ToolCategory.CONVERTERS, toolsIn("conv_measure")),
      FeatureDepartment("finance", "Financial Utilities", "Loans/EMI, savings goals, simple/compound interest, tax, bills & utility estimates", Icons.Default.AccountBalance, ToolCategory.FINANCE, toolsIn("finance")),
      FeatureDepartment("text_lang", "Text and Language Processing", "Counters, Unicode styling, 12 cases, diff, regex, 55+ language Lorem & analyzers", Icons.Default.TextFields, ToolCategory.TEXT_TOOLS, toolsIn("text_lang")),
      FeatureDepartment("documents", "Document Management", "Whole-document duplicate detection plus local PDF inspection, merge, split & reorder", Icons.Default.PictureAsPdf, ToolCategory.DOCUMENTS, toolsIn("documents")),
      FeatureDepartment("images", "Image Studio", "Compression, target-KB shrink, resizing, cropping, Base64 & EXIF privacy removal", Icons.Default.Image, ToolCategory.IMAGES, toolsIn("images")),
      FeatureDepartment("colour_design", "Colour and Design Studio", "HSV/HEX pickers, photo eyedropper, palettes, gradients, WCAG contrast & CVD", Icons.Default.Palette, ToolCategory.COLOURS_DESIGN, toolsIn("colour_design")),
      FeatureDepartment("random", "Random Generation", "Fair & biased dice/coins, SecureRandom numbers, passwords, UUIDs & team picks", Icons.Default.Casino, ToolCategory.RANDOM_GENERATORS, toolsIn("random")),
      FeatureDepartment("productivity", "Productivity and Time Management", "Monotonic countdowns, stopwatch, Pomodoro, HIIT, time zones & world clock", Icons.Default.Timer, ToolCategory.TIME_PRODUCTIVITY, toolsIn("productivity")),
      FeatureDepartment("sensors", "Sensors and Hardware", "Digital compass, bubble level, sound meter, flashlight, screen ruler & device specs", Icons.Default.Sensors, ToolCategory.SENSORS_HARDWARE, toolsIn("sensors")),
      FeatureDepartment("encoding_security", "Encoding and Security", "25 reversible encodings & ciphers, streaming file digests & password auditing", Icons.Default.Security, ToolCategory.QR_ENCODING, toolsIn("encoding_security")),
      FeatureDepartment("qr_barcode", "QR and Barcode Utilities", "9-mode QR creation with readability check, retail/2D barcodes & CameraX scanning", Icons.Default.QrCode2, ToolCategory.QR_ENCODING, toolsIn("qr_barcode")),
    )
  }
}

object WhatWeBelieve {
  val principles: List<Pair<String, String>> = listOf(
    "Utility should be accessible." to "Essential tools belong in one reliable app without paywalls or subscriptions.",
    "Everyday tools should be easy to use." to "Clean forms, clear units, and instant one-tap copy keep workflows frictionless.",
    "Privacy should be respected." to "No analytics, no tracking SDKs, and zero unnecessary permissions.",
    "Offline functionality should be prioritized." to "Calculators, converters, image, PDF, hash, and QR tools work without internet.",
    "Customization should be meaningful." to "50 independent interface styles combine freely with 32 colour palettes and typography.",
    "Accessibility should be part of good design." to "High-contrast themes, font scaling, and 48dp touch targets are built into the core.",
    "Tools should provide accurate results." to "Precedence parsing, reducing-balance amortization, and IEEE-safe formatting avoid guesswork.",
    "Complexity should not make simple tasks difficult." to "Advanced options stay neatly organized without cluttering quick everyday actions.",
  )
}

@Immutable
data class TechStackItem(val name: String, val version: String, val detail: String)

@Immutable
data class TechStackCategory(val title: String, val items: List<TechStackItem>)

object TechStackRegistry {
  val categories: List<TechStackCategory> = listOf(
    TechStackCategory(
      "Core Development",
      listOf(
        TechStackItem("Kotlin", "2.4.21", "Primary application language with type-safe domain engines"),
        TechStackItem("Android SDK", "API 24–36", "Min Android 7.0 (24), Target & Compile SDK 36"),
        TechStackItem("Jetpack Compose", "BOM 2024.09.00", "Declarative UI toolkit powering all 102 tools and galleries"),
        TechStackItem("Material Design 3", "M3 Compose", "Dynamic color support, adaptive components, and custom tokens"),
      ),
    ),
    TechStackCategory(
      "Architecture & State Management",
      listOf(
        TechStackItem("AndroidX Core & Lifecycle", "1.18.0 / 2.8.7", "Edge-to-edge Activity, ViewModel, and lifecycle-aware StateFlow collection"),
        TechStackItem("Kotlin Coroutines & Flow", "1.10.2", "Asynchronous I/O, monotonic timer loops, and reactive preferences"),
        TechStackItem("Navigation Compose", "2.8.9", "Single-activity backstack routing across dashboard, categories, and tools"),
      ),
    ),
    TechStackCategory(
      "Storage & Data",
      listOf(
        TechStackItem("Jetpack DataStore Preferences", "1.1.7", "Persists style, theme, shortcuts, ruler calibration, and currency cache"),
        TechStackItem("Room Database + KSP", "2.7.0", "Stores calculator history, saved palettes, and timer presets offline"),
        TechStackItem("Storage Access Framework & Photo Picker", "Android Platform", "Zero-permission media selection and document URI streaming"),
      ),
    ),
    TechStackCategory(
      "Visual Experience",
      listOf(
        TechStackItem("Compose Animation & Canvas APIs", "BOM 2024.09.00", "Spring transitions, 11 custom Canvas background patterns, compass dial & level"),
        TechStackItem("Material Icons Core & Extended", "BOM 2024.09.00", "Comprehensive vector iconography across all 12 departments"),
        TechStackItem("Bundled Google Fonts", "6 Families", "Plus Jakarta Sans, Space Grotesk, JetBrains Mono, Playfair Display, Outfit, DM Sans"),
        TechStackItem("Coil Compose", "2.7.0", "Efficient image rendering and preview handling"),
      ),
    ),
    TechStackCategory(
      "Platform & Specialized Integration",
      listOf(
        TechStackItem("CameraX (Core, Camera2, Lifecycle, View)", "1.5.0", "Live camera viewfinder and frame analysis for QR/Barcode scanner"),
        TechStackItem("Google ML Kit Barcode Scanning", "17.3.0", "Fast on-device barcode & QR detection from live camera frames"),
        TechStackItem("ZXing Core", "3.5.3", "QR & 9 barcode format generation, readability verification, and photo decoding"),
        TechStackItem("PdfBox-Android", "2.0.27.0", "Local PDF metadata inspection, text extraction, page reorder, merge & split"),
        TechStackItem("AndroidX ExifInterface", "1.4.0", "Reads camera EXIF metadata cleanly on-device"),
        TechStackItem("Android Sensors, AudioRecord & Flash", "Android Platform", "Magnetometer compass, accelerometer level, mic dB estimate, torch SOS/strobe"),
        TechStackItem("WorkManager", "2.10.1", "AndroidX background scheduling support library"),
        TechStackItem("OkHttp, Retrofit & Moshi", "4.10.0 / 2.12.0 / 1.15.2", "Optional manual currency exchange rate fetch (`open.er-api.com`)"),
      ),
    ),
  )
}

@Immutable
data class LicenseEntry(
  val library: String,
  val version: String,
  val license: String,
  val homepage: String,
  val attribution: String,
)

object LicensesRegistry {
  val entries: List<LicenseEntry> = listOf(
    LicenseEntry("Jetpack Compose & Material 3", "BOM 2024.09.00", "Apache License 2.0", "https://developer.android.com/jetpack/compose", "Copyright The Android Open Source Project"),
    LicenseEntry("AndroidX Navigation, Room, DataStore, Lifecycle, WorkManager", "2.8.9 / 2.7.0 / 1.1.7 / 2.8.7 / 2.10.1", "Apache License 2.0", "https://developer.android.com/jetpack", "Copyright The Android Open Source Project"),
    LicenseEntry("AndroidX CameraX & ExifInterface", "1.5.0 / 1.4.0", "Apache License 2.0", "https://developer.android.com/training/camerax", "Copyright The Android Open Source Project"),
    LicenseEntry("Kotlin Standard Library & Coroutines", "2.4.21 / 1.10.2", "Apache License 2.0", "https://kotlinlang.org", "Copyright JetBrains s.r.o. and Kotlin Contributors"),
    LicenseEntry("ZXing Core", "3.5.3", "Apache License 2.0", "https://github.com/zxing/zxing", "Copyright ZXing authors"),
    LicenseEntry("Google ML Kit Barcode Scanning", "17.3.0", "Google APIs Terms of Service", "https://developers.google.com/ml-kit/vision/barcode-scanning", "Provided by Google ML Kit (on-device vision model)"),
    LicenseEntry("PdfBox-Android", "2.0.27.0", "Apache License 2.0", "https://github.com/TomRoush/PdfBox-Android", "Port of Apache PDFBox for Android by Tom Roush"),
    LicenseEntry("Coil Compose", "2.7.0", "Apache License 2.0", "https://coil-kt.github.io/coil", "Copyright Coil Contributors"),
    LicenseEntry("OkHttp, Retrofit & Moshi", "4.10.0 / 2.12.0 / 1.15.2", "Apache License 2.0", "https://square.github.io", "Copyright Square, Inc."),
    LicenseEntry("Google Fonts (Bundled .ttf families)", "SIL OFL / Apache 2.0", "SIL Open Font License 1.1", "https://fonts.google.com", "Plus Jakarta Sans, Space Grotesk, JetBrains Mono, Playfair Display, Outfit, DM Sans"),
  )
}

@Immutable
data class ReleaseEntry(
  val versionName: String,
  val versionCode: Int,
  val releaseDate: String,
  val channel: String,
  val notes: String,
  val added: List<String>,
  val improvements: List<String>,
  val fixes: List<String>,
  val knownLimitations: List<String>,
)

object ChangelogRegistry {
  val releases: List<ReleaseEntry> = listOf(
    ReleaseEntry(
      versionName = "2.1",
      versionCode = 2,
      releaseDate = "2026-11-28",
      channel = "Visual, Motion & Tactile Upgrade",
      notes = "OmniKit V2.1 introduces a unified motion architecture, custom data visualizations, tactile audio/haptic controls, and visual polish across all 102 tools.",
      added = listOf(
        "4 selectable Motion Modes (Full, Balanced, Reduced, Minimal) plus tailored MotionPersonality profiles across all 50 Interface Styles.",
        "Live Interactive Preview inside Appearance Playground alongside Haptic Intensity (Light, Medium, Strong) and subtle UI Sound Feedback controls.",
        "Custom Canvas data visualizations (progress rings, donut charts, animated bar charts), OmniSegmentedControl, OmniBannerCard, and OmniEmptyState.",
        "Per-tool dismissible onboarding hints and tabular/monospace numeric typography (OmniTextStyles) across calculators, formatters, and decoders.",
      ),
      improvements = listOf(
        "Smoothed 360-degree North compass wrap interpolation with cardinal N/E/S/W dial labels, level-lock glow ring, and multi-bar dB sound meter.",
        "Added pinch-to-zoom/pan preview with Before/After toggle in Image Compressor and live gradient/WCAG visualizers in Colour Studio.",
        "Added compact dashboard grid toggle, default preferences in Settings, and adaptive NavigationRail on tablets/foldables.",
      ),
      fixes = listOf(
        "Eliminated heading snap when rotating past 0/360 degrees in Digital Compass.",
        "Improved Robolectric & unit test coverage for motion preferences, style presets, and changelog integrity.",
      ),
      knownLimitations = listOf(
        "AVIF encoding is not universally supported by Android's native Bitmap.CompressFormat across API 24+; WebP, PNG, and JPEG are encoded natively.",
        "Legacy binary .doc files rely on best-effort text run extraction; .docx, .pdf, and plain text provide full content inspection.",
        "Sound Level Detector dB readings are uncalibrated device estimates and vary by microphone hardware.",
        "Screen Ruler requires optional manual card calibration for exact physical millimetre/inch accuracy.",
      ),
    ),
    ReleaseEntry(
      versionName = "1.0",
      versionCode = 1,
      releaseDate = "2026-11-27",
      channel = "Initial Release",
      notes = "First complete release of OmniKit featuring 102 offline-first utilities, 50 independent interface styles, 32 colour themes, and an expanded Project Information Centre.",
      added = listOf(
        "52 primary calculators, converters, text, document, image, RNG, finance, colour, sensor, timer, QR, and hardware tools.",
        "50 additional utilities spanning developer formatters, statistics, academic GPA, shopping/energy estimators, media sizing, and accessibility.",
        "50 distinct Interface Styles paired independently with 32 Colour Themes (including Pure OLED #000000 and High-Contrast accessibility presets).",
        "Local persistence via Room Database and Jetpack DataStore Preferences.",
        "Expanded About & Project Information Centre with department overview, team directory, tech stack, privacy details, and open-source licences.",
      ),
      improvements = listOf(
        "Responsive multi-column category dashboard for phones, foldables, and tablets.",
        "Zero-permission Photo Picker & Storage Access Framework document workflows.",
      ),
      fixes = listOf(
        "Initial baseline build verified with domain unit tests and Robolectric UI tests.",
      ),
      knownLimitations = listOf(
        "AVIF encoding is not universally supported by Android's native Bitmap.CompressFormat across API 24+; WebP, PNG, and WebP/JPEG notes apply.",
      ),
    ),
  )
}
