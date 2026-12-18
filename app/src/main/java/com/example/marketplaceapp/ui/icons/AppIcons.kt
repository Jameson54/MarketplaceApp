package com.example.marketplaceapp.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.example.marketplaceapp.data.model.PropertyCategories

/**
 * Собственный набор минималистичных векторных иконок (24x24, stroke 1.9dp)
 * без использования эмодзи.
 */
object AppIcons {

    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.9f,
        block: PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = block
        )
    }.build()

    val Home: ImageVector by lazy {
        strokeIcon("Home") {
            moveTo(3f, 10.5f)
            lineTo(12f, 3.5f)
            lineTo(21f, 10.5f)
            moveTo(5.5f, 9.5f)
            verticalLineTo(20f)
            horizontalLineTo(18.5f)
            verticalLineTo(9.5f)
            moveTo(9.5f, 20f)
            verticalLineTo(14f)
            horizontalLineTo(14.5f)
            verticalLineTo(20f)
        }
    }

    val Catalog: ImageVector by lazy {
        strokeIcon("Catalog") {
            moveTo(4f, 4f); horizontalLineTo(10f); verticalLineTo(10f); horizontalLineTo(4f); close()
            moveTo(14f, 4f); horizontalLineTo(20f); verticalLineTo(10f); horizontalLineTo(14f); close()
            moveTo(4f, 14f); horizontalLineTo(10f); verticalLineTo(20f); horizontalLineTo(4f); close()
            moveTo(14f, 14f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(14f); close()
        }
    }

    val Add: ImageVector by lazy {
        strokeIcon("Add") {
            moveTo(12f, 5f); verticalLineTo(19f)
            moveTo(5f, 12f); horizontalLineTo(19f)
        }
    }

    val Chat: ImageVector by lazy {
        strokeIcon("Chat") {
            moveTo(4f, 6f)
            curveTo(4f, 4.9f, 4.9f, 4f, 6f, 4f)
            horizontalLineTo(18f)
            curveTo(19.1f, 4f, 20f, 4.9f, 20f, 6f)
            verticalLineTo(15f)
            curveTo(20f, 16.1f, 19.1f, 17f, 18f, 17f)
            horizontalLineTo(9f)
            lineTo(4f, 20.5f)
            close()
        }
    }

    val Profile: ImageVector by lazy {
        strokeIcon("Profile") {
            moveTo(12f, 11.5f)
            arcTo(3.75f, 3.75f, 0f, true, true, 12f, 4f)
            arcTo(3.75f, 3.75f, 0f, true, true, 12f, 11.5f)
            moveTo(4.5f, 20f)
            curveTo(4.5f, 16.5f, 7.8f, 14.5f, 12f, 14.5f)
            curveTo(16.2f, 14.5f, 19.5f, 16.5f, 19.5f, 20f)
        }
    }

    val ArrowBack: ImageVector by lazy {
        strokeIcon("ArrowBack") {
            moveTo(15f, 5f)
            lineTo(8f, 12f)
            lineTo(15f, 19f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight") {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            moveTo(20f, 11f)
            arcTo(8f, 8f, 0f, true, false, 18.2f, 16.8f)
            moveTo(20f, 4.5f)
            verticalLineTo(11f)
            horizontalLineTo(13.5f)
        }
    }

    val Send: ImageVector by lazy {
        strokeIcon("Send") {
            moveTo(21f, 3.5f)
            lineTo(10.5f, 14f)
            moveTo(21f, 3.5f)
            lineTo(14.5f, 20.5f)
            lineTo(10.5f, 14f)
            lineTo(3.5f, 10f)
            close()
        }
    }

    val Delete: ImageVector by lazy {
        strokeIcon("Delete") {
            moveTo(4f, 7f); horizontalLineTo(20f)
            moveTo(9f, 7f); verticalLineTo(4.5f); horizontalLineTo(15f); verticalLineTo(7f)
            moveTo(6.5f, 7f); lineTo(7.5f, 20f); horizontalLineTo(16.5f); lineTo(17.5f, 7f)
            moveTo(10f, 11f); verticalLineTo(16.5f)
            moveTo(14f, 11f); verticalLineTo(16.5f)
        }
    }

    val Edit: ImageVector by lazy {
        strokeIcon("Edit") {
            moveTo(4f, 20f); lineTo(8.5f, 19f); lineTo(19.5f, 8f); lineTo(16f, 4.5f); lineTo(5f, 15.5f); close()
            moveTo(13.5f, 7f); lineTo(17f, 10.5f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            moveTo(4f, 7f); horizontalLineTo(20f)
            moveTo(4f, 17f); horizontalLineTo(20f)
            moveTo(9f, 4.5f); verticalLineTo(9.5f)
            moveTo(15f, 14.5f); verticalLineTo(19.5f)
        }
    }

    val Logout: ImageVector by lazy {
        strokeIcon("Logout") {
            moveTo(10f, 4f); horizontalLineTo(5f); verticalLineTo(20f); horizontalLineTo(10f)
            moveTo(15f, 8f); lineTo(19.5f, 12f); lineTo(15f, 16f)
            moveTo(9f, 12f); horizontalLineTo(19.5f)
        }
    }

    val Lock: ImageVector by lazy {
        strokeIcon("Lock") {
            moveTo(5.5f, 11f); horizontalLineTo(18.5f); verticalLineTo(20f); horizontalLineTo(5.5f); close()
            moveTo(8f, 11f); verticalLineTo(7.5f)
            arcTo(4f, 4f, 0f, true, true, 16f, 7.5f)
            verticalLineTo(11f)
        }
    }

    val Shield: ImageVector by lazy {
        strokeIcon("Shield") {
            moveTo(12f, 3f)
            lineTo(19.5f, 6f)
            verticalLineTo(12f)
            curveTo(19.5f, 16.5f, 16.2f, 19.6f, 12f, 21f)
            curveTo(7.8f, 19.6f, 4.5f, 16.5f, 4.5f, 12f)
            verticalLineTo(6f)
            close()
        }
    }

    val Server: ImageVector by lazy {
        strokeIcon("Server") {
            moveTo(4f, 5f); horizontalLineTo(20f); verticalLineTo(10f); horizontalLineTo(4f); close()
            moveTo(4f, 14f); horizontalLineTo(20f); verticalLineTo(19f); horizontalLineTo(4f); close()
            moveTo(7.5f, 7.5f); horizontalLineTo(7.6f)
            moveTo(7.5f, 16.5f); horizontalLineTo(7.6f)
        }
    }

    val Phone: ImageVector by lazy {
        strokeIcon("Phone") {
            moveTo(7f, 3.5f); horizontalLineTo(17f); verticalLineTo(20.5f); horizontalLineTo(7f); close()
            moveTo(11f, 17.5f); horizontalLineTo(13f)
        }
    }

    val Link: ImageVector by lazy {
        strokeIcon("Link") {
            moveTo(10f, 14f); lineTo(14f, 10f)
            moveTo(8.5f, 17f); lineTo(6.5f, 19f)
            arcTo(3.5f, 3.5f, 0f, true, true, 5f, 12.5f)
            lineTo(7f, 10.5f)
            moveTo(15.5f, 7f); lineTo(17.5f, 5f)
            arcTo(3.5f, 3.5f, 0f, true, true, 19f, 11.5f)
            lineTo(17f, 13.5f)
        }
    }

    val Gamepad: ImageVector by lazy {
        strokeIcon("Gamepad") {
            moveTo(6f, 9f); horizontalLineTo(18f)
            curveTo(19.8f, 9f, 21f, 10.5f, 20.8f, 12.5f)
            lineTo(20f, 17f)
            curveTo(19.7f, 18.5f, 18.2f, 19f, 17f, 18f)
            lineTo(15f, 16f); horizontalLineTo(9f); lineTo(7f, 18f)
            curveTo(5.8f, 19f, 4.3f, 18.5f, 4f, 17f)
            lineTo(3.2f, 12.5f)
            curveTo(3f, 10.5f, 4.2f, 9f, 6f, 9f)
            close()
            moveTo(8f, 12f); verticalLineTo(14f)
            moveTo(7f, 13f); horizontalLineTo(9f)
            moveTo(15.5f, 12.5f); horizontalLineTo(15.6f)
            moveTo(17.5f, 13.5f); horizontalLineTo(17.6f)
        }
    }

    val Camera: ImageVector by lazy {
        strokeIcon("Camera") {
            moveTo(4f, 8f); horizontalLineTo(7.5f); lineTo(9f, 5.5f); horizontalLineTo(15f); lineTo(16.5f, 8f); horizontalLineTo(20f)
            verticalLineTo(19f); horizontalLineTo(4f); close()
            moveTo(12f, 16f)
            arcTo(2.7f, 2.7f, 0f, true, true, 12f, 10.6f)
            arcTo(2.7f, 2.7f, 0f, true, true, 12f, 16f)
        }
    }

    val Image: ImageVector by lazy {
        strokeIcon("Image") {
            moveTo(4f, 5f); horizontalLineTo(20f); verticalLineTo(19f); horizontalLineTo(4f); close()
            moveTo(4f, 16f); lineTo(9.5f, 11f); lineTo(14f, 15f); lineTo(16.5f, 12.5f); lineTo(20f, 16f)
            moveTo(9f, 9f); horizontalLineTo(9.1f)
        }
    }

    val Video: ImageVector by lazy {
        strokeIcon("Video") {
            moveTo(3.5f, 7f); horizontalLineTo(15.5f); verticalLineTo(17f); horizontalLineTo(3.5f); close()
            moveTo(15.5f, 10.5f); lineTo(20.5f, 7.5f); verticalLineTo(16.5f); lineTo(15.5f, 13.5f)
        }
    }

    val Eye: ImageVector by lazy {
        strokeIcon("Eye") {
            moveTo(2.5f, 12f)
            curveTo(4.8f, 7.8f, 8.2f, 6f, 12f, 6f)
            curveTo(15.8f, 6f, 19.2f, 7.8f, 21.5f, 12f)
            curveTo(19.2f, 16.2f, 15.8f, 18f, 12f, 18f)
            curveTo(8.2f, 18f, 4.8f, 16.2f, 2.5f, 12f)
            close()
            moveTo(12f, 14.3f)
            arcTo(2.3f, 2.3f, 0f, true, true, 12f, 9.7f)
            arcTo(2.3f, 2.3f, 0f, true, true, 12f, 14.3f)
        }
    }

    val Clock: ImageVector by lazy {
        strokeIcon("Clock") {
            moveTo(12f, 20.5f)
            arcTo(8.5f, 8.5f, 0f, true, true, 12f, 3.5f)
            arcTo(8.5f, 8.5f, 0f, true, true, 12f, 20.5f)
            moveTo(12f, 7.5f); verticalLineTo(12f); lineTo(15f, 14f)
        }
    }

    val WifiOff: ImageVector by lazy {
        strokeIcon("WifiOff") {
            moveTo(3f, 3f); lineTo(21f, 21f)
            moveTo(8.5f, 16.5f); curveTo(10.5f, 14.8f, 13.5f, 14.8f, 15.5f, 16.5f)
            moveTo(5.5f, 13f); curveTo(7f, 11.7f, 8.8f, 11f, 10.6f, 10.8f)
            moveTo(15.5f, 11.4f); curveTo(16.7f, 11.8f, 17.7f, 12.3f, 18.5f, 13f)
            moveTo(12f, 19.5f); horizontalLineTo(12.1f)
        }
    }

    val Alert: ImageVector by lazy {
        strokeIcon("Alert") {
            moveTo(12f, 20.5f)
            arcTo(8.5f, 8.5f, 0f, true, true, 12f, 3.5f)
            arcTo(8.5f, 8.5f, 0f, true, true, 12f, 20.5f)
            moveTo(12f, 8f); verticalLineTo(13f)
            moveTo(12f, 16.2f); horizontalLineTo(12.1f)
        }
    }

    val Storefront: ImageVector by lazy {
        strokeIcon("Storefront") {
            moveTo(4f, 9f); lineTo(5.5f, 4.5f); horizontalLineTo(18.5f); lineTo(20f, 9f)
            moveTo(4f, 9f); verticalLineTo(10.5f)
            curveTo(4f, 11.8f, 5.1f, 12.5f, 6.2f, 12.5f)
            curveTo(7.4f, 12.5f, 8.5f, 11.7f, 9f, 10.5f)
            curveTo(9.5f, 11.7f, 10.6f, 12.5f, 12f, 12.5f)
            curveTo(13.4f, 12.5f, 14.5f, 11.7f, 15f, 10.5f)
            curveTo(15.5f, 11.7f, 16.6f, 12.5f, 17.8f, 12.5f)
            curveTo(18.9f, 12.5f, 20f, 11.8f, 20f, 10.5f)
            verticalLineTo(9f)
            moveTo(5.5f, 12.5f); verticalLineTo(19.5f); horizontalLineTo(18.5f); verticalLineTo(12.5f)
        }
    }

    // Иконки категорий недвижимости
    val CategoryHouse: ImageVector get() = Home

    val CategoryGarden: ImageVector by lazy {
        strokeIcon("CategoryGarden") {
            moveTo(5f, 19f)
            curveTo(5f, 11f, 11f, 5f, 19.5f, 4.5f)
            curveTo(19f, 13f, 13f, 19f, 5f, 19f)
            close()
            moveTo(5f, 19f); lineTo(12.5f, 11.5f)
        }
    }

    val CategoryApartment: ImageVector by lazy {
        strokeIcon("CategoryApartment") {
            moveTo(5f, 20f); verticalLineTo(4.5f); horizontalLineTo(15f); verticalLineTo(20f)
            moveTo(15f, 10f); horizontalLineTo(19.5f); verticalLineTo(20f)
            moveTo(3.5f, 20f); horizontalLineTo(20.5f)
            moveTo(8.5f, 8f); horizontalLineTo(11.5f)
            moveTo(8.5f, 12f); horizontalLineTo(11.5f)
            moveTo(8.5f, 16f); horizontalLineTo(11.5f)
        }
    }

    val CategoryGarage: ImageVector by lazy {
        strokeIcon("CategoryGarage") {
            moveTo(3.5f, 10f); lineTo(12f, 4.5f); lineTo(20.5f, 10f)
            moveTo(5f, 9.5f); verticalLineTo(19.5f); horizontalLineTo(19f); verticalLineTo(9.5f)
            moveTo(8f, 19.5f); verticalLineTo(13f); horizontalLineTo(16f); verticalLineTo(19.5f)
            moveTo(8f, 16f); horizontalLineTo(16f)
        }
    }

    val CategoryBusiness: ImageVector by lazy {
        strokeIcon("CategoryBusiness") {
            moveTo(4f, 8f); horizontalLineTo(20f); verticalLineTo(19f); horizontalLineTo(4f); close()
            moveTo(9f, 8f); verticalLineTo(5.5f); horizontalLineTo(15f); verticalLineTo(8f)
            moveTo(4f, 13f); horizontalLineTo(20f)
        }
    }

    fun forCategory(key: String): ImageVector = when (key) {
        PropertyCategories.HOUSE -> CategoryHouse
        PropertyCategories.GARDEN -> CategoryGarden
        PropertyCategories.APARTMENT -> CategoryApartment
        PropertyCategories.GARAGE -> CategoryGarage
        PropertyCategories.BUSINESS -> CategoryBusiness
        else -> Storefront
    }
}
