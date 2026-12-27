package me.magnum.melonds.impl.layout

import me.magnum.melonds.domain.model.Rect
import me.magnum.melonds.domain.model.layout.Insets
import me.magnum.melonds.domain.model.layout.LayoutComponent
import me.magnum.melonds.domain.model.layout.PositionedLayoutComponent
import me.magnum.melonds.domain.model.layout.ScreenFold
import me.magnum.melonds.domain.model.layout.ScreenLayout
import me.magnum.melonds.domain.model.ui.Orientation
import kotlin.math.min

/** A two-panel handheld layout. All controls and touch input stay in the lower panel. */
internal object FoldHandheldLayout {
    fun create(width: Int, height: Int, insets: Insets, folds: List<ScreenFold>, widthDp: Float, heightDp: Float): ScreenLayout? {
        val left = insets.left
        val right = width - insets.right
        val top = insets.top
        val bottom = height - insets.bottom
        val w = right - left
        val h = bottom - top
        if (w <= 0 || h <= 0 || widthDp < 400f || heightDp < 400f) return null
        val horizontalFold = folds.firstOrNull { it.orientation == Orientation.LANDSCAPE }
        // On a flat foldable, Android might not report a crease. A square-ish large
        // display is a suitable fallback, but never guess across a reported vertical fold.
        if (horizontalFold == null && (folds.isNotEmpty() || w.toFloat() / h !in 0.75f..1.35f)) return null
        val upperEnd = horizontalFold?.foldBounds?.y ?: height / 2
        val lowerStart = horizontalFold?.foldBounds?.bottom ?: height / 2
        val upperH = upperEnd - top
        val lowerH = bottom - lowerStart
        if (upperH < h / 4 || lowerH < h / 4 || lowerStart < upperEnd) return null

        val margin = (min(w, lowerH) * 0.04f).toInt().coerceAtLeast(1)
        val side = min((w * 0.21f).toInt(), (lowerH * 0.37f).toInt())
        val shoulder = min(side, (lowerH * 0.14f).toInt())
        val utility = min((w * 0.105f).toInt(), (lowerH * 0.14f).toInt())
        val centerW = w - 2 * side - 4 * margin
        val centerH = lowerH - utility - 3 * margin
        if (minOf(side, shoulder, utility, centerW, centerH) <= 0) return null

        fun fit(x: Int, y: Int, availableW: Int, availableH: Int): Rect {
            val sw = min(availableW, availableH * 4 / 3)
            val sh = sw * 3 / 4
            return Rect(x + (availableW - sw) / 2, y + (availableH - sh) / 2, sw, sh)
        }
        val centerX = left + side + 2 * margin
        val centerY = lowerStart + margin
        val leftX = left + margin
        val rightX = right - margin - side
        val controlsY = lowerStart + (lowerH - side) / 2
        val bottomRowY = bottom - margin - utility
        if (controlsY < lowerStart + margin + shoulder || controlsY + side > bottomRowY - margin) return null

        fun place(component: LayoutComponent, rect: Rect) = PositionedLayoutComponent(rect, component)
        fun utilityButton(component: LayoutComponent, x: Int) = place(component, Rect(x, bottomRowY, utility, utility))
        val utilityGap = margin
        val utilityRowW = 4 * utility + 3 * utilityGap
        if (utilityRowW > centerW) return null
        val utilityStart = left + (w - utilityRowW) / 2

        return ScreenLayout(listOf(
            place(LayoutComponent.TOP_SCREEN, fit(left + margin, top + margin, w - 2 * margin, upperH - 2 * margin)),
            place(LayoutComponent.BOTTOM_SCREEN, fit(centerX, centerY, centerW, centerH)),
            place(LayoutComponent.DPAD, Rect(leftX, controlsY, side, side)),
            place(LayoutComponent.BUTTONS, Rect(rightX, controlsY, side, side)),
            place(LayoutComponent.BUTTON_L, Rect(leftX + (side - shoulder) / 2, lowerStart + margin, shoulder, shoulder)),
            place(LayoutComponent.BUTTON_R, Rect(rightX + (side - shoulder) / 2, lowerStart + margin, shoulder, shoulder)),
            utilityButton(LayoutComponent.BUTTON_SELECT, leftX + (side - utility) / 2),
            utilityButton(LayoutComponent.BUTTON_START, rightX + (side - utility) / 2),
            utilityButton(LayoutComponent.BUTTON_HINGE, utilityStart),
            utilityButton(LayoutComponent.BUTTON_TOGGLE_SOFT_INPUT, utilityStart + utility + utilityGap),
            utilityButton(LayoutComponent.BUTTON_MICROPHONE_TOGGLE, utilityStart + 2 * (utility + utilityGap)),
            utilityButton(LayoutComponent.BUTTON_FAST_FORWARD_TOGGLE, utilityStart + 3 * (utility + utilityGap)),
        ))
    }
}
