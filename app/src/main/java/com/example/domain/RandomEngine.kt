package com.example.domain

import java.security.SecureRandom
import kotlin.math.ln
import kotlin.math.pow

object RandomEngine {
  private val secureRandom = SecureRandom()

  // ---- Dice ----
  fun rollFairDie(sides: Int, random: java.util.Random = secureRandom): Int {
    require(sides >= 2) { "Dice must have at least 2 sides" }
    return random.nextInt(sides) + 1
  }

  fun rollWeightedDie(weights: List<Double>, random: java.util.Random = secureRandom): Int {
    require(weights.isNotEmpty()) { "Weights cannot be empty" }
    val clean = weights.map { it.coerceAtLeast(0.0) }
    val sum = clean.sum()
    require(sum > 0.0) { "Total weight must be greater than zero" }
    val r = random.nextDouble() * sum
    var cumulative = 0.0
    for (i in clean.indices) {
      cumulative += clean[i]
      if (r <= cumulative) return i + 1
    }
    return clean.size
  }

  // ---- Coin ----
  enum class CoinSide { HEADS, TAILS }

  fun flipCoin(headsProbability: Double = 0.5, random: java.util.Random = secureRandom): CoinSide {
    val p = headsProbability.coerceIn(0.0, 1.0)
    return if (random.nextDouble() < p) CoinSide.HEADS else CoinSide.TAILS
  }

  // ---- Random Numbers ----
  fun generateNumbers(
    min: Double,
    max: Double,
    count: Int,
    decimals: Boolean,
    unique: Boolean,
    step: Double = 1.0,
    sortAsc: Boolean = false,
    random: java.util.Random = secureRandom,
  ): Result<List<Double>> = runCatching {
    require(max >= min) { "Maximum must be >= minimum" }
    require(count in 1..500) { "Count must be 1..500" }
    val effStep = if (step > 0) step else 1.0
    val results = if (!decimals) {
      val minL = kotlin.math.ceil(min).toLong()
      val maxL = kotlin.math.floor(max).toLong()
      val stepL = kotlin.math.max(1L, effStep.toLong())
      val totalSlots = ((maxL - minL) / stepL) + 1
      require(totalSlots >= 1) { "No integers exist in range" }
      if (unique) {
        require(count <= totalSlots) { "Only $totalSlots unique values exist in range" }
        val pool = LinkedHashSet<Double>()
        while (pool.size < count) {
          val slot = (random.nextDouble() * totalSlots).toLong().coerceIn(0, totalSlots - 1)
          pool += (minL + slot * stepL).toDouble()
        }
        pool.toList()
      } else {
        List(count) {
          val slot = (random.nextDouble() * totalSlots).toLong().coerceIn(0, totalSlots - 1)
          (minL + slot * stepL).toDouble()
        }
      }
    } else {
      if (unique) {
        val set = LinkedHashSet<Double>()
        var attempts = 0
        while (set.size < count && attempts < count * 50) {
          val v = min + random.nextDouble() * (max - min)
          set += kotlin.math.round(v * 10000.0) / 10000.0
          attempts++
        }
        set.toList()
      } else {
        List(count) { kotlin.math.round((min + random.nextDouble() * (max - min)) * 10000.0) / 10000.0 }
      }
    }
    if (sortAsc) results.sorted() else results
  }

  // ---- Password Generator & Strength ----
  enum class PasswordMode(val label: String) {
    STANDARD("Standard Characters"),
    PASSPHRASE("Passphrase (Words)"),
    PIN("Numeric PIN"),
    PRONOUNCEABLE("Pronounceable"),
  }

  data class PasswordOptions(
    val mode: PasswordMode = PasswordMode.STANDARD,
    val length: Int = 16,
    val wordCount: Int = 4,
    val separator: String = "-",
    val includeUpper: Boolean = true,
    val includeLower: Boolean = true,
    val includeDigits: Boolean = true,
    val includeSymbols: Boolean = true,
    val includeUnicodeScript: Boolean = false,
    val avoidAmbiguous: Boolean = false,
    val excludedChars: String = "",
    val customChars: String = "",
  )

  private val passphraseWords = listOf(
    "anchor", "beacon", "cedar", "delta", "ember", "falcon", "glacier", "harbor", "indigo", "jasper",
    "kestrel", "lantern", "marble", "nebula", "oakland", "prism", "quartz", "ripple", "summit", "timber",
    "umbra", "velvet", "willow", "zenith", "aurora", "breeze", "canyon", "drift", "eclipse", "fjord",
    "granite", "horizon", "island", "jungle", "kinetic", "lagoon", "meadow", "nomad", "orbit", "pebble",
    "quest", "ravine", "saffron", "tundra", "utopia", "valley", "wander", "zephyr",
  )

