package org.wmbgf.graphics.g3d.lighting;

/**
 * A light source with only a direction (e.g. sun).
 */
public final class WmbDirectionalLight3D implements IWmbLight3D {

    /** The light type ID used by the shader. */
    public static final int TYPE_ID = 1;

    /** The x value for the  direction vector. */
    public float directionX;

    /** The y value for the  direction vector. */
    public float directionY;

    /** The z value for the  direction vector. */
    public float directionZ;

    /** The red value of the light color. */
    public float red;

    /** The green value of the light color. */
    public float green;

    /** The blue value of the light color. */
    public float blue;

    /** The light intensity. */
    public float intensity;

    /**
     * Initialize the directional light with the given settings. The direction vector does not need to be normalized.
     *
     * @param directionX The x value for the  direction vector.
     * @param directionY The y value for the  direction vector.
     * @param directionZ The z value for the  direction vector.
     * @param red        The red value of the light color.
     * @param green      The green value of the light color.
     * @param blue       The blue value of the light color.
     * @param intensity  The light intensity.
     */
    public WmbDirectionalLight3D(float directionX, float directionY, float directionZ, float red, float green,
                                 float blue, float intensity) {
        this.directionX = directionX;
        this.directionY = directionY;
        this.directionZ = directionZ;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.intensity = intensity;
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
