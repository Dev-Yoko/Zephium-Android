package app.zephium.browser.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.zephium.browser.ui.theme.LocalReducedMotion
import app.zephium.browser.ui.theme.ZephiumMotion
import app.zephium.browser.ui.theme.ZephiumTheme

@Composable
fun ZephiumCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ZephiumTheme.colors.surface,
    borderColor: Color = ZephiumTheme.colors.border,
    cornerRadius: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(cornerRadius),
        border = BorderStroke(0.5.dp, borderColor),
    ) {
        Column(content = content)
    }
}

@Composable
fun ZephiumHairline(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 0.5.dp,
        color = ZephiumTheme.colors.border,
    )
}

@Composable
fun ZephiumPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = ZephiumTheme.colors
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> colors.fill
            primary -> colors.lit
            else -> colors.fillActive
        },
        animationSpec = ZephiumMotion.easeOutTween(ZephiumMotion.FAST_MS),
        label = "pillBg",
    )
    val fg = when {
        !enabled -> colors.faint
        primary -> colors.onLit
        else -> colors.text
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .border(0.5.dp, if (primary) Color.Transparent else colors.border, CircleShape)
            .zephiumPressClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Zephium tonal segmented control with spring-animated sliding thumb
 * matching `--segment-thumb` and `--ease-snap`.
 */
@Composable
fun ZephiumSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ZephiumTheme.colors
    val reduced = LocalReducedMotion.current
    val safeIndex = selectedIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0))

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(CircleShape)
            .background(colors.fill)
            .border(0.5.dp, colors.border, CircleShape)
            .padding(3.dp),
    ) {
        val segmentWidth = if (options.isNotEmpty()) maxWidth / options.size else maxWidth
        val thumbOffset by animateDpAsState(
            targetValue = segmentWidth * safeIndex,
            animationSpec = ZephiumMotion.snapSpring(reduced),
            label = "segmentThumbOffset",
        )

        // Sliding lit capsule
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(if (colors.isDark) colors.raised else Color.White)
                .border(0.5.dp, colors.borderStrong, CircleShape),
        )

        Row(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            options.forEachIndexed { idx, label ->
                val active = idx == safeIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .zephiumPressClickable { onSelect(idx) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (active) colors.text else colors.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
