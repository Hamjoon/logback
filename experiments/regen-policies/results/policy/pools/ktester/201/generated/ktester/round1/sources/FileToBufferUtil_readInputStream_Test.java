package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FileToBufferUtil_readInputStream_Test {

    /**
     * InputStream that throws an IOException on the first read attempt.
     */
    private static class ThrowOnReadInputStream extends InputStream {

        private final IOException toThrow = new IOException("forced IO error");

        private boolean thrown = false;

        @Override
        public int read() throws IOException {
            if (!thrown) {
                thrown = true;
                throw toThrow;
            }
            // EOF after the first failure
            return -1;
        }

        @Override
        public void close() throws IOException {
            // normal close – nothing special
        }
    }

    /**
     * InputStream that reads normally but throws an IOException when close() is invoked.
     */
    private static class ThrowOnCloseInputStream extends InputStream {

        private final ByteArrayInputStream delegate;

        ThrowOnCloseInputStream(byte[] data) {
            this.delegate = new ByteArrayInputStream(data);
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }

        @Override
        public void close() throws IOException {
            throw new IOException("error while closing");
        }
    }

    /**
     * Provides various InputStream / expected list pairs for normal reading.
     */
    private static Stream<Arguments> normalReadingProvider() {
        return Stream.of(// multiple lines with mixed LF/CRLF
        Arguments.of(new ByteArrayInputStream("first line\nsecond line\r\nthird line".getBytes()), List.of("first line", "second line", "third line")), // single line without any newline character
        Arguments.of(new ByteArrayInputStream("single line without newline".getBytes()), List.of("single line without newline")), // empty stream – should yield an empty list
        Arguments.of(new ByteArrayInputStream(new byte[0]), Collections.emptyList()));
    }

    @Test
    void readInputStream_readsAllLines() throws IOException {
        // GIVEN
        String content = "first line\nsecond line\r\nthird line";
        InputStream is = new ByteArrayInputStream(content.getBytes());
        List<String> result = new ArrayList<>();
        // WHEN
        FileToBufferUtil.readInputStream(is, result);
        // THEN
        assertEquals(3, result.size());
        assertEquals("first line", result.get(0));
        assertEquals("second line", result.get(1));
        assertEquals("third line", result.get(2));
    }

    @Test
    void readInputStream_withEmptyStream_returnsEmptyList() throws IOException {
        // GIVEN
        InputStream is = new ByteArrayInputStream(new byte[0]);
        List<String> result = new ArrayList<>();
        // WHEN
        FileToBufferUtil.readInputStream(is, result);
        // THEN
        assertTrue(result.isEmpty(), "Result list should be empty for an empty InputStream");
    }

    @Test
    void readInputStream_propagatesIOException() throws IOException {
        // GIVEN
        InputStream mockInputStream = mock(InputStream.class);
        // Simulate an IOException when trying to read from the stream
        when(mockInputStream.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("forced IO error"));
        // The BufferedReader will call read() on the InputStream; we also need the InputStreamReader
        // to behave normally, so we let the mock throw on the first read attempt.
        List<String> result = new ArrayList<>();
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> FileToBufferUtil.readInputStream(mockInputStream, result));
        assertEquals("forced IO error", thrown.getMessage());
    }

    @ParameterizedTest(name = "{index} ⇒ reads {1}")
    @MethodSource("normalReadingProvider")
    void readInputStream_normalScenarios(InputStream is, List<String> expected) throws IOException {
        // GIVEN
        List<String> result = new ArrayList<>();
        // WHEN
        FileToBufferUtil.readInputStream(is, result);
        // THEN
        assertEquals(expected, result, "The list of lines read does not match the expectation");
    }

    /**
     * Verifies that the method closes the underlying InputStream after a successful read.
     */
    @Test
    void readInputStream_closesStreamOnSuccess() throws IOException {
        // GIVEN
        InputStream real = new ByteArrayInputStream("line1\nline2".getBytes());
        InputStream spy = spy(real);
        List<String> result = new ArrayList<>();
        // WHEN
        FileToBufferUtil.readInputStream(spy, result);
        // THEN
        assertEquals(List.of("line1", "line2"), result);
        // BufferedReader.close() should delegate to InputStream.close()
        verify(spy, times(1)).close();
    }

    @Test
    void readInputStream_propagatesIOExceptionFromRead()throws Exception {
        // GIVEN
        InputStream failing = spy(new ThrowOnReadInputStream());
        List<String> result = new ArrayList<>();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> FileToBufferUtil.readInputStream(failing, result));
        assertEquals("forced IO error", ex.getMessage());
        // The method does not reach the explicit close() call because the exception
        // escapes the while‑loop. Verify that close was *not* invoked.
        verify(failing, never()).close();
    }

    @Test
    void readInputStream_propagatesIOExceptionFromClose() {
        // GIVEN
        byte[] data = "line".getBytes();
        InputStream is = new ThrowOnCloseInputStream(data);
        List<String> result = new ArrayList<>();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> FileToBufferUtil.readInputStream(is, result));
        assertEquals("error while closing", ex.getMessage());
        // The list should contain the line read before the close failure.
        assertEquals(List.of("line"), result);
    }

    @Test
    void readInputStream_nullInputStream_throwsNullPointerException() {
        // GIVEN
        InputStream is = null;
        List<String> result = new ArrayList<>();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readInputStream(is, result));
    }

    @Test
    void readInputStream_nullList_throwsNullPointerException() {
        // GIVEN
        InputStream is = new ByteArrayInputStream("test".getBytes());
        List<String> result = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readInputStream(is, result));
    }

    @Test
    void readInputStream_unmodifiableList_throwsUnsupportedOperationException() {
        // GIVEN
        InputStream is = new ByteArrayInputStream("line1\nline2".getBytes());
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> FileToBufferUtil.readInputStream(is, unmodifiable));
    }
}