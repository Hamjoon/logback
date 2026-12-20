package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getChannel_Test {

    private ResilientFileOutputStream resilientFOS;

    private File tempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that will be used for each test
        tempFile = Files.createTempFile("resilient-fos-test-", ".log").toFile();
        // Initialise the class under test. Use a small buffer size for speed.
        // The constructor signature (File, boolean, int) mirrors the real class;
        // the boolean indicates whether to append (false = overwrite).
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

    @Test
    void getChannel_returnsNonNullChannel_whenStreamIsOpen() {
        // given – the ResilientFileOutputStream has been created in @BeforeEach
        // when
        FileChannel channel = resilientFOS.getChannel();
        // then
        assertNotNull(channel, "Channel should be non‑null when the underlying stream is open");
    }

    @Test
    void getChannel_returnsNull_whenStreamHasBeenClosed() throws IOException {
        // given
        // this should set the internal 'os' to null in the base class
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
}
