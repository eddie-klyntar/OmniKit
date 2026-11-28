package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

object CalculatorEngine {
  data class EvalResult(
    val formatted: String,
    val fullPrecision: String,
    val numericValue: Double,
  )

  fun evaluate(rawExpression: String, useDegrees: Boolean = true): Result<EvalResult> = runCatching {
    val expr = rawExpression
      .replace("×", "*")
      .replace("÷", "/")
      .replace("−", "-")
      .replace("π", "pi")
      .trim()
    require(expr.isNotEmpty()) { "Expression is empty" }
    val tokens = tokenize(expr)
    val rpn = toRpn(tokens)
    val value = evalRpn(rpn, useDegrees)
    require(!value.isNaN() && !value.isInfinite()) { "Result is undefined or infinite" }
    val full = formatNumber(value, maxDecimals = 12)
    val display = formatNumber(value, maxDecimals = 8)
    EvalResult(formatted = display, fullPrecision = full, numericValue = value)
  }

  fun formatNumber(value: Double, maxDecimals: Int = 8): String {
    if (value == 0.0) return "0"
    if (value.isNaN() || value.isInfinite()) return "Error"
    val absVal = kotlin.math.abs(value)
    if (absVal >= 1e12 || (absVal > 0 && absVal < 1e-8)) {
      return BigDecimal.valueOf(value).round(MathContext(maxDecimals, RoundingMode.HALF_UP)).toString()
    }
    val bd = BigDecimal.valueOf(value)
      .setScale(maxDecimals, RoundingMode.HALF_UP)
      .stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
  }

  private sealed interface Token {
    data class Num(val v: Double) : Token
    data class Op(val sym: String) : Token
    data class Func(val name: String) : Token
    data object LParen : Token
    data object RParen : Token
  }

  private fun tokenize(input: String): List<Token> {
    val out = mutableListOf<Token>()
    var i = 0
    while (i < input.length) {
      val ch = input[i]
      when {
        ch.isWhitespace() -> i++
        ch.isDigit() || ch == '.' -> {
          val start = i
          while (i < input.length && (input[i].isDigit() || input[i] == '.')) i++
          if (i < input.length && (input[i] == 'E' || input[i] == 'e') && i + 1 < input.length &&
            (input[i + 1].isDigit() || input[i + 1] == '+' || input[i + 1] == '-')
          ) {
            i++
            if (i < input.length && (input[i] == '+' || input[i] == '-')) i++
            while (i < input.length && input[i].isDigit()) i++
          }
          val num = input.substring(start, i).toDoubleOrNull()
            ?: error("Invalid number near '${input.substring(start, i)}'")
          out += Token.Num(num)
        }
        ch.isLetter() -> {
          val start = i
          while (i < input.length && (input[i].isLetter() || input[i].isDigit())) i++
          val word = input.substring(start, i).lowercase()
          when (word) {
            "pi" -> out += Token.Num(PI)
            "e" -> out += Token.Num(kotlin.math.E)
            else -> out += Token.Func(word)
          }
        }
        ch == '(' -> {
          if (out.lastOrNull() is Token.Num || out.lastOrNull() is Token.RParen) {
            out += Token.Op("*")
          }
          out += Token.LParen
          i++
        }
        ch == ')' -> {
          out += Token.RParen
          i++
        }
        ch in charArrayOf('+', '-', '*', '/', '^', '%', '!') -> {
          val prev = out.lastOrNull()
          if (ch == '-' && (prev == null || prev is Token.LParen || prev is Token.Op)) {
            out += Token.Op("u-")
          } else if (ch == '+' && (prev == null || prev is Token.LParen || prev is Token.Op)) {
            // unary plus ignored
          } else {
            out += Token.Op(ch.toString())
          }
          i++
        }
        else -> error("Unexpected character '$ch'")
      }
    }
    return out
  }

  private fun precedence(op: String): Int = when (op) {
    "+", "-" -> 1
    "*", "/" -> 2
    "u-" -> 3
    "^" -> 4
    "%", "!" -> 5
    else -> 0
  }

  private fun isRightAssoc(op: String): Boolean = op == "^" || op == "u-"

