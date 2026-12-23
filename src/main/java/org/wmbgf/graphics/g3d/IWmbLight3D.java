package org.wmbgf.graphics.g3d;

/**
 * The interface for 3D light sources.
 */
public interface IWmbLight3D {

    /**
     * @return The red value of the light color.
     */
    float getRed();

    /**
     * @return The green value of the light color.
     */
    float getGreen();

    /**
     * @return The blue value of the light color.
     */
    float getBlue();

    /**
     * @return The light intensity.
     */
    float getIntensity();
}
