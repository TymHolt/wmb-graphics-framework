package org.wmbgf.graphics.g3d.lighting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A class containing the lighting of a 3D scene.
 */
public final class WmbLighting3D {

    private final List<IWmbLight3D> lights = new ArrayList<>();
    private final List<IWmbLight3D> lightsUnmodifiable = Collections.unmodifiableList(this.lights);

    /**
     * Add a light source to the scene.
     *
     * @param light The light source to add, must not be {@code null}.
     */
    public void addLight(IWmbLight3D light) {
        Objects.requireNonNull(light);
        this.lights.add(light);
    }

    /**
     * Remove the given light source from the scene.
     *
     * @param light The light source to remove.
     */
    public void removeLight(IWmbLight3D light) {
        this.lights.remove(light);
    }

    /**
     * @return An unmodifiable list of the light sources of the scene.
     */
    public List<IWmbLight3D> getLights() {
        return this.lightsUnmodifiable;
    }

    /**
     * Remove all light sources from the scene.
     */
    public void clear() {
        this.lights.clear();
    }
}
