package ch.qos.logback.core.recovery;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.*;
import java.nio.channels.FileChannel;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    private File tempFile;

    @Before
    public void setUp() throws IOException {
        // create a temporary file that will be deleted after each test
        tempFile = File.createTempFile("ResilientFileOutputStreamTest", ".log");
        // ensure the file is empty before each test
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

    /**
     * Basic functionality: write bytes, flush and close, then verify the file content.
     */
    @Test
    public void testWriteFlushClose() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        byte[] data = "Hello ResilientFileOutputStream".getBytes("UTF-8");
        rfos.write(data);
        rfos.flush();
        rfos.close();

        // Verify the file now contains exactly the data we wrote
        byte[] readBack = new byte[data.length];
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            int read = fis.read(readBack);
            assertEquals("Number of bytes read should match written", data.length, read);
        }
        assertArrayEquals("File content must match written data", data, readBack);
    }

    /**
     * Verify that getChannel returns a non‑null channel while the stream is open,
     * and null after the underlying OutputStream has been cleared (simulated by closing).
     */
    @Test
    public void testGetChannel() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        FileChannel channel = rfos.getChannel();
        assertNotNull("Channel should be non‑null after construction", channel);
        assertTrue("Channel should be open", channel.isOpen());

        rfos.close(); // close the stream – ResilientOutputStreamBase clears internal os
        // After close the implementation of getChannel checks if os == null, returning null.
        assertNull("Channel should be null after stream is closed", rfos.getChannel());
    }

    /**
     * getFile() must return the exact File instance supplied to the constructor.
     */
    @Test
    public void testGetFile() throws FileNotFoundException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 4096);
        assertSame("getFile should return the original file instance", tempFile, rfos.getFile());
    }

    /**
     * toString() should contain the class name and the identity hash code.
     */
    @Test
    public void testToStringFormat() throws FileNotFoundException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 2048);
        String s = rfos.toString();
        assertThat(s, startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));
        // The part after '@' should be the identity hash code in decimal form.
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertThat("Identity hash part should be numeric", hashPart, matchesPattern("\\d+"));
    }

    /**
     * openNewOutputStream() should create a new BufferedOutputStream that appends to the file.
     * We verify that data written via the returned stream appears after existing content.
     */
    @Test
    public void testOpenNewOutputStreamAppends() throws IOException {
        // Write initial content
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write("first".getBytes("UTF-8"));
        }

        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 1024);
        OutputStream newOs = rfos.openNewOutputStream(); // package‑private, accessible because test is in same package
        newOs.write("second".getBytes("UTF-8"));
        newOs.flush();
        newOs.close();

        // Verify that the file now contains "firstsecond"
        byte[] expected = "firstsecond".getBytes("UTF-8");
        byte[] actual = new byte[expected.length];
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            int read = fis.read(actual);
            assertEquals(expected.length, read);
        }
        assertArrayEquals(expected, actual);
    }

    /**
     * Constructor should throw NullPointerException when a null File is supplied.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullFile() throws FileNotFoundException {
        new ResilientFileOutputStream(null, false, 1024);
    }

    /**
     * Constructor should throw IllegalArgumentException when bufferSize is zero or negative
     * because BufferedOutputStream does not accept such values.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroBufferSize() throws FileNotFoundException {
        new ResilientFileOutputStream(tempFile, false, 0);
    }

    /**
     * Verify that writing after the underlying FileOutputStream has been deliberately closed
     * triggers the recovery mechanism in the base class (postIOFailure). Since we cannot
     * easily inspect internal state without mocks, we simply ensure that an IOException is
     * thrown when we attempt to write to a closed underlying stream.
     */
    @Test
    public void testWriteAfterUnderlyingCloseThrows() throws IOException {
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        // Close the underlying FileOutputStream directly via reflection to simulate a failure.
        try {
            java.lang.reflect.Field fosField = ResilientFileOutputStream.class.getDeclaredField("fos");
            fosField.setAccessible(true);
            FileOutputStream rawFos = (FileOutputStream) fosField.get(rfos);
            rawFos.close(); // now the buffered stream is wrapping a closed stream
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed: " + e);
        }

        // Attempt to write – the BufferedOutputStream will detect the closed underlying stream
        // and throw an IOException.
        try {
            rfos.write('a');
            fail("Expected IOException when writing to a closed underlying stream");
        } catch (IOException expected) {
            // Expected path
        }
    }
}
