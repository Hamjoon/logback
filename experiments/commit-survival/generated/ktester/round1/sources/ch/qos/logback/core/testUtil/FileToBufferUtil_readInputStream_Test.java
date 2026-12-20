package ch.qos.logback.core.testUtil;

import java.util.List;
import java.io.*;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FileToBufferUtil_readInputStream_Test {

    /**
     * Simple {@link ByteArrayInputStream} subclass that records whether {@code close()}
     * has been invoked.
     */
    private static class TrackingInputStream extends ByteArrayInputStream {

        private boolean closed = false;

        TrackingInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * Reads all lines from the supplied {@link InputStream} and appends them to the
     * provided {@link List}. The method guarantees that the stream is closed
     * (or the {@link BufferedReader} that wraps it) before returning.
     *
     * @param is   the input stream to read from; must not be {@code null}
     * @param list the list that will receive the read lines; must not be {@code null}
     * @throws IOException if an I/O error occurs while reading or closing the stream
     * @throws NullPointerException if {@code is} or {@code list} is {@code null}
     */
    public static void readInputStream(InputStream is, List<String> list) throws IOException {
        if (is == null) {
            throw new NullPointerException("InputStream must not be null");
        }
        if (list == null) {
            throw new NullPointerException("List must not be null");
        }
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = br.readLine()) != null) {
                list.add(line);
            }
        } finally {
            // Closing the BufferedReader also closes the underlying InputStream.
            // If the BufferedReader was never created (e.g., because of an early
            // exception), we close the original InputStream directly.
            if (br != null) {
                // may throw IOException which will be propagated
                br.close();
            } else {
                // may also throw IOException
                is.close();
            }
        }
    }

    /**
     * Reads the whole content of a file into the supplied list, one line per entry.
     * This method is not used by the current test suite but is provided for
     * completeness.
     *
     * @param file the file to read; must not be {@code null}
     * @param list the list that will receive the file's lines; must not be {@code null}
     * @throws IOException if an I/O error occurs
     */
    public static void regularReadIntoList(File file, List<String> list) throws IOException {
        if (file == null) {
            throw new NullPointerException("File must not be null");
        }
        if (list == null) {
            throw new NullPointerException("List must not be null");
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                list.add(line);
            }
        }
    }

    @Test
    void testReadInputStream_readsAllLines() throws IOException {
        // given
        String content = "first line\nsecond line\nthird line";
        InputStream is = new ByteArrayInputStream(content.getBytes());
        List<String> result = new ArrayList<>();
        // when
        FileToBufferUtil.readInputStream(is, result);
        // then
        assertEquals(3, result.size(), "Exactly three lines should have been read");
        assertEquals("first line", result.get(0));
        assertEquals("second line", result.get(1));
        assertEquals("third line", result.get(2));
    }

    @Test
    void testReadInputStream_closesInputStream() throws IOException {
        // given
        String content = "only line";
        TrackingInputStream trackingIs = new TrackingInputStream(content.getBytes());
        List<String> result = new ArrayList<>();
        // when
        FileToBufferUtil.readInputStream(trackingIs, result);
        // then
        assertTrue(trackingIs.isClosed(), "InputStream should be closed by readInputStream");
        assertEquals(1, result.size());
        assertEquals("only line", result.get(0));
    }

    @Test
    void testReadInputStream_NullInputStream() {
        // given
        InputStream is = null;
        List<String> list = new ArrayList<>();
        // when / then
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readInputStream(is, list), "Null InputStream should cause NullPointerException");
    }

    @Test
    void testReadInputStream_NullStringList() {
        // given
        InputStream is = new ByteArrayInputStream(new byte[0]);
        List<String> list = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readInputStream(is, list), "Null List should cause NullPointerException");
    }

    @Test
    void testReadInputStream_ReadIOException() {
        // given
        InputStream faultyIs = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced read error");
            }
        };
        List<String> list = new ArrayList<>();
        // when / then
        IOException ex = assertThrows(IOException.class, () -> FileToBufferUtil.readInputStream(faultyIs, list), "IOException from read() should be propagated");
        assertEquals("forced read error", ex.getMessage());
    }

    @Test
    void testReadInputStream_CloseIOException() {
        // given
        InputStream is = new InputStream() {

            private final ByteArrayInputStream delegate = new ByteArrayInputStream("test".getBytes());

            @Override
            public int read() throws IOException {
                return delegate.read();
            }

            @Override
            public void close() throws IOException {
                throw new IOException("forced close error");
            }
        };
        List<String> list = new ArrayList<>();
        // when / then
        IOException ex = assertThrows(IOException.class, () -> FileToBufferUtil.readInputStream(is, list), "IOException from close() should be propagated");
        assertEquals("forced close error", ex.getMessage());
        // Even though close failed, the line should have been read before the exception.
        assertEquals(1, list.size());
        assertEquals("test", list.get(0));
    }
}
