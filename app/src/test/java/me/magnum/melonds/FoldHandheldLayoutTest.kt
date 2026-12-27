package me.magnum.melonds

import me.magnum.melonds.domain.model.Rect
import me.magnum.melonds.domain.model.layout.Insets
import me.magnum.melonds.domain.model.layout.LayoutComponent
import me.magnum.melonds.domain.model.layout.ScreenFold
import me.magnum.melonds.domain.model.ui.Orientation
import me.magnum.melonds.impl.layout.FoldHandheldLayout
import org.junit.Assert.*
import org.junit.Test

class FoldHandheldLayoutTest {
    @Test fun flatAndTabletopKeepScreensAndButtonsSeparate() {
        for ((w, h) in listOf(2208 to 2076, 2076 to 2208, 1600 to 1800, 1800 to 1600)) {
            for (folds in listOf(emptyList(), listOf(ScreenFold(Orientation.LANDSCAPE, ScreenFold.FoldType.GAP, Rect(0, h / 2 - 10, w, 20))))) {
                val layout = requireNotNull(FoldHandheldLayout.create(w, h, Insets(20, 30, 20, 30), folds, 700f, 700f))
                val items = requireNotNull(layout.components)
                assertEquals(12, items.size)
                for (item in items) {
                    val r = item.rect
                    assertTrue(r.width > 0 && r.height > 0 && r.x >= 20 && r.y >= 30 && r.right <= w - 20 && r.bottom <= h - 30)
                    for (other in items.filter { it != item }) {
                        val b = other.rect
                        assertTrue("overlap: ${item.component} and ${other.component}", r.right <= b.x || b.right <= r.x || r.bottom <= b.y || b.bottom <= r.y)
                    }
                    if (item.component == LayoutComponent.TOP_SCREEN) assertTrue(r.bottom <= h / 2)
                    else assertTrue(r.y >= h / 2)
                }
            }
        }
    }

    @Test fun outerScreenAndVerticalFoldUseUpstreamLayout() {
        assertNull(FoldHandheldLayout.create(1080, 2400, Insets.Zero, emptyList(), 390f, 860f))
        assertNull(FoldHandheldLayout.create(1800, 1600, Insets.Zero, listOf(ScreenFold(Orientation.PORTRAIT, ScreenFold.FoldType.GAP, Rect(900, 0, 10, 1600))), 700f, 700f))
    }
}
