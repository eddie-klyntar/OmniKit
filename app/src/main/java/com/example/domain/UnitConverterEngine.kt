package com.example.domain

import kotlin.math.PI

enum class UnitCategory(val title: String) {
  LENGTH("Length"),
  AREA("Area"),
  VOLUME("Volume"),
  WEIGHT("Weight & Mass"),
  TEMPERATURE("Temperature"),
  SPEED("Speed"),
  TIME("Time"),
  PRESSURE("Pressure"),
  ENERGY("Energy"),
  POWER("Power"),
  DATA_STORAGE("Data Storage"),
  TRANSFER_RATE("Digital Transfer Rate"),
  FREQUENCY("Frequency"),
  FORCE("Force"),
  DENSITY("Density"),
  FUEL_ECONOMY("Fuel Economy"),
  ANGLE("Angles"),
}

data class UnitDef(
  val id: String,
  val name: String,
  val symbol: String,
  val toBase: (Double) -> Double,
  val fromBase: (Double) -> Double,
)

private fun linear(id: String, name: String, symbol: String, factorToBase: Double) =
  UnitDef(id, name, symbol, { it * factorToBase }, { it / factorToBase })

object UnitConverterEngine {
  val unitsByCategory: Map<UnitCategory, List<UnitDef>> = mapOf(
    UnitCategory.LENGTH to listOf(
      linear("m", "Metre", "m", 1.0),
      linear("km", "Kilometre", "km", 1000.0),
      linear("cm", "Centimetre", "cm", 0.01),
      linear("mm", "Millimetre", "mm", 0.001),
      linear("um", "Micrometre", "µm", 1e-6),
      linear("nm", "Nanometre", "nm", 1e-9),
      linear("mi", "Mile", "mi", 1609.344),
      linear("yd", "Yard", "yd", 0.9144),
      linear("ft", "Foot", "ft", 0.3048),
      linear("in", "Inch", "in", 0.0254),
      linear("nmi", "Nautical Mile", "nmi", 1852.0),
    ),
    UnitCategory.AREA to listOf(
      linear("sqm", "Square Metre", "m²", 1.0),
      linear("sqkm", "Square Kilometre", "km²", 1e6),
      linear("sqcm", "Square Centimetre", "cm²", 1e-4),
      linear("ha", "Hectare", "ha", 10_000.0),
      linear("acre", "Acre", "ac", 4046.8564224),
      linear("sqft", "Square Foot", "ft²", 0.09290304),
      linear("sqin", "Square Inch", "in²", 0.00064516),
      linear("sqmi", "Square Mile", "mi²", 2_589_988.110336),
    ),
    UnitCategory.VOLUME to listOf(
      linear("l", "Litre", "L", 1.0),
      linear("ml", "Millilitre", "mL", 0.001),
      linear("m3", "Cubic Metre", "m³", 1000.0),
      linear("cm3", "Cubic Centimetre", "cm³", 0.001),
      linear("gal_us", "US Gallon", "gal", 3.785411784),
      linear("gal_uk", "UK Gallon", "imp gal", 4.54609),
      linear("qt", "US Quart", "qt", 0.946352946),
      linear("pt", "US Pint", "pt", 0.473176473),
      linear("cup", "US Cup", "cup", 0.2365882365),
      linear("floz", "US Fluid Ounce", "fl oz", 0.0295735295625),
    ),
    UnitCategory.WEIGHT to listOf(
      linear("kg", "Kilogram", "kg", 1.0),
      linear("g", "Gram", "g", 0.001),
      linear("mg", "Milligram", "mg", 1e-6),
      linear("t", "Metric Tonne", "t", 1000.0),
      linear("lb", "Pound", "lb", 0.45359237),
      linear("oz", "Ounce", "oz", 0.028349523125),
      linear("st", "Stone", "st", 6.35029318),
    ),
    UnitCategory.TEMPERATURE to listOf(
      UnitDef("c", "Celsius", "°C", { it }, { it }),
      UnitDef("f", "Fahrenheit", "°F", { (it - 32.0) * 5.0 / 9.0 }, { it * 9.0 / 5.0 + 32.0 }),
      UnitDef("k", "Kelvin", "K", { it - 273.15 }, { it + 273.15 }),
      UnitDef("r", "Rankine", "°R", { (it - 491.67) * 5.0 / 9.0 }, { (it + 273.15) * 9.0 / 5.0 }),
    ),
    UnitCategory.SPEED to listOf(
      linear("mps", "Metres/sec", "m/s", 1.0),
      linear("kmh", "Kilometres/hour", "km/h", 1.0 / 3.6),
      linear("mph", "Miles/hour", "mph", 0.44704),
      linear("kn", "Knot", "kn", 0.5144444444),
      linear("fps", "Feet/sec", "ft/s", 0.3048),
      linear("mach", "Mach (Std)", "M", 340.29),
    ),
    UnitCategory.TIME to listOf(
      linear("s", "Second", "s", 1.0),
      linear("ms", "Millisecond", "ms", 0.001),
      linear("min", "Minute", "min", 60.0),
      linear("hr", "Hour", "h", 3600.0),
      linear("day", "Day", "d", 86400.0),
      linear("wk", "Week", "wk", 604800.0),
      linear("yr", "Year (365.25d)", "yr", 31557600.0),
    ),
    UnitCategory.PRESSURE to listOf(
      linear("pa", "Pascal", "Pa", 1.0),
      linear("kpa", "Kilopascal", "kPa", 1000.0),
      linear("mpa", "Megapascal", "MPa", 1e6),
      linear("bar", "Bar", "bar", 100_000.0),
      linear("atm", "Atmosphere", "atm", 101_325.0),
      linear("psi", "PSI", "psi", 6894.757293),
      linear("mmhg", "mmHg (Torr)", "mmHg", 133.322387),
    ),
    UnitCategory.ENERGY to listOf(
      linear("j", "Joule", "J", 1.0),
      linear("kj", "Kilojoule", "kJ", 1000.0),
      linear("cal", "Calorie", "cal", 4.184),
      linear("kcal", "Kilocalorie", "kcal", 4184.0),
      linear("wh", "Watt-hour", "Wh", 3600.0),
      linear("kwh", "Kilowatt-hour", "kWh", 3_600_000.0),
      linear("btu", "BTU", "BTU", 1055.05585),
    ),
    UnitCategory.POWER to listOf(
      linear("w", "Watt", "W", 1.0),
      linear("kw", "Kilowatt", "kW", 1000.0),
      linear("mw", "Megawatt", "MW", 1_000_000.0),
      linear("hp", "Horsepower (Mech)", "hp", 745.699872),
      linear("btuh", "BTU/hour", "BTU/h", 0.29307107),
    ),
    UnitCategory.DATA_STORAGE to listOf(
      linear("b", "Byte", "B", 1.0),
      linear("bit", "Bit", "bit", 0.125),
      linear("kb", "Kilobyte (1000)", "KB", 1000.0),
      linear("kib", "Kibibyte (1024)", "KiB", 1024.0),
      linear("mb", "Megabyte", "MB", 1e6),
      linear("mib", "Mebibyte", "MiB", 1048576.0),
      linear("gb", "Gigabyte", "GB", 1e9),
      linear("gib", "Gibibyte", "GiB", 1073741824.0),
      linear("tb", "Terabyte", "TB", 1e12),
      linear("tib", "Tebibyte", "TiB", 1099511627776.0),
    ),
    UnitCategory.TRANSFER_RATE to listOf(
      linear("bps", "Bits/sec", "bps", 1.0),
      linear("kbps", "Kilobits/sec", "Kbps", 1e3),
      linear("mbps", "Megabits/sec", "Mbps", 1e6),
      linear("gbps", "Gigabits/sec", "Gbps", 1e9),
      linear("mbs", "Megabytes/sec", "MB/s", 8e6),
      linear("gbs", "Gigabytes/sec", "GB/s", 8e9),
    ),
    UnitCategory.FREQUENCY to listOf(
      linear("hz", "Hertz", "Hz", 1.0),
      linear("khz", "Kilohertz", "kHz", 1e3),
      linear("mhz", "Megahertz", "MHz", 1e6),
      linear("ghz", "Gigahertz", "GHz", 1e9),
      linear("rpm", "RPM", "RPM", 1.0 / 60.0),
    ),
    UnitCategory.FORCE to listOf(
      linear("n", "Newton", "N", 1.0),
      linear("kn", "Kilonewton", "kN", 1000.0),
      linear("lbf", "Pound-force", "lbf", 4.448221615),
      linear("kgf", "Kilogram-force", "kgf", 9.80665),
      linear("dyn", "Dyne", "dyn", 1e-5),
    ),
    UnitCategory.DENSITY to listOf(
      linear("kgm3", "kg/m³", "kg/m³", 1.0),
      linear("gcm3", "g/cm³", "g/cm³", 1000.0),
      linear("kgl", "kg/L", "kg/L", 1000.0),
      linear("lbft3", "lb/ft³", "lb/ft³", 16.0184634),
    ),
    UnitCategory.FUEL_ECONOMY to listOf(
      UnitDef("kml", "km/L", "km/L", { it }, { it }),
      UnitDef("mpg_us", "MPG (US)", "mpg", { it * 0.425143707 }, { it / 0.425143707 }),
      UnitDef("mpg_uk", "MPG (UK)", "imp mpg", { it * 0.35400619 }, { it / 0.35400619 }),
      UnitDef("l100", "L/100km", "L/100km", { if (it == 0.0) 0.0 else 100.0 / it }, { if (it == 0.0) 0.0 else 100.0 / it }),
    ),
    UnitCategory.ANGLE to listOf(
      linear("deg", "Degree", "°", 1.0),
      linear("rad", "Radian", "rad", 180.0 / PI),
      linear("grad", "Gradian", "gon", 0.9),
      linear("turn", "Turn / Revolution", "rev", 360.0),
    ),
  )

