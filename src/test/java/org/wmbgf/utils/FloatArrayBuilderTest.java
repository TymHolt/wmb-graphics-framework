package org.wmbgf.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class FloatArrayBuilderTest {

    @Test
    void createsEmptyBuilder() {
        final FloatArrayBuilder builder = new FloatArrayBuilder();

        assertEquals(0, builder.getSize());
        assertArrayEquals(new float[0], builder.toArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsInvalidInitialCapacity(int capacity) {
        assertThrows(IllegalArgumentException.class, () -> new FloatArrayBuilder(capacity));
    }

    @Test
    void appendsValuesAndExpandsCapacity() {
        final FloatArrayBuilder builder = new FloatArrayBuilder(1);
        builder.append(1.5f);
        builder.append(-2.5f);
        builder.append(0.0f);

        assertEquals(3, builder.getSize());
        assertArrayEquals(new float[]{1.5f, -2.5f, 0.0f}, builder.toArray());
        assertEquals(1.5f, builder.getValue(0));
        assertEquals(-2.5f, builder.getValue(1));
        assertEquals(0.0f, builder.getValue(2));
    }

    @Test
    void rejectsOutOfBoundsIndices() {
        final FloatArrayBuilder builder = new FloatArrayBuilder(4);
        builder.append(1.5f);

        assertThrows(IndexOutOfBoundsException.class, () -> builder.getValue(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> builder.getValue(1));
    }

    @Test
    void returnsIndependentArray() {
        final FloatArrayBuilder builder = new FloatArrayBuilder();
        builder.append(1.5f);

        final float[] values = builder.toArray();
        values[0] = 2.5f;
        builder.append(3.5f);

        assertArrayEquals(new float[]{1.5f, 3.5f}, builder.toArray());
        assertArrayEquals(new float[]{2.5f}, values);
    }

    @Test
    void clearsValuesAndCanBeReused() {
        final FloatArrayBuilder builder = new FloatArrayBuilder(1);
        builder.append(1.5f);
        builder.append(2.5f);
        builder.clear();

        assertEquals(0, builder.getSize());
        assertArrayEquals(new float[0], builder.toArray());
        assertThrows(IndexOutOfBoundsException.class, () -> builder.getValue(0));

        builder.append(3.5f);
        assertArrayEquals(new float[]{3.5f}, builder.toArray());
    }

    @Test
    void iteratesValuesInOrder() {
        final FloatArrayBuilder builder = new FloatArrayBuilder();
        builder.append(1.5f);
        builder.append(2.5f);
        builder.append(3.5f);

        final FloatArrayBuilder.BuilderIterator iterator = builder.createIterator();
        assertEquals(1.5f, iterator.getCurrent());
        assertTrue(iterator.next());
        assertEquals(2.5f, iterator.getCurrent());
        assertTrue(iterator.next());
        assertEquals(3.5f, iterator.getCurrent());
        assertFalse(iterator.next());
    }
}
