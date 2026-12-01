package com.kyant.backdrop.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// Original vector drawings (24x24 viewport).

/** "Thư viện": a photo card (frame, mountain, sun) in front of a second card. */
internal val LibraryTabIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Library",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Back card: only the part that peeks out behind the front card
        addPath(
            pathData = addPathNodes(
                "M8,16 H7 A2.5,2.5 0 0 1 4.5,13.5 V6.5 A2.5,2.5 0 0 1 7,4 " +
                    "H16.5 A2.5,2.5 0 0 1 19,6.5 V9"
            ),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        // Front card frame
        addPath(
            pathData = addPathNodes(
                "M10.4,9 H17.6 A2.4,2.4 0 0 1 20,11.4 V17.6 A2.4,2.4 0 0 1 17.6,20 " +
                    "H10.4 A2.4,2.4 0 0 1 8,17.6 V11.4 A2.4,2.4 0 0 1 10.4,9 Z"
            ),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineJoin = StrokeJoin.Round
        )
        // Mountain
        addPath(
            pathData = addPathNodes("M9.6,20 L12.3,14.4 L14.6,17.4 L16,15.9 L18.6,20 Z"),
            fill = SolidColor(Color.Black)
        )
        // Sun
        addPath(
            pathData = addPathNodes("M16.9,11.3 a1.3,1.3 0 1 0 0.001,0 Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "Bộ sưu tập": a solid card with two shrinking sheets stacked above it. */
internal val CollectionsTabIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Collections",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = addPathNodes(
                // top sheet
                "M9.8,3 H14.2 A0.8,0.8 0 0 1 15,3.8 A0.8,0.8 0 0 1 14.2,4.6 H9.8 " +
                    "A0.8,0.8 0 0 1 9,3.8 A0.8,0.8 0 0 1 9.8,3 Z " +
                    // middle sheet
                    "M7.8,6.2 H16.2 A0.8,0.8 0 0 1 17,7 A0.8,0.8 0 0 1 16.2,7.8 H7.8 " +
                    "A0.8,0.8 0 0 1 7,7 A0.8,0.8 0 0 1 7.8,6.2 Z " +
                    // main card
                    "M6.6,10 H17.4 A2.6,2.6 0 0 1 20,12.6 V18.4 A2.6,2.6 0 0 1 17.4,21 " +
                    "H6.6 A2.6,2.6 0 0 1 4,18.4 V12.6 A2.6,2.6 0 0 1 6.6,10 Z"
            ),
            fill = SolidColor(Color.Black)
        )
    }.build()
}
