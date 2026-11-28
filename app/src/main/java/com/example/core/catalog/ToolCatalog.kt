package com.example.core.catalog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Difference
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FileCopy
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Html
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Work
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolCategory(
  val id: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
) {
  CALCULATORS("calculators", "Calculators", "Math, percentages, dates & comparisons", Icons.Default.Calculate),
  CONVERTERS("converters", "Converters", "Units, currencies & price normalizers", Icons.Default.SwapHoriz),
  TEXT_TOOLS("text_tools", "Text Tools", "Counters, styling, casing, diff & lorem", Icons.Default.TextFields),
  DOCUMENTS("documents", "Documents", "Duplicate finder, PDF merge, split & info", Icons.Default.PictureAsPdf),
  IMAGES("images", "Images", "Compress, resize, crop, convert & EXIF", Icons.Default.Image),
  RANDOM_GENERATORS("random_generators", "Random Generators", "Dice, coins, passwords, teams & picks", Icons.Default.Casino),
  FINANCE("finance", "Finance", "Loans, EMI, savings, interest & tax", Icons.Default.AccountBalance),
  COLOURS_DESIGN("colours_design", "Colours & Design", "Pickers, palettes, gradients & WCAG", Icons.Default.Palette),
  SENSORS_HARDWARE("sensors_hardware", "Sensors & Hardware", "Compass, level, sound, torch, ruler & info", Icons.Default.Sensors),
  TIME_PRODUCTIVITY("time_productivity", "Time & Productivity", "Timers, stopwatch, Pomodoro, HIIT & clocks", Icons.Default.Timer),
  QR_ENCODING("qr_encoding", "QR & Encoding", "QR, barcodes, scanners, hashes & ciphers", Icons.Default.QrCode2),
  ADDITIONAL("additional", "Additional Utilities", "Developer, stats, shopping & content tools", Icons.Default.AutoAwesome),
}

@Immutable
data class ToolDefinition(
  val id: String,
  val title: String,
  val shortDescription: String,
  val category: ToolCategory,
  val icon: ImageVector,
  val aliases: List<String> = emptyList(),
  val isAdditional50: Boolean = false,
)

