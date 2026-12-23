package org.wmbgf.graphics.g3d.lighting;

/**
 * A light source emitting light from a position in the scene within a cone.
 */
public final class WmbSpotLight3D implements IWmbLight3D {

    /** The light type ID used by the shader. */
    public static final int TYPE_ID = 3;

    /** The x coordinate of the light position in world space. */
    public float positionX;

    /** The y coordinate of the light position in world space. */
    public float positionY;

    /** The z coordinate of the light position in world space. */
    public float positionZ;

    /** The x component of the light direction vector. */
    public float directionX;

    /** The y component of the light direction vector. */
    public float directionY;

    /** The z component of the light direction vector. */
    public float directionZ;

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

    /** The inner cone half-angle in degrees, at which the angular attenuation begins. */
    public float innerAngle;

    /** The outer cone half-angle in degrees. */
    public float outerAngle;

    /**
     * Initialize the spotlight with the given settings. The direction vector points in the direction the light travels
     * and does not need to be normalized. The cone angles must satisfy
     * {@code 0 <= innerAngle < outerAngle <= 90}.
     *
     * @param positionX  The x coordinate of the light position in world space.
     * @param positionY  The y coordinate of the light position in world space.
     * @param positionZ  The z coordinate of the light position in world space.
     * @param directionX The x component of the light direction vector.
     * @param directionY The y component of the light direction vector.
     * @param directionZ The z component of the light direction vector.
     * @param red        The red value of the light color.
     * @param green      The green value of the light color.
     * @param blue       The blue value of the light color.
     * @param intensity  The light intensity.
     * @param range      The maximum light range in world space.
     * @param innerAngle The inner cone half-angle in degrees.
     * @param outerAngle The outer cone half-angle in degrees.
     */
    public WmbSpotLight3D(float positionX, float positionY, float positionZ, float directionX, float directionY,
                          float directionZ, float red, float green, float blue, float intensity, float range,
                          float innerAngle, float outerAngle) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.positionZ = positionZ;
        this.directionX = directionX;
        this.directionY = directionY;
        this.directionZ = directionZ;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.intensity = intensity;
        this.range = range;
        this.innerAngle = innerAngle;
        this.outerAngle = outerAngle;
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
