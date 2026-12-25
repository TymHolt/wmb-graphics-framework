package org.wmbgf.graphics.g2d;

import org.lwjgl.opengl.GL30;
import org.wmbgf.graphics.*;

/**
 * A basic renderer for 2D quads with different rendering options. Rendering coordinates are measured in framebuffer
 * pixels from the top-left corner, with the Y-axis increasing downwards.
 */
public final class WmbRenderer2D {

    private final IWmbAllocatedMesh quadMesh;
    private final QuadShader quadShader;

    /**
     * Create a rendering instance for rendering 2D quads. Allocates the needed resources.
     */
    public WmbRenderer2D() {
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
        this.quadShader.setRenderMode(RenderMode.MIXED);
        this.quadShader.setColor(r, g, b, a);
        GL30.glBindTexture(GL30.GL_TEXTURE_2D, texture.getId());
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
        COLORED(0),
        TEXTURED(1),
        MIXED(2);

        private final int id;

        RenderMode(int id) {
            this.id = id;
        }
    }

    private static class QuadShader {

        private final IWmbAllocatedShader shader;
        private final int framebufferSizeUL;
        private final int boundsUL;
        private final int colorUL;
        private final int textureUL;
        private final int renderModeUL;

        QuadShader() {
            final WmbShaderBuilder shaderBuilder = new WmbShaderBuilder();

            shaderBuilder.appendVertexShaderLn("#version 330 core");
            shaderBuilder.appendVertexShaderLn("layout (location = 0) in vec2 aPosition;");
            shaderBuilder.appendVertexShaderLn("uniform vec2 uFramebufferSize;");
            shaderBuilder.appendVertexShaderLn("uniform vec4 uBounds;");
            shaderBuilder.appendVertexShaderLn("out vec2 pTexturePosition;");
            shaderBuilder.appendVertexShaderLn("void main() {");
            shaderBuilder.appendVertexShaderLn("    vec2 pixelPosition = uBounds.xy + aPosition * uBounds.zw;");
            shaderBuilder.appendVertexShaderLn("    vec2 normalizedPosition = pixelPosition / uFramebufferSize;");
            shaderBuilder.appendVertexShaderLn("    gl_Position = vec4(normalizedPosition.x * 2.0 - 1.0,");
            shaderBuilder.appendVertexShaderLn("        1.0 - normalizedPosition.y * 2.0, 0.0, 1.0);");
            shaderBuilder.appendVertexShaderLn("    pTexturePosition = vec2(aPosition.x, 1.0 - aPosition.y);");
            shaderBuilder.appendVertexShaderLn("}");

            shaderBuilder.appendFragmentShaderLn("#version 330 core");
            shaderBuilder.appendFragmentShaderLn("in vec2 pTexturePosition;");
            shaderBuilder.appendFragmentShaderLn("uniform vec4 uColor;");
            shaderBuilder.appendFragmentShaderLn("uniform sampler2D uTexture;");
            shaderBuilder.appendFragmentShaderLn("uniform int uRenderMode;");
            shaderBuilder.appendFragmentShaderLn("out vec4 oFragColor;");
            shaderBuilder.appendFragmentShaderLn("void main() {");
            shaderBuilder.appendFragmentShaderLn("    switch (uRenderMode) {");
            shaderBuilder.appendFragmentShaderLn("        case " + RenderMode.COLORED.id + ":");
            shaderBuilder.appendFragmentShaderLn("            oFragColor = uColor;");
            shaderBuilder.appendFragmentShaderLn("            break;");
            shaderBuilder.appendFragmentShaderLn("        case " + RenderMode.TEXTURED.id + ":");
            shaderBuilder.appendFragmentShaderLn("            oFragColor = texture(uTexture, pTexturePosition);");
            shaderBuilder.appendFragmentShaderLn("            break;");
            shaderBuilder.appendFragmentShaderLn("        case " + RenderMode.MIXED.id + ":");
            shaderBuilder.appendFragmentShaderLn("            vec4 texColor = texture(uTexture, pTexturePosition);");
            shaderBuilder.appendFragmentShaderLn("            oFragColor = texColor * uColor;");
            shaderBuilder.appendFragmentShaderLn("            break;");
            shaderBuilder.appendFragmentShaderLn("        default:");
            shaderBuilder.appendFragmentShaderLn("            oFragColor = vec4(0.0, 0.0, 0.0, 1.0);");
            shaderBuilder.appendFragmentShaderLn("            break;");
            shaderBuilder.appendFragmentShaderLn("    }");
            shaderBuilder.appendFragmentShaderLn("}");

            this.shader = shaderBuilder.allocate();

            try {
                this.framebufferSizeUL = this.shader.getUniformLocation("uFramebufferSize");
                this.boundsUL = this.shader.getUniformLocation("uBounds");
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
