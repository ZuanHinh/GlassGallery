package com.kyant.backdrop.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val UpdatesTabIcon: ImageVector
  get() {
    if (_place_item != null) {
      return _place_item!!
    }
    _place_item =
      ImageVector.Builder(
          name = "UpdatesTabIcon",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(5f, 21f)
            quadTo(4.18f, 21f, 3.59f, 20.41f)
            reflectiveQuadTo(3f, 19f)
            verticalLineTo(9f)
            quadTo(3f, 8.17f, 3.59f, 7.59f)
            reflectiveQuadTo(5f, 7f)
            horizontalLineTo(8f)
            quadTo(8.43f, 7f, 8.71f, 7.29f)
            reflectiveQuadTo(9f, 8f)
            quadTo(9f, 8.42f, 8.71f, 8.71f)
            reflectiveQuadTo(8f, 9f)
            horizontalLineTo(5f)
            verticalLineTo(19f)
            horizontalLineTo(19f)
            verticalLineTo(9f)
            horizontalLineTo(16f)
            quadTo(15.58f, 9f, 15.29f, 8.71f)
            reflectiveQuadTo(15f, 8f)
            quadTo(15f, 7.57f, 15.29f, 7.29f)
            reflectiveQuadTo(16f, 7f)
            horizontalLineToRelative(3f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            reflectiveQuadTo(21f, 9f)
            verticalLineTo(19f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(19f, 21f)
            horizontalLineTo(5f)
            close()
            moveToRelative(8f, -8.83f)
            lineToRelative(0.9f, -0.9f)
            quadTo(14.18f, 11f, 14.59f, 11f)
            reflectiveQuadToRelative(0.71f, 0.3f)
            quadToRelative(0.28f, 0.28f, 0.28f, 0.7f)
            reflectiveQuadTo(15.3f, 12.7f)
            lineToRelative(-2.6f, 2.6f)
            quadTo(12.4f, 15.6f, 12f, 15.6f)
            reflectiveQuadTo(11.3f, 15.3f)
            lineTo(8.7f, 12.7f)
            quadTo(8.43f, 12.43f, 8.41f, 12.01f)
            reflectiveQuadTo(8.7f, 11.3f)
            quadTo(8.98f, 11.02f, 9.4f, 11.02f)
            reflectiveQuadToRelative(0.7f, 0.28f)
            lineTo(11f, 12.18f)
            verticalLineTo(1f)
            quadTo(11f, 0.57f, 11.29f, 0.29f)
            reflectiveQuadTo(12f, 0f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(13f, 1f)
            verticalLineTo(12.18f)
            close()
          }
        }
        .build()
    return _place_item!!
  }

private var _place_item: ImageVector? = null
