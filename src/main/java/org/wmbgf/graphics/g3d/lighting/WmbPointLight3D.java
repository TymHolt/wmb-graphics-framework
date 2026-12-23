package org.wmbgf.graphics.g3d.lighting;

/**
 * A light source emitting a position in the scene.
 */
public final class WmbPointLight3D implements IWmbLight3D {

    /** The light type ID used by the shader. */
    public static final int TYPE_ID = 2;

    /** The x coordinate of the light position in world space. */
    public float positionX;

    /** The y coordinate of the light position in world space. */
    public float positionY;

    /** The z coordinate of the light position in world space. */
    public float positionZ;

    /** The red value of the light color. */
    public float red;

    /** The green value of the light color. */
    public float green;

    /** The blue value of the light color. */
    public float blue;

    /** The light intensity. */
    public float intensity;

    /** The maximum light range in world space. A range < 0 disables the light. */
    public float range;

    /**
     * Initialize the point light with the given settings.
     *
     * @param positionX The x coordinate of the light position in world space.
     * @param positionY The y coordinate of the light position in world space.
     * @param positionZ The z coordinate of the light position in world space.
     * @param red       The red value of the light color.
     * @param green     The green value of the light color.
     * @param blue      The blue value of the light color.
     * @param intensity The light intensity.
     * @param range     The maximum light range in world space.
     */
    public WmbPointLight3D(float positionX, float positionY, float positionZ, float red, float green, float blue,
                           float intensity, float range) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.positionZ = positionZ;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.intensity = intensity;
        this.range = range;
    }

    @Override
    public int getTypeId() {
        return TYPE_ID;
    }

    @Override
    public float getRed() {
        return this.red;
    }

    @Override
    public float getGreen() {
        return this.green;
    }

    @Override
    public float getBlue() {
        return this.blue;
    }

    @Override
    public float getIntensity() {
        return this.intensity;
    }
}
