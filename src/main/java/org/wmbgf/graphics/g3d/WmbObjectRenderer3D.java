package org.wmbgf.graphics.g3d;

import org.lwjgl.opengl.GL30;
import org.wmbgf.graphics.*;
import org.wmbgf.graphics.g2d.ISize2D;
import org.wmbgf.graphics.g3d.lighting.IWmbLight3D;
import org.wmbgf.graphics.g3d.lighting.WmbDirectionalLight3D;
import org.wmbgf.graphics.g3d.lighting.WmbLighting3D;
import org.wmbgf.graphics.g3d.lighting.WmbPointLight3D;
import org.wmbgf.graphics.g3d.lighting.WmbSpotLight3D;
import org.wmbgf.utils.StreamLoader;

import java.io.IOException;
import java.util.List;

/**
 * A basic 3D renderer.
 */
public final class WmbObjectRenderer3D {

    /** The maximum number of light sources per render pass. Must match MAX_LIGHTS in the fragment shader! */
    public static final int MAX_LIGHTS = 16;

    private final ObjectShader objectShader;
    private int nextVertexCount = 0;

    /**
     * Allocates the needed resources.
     */
    public WmbObjectRenderer3D() {
        this.objectShader = new ObjectShader();
    }

    /**
     * Dispose allocated resources of the renderer.
     */
    public void dispose() {
        this.objectShader.shader.dispose();
    }

    /**
     * Make the OpenGL state ready for rendering.
     *
     * @param framebufferSize The framebuffer size that is the rendering target.
     * @param camera          The camera to render the objects from, must not be {@code null}.
     * @param lighting        The lighting to use, must not be {@code null}.
     * @throws IllegalArgumentException If the lighting contains more than {@link #MAX_LIGHTS} light sources or
     *                                  a light has invalid arguments.
     */
    public void prepare(ISize2D framebufferSize, WmbCamera3D camera, WmbLighting3D lighting) {
        prepare(framebufferSize.getWidth(), framebufferSize.getHeight(), camera, lighting);
    }

    /**
     * Make the OpenGL state ready for rendering.
     *
     * @param framebufferWidth  The framebuffer width that is the rendering target.
     * @param frameBufferHeight The framebuffer height that is the rendering target.
     * @param camera            The camera to render the objects from, must not be {@code null}.
     * @param lighting          The lighting to use, must not be {@code null}.
     * @throws IllegalArgumentException If the lighting contains more than {@link #MAX_LIGHTS} light sources or
     *                                  a light has invalid arguments.
     */
    public void prepare(int framebufferWidth, int frameBufferHeight, WmbCamera3D camera, WmbLighting3D lighting) {
        final List<IWmbLight3D> lights = lighting.getLights();
        if (lights.size() > MAX_LIGHTS)
            throw new IllegalArgumentException("The number of light sources exceeds the maximum of " + MAX_LIGHTS);

        for (IWmbLight3D light : lights) {
            if (light instanceof WmbSpotLight3D spotLight && !(spotLight.innerAngle >= 0.0f
                    && spotLight.innerAngle < spotLight.outerAngle && spotLight.outerAngle <= 90.0f))
                throw new IllegalArgumentException("Spotlight angles must satisfy 0 <= innerAngle < outerAngle <= 90");
        }

        GL30.glViewport(0, 0, framebufferWidth, frameBufferHeight);

        // Bind resources
        GL30.glUseProgram(this.objectShader.shader.getId());
        GL30.glActiveTexture(GL30.GL_TEXTURE0);
        this.objectShader.setTextureSlot(0);
        this.objectShader.setCamera(camera, (float) framebufferWidth / (float) frameBufferHeight);
        this.objectShader.setLights(lights);

        // OpenGL settings
        GL30.glEnable(GL30.GL_DEPTH_TEST);
        GL30.glBlendFunc(GL30.GL_SRC_ALPHA, GL30.GL_ONE_MINUS_SRC_ALPHA);
        GL30.glEnable(GL30.GL_BLEND);
    }

    /**
     * Set the mesh to use in the render calls. The renderer needs to be prepared before calling this using
     * {@link #prepare(int, int, WmbCamera3D, WmbLighting3D)}.
     *
     * @param mesh The mesh to render, must not be {@code null} and has to support the 3D pipeline.
     */
    public void setObjectMesh(IWmbAllocatedMesh mesh) {
        GL30.glBindVertexArray(mesh.getId());
        this.nextVertexCount = mesh.getVertexCount();
    }

