package com.northfield.deadheadiq.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.deadheadiq.R
import com.northfield.deadheadiq.domain.LoadProfitGrade
import com.northfield.deadheadiq.ui.theme.SafetyAmberGauge
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val START_ANGLE_DEG = 160f
private const val SWEEP_ANGLE_DEG = 220f
private const val MAX_GAUGE_RPM = 4.5f
private const val MIN_TARGET_NET_RPM = 0.50f
private const val MAX_TARGET_NET_RPM = 3.50f

@Composable
fun ProfitTachometerDeck(
    effectiveAllInRpm: Double,
    breakEvenCpm: Double,
    netProfit: Double,
    targetNetRpm: Double,
    counterOfferGross: Double,
    profitGrade: LoadProfitGrade,
    onTargetNetRpmChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gradeColor = when (profitGrade) {
        LoadProfitGrade.A_PLUS, LoadProfitGrade.A -> MaterialTheme.colorScheme.tertiary
        LoadProfitGrade.B, LoadProfitGrade.C -> MaterialTheme.colorScheme.primary
        LoadProfitGrade.PASS -> MaterialTheme.colorScheme.error
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            TachometerTopReadout(
                effectiveAllInRpm = effectiveAllInRpm,
                netProfit = netProfit,
                profitGrade = profitGrade,
                gradeColor = gradeColor,
            )
            Spacer(modifier = Modifier.height(6.dp))
            TachometerArcBox(
                effectiveAllInRpm = effectiveAllInRpm,
                breakEvenCpm = breakEvenCpm,
                targetNetRpm = targetNetRpm,
                counterOfferGross = counterOfferGross,
                gradeColor = gradeColor,
                onTargetNetRpmChange = onTargetNetRpmChange,
            )
            TargetRpmStepperRow(
                targetNetRpm = targetNetRpm,
                onTargetNetRpmChange = onTargetNetRpmChange,
            )
        }
    }
}

@Composable
private fun TachometerTopReadout(
    effectiveAllInRpm: Double,
    netProfit: Double,
    profitGrade: LoadProfitGrade,
    gradeColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.rpm_all_in_header),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = String.format(Locale.US, "$%.2f/mi", effectiveAllInRpm),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("tachometer_all_in_rpm"),
            )
        }

        Surface(
            color = gradeColor.copy(alpha = 0.16f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("tachometer_grade_badge"),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = stringResource(R.string.rpm_grade_badge_format, profitGrade.badge, profitGrade.summaryLabel),
                    style = MaterialTheme.typography.labelLarge,
                    color = gradeColor,
                )
                Text(
                    text = stringResource(R.string.rpm_net_profit_format, netProfit),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("tachometer_net_profit"),
                )
            }
        }
    }
}

@Composable
private fun TachometerArcBox(
    effectiveAllInRpm: Double,
    breakEvenCpm: Double,
    targetNetRpm: Double,
    counterOfferGross: Double,
    gradeColor: Color,
    onTargetNetRpmChange: (Double) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val breakEvenColor = MaterialTheme.colorScheme.secondary
    val needleColor = MaterialTheme.colorScheme.onSurface

    val targetAllInRpm = (breakEvenCpm + targetNetRpm).toFloat().coerceIn(0f, MAX_GAUGE_RPM)
    val animatedAllIn by animateFloatAsState(
        targetValue = effectiveAllInRpm.toFloat().coerceIn(0f, MAX_GAUGE_RPM),
        animationSpec = spring(stiffness = 450f, dampingRatio = 0.8f),
        label = "allInRpm",
    )
    val animatedBreakEven by animateFloatAsState(
        targetValue = breakEvenCpm.toFloat().coerceIn(0f, MAX_GAUGE_RPM),
        animationSpec = spring(stiffness = 450f, dampingRatio = 0.8f),
        label = "breakEvenCpm",
    )
    var lastHapticStep by remember { mutableFloatStateOf(targetNetRpm.toFloat()) }

    fun handlePointer(
        offset: Offset,
        size: Size,
    ) {
        val snapped = computeSnappedTargetRpm(offset, size, breakEvenCpm)
        if (snapped != lastHapticStep) {
            lastHapticStep = snapped
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onTargetNetRpmChange(snapped.toDouble())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .heightIn(min = 148.dp)
            .testTag("profit_tachometer_canvas"),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(breakEvenCpm) {
                    detectTapGestures { pos ->
                        handlePointer(pos, Size(size.width.toFloat(), size.height.toFloat()))
                    }
                }
                .pointerInput(breakEvenCpm) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        handlePointer(change.position, Size(size.width.toFloat(), size.height.toFloat()))
                    }
                },
        ) {
            drawSplitArcTachometer(
                animatedAllIn = animatedAllIn,
                animatedBreakEven = animatedBreakEven,
                targetAllInRpm = targetAllInRpm,
                trackColor = trackColor,
                gradeColor = gradeColor,
                breakEvenColor = breakEvenColor,
                needleColor = needleColor,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 2.dp),
        ) {
            Text(
                text = stringResource(R.string.rpm_break_even_format, breakEvenCpm),
                style = MaterialTheme.typography.labelLarge,
                color = breakEvenColor,
            )
            Text(
                text = stringResource(R.string.rpm_ask_broker_format, counterOfferGross),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("tachometer_counter_offer"),
            )
        }
    }
}

