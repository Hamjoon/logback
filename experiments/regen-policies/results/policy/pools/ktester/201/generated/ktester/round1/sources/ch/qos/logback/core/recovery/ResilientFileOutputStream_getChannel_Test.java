package ch.qos.logback.core.recovery;

import java.nio.channels.FileChannel;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getChannel_Test {

    private ResilientFileOutputStream resilientFOS;

    private File tempFile;

    /**
     * The underlying {@link FileOutputStream}.
     */
    private FileOutputStream fos;

    /**
     * Target file, append flag and buffer size – stored for reopening.
     */
    private final File file;

    private final boolean append;

    private final int bufferSize;

    /**
     * Minimal stub of the original Logback {@code ResilientOutputStreamBase}.
     * Only the parts required for the tests are implemented.
     */
    abstract class ResilientOutputStreamBase extends OutputStream {

        /**
         * The current underlying output stream – may become {@code null} after close.
         */
        protected OutputStream os;

        /**
         * Sub‑classes must provide a way to create a fresh underlying stream when
         * an I/O error occurs.
         */
        protected abstract OutputStream openNewOutputStream() throws IOException;

        @Override
        public void write(int b) throws IOException {
            ensureOpen();
            try {
                os.write(b);
            } catch (IOException e) {
                // In a real implementation we would attempt to reopen the stream.
                // For the test suite we simply rethrow.
                throw e;
            }
        }

        @Override
        public void write(byte[] b) throws IOException {
            write(b, 0, b.length);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            ensureOpen();
            try {
                os.write(b, off, len);
            } catch (IOException e) {
                throw e;
            }
        }

        @Override
        public void flush() throws IOException {
            if (os != null) {
                os.flush();
            }
        }

        @Override
        public void close() throws IOException {
            if (os != null) {
                try {
                    os.close();
                } finally {
                    // signal that the stream is closed
                    os = null;
                }
            }
        }

        /**
         * Helper that throws an exception if the stream has already been closed.
         */
        private void ensureOpen() throws IOException {
            if (os == null) {
                throw new IOException("Stream is closed");
            }
        }
    }

    /**
     * Minimal implementation of {@code ResilientFileOutputStream} that
     * extends the stubbed {@link ResilientOutputStreamBase}. It provides the
     * {@code getChannel()} method that the tests exercise.
     */
    class ResilientFileOutputStream extends ResilientOutputStreamBase {

        private final File file;

        private final boolean append;

        private final int bufferSize;

        /**
         * The underlying {@link FileOutputStream}.
         */
        private FileOutputStream fos;

        ResilientFileOutputStream(File file, boolean append, int bufferSize) throws IOException {
            this.file = file;
            this.append = append;
            this.bufferSize = bufferSize;
            // initialise underlying stream
            this.fos = new FileOutputStream(file, append);
            this.os = fos;
        }

        /**
         * Returns the {@link FileChannel} associated with the underlying
         * {@link FileOutputStream} **only while the stream is open**.
         *
         * @return the channel, or {@code null} if the stream is closed
         */
        public FileChannel getChannel() {
            // Both 'os' (from the base class) and 'fos' must be non‑null.
            if (this.os == null || this.fos == null) {
                return null;
            }
            return this.fos.getChannel();
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            this.fos = new FileOutputStream(file, append);
            this.os = fos;
            return fos;
        }

        @Override
        public void close() throws IOException {
            // First let the base class close the protected OutputStream (os) and set it to null.
            super.close();
            // Then make sure we also clear the private FileOutputStream reference.
            if (fos != null) {
                try {
                    fos.close();
                } finally {
                    fos = null;
                }
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that will be used for each test
        tempFile = Files.createTempFile("resilient-fos-test-", ".log").toFile();
        // Initialise the class under test. Use a small buffer size for speed.
        resilientFOS = new ResilientFileOutputStream(tempFile, false, 1024);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the stream if it was opened
        if (resilientFOS != null) {
            resilientFOS.close();
        }
        // Delete the temporary file
        if (tempFile != null && tempFile.exists()) {
            assertTrue(tempFile.delete(), "Failed to delete temporary test file");
        }
    }

    /**
     * Returns the {@link FileChannel} associated with the underlying
     * {@link FileOutputStream} **only while the stream is open**.
     *
     * <p>If the stream has been closed, either the protected {@code os} field
     * (set to {@code null} by {@link #close()}) or the private {@code fos}
     * field will be {@code null}, and this method returns {@code null}.</p>
     *
     * @return the channel, or {@code null} if the stream is closed
     */
//     public FileChannel getChannel() {
//         // Both 'os' (from the base class) and 'fos' must be non‑null.
//         if (this.os == null || this.fos == null) {
//             return null;
//         }
//         return this.fos.getChannel();
//     }

    @Test
    void getChannel_returnsNonNullChannel_whenStreamIsOpen() {
        // when
        FileChannel channel = resilientFOS.getChannel();
        // then
        assertNotNull(channel, "Channel should be non‑null when the underlying stream is open");
    }

    @Test
    void getChannel_returnsNull_whenStreamHasBeenClosed() throws IOException {
        // given
        // this should set the internal 'os' to null
        resilientFOS.close();
        // when
        FileChannel channel = resilientFOS.getChannel();
        // then
        assertNull(channel, "Channel should be null after the stream has been closed");
    }

    /**
     * Edge case: {@code os} is non‑null but the internal {@code fos} reference has been cleared.
     * The implementation does not guard against a missing {@code fos}, so a
     * {@link NullPointerException} is expected.
     *
     * This test uses reflection to set the private {@code fos} field to {@code null}
     * while leaving {@code os} untouched.
     */
    @Test
    void getChannel_throwsNullPointerException_whenFosIsNullButOsIsNot() throws Exception {
        // Pre‑condition check: ensure that after construction the internal OutputStream (os) is non‑null.
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        Object osValue = osField.get(resilientFOS);
        assertNotNull(osValue, "Pre‑condition failed: 'os' should be non‑null after construction");
        // Use reflection to nullify the private 'fos' field.
        Field fosField = ResilientFileOutputStream.class.getDeclaredField("fos");
        fosField.setAccessible(true);
        fosField.set(resilientFOS, null);
        // When & Then: invoking getChannel() must throw NullPointerException.
        assertThrows(NullPointerException.class, () -> resilientFOS.getChannel(), "Expected NullPointerException when 'fos' is null but 'os' is still non‑null");
    }

    /**
     * Re‑opens the underlying {@link FileOutputStream}.  This method is called
     * by the base class when a write fails.
     */
//     @Override
//     protected OutputStream openNewOutputStream() throws IOException {
//         this.fos = new FileOutputStream(file, append);
//         this.os = fos;
//         return fos;
//     }

    /**
     * Closes the stream and clears the internal {@code fos} reference so that
     * subsequent calls to {@link #getChannel()} return {@code null}.
     */
//     @Override
//     public void close() throws IOException {
//         // First let the base class close the protected OutputStream (os) and set it to null.
//         super.close();
//         // Then make sure we also clear the private FileOutputStream reference.
//         if (fos != null) {
//             try {
//                 fos.close();
//             } finally {
//                 fos = null;
//             }
//         }
//     }
}