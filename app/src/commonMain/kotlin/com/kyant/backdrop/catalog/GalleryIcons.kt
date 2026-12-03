package com.kyant.backdrop.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/*
 * The icons below are glyphs from "Cupertino Icons" (cupertino_icons, Flutter),
 * converted to vector paths on a 512 x 512 viewport. They are used under the MIT License:
 *
 * The MIT License (MIT)
 *
 * Copyright (c) 2016 Vladimir Kharlampidi
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
 * the Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER
 * IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
 * CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

/** "Thư viện": Cupertino Icons "photo_fill_on_rectangle_fill". */
internal val LibraryTabIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Library",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M70 195.5V371.5H61Q0 371.5 0 311.5V107.5Q0 47.5 61 47.5H355Q415 47.5 415 107.5V112.5H155Q70 112.5 70 195.5ZM158 464.5Q97 464.5 97 404.5V198.5Q97 138.5 158 138.5H451Q512 138.5 512 198.5V404.5Q512 464.5 451 464.5ZM200 286.5Q213 299.5 232 299.5Q251 299.5 264 286.5Q277 273.5 277 254.5Q277 235.5 264 222.5Q251 209.5 232 209.5Q213 209.5 200 222.5Q187 235.5 187 254.5Q187 273.5 200 286.5ZM155 433.5H453Q481 433.5 481 405.5V365.5L431 318.5Q397 286.5 379 286.5Q362 286.5 327 318.5L263 375.5L245 359.5Q214 333.5 202 333.5Q191 333.5 162 359.5L128 390.5V405.5Q128 433.5 155 433.5Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "Bộ sưu tập": Cupertino Icons "rectangle_stack_fill". */
internal val CollectionsTabIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Collections",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M120.5 43Q122.5 15 151.5 15H365.5Q394.5 15 396.5 43ZM74.5 102Q78.5 72 108.5 72H404.5Q434.5 72 438.5 102ZM93.5 497Q26.5 497 26.5 431V203Q26.5 137 93.5 137H418.5Q485.5 137 485.5 203V431Q485.5 497 418.5 497Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** Search button: Cupertino Icons "search" (cupertino-icons.web.app). */
internal val SearchIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Search",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M209.6 414.1Q124.2 414.1 63.4 353.3Q2.5 292.4 2.5 207.1Q2.5 121.7 63.4 60.9Q124.2 0 209.6 0Q294.9 0 355.8 60.9Q416.6 121.7 416.6 207.1Q416.6 276.1 374 332.5L500.7 459.3Q509.5 468.1 509.5 480.6Q509.5 494.4 500.7 503.2Q491.9 512 479.4 512Q465.6 512 456.8 503.2L330 375.2Q274.8 414.1 209.6 414.1ZM95.4 321.3Q143.1 368.9 209.6 368.9Q276.1 368.9 323.8 321.3Q371.5 273.6 371.5 207.1Q371.5 140.5 323.8 92.9Q276.1 45.2 209.6 45.2Q143.1 45.2 95.4 92.9Q47.7 140.5 47.7 207.1Q47.7 273.6 95.4 321.3Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "Chọn" button: Cupertino Icons "line_horizontal_3_decrease". */
internal val SelectIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Select",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M20.1 146.3Q0 146.3 0 126.2Q0 105 20.1 105H490.8Q500.2 105 506.1 110.9Q512 116.8 512 126.2Q512 146.3 490.8 146.3ZM73.1 276.1Q53.1 276.1 53.1 256Q53.1 235.9 73.1 235.9H438.9Q460.1 235.9 460.1 256Q460.1 276.1 438.9 276.1ZM125.1 407Q105 407 105 385.8Q105 365.7 125.1 365.7H386.9Q408.2 365.7 408.2 385.8Q408.2 395.2 402.3 401.1Q396.4 407 386.9 407Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}
