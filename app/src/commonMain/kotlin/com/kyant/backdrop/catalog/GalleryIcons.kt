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

/** "ellipsis" (three dots) (Cupertino Icons). */
internal val EllipsisIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "EllipsisIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M93.1 217.3Q109 233.2 109 256Q109 278.8 93.1 294.7Q77.3 310.5 54.5 310.5Q31.7 310.5 15.8 294.7Q0 278.8 0 256Q0 233.2 15.8 217.3Q31.7 201.5 54.5 201.5Q77.3 201.5 93.1 217.3ZM294.7 217.3Q310.5 233.2 310.5 256Q310.5 278.8 294.7 294.7Q278.8 310.5 256 310.5Q233.2 310.5 217.3 294.7Q201.5 278.8 201.5 256Q201.5 233.2 217.3 217.3Q233.2 201.5 256 201.5Q278.8 201.5 294.7 217.3ZM496.2 217.3Q512 233.2 512 256Q512 278.8 496.2 294.7Q480.3 310.5 457.5 310.5Q434.7 310.5 418.9 294.7Q403 278.8 403 256Q403 233.2 418.9 217.3Q434.7 201.5 457.5 201.5Q480.3 201.5 496.2 217.3Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "person_fill" (Cupertino Icons). */
internal val PersonIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "PersonIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M369.4 123.4Q369.4 176.4 335.6 212.2Q301.8 248 255.3 248Q208.9 248 175.8 211.6Q142.6 175.1 142.6 123.4Q142.6 71.6 175.8 35.8Q208.9 0 255.3 0Q301.8 0 335.6 35.8Q369.4 71.6 369.4 123.4ZM77.6 512Q16.6 512 16.6 473.5Q16.6 412.5 84.2 356.1Q151.9 299.8 255.3 299.8Q358.8 299.8 427.1 356.1Q495.4 412.5 495.4 473.5Q495.4 512 434.4 512Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "checkmark_seal_fill" (Cupertino Icons). */
internal val SealIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SealIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M214.9 490.9 180.1 456.2Q175.9 452 168.6 452H120.1Q60 452 60 393V343.4Q60 336.1 55.8 331.9L21.1 297.1Q-21.1 256 21.1 213.9L55.8 179.1Q60 174.9 60 168.6V119Q60 60 120.1 60H168.6Q175.9 60 180.1 55.8L214.9 21.1Q257.1 -20 298.1 21.1L332.9 55.8Q337.1 60 344.5 60H393Q452 60 452 119V168.6Q452 173.8 457.2 179.1L490.9 213.9Q533.1 256 490.9 297.1L457.2 331.9Q452 337.1 452 343.4V393Q452 452 393 452H344.5Q337.1 452 332.9 456.2L298.1 490.9Q257.1 532 214.9 490.9ZM218.1 369.8Q228.6 369.8 233.9 362.4L365.6 178Q369.8 171.7 369.8 166.5Q369.8 159.1 364 153.3Q358.2 147.5 350.8 147.5Q339.2 147.5 332.9 157L217 321.3L157 254.9Q150.7 248.6 142.2 248.6Q123.3 248.6 123.3 266.5Q123.3 275 127.5 279.2L203.3 363.5Q208.6 369.8 218.1 369.8Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "back" (Cupertino Icons). */
internal val ViewerBackIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerBackIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M312 102Q318 96 331 96Q340 96 346 102Q352 108 352 118Q352 126 346 132L224 254L346 378Q352 384 352 394Q352 404 346 410Q340 416 331 416Q318 416 312 410L165 266Q160 261 160 255Q160 251 165 246Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "share" (Cupertino Icons). */
internal val ViewerShareIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerShareIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M239 313V93L241 61L226 77L194 111Q189 116 182 116Q166 116 166 101Q166 95 171 90L244 20Q250 14 256 14Q263 14 269 20L341 90Q346 95 346 101Q346 116 330 116Q324 116 319 111L286 77L272 61L273 93V313Q273 320 268 325Q263 330 256 330Q249 330 244 325Q239 320 239 313ZM133 498Q66 498 66 431V220Q66 154 133 154H193V188H134Q100 188 100 222V430Q100 463 134 463H379Q412 463 412 430V222Q412 188 379 188H320V154H379Q446 154 446 220V431Q446 498 379 498Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "heart" (Cupertino Icons). */
internal val ViewerHeartIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerHeartIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M43 189Q43 132 78 95.5Q113 59 165 59Q225 59 256 107Q287 59 347 59Q399 59 434 95.5Q469 132 469 189Q469 321 271 447Q263 453 256 453Q250 453 240 447Q43 322 43 189ZM77 189Q77 245 126.5 304.5Q176 364 251 414Q253 416 256 416Q258 416 260 414Q335 364 384.5 304.5Q434 245 434 189Q434 147 409.5 120.5Q385 94 347 94Q303 94 270 140Q262 151 256 151Q248 151 241 140Q210 94 164 94Q126 94 101.5 120.5Q77 147 77 189Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "info" (Cupertino Icons). */
internal val ViewerInfoIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerInfoIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M256.5 475Q166.5 475 102 410.5Q37.5 346 37.5 256Q37.5 166 101.5 101.5Q165.5 37 255.5 37Q344.5 37 409.5 102Q474.5 167 474.5 256Q474.5 346 410 410.5Q345.5 475 256.5 475ZM127.5 385Q180.5 438 256.5 438Q332.5 438 385.5 385Q438.5 332 438.5 256Q438.5 180 385 127Q331.5 74 255.5 74Q179.5 74 127 127Q74.5 180 74.5 256Q74.5 332 127.5 385ZM226.5 152Q226.5 140 234.5 132Q242.5 124 254.5 124Q266.5 124 274 132Q281.5 140 281.5 152Q281.5 164 274 172Q266.5 180 254.5 180Q242.5 180 234.5 171.5Q226.5 163 226.5 152ZM218.5 374Q202.5 374 202.5 359Q202.5 353 207 348.5Q211.5 344 218.5 344H245.5V246H221.5Q206.5 246 206.5 230Q206.5 216 221.5 216H262.5Q279.5 216 279.5 235V344H305.5Q312.5 344 317 348.5Q321.5 353 321.5 359Q321.5 374 305.5 374Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "slider_horizontal_3" (Cupertino Icons). */
internal val ViewerAdjustIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerAdjustIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M333 177Q296 177 284 143H57Q40 143 40 125Q40 108 57 108H284Q296 74 333 74Q369 74 381 108H455Q462 108 467 113Q472 118 472 125Q472 132 467 137.5Q462 143 455 143H381Q369 177 333 177ZM315 143Q322 150 333 150Q344 150 351 143Q358 136 358 125Q358 114 351 107Q344 100 333 100Q322 100 315 107Q308 114 308 125Q308 136 315 143ZM56 239H133Q145 205 181 205Q218 205 230 239H454Q472 239 472 256Q472 273 454 273H230Q218 308 181 308Q165 308 151.5 298Q138 288 133 273H56Q40 273 40 256Q40 239 56 239ZM163 273.5Q170 281 181 281Q192 281 199 273.5Q206 266 206 256Q206 246 199 238.5Q192 231 181 231Q170 231 163 238.5Q156 246 156 256Q156 266 163 273.5ZM333 438Q296 438 284 404H57Q40 404 40 387Q40 370 57 370H284Q296 336 333 336Q369 336 381 370H455Q462 370 467 375Q472 380 472 387Q472 394 467 399Q462 404 455 404H381Q369 438 333 438ZM315 405Q322 412 333 412Q344 412 351 405Q358 398 358 387Q358 376 351 369Q344 362 333 362Q322 362 315 369Q308 376 308 387Q308 398 315 405Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "delete" (Cupertino Icons). */
internal val ViewerDeleteIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerDeleteIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M407 445Q405 468 391.5 481.5Q378 495 355 495H158Q135 495 121 481.5Q107 468 105 445L91 132H69Q53 132 53 116Q53 109 57.5 104Q62 99 69 99H162V67Q162 44 176.5 30.5Q191 17 216 17H296Q321 17 335.5 30.5Q350 44 350 67V99H443Q450 99 454.5 104Q459 109 459 116Q459 132 443 132H422ZM197 69V99H316V69Q316 60 310 54Q304 48 294 48H218Q197 48 197 69ZM161 463H351Q372 463 374 441L388 132H124L139 441Q140 450 146 456.5Q152 463 161 463ZM320 426Q307 426 307 412L314 185Q314 171 326 171Q339 171 339 185L332 412Q332 426 320 426ZM193 426Q180 426 180 412L174 185Q174 171 186 171Q199 171 199 185L205 412Q205 426 193 426ZM269 412Q269 426 256 426Q243 426 243 412V185Q243 171 256 171Q269 171 269 185Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}


