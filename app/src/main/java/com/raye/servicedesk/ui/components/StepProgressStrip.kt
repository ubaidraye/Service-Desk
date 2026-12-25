package com.raye.servicedesk.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raye.servicedesk.domain.model.WorkflowStep
import com.raye.servicedesk.domain.model.WorkflowSteps
import com.raye.servicedesk.ui.theme.ServiceDeskThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StepProgressStrip(
    steps: WorkflowSteps,
    nextStepKey: WorkflowStep?,
    modifier: Modifier = Modifier
) {
    val semantic = ServiceDeskThemeTokens.semantic
    val motion = MaterialTheme.motionScheme

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        WorkflowStep.entries.forEach { step ->
            val done = steps.timestampFor(step) != null
            val isNext = !done && step == nextStepKey

            val bgColor by animateColorAsState(
                targetValue = when {
                    done -> semantic.done
                    isNext -> MaterialTheme.colorScheme.primaryContainer
                    else -> Color.Transparent
                },
                animationSpec = motion.fastEffectsSpec(),
                label = "stepBg"
            )
            val contentColor by animateColorAsState(
                targetValue = when {
                    done -> semantic.onDone
                    isNext -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = motion.fastEffectsSpec(),
                label = "stepFg"
            )
            val borderColor = when {
                done -> semantic.done
                isNext -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = bgColor,
                contentColor = contentColor,
                border = BorderStroke(if (isNext) 1.5.dp else 1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (done) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = step.chipLabel,
                        fontSize = 11.sp,
                        fontWeight = if (done || isNext) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
