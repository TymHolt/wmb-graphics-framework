package org.wmbgf.graphics.g3d;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WmbCamera3DTest {

    private static final float EPSILON = 0.00001f;

    @Test
    void movesAlongVector3() {
        final WmbCamera3D camera = new WmbCamera3D(1.0f, 2.0f, 3.0f, 0.0f, 0.0f, 90.0f, 1.0f, 9.0f);
        camera.move(new Vector3f(2.0f, -3.0f, 4.0f));

        assertPosition(camera, 3.0f, -1.0f, 7.0f);
    }

    @Test
    void movesAlongVector4IgnoringW() {
        final WmbCamera3D camera = new WmbCamera3D(1.0f, 2.0f, 3.0f, 0.0f, 0.0f, 90.0f, 1.0f, 9.0f);
        camera.move(new Vector4f(2.0f, -3.0f, 4.0f, 100.0f));

        assertPosition(camera, 3.0f, -1.0f, 7.0f);
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0, 0, 0, -1",
            "0, 90, 1, 0, 0",
            "0, -90, -1, 0, 0",
            "90, 0, 0, -1, 0",
            "-90, 0, 0, 1, 0",
            "30, 60, 0.75, -0.5, -0.4330127"
    })
    void calculatesNormalizedLookDirection(float pitch, float yaw, float x, float y, float z) {
        final WmbCamera3D camera = new WmbCamera3D(3.0f, -2.0f, 5.0f, pitch, yaw, 90.0f, 1.0f, 9.0f);
        final Vector3f direction = camera.getLookVector();

        assertEquals(x, direction.x, EPSILON);
        assertEquals(y, direction.y, EPSILON);
        assertEquals(z, direction.z, EPSILON);
        assertEquals(1.0f, direction.length(), EPSILON);
    }

    @Test
    void appliesYawBeforePitchInViewRotation() {
        final WmbCamera3D camera = new WmbCamera3D(0.0f, 0.0f, 0.0f, 90.0f, 90.0f, 90.0f, 1.0f, 9.0f);
        final Vector4f direction = camera.getRotationMatrix().transform(new Vector4f(1.0f, 2.0f, 3.0f, 0.0f));

        assertVector(3.0f, 1.0f, 2.0f, 0.0f, direction);
    }

    @Test
    void yawLookRotationIgnoresPitch() {
        final WmbCamera3D camera = new WmbCamera3D(0.0f, 0.0f, 0.0f, 45.0f, 90.0f, 90.0f, 1.0f, 9.0f);
        final Vector4f direction = camera.getLookYawRotationMatrix().transform(new Vector4f(0.0f, 0.0f, -1.0f, 0.0f));

        assertVector(1.0f, 0.0f, 0.0f, 0.0f, direction);
    }

    @Test
    void lookRotationInvertsViewRotation() {
        final WmbCamera3D camera = new WmbCamera3D(0.0f, 0.0f, 0.0f, 30.0f, 60.0f, 90.0f, 1.0f, 9.0f);
        final Vector4f direction = new Vector4f(1.0f, 2.0f, 3.0f, 0.0f);

        camera.getLookRotationMatrix().transform(direction);
        camera.getRotationMatrix().transform(direction);

        assertVector(1.0f, 2.0f, 3.0f, 0.0f, direction);
    }

    @Test
    void viewMatrixTransformsCameraPositionToOrigin() {
        final WmbCamera3D camera = new WmbCamera3D(3.0f, -2.0f, 5.0f, 30.0f, 60.0f, 90.0f, 1.0f, 9.0f);
        final Vector4f position = camera.getViewMatrix().transform(new Vector4f(3.0f, -2.0f, 5.0f, 1.0f));

        assertVector(0.0f, 0.0f, 0.0f, 1.0f, position);
    }

    @Test
    void viewMatrixTransformsWorldPointIntoCameraSpace() {
        final WmbCamera3D camera = new WmbCamera3D(3.0f, -2.0f, 5.0f, 0.0f, 90.0f, 90.0f, 1.0f, 9.0f);
        final Vector4f position = camera.getViewMatrix().transform(new Vector4f(5.0f, -2.0f, 5.0f, 1.0f));

        assertVector(0.0f, 0.0f, -2.0f, 1.0f, position);
    }

    @Test
    void projectionMapsNearAndFarPlanesToNormalizedDeviceCoordinates() {
        final WmbCamera3D camera = new WmbCamera3D(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 90.0f, 1.0f, 9.0f);
        final Matrix4f projection = camera.getProjectionMatrix(2.0f);
        final Vector4f near = projection.transform(new Vector4f(0.0f, 0.0f, -1.0f, 1.0f));
        final Vector4f far = projection.transform(new Vector4f(0.0f, 0.0f, -9.0f, 1.0f));

        assertEquals(-1.0f, near.z / near.w, EPSILON);
        assertEquals(1.0f, far.z / far.w, EPSILON);
    }

    @Test
    void projectionUsesFieldOfViewAndAspectRatio() {
        final WmbCamera3D camera = new WmbCamera3D(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 90.0f, 1.0f, 9.0f);
        final Vector4f corner = camera.getProjectionMatrix(2.0f).transform(new Vector4f(2.0f, 1.0f, -1.0f, 1.0f));

        assertVector(1.0f, 1.0f, -1.0f, 1.0f, corner);
    }

    @Test
    void inverseProjectionUnprojectsNearPlaneCorner() {
        final WmbCamera3D camera = new WmbCamera3D(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 90.0f, 1.0f, 9.0f);
        final Vector4f corner = camera.getProjectionMatrixInverse(2.0f).transform(new Vector4f(1.0f, 1.0f, -1.0f, 1.0f));

        assertVector(2.0f, 1.0f, -1.0f, 1.0f, corner);
    }

    @Test
    void inverseProjectionRestoresOriginalPosition() {
        final WmbCamera3D camera = new WmbCamera3D(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 90.0f, 1.0f, 9.0f);
        final Vector4f position = new Vector4f(1.0f, -2.0f, -4.0f, 1.0f);

        camera.getProjectionMatrix(2.0f).transform(position);
        camera.getProjectionMatrixInverse(2.0f).transform(position);

        assertVector(1.0f, -2.0f, -4.0f, 1.0f, position);
    }

    private static void assertPosition(WmbCamera3D camera, float x, float y, float z) {
        assertEquals(x, camera.x, EPSILON);
        assertEquals(y, camera.y, EPSILON);
        assertEquals(z, camera.z, EPSILON);
    }

    private static void assertVector(float x, float y, float z, float w, Vector4f vector) {
        assertEquals(x, vector.x, EPSILON);
        assertEquals(y, vector.y, EPSILON);
        assertEquals(z, vector.z, EPSILON);
        assertEquals(w, vector.w, EPSILON);
    }
}