/** "doc_on_doc" (Cupertino Icons). */
internal val MenuCopyIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuCopyIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M 119.7 491 Q 62.8 491 62.8 433.2 V 171.5 Q 62.8 113.7 119.7 113.7 H 156.4 V 78.8 Q 156.4 21 213.3 21 H 289.5 Q 318.9 21 337.2 39.4 L 430.9 134.8 Q 449.2 154.1 449.2 186.2 V 340.5 Q 449.2 398.3 392.3 398.3 H 356.5 V 433.2 Q 356.5 491 299.6 491 Z M 356.5 283.5 V 368.9 H 390.5 Q 419.9 368.9 419.9 340.5 V 178.9 H 324.4 Q 293.2 178.9 293.2 147.7 V 50.4 H 215.2 Q 185.8 50.4 185.8 79.8 V 113.7 H 190.4 Q 219.7 113.7 236.3 131.2 L 338.2 234.9 Q 356.5 254.2 356.5 283.5 Z M 329 152.3 H 413.4 L 319.8 56.8 V 143.1 Q 319.8 152.3 329 152.3 Z M 121.5 461.6 H 296.8 Q 326.2 461.6 326.2 432.2 V 285.4 H 220.7 Q 185.8 285.4 185.8 250.5 V 143.1 H 121.5 Q 92.1 143.1 92.1 171.5 V 432.2 Q 92.1 461.6 121.5 461.6 Z M 224.3 256.9 H 320.7 L 214.2 148.6 V 246.8 Q 214.2 256.9 224.3 256.9 Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "plus_square_on_square" (Cupertino Icons). */
internal val MenuDuplicateIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuDuplicateIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M 88 384 Q 21 384 21 317 V 92 Q 21 25 88 25 H 317 Q 384 25 384 92 V 126 H 424 Q 491 126 491 193 V 420 Q 491 487 424 487 H 195 Q 128 487 128 420 V 384 Z M 89 349 H 128 V 193 Q 128 126 195 126 H 350 V 94 Q 350 60 317 60 H 89 Q 55 60 55 94 V 315 Q 55 349 89 349 Z M 196 452 H 424 Q 457 452 457 419 V 194 Q 457 161 424 161 H 196 Q 163 161 163 194 V 418 Q 163 452 196 452 Z M 294 379 V 323 H 238 Q 231 323 226 318 Q 221 313 221 306 Q 221 299 226 294 Q 231 289 238 289 H 294 V 234 Q 294 217 310 217 Q 326 217 326 234 V 289 H 381 Q 388 289 393.5 294 Q 399 299 399 306 Q 399 313 393.5 318 Q 388 323 381 323 H 326 V 379 Q 326 396 310 396 Q 294 396 294 379 Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "eye_slash" (Cupertino Icons). */
internal val MenuHideIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuHideIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M 388.2 407 104.5 123.4 Q 100.9 119.7 100.9 114.2 Q 100.9 109.6 105 105.5 Q 109.1 101.3 113.7 101.3 Q 119.2 101.3 122.9 105 L 406.5 387.7 Q 410.2 391.4 410.2 397.8 Q 410.2 403.3 406.1 407 Q 402 410.7 397.4 410.7 Q 391.9 410.7 388.2 407 Z M 256 114.2 Q 305.6 114.2 351.5 131.6 Q 397.4 149.1 426.7 173.4 Q 456.1 197.7 473.6 221.6 Q 491 245.4 491 259.2 Q 491 275.7 467.1 305.6 Q 443.3 335.4 405.6 360.2 L 384.5 339.1 Q 417.6 318.9 439.6 294.6 Q 461.6 270.2 461.6 259.2 Q 461.6 251 445.1 232.1 Q 428.6 213.3 402.4 192.7 Q 376.3 172 336.3 156.4 Q 296.4 140.8 256 140.8 Q 227.5 140.8 197.2 150 L 175.2 127.9 Q 216.5 114.2 256 114.2 Z M 256 405.2 Q 207.3 405.2 161.4 387.3 Q 115.6 369.4 86.2 345 Q 56.8 320.7 38.9 296.8 Q 21 273 21 259.2 Q 21 242.7 46.2 212.4 Q 71.5 182.1 111 157.3 L 132.1 178.4 Q 98.1 199.5 74.2 224.3 Q 50.4 249.1 50.4 259.2 Q 50.4 268.4 66.9 287.7 Q 83.4 306.9 109.6 327.6 Q 135.7 348.3 175.7 363.4 Q 215.6 378.5 256 378.5 Q 288.1 378.5 320.3 368.5 L 342.3 390.5 Q 300.1 405.2 256 405.2 Z M 343.2 296.8 218.4 172.9 Q 238.6 164.7 256 164.7 Q 295.5 164.7 323.5 192.2 Q 351.5 219.7 351.5 259.2 Q 351.5 280.3 343.2 296.8 Z M 256 354.7 Q 216.5 354.7 188.5 326.2 Q 160.5 297.8 160.5 259.2 Q 160.5 238.1 170.6 217.9 L 297.3 344.6 Q 277.1 354.7 256 354.7 Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "rectangle_stack_badge_plus" (Cupertino Icons). */
internal val MenuAddIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuAddIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M 176.1 58.6 Q 178 34.8 202.8 34.8 H 388.2 Q 413 34.8 414.8 58.6 Z M 140.3 109.1 Q 144.9 83.4 168.8 83.4 H 421.2 Q 446 83.4 450.6 109.1 Z M 433.2 138.5 Q 491 138.5 491 195.4 V 389.1 Q 491 446 433.2 446 H 213.8 Q 223 431.3 226.6 416.6 H 433.2 Q 461.6 416.6 461.6 388.2 V 197.2 Q 461.6 167.9 433.2 167.9 H 156.9 Q 128.4 167.9 128.4 197.2 V 267 Q 123.8 266.1 113.7 266.1 Q 103.6 266.1 99 267 V 195.4 Q 99 138.5 156.9 138.5 Z M 113.7 291.8 Q 152.3 291.8 179.3 318.9 Q 206.4 346 206.4 384.5 Q 206.4 422.2 178.9 449.7 Q 151.4 477.2 113.7 477.2 Q 76.1 477.2 48.5 450.2 Q 21 423.1 21 384.5 Q 21 346 48.5 318.9 Q 76.1 291.8 113.7 291.8 Z M 125.6 433.2 V 395.5 H 160.5 Q 171.5 395.5 171.5 384.5 Q 171.5 373.5 160.5 373.5 H 125.6 V 334.9 Q 125.6 323.9 113.7 323.9 Q 101.8 323.9 101.8 334.9 V 373.5 H 66.9 Q 55.9 373.5 55.9 384.5 Q 55.9 395.5 66.9 395.5 H 101.8 V 433.2 Q 101.8 445.1 113.7 445.1 Q 125.6 445.1 125.6 433.2 Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "play_fill" (Cupertino Icons). */
internal val ViewerPlayIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerPlayIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M 79.4 491 Q 45.7 491 45.7 452 V 60 Q 45.7 21 79.4 21 Q 92.4 21 110.6 31.4 L 435.2 218.3 Q 466.3 235.2 466.3 256 Q 466.3 276.8 435.2 293.7 L 110.6 480.6 Q 92.4 491 79.4 491 Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "pause_fill" (Cupertino Icons). */
internal val ViewerPauseIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerPauseIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M 119 491 Q 80.1 491 80.1 452.1 V 59.9 Q 80.1 21 119 21 H 183.5 Q 222.4 21 222.4 59.9 V 452.1 Q 222.4 491 183.5 491 Z M 327.2 491 Q 289.6 491 289.6 452.1 V 59.9 Q 289.6 21 327.2 21 H 393 Q 431.9 21 431.9 59.9 V 452.1 Q 431.9 491 393 491 Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "clear" (an X). */
internal val ViewerClearIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerClearIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M92 393 229 256 92 119Q79 106 92 92Q105 78 119 92L256 229L393 92Q406 78 420 92Q434 105 420 119L283 256L420 393Q433 406 420 420Q406 434 393 420L256 283L119 420Q106 432 92 420Q78 407 92 393Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "check mark". */
internal val ViewerCheckIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerCheckIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M211.5 439Q198.5 439 188.5 427L77.5 285Q71.5 278 71.5 269Q71.5 249 92.5 249Q103.5 249 110.5 260L210.5 390L402.5 84Q409.5 73 421.5 73Q440.5 73 440.5 92Q440.5 100 435.5 108L232.5 427Q225.5 439 211.5 439Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "info_circle_fill": the info icon with a solid disc. */
internal val ViewerInfoFillIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerInfoFillIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M256.5 475Q166.5 475 102 410.5Q37.5 346 37.5 256Q37.5 166 101.5 101.5Q165.5 37 255.5 37Q344.5 37 409.5 102Q474.5 167 474.5 256Q474.5 346 410 410.5Q345.5 475 256.5 475ZM226.5 152Q226.5 163 234.5 171.5Q242.5 180 254.5 180Q266.5 180 274 172Q281.5 164 281.5 152Q281.5 140 274 132Q266.5 124 254.5 124Q242.5 124 234.5 132Q226.5 140 226.5 152ZM218.5 374H305.5Q321.5 374 321.5 359Q321.5 353 317 348.5Q312.5 344 305.5 344H279.5V235Q279.5 216 262.5 216H221.5Q206.5 216 206.5 230Q206.5 246 221.5 246H245.5V344H218.5Q211.5 344 207 348.5Q202.5 353 202.5 359Q202.5 374 218.5 374Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

