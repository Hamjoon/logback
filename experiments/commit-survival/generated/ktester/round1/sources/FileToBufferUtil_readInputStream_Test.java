package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;

@ExtendWith(MockitoExtension.class)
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
            // corrected signature
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * Verify that {@code readInputStream} correctly reads all lines from the supplied
     * {@link InputStream} and stores them in the provided list.
     */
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

    /**
     * Verify that {@code readInputStream} closes the supplied {@link InputStream}
     * after reading.  We use a custom {@link ByteArrayInputStream} that records
     * whether {@code close()} has been called.
     */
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

    /**
     * Passing a {@code null} {@link InputStream} should result in a
     * {@link NullPointerException} when the {@link InputStreamReader}
     * is constructed.
     */
    @Test
    void testReadInputStream_NullInputStream() {
        // given
        InputStream is = null;
        List<String> list = new ArrayList<>();
        // when / then
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readInputStream(is, list), "Null InputStream should cause NullPointerException");
    }

    /**
     * Passing a {@code null} {@link List} should cause a
     * {@link NullPointerException} when the method attempts to add a line.
     */
    @Test
    void testReadInputStream_NullStringList() {
        // given
        InputStream is = new ByteArrayInputStream(new byte[0]);
        List<String> list = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readInputStream(is, list), "Null List should cause NullPointerException");
    }

    /**
     * An {@link InputStream} that throws an {@link IOException} on read
     * should propagate that exception out of {@code readInputStream}.
     */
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

    /**
     * An {@link InputStream} whose {@code close()} method throws an {@link IOException}
     * should cause {@code readInputStream} to throw that exception after
     * successfully reading the content.
     */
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
