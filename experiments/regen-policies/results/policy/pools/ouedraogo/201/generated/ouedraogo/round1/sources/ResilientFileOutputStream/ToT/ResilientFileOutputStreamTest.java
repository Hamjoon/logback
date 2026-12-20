package ch.qos.logback.core.recovery;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.*;
import java.nio.channels.FileChannel;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResilientFileOutputStream}.
 *
 * The tests are written from the perspective of three independent “experts”.
 * Each expert contributes one test per public (or package‑private) method.
 * The suite therefore covers:
 *
 * <ul>
 *   <li>Construction and basic write/flush behavior</li>
 *   <li>{@link #getChannel()}</li>
 *   <li>{@link #getFile()}</li>
 *   <li>{@link #getDescription()}</li>
 *   <li>{@link #openNewOutputStream()}</li>
 *   <li>{@link #toString()}</li>
 *   <li>Edge‑case error handling (non‑existent directory)</li>
 * </ul>
 *
 * No mocking frameworks are used – real {@link File} and stream objects are
 * created.  All tests run in the same package as the class under test, which
 * allows access to the package‑private {@code openNewOutputStream()} method.
 */
public class ResilientFileOutputStreamTest {

    /** Temporary file used by most tests – created fresh for each test method. */
    private File tempFile;

    /** Small buffer size – we keep it tiny to force buffer flushes in the tests. */
    private static final int BUFFER_SIZE = 8;

    @Before
    public void setUp() throws IOException {
        // createTempFile creates an actual file on disk; we delete it immediately
        // so that the constructor of ResilientFileOutputStream creates a fresh file.
        tempFile = File.createTempFile("rfos-test-", ".log");
        tempFile.delete();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /* --------------------------------------------------------------------- *
     *  Expert 1 – construction, write, flush and basic file existence checks *
     * --------------------------------------------------------------------- */

    /**
     * Verify that the constructor creates the underlying file, that writes go
     * through the buffered stream, and that the data is correctly persisted after
     * {@code flush()} and {@code close()}.
     */
    @Test
    public void expert1_constructorAndWritePersistence() throws IOException {
        // GIVEN
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        assertTrue("File should be created by the constructor", tempFile.exists());

        // WHEN – write a short byte array (smaller than the buffer) and flush
        byte[] payload = "hello".getBytes("UTF-8");
        rfos.write(payload);
        rfos.flush();   // forces the BufferedOutputStream to push data to disk

        // THEN – the file must contain exactly the payload
        byte[] fileContent = readAllBytes(tempFile);
        assertArrayEquals("File content after flush must match payload", payload, fileContent);

        // WHEN – write more data that exceeds the buffer size and then close
        byte[] more = " world! this is a longer string".getBytes("UTF-8");
        rfos.write(more);
        rfos.close();   // close also flushes any remaining buffered data

        // THEN – file must contain the concatenation of the two writes
        byte[] expected = concat(payload, more);
        assertArrayEquals("File content after close must contain both writes", expected, readAllBytes(tempFile));
    }

    /* -------------------------------------------------------------- *
     *  Expert 2 – getChannel() behaviour before and after close()      *
     * -------------------------------------------------------------- */

    /**
     * The channel is obtained from the underlying {@link FileOutputStream}.
     * It must be non‑null while the stream is open and null after the stream
     * has been closed (the base class clears the {@code os} reference on close).
     */
    @Test
    public void expert2_getChannelLifecycle() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);

        // Channel should be available while the stream is open
        FileChannel channelBeforeClose = rfos.getChannel();
        assertNotNull("Channel must be non‑null before close", channelBeforeClose);
        assertTrue("Channel must be open", channelBeforeClose.isOpen());

        // Close the stream – the base class implementation nulls out the internal
        // OutputStream, causing getChannel() to return null.
        rfos.close();

        // After close we expect null (specifically documented in getChannel()).
        assertNull("Channel must be null after close", rfos.getChannel());
    }

    /* -------------------------------------------------------------- *
     *  Expert 3 – getFile(), getDescription(), toString() and error   *
     * -------------------------------------------------------------- */

    /**
     * Checks that {@link #getFile()} returns the exact File object passed to the
     * constructor, that {@link #getDescription()} formats the string correctly,
     * and that {@link #toString()} follows the expected pattern.
     */
    @Test
    public void expert3_fileAndDescriptionAndToString() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, BUFFER_SIZE);

        // getFile()
        assertSame("getFile() must return the same instance supplied to the ctor",
                tempFile, rfos.getFile());

        // getDescription()
        String expectedDesc = "file [" + tempFile + "]";
        assertEquals("getDescription() must format as \"file [<file>]\"",
                expectedDesc, rfos.getDescription());

        // toString()
        String toString = rfos.toString();
        assertThat("toString() must start with the fully‑qualified class name",
                toString, startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));
        // The part after '@' should be the identity hash code in decimal.
        String hashPart = toString.substring(toString.lastIndexOf('@') + 1);
        int identityHash = Integer.parseInt(hashPart);
        assertEquals("Identity hash code in toString() must match System.identityHashCode",
                System.identityHashCode(rfos), identityHash);
    }

    /**
     * Verify that attempting to create a {@code ResilientFileOutputStream} with a
     * non‑existent parent directory throws {@link FileNotFoundException}.
     */
    @Test(expected = FileNotFoundException.class)
    public void expert3_constructorWithInvalidPathThrows() throws IOException {
        File nonExistentDir = new File(tempFile.getParentFile(), "no‑such‑dir");
        File badFile = new File(nonExistentDir, "bad.log");
        // This must fail because the parent directory does not exist.
        new ResilientFileOutputStream(badFile, false, BUFFER_SIZE);
    }

    /* -------------------------------------------------------------- *
     *  Additional test – openNewOutputStream()                         *
     * -------------------------------------------------------------- */

    /**
     * {@code openNewOutputStream()} is package‑private; the test class resides in
     * the same package, so it can invoke the method directly. The method must
     * create a new {@link FileOutputStream} in append mode and wrap it in a
     * {@link BufferedOutputStream}. The test verifies that data written to the
     * returned stream is appended to the underlying file.
     */
    @Test
    public void expert1_openNewOutputStreamAppendsData() throws IOException {
        // First, write some initial content using the public API.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        byte[] first = "first".getBytes("UTF-8");
        rfos.write(first);
        rfos.close();   // close to force a fresh output stream later

        // Now invoke the package‑private method to obtain a fresh stream.
        OutputStream newOs = rfos.openNewOutputStream();
        assertNotNull("openNewOutputStream() must return a non‑null stream", newOs);
        assertTrue("Returned stream should be a BufferedOutputStream",
                newOs instanceof BufferedOutputStream);

        // Write additional data; because the method always opens the file in append mode,
        // the new data must be appended after the original content.
        byte[] second = "second".getBytes("UTF-8");
        newOs.write(second);
        newOs.flush();
        newOs.close();

        // Verify the file now contains the concatenation of both writes.
        byte[] expected = concat(first, second);
        assertArrayEquals("File must contain first + second after openNewOutputStream()",
                expected, readAllBytes(tempFile));
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods                                                       *
     * --------------------------------------------------------------------- */

    /** Reads the whole contents of {@code file} into a byte array. */
    private static byte[] readAllBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int n;
            while ((n = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            return baos.toByteArray();
        }
    }

    /** Concatenates two byte arrays into a new array. */
    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
