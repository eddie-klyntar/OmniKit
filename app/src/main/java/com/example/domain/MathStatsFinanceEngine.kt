package com.example.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.IsoFields
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

object MathStatsFinanceEngine {
  // ---- Percentage Calculator (7 modes) ----
  enum class PercentageMode(val title: String) {
    X_PERCENT_OF_Y("What is X% of Y?"),
    X_IS_WHAT_PERCENT_OF_Y("X is what % of Y?"),
    PERCENT_INCREASE("Percentage increase (X to Y)"),
    PERCENT_DECREASE("Percentage decrease (X to Y)"),
    PERCENT_DIFFERENCE("Percentage difference (X vs Y)"),
    ORIGINAL_BEFORE_INCREASE("Original value before X% increase"),
    ORIGINAL_BEFORE_DECREASE("Original value before X% decrease"),
  }

  data class PercentageResult(val result: Double, val formula: String)

  fun calculatePercentage(mode: PercentageMode, x: Double, y: Double): Result<PercentageResult> = runCatching {
    when (mode) {
      PercentageMode.X_PERCENT_OF_Y -> {
        val r = (x / 100.0) * y
        PercentageResult(r, "$x% × $y = ${CalculatorEngine.formatNumber(r)}")
      }
      PercentageMode.X_IS_WHAT_PERCENT_OF_Y -> {
        require(y != 0.0) { "Y cannot be zero" }
        val r = (x / y) * 100.0
        PercentageResult(r, "($x ÷ $y) × 100 = ${CalculatorEngine.formatNumber(r)}%")
      }
      PercentageMode.PERCENT_INCREASE -> {
        require(x != 0.0) { "Initial value X cannot be zero" }
        val r = ((y - x) / x) * 100.0
        PercentageResult(r, "(($y − $x) ÷ $x) × 100 = ${CalculatorEngine.formatNumber(r)}%")
      }
      PercentageMode.PERCENT_DECREASE -> {
        require(x != 0.0) { "Initial value X cannot be zero" }
        val r = ((x - y) / x) * 100.0
        PercentageResult(r, "(($x − $y) ÷ $x) × 100 = ${CalculatorEngine.formatNumber(r)}%")
      }
      PercentageMode.PERCENT_DIFFERENCE -> {
        val avg = (x + y) / 2.0
        require(avg != 0.0) { "Average of X and Y cannot be zero" }
        val r = (abs(x - y) / avg) * 100.0
        PercentageResult(r, "(|$x − $y| ÷ (($x + $y)/2)) × 100 = ${CalculatorEngine.formatNumber(r)}%")
      }
      PercentageMode.ORIGINAL_BEFORE_INCREASE -> {
        val factor = 1.0 + x / 100.0
        require(factor != 0.0) { "Factor cannot be zero" }
        val r = y / factor
        PercentageResult(r, "$y ÷ (1 + $x/100) = ${CalculatorEngine.formatNumber(r)}")
      }
      PercentageMode.ORIGINAL_BEFORE_DECREASE -> {
        val factor = 1.0 - x / 100.0
        require(factor != 0.0) { "100% decrease has undefined original value" }
        val r = y / factor
        PercentageResult(r, "$y ÷ (1 − $x/100) = ${CalculatorEngine.formatNumber(r)}")
      }
    }
  }

  // ---- Discount Calculator ----
  data class DiscountResult(
    val originalPrice: Double,
    val finalPrice: Double,
    val totalSaved: Double,
    val effectivePercent: Double,
  )

  fun calculateDiscount(
    originalPrice: Double,
    discountsPercent: List<Double>,
    couponFlat: Double = 0.0,
  ): DiscountResult {
    val safeOriginal = originalPrice.coerceAtLeast(0.0)
    val safeCoupon = couponFlat.coerceAtLeast(0.0)
    var price = safeOriginal
    for (d in discountsPercent) {
      price *= (1.0 - d.coerceIn(0.0, 100.0) / 100.0)
    }
    price = (price - safeCoupon).coerceAtLeast(0.0)
    val saved = (safeOriginal - price).coerceAtLeast(0.0)
    val eff = if (safeOriginal > 0) (saved / safeOriginal) * 100.0 else 0.0
    return DiscountResult(safeOriginal, price, saved, eff)
  }

