package org.wmbgf.graphics.g2d;

import org.bfg.generate.GlyphInfo;
import org.bfg.render.BitmapTextRenderUtil;
import org.lwjgl.opengl.GL30;
import org.wmbgf.graphics.*;
import org.wmbgf.utils.StreamLoader;

import java.io.IOException;
import java.util.Objects;

/**
 * A basic renderer for 2D quads with different rendering options. Rendering coordinates are measured in framebuffer
 * pixels from the top-left corner, with the Y-axis increasing downwards.
 */
public final class WmbRenderer2D {

    private final IWmbAllocatedMesh quadMesh;
    private final QuadShader quadShader;
    private final BitmapTextRenderUtil textRenderUtil;

    /**
     * Create a rendering instance for rendering 2D quads and text. Uses {@code '?'} as the replacement character
     * for missing glyphs. Allocates the needed resources.
     */
    public WmbRenderer2D() {
        this('?');
    }

    /**
     * Create a rendering instance for rendering 2D quads and text. Allocates the needed resources.
     *
     * @param replacement The replacement character for missing glyphs or {@code null} to skip them. Missing glyphs
     *                    are also skipped if the replacement character is not contained in the font.
     */
    public WmbRenderer2D(Character replacement) {
        this.textRenderUtil = new BitmapTextRenderUtil(replacement, this::drawGlyph);
        this.quadMesh = buildQuadMesh();
        try {
            this.quadShader = new QuadShader();
        } catch (Exception exception) {
            this.quadMesh.dispose();
            throw exception;
        }
    }

    /**
     * Dispose allocated resources of the renderer.
     */
    public void dispose() {
        this.quadMesh.dispose();
        this.quadShader.shader.dispose();
    }

    /**
     * Make the OpenGL state ready for 2D rendering.
     *
     * @param framebufferSize The framebuffer size that is the rendering target.
     */
    public void prepare(ISize2D framebufferSize) {
        prepare(framebufferSize.getWidth(), framebufferSize.getHeight());
    }

    /**
     * Make the OpenGL state ready for 2D rendering.
     *
     * @param framebufferWidth  The framebuffer width that is the rendering target.
     * @param framebufferHeight The framebuffer height that is the rendering target.
     */
    public void prepare(int framebufferWidth, int framebufferHeight) {
        GL30.glViewport(0, 0, framebufferWidth, framebufferHeight);

        // Bind resources
        GL30.glBindVertexArray(this.quadMesh.getId());
        GL30.glUseProgram(this.quadShader.shader.getId());
        GL30.glActiveTexture(GL30.GL_TEXTURE0);
        this.quadShader.setTextureSlot(0);
        this.quadShader.setFramebufferSize(framebufferWidth, framebufferHeight);

        // OpenGL settings
        GL30.glDisable(GL30.GL_DEPTH_TEST);
        GL30.glBlendFunc(GL30.GL_SRC_ALPHA, GL30.GL_ONE_MINUS_SRC_ALPHA);
        GL30.glEnable(GL30.GL_BLEND);
    }

    /**
     * Render a quad with the given bounds and color. The renderer needs to be prepared before calling this using
     * {@link #prepare(int, int)}. Bounds orientation is from the top-left corner.
     *
     * @param x      The x coordinate of the quad bounds in pixels.
     * @param y      The y coordinate of the quad bounds in pixels.
     * @param width  The width of the quad bounds in pixels.
     * @param height The height of the quad bounds in pixels.
     * @param r      Red component of the quad color.
     * @param g      Green component of the quad color.
     * @param b      Blue component of the quad color.
     * @param a      Alpha component of the quad color.
     */
    public void render(float x, float y, float width, float height, float r, float g, float b, float a) {
        this.quadShader.setBounds(x, y, width, height);
        this.quadShader.setRenderMode(RenderMode.COLORED);
        this.quadShader.setColor(r, g, b, a);
        GLUtils.issueElementsDrawCall(this.quadMesh.getVertexCount());
    }