private fun computeSnappedTargetRpm(
    offset: Offset,
    size: Size,
    breakEvenCpm: Double,
): Float {
    val cx = size.width / 2f
    val cy = size.height * 0.72f
    var deg = (atan2(offset.y - cy, offset.x - cx) * 180.0 / PI).toFloat()
    if (deg < 0f) deg += 360f
    if (deg < 90f) deg += 360f
    val normalized = ((deg - START_ANGLE_DEG) / SWEEP_ANGLE_DEG).coerceIn(0f, 1f)
    val mappedAllIn = normalized * MAX_GAUGE_RPM
    val rawTargetNet = (mappedAllIn - breakEvenCpm.toFloat()).coerceIn(MIN_TARGET_NET_RPM, MAX_TARGET_NET_RPM)
    return (rawTargetNet * 20f).roundToInt() / 20f
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSplitArcTachometer(
    animatedAllIn: Float,
    animatedBreakEven: Float,
    targetAllInRpm: Float,
    trackColor: Color,
    gradeColor: Color,
    breakEvenColor: Color,
    needleColor: Color,
) {
    val radius = (size.width.coerceAtMost(size.height * 1.85f)) * 0.42f
    val center = Offset(size.width / 2f, size.height * 0.74f)
    val outerTopLeft = Offset(center.x - radius, center.y - radius)
    val outerSize = Size(radius * 2f, radius * 2f)

    drawArc(
        color = trackColor,
        startAngle = START_ANGLE_DEG,
        sweepAngle = SWEEP_ANGLE_DEG,
        useCenter = false,
        topLeft = outerTopLeft,
        size = outerSize,
        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
    )
    drawArc(
        color = gradeColor,
        startAngle = START_ANGLE_DEG,
        sweepAngle = (animatedAllIn / MAX_GAUGE_RPM).coerceIn(0f, 1f) * SWEEP_ANGLE_DEG,
        useCenter = false,
        topLeft = outerTopLeft,
        size = outerSize,
        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
    )

    val innerRadius = radius - 22.dp.toPx()
    val innerTopLeft = Offset(center.x - innerRadius, center.y - innerRadius)
    val innerSize = Size(innerRadius * 2f, innerRadius * 2f)
    drawArc(
        color = trackColor.copy(alpha = 0.6f),
        startAngle = START_ANGLE_DEG,
        sweepAngle = SWEEP_ANGLE_DEG,
        useCenter = false,
        topLeft = innerTopLeft,
        size = innerSize,
        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
    )
    drawArc(
        color = breakEvenColor,
        startAngle = START_ANGLE_DEG,
        sweepAngle = (animatedBreakEven / MAX_GAUGE_RPM).coerceIn(0f, 1f) * SWEEP_ANGLE_DEG,
        useCenter = false,
        topLeft = innerTopLeft,
        size = innerSize,
        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
    )

    val needleFraction = (targetAllInRpm / MAX_GAUGE_RPM).coerceIn(0f, 1f)
    val needleAngleRad = (START_ANGLE_DEG + needleFraction * SWEEP_ANGLE_DEG) * PI / 180.0
    val tip = Offset(
        x = center.x + (radius + 6.dp.toPx()) * cos(needleAngleRad).toFloat(),
        y = center.y + (radius + 6.dp.toPx()) * sin(needleAngleRad).toFloat(),
    )
    val tail = Offset(
        x = center.x + (innerRadius - 12.dp.toPx()) * cos(needleAngleRad).toFloat(),
        y = center.y + (innerRadius - 12.dp.toPx()) * sin(needleAngleRad).toFloat(),
    )
    drawLine(color = needleColor, start = tail, end = tip, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
    drawCircle(color = SafetyAmberGauge, radius = 6.dp.toPx(), center = tip)
}

@Composable
private fun TargetRpmStepperRow(
    targetNetRpm: Double,
    onTargetNetRpmChange: (Double) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.rpm_target_needle_format, targetNetRpm),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(
                onClick = {
                    val next = (targetNetRpm - 0.10).coerceAtLeast(MIN_TARGET_NET_RPM.toDouble())
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTargetNetRpmChange(next)
                },
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("target_rpm_minus"),
            ) {
                Text("−", style = MaterialTheme.typography.titleMedium)
            }
            FilledTonalIconButton(
                onClick = {
                    val next = (targetNetRpm + 0.10).coerceAtMost(MAX_TARGET_NET_RPM.toDouble())
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTargetNetRpmChange(next)
                },
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("target_rpm_plus"),
            ) {
                Text("+", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
