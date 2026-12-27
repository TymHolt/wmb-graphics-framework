package org.wmbgf.graphics.g2d;

import org.bfg.backend.awt.AwtBitmapAtlas;
import org.bfg.generate.BitmapFont;
import org.wmbgf.graphics.IWmbAllocatedTexture;
import org.wmbgf.graphics.WmbTextureBuilder;

import java.util.Objects;

/**
 * A bitmap font with atlas allocation as a texture on the GPU. Only fonts with an inverted atlas Y-axis are
 * supported, matching the texture orientation used by {@link WmbTextureBuilder}.
 */
public final class WmbBitmapFont2D {

    private final BitmapFont<AwtBitmapAtlas> bitmapFont;
    private final IWmbAllocatedTexture texture;

    /**
     * Allocates the atlas of the given bitmap font using {@link WmbTextureBuilder.Filter#NEAREST}.
     *
     * @param bitmapFont The bitmap font with an inverted atlas Y-axis, must not be {@code null}.
     * @throws IllegalArgumentException If the atlas Y-axis is not inverted.
     */
    public WmbBitmapFont2D(BitmapFont<AwtBitmapAtlas> bitmapFont) {
        this(bitmapFont, WmbTextureBuilder.Filter.NEAREST);
    }

    /**
     * Allocates the atlas of the given bitmap font using the specified texture filter.
     *
     * @param bitmapFont The bitmap font with an inverted atlas Y-axis, must not be {@code null}.
     * @param filter     The texture filter, must not be {@code null}.
     * @throws IllegalArgumentException If the atlas Y-axis is not inverted.
     */
    public WmbBitmapFont2D(BitmapFont<AwtBitmapAtlas> bitmapFont, WmbTextureBuilder.Filter filter) {
        Objects.requireNonNull(bitmapFont);
        if (!bitmapFont.isYAxisInverted())
            throw new IllegalArgumentException("Bitmap font atlas Y-axis must be inverted");
        this.bitmapFont = bitmapFont;

        Objects.requireNonNull(filter);
        final WmbTextureBuilder textureBuilder = new WmbTextureBuilder();
        textureBuilder.setImage(this.bitmapFont.getAtlas().getImage());
        textureBuilder.setFilter(filter);
        this.texture = textureBuilder.allocate();
    }

    /**
     * @return The bitmap font allocated by this object.
     */
    public BitmapFont<AwtBitmapAtlas> getBitmapFont() {
        return this.bitmapFont;
    }

    /**
     * @return The allocated atlas texture.
     */
    public IWmbAllocatedTexture getTexture() {
        return this.texture;
    }

    /**
     * Dispose all allocated data of this object.
     */
    public void dispose() {
        this.texture.dispose();
    }
}
