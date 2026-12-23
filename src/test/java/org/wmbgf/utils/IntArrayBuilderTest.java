package org.wmbgf.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class IntArrayBuilderTest {

    @Test
    void createsEmptyBuilder() {
        final IntArrayBuilder builder = new IntArrayBuilder();

        assertEquals(0, builder.getSize());
        assertArrayEquals(new int[0], builder.toArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsInvalidInitialCapacity(int capacity) {
        assertThrows(IllegalArgumentException.class, () -> new IntArrayBuilder(capacity));
    }

    @Test
    void appendsValuesAndExpandsCapacity() {
        final IntArrayBuilder builder = new IntArrayBuilder(1);
        builder.append(1);
        builder.append(-2);
        builder.append(0);

        assertEquals(3, builder.getSize());
        assertArrayEquals(new int[]{1, -2, 0}, builder.toArray());
        assertEquals(1, builder.getValue(0));
        assertEquals(-2, builder.getValue(1));
        assertEquals(0, builder.getValue(2));
    }

    @Test
    void rejectsOutOfBoundsIndices() {
        final IntArrayBuilder builder = new IntArrayBuilder(4);
        builder.append(1);

        assertThrows(IndexOutOfBoundsException.class, () -> builder.getValue(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> builder.getValue(1));
    }

    @Test
    void returnsIndependentArray() {
        final IntArrayBuilder builder = new IntArrayBuilder();
        builder.append(1);

        final int[] values = builder.toArray();
        values[0] = 2;
        builder.append(3);

        assertArrayEquals(new int[]{1, 3}, builder.toArray());
        assertArrayEquals(new int[]{2}, values);
    }

    @Test
    void clearsValuesAndCanBeReused() {
        final IntArrayBuilder builder = new IntArrayBuilder(1);
        builder.append(1);
        builder.append(2);
        builder.clear();

        assertEquals(0, builder.getSize());
        assertArrayEquals(new int[0], builder.toArray());
        assertThrows(IndexOutOfBoundsException.class, () -> builder.getValue(0));

        builder.append(3);
        assertArrayEquals(new int[]{3}, builder.toArray());
    }

    @Test
    void iteratesValuesInOrder() {
        final IntArrayBuilder builder = new IntArrayBuilder();
        builder.append(1);
        builder.append(2);
        builder.append(3);

        final IntArrayBuilder.BuilderIterator iterator = builder.createIterator();
        assertEquals(1, iterator.getCurrent());
        assertTrue(iterator.next());
        assertEquals(2, iterator.getCurrent());
        assertTrue(iterator.next());
        assertEquals(3, iterator.getCurrent());
        assertFalse(iterator.next());
    }
}
