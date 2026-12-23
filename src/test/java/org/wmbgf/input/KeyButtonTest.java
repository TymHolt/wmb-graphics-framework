package org.wmbgf.input;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.lwjgl.glfw.GLFW;

import static org.junit.jupiter.api.Assertions.*;

class KeyButtonTest {

    @ParameterizedTest
    @EnumSource(KeyButton.class)
    void resolvesKeyByGlfwId(KeyButton key) {
        assertSame(key, KeyButton.getByGlfwId(key.getGlfwId()));
    }

    @Test
    void mapsQwertzLayout() {
        assertSame(KeyButton.Y, KeyButton.getByGlfwId(GLFW.GLFW_KEY_Z));
        assertSame(KeyButton.Z, KeyButton.getByGlfwId(GLFW.GLFW_KEY_Y));
        assertSame(KeyButton.A, KeyButton.getByGlfwId(GLFW.GLFW_KEY_A));
    }

    @Test
    void mapsNumericAndNavigationKeys() {
        assertSame(KeyButton.KEY_0, KeyButton.getByGlfwId(GLFW.GLFW_KEY_0));
        assertSame(KeyButton.KEY_9, KeyButton.getByGlfwId(GLFW.GLFW_KEY_9));
        assertSame(KeyButton.UP, KeyButton.getByGlfwId(GLFW.GLFW_KEY_UP));
        assertSame(KeyButton.DOWN, KeyButton.getByGlfwId(GLFW.GLFW_KEY_DOWN));
        assertSame(KeyButton.LEFT, KeyButton.getByGlfwId(GLFW.GLFW_KEY_LEFT));
        assertSame(KeyButton.RIGHT, KeyButton.getByGlfwId(GLFW.GLFW_KEY_RIGHT));
        assertSame(KeyButton.ENTER, KeyButton.getByGlfwId(GLFW.GLFW_KEY_ENTER));
    }

    @Test
    void returnsUnknownForUnmappedId() {
        assertSame(KeyButton.UNKNOWN, KeyButton.getByGlfwId(Integer.MAX_VALUE));
    }
}