internal val ViewerMoonStarsIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerMoonStarsIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M286.5 136Q281.5 136 281.5 132Q276.5 104 271.5 98.5Q266.5 93 238.5 88Q234.5 88 234.5 84Q234.5 80 238.5 80Q265.5 75 271 69.5Q276.5 64 281.5 36Q281.5 32 286.5 32Q290.5 32 290.5 36Q295.5 63 301.5 69Q307.5 75 334.5 80Q338.5 80 338.5 84Q338.5 88 334.5 88Q307.5 93 301.5 99Q295.5 105 290.5 132Q290.5 136 286.5 136ZM388.5 281Q381.5 281 381.5 275Q376.5 232 367 223Q357.5 214 312.5 206Q306.5 204 306.5 199Q306.5 192 312.5 191Q357.5 183 366.5 174.5Q375.5 166 381.5 123Q381.5 116 388.5 116Q396.5 116 396.5 123Q401.5 166 410.5 174.5Q419.5 183 464.5 191Q471.5 193 471.5 199Q471.5 204 463.5 206Q418.5 214 410 222.5Q401.5 231 396.5 274Q396.5 281 388.5 281ZM227.5 480Q145.5 480 93 427.5Q40.5 375 40.5 296Q40.5 236 71 188Q101.5 140 151.5 120Q166.5 114 172.5 122Q178.5 128 172.5 143Q161.5 165 161.5 208Q161.5 279 204 320.5Q246.5 362 318.5 362Q352.5 362 379.5 352Q391.5 347 397.5 353Q404.5 360 398.5 374Q376.5 424 331.5 452Q286.5 480 227.5 480ZM228.5 448Q312.5 448 356.5 388Q341.5 393 310.5 393Q229.5 393 179.5 344.5Q129.5 296 129.5 217Q129.5 183 137.5 161Q73.5 209 73.5 293Q73.5 360 117 404Q160.5 448 228.5 448Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