  private fun toRpn(tokens: List<Token>): List<Token> {
    val output = mutableListOf<Token>()
    val stack = ArrayDeque<Token>()
    for (t in tokens) {
      when (t) {
        is Token.Num -> output += t
        is Token.Func -> stack.addLast(t)
        is Token.LParen -> stack.addLast(t)
        is Token.RParen -> {
          while (stack.isNotEmpty() && stack.last() !is Token.LParen) {
            output += stack.removeLast()
          }
          require(stack.isNotEmpty() && stack.last() is Token.LParen) { "Mismatched parentheses" }
          stack.removeLast()
          if (stack.lastOrNull() is Token.Func) {
            output += stack.removeLast()
          }
        }
        is Token.Op -> {
          while (stack.isNotEmpty()) {
            val top = stack.last()
            if (top is Token.Op &&
              ((!isRightAssoc(t.sym) && precedence(t.sym) <= precedence(top.sym)) ||
                (isRightAssoc(t.sym) && precedence(t.sym) < precedence(top.sym)))
            ) {
              output += stack.removeLast()
            } else if (top is Token.Func) {
              output += stack.removeLast()
            } else {
              break
            }
          }
          stack.addLast(t)
        }
      }
    }
    while (stack.isNotEmpty()) {
      val top = stack.removeLast()
      require(top !is Token.LParen) { "Mismatched parentheses" }
      output += top
    }
    return output
  }

  private fun evalRpn(rpn: List<Token>, useDegrees: Boolean): Double {
    val stack = ArrayDeque<Double>()
    for (t in rpn) {
      when (t) {
        is Token.Num -> stack.addLast(t.v)
        is Token.Op -> when (t.sym) {
          "u-" -> stack.addLast(-pop1(stack))
          "%" -> stack.addLast(pop1(stack) / 100.0)
          "!" -> stack.addLast(factorial(pop1(stack)))
          "+" -> {
            val b = pop1(stack); val a = pop1(stack); stack.addLast(a + b)
          }
          "-" -> {
            val b = pop1(stack); val a = pop1(stack); stack.addLast(a - b)
          }
          "*" -> {
            val b = pop1(stack); val a = pop1(stack); stack.addLast(a * b)
          }
          "/" -> {
            val b = pop1(stack); val a = pop1(stack)
            require(b != 0.0) { "Division by zero" }
            stack.addLast(a / b)
          }
          "^" -> {
            val b = pop1(stack); val a = pop1(stack); stack.addLast(a.pow(b))
          }
        }
        is Token.Func -> {
          val x = pop1(stack)
          val angle = if (useDegrees) Math.toRadians(x) else x
          val res = when (t.name) {
            "sqrt" -> { require(x >= 0) { "Square root of negative number" }; sqrt(x) }
            "cbrt" -> kotlin.math.cbrt(x)
            "abs" -> abs(x)
            "ln" -> { require(x > 0) { "Logarithm domain error" }; ln(x) }
            "log" -> { require(x > 0) { "Logarithm domain error" }; log10(x) }
            "log2" -> { require(x > 0) { "Logarithm domain error" }; log2(x) }
            "exp" -> exp(x)
            "sin" -> sin(angle)
            "cos" -> cos(angle)
            "tan" -> {
              require(abs(cos(angle)) > 1e-12) { "Tangent is undefined at odd multiples of 90° (π/2)" }
              tan(angle)
            }
            "asin" -> {
              require(x in -1.0..1.0) { "asin domain requires -1 ≤ x ≤ 1" }
              if (useDegrees) Math.toDegrees(asin(x)) else asin(x)
            }
            "acos" -> {
              require(x in -1.0..1.0) { "acos domain requires -1 ≤ x ≤ 1" }
              if (useDegrees) Math.toDegrees(acos(x)) else acos(x)
            }
            "atan" -> if (useDegrees) Math.toDegrees(atan(x)) else atan(x)
            "sinh" -> sinh(x)
            "cosh" -> cosh(x)
            "tanh" -> tanh(x)
            else -> error("Unknown function '${t.name}'")
          }
          stack.addLast(res)
        }
        else -> Unit
      }
    }
    require(stack.size == 1) { "Invalid expression" }
    return stack.last()
  }

  private fun pop1(stack: ArrayDeque<Double>): Double {
    require(stack.isNotEmpty()) { "Invalid expression syntax" }
    return stack.removeLast()
  }

  private fun factorial(x: Double): Double {
    require(x >= 0 && x == kotlin.math.floor(x) && x <= 170) { "Factorial requires integer 0..170" }
    var acc = 1.0
    for (i in 2..x.toInt()) acc *= i
    return acc
  }
}