  fun generatePassword(opts: PasswordOptions, random: SecureRandom = secureRandom): Result<Pair<String, Double>> = runCatching {
    when (opts.mode) {
      PasswordMode.PIN -> {
        val len = opts.length.coerceIn(4, 32)
        val pwd = buildString { repeat(len) { append(random.nextInt(10)) } }
        val entropy = len * ln(10.0) / ln(2.0)
        pwd to entropy
      }
      PasswordMode.PASSPHRASE -> {
        val wc = opts.wordCount.coerceIn(2, 12)
        val words = List(wc) { passphraseWords[random.nextInt(passphraseWords.size)] }
        val pwd = words.joinToString(opts.separator)
        val entropy = wc * ln(passphraseWords.size.toDouble()) / ln(2.0)
        pwd to entropy
      }
      PasswordMode.PRONOUNCEABLE -> {
        val len = opts.length.coerceIn(6, 64)
        val cons = "bcdfghjklmnpqrstvwxyz"
        val vows = "aeiou"
        val pwd = buildString {
          for (i in 0 until len) {
            val ch = if (i % 2 == 0) cons[random.nextInt(cons.length)] else vows[random.nextInt(vows.length)]
            append(if (opts.includeUpper && i % 5 == 0) ch.uppercaseChar() else ch)
          }
        }
        val entropy = len * 3.5
        pwd to entropy
      }
      PasswordMode.STANDARD -> {
        val ambiguous = setOf('0', 'O', 'o', '1', 'l', 'I', '|')
        val excluded = opts.excludedChars.toSet()
        val pool = buildString {
          if (opts.includeUpper) append("ABCDEFGHIJKLMNOPQRSTUVWXYZ")
          if (opts.includeLower) append("abcdefghijklmnopqrstuvwxyz")
          if (opts.includeDigits) append("0123456789")
          if (opts.includeSymbols) append("!@#$%^&*()-_=+[]{}<>?/")
          if (opts.includeUnicodeScript) append("अआइईकखगघचजटडतदथनपबमयरलवशसहابتثجحخدذرزسشصضطظعغفقكلمنهوي")
          append(opts.customChars)
        }.filter { ch -> ch !in excluded && (!opts.avoidAmbiguous || ch !in ambiguous) }
          .toList()
          .distinct()

        require(pool.isNotEmpty()) { "Character pool is empty; enable at least one character set" }
        val len = opts.length.coerceIn(4, 128)
        val pwd = buildString { repeat(len) { append(pool[random.nextInt(pool.size)]) } }
        val entropy = len * (ln(pool.size.toDouble()) / ln(2.0))
        pwd to entropy
      }
    }
  }

  data class PasswordStrengthReport(
    val score0to100: Int,
    val label: String,
    val entropyBits: Double,
    val estimatedCrackTime: String,
    val warnings: List<String>,
  )

  fun analyzePasswordStrength(password: String): PasswordStrengthReport {
    if (password.isEmpty()) return PasswordStrengthReport(0, "Empty", 0.0, "Instant", listOf("Enter a password to evaluate"))
    val hasLower = password.any { it.isLowerCase() }
    val hasUpper = password.any { it.isUpperCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }
    var poolSize = 0
    if (hasLower) poolSize += 26
    if (hasUpper) poolSize += 26
    if (hasDigit) poolSize += 10
    if (hasSymbol) poolSize += 32
    if (poolSize == 0) poolSize = 26

    val uniqueChars = password.toSet().size
    val warnings = mutableListOf<String>()
    val lower = password.lowercase()
    val common = setOf("password", "123456", "qwerty", "admin", "letmein", "welcome", "iloveyou", "abc123")
    if (lower in common || common.any { lower.contains(it) }) warnings += "Contains a commonly guessed pattern"
    if (password.length < 8) warnings += "Too short (< 8 characters)"
    if (uniqueChars <= password.length / 2 && password.length >= 6) warnings += "High character repetition reduces strength"
    if (Regex("(012|123|234|345|456|567|678|789|abc|bcd|cde)").containsMatchIn(lower)) warnings += "Contains sequential characters"

    var entropy = password.length * (ln(poolSize.toDouble()) / ln(2.0))
    if (warnings.isNotEmpty()) entropy *= 0.65
    val score = ((entropy / 85.0) * 100.0).toInt().coerceIn(5, 100)
    val label = when {
      score < 25 -> "Very Weak"
      score < 45 -> "Weak"
      score < 68 -> "Moderate"
      score < 85 -> "Strong"
      else -> "Very Strong"
    }
    val guessesPerSec = 1e10
    val seconds = 2.0.pow(entropy.coerceAtMost(80.0)) / guessesPerSec
    val crackStr = when {
      seconds < 1 -> "Instant"
      seconds < 60 -> "${seconds.toInt()} seconds"
      seconds < 3600 -> "${(seconds / 60).toInt()} minutes"
      seconds < 86400 -> "${(seconds / 3600).toInt()} hours"
      seconds < 31536000 -> "${(seconds / 86400).toInt()} days"
      seconds < 31536000.0 * 1000 -> "${(seconds / 31536000).toInt()} years"
      else -> "Centuries+"
    }
    return PasswordStrengthReport(score, label, entropy, crackStr, warnings)
  }

