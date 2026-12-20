package ch.qos.logback.core.recovery;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.*;
import java.nio.channels.FileChannel;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    private File tempFile;
    private ResilientFileOutputStream rfos;

    @Before
    public void setUp() throws IOException {
        // create a temporary file that will be deleted after the test run
        tempFile = File.createTempFile("rfos-test-", ".log");
        // ensure the file is empty before each test
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.getChannel().truncate(0);
        }
        // instantiate the class under test
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
    }

    @After
    public void tearDown() throws IOException {
        if (rfos != null) {
            rfos.close();
        }
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /** 
     * Verify that the constructor correctly sets up the internal state:
     * - the file reference is stored,
     * - getFile() returns the same instance,
     * - getDescription() contains the file path,
     * - a usable FileChannel is available.
     */
    @Test
    public void constructorInitialisesCorrectly() throws IOException {
        assertNotNull("ResilientFileOutputStream instance must not be null", rfos);
        assertEquals("getFile() should return the file passed to the constructor", tempFile, rfos.getFile());

        String description = rfos.getDescription();
        assertThat("Description must contain the file path", description, containsString(tempFile.getPath()));

        FileChannel channel = rfos.getChannel();
        assertNotNull("Channel must be non‑null while the stream is open", channel);
        assertTrue("Channel should be open", channel.isOpen());
    }

    /**
     * After the stream is closed, getChannel() must return {@code null}
     * because the underlying {@code os} field is cleared by the base class.
     */
    @Test
    public void getChannelReturnsNullAfterClose() throws IOException {
        rfos.close();
        assertNull("Channel must be null after the stream is closed", rfos.getChannel());
    }

    /**
     * The {@code openNewOutputStream()} method should return a fresh
     * {@link BufferedOutputStream} whose underlying {@link FileOutputStream}
     * is opened in append mode. The test writes data through the returned
     * stream and asserts that the file size grows accordingly.
     */
    @Test
    public void openNewOutputStreamCreatesAppendableBufferedStream() throws IOException {
        // write an initial byte using the original stream to have a known baseline
        rfos.write('A');
        rfos.flush();

        long sizeBefore = tempFile.length();

        // obtain a new output stream via the package‑private method
        OutputStream newOs = rfos.openNewOutputStream();
        assertThat("Returned stream should be a BufferedOutputStream", newOs, instanceOf(BufferedOutputStream.class));

        // write additional data using the new stream
        String extra = "extra-data";
        newOs.write(extra.getBytes("UTF-8"));
        newOs.flush();
        newOs.close();

        long sizeAfter = tempFile.length();
        assertTrue("File size must have increased after writing via newOs", sizeAfter > sizeBefore);

        // verify that the data was appended (i.e., the original 'A' is still present)
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            byte[] content = new byte[(int) sizeAfter];
            int read = fis.read(content);
            assertEquals("All bytes must be read", sizeAfter, read);
            assertEquals("First byte must be the original 'A'", 'A', content[0]);
            String appended = new String(content, 1, extra.length(), "UTF-8");
            assertEquals("Appended content must match what was written", extra, appended);
        }
    }

    /**
     * Verify that {@code toString()} follows the documented format:
     *   c.q.l.c.recovery.ResilientFileOutputStream@<identityHashCode>
     * The test extracts the hash code part and compares it with
     * {@link System#identityHashCode(Object)}.
     */
    @Test
    public void toStringContainsClassNameAndIdentityHashCode() {
        String s = rfos.toString();
        assertThat("toString must start with the fully qualified class name",
                s, startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));

        // extract the hash code substring after the '@' character
        String hashPart = s.substring(s.indexOf('@') + 1);
        int parsedHash = Integer.parseInt(hashPart);
        int actualHash = System.identityHashCode(rfos);
        assertEquals("Identity hash code in toString must match System.identityHashCode()", actualHash, parsedHash);
    }

    /**
     * Simple write/flush/close round‑trip to ensure that data written through
     * the ResilientFileOutputStream ends up in the underlying file.
     */
    @Test
    public void writeFlushAndClosePersistData() throws IOException {
        String message = "Hello‑Resilient‑World";
        rfos.write(message.getBytes("UTF-8"));
        rfos.flush();
        rfos.close(); // explicit close to finalize the write

        // read back the file content
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            byte[] buffer = new byte[message.length()];
            int read = fis.read(buffer);
            assertEquals("Number of bytes read must equal message length", message.length(), read);
            assertEquals("File content must match the written message", message, new String(buffer, "UTF-8"));
        }
    }
}
