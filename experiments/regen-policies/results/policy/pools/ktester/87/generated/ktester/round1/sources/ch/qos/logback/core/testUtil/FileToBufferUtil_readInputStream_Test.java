package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileToBufferUtil_readInputStream_Test {

    /**
     * Shared resources that could be reused across tests
     */
    private List<String> resultList;

    /* --------------------------------------------------------------------- *
     *  Helper class that records whether close() has been invoked           *
     * --------------------------------------------------------------------- */
    private static class TrackingInputStream extends InputStream {

        private final InputStream delegate;

        private boolean closed = false;

        TrackingInputStream(InputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }

        @Override
        public int read(byte[] b) throws IOException {
            return delegate.read(b);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return delegate.read(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resultList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list to avoid accidental cross‑test contamination
        resultList.clear();
    }

    private static Stream<Arguments> normalInputProvider() {
        return Stream.of(Arguments.of("Single line without terminating newline", new ByteArrayInputStream("single line without newline".getBytes(StandardCharsets.UTF_8)), Collections.singletonList("single line without newline")), Arguments.of("Multiple lines separated by '\\n'", new ByteArrayInputStream("first line\nsecond line\nthird line".getBytes(StandardCharsets.UTF_8)), Arrays.asList("first line", "second line", "third line")), Arguments.of("Empty line between two non‑empty lines", new ByteArrayInputStream("line1\n\nline3".getBytes(StandardCharsets.UTF_8)), Arrays.asList("line1", "", "line3")), Arguments.of("Unicode characters (snowman and emoji) are preserved", new ByteArrayInputStream("unicode \u2603 and emojis \uD83D\uDE00".getBytes(StandardCharsets.UTF_8)), Collections.singletonList("unicode \u2603 and emojis \uD83D\uDE00")));
    }

    /**
     * Verify that a normal InputStream containing several lines is read correctly
     * and each line is added to the supplied list.
     */
    @Test
    void shouldReadAllLinesFromInputStream() throws IOException {
        // given
        String content = "first line\nsecond line\r\nthird line\n";
        InputStream is = new ByteArrayInputStream(content.getBytes());
        // when
        FileToBufferUtil.readInputStream(is, resultList);
        // then
        List<String> expected = Arrays.asList("first line", "second line", "third line");
        assertEquals(expected, resultList);
    }

    /**
     * An empty InputStream should result in an empty list and should not throw.
     */
    @Test
    void shouldHandleEmptyInputStream() throws IOException {
        // given
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        // when
        FileToBufferUtil.readInputStream(empty, resultList);
        // then
        assertTrue(resultList.isEmpty(), "Result list should be empty for an empty stream");
    }

    /**
     * The method must close the BufferedReader (and thus the underlying stream).
     * We verify this by providing a custom InputStream that records when close() is called.
     */
    @Test
    void shouldCloseInputStreamAfterReading() throws IOException {
        // given
        String content = "a\nb";
        TrackingInputStream tracking = new TrackingInputStream(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
        // when
        FileToBufferUtil.readInputStream(tracking, resultList);
        // then
        assertTrue(tracking.isClosed(), "InputStream should be closed after readInputStream finishes");
        assertEquals(Arrays.asList("a", "b"), resultList);
    }

    /**
     * If the underlying InputStream throws an IOException while reading,
     * the method should propagate the exception.
     */
    @Test
    void shouldPropagateIOExceptionFromInputStream() throws IOException {
        // given
        InputStream faulty = mock(InputStream.class);
        // Simulate EOF after the first call to read()
        when(faulty.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("simulated read failure"));
        // when / then
        IOException thrown = assertThrows(IOException.class, () -> FileToBufferUtil.readInputStream(faulty, resultList));
        assertEquals("simulated read failure", thrown.getMessage());
    }

    /**
     * Reads various kinds of valid input streams and checks that each line
     * (including empty lines and Unicode characters) is added to the supplied list.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalInputProvider")
    void shouldReadInputStreamNormal(String description, InputStream is, List<String> expected) throws IOException {
        // when
        FileToBufferUtil.readInputStream(is, resultList);
        // then
        assertEquals(expected, resultList, description);
    }

    @Test
    void shouldThrowNPEWhenInputStreamIsNull() {
        // given
        InputStream is = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readInputStream(is, resultList), "Passing a null InputStream must cause NullPointerException");
    }

    @Test
    void shouldThrowNPEWhenListIsNull() {
        // given
        InputStream is = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));
        List<String> nullList = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readInputStream(is, nullList), "Passing a null list must cause NullPointerException");
    }

    @Test
    void shouldPropagateIOExceptionFromClose() {
        // given: an InputStream whose close() throws IOException
        InputStream is = new InputStream() {

            // EOF immediately
            @Override
            public int read() throws IOException {
                return -1;
            }

            @Override
            public void close() throws IOException {
                throw new IOException("forced close failure");
            }
        };
        // when / then
        IOException thrown = assertThrows(IOException.class, () -> FileToBufferUtil.readInputStream(is, resultList));
        assertEquals("forced close failure", thrown.getMessage());
    }
}