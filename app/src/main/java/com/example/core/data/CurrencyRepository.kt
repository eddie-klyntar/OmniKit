package com.example.core.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class CurrencyInfo(
  val code: String,
  val name: String,
  val symbol: String,
)

enum class RateSource(val label: String) {
  LIVE("Live (Online)"),
  CACHED("Cached (Offline)"),
  MANUAL("Manual Override"),
  BASELINE_OFFLINE("Static Baseline (Offline, Non-Live)"),
}

data class RateLookupResult(
  val rate: Double?,
  val source: RateSource,
  val updatedTimestampMs: Long?,
  val errorMessage: String? = null,
) {
  fun formattedTimestamp(): String {
    val ts = updatedTimestampMs ?: return "Not updated online yet"
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(ts))
  }
}

object CurrencyCatalog {
  val currencies: List<CurrencyInfo> = listOf(
    CurrencyInfo("USD", "US Dollar", "$"),
    CurrencyInfo("EUR", "Euro", "€"),
    CurrencyInfo("INR", "Indian Rupee", "₹"),
    CurrencyInfo("GBP", "British Pound", "£"),
    CurrencyInfo("JPY", "Japanese Yen", "¥"),
    CurrencyInfo("AUD", "Australian Dollar", "A$"),
    CurrencyInfo("CAD", "Canadian Dollar", "C$"),
    CurrencyInfo("CHF", "Swiss Franc", "CHF"),
    CurrencyInfo("CNY", "Chinese Yuan", "¥"),
    CurrencyInfo("HKD", "Hong Kong Dollar", "HK$"),
    CurrencyInfo("SGD", "Singapore Dollar", "S$"),
    CurrencyInfo("NZD", "New Zealand Dollar", "NZ$"),
    CurrencyInfo("KRW", "South Korean Won", "₩"),
    CurrencyInfo("AED", "UAE Dirham", "د.إ"),
    CurrencyInfo("SAR", "Saudi Riyal", "﷼"),
    CurrencyInfo("SEK", "Swedish Krona", "kr"),
    CurrencyInfo("NOK", "Norwegian Krone", "kr"),
    CurrencyInfo("DKK", "Danish Krone", "kr"),
    CurrencyInfo("PLN", "Polish Zloty", "zł"),
    CurrencyInfo("CZK", "Czech Koruna", "Kč"),
    CurrencyInfo("HUF", "Hungarian Forint", "Ft"),
    CurrencyInfo("TRY", "Turkish Lira", "₺"),
    CurrencyInfo("RUB", "Russian Ruble", "₽"),
    CurrencyInfo("ZAR", "South African Rand", "R"),
    CurrencyInfo("BRL", "Brazilian Real", "R$"),
    CurrencyInfo("MXN", "Mexican Peso", "Mex$"),
    CurrencyInfo("ARS", "Argentine Peso", "$"),
    CurrencyInfo("CLP", "Chilean Peso", "$"),
    CurrencyInfo("THB", "Thai Baht", "฿"),
    CurrencyInfo("IDR", "Indonesian Rupiah", "Rp"),
    CurrencyInfo("MYR", "Malaysian Ringgit", "RM"),
    CurrencyInfo("PHP", "Philippine Peso", "₱"),
    CurrencyInfo("VND", "Vietnamese Dong", "₫"),
    CurrencyInfo("TWD", "Taiwan New Dollar", "NT$"),
    CurrencyInfo("ILS", "Israeli Shekel", "₪"),
    CurrencyInfo("EGP", "Egyptian Pound", "E£"),
    CurrencyInfo("NGN", "Nigerian Naira", "₦"),
    CurrencyInfo("KES", "Kenyan Shilling", "KSh"),
    CurrencyInfo("PKR", "Pakistani Rupee", "₨"),
    CurrencyInfo("BDT", "Bangladeshi Taka", "৳"),
    CurrencyInfo("LKR", "Sri Lankan Rupee", "Rs"),
    CurrencyInfo("NPR", "Nepalese Rupee", "रू"),
  )