    /**
     * Render a quad with the given bounds and texture. The renderer needs to be prepared before calling this using
     * {@link #prepare(int, int)}. Bounds orientation is from the top-left corner.
     *
     * @param x       The x coordinate of the quad bounds in pixels.
     * @param y       The y coordinate of the quad bounds in pixels.
     * @param width   The width of the quad bounds in pixels.
     * @param height  The height of the quad bounds in pixels.
     * @param texture The texture to fill the quad with.
     */
    public void render(float x, float y, float width, float height, IWmbAllocatedTexture texture) {
        this.quadShader.setBounds(x, y, width, height);
        this.quadShader.setTextureBounds(0.0f, 0.0f, 1.0f, 1.0f);
        this.quadShader.setRenderMode(RenderMode.TEXTURED);
        GL30.glBindTexture(GL30.GL_TEXTURE_2D, texture.getId());
        GLUtils.issueElementsDrawCall(this.quadMesh.getVertexCount());
    }

    /**
     * Render a quad with the given bounds, color and texture. The renderer needs to be prepared before calling this
     * using {@link #prepare(int, int)}. Bounds orientation is from the top-left corner. The texture and color are mixed
     * by multiplication.
     *
     * @param x       The x coordinate of the quad bounds in pixels.
     * @param y       The y coordinate of the quad bounds in pixels.
     * @param width   The width of the quad bounds in pixels.
     * @param height  The height of the quad bounds in pixels.
     * @param texture The texture to fill the quad with.
     * @param r       Red component of the quad color.
     * @param g       Green component of the quad color.
     * @param b       Blue component of the quad color.
     * @param a       Alpha component of the quad color.
     */
    public void render(float x, float y, float width, float height, IWmbAllocatedTexture texture, float r, float g,
                       float b, float a) {
        this.quadShader.setBounds(x, y, width, height);
        this.quadShader.setTextureBounds(0.0f, 0.0f, 1.0f, 1.0f);
        this.quadShader.setRenderMode(RenderMode.MIXED);
        this.quadShader.setColor(r, g, b, a);
        GL30.glBindTexture(GL30.GL_TEXTURE_2D, texture.getId());
        GLUtils.issueElementsDrawCall(this.quadMesh.getVertexCount());
    }

    /**
     * Render text using the given bitmap font and color, including line breaks and missing glyph handling. The
     * renderer needs to be prepared before calling this using {@link #prepare(int, int)}. The text origin is in the
     * top-left corner.
     *
     * @param font  The allocated bitmap font, must not be {@code null}.
     * @param text  The text to render, must not be {@code null}.
     * @param x     The starting x coordinate in pixels.
     * @param y     The starting y coordinate in pixels.
     * @param scale The scale factor for the glyph sizes and positioning.
     * @param r     Red component of the text color.
     * @param g     Green component of the text color.
     * @param b     Blue component of the text color.
     * @param a     Alpha component of the text color.
     */
    public void renderText(WmbBitmapFont2D font, String text, float x, float y, float scale, float r, float g,
                           float b, float a) {
        Objects.requireNonNull(text);
        this.quadShader.setRenderMode(RenderMode.ALPHA_MASKED);
        this.quadShader.setColor(r, g, b, a);
        GL30.glBindTexture(GL30.GL_TEXTURE_2D, font.getTexture().getId());
        this.textRenderUtil.render(font.getBitmapFont(), text, x, y, scale);
    }

    /**
     * Calculate the text width using the same layout and replacement character as
     * {@link #renderText(WmbBitmapFont2D, String, float, float, float, float, float, float, float)}.
     * The renderer does not need to be prepared.
     *
     * @param font  The allocated bitmap font, must not be {@code null}.
     * @param text  The text to measure, must not be {@code null}.
     * @param scale The scale factor for the glyph sizes and positioning.
     * @return The scaled text width in pixels.
     */
    public float getTextWidth(WmbBitmapFont2D font, String text, float scale) {
        return this.textRenderUtil.getTextWidth(font.getBitmapFont(), text, scale);
    }

    /**
     * Calculate the text height using the same layout as
     * {@link #renderText(WmbBitmapFont2D, String, float, float, float, float, float, float, float)}.
     * The renderer does not need to be prepared.
     *
     * @param font  The allocated bitmap font, must not be {@code null}.
     * @param text  The text to measure, must not be {@code null}.
     * @param scale The scale factor for the glyph sizes and positioning.
     * @return The scaled text height in pixels.
     */
    public float getTextHeight(WmbBitmapFont2D font, String text, float scale) {
        return this.textRenderUtil.getTextHeight(font.getBitmapFont(), text, scale);
    }