object ToolRegistry {
  val tools: List<ToolDefinition> = listOf(
    // ===== CATEGORY A: CALCULATORS AND CONVERTERS (9) =====
    ToolDefinition(
      id = "standard_calculator",
      title = "Standard & Scientific Calculator",
      shortDescription = "Precedence-aware math, trig, logs, factorials & history",
      category = ToolCategory.CALCULATORS,
      icon = Icons.Default.Calculate,
      aliases = listOf("calc", "scientific", "math", "sin", "cos", "log", "sqrt", "factorial", "expression"),
    ),
    ToolDefinition(
      id = "percentage_calculator",
      title = "Percentage Calculator",
      shortDescription = "7 percentage modes with clear formulas shown",
      category = ToolCategory.CALCULATORS,
      icon = Icons.Default.Percent,
      aliases = listOf("percent", "%", "increase", "decrease", "difference", "original value"),
    ),
    ToolDefinition(
      id = "unit_converter",
      title = "Unit Converter",
      shortDescription = "17 measurement categories with instant live conversion",
      category = ToolCategory.CONVERTERS,
      icon = Icons.Default.SwapHoriz,
      aliases = listOf("length", "weight", "mass", "temperature", "celsius", "fahrenheit", "area", "volume", "speed", "pressure", "energy", "power", "data", "frequency", "force", "density", "fuel", "angle"),
    ),
    ToolDefinition(
      id = "currency_converter",
      title = "Currency Converter",
      shortDescription = "42+ currencies with offline cache, manual & live rates",
      category = ToolCategory.CONVERTERS,
      icon = Icons.Default.CurrencyExchange,
      aliases = listOf("money", "forex", "exchange rate", "usd", "inr", "eur", "gbp", "jpy"),
    ),
    ToolDefinition(
      id = "discount_calculator",
      title = "Discount Calculator",
      shortDescription = "Sequential discounts, coupons, offer comparison & reverse",
      category = ToolCategory.CALCULATORS,
      icon = Icons.Default.ShoppingCart,
      aliases = listOf("sale", "off", "coupon", "savings", "discount calculation", "deal"),
    ),
    ToolDefinition(
      id = "tip_calculator",
      title = "Tip Calculator",
      shortDescription = "Tip percentage, custom splits, rounding & per-person total",
      category = ToolCategory.CALCULATORS,
      icon = Icons.Default.ReceiptLong,
      aliases = listOf("gratuity", "restaurant", "bill", "split"),
    ),
    ToolDefinition(
      id = "age_calculator",
      title = "Age Calculator",
      shortDescription = "Exact age, leap-year days, next birthday & weekday",
      category = ToolCategory.CALCULATORS,
      icon = Icons.Default.Cake,
      aliases = listOf("birthday", "dob", "birth date", "years old"),
    ),
    ToolDefinition(
      id = "date_difference",
      title = "Date Difference Calculator",
      shortDescription = "Days, weeks, months, years & optional time-of-day span",
      category = ToolCategory.CALCULATORS,
      icon = Icons.Default.DateRange,
      aliases = listOf("duration", "days between", "calendar", "interval"),
    ),
    ToolDefinition(
      id = "unit_price_comparator",
      title = "Unit Price & Currency Comparator",
      shortDescription = "Compare products across weights, volumes & currencies",
      category = ToolCategory.CONVERTERS,
      icon = Icons.Default.Balance,
      aliases = listOf("grocery", "price per kg", "price per 100g", "cheapest", "unit price"),
    ),

    // ===== CATEGORY B: TEXT UTILITIES (8) =====
    ToolDefinition(
      id = "word_counter",
      title = "Word & Character Counter",
      shortDescription = "Live words, chars, sentences, paragraphs, bytes & read time",
      category = ToolCategory.TEXT_TOOLS,
      icon = Icons.Default.FormatListNumbered,
      aliases = listOf("character", "count", "reading time", "speaking time", "length"),
    ),
    ToolDefinition(
      id = "unicode_styler",
      title = "Quick Text Formatter",
      shortDescription = "Copyable Unicode bold, italic, script, fraktur, small caps",
      category = ToolCategory.TEXT_TOOLS,
      icon = Icons.Default.TextFormat,
      aliases = listOf("unicode", "styled text", "fancy text", "bold", "italic", "strikethrough", "superscript", "subscript"),
    ),
    ToolDefinition(
      id = "case_converter",
      title = "Case Converter",
      shortDescription = "12 casing styles: camelCase, snake_case, Title Case & more",
      category = ToolCategory.TEXT_TOOLS,
      icon = Icons.Default.FormatSize,
      aliases = listOf("uppercase", "lowercase", "camel", "snake", "kebab", "pascal", "title case"),
    ),
    ToolDefinition(
      id = "duplicate_document_finder",
      title = "Duplicate Document Finder",
      shortDescription = "Compare whole PDF, TXT, DOCX & DOC files by hash & content",
      category = ToolCategory.DOCUMENTS,
      icon = Icons.Default.FileCopy,
      aliases = listOf("duplicate files", "dedup", "pdf duplicate", "docx", "similarity"),
    ),
    ToolDefinition(
      id = "text_reverser",
      title = "Text Reverser",
      shortDescription = "Reverse text, words, lines & sentences safely with emoji",
      category = ToolCategory.TEXT_TOOLS,
      icon = Icons.Default.Transform,
      aliases = listOf("backwards", "flip text", "mirror", "reverse"),
    ),
    ToolDefinition(
      id = "find_and_replace",
      title = "Find & Replace",
      shortDescription = "Match case, whole word, regex, highlights & undo history",
      category = ToolCategory.TEXT_TOOLS,
      icon = Icons.Default.FindReplace,
      aliases = listOf("search", "replace", "regex", "substitute"),
    ),
    ToolDefinition(
      id = "lorem_ipsum",
      title = "Lorem Ipsum (55+ Languages)",
      shortDescription = "Offline native-script placeholder generator in 55+ languages",
      category = ToolCategory.TEXT_TOOLS,
      icon = Icons.Default.Translate,
      aliases = listOf("placeholder", "dummy text", "hindi", "arabic", "japanese", "chinese", "paragraphs"),
    ),
    ToolDefinition(
      id = "encoding_toolkit",
      title = "Encoding & Cipher Toolkit",
      shortDescription = "Base16/32/58/64, URL, HTML, JSON, Binary, Morse & Ciphers",
      category = ToolCategory.QR_ENCODING,
      icon = Icons.Default.Code,
      aliases = listOf("base64", "hex", "binary", "rot13", "caesar", "vigenere", "morse", "atbash", "rail fence", "url encode"),
    ),

    // ===== CATEGORY C: IMAGE UTILITIES (5) =====
    ToolDefinition(
      id = "image_compressor",
      title = "Image Compressor",
      shortDescription = "Quality & target-size compression with before/after preview",
      category = ToolCategory.IMAGES,
      icon = Icons.Default.Compress,
      aliases = listOf("shrink", "kb", "mb", "compress photo", "reduce size"),
    ),
    ToolDefinition(
      id = "image_resizer",
      title = "Image Resizer",
      shortDescription = "Resize by pixels, percentage, aspect lock & social presets",
      category = ToolCategory.IMAGES,
      icon = Icons.Default.PhotoSizeSelectLarge,
      aliases = listOf("scale", "dimensions", "width", "height", "resize photo"),
    ),
    ToolDefinition(
      id = "image_converter",
      title = "Image Format Converter",
      shortDescription = "Convert between JPEG, PNG, WebP & AVIF locally",
      category = ToolCategory.IMAGES,
      icon = Icons.Default.PhotoLibrary,
      aliases = listOf("webp", "png", "jpg", "jpeg", "avif", "convert image"),
    ),
    ToolDefinition(
      id = "image_cropper",
      title = "Basic Image Cropper",
      shortDescription = "Interactive crop, aspect ratios, rotate, flip & zoom",
      category = ToolCategory.IMAGES,
      icon = Icons.Default.Crop,
      aliases = listOf("rotate", "flip", "square", "16:9", "4:3", "crop photo"),
    ),
    ToolDefinition(
      id = "image_base64",
      title = "Image Base64 Converter",
      shortDescription = "Convert images to Base64/data URI and decode back to PNG",
      category = ToolCategory.IMAGES,
      icon = Icons.Default.DataObject,
      aliases = listOf("data uri", "base64 image", "decode image"),
    ),

    // ===== CATEGORY D: RANDOM GENERATORS AND GAMES (9) =====
    ToolDefinition(
      id = "basic_dice",
      title = "Basic Dice Roller",
      shortDescription = "Fair unbiased D4, D6, D8, D10, D12, D20 & D100 with history",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.Casino,
      aliases = listOf("dice", "d20", "d6", "rpg", "board game"),
    ),
    ToolDefinition(
      id = "advanced_dice",
      title = "Advanced & Loaded Dice Roller",
      shortDescription = "Custom faces, stats & explicit Loaded/Biased mode",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.Casino,
      aliases = listOf("weighted dice", "biased", "loaded", "custom dice", "probability"),
    ),
    ToolDefinition(
      id = "basic_coin",
      title = "Basic Coin Flipper",
      shortDescription = "Fair 50/50 coin flip with multi-flip stats & history",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.MonetizationOn,
      aliases = listOf("heads", "tails", "toss", "coin"),
    ),
    ToolDefinition(
      id = "advanced_coin",
      title = "Advanced & Biased Coin Flipper",
      shortDescription = "Custom heads/tails odds (e.g. 70/30) with bias indicator",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.MonetizationOn,
      aliases = listOf("weighted coin", "biased coin", "odds"),
    ),
    ToolDefinition(
      id = "random_number",
      title = "Random Number Generator",
      shortDescription = "SecureRandom integers/decimals, steps, unique & sorting",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.Numbers,
      aliases = listOf("rng", "lottery", "range", "unique numbers"),
    ),
    ToolDefinition(
      id = "password_generator",
      title = "Password Generator",
      shortDescription = "Crypto-secure passwords, passphrases, PINs & Unicode sets",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.Password,
      aliases = listOf("passphrase", "pin", "pronounceable", "entropy", "security"),
    ),
    ToolDefinition(
      id = "username_generator",
      title = "Name & Username Generator",
      shortDescription = "Fictional names, handles, suffixes & multi-language bulk list",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.PersonAdd,
      aliases = listOf("handle", "gamer tag", "name generator", "alias"),
    ),
    ToolDefinition(
      id = "team_generator",
      title = "Team Generator",
      shortDescription = "Random or skill-balanced teams with participant locking",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.Groups,
      aliases = listOf("groups", "squads", "balance teams", "roster"),
    ),
    ToolDefinition(
      id = "decision_maker",
      title = "Yes / No Decision Maker",
      shortDescription = "Weighted random picker with custom options & history",
      category = ToolCategory.RANDOM_GENERATORS,
      icon = Icons.Default.HelpOutline,
      aliases = listOf("magic 8 ball", "wheel", "yes or no", "decide"),
    ),

    // ===== CATEGORY E: FINANCIAL CALCULATORS (4) =====
    ToolDefinition(
      id = "loan_emi",
      title = "Loan & EMI Calculator",
      shortDescription = "Reducing-balance vs flat rate, amortization & prepayments",
      category = ToolCategory.FINANCE,
      icon = Icons.Default.AccountBalance,
      aliases = listOf("emi", "mortgage", "loan", "amortization", "principal"),
    ),
    ToolDefinition(
      id = "savings_goal",
      title = "Savings Goal Calculator",
      shortDescription = "Target date, required contributions & interest scenarios",
      category = ToolCategory.FINANCE,
      icon = Icons.Default.Savings,
      aliases = listOf("goal", "save", "emergency fund", "target"),
    ),
    ToolDefinition(
      id = "interest_calculator",
      title = "Simple & Compound Interest",
      shortDescription = "Compounding frequencies, contributions & visual growth chart",
      category = ToolCategory.FINANCE,
      icon = Icons.Default.TrendingUp,
      aliases = listOf("compound", "simple interest", "apy", "investment", "growth"),
    ),
    ToolDefinition(
      id = "tax_calculator",
      title = "VAT / GST / Tax Calculator",
      shortDescription = "Add/remove tax, multi-component & editable GST/VAT presets",
      category = ToolCategory.FINANCE,
      icon = Icons.Default.AttachMoney,
      aliases = listOf("gst", "vat", "sales tax", "reverse tax", "cgst", "sgst"),
    ),

    // ===== CATEGORY F: COLOUR AND DESIGN TOOLS (5) =====
    ToolDefinition(
      id = "color_picker",
      title = "Interactive Colour Picker",
      shortDescription = "HSV wheel, RGB/HSL/HEX/Alpha sliders, favourites & recent",
      category = ToolCategory.COLOURS_DESIGN,
      icon = Icons.Default.ColorLens,
      aliases = listOf("color", "hex", "rgb", "hsl", "hsv", "wheel"),
    ),
    ToolDefinition(
      id = "photo_color_picker",
      title = "Colour Picker from Photo",
      shortDescription = "Tap-to-sample pixels with loupe zoom & dominant colours",
      category = ToolCategory.COLOURS_DESIGN,
      icon = Icons.Default.Colorize,
      aliases = listOf("eyedropper", "sample photo", "pixel color", "image color"),
    ),
    ToolDefinition(
      id = "image_palette_generator",
      title = "Palette Generator from Image",
      shortDescription = "Extract dominant & balanced palettes, save & export",
      category = ToolCategory.COLOURS_DESIGN,
      icon = Icons.Default.Palette,
      aliases = listOf("extract palette", "color scheme", "swatches"),
    ),
    ToolDefinition(
      id = "random_palette_generator",
      title = "Random Colour Palette",
      shortDescription = "Complementary, triadic, pastel, dark & lockable swatches",
      category = ToolCategory.COLOURS_DESIGN,
      icon = Icons.Default.Palette,
      aliases = listOf("color harmony", "triadic", "analogous", "monochromatic"),
    ),
    ToolDefinition(
      id = "gradient_generator",
      title = "Gradient Generator",
      shortDescription = "Linear & radial multi-stop editor with copyable CSS",
      category = ToolCategory.COLOURS_DESIGN,
      icon = Icons.Default.Gradient,
      aliases = listOf("css gradient", "linear", "radial", "stops"),
    ),

    // ===== CATEGORY G: SENSORS AND HARDWARE TOOLS (5) =====
    ToolDefinition(
      id = "digital_compass",
      title = "Digital Compass",
      shortDescription = "Smooth rotating magnetic dial, calibration & sensor status",
      category = ToolCategory.SENSORS_HARDWARE,
      icon = Icons.Default.Explore,
      aliases = listOf("north", "bearing", "azimuth", "magnetometer"),
    ),
    ToolDefinition(
      id = "bubble_level",
      title = "Bubble Level",
      shortDescription = "2-axis spirit level, horizontal/vertical angles & zero reset",
      category = ToolCategory.SENSORS_HARDWARE,
      icon = Icons.Default.Straighten,
      aliases = listOf("spirit level", "inclinometer", "tilt", "plumb"),
    ),
    ToolDefinition(
      id = "sound_level",
      title = "Sound Level Detector",
      shortDescription = "Live approximate dB meter, min/max/avg & waveform graph",
      category = ToolCategory.SENSORS_HARDWARE,
      icon = Icons.Default.GraphicEq,
      aliases = listOf("decibel", "db", "noise", "microphone", "audio meter"),
    ),
    ToolDefinition(
      id = "flashlight_screen_light",
      title = "Flashlight & Screen Light",
      shortDescription = "Torch SOS/pulse/timer plus full-screen RGB & warm light",
      category = ToolCategory.SENSORS_HARDWARE,
      icon = Icons.Default.FlashlightOn,
      aliases = listOf("torch", "sos", "strobe", "screen light", "lamp", "brightness"),
    ),
    ToolDefinition(
      id = "screen_ruler",
      title = "Screen Ruler",
      shortDescription = "Calibratable cm, mm & inch horizontal/vertical ruler",
      category = ToolCategory.SENSORS_HARDWARE,
      icon = Icons.Default.Straighten,
      aliases = listOf("measure", "cm", "inch", "mm", "calibrate"),
    ),

    // ===== CATEGORY H: TIME AND PRODUCTIVITY (4) =====
    ToolDefinition(
      id = "countdown_timer",
      title = "Countdown Timer",
      shortDescription = "Multi-timer presets with monotonic persistence & alerts",
      category = ToolCategory.TIME_PRODUCTIVITY,
      icon = Icons.Default.HourglassBottom,
      aliases = listOf("alarm", "countdown", "kitchen timer"),
    ),
    ToolDefinition(
      id = "stopwatch",
      title = "Stopwatch",
      shortDescription = "Monotonic millisecond timer with laps, best & average lap",
      category = ToolCategory.TIME_PRODUCTIVITY,
      icon = Icons.Default.Timer,
      aliases = listOf("laps", "chronometer", "split time"),
    ),
    ToolDefinition(
      id = "pomodoro_timer",
      title = "Pomodoro Timer",
      shortDescription = "Custom work/break cycles, auto-advance & daily sessions",
      category = ToolCategory.TIME_PRODUCTIVITY,
      icon = Icons.Default.Schedule,
      aliases = listOf("focus", "study", "work interval"),
    ),
    ToolDefinition(
      id = "hiit_timer",
      title = "HIIT / Interval Timer",
      shortDescription = "Warm-up, exercise, rest, rounds, sets & presets",
      category = ToolCategory.TIME_PRODUCTIVITY,
      icon = Icons.Default.FitnessCenter,
      aliases = listOf("workout", "tabata", "exercise", "rounds"),
    ),

    // ===== CATEGORY I: QR GENERATION (1) =====
    ToolDefinition(
      id = "qr_generator",
      title = "QR Code Generator",
      shortDescription = "Text, URL, vCard, Wi-Fi, Email, SMS, Geo, Calendar & verify",
      category = ToolCategory.QR_ENCODING,
      icon = Icons.Default.QrCode2,
      aliases = listOf("wifi qr", "vcard", "qr code", "png", "share qr"),
    ),

    // ===== CATEGORY J: HARDWARE AND SECURITY UTILITIES (2) =====
    ToolDefinition(
      id = "device_info",
      title = "Device Hardware Info",
      shortDescription = "Basic & advanced CPU, RAM, GPU, display, sensors & codecs",
      category = ToolCategory.SENSORS_HARDWARE,
      icon = Icons.Default.Devices,
      aliases = listOf("specs", "cpu", "gpu", "ram", "battery", "vulkan", "opengl", "codecs"),
    ),
    ToolDefinition(
      id = "hash_checksum",
      title = "Hash & Checksum Tool",
      shortDescription = "Streaming MD5, SHA-1, SHA-256, SHA-384, SHA-512 & CRC32 verify",
      category = ToolCategory.QR_ENCODING,
      icon = Icons.Default.Security,
      aliases = listOf("sha256", "md5", "crc32", "checksum", "verify file", "digest"),
    ),

    // ===== 50 ADDITIONAL USEFUL UTILITIES =====
    // A. Developer & Data (10)
    ToolDefinition("qr_barcode_scanner", "QR & Barcode Scanner", "Scan QR & barcodes live via CameraX or from an image", ToolCategory.QR_ENCODING, Icons.Default.QrCodeScanner, listOf("scan", "camera", "upc", "ean"), true),
    ToolDefinition("barcode_generator", "Barcode Generator", "Generate EAN-13, EAN-8, UPC-A, Code 128, PDF417 & Aztec", ToolCategory.QR_ENCODING, Icons.Default.QrCode2, listOf("ean13", "upc", "code128", "retail"), true),
    ToolDefinition("json_formatter", "JSON Formatter & Validator", "Pretty-print, minify, sort keys & inspect syntax errors", ToolCategory.ADDITIONAL, Icons.Default.DataObject, listOf("json", "lint", "minify", "pretty"), true),
    ToolDefinition("xml_formatter", "XML Formatter & Validator", "Indent, validate & inspect XML documents locally", ToolCategory.ADDITIONAL, Icons.Default.Code, listOf("xml", "pretty print", "validate"), true),
    ToolDefinition("csv_viewer", "CSV Viewer", "Import or paste CSV and browse in a structured table", ToolCategory.ADDITIONAL, Icons.Default.TableChart, listOf("csv", "spreadsheet", "table"), true),
    ToolDefinition("csv_to_json", "CSV to JSON Converter", "Convert CSV headers and rows into clean JSON arrays", ToolCategory.ADDITIONAL, Icons.Default.SwapHoriz, listOf("csv json", "parse csv"), true),
    ToolDefinition("xml_to_json", "XML to JSON Converter", "Transform XML elements and attributes into JSON", ToolCategory.ADDITIONAL, Icons.Default.SwapHoriz, listOf("xml json", "convert xml"), true),
    ToolDefinition("uuid_generator", "UUID Generator", "Generate standard v1, v4, v7 & nil UUIDs in bulk", ToolCategory.ADDITIONAL, Icons.Default.Key, listOf("guid", "uuid4", "uuid7"), true),
    ToolDefinition("timestamp_converter", "Timestamp Converter", "Convert Unix epoch seconds/millis to ISO & local dates", ToolCategory.ADDITIONAL, Icons.Default.AccessTime, listOf("epoch", "unix", "iso8601"), true),
    ToolDefinition("regex_tester", "Regex Tester", "Test regular expressions with flags and match highlighting", ToolCategory.ADDITIONAL, Icons.Default.FindReplace, listOf("regular expression", "pattern", "match"), true),

    // B. Date, Time & Mathematics (10)
    ToolDefinition("timezone_converter", "Time Zone Converter", "Convert dates & times across global IANA time zones", ToolCategory.TIME_PRODUCTIVITY, Icons.Default.Public, listOf("tz", "utc", "ist", "est", "pst"), true),
    ToolDefinition("world_clock", "World Clock", "Track multiple selected cities and UTC offsets live", ToolCategory.TIME_PRODUCTIVITY, Icons.Default.Schedule, listOf("cities", "global time"), true),
    ToolDefinition("business_day_calc", "Business Day Calculator", "Count working days excluding weekends & custom holidays", ToolCategory.TIME_PRODUCTIVITY, Icons.Default.Work, listOf("workdays", "weekdays", "holidays"), true),
    ToolDefinition("weekday_doy_finder", "Weekday & Day-of-Year Finder", "Find weekday, ISO week number, leap year & day-of-year", ToolCategory.TIME_PRODUCTIVITY, Icons.Default.Today, listOf("week number", "day of year", "calendar"), true),
    ToolDefinition("ratio_calculator", "Ratio Calculator", "Simplify ratios and solve A:B = C:X proportions", ToolCategory.CALCULATORS, Icons.Default.Functions, listOf("proportion", "simplify ratio"), true),
    ToolDefinition("fraction_calculator", "Fraction Calculator", "Add, subtract, multiply, divide, simplify & compare fractions", ToolCategory.CALCULATORS, Icons.Default.Functions, listOf("numerator", "denominator", "gcd"), true),
    ToolDefinition("statistics_calculator", "Statistics Calculator", "Mean, median, mode, min, max, sum & range", ToolCategory.ADDITIONAL, Icons.Default.Analytics, listOf("average", "median", "mode"), true),
    ToolDefinition("variance_stddev", "Variance & Std Deviation", "Population and sample variance, SD & standard error", ToolCategory.ADDITIONAL, Icons.Default.Analytics, listOf("sigma", "standard deviation", "variance"), true),
    ToolDefinition("gpa_calculator", "Grade & GPA Calculator", "Weighted course grades & configurable 4.0/10.0 GPA scale", ToolCategory.ADDITIONAL, Icons.Default.School, listOf("cgpa", "college", "grades"), true),
    ToolDefinition("exam_marks_calc", "Exam Marks Calculator", "Total marks, percentage, grade & target score needed", ToolCategory.ADDITIONAL, Icons.Default.School, listOf("marks", "score", "pass"), true),

    // C. Shopping, Money & Measurement (10)
    ToolDefinition("bill_splitter", "Bill Splitter", "Equal or custom per-person shares with tax & tip", ToolCategory.FINANCE, Icons.Default.ReceiptLong, listOf("split bill", "group expense"), true),
    ToolDefinition("fuel_cost_calc", "Fuel Cost Calculator", "Estimate trip fuel needed, total cost & cost per km/mi", ToolCategory.ADDITIONAL, Icons.Default.LocalGasStation, listOf("gas", "petrol", "mileage", "trip"), true),
    ToolDefinition("electricity_bill", "Electricity Bill Estimator", "Estimate kWh usage and tiered tariff slab billing", ToolCategory.ADDITIONAL, Icons.Default.Bolt, listOf("kwh", "power bill", "watt", "tariff"), true),
    ToolDefinition("data_transfer_time", "Data Transfer Time", "Estimate upload/download duration by size & bandwidth", ToolCategory.CONVERTERS, Icons.Default.NetworkCheck, listOf("mbps", "gbps", "download time"), true),
    ToolDefinition("file_size_converter", "File Size Converter", "Convert Bytes, KB/KiB, MB/MiB, GB/GiB & TB/TiB", ToolCategory.CONVERTERS, Icons.Default.SdStorage, listOf("storage", "mib", "gib", "bytes"), true),
    ToolDefinition("video_file_size", "Video File Size Estimator", "Estimate video size from duration, video & audio bitrates", ToolCategory.ADDITIONAL, Icons.Default.VideoFile, listOf("bitrate", "mp4", "recording size"), true),
    ToolDefinition("audio_file_size", "Audio File Size Estimator", "Estimate MP3/AAC/FLAC/WAV file sizes from bitrate & length", ToolCategory.ADDITIONAL, Icons.Default.AudioFile, listOf("wav", "mp3", "flac", "bitrate"), true),
    ToolDefinition("aspect_ratio_calc", "Aspect Ratio Calculator", "Compute simplified ratios & proportional scaled dimensions", ToolCategory.ADDITIONAL, Icons.Default.AspectRatio, listOf("16:9", "resolution", "scale"), true),
    ToolDefinition("ppi_dpi_calc", "PPI / DPI Calculator", "Compute pixel density, total pixels & dot pitch", ToolCategory.ADDITIONAL, Icons.Default.Memory, listOf("screen density", "ppi", "dpi", "diagonal"), true),
    ToolDefinition("print_size_calc", "Print Size Calculator", "Find physical print dimensions in inches/cm at target DPI", ToolCategory.ADDITIONAL, Icons.Default.Print, listOf("300 dpi", "poster", "photo print"), true),

    // D. Text & Content Utilities (12)
    ToolDefinition("text_byte_size", "Text Byte-Size Analyzer", "Compare byte sizes across UTF-8, UTF-16 & ASCII encodings", ToolCategory.TEXT_TOOLS, Icons.Default.SdStorage, listOf("utf8", "utf16", "bytes"), true),
    ToolDefinition("text_diff", "Text Difference Comparer", "Line-by-line LCS diff highlighting additions & removals", ToolCategory.TEXT_TOOLS, Icons.Default.Compare, listOf("diff", "compare text", "changes"), true),
    ToolDefinition("line_sorter", "Line Sorter", "Sort lines alphabetically, numerically, by length or reverse", ToolCategory.TEXT_TOOLS, Icons.Default.SortByAlpha, listOf("sort", "alphabetize", "order lines"), true),
    ToolDefinition("line_deduplicator", "Line Deduplicator", "Remove duplicate lines with case & trim options", ToolCategory.TEXT_TOOLS, Icons.Default.FilterList, listOf("unique lines", "dedup lines"), true),
    ToolDefinition("whitespace_cleaner", "Whitespace Cleaner", "Strip extra spaces, tabs, blank lines & trailing spaces", ToolCategory.TEXT_TOOLS, Icons.Default.CleaningServices, listOf("trim", "clean text", "blank lines"), true),
    ToolDefinition("slug_generator", "Slug Generator", "Convert titles into clean URL-safe ASCII slugs", ToolCategory.TEXT_TOOLS, Icons.Default.Tag, listOf("permalink", "url slug", "kebab"), true),
    ToolDefinition("url_inspector", "URL Inspector", "Parse protocol, host, port, path, query params & fragment", ToolCategory.ADDITIONAL, Icons.Default.Link, listOf("query string", "uri", "parse url"), true),
    ToolDefinition("html_entity_converter", "HTML Entity Converter", "Encode & decode named and numeric HTML entities", ToolCategory.TEXT_TOOLS, Icons.Default.Html, listOf("escape html", "entities", "amp"), true),
    ToolDefinition("unicode_explorer", "Unicode Explorer", "Inspect code points, UTF-8/16 bytes, names & categories", ToolCategory.TEXT_TOOLS, Icons.Default.Info, listOf("codepoint", "u+", "emoji inspect"), true),
    ToolDefinition("char_frequency", "Character Frequency Analyzer", "Count and rank character occurrences with percentages", ToolCategory.TEXT_TOOLS, Icons.Default.Analytics, listOf("letter frequency", "histogram"), true),
    ToolDefinition("word_frequency", "Word Frequency Analyzer", "Rank most frequent words with stop-word filter", ToolCategory.TEXT_TOOLS, Icons.Default.Analytics, listOf("word count", "keywords"), true),
    ToolDefinition("reading_speaking_time", "Reading & Speaking Estimator", "Estimate reading & presentation time at custom WPM", ToolCategory.TEXT_TOOLS, Icons.Default.RecordVoiceOver, listOf("wpm", "speech", "presentation"), true),

    // E. Security, Accessibility & Documents (8)
    ToolDefinition("password_strength", "Password Strength Tester", "Local entropy, crack-time & weak-pattern audit (never sent)", ToolCategory.ADDITIONAL, Icons.Default.VerifiedUser, listOf("entropy", "strength", "audit password"), true),
    ToolDefinition("contrast_checker", "Colour Contrast Checker", "WCAG 2.1 contrast ratio & AA/AAA normal/large pass check", ToolCategory.COLOURS_DESIGN, Icons.Default.Contrast, listOf("wcag", "accessibility", "a11y", "contrast"), true),
    ToolDefinition("color_blindness_sim", "Colour-Blindness Simulator", "Preview colours in Protanopia, Deuteranopia & Tritanopia", ToolCategory.COLOURS_DESIGN, Icons.Default.Visibility, listOf("cvd", "protanopia", "deuteranopia", "tritanopia"), true),
    ToolDefinition("exif_viewer", "Image Metadata (EXIF) Viewer", "Inspect camera, lens, ISO, dimensions & GPS EXIF tags", ToolCategory.IMAGES, Icons.Default.Info, listOf("exif", "metadata", "camera info"), true),
    ToolDefinition("exif_remover", "Image Metadata Remover", "Strip EXIF/GPS metadata and save a clean privacy copy", ToolCategory.IMAGES, Icons.Default.Lock, listOf("strip exif", "remove gps", "privacy photo"), true),
    ToolDefinition("pdf_info_viewer", "PDF Information Viewer", "Inspect PDF page count, page sizes, title, author & version", ToolCategory.DOCUMENTS, Icons.Default.Description, listOf("pdf metadata", "pages", "pdf info"), true),
    ToolDefinition("pdf_page_reorder", "PDF Page Extractor & Reorder", "Pick, reorder or remove PDF pages and save a new PDF", ToolCategory.DOCUMENTS, Icons.Default.PictureAsPdf, listOf("extract pages", "reorder pdf"), true),
    ToolDefinition("pdf_merge_split", "PDF Merge & Split Utility", "Merge multiple PDFs or split a PDF by custom page ranges", ToolCategory.DOCUMENTS, Icons.Default.MergeType, listOf("combine pdf", "split pdf", "merge"), true),
  )

  fun findById(id: String): ToolDefinition? = tools.firstOrNull { it.id == id }

  fun search(query: String, hiddenIds: Set<String> = emptySet(), hiddenCats: Set<String> = emptySet()): List<ToolDefinition> {
    val q = query.trim().lowercase()
    val visible = tools.filter { it.id !in hiddenIds && it.category.id !in hiddenCats }
    if (q.isEmpty()) return visible
    return visible.mapNotNull { tool ->
      val titleLower = tool.title.lowercase()
      val descLower = tool.shortDescription.lowercase()
      val catLower = tool.category.title.lowercase()
      val score = when {
        titleLower == q -> 100
        titleLower.startsWith(q) -> 80
        titleLower.contains(q) -> 60
        tool.aliases.any { it.lowercase() == q } -> 55
        tool.aliases.any { it.lowercase().contains(q) } -> 45
        descLower.contains(q) -> 30
        catLower.contains(q) -> 20
        else -> 0
      }
      if (score > 0) tool to score else null
    }.sortedByDescending { it.second }.map { it.first }
  }
}