    /**
     * Set the transform to use in the render calls. The renderer needs to be prepared before calling this using
     * {@link #prepare(int, int, WmbCamera3D, WmbLighting3D)}.
     *
     * @param transform The transform to use, must not be {@code null}.
     */
    public void setObjectTransform(WmbObjectTransform3D transform) {
        this.objectShader.setTransform(transform);
    }

    /**
     * Render an object with the given color. The renderer needs to be prepared before calling this using
     * {@link #prepare(int, int, WmbCamera3D, WmbLighting3D)}.
     *
     * @param r Red component of the object color.
     * @param g Green component of the object color.
     * @param b Bue component of the object color.
     * @param a Alpha component of the object color.
     */
    public void render(float r, float g, float b, float a) {
        this.objectShader.setRenderMode(RenderMode.COLORED);
        this.objectShader.setColor(r, g, b, a);
        GLUtils.issueElementsDrawCall(this.nextVertexCount);
    }

    /**
     * Render an object with the given texture. The renderer needs to be prepared before calling this using
     * {@link #prepare(int, int, WmbCamera3D, WmbLighting3D)}.
     *
     * @param texture The texture to apply.
     */
    public void render(IWmbAllocatedTexture texture) {
        this.objectShader.setRenderMode(RenderMode.TEXTURED);
        GL30.glBindTexture(GL30.GL_TEXTURE_2D, texture.getId());
        GLUtils.issueElementsDrawCall(this.nextVertexCount);
    }

    /**
     * Render an object with the given color and texture. The renderer needs to be prepared before calling this using
     * {@link #prepare(int, int, WmbCamera3D, WmbLighting3D)}. The texture and color are mixed by the given factor.
     *
     * @param texture   The texture to fill the sprite with.
     * @param r         Red component of the sprite color.
     * @param g         Green component of the sprite color.
     * @param b         Bue component of the sprite color.
     * @param a         Alpha component of the sprite color.
     * @param mixFactor The factor to mix the color. {@code 1.0} full color, {@code 0.0} no color.
     */
    public void render(IWmbAllocatedTexture texture, float r, float g, float b, float a, float mixFactor) {
        this.objectShader.setRenderMode(RenderMode.MIXED);
        this.objectShader.setColor(r, g, b, a);
        this.objectShader.setColorMixFactor(mixFactor);
        GL30.glBindTexture(GL30.GL_TEXTURE_2D, texture.getId());
        GLUtils.issueElementsDrawCall(this.nextVertexCount);
    }

