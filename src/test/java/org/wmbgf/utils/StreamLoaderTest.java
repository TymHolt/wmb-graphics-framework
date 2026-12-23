package org.wmbgf.utils;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class StreamLoaderTest {

    private static final String RESOURCE_PATH = "/org/wmbgf/utils/stream-loader-test.txt";
    private static final String MISSING_RESOURCE_PATH = "/org/wmbgf/utils/missing-resource.txt";

    @Test
    void loadsUtf8Stream() throws IOException {
        final String text = "UTF-8: \u00e4\u00f6\u00fc\nSecond line";
        try (InputStream stream = new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8))) {
            assertEquals(text, StreamLoader.loadStreamToString(stream));
        }
    }

    @Test
    void loadsEmptyStream() throws IOException {
        try (InputStream stream = new ByteArrayInputStream(new byte[0])) {
            assertEquals("", StreamLoader.loadStreamToString(stream));
        }
    }

    @Test
    void propagatesStreamReadErrors() {
        final IOException exception = new IOException("Read failed");
        final InputStream stream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw exception;
            }
        };

        assertSame(exception, assertThrows(IOException.class, () -> StreamLoader.loadStreamToString(stream)));
    }

    @Test
    void loadsResourceAsStream() throws IOException {
        try (InputStream stream = StreamLoader.loadResourceAsStream(RESOURCE_PATH)) {
            assertNotNull(stream);
            assertEquals("Test resource", StreamLoader.loadStreamToString(stream).stripTrailing());
        }
    }

    @Test
    void loadsResourceAsString() throws IOException {
        assertEquals("Test resource", StreamLoader.loadResourceToString(RESOURCE_PATH).stripTrailing());
    }

    @Test
    void rejectsMissingResources() {
        assertThrows(IOException.class, () -> StreamLoader.loadResourceAsStream(MISSING_RESOURCE_PATH));
        assertThrows(IOException.class, () -> StreamLoader.loadResourceToString(MISSING_RESOURCE_PATH));
        assertThrows(IOException.class, () -> StreamLoader.loadResourceToImage(MISSING_RESOURCE_PATH));
    }
}
