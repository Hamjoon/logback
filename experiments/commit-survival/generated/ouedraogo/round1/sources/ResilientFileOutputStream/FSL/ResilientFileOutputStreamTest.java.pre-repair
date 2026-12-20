package ch.qos.logback.core.recovery;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit 4 test suite for {@link ResilientFileOutputStream}.
 * The tests cover:
 * <ul>
 *   <li>Construction and basic getters</li>
 *   <li>Channel handling before and after close</li>
 *   <li>File description string</li>
 *   <li>Appending behavior via {@code openNewOutputStream()}</li>
 *   <li>Inherited {@code OutputStream} contract (write, flush, close)</li>
 *   <li> {@code toString()} format validation</li>
 * </ul>
 */
public class ResilientFileOutputStreamTest {

    private Path tempFilePath;
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        // Create a temporary file that will be automatically deleted on JVM exit.
        tempFilePath = Files.createTempFile("resilient-test-", ".log");
        tempFile = tempFilePath.toFile();
        tempFile.deleteOnExit();
    }

    @After
    public void tearDown() throws IOException {
        // Ensure the file is removed after each test.
        Files.deleteIfExists(tempFilePath);
    }

    /**
     * Verify that the constructor correctly stores the file reference
     * and that {@code getFile()} returns the same instance.
     */
    @Test
    public void testConstructorAndGetFile() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        assertSame("getFile() should return the file passed to the constructor", tempFile, rfos.getFile());
        rfos.close();
    }

    /**
     * The {@code getChannel()} method should return the underlying
     * {@link FileChannel} while the stream is open and {@code null} after
     * the stream has been closed.
     */
    @Test
    public void testGetChannelLifecycle() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 512);
        FileChannel channelBeforeClose = rfos.getChannel();
        assertNotNull("Channel must be non‑null while stream is open", channelBeforeClose);
        assertTrue("Channel must be open", channelBeforeClose.isOpen());

        rfos.close();

        // After close the internal BufferedOutputStream (os) is expected to be null,
        // causing getChannel() to return null.
        assertNull("Channel should be null after the stream is closed", rfos.getChannel());
    }

    /**
     * {@code getDescription()} must return a string of the form
     * {@code "file [<file>]"}.  The test checks both format and exact content.
     */
    @Test
    public void testGetDescription() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 256);
        String expected = "file [" + tempFile + "]";
        assertEquals("Description must match expected format", expected, rfos.getDescription());
        rfos.close();
    }

    /**
     * Verify that {@code openNewOutputStream()} opens the file in append mode.
     * The test writes initial content, reopens the stream via the protected method,
     * writes additional content, and finally checks that the file contains the
     * concatenated data.
     */
    @Test
    public void testOpenNewOutputStreamAppends() throws IOException {
        // Write initial data using the original instance (append = false)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 128);
        String first = "first line\n";
        rfos.write(first.getBytes(StandardCharsets.UTF_8));
        rfos.flush();
        rfos.close();

        // Re‑open using the package‑private method, which always opens in append mode.
        ResilientFileOutputStream rfos2 = new ResilientFileOutputStream(tempFile, false, 128);
        OutputStream appendedStream = rfos2.openNewOutputStream();
        String second = "second line\n";
        appendedStream.write(second.getBytes(StandardCharsets.UTF_8));
        appendedStream.flush();
        appendedStream.close();
        rfos2.close();

        // Verify that the file now contains both lines in order.
        String fileContent = new String(Files.readAllBytes(tempFilePath), StandardCharsets.UTF_8);
        assertEquals("File should contain both lines concatenated", first + second, fileContent);
    }

    /**
     * Ensure that writing via the {@link ResilientFileOutputStream} (inherited
     * from {@link OutputStream}) correctly stores data in the underlying file.
     */
    @Test
    public void testWriteFlushAndClose() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 64);
        String payload = "payload‑12345";
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);

        // Write byte‑by‑byte using the overridden {@code write(int)} method.
        for (byte b : bytes) {
            rfos.write(b);
        }
        rfos.flush();
        rfos.close();

        String fileContent = new String(Files.readAllBytes(tempFilePath), StandardCharsets.UTF_8);
        assertEquals("File content must match written payload", payload, fileContent);
    }

    /**
     * Test that {@code toString()} follows the exact pattern
     * {@code "c.q.l.c.recovery.ResilientFileOutputStream@<hashcode>"} where
     * {@code <hashcode>} equals {@link System#identityHashCode(Object)}.
     */
    @Test
    public void testToStringFormat() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 256);
        String txt = rfos.toString();

        // Expected prefix
        String expectedPrefix = "c.q.l.c.recovery.ResilientFileOutputStream@";
        assertTrue("toString() must start with the expected prefix", txt.startsWith(expectedPrefix));

        // Extract the hashcode part and compare with System.identityHashCode
        String hashPart = txt.substring(expectedPrefix.length());
        int parsedHash = Integer.parseInt(hashPart);
        assertEquals("Hashcode in toString must match System.identityHashCode",
                System.identityHashCode(rfos), parsedHash);
        rfos.close();
    }

    /**
     * Confirm that the stream respects the {@code append} flag supplied to the
     * constructor: when {@code true} the file is opened in append mode,
     * when {@code false} the file is truncated.
     */
    @Test
    public void testAppendFlagBehavior() throws IOException {
        // Write initial content with append = false (should truncate any existing data)
        try (ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 128)) {
            rfos.write("initial".getBytes(StandardCharsets.UTF_8));
        }

        // Re‑open with append = true and add more data
        try (ResilientFileOutputStream rfosAppend = new ResilientFileOutputStream(tempFile, true, 128)) {
            rfosAppend.write("‑appended".getBytes(StandardCharsets.UTF_8));
        }

        String finalContent = new String(Files.readAllBytes(tempFilePath), StandardCharsets.UTF_8);
        assertEquals("When opened with append=true the new data must be appended",
                "initial‑appended", finalContent);
    }

    /**
     * Verify that calling {@code openNewOutputStream()} on a stream that has already
     * been closed does not throw an exception and still returns a functional
     * {@link OutputStream}. This mirrors the recovery behaviour expected by the
     * base class.
     */
    @Test
    public void testOpenNewOutputStreamAfterClose() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 64);
        rfos.close(); // Simulate a failure / closure

        // The method should still be callable; it creates a fresh BufferedOutputStream.
        OutputStream newOs = rfos.openNewOutputStream();
        String extra = "after‑close";
        newOs.write(extra.getBytes(StandardCharsets.UTF_8));
        newOs.flush();
        newOs.close();

        String fileContent = new String(Files.readAllBytes(tempFilePath), StandardCharsets.UTF_8);
        assertEquals("Content written after close must be present", extra, fileContent);
    }
}
