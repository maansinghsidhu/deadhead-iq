package com.northfield.deadheadiq.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.deadheadiq.MainActivity
import com.northfield.deadheadiq.R
import java.util.Locale

object WidgetKeys {
    val rollingRpm = doublePreferencesKey("widget_rolling_rpm")
    val breakEvenCpm = doublePreferencesKey("widget_break_even_cpm")
    val gradeBadge = stringPreferencesKey("widget_grade_badge")
}

class DeadheadGlanceWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        provideContent {
            GlanceTheme {
                val prefs = currentState<Preferences>()
                val rpm = prefs[WidgetKeys.rollingRpm] ?: 2.89
                val cpm = prefs[WidgetKeys.breakEvenCpm] ?: 1.24
                val grade = prefs[WidgetKeys.gradeBadge] ?: "A"
                DeadheadWidgetContent(
                    context = context,
                    rollingAllInRpm = rpm,
                    breakEvenCpm = cpm,
                    gradeBadge = grade,
                )
            }
        }
    }
}

@Composable
private fun DeadheadWidgetContent(
    context: Context,
    rollingAllInRpm: Double,
    breakEvenCpm: Double,
    gradeBadge: String,
) {
    val openCalcIntent = Intent(context, MainActivity::class.java).apply {
        action = "com.northfield.deadheadiq.ACTION_OPEN_CALC"
        putExtra(MainActivity.EXTRA_DESTINATION, "dispatch")
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val logFuelIntent = Intent(context, MainActivity::class.java).apply {
        action = "com.northfield.deadheadiq.ACTION_LOG_FUEL"
        putExtra(MainActivity.EXTRA_DESTINATION, "ifta")
        putExtra(MainActivity.EXTRA_OPEN_FUEL_DIALOG, true)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF0F1419)))
            .padding(12.dp)
            .clickable(actionStartActivity(openCalcIntent)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.widget_header_7d_rpm),
                style = TextStyle(
                    color = ColorProvider(Color(0xFFB3C0CC)),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = String.format(Locale.US, "$%.2f/mi  (%s)", rollingAllInRpm, gradeBadge),
            style = TextStyle(
                color = ColorProvider(Color(0xFFFF8E3C)),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Text(
            text = context.getString(R.string.widget_floor_cpm_format, breakEvenCpm),
            style = TextStyle(
                color = ColorProvider(Color(0xFF5AC2E8)),
                fontSize = 12.sp,
            ),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ColorProvider(Color(0xFFB34700)))
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .clickable(actionStartActivity(logFuelIntent)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = context.getString(R.string.widget_log_fuel_button),
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFFFFFF)),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

class DeadheadGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DeadheadGlanceWidget()
}

object DeadheadWidgetUpdater {
    suspend fun updateWidgetSnapshot(
        context: Context,
        rollingAllInRpm: Double,
        breakEvenCpm: Double,
        gradeBadge: String,
    ) {
        runCatching {
            val manager = GlanceAppWidgetManager(context)
            val ids = manager.getGlanceIds(DeadheadGlanceWidget::class.java)
            ids.forEach { glanceId ->
                updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                    prefs.toMutablePreferences().apply {
                        this[WidgetKeys.rollingRpm] = rollingAllInRpm
                        this[WidgetKeys.breakEvenCpm] = breakEvenCpm
                        this[WidgetKeys.gradeBadge] = gradeBadge
                    }
                }
                DeadheadGlanceWidget().update(context, glanceId)
            }
        }
    }
}
