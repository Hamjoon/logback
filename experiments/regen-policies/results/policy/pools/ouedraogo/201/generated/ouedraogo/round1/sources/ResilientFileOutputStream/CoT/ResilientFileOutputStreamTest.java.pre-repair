package ch.qos.logback.core.recovery;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.nio.channels.FileChannel;

/**
 * JUnit 4 test suite for {@link ResilientFileOutputStream}.
 *
 * The test class follows the requested steps:
 * <ol>
 *   <li>List public methods (including constructors) of ResilientFileOutputStream.</li>
 *   <li>Provide a basic test for each public method.</li>
 *   <li>Identify edge‑cases and exceptional situations.</li>
 *   <li>Write dedicated tests for those edge‑cases.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 *
 * All tests run in the same package as the class under test, therefore package‑private
 * methods such as {@code openNewOutputStream()} can be invoked directly.
 */
public class ResilientFileOutputStreamTest {

    /** Temporary file used by the tests – created before each test and deleted afterwards. */
    private File tempFile;

    /** A modest buffer size used for most tests. */
    private static final long BUFFER_SIZE = 1024L;

    @Before
    public void setUp() throws IOException {
        // create a temporary file that will be automatically removed when the JVM exits
        tempFile = File.createTempFile("rfos-test-", ".log");
        // ensure the file is empty at the start of each test
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.getChannel().truncate(0);
        }
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    // ------------------------------------------------------------------------
    // 1. Public API extraction (for documentation purposes)
    // ------------------------------------------------------------------------
    //
    // public ResilientFileOutputStream(File file, boolean append, long bufferSize)
    //        throws FileNotFoundException
    // public FileChannel getChannel()
    // public File getFile()
    // public String toString()
    //
    // (Inherited public methods from ResilientOutputStreamBase are not the focus of
    //  this test suite.)

    // ------------------------------------------------------------------------
    // 2. Basic functionality tests
    // ------------------------------------------------------------------------

    /** Basic construction and verification of getters. */
    @Test
    public void testConstructorAndGetters_basic() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        assertNotNull("Underlying stream should be created", rfos);
        assertEquals("getFile() must return the file supplied to the constructor",
                tempFile.getAbsoluteFile(), rfos.getFile().getAbsoluteFile());

        // getChannel should be non‑null because the stream is open
        FileChannel ch = rfos.getChannel();
        assertNotNull("Channel should be available while stream is open", ch);
        assertTrue("Channel must be associated with the same file",
                ch.isOpen() && ch.size() == 0L);
        rfos.close();
    }

    /** toString() should contain the class name and the identity hash code. */
    @Test
    public void testToString_format() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        String s = rfos.toString();
        assertThat(s, startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));
        // the part after '@' must be the identity hash code in decimal
        String hashPart = s.substring(s.indexOf('@') + 1);
        // parse as integer – if it fails the format is wrong
        int parsed = Integer.parseInt(hashPart);
        assertThat(parsed, is(equalTo(System.identityHashCode(rfos))));
        rfos.close();
    }

    /** openNewOutputStream() should return a fresh BufferedOutputStream that writes
     *  to the same underlying file (in append mode). */
    @Test
    public void testOpenNewOutputStream_basic() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        OutputStream os = rfos.openNewOutputStream(); // package‑private, accessible here
        assertNotNull(os);
        assertTrue(os instanceof BufferedOutputStream);

        // Write something and verify it ends up in the file
        String payload = "hello world";
        os.write(payload.getBytes("UTF-8"));
        os.flush();
        os.close();

        // Read back the content
        String fileContent = new String(java.nio.file.Files.readAllBytes(tempFile.toPath()), "UTF-8");
        assertEquals(payload, fileContent);
        rfos.close();
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case & exception handling tests
    // ------------------------------------------------------------------------

    /** Constructor should throw {@link NullPointerException} when a null file is supplied. */
    @Test(expected = NullPointerException.class)
    public void testConstructor_nullFile_throwsNPE() throws FileNotFoundException {
        new ResilientFileOutputStream(null, false, BUFFER_SIZE);
    }

    /** Constructor should propagate {@link FileNotFoundException} when the file cannot be created. */
    @Test(expected = FileNotFoundException.class)
    public void testConstructor_uncreatableFile_throwsFileNotFoundException() throws IOException {
        // Create a directory and try to use it as a file – FileOutputStream will fail.
        File dir = new File(tempFile.getParentFile(), "rfos-dir-" + System.nanoTime());
        assertTrue(dir.mkdir());
        try {
            new ResilientFileOutputStream(dir, false, BUFFER_SIZE);
        } finally {
            dir.delete();
        }
    }

    /** Supplying a negative buffer size results in an {@link IllegalArgumentException}
     *  from {@link BufferedOutputStream}. */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_negativeBufferSize_throwsIllegalArgumentException() throws FileNotFoundException {
        new ResilientFileOutputStream(tempFile, false, -1L);
    }

    /** After closing the stream, getChannel() must return {@code null}. */
    @Test
    public void testGetChannel_afterClose_returnsNull() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        rfos.close();
        assertNull("Channel should be null after the stream has been closed", rfos.getChannel());
    }

    /** openNewOutputStream() should throw {@link FileNotFoundException} when the file
     *  is not writable (e.g., read‑only). */
    @Test(expected = FileNotFoundException.class)
    public void testOpenNewOutputStream_readOnlyFile_throwsFileNotFoundException() throws IOException {
        // Make the file read‑only
        assertTrue("Make file read‑only", tempFile.setWritable(false));
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        try {
            rfos.openNewOutputStream(); // should fail because file cannot be opened for writing
        } finally {
            // restore write permission for cleanup
            tempFile.setWritable(true);
            rfos.close();
        }
    }

    /** Verify that writing via the inherited write(byte[],int,int) method works and that
     *  data is correctly persisted after a flush/close. */
    @Test
    public void testWriteThroughInheritedMethod() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, BUFFER_SIZE);
        String msg = "Resilient test message";
        byte[] data = msg.getBytes("UTF-8");
        rfos.write(data, 0, data.length);
        rfos.flush();
        rfos.close();

        String fileContent = new String(java.nio.file.Files.readAllBytes(tempFile.toPath()), "UTF-8");
        assertEquals(msg, fileContent);
    }

    // ------------------------------------------------------------------------
    // 4. Combined test file (all tests above are part of this single class)
    // ------------------------------------------------------------------------
}