  fun reverseOriginalFromDiscount(finalPrice: Double, discountPercent: Double): Double {
    val factor = 1.0 - discountPercent / 100.0
    return if (factor > 0) finalPrice.coerceAtLeast(0.0) / factor else 0.0
  }

  // ---- Tip Calculator ----
  data class TipResult(
    val tipAmount: Double,
    val totalBill: Double,
    val tipPerPerson: Double,
    val totalPerPerson: Double,
  )

  fun calculateTip(
    bill: Double,
    tipPercent: Double,
    customTipAmount: Double?,
    people: Int,
    roundTotalPerPerson: Boolean,
  ): TipResult {
    val safeBill = bill.coerceAtLeast(0.0)
    val p = people.coerceAtLeast(1)
    val tip = customTipAmount?.coerceAtLeast(0.0) ?: (safeBill * (tipPercent.coerceAtLeast(0.0) / 100.0))
    val total = safeBill + tip
    val rawPerPerson = total / p
    val finalPerPerson = if (roundTotalPerPerson) ceil(rawPerPerson) else rawPerPerson
    val finalTotal = if (roundTotalPerPerson) finalPerPerson * p else total
    return TipResult(
      tipAmount = tip,
      totalBill = finalTotal,
      tipPerPerson = tip / p,
      totalPerPerson = finalPerPerson,
    )
  }

