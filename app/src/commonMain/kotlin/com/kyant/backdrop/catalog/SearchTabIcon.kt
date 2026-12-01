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
public val SearchTabIcon: ImageVector
  get() {
    if (_search != null) {
      return _search!!
    }
    _search =
      ImageVector.Builder(
          name = "SearchTabIcon",
          defaultWidth = 48.dp,
          defaultHeight = 48.dp,
          viewportWidth = 48f,
          viewportHeight = 48f,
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
            moveTo(18.9f, 31.55f)
            quadToRelative(-5.41f, 0f, -9.15f, -3.75f)
            reflectiveQuadTo(6f, 18.75f)
            reflectiveQuadTo(9.75f, 9.7f)
            reflectiveQuadTo(18.83f, 5.95f)
            reflectiveQuadTo(27.88f, 9.7f)
            reflectiveQuadToRelative(3.73f, 9.06f)
            quadToRelative(0f, 2.14f, -0.7f, 4.14f)
            reflectiveQuadToRelative(-2.1f, 3.75f)
            lineToRelative(12.1f, 12f)
            quadToRelative(0.45f, 0.43f, 0.45f, 1.09f)
            reflectiveQuadTo(40.9f, 40.85f)
            reflectiveQuadTo(39.79f, 41.3f)
            reflectiveQuadTo(38.7f, 40.85f)
            lineTo(26.65f, 28.8f)
            quadToRelative(-1.5f, 1.3f, -3.5f, 2.03f)
            reflectiveQuadTo(18.9f, 31.55f)
            close()
            moveToRelative(-0.05f, -3f)
            quadToRelative(4.06f, 0f, 6.91f, -2.88f)
            reflectiveQuadTo(28.6f, 18.75f)
            reflectiveQuadTo(25.76f, 11.82f)
            reflectiveQuadTo(18.85f, 8.95f)
            quadToRelative(-4.1f, 0f, -6.98f, 2.88f)
            reflectiveQuadTo(9f, 18.75f)
            reflectiveQuadToRelative(2.87f, 6.92f)
            reflectiveQuadToRelative(6.98f, 2.88f)
            close()
          }
        }
        .build()
    return _search!!
  }

private var _search: ImageVector? = null
