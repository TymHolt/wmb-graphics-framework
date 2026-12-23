package org.wmbgf.graphics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WmbAllocatedMeshGuardTest {

    @Test
    void rejectsNullMesh() {
        assertThrows(NullPointerException.class, () -> new WmbAllocatedMeshGuard(null));
    }

    @Test
    void delegatesMeshAccess() {
        final TestMesh mesh = new TestMesh();
        final WmbAllocatedMeshGuard guard = new WmbAllocatedMeshGuard(mesh);

        assertEquals(7, guard.getId());
        assertEquals(12, guard.getVertexCount());

        mesh.id = 8;
        mesh.vertexCount = 24;
        assertEquals(8, guard.getId());
        assertEquals(24, guard.getVertexCount());
    }

    @Test
    void disposesUnderlyingMeshAndRejectsFurtherAccess() {
        final TestMesh mesh = new TestMesh();
        final WmbAllocatedMeshGuard guard = new WmbAllocatedMeshGuard(mesh);

        guard.dispose();

        assertEquals(1, mesh.disposeCount);
        assertThrows(NullPointerException.class, guard::getId);
        assertThrows(NullPointerException.class, guard::getVertexCount);
        assertThrows(NullPointerException.class, guard::dispose);
        assertEquals(1, mesh.disposeCount);
    }

    private static final class TestMesh implements IWmbAllocatedMesh {

        private int id = 7;
        private int vertexCount = 12;
        private int disposeCount;

        @Override
        public int getId() {
            return this.id;
        }

        @Override
        public int getVertexCount() {
            return this.vertexCount;
        }

        @Override
        public void dispose() {
            this.disposeCount++;
        }
    }
}
