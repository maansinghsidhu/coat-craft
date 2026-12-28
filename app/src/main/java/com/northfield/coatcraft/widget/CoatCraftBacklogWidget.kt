package com.northfield.coatcraft.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.coatcraft.CoatCraftApplication
import com.northfield.coatcraft.MainActivity
import com.northfield.coatcraft.R
import com.northfield.coatcraft.domain.engine.ArmyRollupEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CoatCraftWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CoatCraftBacklogWidget()
}

class CoatCraftBacklogWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            runCatching {
                val app = context.applicationContext as CoatCraftApplication
                app.repository.ensureSeeded()
                app.repository.readAllSnapshot()
            }.getOrNull()
        }

        val paints = snapshot?.first.orEmpty()
        val squads = snapshot?.third.orEmpty()
        val summary = ArmyRollupEngine.summarize(squads)
        val ownedCount = paints.count { it.stockState.isOwned }
        val activeFaction = squads.firstOrNull()?.faction ?: context.getString(R.string.app_name)
        val modelsText = if (summary.totalModels > 0) {
            context.getString(R.string.widget_models_fmt, summary.totalPainted, summary.totalModels)
        } else {
            context.getString(R.string.widget_empty_army)
        }
        val potsText = context.getString(R.string.widget_pots_fmt, ownedCount)
        val progressFraction = (summary.completionPercent / 100f).coerceIn(0f, 1f)

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.surface)
                        .cornerRadius(16.dp)
                        .padding(14.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activeFaction,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = GlanceModifier.defaultWeight(),
                        )
                        Text(
                            text = "${summary.completionPercent}%",
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = progressFraction,
                        modifier = GlanceModifier.fillMaxWidth().height(8.dp),
                        color = GlanceTheme.colors.primary,
                        backgroundColor = GlanceTheme.colors.secondaryContainer,
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Text(
                        text = modelsText,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 13.sp,
                        ),
                    )
                    Text(
                        text = potsText,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp,
                        ),
                    )
                }
            }
        }
    }
}