  fun convert(value: Double, from: UnitDef, to: UnitDef): Double {
    val base = from.toBase(value)
    return to.fromBase(base)
  }
}

enum class ProductDimension(val label: String) {
  WEIGHT("Weight"),
  VOLUME("Volume"),
  COUNT("Individual Units"),
  LENGTH("Length"),
  AREA("Area"),
}

enum class ProductUnit(val symbol: String, val dimension: ProductDimension, val factorToBase: Double) {
  GRAM("g", ProductDimension.WEIGHT, 1.0), // base: 1 g
  KILOGRAM("kg", ProductDimension.WEIGHT, 1000.0),
  MILLILITRE("mL", ProductDimension.VOLUME, 1.0), // base: 1 mL
  LITRE("L", ProductDimension.VOLUME, 1000.0),
  ITEM("item", ProductDimension.COUNT, 1.0),
  METRE("m", ProductDimension.LENGTH, 1.0),
  SQ_METRE("m²", ProductDimension.AREA, 1.0),
}

data class UnitPriceComparisonResult(
  val compatible: Boolean,
  val errorMessage: String? = null,
  val normUnitLabel: String = "",
  val pricePerNormA: Double = 0.0,
  val pricePerNormB: Double = 0.0,
  val pricePerKgOrLOrItemA: Double = 0.0,
  val pricePerKgOrLOrItemB: Double = 0.0,
  val cheapestLabel: String = "",
  val percentCheaper: Double = 0.0,
  val absoluteDiffInTargetCurrency: Double = 0.0,
)

