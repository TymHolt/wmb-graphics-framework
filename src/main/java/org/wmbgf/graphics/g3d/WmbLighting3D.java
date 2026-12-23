package org.wmbgf.graphics.g3d;

/**
 * A class containing the lighting of a 3D scene.
 */
public final class WmbLighting3D {

    /** The ambient light of the scene. May be {@code null}. */
    public WmbAmbientLight3D ambientLight;

    /** The directional light of the scene (e.g. sun). May be {@code null}. */
    public WmbDirectionalLight3D directionalLight;

    /**
     * Initialize the lighting with a white ambient light of the given intensity.
     *
     * @param ambience         The ambient light visible in the whole scene independent of direct light exposure.
     * @param directionalLight The directional light of the scene, may be {@code null}.
     */
    public WmbLighting3D(float ambience, WmbDirectionalLight3D directionalLight) {
        this(new WmbAmbientLight3D(1.0f, 1.0f, 1.0f, ambience), directionalLight);
    }

    /**
     * Initialize the lighting with the given light sources.
     *
     * @param ambientLight     The ambient light of the scene, may be {@code null}.
     * @param directionalLight The directional light of the scene, may be {@code null}.
     */
    public WmbLighting3D(WmbAmbientLight3D ambientLight, WmbDirectionalLight3D directionalLight) {
        this.ambientLight = ambientLight;
        this.directionalLight = directionalLight;
    }
}
