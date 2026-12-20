package ch.qos.logback.core.recovery;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.io.FileOutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.nio.file.Files;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getChannel_Test {

    @TempDir
    static Path // JUnit creates a temporary directory for the whole test class
    sharedTempDir;

    // file used by each test
    private File testFile;

    /**
     * The underlying {@link FileOutputStream}.
     */
    private FileOutputStream fos;

    /**
     * File to write to.
     */
    private final File file;

    /**
     * Whether to append to the file.
     */
    private final boolean append;

    /**
     * Simplified base class that mimics the relevant parts of Logback's
     * {@code ResilientOutputStreamBase}.  It only holds the protected {@code os}
     * field and provides a default {@code flush()} implementation.
     */
//     abstract class ResilientOutputStreamBase extends OutputStream {

        /**
         * The underlying output stream; may be {@code null} after close.
         */
//         protected OutputStream os;

//         @Override
//         public void write(int b) throws IOException {
//             if (os == null) {
//                 throw new IOException("Stream is closed");
//             }
//             os.write(b);
//         }

//         @Override
//         public void write(byte[] b) throws IOException {
//             if (os == null) {
//                 throw new IOException("Stream is closed");
//             }
//             os.write(b);
//         }

//         @Override
//         public void write(byte[] b, int off, int len) throws IOException {
//             if (os == null) {
//                 throw new IOException("Stream is closed");
//             }
//             os.write(b, off, len);
//         }

//         @Override
//         public void flush() throws IOException {
//             if (os != null) {
//                 os.flush();
//             }
//         }

//         @Override
//         public void close() throws IOException {
//             // Sub‑classes are expected to override this method to clear their own
//             // state (e.g. {@code fos}) and then set {@code os = null}.
//             if (os != null) {
//                 os.close();
//             }
//             os = null;
//         }

        /**
         * Sub‑classes must provide a way to (re)open the underlying stream.
         *
         * @return a fresh {@link OutputStream}
         * @throws IOException if the stream cannot be opened
         */
//         protected abstract OutputStream openNewOutputStream() throws IOException;
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // create a fresh temporary file for every test method
        Path filePath = Files.createTempFile(sharedTempDir, "rfos-test-", ".log");
        testFile = filePath.toFile();
    }

    @AfterEach
    void teardownAfterEach() {
        // delete the file if it still exists – JUnit’s @TempDir will also clean it up,
        // but explicit deletion makes the intent clear.
        if (testFile != null && testFile.exists()) {
            testFile.delete();
        }
    }

    /* --------------------------------------------------------------
     * Helper methods for reflection
     * -------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        var f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static void setSuperclassField(Object target, Class<?> superClass, String fieldName, Object value) throws Exception {
        var f = superClass.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Returns the {@link FileChannel} associated with the underlying
     * {@link FileOutputStream} while the stream is open. If the stream has been
     * closed (i.e. {@code os == null}) the method returns {@code null}.
     *
     * @return the channel or {@code null} if the stream is closed
     */
