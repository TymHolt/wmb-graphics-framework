package org.wmbgf.graphics.g3d.lighting;

/**
 * A light source affecting the whole scene independently of position and direction.
 */
public final class WmbAmbientLight3D implements IWmbLight3D {

    /** The light type ID used by the shader. */
    public static final int TYPE_ID = 0;

    /** The red value of the light color. */
    public float red;

    /** The green value of the light color. */
    public float green;

    /** The blue value of the light color. */
    public float blue;

    /** The light intensity. */
    public float intensity;

    /**
     * Initialize the ambient light with the given settings.
     *
     * @param red       The red value of the light color.
     * @param green     The green value of the light color.
     * @param blue      The blue value of the light color.
     * @param intensity The light intensity.
     */
    public WmbAmbientLight3D(float red, float green, float blue, float intensity) {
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