  // ---- Age & Date Difference ----
  data class AgeResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val totalMonths: Long,
    val daysUntilNextBirthday: Long,
    val birthDayOfWeek: String,
  )

  fun calculateAge(birthDate: LocalDate, targetDate: LocalDate = LocalDate.now()): Result<AgeResult> = runCatching {
    require(!targetDate.isBefore(birthDate)) { "Target date cannot be before birth date" }
    val period = Period.between(birthDate, targetDate)
    val totalDays = ChronoUnit.DAYS.between(birthDate, targetDate)
    val totalWeeks = totalDays / 7
    val totalMonths = ChronoUnit.MONTHS.between(birthDate, targetDate)
    var nextBday = birthDate.withYear(targetDate.year)
    if (!nextBday.isAfter(targetDate)) nextBday = nextBday.plusYears(1)
    val countdown = ChronoUnit.DAYS.between(targetDate, nextBday)
    AgeResult(
      years = period.years,
      months = period.months,
      days = period.days,
      totalDays = totalDays,
      totalWeeks = totalWeeks,
      totalMonths = totalMonths,
      daysUntilNextBirthday = countdown,
      birthDayOfWeek = birthDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
    )
  }

  data class DateDiffResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val weeks: Long,
    val remainingDaysAfterWeeks: Long,
    val hours: Long,
    val minutes: Long,
  )

  fun calculateDateDifference(
    start: LocalDateTime,
    end: LocalDateTime,
    inclusive: Boolean,
  ): DateDiffResult {
    val (s, e) = if (end.isBefore(start)) end to start else start to end
    val adjEnd = if (inclusive) e.plusDays(1) else e
    val period = Period.between(s.toLocalDate(), adjEnd.toLocalDate())
    val totalDays = ChronoUnit.DAYS.between(s.toLocalDate(), adjEnd.toLocalDate())
    val totalMinutes = ChronoUnit.MINUTES.between(s, adjEnd)
    return DateDiffResult(
      years = period.years,
      months = period.months,
      days = period.days,
      totalDays = totalDays,
      weeks = totalDays / 7,
      remainingDaysAfterWeeks = totalDays % 7,
      hours = totalMinutes / 60,
      minutes = totalMinutes % 60,
    )
  }

  fun countBusinessDays(
    start: LocalDate,
    end: LocalDate,
    weekendDays: Set<DayOfWeek> = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY),
    holidays: Set<LocalDate> = emptySet(),
    inclusive: Boolean = true,
  ): Long {
    val (s, e) = if (end.isBefore(start)) end to start else start to end
    var cur = s
    val limit = if (inclusive) e else e.minusDays(1)
    var count = 0L
    while (!cur.isAfter(limit)) {
      if (cur.dayOfWeek !in weekendDays && cur !in holidays) count++
      cur = cur.plusDays(1)
    }
    return count
  }

  data class DateCalendarInfo(
    val dayOfWeek: String,
    val dayOfYear: Int,
    val isoWeekNumber: Int,
    val isLeapYear: Boolean,
    val daysInMonth: Int,
  )

  fun inspectDate(date: LocalDate): DateCalendarInfo = DateCalendarInfo(
    dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()),
    dayOfYear = date.dayOfYear,
    isoWeekNumber = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),
    isLeapYear = date.isLeapYear,
    daysInMonth = date.lengthOfMonth(),
  )

  // ---- Loan & EMI ----
  data class AmortizationRow(
    val period: Int,
    val payment: Double,
    val principalPaid: Double,
    val interestPaid: Double,
    val remainingBalance: Double,
  )

  data class LoanEmiResult(
    val emi: Double,
    val totalInterest: Double,
    val totalPayment: Double,
    val schedule: List<AmortizationRow>,
  )

  fun calculateReducingBalanceLoan(
    principal: Double,
    annualRatePercent: Double,
    totalMonths: Int,
    paymentsPerYear: Int = 12,
    extraMonthlyPrepayment: Double = 0.0,
  ): LoanEmiResult {
    val safePrincipal = principal.coerceAtLeast(0.0)
    val safeRate = annualRatePercent.coerceAtLeast(0.0)
    val safeExtra = extraMonthlyPrepayment.coerceAtLeast(0.0)
    val ppy = paymentsPerYear.coerceAtLeast(1)
    if (safePrincipal == 0.0) return LoanEmiResult(0.0, 0.0, 0.0, emptyList())
    val n = ((totalMonths / 12.0) * ppy).toInt().coerceAtLeast(1)
    val r = (safeRate / 100.0) / ppy
    val basePayment = if (r == 0.0) {
      safePrincipal / n
    } else {
      val factor = (1.0 + r).pow(n)
      safePrincipal * r * factor / (factor - 1.0)
    }
    var balance = safePrincipal
    var totalInterest = 0.0
    var totalPaid = 0.0
    val rows = mutableListOf<AmortizationRow>()
    var period = 1
    while (balance > 0.01 && period <= n * 2) {
      val interest = balance * r
      val planned = basePayment + safeExtra
      val actualPayment = minOf(planned, balance + interest)
      val principalPart = (actualPayment - interest).coerceAtLeast(0.0)
      balance = (balance - principalPart).coerceAtLeast(0.0)
      totalInterest += interest
      totalPaid += actualPayment
      rows += AmortizationRow(period, actualPayment, principalPart, interest, balance)
      period++
    }
    return LoanEmiResult(basePayment, totalInterest, totalPaid, rows)
  }

  fun calculateFlatRateLoan(principal: Double, annualRatePercent: Double, years: Double, paymentsPerYear: Int = 12): LoanEmiResult {
    val safePrincipal = principal.coerceAtLeast(0.0)
    val safeRate = annualRatePercent.coerceAtLeast(0.0)
    val safeYears = years.coerceAtLeast(0.0)
    val totalInterest = safePrincipal * (safeRate / 100.0) * safeYears
    val totalPayment = safePrincipal + totalInterest
    val periods = (safeYears * paymentsPerYear.coerceAtLeast(1)).toInt().coerceAtLeast(1)
    val pmt = totalPayment / periods
    return LoanEmiResult(pmt, totalInterest, totalPayment, emptyList())
  }

  // ---- Savings Goal ----
  data class SavingsGoalResult(
    val remainingAmount: Double,
    val progressPercent: Double,
    val monthsToGoal: Int,
    val totalInterestEarned: Double,
    val requiredMonthlyForTargetMonths: Double,
  )

  fun calculateSavingsGoal(
    targetAmount: Double,
    currentSavings: Double,
    monthlyContribution: Double,
    annualInterestPercent: Double,
    targetMonths: Int = 12,
  ): SavingsGoalResult {
    val safeTarget = targetAmount.coerceAtLeast(0.0)
    val safeCurrent = currentSavings.coerceAtLeast(0.0)
    val safeContrib = monthlyContribution.coerceAtLeast(0.0)
    val safeRate = annualInterestPercent.coerceAtLeast(0.0)
    val remaining = (safeTarget - safeCurrent).coerceAtLeast(0.0)
    val progress = if (safeTarget > 0) ((safeCurrent / safeTarget) * 100.0).coerceIn(0.0, 100.0) else 100.0
    val r = (safeRate / 100.0) / 12.0
    var balance = safeCurrent
    var interestSum = 0.0
    var months = 0
    if (balance < safeTarget && (safeContrib > 0 || (balance > 0 && r > 0))) {
      while (balance < safeTarget && months < 1200) {
        val interest = balance * r
        interestSum += interest
        balance += interest + safeContrib
        months++
      }
    }
    val m = targetMonths.coerceAtLeast(1)
    val reqMonthly = if (r == 0.0) {
      remaining / m
    } else {
      val fvCurrent = currentSavings * (1.0 + r).pow(m)
      val neededFromContrib = (targetAmount - fvCurrent).coerceAtLeast(0.0)
      val factor = ((1.0 + r).pow(m) - 1.0) / r
      if (factor > 0) neededFromContrib / factor else 0.0
    }
    return SavingsGoalResult(remaining, progress, months, interestSum, reqMonthly)
  }

  // ---- Interest (Simple & Compound) ----
  data class InterestPoint(val year: Int, val principalTotal: Double, val balance: Double)
  data class InterestResult(
    val finalAmount: Double,
    val totalContributions: Double,
    val totalInterest: Double,
    val points: List<InterestPoint>,
  )

  fun calculateInterest(
    principal: Double,
    annualRatePercent: Double,
    years: Int,
    isCompound: Boolean,
    compoundsPerYear: Int = 12,
    monthlyContribution: Double = 0.0,
  ): InterestResult {
    val yrs = years.coerceIn(1, 100)
    val safePrincipal = principal.coerceAtLeast(0.0)
    val safeMonthly = monthlyContribution.coerceAtLeast(0.0)
    val rate = annualRatePercent.coerceAtLeast(0.0) / 100.0
    val points = mutableListOf<InterestPoint>()
    var balance = safePrincipal
    var contrib = safePrincipal
    if (!isCompound) {
      for (y in 1..yrs) {
        contrib += safeMonthly * 12.0
        val monthsElapsed = y * 12
        val principalInterest = safePrincipal * rate * y
        val depositsInterest = safeMonthly * rate * (monthsElapsed * (monthsElapsed + 1) / 2.0) / 12.0
        balance = contrib + principalInterest + depositsInterest
        points += InterestPoint(y, contrib, balance)
      }
      val totalContrib = safePrincipal + safeMonthly * 12.0 * yrs
      val lastBal = points.lastOrNull()?.balance ?: totalContrib
      return InterestResult(lastBal, totalContrib, lastBal - totalContrib, points)
    } else {
      val n = compoundsPerYear.coerceAtLeast(1)
      for (y in 1..yrs) {
        for (m in 1..12) {
          balance += safeMonthly
          contrib += safeMonthly
          val periodRate = rate / n
          val periodsPerMonth = n / 12.0
          balance *= (1.0 + periodRate).pow(periodsPerMonth)
        }
        points += InterestPoint(y, contrib, balance)
      }
      return InterestResult(balance, contrib, balance - contrib, points)
    }
  }

  // ---- VAT / GST / Tax ----
  data class TaxResult(
    val netAmount: Double,
    val taxAmount: Double,
    val grossAmount: Double,
    val componentBreakdown: List<Pair<String, Double>>,
  )

  fun calculateTax(
    amount: Double,
    isTaxInclusive: Boolean,
    components: List<Pair<String, Double>>,
  ): TaxResult {
    val safeAmount = amount.coerceAtLeast(0.0)
    val safeComponents = components.map { (name, pct) -> name to pct.coerceAtLeast(0.0) }
    val totalRate = safeComponents.sumOf { it.second } / 100.0
    val net = if (isTaxInclusive) {
      if (1.0 + totalRate > 0) safeAmount / (1.0 + totalRate) else safeAmount
    } else {
      safeAmount
    }
    val breakdown = safeComponents.map { (name, pct) -> name to (net * pct / 100.0) }
    val taxSum = breakdown.sumOf { it.second }
    return TaxResult(net, taxSum, net + taxSum, breakdown)
  }

  // ---- Fractions, Ratios, Stats ----
  fun gcd(a: Long, b: Long): Long {
    var x = abs(a)
    var y = abs(b)
    while (y != 0L) {
      val t = y
      y = x % y
      x = t
    }
    return if (x == 0L) 1L else x
  }

  data class Fraction(val num: Long, val den: Long) {
    fun simplified(): Fraction {
      require(den != 0L) { "Denominator cannot be zero" }
      val sign = if (den < 0) -1L else 1L
      val g = gcd(num, den)
      return Fraction((num * sign) / g, abs(den) / g)
    }
    fun toDouble(): Double = num.toDouble() / den.toDouble()
    override fun toString(): String = if (den == 1L) "$num" else "$num/$den"
  }

  data class StatsResult(
    val count: Int,
    val sum: Double,
    val mean: Double,
    val median: Double,
    val modes: List<Double>,
    val min: Double,
    val max: Double,
    val range: Double,
    val popVariance: Double,
    val popStdDev: Double,
    val sampleVariance: Double,
    val sampleStdDev: Double,
  )

  fun calculateStatistics(values: List<Double>): Result<StatsResult> = runCatching {
    require(values.isNotEmpty()) { "Enter at least one number" }
    val sorted = values.sorted()
    val n = sorted.size
    val sum = sorted.sum()
    val mean = sum / n
    val median = if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
    val freq = sorted.groupingBy { it }.eachCount()
    val maxFreq = freq.values.maxOrNull() ?: 1
    val modes = if (maxFreq > 1) freq.filterValues { it == maxFreq }.keys.toList() else emptyList()
    val sqDiffs = sorted.sumOf { (it - mean).pow(2) }
    val popVar = sqDiffs / n
    val sampleVar = if (n > 1) sqDiffs / (n - 1) else 0.0
    StatsResult(
      count = n,
      sum = sum,
      mean = mean,
      median = median,
      modes = modes,
      min = sorted.first(),
      max = sorted.last(),
      range = sorted.last() - sorted.first(),
      popVariance = popVar,
      popStdDev = sqrt(popVar),
      sampleVariance = sampleVar,
      sampleStdDev = sqrt(sampleVar),
    )
  }

  data class TariffSlab(val upToUnits: Double, val ratePerUnit: Double)

  fun estimateElectricityBill(unitsKwh: Double, fixedCharge: Double, slabs: List<TariffSlab>): Double {
    var remaining = unitsKwh.coerceAtLeast(0.0)
    var prevLimit = 0.0
    var energyCharge = 0.0
    for (slab in slabs) {
      if (remaining <= 0) break
      val bandSize = (slab.upToUnits - prevLimit).coerceAtLeast(0.0)
      val unitsInBand = minOf(remaining, bandSize)
      energyCharge += unitsInBand * slab.ratePerUnit
      remaining -= unitsInBand
      prevLimit = slab.upToUnits
    }
    if (remaining > 0 && slabs.isNotEmpty()) {
      energyCharge += remaining * slabs.last().ratePerUnit
    }
    return energyCharge + fixedCharge
  }
}
