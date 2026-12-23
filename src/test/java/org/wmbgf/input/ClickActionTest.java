package org.wmbgf.input;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.lwjgl.glfw.GLFW;

import static org.junit.jupiter.api.Assertions.*;

class ClickActionTest {

    @ParameterizedTest
    @EnumSource(ClickAction.class)
    void resolvesActionByGlfwId(ClickAction action) {
        assertSame(action, ClickAction.getByGlfwId(action.getGlfwId()));
    }

    @Test
    void mapsGlfwActions() {
        assertSame(ClickAction.PRESS, ClickAction.getByGlfwId(GLFW.GLFW_PRESS));
        assertSame(ClickAction.RELEASE, ClickAction.getByGlfwId(GLFW.GLFW_RELEASE));
        assertSame(ClickAction.REPEAT, ClickAction.getByGlfwId(GLFW.GLFW_REPEAT));
    }

    @Test
    void returnsUnknownForUnmappedId() {
        assertSame(ClickAction.UNKNOWN, ClickAction.getByGlfwId(Integer.MAX_VALUE));
    }

    @Test
    void identifiesPressAndRepeat() {
        assertTrue(ClickAction.PRESS.isPressOrRepeat());
        assertTrue(ClickAction.REPEAT.isPressOrRepeat());
        assertFalse(ClickAction.RELEASE.isPressOrRepeat());
        assertFalse(ClickAction.UNKNOWN.isPressOrRepeat());
    }
}