object UnitPriceComparatorEngine {
  fun compare(
    qtyA: Double,
    unitA: ProductUnit,
    priceA: Double,
    rateAtoTarget: Double,
    qtyB: Double,
    unitB: ProductUnit,
    priceB: Double,
    rateBtoTarget: Double,
  ): UnitPriceComparisonResult {
    if (unitA.dimension != unitB.dimension) {
      return UnitPriceComparisonResult(
        compatible = false,
        errorMessage = "Incompatible units: cannot compare ${unitA.dimension.label} (${unitA.symbol}) with ${unitB.dimension.label} (${unitB.symbol}).",
      )
    }
    if (qtyA <= 0 || qtyB <= 0) {
      return UnitPriceComparisonResult(compatible = false, errorMessage = "Quantities must be greater than zero.")
    }
    val baseQtyA = qtyA * unitA.factorToBase
    val baseQtyB = qtyB * unitB.factorToBase
    val convertedPriceA = priceA * rateAtoTarget
    val convertedPriceB = priceB * rateBtoTarget

    val (normFactor, normLabel, macroFactor) = when (unitA.dimension) {
      ProductDimension.WEIGHT -> Triple(100.0, "100 g", 1000.0)
      ProductDimension.VOLUME -> Triple(100.0, "100 mL", 1000.0)
      ProductDimension.COUNT -> Triple(1.0, "item", 1.0)
      ProductDimension.LENGTH -> Triple(1.0, "metre", 1.0)
      ProductDimension.AREA -> Triple(1.0, "m²", 1.0)
    }

    val perNormA = (convertedPriceA / baseQtyA) * normFactor
    val perNormB = (convertedPriceB / baseQtyB) * normFactor
    val perMacroA = (convertedPriceA / baseQtyA) * macroFactor
    val perMacroB = (convertedPriceB / baseQtyB) * macroFactor

    val cheaper = when {
      kotlin.math.abs(perNormA - perNormB) < 1e-9 -> "Equal value"
      perNormA < perNormB -> "Product A"
      else -> "Product B"
    }
    val maxP = maxOf(perNormA, perNormB)
    val minP = minOf(perNormA, perNormB)
    val pct = if (maxP > 0) ((maxP - minP) / maxP) * 100.0 else 0.0

    return UnitPriceComparisonResult(
      compatible = true,
      normUnitLabel = normLabel,
      pricePerNormA = perNormA,
      pricePerNormB = perNormB,
      pricePerKgOrLOrItemA = perMacroA,
      pricePerKgOrLOrItemB = perMacroB,
      cheapestLabel = cheaper,
      percentCheaper = pct,
      absoluteDiffInTargetCurrency = maxP - minP,
    )
  }