  // ---- Names & Usernames ----
  private val firstNames = mapOf(
    "English" to listOf("Liam", "Emma", "Noah", "Olivia", "Aria", "Ethan", "Maya", "Lucas", "Clara", "Julian"),
    "Indian" to listOf("Aarav", "Ananya", "Vihaan", "Diya", "Rohan", "Meera", "Kabir", "Ishaan", "Kavya", "Dev"),
    "Fantasy" to listOf("Aeloria", "Kaelen", "Lyra", "Theron", "Seraphina", "Dorian", "Nyx", "Caspian", "Vesper", "Orin"),
    "Japanese" to listOf("Haruto", "Yui", "Ren", "Sakura", "Sora", "Hina", "Kaito", "Aoi", "Riku", "Mei"),
  )
  private val lastNames = mapOf(
    "English" to listOf("Mercer", "Bennett", "Hayes", "Brooks", "Foster", "Reed", "Parker", "Collins"),
    "Indian" to listOf("Sharma", "Mehta", "Nair", "Kulkarni", "Rao", "Verma", "Kapoor", "Iyer"),
    "Fantasy" to listOf("Stormwind", "Nightshade", "Starfall", "Ironcrest", "Ashvale", "Moonwhisper"),
    "Japanese" to listOf("Tanaka", "Sato", "Takahashi", "Kobayashi", "Nakamura", "Yamamoto"),
  )
  private val adjectives = listOf("swift", "neon", "quiet", "cobalt", "crimson", "pixel", "lunar", "velvet", "solar", "arctic")
  private val nouns = listOf("fox", "comet", "coder", "drift", "falcon", "prism", "spark", "lynx", "pulse", "voyager")

  fun generateNames(style: String, bulkCount: Int): List<String> {
    val f = firstNames[style] ?: firstNames.getValue("English")
    val l = lastNames[style] ?: lastNames.getValue("English")
    return List(bulkCount.coerceIn(1, 50)) {
      "${f[secureRandom.nextInt(f.size)]} ${l[secureRandom.nextInt(l.size)]}"
    }
  }

  fun generateUsernames(separator: String, addNumbers: Boolean, maxLen: Int, bulkCount: Int): List<String> {
    return List(bulkCount.coerceIn(1, 50)) {
      val a = adjectives[secureRandom.nextInt(adjectives.size)]
      val n = nouns[secureRandom.nextInt(nouns.size)]
      val num = if (addNumbers) "${secureRandom.nextInt(10, 999)}" else ""
      val raw = if (num.isEmpty()) "$a$separator$n" else "$a$separator$n$separator$num"
      raw.take(maxLen.coerceIn(6, 32))
    }
  }

  // ---- Team Generator ----
  data class Participant(val name: String, val skill: Int = 5, val lockedTeamIndex: Int? = null)

  fun generateTeams(
    participants: List<Participant>,
    teamCount: Int,
    balanceBySkill: Boolean,
  ): List<List<Participant>> {
    val k = teamCount.coerceIn(1, maxOf(1, participants.size))
    val teams = List(k) { mutableListOf<Participant>() }
    val locked = participants.filter { it.lockedTeamIndex != null && it.lockedTeamIndex in 0 until k }
    locked.forEach { p -> teams[p.lockedTeamIndex!!].add(p) }

    val unlocked = participants.filter { it.lockedTeamIndex == null || it.lockedTeamIndex !in 0 until k }
      .shuffled(secureRandom)

    if (balanceBySkill) {
      val sorted = unlocked.sortedByDescending { it.skill }
      for (p in sorted) {
        val target = teams.indices.minWith(
          compareBy<Int> { teams[it].sumOf { m -> m.skill } }.thenBy { teams[it].size },
        )
        teams[target].add(p)
      }
    } else {
      unlocked.forEachIndexed { idx, p ->
        val target = teams.indices.minBy { teams[it].size }
        teams[target].add(p)
      }
    }
    return teams
  }

  // ---- Weighted Decision Picker ----
  fun pickWeightedChoice(choices: List<Pair<String, Double>>, random: java.util.Random = secureRandom): String {
    val clean = choices.filter { it.first.isNotBlank() && it.second > 0.0 }
    if (clean.isEmpty()) return "Yes"
    val idx = rollWeightedDie(clean.map { it.second }, random) - 1
    return clean[idx].first
  }
}
