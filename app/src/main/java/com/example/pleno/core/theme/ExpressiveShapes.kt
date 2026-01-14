package com.example.pleno.core.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath

/**
 * Utilidades para usar las nuevas formas expresivas de Material 3.
 * 
 * Basado en la librería de formas de Material 3 (BOM 2025.12.01+).
 * Estas formas vienen como RoundedPolygon y se convierten a Compose Shape.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object ExpressiveShapes {

    /**
     * Convierte un RoundedPolygon en un Compose Shape que escala al contenedor.
     */
    fun RoundedPolygon.toShape(): Shape = object : Shape {
        override fun createOutline(
            size: Size,
            layoutDirection: LayoutDirection,
            density: androidx.compose.ui.unit.Density
        ): Outline {
            val path = Path()
            // Escalamos el polígono al tamaño del contenedor
            val matrix = android.graphics.Matrix()
            // Los polígonos de MaterialShapes suelen estar en un rango [-1, 1] o similar, 
            // pero MaterialShapes ya entrega polígonos listos para normalizar.
            // Para simplicidad, usamos el helper de graphics-shapes
            val androidPath = this@toShape.toPath()
            
            // Ajustar el path al tamaño del componente
            val bounds = android.graphics.RectF()
            androidPath.computeBounds(bounds, true)
            matrix.setRectToRect(bounds, android.graphics.RectF(0f, 0f, size.width, size.height), android.graphics.Matrix.ScaleToFit.FILL)
            androidPath.transform(matrix)
            
            return Outline.Generic(androidPath.asComposePath())
        }
    }

    // --- Formas Predefinidas de Material 3 Expressive ---
    
    val Slanted = MaterialShapes.Slanted.toShape()
    val Arch = MaterialShapes.Arch.toShape()
    val Fan = MaterialShapes.Fan.toShape()
    val Semicircle = MaterialShapes.Semicircle.toShape()
    val Pill = MaterialShapes.Pill.toShape()
    val Triangle = MaterialShapes.Triangle.toShape()
    
    // Formas de tipo "Cookie" / "Flower"
    val Cookie4 = MaterialShapes.Cookie4.toShape()
    val Cookie6 = MaterialShapes.Cookie6.toShape()
    val Cookie7 = MaterialShapes.Cookie7.toShape()
    val Cookie9 = MaterialShapes.Cookie9.toShape()
    val Cookie12 = MaterialShapes.Cookie12.toShape()
    
    // Formas de tipo "Burst" / "Boom"
    val Burst = MaterialShapes.Burst.toShape()
    val SoftBurst = MaterialShapes.SoftBurst.toShape()
    val Boom = MaterialShapes.Boom.toShape()
    val SoftBoom = MaterialShapes.SoftBoom.toShape()
    
    // Otras formas especiales
    val Gem = MaterialShapes.Gem.toShape()
    val Sunny = MaterialShapes.Sunny.toShape()
    val VerySunny = MaterialShapes.VerySunny.toShape()
    val Heart = MaterialShapes.Heart.toShape()
    val Clover4 = MaterialShapes.Clover4.toShape()
    val Clover8 = MaterialShapes.Clover8.toShape()
}
