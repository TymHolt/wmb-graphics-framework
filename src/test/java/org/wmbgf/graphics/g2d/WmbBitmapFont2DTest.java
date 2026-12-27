package org.wmbgf.graphics.g2d;

import org.bfg.backend.awt.AwtBitmapAtlas;
import org.bfg.generate.BitmapFont;
import org.bfg.generate.GlyphInfo;
import org.bfg.generate.GlyphRange;
import org.junit.jupiter.api.Test;
import org.wmbgf.graphics.WmbTextureBuilder;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertThrows;

class WmbBitmapFont2DTest {

    @Test
    void rejectsNullBitmapFont() {
        assertThrows(NullPointerException.class, () -> new WmbBitmapFont2D(null));
        assertThrows(NullPointerException.class, () -> new WmbBitmapFont2D(null, WmbTextureBuilder.Filter.LINEAR));
    }

    @Test
    void rejectsNonInvertedAtlasYAxis() {
        final BitmapFont<AwtBitmapAtlas> bitmapFont = createBitmapFont(false);

        assertThrows(IllegalArgumentException.class, () -> new WmbBitmapFont2D(bitmapFont));
        assertThrows(IllegalArgumentException.class,
                () -> new WmbBitmapFont2D(bitmapFont, WmbTextureBuilder.Filter.LINEAR));
    }

    @Test
    void rejectsNullTextureFilter() {
        final BitmapFont<AwtBitmapAtlas> bitmapFont = createBitmapFont(true);

        assertThrows(NullPointerException.class, () -> new WmbBitmapFont2D(bitmapFont, null));
    }

    private static BitmapFont<AwtBitmapAtlas> createBitmapFont(boolean invertedYAxis) {
        final AwtBitmapAtlas atlas = new AwtBitmapAtlas(new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB));
        final GlyphInfo glyphInfo = new GlyphInfo('A', 0, invertedYAxis ? 2 : 0, 1, 1,
                0.0f, invertedYAxis ? 1.0f : 0.0f, 0.5f, 0.5f);

        return new BitmapFont<>(atlas, new GlyphInfo[] {glyphInfo}, new GlyphRange('A', 'A'),
                0, 1, 0, 1, 1, invertedYAxis);
    }
}