  data class ProductOffer(
    val id: Long,
    val name: String,
    val qty: Double,
    val unit: ProductUnit,
    val price: Double,
    val rateToTarget: Double,
  )

  data class EvaluatedProductOffer(
    val offer: ProductOffer,
    val pricePerNorm: Double,
    val pricePerMacro: Double,
    val convertedTotalPrice: Double,
    val percentMoreThanCheapest: Double,
    val rank: Int,
  )

  data class MultiUnitPriceResult(
    val compatible: Boolean,
    val errorMessage: String? = null,
    val normUnitLabel: String = "",
    val macroUnitLabel: String = "",
    val items: List<EvaluatedProductOffer> = emptyList(),
    val cheapestName: String = "",
    val costliestName: String = "",
    val maxSpreadPercent: Double = 0.0,
  )

  fun compareMultiple(offers: List<ProductOffer>): MultiUnitPriceResult {
    if (offers.size < 2) {
      return MultiUnitPriceResult(compatible = false, errorMessage = "Add at least 2 products to compare.")
    }
    val dim = offers.first().unit.dimension
    if (offers.any { it.unit.dimension != dim }) {
      val dims = offers.map { it.unit.dimension.label }.distinct().joinToString(" vs ")
      return MultiUnitPriceResult(compatible = false, errorMessage = "Incompatible unit dimensions: $dims.")
    }
    if (offers.any { it.qty <= 0 || it.price < 0 || it.rateToTarget <= 0 }) {
      return MultiUnitPriceResult(compatible = false, errorMessage = "All quantities must be > 0 and prices >= 0.")
    }

    val (normFactor, normLabel) = when (dim) {
      ProductDimension.WEIGHT -> 100.0 to "100 g"
      ProductDimension.VOLUME -> 100.0 to "100 mL"
      ProductDimension.COUNT -> 1.0 to "item"
      ProductDimension.LENGTH -> 1.0 to "metre"
      ProductDimension.AREA -> 1.0 to "m²"
    }
    val (macroFactor, macroLabel) = when (dim) {
      ProductDimension.WEIGHT -> 1000.0 to "1 kg"
      ProductDimension.VOLUME -> 1000.0 to "1 L"
      ProductDimension.COUNT -> 1.0 to "item"
      ProductDimension.LENGTH -> 1.0 to "metre"
      ProductDimension.AREA -> 1.0 to "m²"
    }

    val raw = offers.map { o ->
      val baseQty = o.qty * o.unit.factorToBase
      val convertedPrice = o.price * o.rateToTarget
      val perNorm = (convertedPrice / baseQty) * normFactor
      val perMacro = (convertedPrice / baseQty) * macroFactor
      Triple(o, perNorm, perMacro) to convertedPrice
    }
    val minPerNorm = raw.minOf { it.first.second }
    val maxPerNorm = raw.maxOf { it.first.second }
    val sortedByPrice = raw.sortedBy { it.first.second }
    val rankMap = sortedByPrice.mapIndexed { idx, entry -> entry.first.first.id to (idx + 1) }.toMap()

    val evaluated = raw.map { (triple, convPrice) ->
      val (offer, perNorm, perMacro) = triple
      val pctMore = if (minPerNorm > 0) ((perNorm - minPerNorm) / minPerNorm) * 100.0 else 0.0
      EvaluatedProductOffer(
        offer = offer,
        pricePerNorm = perNorm,
        pricePerMacro = perMacro,
        convertedTotalPrice = convPrice,
        percentMoreThanCheapest = pctMore,
        rank = rankMap[offer.id] ?: 1,
      )
    }

    val cheapest = sortedByPrice.first().first.first.name
    val costliest = sortedByPrice.last().first.first.name
    val spread = if (maxPerNorm > 0) ((maxPerNorm - minPerNorm) / maxPerNorm) * 100.0 else 0.0

    return MultiUnitPriceResult(
      compatible = true,
      normUnitLabel = normLabel,
      macroUnitLabel = macroLabel,
      items = evaluated,
      cheapestName = if (kotlin.math.abs(maxPerNorm - minPerNorm) < 1e-9) "Equal value across products" else cheapest,
      costliestName = costliest,
      maxSpreadPercent = spread,
    )
  }
}