    private void drawGlyph(GlyphInfo glyphInfo, float x, float y, float width, float height) {
        // Glyphs use an inverted atlas Y-axis. Use the lower-left corner as the texture bounds origin.
        this.quadShader.setTextureBounds(glyphInfo.u, glyphInfo.v - glyphInfo.vHeight, glyphInfo.uWidth,
                glyphInfo.vHeight);
        this.quadShader.setBounds(x, y, width, height);
        GLUtils.issueElementsDrawCall(this.quadMesh.getVertexCount());
    }

    /**
     * Remove renderer resources from OpenGL state.
     */
    public void finish() {
        GL30.glBindVertexArray(0);
        GL30.glUseProgram(0);
        GL30.glBindTexture(GL30.GL_TEXTURE_2D, 0);
    }

    private static IWmbAllocatedMesh buildQuadMesh() {
        final WmbMeshBuilder2D meshBuilder = new WmbMeshBuilder2D(WmbPrimitiveType.TRIANGLE);

        meshBuilder.addVertex(0.0f, 0.0f);
        meshBuilder.addVertex(0.0f, 1.0f);
        meshBuilder.addVertex(1.0f, 1.0f);

        meshBuilder.addVertex(1.0f, 1.0f);
        meshBuilder.addVertex(1.0f, 0.0f);
        meshBuilder.addVertex(0.0f, 0.0f);

        return meshBuilder.allocate(false);
    }

    private enum RenderMode {
        // IDs must match the render mode definitions in the fragment shader.
        COLORED(0),
        TEXTURED(1),
        MIXED(2),
        ALPHA_MASKED(3);

        private final int id;

        RenderMode(int id) {
            this.id = id;
        }
    }

    private static class QuadShader {

        private static final String VS_CLASS_PATH = "/shaders/quad_renderer_2d_vs.glsl";
        private static final String FS_CLASS_PATH = "/shaders/quad_renderer_2d_fs.glsl";

        private final IWmbAllocatedShader shader;
        private final int framebufferSizeUL;
        private final int boundsUL;
        private final int textureBoundsUL;
        private final int colorUL;
        private final int textureUL;
        private final int renderModeUL;

        QuadShader() {
            final WmbShaderBuilder shaderBuilder = new WmbShaderBuilder();

            try {
                shaderBuilder.appendVertexShader(StreamLoader.loadResourceToString(VS_CLASS_PATH));
                shaderBuilder.appendFragmentShader(StreamLoader.loadResourceToString(FS_CLASS_PATH));
            } catch (IOException exception) {
                throw new RuntimeException(exception);
            }

            this.shader = shaderBuilder.allocate();

            try {
                this.framebufferSizeUL = this.shader.getUniformLocation("uFramebufferSize");
                this.boundsUL = this.shader.getUniformLocation("uBounds");
                this.textureBoundsUL = this.shader.getUniformLocation("uTextureBounds");
                this.colorUL = this.shader.getUniformLocation("uColor");
                this.textureUL = this.shader.getUniformLocation("uTexture");
                this.renderModeUL = this.shader.getUniformLocation("uRenderMode");
            } catch (Exception exception) {
                this.shader.dispose();
                throw exception;
            }
        }

        void setFramebufferSize(int width, int height) {
            GL30.glUniform2f(this.framebufferSizeUL, width, height);
        }

        void setBounds(float x, float y, float width, float height) {
            GL30.glUniform4f(this.boundsUL, x, y, width, height);
        }

        void setTextureBounds(float u, float v, float width, float height) {
            GL30.glUniform4f(this.textureBoundsUL, u, v, width, height);
        }

        void setColor(float red, float green, float blue, float alpha) {
            GL30.glUniform4f(this.colorUL, red, green, blue, alpha);
        }

        void setTextureSlot(int slot) {
            GL30.glUniform1i(this.textureUL, slot);
        }

        void setRenderMode(RenderMode mode) {
            GL30.glUniform1i(this.renderModeUL, mode.id);
        }
    }
}
