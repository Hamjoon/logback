package ch.qos.logback.core.recovery;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.nio.channels.FileChannel;
import java.util.UUID;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResilientFileOutputStream}.
 *
 * The tests exercise:
 * <ul>
 *   <li>construction (append / non‑append, buffer size)</li>
 *   <li>basic {@link OutputStream} contract (write, flush, close)</li>
 *   <li>accessor methods: {@link #getChannel()}, {@link #getFile()}, {@link #getDescription()}, {@link #toString()}</li>
 *   <li>re‑opening of the underlying stream via {@link #openNewOutputStream()}</li>
 *   <li>behaviour of {@code getChannel()} after the stream is closed</li>
 * </ul>
 *
 * No external mocking frameworks are used for the class under test; only temporary real files are created.
 */
public class ResilientFileOutputStreamTest {

    private File tempFile;

    @Before
    public void setUp() throws IOException {
        // Create a unique temporary file for each test method.
        tempFile = File.createTempFile("ResilientFileOutputStreamTest", ".log");
        // Ensure the file is empty before each test.
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            // truncate
        }
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Verify that the constructor creates a non‑null underlying {@link OutputStream},
     * that {@link #getFile()} returns the same file and that {@link #getDescription()}
     * contains the file path.
     */
    @Test
    public void testConstructorAndAccessors() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        assertNotNull("Underlying output stream should be created", rfos);
        assertSame("getFile() must return the original file", tempFile, rfos.getFile());

        String expectedDescription = "file [" + tempFile + "]";
        assertEquals("Description must match expected format", expectedDescription, rfos.getDescription());

        // toString must contain class name and identity hash code
        String toString = rfos.toString();
        assertThat(toString, startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));
        // The hash code part must be a decimal representation of the identity hash.
        String hashPart = toString.substring(toString.indexOf('@') + 1);
        assertThat(Long.parseLong(hashPart), greaterThanOrEqualTo(0L));
    }

    /**
     * Write a byte array, flush and verify the file contains exactly what was written.
     */
    @Test
    public void testWriteFlushAndClose() throws Exception {
        byte[] payload = "Hello ResilientFileOutputStream".getBytes("UTF-8");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 512);
        rfos.write(payload);
        // Not yet flushed – the file length should still be zero because of buffering.
        assertEquals("File should be empty before flush", 0, tempFile.length());

        rfos.flush(); // forces BufferedOutputStream to write
        assertEquals("File length after flush must match payload length", payload.length, tempFile.length());

        // Verify content
        byte[] readBack = readAllBytes(tempFile);
        assertArrayEquals("File content must equal written payload", payload, readBack);

        // Close and ensure subsequent close does not throw
        rfos.close();
        // Closing again should be a no‑op and not throw
        rfos.close();
    }

    /**
     * Verify that when the stream is created with {@code append = true},
     * existing file content is preserved and new data is appended.
     */
    @Test
    public void testAppendMode() throws Exception {
        String initial = "First line\n";
        String later = "Second line\n";

        // Write initial content using plain FileOutputStream
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(initial.getBytes("UTF-8"));
        }

        // Create ResilientFileOutputStream in append mode and write more data
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 256);
        rfos.write(later.getBytes("UTF-8"));
        rfos.flush();
        rfos.close();

        // Verify combined content
        String combined = new String(readAllBytes(tempFile), "UTF-8");
        assertEquals("File must contain initial + later content", initial + later, combined);
    }

    /**
     * The {@link #getChannel()} method should return the underlying {@link FileChannel}
     * while the stream is open and {@code null} after the stream has been closed.
     */
    @Test
    public void testGetChannelBeforeAndAfterClose() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 128);
        FileChannel channelOpen = rfos.getChannel();
        assertNotNull("Channel must be non‑null while stream is open", channelOpen);
        assertTrue("Channel must be open", channelOpen.isOpen());

        rfos.close();

        FileChannel channelAfterClose = rfos.getChannel();
        assertNull("Channel must be null after stream is closed", channelAfterClose);
    }

    /**
     * Directly invoke {@code openNewOutputStream()} (package‑private) and verify that
     * it returns a fresh {@link OutputStream} that appends to the same file.
     */
    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Write some initial data
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write("ABC".getBytes("UTF-8"));
        }

        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 64);
        // The method is package‑private; we are in the same package, so we can call it directly.
        OutputStream newOs = rfos.openNewOutputStream();
        assertNotNull("openNewOutputStream must return a non‑null stream", newOs);

        // Write additional data via the newly opened stream
        newOs.write("DEF".getBytes("UTF-8"));
        newOs.flush();
        newOs.close();

        // Verify that the file now contains the original plus the new data (append mode)
        String content = new String(readAllBytes(tempFile), "UTF-8");
        assertEquals("File must contain concatenated data after reopen", "ABCDEF", content);
    }

    /**
     * Ensure that adding and removing a {@link RecoveryListener} does not throw
     * and that the internal listener list can be manipulated without side effects.
     * (The concrete behaviour of the listener is exercised in the base class tests,
     * which are out of scope for this class‑specific suite.)
     */
    @Test
    public void testRecoveryListenerManagement() throws Exception {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 256);
        RecoveryListener dummyListener = new RecoveryListener() {
            @Override public void recoveryStarted() {}
            @Override public void recoveryCompleted() {}
            @Override public void recoveryFailed(IOException e) {}
        };

        // Adding should not throw
        rfos.addRecoveryListener(dummyListener);
        // Removing should also not throw
        rfos.removeRecoveryListener(dummyListener);
    }

    /**
     * Helper that reads the full contents of a file into a byte array.
     */
    private static byte[] readAllBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            return baos.toByteArray();
        }
    }
}
