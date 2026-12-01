package com.kyant.backdrop.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// Original vector drawings (24x24 viewport).

/** "Thư viện": a 4:3 photo (frame, mountains, sun) in front of a second 4:3 photo. */
internal val LibraryTabIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Library",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Back photo: only the part that peeks out behind the front photo
        addPath(
            pathData = addPathNodes(
                "M7,14.5 H5.2 A2.2,2.2 0 0 1 3,12.3 V6.2 A2.2,2.2 0 0 1 5.2,4 " +
                    "H14.8 A2.2,2.2 0 0 1 17,6.2 V10"
            ),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        // Front photo frame (14 x 10.5 = 4:3)
        addPath(
            pathData = addPathNodes(
                "M9.2,10 H18.8 A2.2,2.2 0 0 1 21,12.2 V18.3 A2.2,2.2 0 0 1 18.8,20.5 " +
                    "H9.2 A2.2,2.2 0 0 1 7,18.3 V12.2 A2.2,2.2 0 0 1 9.2,10 Z"
            ),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineJoin = StrokeJoin.Round
        )
        // Mountains
        addPath(
            pathData = addPathNodes("M9.3,20.5 L12.5,14.8 L15,18.1 L16.4,16.6 L18.8,20.5 Z"),
            fill = SolidColor(Color.Black)
        )
        // Sun
        addPath(
            pathData = addPathNodes("M17.6,12.4 a1.2,1.2 0 1 0 0.001,0 Z"),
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