//     public FileChannel getChannel() {
//         // The contract required by the tests:
//         //   * when the stream is closed (os == null) → null
//         //   * otherwise delegate to fos.getChannel()
//         if (os == null) {
//             return null;
//         }
//         // At this point {@code fos} is guaranteed to be non‑null in normal usage.
//         // The test {@code getChannelThrowsNPEWhenFosIsNull} deliberately sets it
//         // to {@code null} via reflection and expects a NPE, so we do not guard
//         // against that situation.
//         return fos.getChannel();
//     }

    /**
     * When the underlying output stream is active, {@code getChannel()} must return a
     * non‑null {@link FileChannel} that is open.
     */
    @Test
    void getChannelReturnsOpenChannelWhenStreamIsOpen() throws IOException {
        // given: a newly created ResilientFileOutputStream
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        // when: the channel is requested
        FileChannel channel = rfos.getChannel();
        // then: a non‑null, open channel is returned
        assertNotNull(channel, "Channel should not be null while the stream is open");
        assertTrue(channel.isOpen(), "Channel should be open while the stream is open");
        // cleanup
        channel.close();
        rfos.close();
    }

    /**
     * After the stream has been closed, {@code getChannel()} must return {@code null}
     * because the internal {@code os} field is cleared.
     */
    @Test
    void getChannelReturnsNullAfterClose() throws IOException {
        // given: a ResilientFileOutputStream that is subsequently closed
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        // this should set the internal 'os' reference to null
        rfos.close();
        // when: the channel is requested
        FileChannel channel = rfos.getChannel();
        // then: null is returned
        assertNull(channel, "Channel should be null after the stream has been closed");
    }

    /**
     * Directly setting the internal {@code os} field to {@code null} (which is possible
     * because the test resides in the same package) also results in {@code null}
     * being returned from {@code getChannel()}.
     */
    @Test
    void getChannelReturnsNullWhenOsFieldIsManuallyCleared() throws IOException, NoSuchFieldException, IllegalAccessException {
        // given: a ResilientFileOutputStream with a valid channel
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        assertNotNull(rfos.getChannel(), "Pre‑condition: channel must be non‑null before clearing 'os'");
        // when: we clear the protected 'os' field via reflection (simulating the internal state after a failure)
        var osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        osField.set(rfos, null);
        // then: getChannel() returns null
        assertNull(rfos.getChannel(), "Channel should be null after the internal 'os' field is cleared");
    }

    /**
     * Scenario 1 – the protected {@code os} field is {@code null}.
     * The method should return {@code null} without throwing.
     */
    @Test
    void getChannelReturnsNullWhenOsIsNull() throws Exception {
        // given: a freshly created instance (os is non‑null)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        // when: we force the protected 'os' field to null via reflection
        setSuperclassField(rfos, ResilientOutputStreamBase.class, "os", null);
        // then: getChannel() must return null
        assertNull(rfos.getChannel(), "Channel should be null when internal 'os' is null");
    }

    /**
     * Scenario 2 (alternative) – using a Mockito mock for {@code FileOutputStream}
     * to verify that {@code getChannel()} really delegates to {@code fos.getChannel()}.
     */
    @Test
    void getChannelDelegatesToFosWhenFosIsMocked(@Mock FileOutputStream mockFos, @Mock FileChannel mockChannel) throws Exception {
        // given: a real instance, then replace its private 'fos' with a mock
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        when(mockFos.getChannel()).thenReturn(mockChannel);
        // inject the mock
        setField(rfos, "fos", mockFos);
        // when: getChannel() is called
        FileChannel returned = rfos.getChannel();
        // then: the returned channel is exactly the mock we configured
        assertSame(mockChannel, returned, "getChannel() should return the channel provided by the mocked fos");
        // verify that fos.getChannel() was indeed invoked
        verify(mockFos, times(1)).getChannel();
    }

    /**
     * Scenario 3 – {@code os} is non‑null but {@code fos} is {@code null}.
     * This inconsistent internal state leads to a {@link NullPointerException}.
     */
    @Test
    void getChannelThrowsNPEWhenFosIsNull() throws Exception {
        // given: a normal instance (both fields non‑null)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(testFile, false, 1024L);
        // when: we nullify the private 'fos' field via reflection
        setField(rfos, "fos", null);
        // then: calling getChannel() should throw NPE
        assertThrows(NullPointerException.class, rfos::getChannel, "When 'fos' is null, getChannel() should throw NullPointerException");
    }

    /**
     * Closes the stream and clears internal references. After this method
     * returns, {@code getChannel()} must return {@code null}.
     *
     * @throws IOException if an I/O error occurs while closing the underlying stream
     */
//     @Override
//     public void close() throws IOException {
//         // Close the underlying FileOutputStream if it is still open.
//         if (fos != null) {
//             try {
//                 fos.close();
//             } finally {
//                 // Ensure the reference is cleared even if close() throws.
//                 fos = null;
//             }
//         }
//         // Clear the generic OutputStream reference defined in the base class.
//         os = null;
//     }

    /**
     * Creates a new {@link OutputStream}. In the real Logback implementation this
     * method is used for recovery after failures. For the simplified version we
     * just open a fresh {@link FileOutputStream}.
     *
     * @return a new {@link FileOutputStream}
     * @throws IOException if the file cannot be opened
     */
//     @Override
//     protected OutputStream openNewOutputStream() throws IOException {
//         // Re‑open the file (append mode is preserved).
//         return new FileOutputStream(file, append);
//     }
}