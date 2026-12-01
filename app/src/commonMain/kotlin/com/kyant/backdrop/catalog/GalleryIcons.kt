package com.kyant.backdrop.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// Original vector drawings (24x24 viewport).

/**
 * "Thư viện": solid 4:3 photo (mountains and sun cut out) in front of a second solid 4:3 photo,
 * separated by a thin transparent gap.
 */
internal val LibraryTabIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Library",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Back photo: the part that peeks out behind the front photo
        addPath(
            pathData = addPathNodes("M5.2,4 H14.8 A2.2,2.2 0 0 1 17,6.2 V8.6 H9.2 A3.6,3.6 0 0 0 5.6,12.2 V14.5 H5.2 A2.2,2.2 0 0 1 3,12.3 V6.2 A2.2,2.2 0 0 1 5.2,4 Z"),
            fill = SolidColor(Color.Black)
        )
        // Front photo, with the mountains and the sun as holes
        addPath(
            pathData = addPathNodes(
                "M9.2,10 H18.8 A2.2,2.2 0 0 1 21,12.2 V18.3 A2.2,2.2 0 0 1 18.8,20.5 " +
                    "H9.2 A2.2,2.2 0 0 1 7,18.3 V12.2 A2.2,2.2 0 0 1 9.2,10 Z " +
                    "M9.4,19.2 L12.5,14.3 L15,17.5 L16.4,16 L18.6,19.2 Z " +
                    "M17.6,11.7 a1.3,1.3 0 1 0 0.001,0 Z"
            ),
            pathFillType = PathFillType.EvenOdd,
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "Bộ sưu tập": a solid 4:3 card with two thin, shrinking sheets stacked just above it. */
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
                // top sheet (shorter)
                "M7.6,4.1 H16.4 A0.6,0.6 0 0 1 16.4,5.3 H7.6 A0.6,0.6 0 0 1 7.6,4.1 Z " +
                    // middle sheet (almost as wide as the card)
                    "M5.6,6.3 H18.4 A0.6,0.6 0 0 1 18.4,7.5 H5.6 A0.6,0.6 0 0 1 5.6,6.3 Z " +
                    // main card, 16 x 12 = 4:3
                    "M6.6,9 H17.4 A2.6,2.6 0 0 1 20,11.6 V18.4 A2.6,2.6 0 0 1 17.4,21 " +
                    "H6.6 A2.6,2.6 0 0 1 4,18.4 V11.6 A2.6,2.6 0 0 1 6.6,9 Z"
            ),
            fill = SolidColor(Color.Black)
        )
    }.build()
}