internal val ViewerVideoBadgeIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerVideoBadgeIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M110 201V311Q110 318 115.5 323.5Q121 329 128 329H274Q281 329 286.5 323.5Q292 318 292 311V201Q292 194 286.5 188.5Q281 183 274 183H128Q121 183 115.5 188.5Q110 194 110 201ZM110 146H292Q307 146 318 157Q329 168 329 183V329Q329 344 318 355Q307 366 292 366H110Q95 366 84 355Q73 344 73 329V183Q73 168 84 157Q95 146 110 146ZM375 237V275Q375 279 378 282L396 297Q403 303 409 295Q411 291 411 290V222Q411 213 402 213Q400 213 396 215L378 230Q375 233 375 237ZM354 214 409 170Q424 159 435 173Q439 177 439 184V328Q439 335 433.5 340.5Q428 346 420 346Q413 346 409 342L354 298Q347 293 347 284V228Q347 219 354 214Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "doc_text_viewfinder": the text-recognition button. */
internal val ViewerTextScanIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerTextScanIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M436.6 169.3V113.7Q436.6 75.9 400 75.9H342.2Q322.1 75.9 322.1 57Q322.1 37 342.2 37H400Q474.4 37 474.4 111.5V169.3Q474.4 189.3 455.5 189.3Q436.6 189.3 436.6 169.3ZM37.6 169.3V111.5Q37.6 37 112 37H171Q189.9 37 189.9 57Q189.9 75.9 171 75.9H113.1Q75.4 75.9 75.4 113.7V169.3Q75.4 189.3 56.5 189.3Q37.6 189.3 37.6 169.3ZM157.6 390.5Q132 390.5 132 366.1V145.9Q132 121.5 157.6 121.5H349.9Q375.5 121.5 375.5 145.9V366.1Q375.5 390.5 349.9 390.5ZM171 359.4H336.6Q344.4 359.4 344.4 351.6V160.4Q344.4 152.6 336.6 152.6H171Q163.2 152.6 163.2 160.4V351.6Q163.2 359.4 171 359.4ZM204.3 214.9Q191 214.9 191 201.5Q191 188.2 204.3 188.2H303.2Q316.6 188.2 316.6 201.5Q316.6 214.9 303.2 214.9ZM204.3 266Q191 266 191 252.7Q191 239.3 204.3 239.3H257.7Q269.9 239.3 269.9 252.7Q269.9 266 257.7 266ZM112 475Q37.6 475 37.6 400.5V342.7Q37.6 322.7 56.5 322.7Q75.4 322.7 75.4 342.7V398.3Q75.4 436.1 113.1 436.1H171Q189.9 436.1 189.9 455Q189.9 475 171 475ZM342.2 475Q322.1 475 322.1 455Q322.1 436.1 342.2 436.1H400Q436.6 436.1 436.6 398.3V342.7Q436.6 322.7 455.5 322.7Q474.4 322.7 474.4 342.7V400.5Q474.4 475 400 475Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "chevron_right". */
internal val ViewerChevronIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerChevronIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M148.7 425.6Q148.7 420.5 154.9 412.3L314.2 256L154.9 99.7Q148.7 91.5 148.7 85.4Q148.7 77.2 154.9 71.6Q161 66 169.2 66Q177.3 66 183.5 72.1L356.1 241.7Q363.3 248.8 363.3 256Q363.3 263.2 356.1 270.3L183.5 439.9Q177.3 446 169.2 446Q161 446 154.9 439.9Q148.7 433.7 148.7 425.6Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "location_fill". */
internal val ViewerLocationFillIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerLocationFillIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M53.9 258Q37.4 242.6 55.8 224.2Q62.6 217.4 78 210.7L420.4 52.1Q444.6 39.5 458.1 53Q472.6 67.5 460.1 91.7L301.4 434.1Q294.7 449.5 287.9 456.3Q269.5 474.7 254.1 458.2Q244.4 448.6 244.4 429.2L243.4 272.6Q243.4 270.6 242.5 269.7Q241.5 268.7 239.6 268.7L82.9 267.7Q62.6 267.7 53.9 258Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}


/** "motion_play" (Motion Photo): a ring with a play triangle; the triangle is the Material Symbols one. */
internal val ViewerMotionPlayIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerMotionPlayIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = addPathNodes("M10.775 15.475l4.6-3.05q.225-.15.225-.425t-.225-.425l-4.6-3.05q-.25-.175-.513-.038T10 8.926v6.15q0 .3.263.438t.512-.038Z"),
            fill = SolidColor(Color.Black)
        )
        addPath(
            pathData = addPathNodes("M12 2A10 10 0 1 0 12 22A10 10 0 1 0 12 2ZM12 4A8 8 0 1 1 12 20A8 8 0 1 1 12 4Z"),
            fill = SolidColor(Color.Black),
            pathFillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
        )
    }.build()
}


