package com.northfield.coatcraft.domain.color

import com.northfield.coatcraft.domain.model.DeltaETier
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class LabColor(
    val l: Double,
    val a: Double,
    val b: Double,
)

object ColorSpaceMath {
    private val hexRegex = Regex("^#?[0-9A-Fa-f]{6}$")

    fun normalizeHex(raw: String): String? {
        val trimmed = raw.trim()
        if (!hexRegex.matches(trimmed)) return null
        val clean = trimmed.removePrefix("#").uppercase()
        return "#$clean"
    }

    fun hexToRgb(hex: String): Triple<Int, Int, Int> {
        val normalized = normalizeHex(hex) ?: "#808080"
        val clean = normalized.removePrefix("#")
        val r = clean.substring(0, 2).toInt(16)
        val g = clean.substring(2, 4).toInt(16)
        val b = clean.substring(4, 6).toInt(16)
        return Triple(r, g, b)
    }

    fun hexToColorInt(hex: String): Int {
        val (r, g, b) = hexToRgb(hex)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun rgbToLab(r: Int, g: Int, b: Int): LabColor {
        val sr = linearizeChannel(r / 255.0)
        val sg = linearizeChannel(g / 255.0)
        val sb = linearizeChannel(b / 255.0)

        // sRGB D65 to CIE XYZ
        val x = (sr * 0.4124564 + sg * 0.3575761 + sb * 0.1804375) / 0.95047
        val y = (sr * 0.2126729 + sg * 0.7151522 + sb * 0.0721750) / 1.00000
        val z = (sr * 0.0193339 + sg * 0.1191920 + sb * 0.9503041) / 1.08883

        val fx = xyzPivot(x)
        val fy = xyzPivot(y)
        val fz = xyzPivot(z)

        val l = 116.0 * fy - 16.0
        val a = 500.0 * (fx - fy)
        val bLab = 200.0 * (fy - fz)
        return LabColor(l = l, a = a, b = bLab)
    }

    fun hexToLab(hex: String): LabColor {
        val (r, g, b) = hexToRgb(hex)
        return rgbToLab(r, g, b)
    }

    fun deltaEBetweenHex(hex1: String, hex2: String): Double =
        deltaE2000(hexToLab(hex1), hexToLab(hex2))

    /**
     * Exact CIEDE2000 perceptual color difference (kL = kC = kH = 1.0).
     */
    @Suppress("CyclomaticComplexMethod")
    fun deltaE2000(lab1: LabColor, lab2: LabColor): Double {
        val c1 = sqrt(lab1.a * lab1.a + lab1.b * lab1.b)
        val c2 = sqrt(lab2.a * lab2.a + lab2.b * lab2.b)
        val cBar = (c1 + c2) / 2.0
        val cBar7 = cBar.pow(7.0)
        val g = 0.5 * (1.0 - sqrt(cBar7 / (cBar7 + 25.0.pow(7.0))))

        val a1Prime = (1.0 + g) * lab1.a
        val a2Prime = (1.0 + g) * lab2.a
        val c1Prime = sqrt(a1Prime * a1Prime + lab1.b * lab1.b)
        val c2Prime = sqrt(a2Prime * a2Prime + lab2.b * lab2.b)

        val h1Prime = hueAngleDeg(lab1.b, a1Prime)
        val h2Prime = hueAngleDeg(lab2.b, a2Prime)

        val deltaLPrime = lab2.l - lab1.l
        val deltaCPrime = c2Prime - c1Prime
        val deltahPrime = computeDeltaHPrime(c1Prime, c2Prime, h1Prime, h2Prime)
        val deltaHPrime = 2.0 * sqrt(c1Prime * c2Prime) * sin(degToRad(deltahPrime / 2.0))

        val lBarPrime = (lab1.l + lab2.l) / 2.0
        val cBarPrime = (c1Prime + c2Prime) / 2.0
        val hBarPrime = computeHBarPrime(c1Prime, c2Prime, h1Prime, h2Prime)

        val t = 1.0 -
            0.17 * cos(degToRad(hBarPrime - 30.0)) +
            0.24 * cos(degToRad(2.0 * hBarPrime)) +
            0.32 * cos(degToRad(3.0 * hBarPrime + 6.0)) -
            0.20 * cos(degToRad(4.0 * hBarPrime - 63.0))

        val deltaTheta = 30.0 * exp(-((hBarPrime - 275.0) / 25.0).pow(2.0))
        val cBarPrime7 = cBarPrime.pow(7.0)
        val rC = 2.0 * sqrt(cBarPrime7 / (cBarPrime7 + 25.0.pow(7.0)))

        val lTerm = (lBarPrime - 50.0).pow(2.0)
        val sL = 1.0 + (0.015 * lTerm) / sqrt(20.0 + lTerm)
        val sC = 1.0 + 0.045 * cBarPrime
        val sH = 1.0 + 0.015 * cBarPrime * t
        val rT = -sin(degToRad(2.0 * deltaTheta)) * rC

        val lRatio = deltaLPrime / sL
        val cRatio = deltaCPrime / sC
        val hRatio = deltaHPrime / sH

        return sqrt(
            (lRatio * lRatio) +
                (cRatio * cRatio) +
                (hRatio * hRatio) +
                rT * cRatio * hRatio,
        )
    }

    fun classifyDeltaE(deltaE: Double): DeltaETier =
        when {
            deltaE < 2.0 -> DeltaETier.EXACT
            deltaE < 5.0 -> DeltaETier.CLOSE
            deltaE < 10.0 -> DeltaETier.SHIFT
            else -> DeltaETier.DISTANT
        }

    fun isLightColor(hex: String): Boolean {
        val (r, g, b) = hexToRgb(hex)
        val luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
        return luminance > 0.55
    }

    private fun linearizeChannel(channel: Double): Double =
        if (channel <= 0.04045) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)

    private fun xyzPivot(value: Double): Double =
        if (value > 0.008856) value.pow(1.0 / 3.0) else (7.787 * value) + (16.0 / 116.0)

    private fun hueAngleDeg(b: Double, aPrime: Double): Double {
        if (b == 0.0 && aPrime == 0.0) return 0.0
        val deg = Math.toDegrees(atan2(b, aPrime))
        return if (deg >= 0.0) deg else deg + 360.0
    }

    private fun computeDeltaHPrime(
        c1Prime: Double,
        c2Prime: Double,
        h1Prime: Double,
        h2Prime: Double,
    ): Double {
        if (c1Prime * c2Prime == 0.0) return 0.0
        val diff = h2Prime - h1Prime
        return when {
            abs(diff) <= 180.0 -> diff
            diff > 180.0 -> diff - 360.0
            else -> diff + 360.0
        }
    }

    private fun computeHBarPrime(
        c1Prime: Double,
        c2Prime: Double,
        h1Prime: Double,
        h2Prime: Double,
    ): Double {
        val sum = h1Prime + h2Prime
        if (c1Prime * c2Prime == 0.0) return sum
        return when {
            abs(h1Prime - h2Prime) <= 180.0 -> sum / 2.0
            sum < 360.0 -> (sum + 360.0) / 2.0
            else -> (sum - 360.0) / 2.0
        }
    }

    private fun degToRad(deg: Double): Double = deg * (PI / 180.0)
}
