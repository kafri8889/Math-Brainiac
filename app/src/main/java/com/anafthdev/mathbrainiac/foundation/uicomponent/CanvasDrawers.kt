package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showSystemUi = true)
@Composable
fun CanvasDrawersPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(128.dp)
            .border(1.dp, Color.Red)
    ) {
        CanvasDrawers(
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@Composable
fun CanvasDrawers(modifier: Modifier = Modifier) {
    val triangle = Triangle(256f, Shape.FILL_MAX_HEIGHT)
    val contentPadding = PaddingValues(vertical = 8.dp)
    Canvas(modifier) {
        val topPadding = contentPadding.calculateTopPadding().toPx()
        val bottomPadding = contentPadding.calculateBottomPadding().toPx()

        val path = Path().apply {

            // Draw triangle
            moveTo(size.width / 2 + triangle.getWidth(size) / 2, 0f + topPadding)
            lineTo(size.width / 2 - triangle.getWidth(size) / 2, triangle.getHeight(size) - bottomPadding)
            lineTo(size.width / 2 + triangle.getWidth(size) / 2, triangle.getHeight(size) - bottomPadding)

            close()

            val rectSize = Size(8.dp.toPx(), 8.dp.toPx())
            addRect(
                rect = Rect(
                    size = rectSize,
                    offset = Offset(
                        x = size.width / 2 + triangle.getWidth(size) / 2 - rectSize.width,
                        y = triangle.getHeight(size) - rectSize.height - bottomPadding
                    )
                )
            )

            close()
        }

        drawPath(
            path = path,
            color =  Color.Black,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

abstract class Shape {

    abstract val width: Float
    abstract val height: Float

    fun getHeight(size: Size): Float = when (height) {
        FILL_MAX_HEIGHT -> size.height
        else -> height
    }

    fun getWidth(size: Size): Float = when (width) {
        FILL_MAX_WIDTH -> size.width
        else -> width
    }

    companion object {
        const val FILL_MAX_HEIGHT = -1f
        const val FILL_MAX_WIDTH = -2f
    }
}

data class Triangle(
    override val width: Float,
    override val height: Float
): Shape()