/** The Live Photo mark: a dashed outer ring, a ring and a dot. */
internal val ViewerLiveIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerLiveIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Dashed outer ring: 12 short curved bars
        val ro = 10.8
        val ri = 9.4
        fun pt(r: Double, deg: Double): String {
            val a = Math.toRadians(deg)
            return "${"%.3f".format(java.util.Locale.US, 12.0 + r * Math.cos(a))} ${"%.3f".format(java.util.Locale.US, 12.0 + r * Math.sin(a))}"
        }
        val d = StringBuilder()
        for (i in 0 until 12) {
            val a0 = i * 30.0 + 5.0
            val a1 = i * 30.0 + 25.0
            val am = (a0 + a1) / 2
            d.append("M").append(pt(ro, a0))
                .append(" L").append(pt(ro, am)).append(" L").append(pt(ro, a1))
                .append(" L").append(pt(ri, a1)).append(" L").append(pt(ri, am)).append(" L").append(pt(ri, a0)).append("Z")
        }
        addPath(pathData = addPathNodes(d.toString()), fill = SolidColor(Color.Black))
        // Middle ring
        addPath(
            pathData = addPathNodes("M12 5.2A6.8 6.8 0 1 0 12 18.8A6.8 6.8 0 1 0 12 5.2ZM12 6.6A5.4 5.4 0 1 1 12 17.4A5.4 5.4 0 1 1 12 6.6Z"),
            fill = SolidColor(Color.Black),
            pathFillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
        )
        // Dot
        addPath(pathData = addPathNodes("M12 9.6A2.4 2.4 0 1 0 12 14.4A2.4 2.4 0 1 0 12 9.6Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** "doc_on_doc" from Cupertino Icons. */
internal val ViewerCopyDocIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerCopyDocIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M107.5 512Q45.5 512 45.5 449V164Q45.5 101 107.5 101H147.5V63Q147.5 0 209.5 0H292.5Q324.5 0 344.5 20L446.5 124Q466.5 145 466.5 180V348Q466.5 411 404.5 411H365.5V449Q365.5 512 303.5 512ZM365.5 286V379H402.5Q434.5 379 434.5 348V172H330.5Q296.5 172 296.5 138V32H211.5Q179.5 32 179.5 64V101H184.5Q216.5 101 234.5 120L345.5 233Q365.5 254 365.5 286ZM335.5 143H427.5L325.5 39V133Q325.5 143 335.5 143ZM109.5 480H300.5Q332.5 480 332.5 448V288H217.5Q179.5 288 179.5 250V133H109.5Q77.5 133 77.5 164V448Q77.5 480 109.5 480ZM221.5 257H326.5L210.5 139V246Q210.5 257 221.5 257Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "device_phone_portrait" from Cupertino Icons. */
internal val ViewerPhoneIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerPhoneIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M165 91V448Q165 457 174 457H338Q347 457 347 448V91Q347 82 338 82H174Q165 82 165 91ZM165 18H347Q362 18 373 29Q384 40 384 55V457Q384 472 373 483Q362 494 347 494H165Q150 494 139 483Q128 472 128 457V55Q128 40 139 29Q150 18 165 18ZM242 46Q238 46 238 50Q238 55 242 55H288Q293 55 293 50Q293 46 288 46ZM229 50Q229 46 224 46Q219 46 219 50Q219 55 224 55Q229 55 229 50ZM210 421H302Q311 421 311 430Q311 439 302 439H210Q201 439 201 430Q201 421 210 421Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** A pen (rename): drawn by hand to look like the iOS "pen" symbol. */
internal val ViewerPenIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerPenIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M338 64L448 174L196 426L70 442L86 316ZM338 104L118 330L110 406L184 398L408 174Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}


/** "doc_on_doc_fill" (Cupertino Icons). */
internal val MenuCopyFillIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuCopyFillIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M381.3 398.3V289Q381.3 249.6 352.8 221.1L248.2 116.5Q219.7 88 180.3 88H156.4V78.8Q156.4 21 213.3 21H309.7V132.1Q309.7 162.4 340 162.4H449.2V340.5Q449.2 398.3 392.3 398.3ZM343.7 139.4Q332.7 139.4 332.7 128.4V30.2Q340 31.1 350.1 41.2L429 122Q439.1 132.1 440.1 139.4ZM119.7 491Q62.8 491 62.8 433.2V171.5Q62.8 113.7 119.7 113.7H187.6V248.7Q187.6 284.5 222.5 284.5H356.5V433.2Q356.5 491 298.7 491ZM221.6 258.8Q212.4 258.8 212.4 249.6V122.9Q222.5 125.6 235.3 138.5L330.8 236.7Q344.6 250.5 346.4 258.8Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "plus_square_fill_on_square_fill" (Cupertino Icons). */
internal val MenuDuplicateFillIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuDuplicateFillIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M99 189V384H88Q21 384 21 317V92Q21 25 88 25H317Q384 25 384 92V97H192Q99 97 99 189ZM195 487Q128 487 128 420V193Q128 126 195 126H424Q491 126 491 193V420Q491 487 424 487ZM310 403Q318 403 323 397.5Q328 392 328 384V325H386Q394 325 400 319.5Q406 314 406 306Q406 299 400 293.5Q394 288 386 288H328V229Q328 221 322.5 215.5Q317 210 310 210Q303 210 298 215.5Q293 221 293 229V288H232Q225 288 219 293.5Q213 299 213 306Q213 314 219 319.5Q225 325 232 325H293V384Q293 403 310 403Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** "eye_slash_fill" (Cupertino Icons). */
internal val MenuHideFillIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuHideFillIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 512f,
        viewportHeight = 512f
    ).apply {
        addPath(
            pathData = addPathNodes("M390 408.4 103.6 122Q99.9 118.3 99.9 112.8Q99.9 108.2 104.5 104.1Q109.1 99.9 113.7 99.9Q119.2 99.9 122.9 103.6L408.4 389.1Q412.1 392.8 412.1 399.2Q412.1 404.7 407.9 408.4Q403.8 412.1 399.2 412.1Q393.7 412.1 390 408.4ZM405.6 359.7 343.2 296.4Q351.5 279.9 351.5 259.7Q351.5 220.2 323.9 192.7Q296.4 165.1 256 165.1Q236.7 165.1 219.3 172.5L175.2 127.5Q213.8 114.6 256 114.6Q305.6 114.6 351.5 132.1Q397.4 149.5 426.7 173.8Q456.1 198.2 473.6 222Q491 245.9 491 259.7Q491 276.2 467.1 305.6Q443.3 334.9 405.6 359.7ZM256 405.6Q207.3 405.6 161.4 387.7Q115.6 369.8 86.2 345.5Q56.8 321.2 38.9 297.3Q21 273.4 21 259.7Q21 243.1 46.2 212.9Q71.5 182.6 111 157.8L170.6 217.4Q160.5 237.6 160.5 259.7Q160.5 299.1 188.5 327.1Q216.5 355.1 256 355.1Q278 355.1 298.2 345L343.2 390Q298.2 405.6 256 405.6ZM310.2 256V263.3L249.6 202.8Q250.5 202.8 252.8 202.3Q255.1 201.8 256 201.8Q278.9 201.8 294.6 217.4Q310.2 233.1 310.2 256ZM201.8 256V248.7L263.3 310.2H256Q233.1 310.2 217.4 294.6Q201.8 278.9 201.8 256Z"),
            fill = SolidColor(Color.Black)
        )
    }.build()
}

/** A video camera in outline, for "save as video". */
internal val MenuVideoIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuVideoIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = addPathNodes("M4.5 6H13.5Q16 6 16 8.5V15.5Q16 18 13.5 18H4.5Q2 18 2 15.5V8.5Q2 6 4.5 6ZM16 10.5L22 7V17L16 13.5"),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.7f,
            strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
            strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round
        )
    }.build()
}

