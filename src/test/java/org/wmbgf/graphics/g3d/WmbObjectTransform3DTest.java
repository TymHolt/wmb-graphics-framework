package org.wmbgf.graphics.g3d;

import org.joml.Vector4f;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WmbObjectTransform3DTest {

    private static final float EPSILON = 0.00001f;

    @Test
    void zeroTransformLeavesPositionUnchanged() {
        final WmbObjectTransform3D transform = new WmbObjectTransform3D(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
        final Vector4f position = transform.getTransformMatrix().transform(new Vector4f(1.0f, 2.0f, 3.0f, 1.0f));

        assertVector(1.0f, 2.0f, 3.0f, 1.0f, position);
    }

    @Test
    void translationMovesPositionIgnoringRotation() {
        final WmbObjectTransform3D transform = new WmbObjectTransform3D(3.0f, -2.0f, 5.0f, 30.0f, 60.0f, 90.0f);
        final Vector4f position = transform.getTranslationMatrix().transform(new Vector4f(1.0f, 2.0f, 3.0f, 1.0f));

        assertVector(4.0f, 0.0f, 8.0f, 1.0f, position);
    }

    @Test
    void translationLeavesDirectionUnchanged() {
        final WmbObjectTransform3D transform = new WmbObjectTransform3D(3.0f, -2.0f, 5.0f, 0.0f, 0.0f, 0.0f);
        final Vector4f direction = transform.getTranslationMatrix().transform(new Vector4f(1.0f, 2.0f, 3.0f, 0.0f));

        assertVector(1.0f, 2.0f, 3.0f, 0.0f, direction);
    }

    @ParameterizedTest
    @CsvSource({
            "90, 0, 0, 1, -3, 2",
            "0, 90, 0, 3, 2, -1",
            "0, 0, 90, -2, 1, 3",
            "-90, 0, 0, 1, 3, -2",
            "0, -90, 0, -3, 2, 1",
            "0, 0, -90, 2, -1, 3"
    })
    void rotatesAroundIndividualAxes(float pitch, float yaw, float roll, float x, float y, float z) {
        final WmbObjectTransform3D transform = new WmbObjectTransform3D(3.0f, -2.0f, 5.0f, pitch, yaw, roll);
        final Vector4f position = transform.getRotationMatrix().transform(new Vector4f(1.0f, 2.0f, 3.0f, 1.0f));

        assertVector(x, y, z, 1.0f, position);
    }

    @ParameterizedTest
    @CsvSource({
            "90, 90, 0, 2, -3, -1",
            "90, 0, 90, -2, -3, 1",
            "0, 90, 90, 3, 1, 2"
    })
    void appliesRollThenPitchThenYaw(float pitch, float yaw, float roll, float x, float y, float z) {
        final WmbObjectTransform3D transform = new WmbObjectTransform3D(0.0f, 0.0f, 0.0f, pitch, yaw, roll);
        final Vector4f position = transform.getRotationMatrix().transform(new Vector4f(1.0f, 2.0f, 3.0f, 1.0f));

        assertVector(x, y, z, 1.0f, position);
    }

    @Test
    void fullTransformRotatesBeforeTranslating() {
        final WmbObjectTransform3D transform = new WmbObjectTransform3D(3.0f, -2.0f, 5.0f, 0.0f, 90.0f, 0.0f);
        final Vector4f position = transform.getTransformMatrix().transform(new Vector4f(1.0f, 2.0f, 3.0f, 1.0f));

        assertVector(6.0f, 0.0f, 4.0f, 1.0f, position);
    }

    @Test
    void fullTransformRotatesDirectionWithoutTranslating() {
        final WmbObjectTransform3D transform = new WmbObjectTransform3D(3.0f, -2.0f, 5.0f, 0.0f, 90.0f, 0.0f);
        final Vector4f direction = transform.getTransformMatrix().transform(new Vector4f(1.0f, 2.0f, 3.0f, 0.0f));

        assertVector(3.0f, 2.0f, -1.0f, 0.0f, direction);
    }

    private static void assertVector(float x, float y, float z, float w, Vector4f vector) {
        assertEquals(x, vector.x, EPSILON);
        assertEquals(y, vector.y, EPSILON);
        assertEquals(z, vector.z, EPSILON);
        assertEquals(w, vector.w, EPSILON);
    }
}
