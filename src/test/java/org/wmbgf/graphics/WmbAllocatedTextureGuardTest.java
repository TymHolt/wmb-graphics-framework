package org.wmbgf.graphics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WmbAllocatedTextureGuardTest {

    @Test
    void rejectsNullTexture() {
        assertThrows(NullPointerException.class, () -> new WmbAllocatedTextureGuard(null));
    }

    @Test
    void delegatesTextureAccess() {
        final TestTexture texture = new TestTexture();
        final WmbAllocatedTextureGuard guard = new WmbAllocatedTextureGuard(texture);

        assertEquals(7, guard.getId());
        assertEquals(32, guard.getWidth());
        assertEquals(64, guard.getHeight());

        texture.id = 8;
        texture.width = 128;
        texture.height = 256;
        assertEquals(8, guard.getId());
        assertEquals(128, guard.getWidth());
        assertEquals(256, guard.getHeight());
    }

    @Test
    void disposesUnderlyingTextureAndRejectsFurtherAccess() {
        final TestTexture texture = new TestTexture();
        final WmbAllocatedTextureGuard guard = new WmbAllocatedTextureGuard(texture);

        guard.dispose();

        assertEquals(1, texture.disposeCount);
        assertThrows(NullPointerException.class, guard::getId);
        assertThrows(NullPointerException.class, guard::getWidth);
        assertThrows(NullPointerException.class, guard::getHeight);
        assertThrows(NullPointerException.class, guard::dispose);
        assertEquals(1, texture.disposeCount);
    }

    private static final class TestTexture implements IWmbAllocatedTexture {

        private int id = 7;
        private int width = 32;
        private int height = 64;
        private int disposeCount;

        @Override
        public int getId() {
            return this.id;
        }

        @Override
        public int getWidth() {
            return this.width;
        }

        @Override
        public int getHeight() {
            return this.height;
        }

        @Override
        public void dispose() {
            this.disposeCount++;
        }
    }
}