/** Cupertino Icons "heart". */
internal val UtilHeartIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilHeartIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M43 189Q43 132 78 95.5Q113 59 165 59Q225 59 256 107Q287 59 347 59Q399 59 434 95.5Q469 132 469 189Q469 321 271 447Q263 453 256 453Q250 453 240 447Q43 322 43 189ZM77 189Q77 245 126.5 304.5Q176 364 251 414Q253 416 256 416Q258 416 260 414Q335 364 384.5 304.5Q434 245 434 189Q434 147 409.5 120.5Q385 94 347 94Q303 94 270 140Q262 151 256 151Q248 151 241 140Q210 94 164 94Q126 94 101.5 120.5Q77 147 77 189Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "eye_slash". */
internal val UtilHiddenIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilHiddenIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M400 420.5 91 111.5Q87 107.5 87 101.5Q87 96.5 91.5 92Q96 87.5 101 87.5Q107 87.5 111 91.5L420 399.5Q424 403.5 424 410.5Q424 416.5 419.5 420.5Q415 424.5 410 424.5Q404 424.5 400 420.5ZM256 101.5Q310 101.5 360 120.5Q410 139.5 442 166Q474 192.5 493 218.5Q512 244.5 512 259.5Q512 277.5 486 310Q460 342.5 419 369.5L396 346.5Q432 324.5 456 298Q480 271.5 480 259.5Q480 250.5 462 230Q444 209.5 415.5 187Q387 164.5 343.5 147.5Q300 130.5 256 130.5Q225 130.5 192 140.5L168 116.5Q213 101.5 256 101.5ZM256 418.5Q203 418.5 153 399Q103 379.5 71 353Q39 326.5 19.5 300.5Q0 274.5 0 259.5Q0 241.5 27.5 208.5Q55 175.5 98 148.5L121 171.5Q84 194.5 58 221.5Q32 248.5 32 259.5Q32 269.5 50 290.5Q68 311.5 96.5 334Q125 356.5 168.5 373Q212 389.5 256 389.5Q291 389.5 326 378.5L350 402.5Q304 418.5 256 418.5ZM351 300.5 215 165.5Q237 156.5 256 156.5Q299 156.5 329.5 186.5Q360 216.5 360 259.5Q360 282.5 351 300.5ZM256 363.5Q213 363.5 182.5 332.5Q152 301.5 152 259.5Q152 236.5 163 214.5L301 352.5Q279 363.5 256 363.5Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "trash". */
internal val UtilTrashIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilTrashIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M407 445Q405 468 391.5 481.5Q378 495 355 495H158Q135 495 121 481.5Q107 468 105 445L91 132H69Q53 132 53 116Q53 109 57.5 104Q62 99 69 99H162V67Q162 44 176.5 30.5Q191 17 216 17H296Q321 17 335.5 30.5Q350 44 350 67V99H443Q450 99 454.5 104Q459 109 459 116Q459 132 443 132H422ZM197 69V99H316V69Q316 60 310 54Q304 48 294 48H218Q197 48 197 69ZM161 463H351Q372 463 374 441L388 132H124L139 441Q140 450 146 456.5Q152 463 161 463ZM320 426Q307 426 307 412L314 185Q314 171 326 171Q339 171 339 185L332 412Q332 426 320 426ZM193 426Q180 426 180 412L174 185Q174 171 186 171Q199 171 199 185L205 412Q205 426 193 426ZM269 412Q269 426 256 426Q243 426 243 412V185Q243 171 256 171Q269 171 269 185Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "square_on_square". */
internal val UtilDuplicateIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilDuplicateIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M88 384Q21 384 21 317V92Q21 25 88 25H317Q384 25 384 92V126H424Q491 126 491 193V420Q491 487 424 487H195Q128 487 128 420V384ZM89 349H128V193Q128 126 195 126H350V94Q350 60 317 60H89Q55 60 55 94V315Q55 349 89 349ZM196 452H424Q457 452 457 419V194Q457 161 424 161H196Q163 161 163 194V418Q163 452 196 452Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "person_crop_square". */
internal val UtilByMeIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilByMeIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M125.5 453Q58.5 453 58.5 387V125Q58.5 59 125.5 59H385.5Q453.5 59 453.5 125V387Q453.5 453 385.5 453ZM255.5 327Q311.5 327 351.5 350Q391.5 373 409.5 410Q418.5 401 418.5 385V127Q418.5 93 385.5 93H126.5Q93.5 93 93.5 127V385Q93.5 402 102.5 411Q120.5 374 161 350.5Q201.5 327 255.5 327ZM255.5 292Q224.5 291 203.5 268Q182.5 245 182.5 211Q182.5 179 203.5 156Q224.5 133 255.5 133Q286.5 133 308 156Q329.5 179 329.5 211Q329.5 245 308 268.5Q286.5 292 255.5 292Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "doc_plaintext". */
internal val UtilReceiptIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilReceiptIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M142 486Q76 486 76 419V94Q76 26 142 26H370Q436 26 436 94V419Q436 486 370 486ZM144 451H368Q402 451 402 418V94Q402 61 368 61H144Q110 61 110 94V418Q110 451 144 451ZM175 150Q162 150 162 137Q162 124 175 124H338Q351 124 351 137Q351 150 338 150ZM175 225Q162 225 162 212Q162 199 175 199H338Q351 199 351 212Q351 225 338 225ZM175 300Q162 300 162 287Q162 274 175 274H252Q265 274 265 287Q265 300 252 300Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "pencil". */
internal val UtilPencilIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilPencilIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M396.5 153.9 358.5 115.9 380.5 94.9Q398.5 78.9 412.5 92.9L419.5 99.9Q435.5 115.9 418.5 132.9ZM143.5 405.9 94.5 424.9Q90.5 426.9 87 423.4Q83.5 419.9 85.5 415.9L106.5 367.9L340.5 133.9L377.5 171.9Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "qrcode". */
internal val UtilQrIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilQrIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M314.5 238Q273.5 238 273.5 196V101Q273.5 59 314.5 59H412.5Q453.5 59 453.5 101V196Q453.5 238 412.5 238ZM99.5 238Q58.5 238 58.5 196V101Q58.5 59 99.5 59H197.5Q238.5 59 238.5 101V196Q238.5 238 197.5 238ZM99.5 208H196.5Q207.5 208 207.5 196V101Q207.5 89 196.5 89H99.5Q88.5 89 88.5 101V196Q88.5 208 99.5 208ZM314.5 208H411.5Q422.5 208 422.5 196V101Q422.5 89 411.5 89H314.5Q303.5 89 303.5 101V196Q303.5 208 314.5 208ZM129.5 171Q125.5 171 125.5 166V131Q125.5 126 129.5 126H166.5Q170.5 126 170.5 131V166Q170.5 171 166.5 171ZM346.5 171Q342.5 171 342.5 166V131Q342.5 126 346.5 126H382.5Q387.5 126 387.5 131V166Q387.5 171 382.5 171ZM99.5 453Q58.5 453 58.5 411V315Q58.5 274 99.5 274H197.5Q238.5 274 238.5 315V411Q238.5 453 197.5 453ZM288.5 329Q283.5 329 283.5 324V289Q283.5 284 288.5 284H324.5Q329.5 284 329.5 289V324Q329.5 329 324.5 329ZM401.5 329Q397.5 329 397.5 324V289Q397.5 284 401.5 284H438.5Q442.5 284 442.5 289V324Q442.5 329 438.5 329ZM99.5 423H196.5Q207.5 423 207.5 411V316Q207.5 304 196.5 304H99.5Q88.5 304 88.5 316V411Q88.5 423 99.5 423ZM129.5 386Q125.5 386 125.5 381V346Q125.5 341 129.5 341H166.5Q170.5 341 170.5 346V381Q170.5 386 166.5 386ZM345.5 386Q341.5 386 341.5 381V346Q341.5 341 345.5 341H382.5Q386.5 341 386.5 346V381Q386.5 386 382.5 386ZM288.5 443Q283.5 443 283.5 438V402Q283.5 398 288.5 398H324.5Q329.5 398 329.5 402V438Q329.5 443 324.5 443ZM401.5 443Q397.5 443 397.5 438V402Q397.5 398 401.5 398H438.5Q442.5 398 442.5 402V438Q442.5 443 438.5 443Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "square_arrow_down_on_square". */
internal val UtilSavedIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilSavedIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M207 294Q201 294 196 289L129 225Q125 221 125 215Q125 201 139 201Q145 201 150 206L179 237L193 251L191 222V15Q191 9 196 4.5Q201 0 207 0Q213 0 218 4.5Q223 9 223 15V222L221 251L235 237L264 206Q269 201 275 201Q289 201 289 215Q289 221 285 225L219 289Q214 294 207 294ZM95 423Q33 423 33 362V160Q33 99 95 99H151V131H95Q65 131 65 162V361Q65 392 95 392H319Q349 392 349 361V162Q349 131 319 131H263V99H319Q381 99 381 160V186H418Q479 186 479 247V451Q479 512 418 512H211Q150 512 150 451V423ZM212 480H417Q447 480 447 450V248Q447 218 417 218H381V362Q381 423 319 423H181V450Q181 480 212 480Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "eye". */
internal val UtilViewedIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilViewedIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M256 416.5Q204 416.5 154 397Q104 377.5 71.5 350.5Q39 323.5 19.5 297Q0 270.5 0 255.5Q0 240.5 19.5 214.5Q39 188.5 71.5 161.5Q104 134.5 154 115Q204 95.5 256 95.5Q356 95.5 434 156.5Q512 217.5 512 255.5Q512 270.5 492.5 296.5Q473 322.5 441 350Q409 377.5 359 397Q309 416.5 256 416.5ZM479 255.5Q479 246.5 461 225.5Q443 204.5 414.5 181.5Q386 158.5 342.5 141.5Q299 124.5 256 124.5Q213 124.5 169.5 141.5Q126 158.5 97.5 181.5Q69 204.5 51 225.5Q33 246.5 33 255.5Q33 270.5 62 300.5Q91 330.5 145.5 358.5Q200 386.5 256 386.5Q312 386.5 366.5 358.5Q421 330.5 450 300.5Q479 270.5 479 255.5ZM256 360.5Q212 360.5 181.5 329.5Q151 298.5 151 255.5Q151 211.5 181.5 181Q212 150.5 256 150.5Q300 150.5 330.5 181Q361 211.5 361 255.5Q361 298.5 330 329.5Q299 360.5 256 360.5ZM231.5 280Q242 290.5 256 290.5Q270 290.5 280.5 280Q291 269.5 291 255.5Q291 241.5 280.5 231Q270 220.5 256 220.5Q242 220.5 231.5 231Q221 241.5 221 255.5Q221 269.5 231.5 280Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "slider_horizontal_3". */
internal val UtilEditedIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilEditedIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M333 177Q296 177 284 143H57Q40 143 40 125Q40 108 57 108H284Q296 74 333 74Q369 74 381 108H455Q462 108 467 113Q472 118 472 125Q472 132 467 137.5Q462 143 455 143H381Q369 177 333 177ZM315 143Q322 150 333 150Q344 150 351 143Q358 136 358 125Q358 114 351 107Q344 100 333 100Q322 100 315 107Q308 114 308 125Q308 136 315 143ZM56 239H133Q145 205 181 205Q218 205 230 239H454Q472 239 472 256Q472 273 454 273H230Q218 308 181 308Q165 308 151.5 298Q138 288 133 273H56Q40 273 40 256Q40 239 56 239ZM163 273.5Q170 281 181 281Q192 281 199 273.5Q206 266 206 256Q206 246 199 238.5Q192 231 181 231Q170 231 163 238.5Q156 246 156 256Q156 266 163 273.5ZM333 438Q296 438 284 404H57Q40 404 40 387Q40 370 57 370H284Q296 336 333 336Q369 336 381 370H455Q462 370 467 375Q472 380 472 387Q472 394 467 399Q462 404 455 404H381Q369 438 333 438ZM315 405Q322 412 333 412Q344 412 351 405Q358 398 358 387Q358 376 351 369Q344 362 333 362Q322 362 315 369Q308 376 308 387Q308 398 315 405Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "square_arrow_up". */
internal val UtilSharedIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilSharedIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M239 313V93L241 61L226 77L194 111Q189 116 182 116Q166 116 166 101Q166 95 171 90L244 20Q250 14 256 14Q263 14 269 20L341 90Q346 95 346 101Q346 116 330 116Q324 116 319 111L286 77L272 61L273 93V313Q273 320 268 325Q263 330 256 330Q249 330 244 325Q239 320 239 313ZM133 498Q66 498 66 431V220Q66 154 133 154H193V188H134Q100 188 100 222V430Q100 463 134 463H379Q412 463 412 430V222Q412 188 379 188H320V154H379Q446 154 446 220V431Q446 498 379 498Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "doc_text". */
internal val UtilDocIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilDocIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M142 486Q76 486 76 419V94Q76 26 142 26H244Q278 26 298 47L416 167Q436 188 436 224V419Q436 486 370 486ZM144 451H368Q402 451 402 418V226H280Q239 226 239 185V61H144Q110 61 110 94V418Q110 451 144 451ZM284 193H395L272 67V181Q272 193 284 193ZM335 284Q348 284 348 298Q348 311 335 311H172Q159 311 159 298Q159 284 172 284ZM335 359Q348 359 348 373Q348 386 335 386H172Q159 386 159 373Q159 359 172 359Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "square_arrow_down". */
internal val UtilImportIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilImportIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M256 346Q249 346 244 341L171 271Q166 266 166 259Q166 244 182 244Q188 244 194 250L226 284L241 299L239 267V41Q239 34 244 29.5Q249 25 256 25Q263 25 268 29.5Q273 34 273 41V267L272 299L286 284L319 250Q325 244 330 244Q346 244 346 259Q346 266 341 271L269 341Q264 346 256 346ZM133 487Q66 487 66 421V200Q66 133 133 133H195V168H134Q100 168 100 202V419Q100 453 134 453H379Q412 453 412 419V202Q412 168 379 168H317V133H379Q446 133 446 200V421Q446 487 379 487Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "map". */
internal val UtilMapIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilMapIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M327 472Q317 472 303 465L184 399L75 458Q66 463 57 463Q33 463 33 438V142Q33 120 52 110L163 46Q173 40 185 40Q198 40 207 46L323 118L437 54Q446 49 455 49Q479 49 479 74V371Q479 392 460 402L348 466Q339 472 327 472ZM71 419 72 418H73L170 365V83Q169 84 168 84.5Q167 85 165.5 85.5Q164 86 163 87L75 138Q68 142 68 150V416Q68 419 71 419ZM307 426V149L212 91Q211 91 208.5 89.5Q206 88 205 87V368L298 421Q299 422 302 423.5Q305 425 307 426ZM342 429Q344 428 347 426.5Q350 425 351 424L437 374Q444 370 444 362V97Q444 93 441 93Q439 93 438 94L342 147Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "lock_fill". */
internal val UtilLockIcon: ImageVector by lazy {
    ImageVector.Builder(name = "UtilLockIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M370 169V220Q405 225 405 265V428Q405 473 362 473H150Q107 473 107 428V265Q107 225 141 221V169Q141 106 174.5 72.5Q208 39 256 39Q304 39 337 72.5Q370 106 370 169ZM176 164V220H336V164Q336 121 313.5 96.5Q291 72 256 72Q221 72 198.5 96.5Q176 121 176 164Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "squares_below_rectangle". */
internal val MenuGridFeatureIcon: ImageVector by lazy {
    ImageVector.Builder(name = "MenuGridFeatureIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M73.5 339Q7.5 339 7.5 274V129Q7.5 64 73.5 64H437.5Q504.5 64 504.5 129V274Q504.5 339 437.5 339ZM74.5 305H437.5Q469.5 305 469.5 272V131Q469.5 98 437.5 98H74.5Q41.5 98 41.5 131V272Q41.5 305 74.5 305ZM28.5 448Q17.5 448 17.5 437V392Q17.5 381 28.5 381H74.5Q85.5 381 85.5 392V437Q85.5 448 74.5 448ZM131.5 448Q119.5 448 119.5 437V392Q119.5 381 131.5 381H176.5Q187.5 381 187.5 392V437Q187.5 448 176.5 448ZM233.5 448Q221.5 448 221.5 437V392Q221.5 381 233.5 381H278.5Q289.5 381 289.5 392V437Q289.5 448 278.5 448ZM335.5 448Q324.5 448 324.5 437V392Q324.5 381 335.5 381H380.5Q391.5 381 391.5 392V437Q391.5 448 380.5 448ZM437.5 448Q426.5 448 426.5 437V392Q426.5 381 437.5 381H483.5Q494.5 381 494.5 392V437Q494.5 448 483.5 448Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "circle_grid_3x3_fill". */
internal val MenuGrid3Icon: ImageVector by lazy {
    ImageVector.Builder(name = "MenuGrid3Icon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M300 154Q282 172 256 172Q230 172 212 154Q194 136 194 111Q194 86 212.5 67.5Q231 49 256 49Q281 49 299.5 67.5Q318 86 318 111Q318 136 300 154ZM412 172Q386 172 368 154Q350 136 350 111Q350 86 368.5 67.5Q387 49 412 49Q437 49 455 67Q473 85 473 111Q473 136 455 154Q437 172 412 172ZM101 49Q126 49 144 67Q162 85 162 111Q162 136 144.5 154Q127 172 101 172Q75 172 57 154Q39 136 39 111Q39 86 57 67.5Q75 49 101 49ZM299.5 300Q281 318 256 318Q231 318 212.5 300Q194 282 194 256Q194 230 212.5 212Q231 194 256 194Q281 194 299.5 212Q318 230 318 256Q318 282 299.5 300ZM101 318Q75 318 57 300Q39 282 39 256Q39 230 57 212Q75 194 101 194Q126 194 144 212Q162 230 162 256Q162 282 144 300Q126 318 101 318ZM455 300Q437 318 412 318Q387 318 368.5 300Q350 282 350 256Q350 230 368.5 212Q387 194 412 194Q437 194 455 212Q473 230 473 256Q473 282 455 300ZM101 463Q75 463 57 444.5Q39 426 39 401Q39 376 57 358Q75 340 101 340Q127 340 144.5 358Q162 376 162 401Q162 427 144 445Q126 463 101 463ZM299.5 444.5Q281 463 256 463Q231 463 212.5 444.5Q194 426 194 401Q194 376 212 358Q230 340 256 340Q282 340 300 358Q318 376 318 401Q318 426 299.5 444.5ZM412 340Q437 340 455 358Q473 376 473 401Q473 427 455 445Q437 463 412 463Q387 463 368.5 444.5Q350 426 350 401Q350 376 368 358Q386 340 412 340Z"), fill = SolidColor(Color.Black))
    }.build()
}

/** Cupertino Icons "square_grid_2x2_fill". */
internal val MenuGrid2Icon: ImageVector by lazy {
    ImageVector.Builder(name = "MenuGrid2Icon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 512f, viewportHeight = 512f).apply {
        addPath(pathData = addPathNodes("M314.5 238Q273.5 238 273.5 196V101Q273.5 59 314.5 59H412.5Q453.5 59 453.5 101V196Q453.5 238 412.5 238ZM99.5 238Q58.5 238 58.5 196V101Q58.5 59 99.5 59H197.5Q238.5 59 238.5 101V196Q238.5 238 197.5 238ZM99.5 453Q58.5 453 58.5 411V315Q58.5 274 99.5 274H197.5Q238.5 274 238.5 315V411Q238.5 453 197.5 453ZM314.5 453Q273.5 453 273.5 411V315Q273.5 274 314.5 274H412.5Q453.5 274 453.5 315V411Q453.5 453 412.5 453Z"), fill = SolidColor(Color.Black))
    }.build()
}
