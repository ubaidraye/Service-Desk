package com.raye.servicedesk.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raye.servicedesk.domain.usecase.WorkflowEngine
import com.raye.servicedesk.ui.theme.ServiceDeskTheme
import com.raye.servicedesk.ui.theme.ServiceDeskThemeTokens

enum class PlateSize(
    val fontSize: TextUnit,
    val horizontalPad: Int,
    val verticalPad: Int,
    val stripWidth: Int,
    val cornerRadius: Int
) {
    COMPACT(fontSize = 13.sp, horizontalPad = 6, verticalPad = 2, stripWidth = 11, cornerRadius = 5),
    MEDIUM(fontSize = 15.sp, horizontalPad = 8, verticalPad = 3, stripWidth = 12, cornerRadius = 6),
    DETAIL(fontSize = 20.sp, horizontalPad = 10, verticalPad = 5, stripWidth = 15, cornerRadius = 7),
    HERO(fontSize = 26.sp, horizontalPad = 14, verticalPad = 6, stripWidth = 18, cornerRadius = 8)
}

@Composable
fun NumberPlateBadge(
    plate: String,
    modifier: Modifier = Modifier,
    size: PlateSize = PlateSize.MEDIUM
) {
    val formatted = WorkflowEngine.formatPlate(plate)
    val stripColor = ServiceDeskThemeTokens.semantic.plateStripBlue

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(size.cornerRadius.dp),
        color = Color.White,
        contentColor = Color(0xFF0B0B0C),
        border = BorderStroke(1.5.dp, Color(0xFF101012)),
        shadowElevation = if (size == PlateSize.HERO) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(size.stripWidth.dp)
                    .fillMaxHeight()
                    .clipToBounds()
                    .background(stripColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "IND",
                    color = Color.White,
                    fontSize = if (size == PlateSize.HERO) 7.sp else 6.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.rotate(-90f)
                )
            }
            Text(
                text = formatted,
                fontFamily = FontFamily.SansSerif,
                fontSize = size.fontSize,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                modifier = Modifier.padding(
                    horizontal = size.horizontalPad.dp,
                    vertical = size.verticalPad.dp
                )
            )
        }
    }
}

@Preview(name = "Number Plate Badges")
@Composable
private fun NumberPlateBadgePreview() {
    ServiceDeskTheme {
        Row(modifier = Modifier.padding(8.dp)) {
            NumberPlateBadge("MH12DE7733", size = PlateSize.HERO)
        }
    }
}