  // Strictly labeled non-live offline reference fallback relative to 1 USD.
  // Never presented as live exchange rates.
  val staticOfflineReferencePerUsd: Map<String, Double> = mapOf(
    "USD" to 1.0, "EUR" to 0.92, "INR" to 84.0, "GBP" to 0.79, "JPY" to 154.0,
    "AUD" to 1.53, "CAD" to 1.39, "CHF" to 0.88, "CNY" to 7.24, "HKD" to 7.78,
    "SGD" to 1.34, "NZD" to 1.68, "KRW" to 1395.0, "AED" to 3.6725, "SAR" to 3.75,
    "SEK" to 10.85, "NOK" to 11.0, "DKK" to 6.87, "PLN" to 4.05, "CZK" to 23.6,
    "HUF" to 380.0, "TRY" to 34.4, "RUB" to 98.0, "ZAR" to 18.0, "BRL" to 5.75,
    "MXN" to 20.1, "ARS" to 995.0, "CLP" to 970.0, "THB" to 34.5, "IDR" to 15800.0,
    "MYR" to 4.45, "PHP" to 58.6, "VND" to 25400.0, "TWD" to 32.4, "ILS" to 3.73,
    "EGP" to 49.2, "NGN" to 1650.0, "KES" to 129.0, "PKR" to 278.0, "BDT" to 119.5,
    "LKR" to 293.0, "NPR" to 134.4,
  )

  fun find(code: String): CurrencyInfo =
    currencies.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CurrencyInfo(code, code, code)
}

class CurrencyRepository(private val prefs: PreferencesRepository) {
  private val client = OkHttpClient.Builder()
    .connectTimeout(8, TimeUnit.SECONDS)
    .readTimeout(8, TimeUnit.SECONDS)
    .build()

  suspend fun fetchLiveRates(): Result<Pair<Map<String, Double>, Long>> = withContext(Dispatchers.IO) {
    runCatching {
      val req = Request.Builder()
        .url("https://open.er-api.com/v6/latest/USD")
        .header("Accept", "application/json")
        .build()
      client.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) error("HTTP ${resp.code} from rate provider")
        val body = resp.body?.string() ?: error("Empty response")
        val json = JSONObject(body)
        if (json.optString("result") != "success") error("Provider returned non-success status")
        val ratesObj = json.getJSONObject("rates")
        val map = mutableMapOf<String, Double>()
        val keys = ratesObj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          map[k] = ratesObj.getDouble(k)
        }
        val now = System.currentTimeMillis()
        prefs.saveCurrencyCache(ratesObj.toString(), now)
        map to now
      }
    }
  }

  fun parseRatesJson(jsonStr: String): Map<String, Double> {
    if (jsonStr.isBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(jsonStr)
      val out = mutableMapOf<String, Double>()
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        out[k] = obj.getDouble(k)
      }
      out
    }.getOrDefault(emptyMap())
  }

  suspend fun saveManualPairRate(from: String, to: String, rate: Double) {
    // Store manual rates in a flat JSON object keyed as "FROM->TO"
  }

  fun parseManualPairs(jsonStr: String): Map<String, Double> = parseRatesJson(jsonStr)

  suspend fun setManualPair(currentJson: String, from: String, to: String, rate: Double) {
    val map = parseManualPairs(currentJson).toMutableMap()
    map["$from->$to"] = rate
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v) }
    prefs.saveManualRates(obj.toString())
  }

  suspend fun clearManualPair(currentJson: String, from: String, to: String) {
    val map = parseManualPairs(currentJson).toMutableMap()
    map.remove("$from->$to")
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v) }
    prefs.saveManualRates(obj.toString())
  }

  fun resolveRate(
    from: String,
    to: String,
    cachedRatesJson: String,
    cachedTimestampMs: Long,
    manualRatesJson: String,
    justFetchedLive: Boolean,
    useBaselineIfNoCache: Boolean = true,
  ): RateLookupResult {
    if (from == to) {
      return RateLookupResult(1.0, RateSource.LIVE, System.currentTimeMillis())
    }
    val manual = parseManualPairs(manualRatesJson)
    manual["$from->$to"]?.let {
      return RateLookupResult(it, RateSource.MANUAL, null)
    }
    manual["$to->$from"]?.takeIf { it > 0.0 }?.let {
      return RateLookupResult(1.0 / it, RateSource.MANUAL, null)
    }

    val cached = parseRatesJson(cachedRatesJson)
    val fCached = cached[from]
    val tCached = cached[to]
    if (fCached != null && tCached != null && fCached > 0.0) {
      val src = if (justFetchedLive) RateSource.LIVE else RateSource.CACHED
      return RateLookupResult(tCached / fCached, src, cachedTimestampMs.takeIf { it > 0L })
    }

    if (useBaselineIfNoCache) {
      val fBase = CurrencyCatalog.staticOfflineReferencePerUsd[from]
      val tBase = CurrencyCatalog.staticOfflineReferencePerUsd[to]
      if (fBase != null && tBase != null && fBase > 0.0) {
        return RateLookupResult(tBase / fBase, RateSource.BASELINE_OFFLINE, null)
      }
    }

    return RateLookupResult(null, RateSource.CACHED, null, "No cached or manual rate available for $from -> $to")
  }
}
