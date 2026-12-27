package com.northfield.coatcraft.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.coatcraft.domain.color.ColorSpaceMath
import com.northfield.coatcraft.domain.engine.ArmyRollupEngine
import com.northfield.coatcraft.domain.engine.RecipeDagEngine
import com.northfield.coatcraft.domain.model.ArmySquad
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PaintRecipe
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@Serializable
data class CoatCraftBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val paints: List<PaintItem>,
    val recipes: List<PaintRecipe>,
    val squads: List<ArmySquad>,
)

object CoatCraftExporters {
    private val json = Json { prettyPrint = true }

    fun writeArmyGuidePdf(
        context: Context,
        squads: List<ArmySquad>,
        recipes: List<PaintRecipe>,
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "coatcraft-army-painting-guide.pdf")
        val summary = ArmyRollupEngine.summarize(squads)

        val renderedNative = runCatching {
            renderNativePdf(file, summary.totalPainted, summary.totalModels, summary.completionPercent, recipes)
        }.isSuccess

        if (!renderedNative) {
            val fallback = buildString {
                appendLine("%PDF-1.4")
                appendLine("% CoatCraft Army Guide (${summary.totalPainted}/${summary.totalModels})")
                recipes.take(4).forEach { recipe ->
                    appendLine("% Recipe: ${recipe.name}")
                }
                appendLine("%%EOF")
            }
            file.writeText(fallback, Charsets.UTF_8)
        }
        return file
    }

    private fun renderNativePdf(
        file: File,
        painted: Int,
        total: Int,
        percent: Int,
        recipes: List<PaintRecipe>,
    ) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#1A1C1E")
            textSize = 20f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#333840")
            textSize = 11f
        }
        val swatchPaint = Paint().apply { style = Paint.Style.FILL }

        var y = 48f
        canvas.drawText("CoatCraft — Illustrated Army Painting Guide", 36f, y, titlePaint)
        y += 24f
        canvas.drawText("Army Progress: $painted/$total painted ($percent%)", 36f, y, bodyPaint)
        y += 26f

        for (recipe in recipes.take(4)) {
            if (y > 760f) break
            canvas.drawText(
                "${recipe.name} (${recipe.armyName} · ${recipe.targetSurface})",
                36f,
                y,
                titlePaint.apply { textSize = 13f },
            )
            y += 18f
            for (step in recipe.steps.take(5)) {
                if (y > 790f) break
                swatchPaint.color = ColorSpaceMath.hexToColorInt(step.hex)
                canvas.drawRect(40f, y - 10f, 54f, y + 4f, swatchPaint)
                canvas.drawText(
                    "${step.stage.name}: ${step.paintName} (${step.paintBrand.displayName}) — ${step.dilutionNote}",
                    64f,
                    y,
                    bodyPaint,
                )
                y += 16f
            }
            y += 10f
        }

        document.finishPage(page)
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
    }

    fun writeFullBackupZip(
        context: Context,
        paints: List<PaintItem>,
        recipes: List<PaintRecipe>,
        squads: List<ArmySquad>,
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val zipFile = File(dir, "coatcraft-bench-backup.zip")
        val payload = CoatCraftBackupPayload(
            exportedAtEpochMs = System.currentTimeMillis(),
            paints = paints,
            recipes = recipes,
            squads = squads,
        )
        val csvContent = RecipeDagEngine.exportInventoryCsv(paints)
        val jsonContent = json.encodeToString(payload)

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            zos.putNextEntry(ZipEntry("inventory.csv"))
            zos.write(csvContent.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("coatcraft_backup.json"))
            zos.write(jsonContent.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }
        return zipFile
    }

    fun writeCsvFile(context: Context, paints: List<PaintItem>): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "coatcraft-inventory.csv")
        file.writeText(RecipeDagEngine.exportInventoryCsv(paints), Charsets.UTF_8)
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun shareText(context: Context, text: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
