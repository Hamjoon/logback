package ch.qos.logback.core.recovery;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /**
     * Verify that data written through ResilientFileOutputStream is persisted to the
     * underlying file and that the file reference returned by {@link #getFile()} is correct.
     */
    @Test
    public void testWriteAndReadBack() throws Exception {
        File tempFile = folder.newFile("testWriteAndReadBack.log");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 1024);

        assertEquals("getFile() must return the file supplied to the constructor",
                tempFile, rfos.getFile());

        String payload = "Hello, ResilientFileOutputStream!";
        rfos.write(payload.getBytes("UTF-8"));
        rfos.flush();
        rfos.close();

        // read back the content
        byte[] data = readAllBytes(tempFile);
        assertEquals("Content written must be identical to content read back",
                payload, new String(data, "UTF-8"));
    }

    /**
     * When the stream is opened in *append* mode the new data must be added to the
     * existing file content.
     */
    @Test
    public void testAppendMode() throws Exception {
        File tempFile = folder.newFile("testAppendMode.log");

        // write initial content
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write("first".getBytes("UTF-8"));
        }

        // open ResilientFileOutputStream in append mode
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, true, 512);
        rfos.write("second".getBytes("UTF-8"));
        rfos.flush();
        rfos.close();

        byte[] data = readAllBytes(tempFile);
        assertEquals("firstsecond", new String(data, "UTF-8"));
    }

    /**
     * The {@link #getChannel()} method should return the underlying FileChannel while
     * the stream is open and {@code null} after the stream has been closed.
     */
    @Test
    public void testGetChannel() throws Exception {
        File tempFile = folder.newFile("testGetChannel.log");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 256);

        // channel must be available while the stream is open
        assertNotNull("Channel must be non‑null after construction", rfos.getChannel());

        // after closing the stream the base class clears its internal OutputStream,
        // consequently getChannel() should return null.
        rfos.close();
        assertNull("Channel must be null after close()", rfos.getChannel());
    }

    /**
     * Verify the description string includes the file path.
     */
    @Test
    public void testGetDescription() throws Exception {
        File tempFile = folder.newFile("testGetDescription.log");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 128);
        String expected = "file [" + tempFile + "]";
        assertEquals("Description must contain the file path", expected, rfos.getDescription());
    }

    /**
     * The {@code openNewOutputStream()} method must create a new BufferedOutputStream
     * that appends to the same file.
     */
    @Test
    public void testOpenNewOutputStream() throws Exception {
        File tempFile = folder.newFile("testOpenNewOutputStream.log");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 64);

        // write initial data and close the original stream
        rfos.write("alpha".getBytes("UTF-8"));
        rfos.flush();
        rfos.close();

        // obtain a brand‑new output stream via the protected method
        OutputStream newOs = rfos.openNewOutputStream();
        newOs.write("beta".getBytes("UTF-8"));
        newOs.flush();
        newOs.close();

        byte[] data = readAllBytes(tempFile);
        assertEquals("alphabeta", new String(data, "UTF-8"));
    }

    /**
     * The {@code toString()} implementation must contain the fully‑qualified class name
     * followed by the identity hash code of the instance.
     */
    @Test
    public void testToStringFormat() throws Exception {
        File tempFile = folder.newFile("testToString.log");
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile, false, 256);

        String toString = rfos.toString();
        String expectedPrefix = "c.q.l.c.recovery.ResilientFileOutputStream@";
        assertTrue("toString must start with the expected prefix",
                toString.startsWith(expectedPrefix));

        // verify that the hash code part matches System.identityHashCode(this)
        String hashPart = toString.substring(expectedPrefix.length());
        int expectedHash = System.identityHashCode(rfos);
        assertEquals("Hash code part must equal System.identityHashCode(this)",
                Integer.toHexString(expectedHash), hashPart);
    }

    /**
     * Helper that reads the complete content of a file.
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
