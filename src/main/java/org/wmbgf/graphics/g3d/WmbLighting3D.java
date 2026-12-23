package org.wmbgf.graphics.g3d;

/**
 * A class containing the lighting of a 3D scene.
 */
public final class WmbLighting3D {

    /** The ambient light visible in the whole scene. */
    public float ambience;

    /** The directional light of the scene (e.g. sun). May be {@code null}. */
    public WmbDirectionalLight3D directionalLight;

    /**
     * Initialize the lighting with the given settings.
     *
     * @param ambience         The ambient light visible in the whole scene independent of direct light exposure.
     * @param directionalLight The directional light of the scene, may be {@code null}.
     */
    public WmbLighting3D(float ambience, WmbDirectionalLight3D directionalLight) {
        this.ambience = ambience;
        this.directionalLight = directionalLight;
    }
}
