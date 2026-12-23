package org.wmbgf.graphics;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class WmbAllocatedShaderGuardTest {

    @Test
    void rejectsNullShader() {
        assertThrows(NullPointerException.class, () -> new WmbAllocatedShaderGuard(null));
    }

    @Test
    void delegatesShaderIdAccess() {
        final TestShader shader = new TestShader();
        final WmbAllocatedShaderGuard guard = new WmbAllocatedShaderGuard(shader);

        assertEquals(7, guard.getId());

        shader.id = 8;
        assertEquals(8, guard.getId());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    void delegatesValidUniformLocationLookup(int location) {
        final TestShader shader = new TestShader();
        shader.uniformLocation = location;
        final WmbAllocatedShaderGuard guard = new WmbAllocatedShaderGuard(shader);

        assertEquals(location, guard.getUniformLocation("uColor"));
        assertEquals("uColor", shader.lastUniformName);
        assertEquals(1, shader.uniformLookupCount);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -2})
    void rejectsUnresolvedUniformLocations(int location) {
        final TestShader shader = new TestShader();
        shader.uniformLocation = location;
        final WmbAllocatedShaderGuard guard = new WmbAllocatedShaderGuard(shader);

        final WmbAllocatedShaderGuard.ResolveException exception = assertThrows(
                WmbAllocatedShaderGuard.ResolveException.class, () -> guard.getUniformLocation("uMissing"));

        assertTrue(exception.getMessage().contains("uMissing"));
        assertEquals("uMissing", shader.lastUniformName);
        assertEquals(1, shader.uniformLookupCount);

        shader.uniformLocation = 3;
        assertEquals(3, guard.getUniformLocation("uColor"));
    }

    @Test
    void rejectsNullUniformNameWithoutDelegating() {
        final TestShader shader = new TestShader();
        final WmbAllocatedShaderGuard guard = new WmbAllocatedShaderGuard(shader);

        assertThrows(NullPointerException.class, () -> guard.getUniformLocation(null));
        assertEquals(0, shader.uniformLookupCount);
    }

    @Test
    void disposesUnderlyingShaderAndRejectsFurtherAccess() {
        final TestShader shader = new TestShader();
        final WmbAllocatedShaderGuard guard = new WmbAllocatedShaderGuard(shader);

        guard.dispose();

        assertEquals(1, shader.disposeCount);
        assertThrows(NullPointerException.class, guard::getId);
        assertThrows(NullPointerException.class, () -> guard.getUniformLocation("uColor"));
        assertThrows(NullPointerException.class, guard::dispose);
        assertEquals(0, shader.uniformLookupCount);
        assertEquals(1, shader.disposeCount);
    }

    private static final class TestShader implements IWmbAllocatedShader {

        private int id = 7;
        private int uniformLocation;
        private String lastUniformName;
        private int uniformLookupCount;
        private int disposeCount;

        @Override
        public int getId() {
            return this.id;
        }

        @Override
        public int getUniformLocation(String name) {
            this.lastUniformName = name;
            this.uniformLookupCount++;
            return this.uniformLocation;
        }

        @Override
        public void dispose() {
            this.disposeCount++;
        }
    }
}
