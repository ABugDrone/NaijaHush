package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BrandObsidian
import com.example.ui.theme.BrandSignalGreen

@Composable
fun NaijaHushLogo(
    size: Dp,
    modifier: Modifier = Modifier,
    showRing: Boolean = false
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.naijahush_icon_fg)
    } else {
        null
    }

    val ringModifier = if (showRing) {
        modifier
            .size(size + 12.dp)
            .clip(CircleShape)
            .background(BrandObsidian)
            .border(1.5.dp, BrandSignalGreen.copy(alpha = 0.45f), CircleShape)
            .padding(6.dp)
    } else {
        modifier.size(size)
    }

    Box(modifier = ringModifier, contentAlignment = Alignment.Center) {
        AsyncImage(
            model = R.drawable.naijahush_icon_fg,
            contentDescription = stringResource(R.string.cd_app_logo),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.24f))
        )
    }
}

@Composable
fun NigeriaAccentBar(
    width: Dp = 56.dp,
    height: Dp = 4.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(CircleShape),
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .background(BrandSignalGreen)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .background(Color.White.copy(alpha = 0.92f))
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .background(BrandSignalGreen)
        )
    }
}

@Composable
fun MetricPillCard(
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