    /**
     * Remove renderer resources from OpenGL state.
     */
    public void finish() {
        GL30.glBindVertexArray(0);
        GL30.glUseProgram(0);
        GL30.glBindTexture(GL30.GL_TEXTURE_2D, 0);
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

    private static class ObjectShader {

        private static final String VS_CLASS_PATH = "/shaders/object_renderer_3d_vs.glsl";
        private static final String FS_CLASS_PATH = "/shaders/object_renderer_3d_fs.glsl";

        private final IWmbAllocatedShader shader;
        private final int viewUL;
        private final int projectionUL;
        private final int rotationUL;
        private final int transformUL;
        private final int lightCountUL;
        private final LightUniforms[] lightUniforms = new LightUniforms[MAX_LIGHTS];
        private final int colorUL;
        private final int textureUL;
        private final int colorMixFactorUL;
        private final int renderModeUL;

        ObjectShader() {
            final WmbShaderBuilder shaderBuilder = new WmbShaderBuilder();

            try {
                shaderBuilder.appendVertexShader(StreamLoader.loadResourceToString(VS_CLASS_PATH));
                shaderBuilder.appendFragmentShader(StreamLoader.loadResourceToString(FS_CLASS_PATH));
            } catch (IOException exception) {
                throw new RuntimeException(exception);
            }

            this.shader = shaderBuilder.allocate();
            try {
                this.viewUL = this.shader.getUniformLocation("uView");
                this.projectionUL = this.shader.getUniformLocation("uProjection");
                this.rotationUL = this.shader.getUniformLocation("uRotation");
                this.transformUL = this.shader.getUniformLocation("uTransform");
                this.lightCountUL = this.shader.getUniformLocation("uLightCount");
                for (int index = 0; index < MAX_LIGHTS; index++)
                    this.lightUniforms[index] = new LightUniforms(this.shader, index);
                this.colorUL = this.shader.getUniformLocation("uColor");
                this.textureUL = this.shader.getUniformLocation("uTexture");
                this.colorMixFactorUL = this.shader.getUniformLocation("uColorMixFactor");
                this.renderModeUL = this.shader.getUniformLocation("uRenderMode");
            } catch (Exception exception) {
                this.shader.dispose();
                throw exception;
            }
        }

        void setCamera(WmbCamera3D camera, float aspect) {
            GLUtils.uniformMat4(this.viewUL, camera.getViewMatrix());
            GLUtils.uniformMat4(this.projectionUL, camera.getProjectionMatrix(aspect));
        }

        void setTransform(WmbObjectTransform3D transform) {
            GLUtils.uniformMat4(this.rotationUL, transform.getRotationMatrix());
            GLUtils.uniformMat4(this.transformUL, transform.getTransformMatrix());
        }

        void setLights(List<IWmbLight3D> lights) {
            GL30.glUniform1i(this.lightCountUL, lights.size());
            for (int index = 0; index < lights.size(); index++)
                this.lightUniforms[index].setLight(lights.get(index));
        }

        void setColor(float red, float green, float blue, float alpha) {
            GL30.glUniform4f(this.colorUL, red, green, blue, alpha);
        }

        void setTextureSlot(int slot) {
            GL30.glUniform1i(this.textureUL, slot);
        }

        void setColorMixFactor(float value) {
            GL30.glUniform1f(this.colorMixFactorUL, value);
        }

        void setRenderMode(RenderMode mode) {
            GL30.glUniform1i(this.renderModeUL, mode.id);
        }
    }

    private static final class LightUniforms {

        private final int typeUL;
        private final int colorUL;
        private final int intensityUL;
        private final int directionUL;
        private final int positionUL;
        private final int rangeUL;
        private final int innerCutoffUL;
        private final int outerCutoffUL;

        LightUniforms(IWmbAllocatedShader shader, int index) {
            final String prefix = "uLights[" + index + "].";
            this.typeUL = shader.getUniformLocation(prefix + "type");
            this.colorUL = shader.getUniformLocation(prefix + "color");
            this.intensityUL = shader.getUniformLocation(prefix + "intensity");
            this.directionUL = shader.getUniformLocation(prefix + "direction");
            this.positionUL = shader.getUniformLocation(prefix + "position");
            this.rangeUL = shader.getUniformLocation(prefix + "range");
            this.innerCutoffUL = shader.getUniformLocation(prefix + "innerCutoff");
            this.outerCutoffUL = shader.getUniformLocation(prefix + "outerCutoff");
        }

        void setLight(IWmbLight3D light) {
            GL30.glUniform1i(this.typeUL, light.getTypeId());
            GL30.glUniform3f(this.colorUL, light.getRed(), light.getGreen(), light.getBlue());
            GL30.glUniform1f(this.intensityUL, light.getIntensity());

            if (light instanceof WmbDirectionalLight3D directionalLight) {
                GL30.glUniform3f(this.directionUL, directionalLight.directionX, directionalLight.directionY,
                        directionalLight.directionZ);
            } else if (light instanceof WmbPointLight3D pointLight) {
                GL30.glUniform3f(this.positionUL, pointLight.positionX, pointLight.positionY, pointLight.positionZ);
                GL30.glUniform1f(this.rangeUL, pointLight.range);
            } else if (light instanceof WmbSpotLight3D spotLight) {
                GL30.glUniform3f(this.positionUL, spotLight.positionX, spotLight.positionY, spotLight.positionZ);
                GL30.glUniform3f(this.directionUL, spotLight.directionX, spotLight.directionY, spotLight.directionZ);
                GL30.glUniform1f(this.rangeUL, spotLight.range);
                GL30.glUniform1f(this.innerCutoffUL, (float) Math.cos(Math.toRadians(spotLight.innerAngle)));
                GL30.glUniform1f(this.outerCutoffUL, (float) Math.cos(Math.toRadians(spotLight.outerAngle)));
            }
        }
    }
}
