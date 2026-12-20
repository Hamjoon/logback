package ch.qos.logback.core.recovery;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    private File tempFile;
    private ResilientFileOutputStream rfos;

    @Before
    public void setUp() throws Exception {
        // a fresh temporary file for each test
        tempFile = File.createTempFile("rfos-test-", ".log");
        // ensure the file is empty before we start
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.getChannel().truncate(0);
        }
    }

    @After
    public void tearDown() throws Exception {
        if (rfos != null) {
            try {
                rfos.close();
            } catch (IOException ignored) { }
        }
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /** 
     * Verify that the constructor creates a usable stream and that
     * {@link #getFile()} returns the same {@link File} instance.
     */
    @Test
    public void constructorCreatesStreamAndGetFile() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        assertNotNull("ResilientFileOutputStream should not be null", rfos);
        assertEquals("getFile() must return the file passed to the ctor", tempFile, rfos.getFile());
    }

    /** 
     * The {@code getChannel()} method should return the underlying
     * {@link FileChannel} while the stream is open and {@code null}
     * after the stream has been closed (the base class sets {@code os}
     * to {@code null} on close).
     */
    @Test
    public void getChannelBehaviour() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        FileChannel channelBeforeClose = rfos.getChannel();
        assertNotNull("Channel must be non‑null while the stream is open", channelBeforeClose);
        assertTrue("Channel should be open", channelBeforeClose.isOpen());

        rfos.close();
        assertNull("Channel must be null after the stream is closed", rfos.getChannel());
    }

    /** 
     * Verify the description string format.
     */
    @Test
    public void getDescriptionFormat() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, true, 4096);
        String desc = rfos.getDescription();
        assertThat(desc, startsWith("file ["));
        assertThat(desc, endsWith("]"));
        assertThat(desc, containsString(tempFile.getPath()));
    }

    /** 
     * {@code toString()} must contain the fully‑qualified class name and the
     * identity hash code of the instance.
     */
    @Test
    public void toStringContainsClassNameAndIdentityHash() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 2048);
        String s = rfos.toString();
        assertThat(s, startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));
        // the part after '@' should be the decimal representation of System.identityHashCode(this)
        String hashPart = s.substring(s.indexOf('@') + 1);
        int expectedHash = System.identityHashCode(rfos);
        assertEquals(Integer.toString(expectedHash), hashPart);
    }

    /** 
     * Write some bytes, flush and verify the file content.
     * This also indirectly tests the inherited {@code write} and {@code flush}
     * implementations.
     */
    @Test
    public void writeAndFlushWritesToFile() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 8192);
        String payload = "Hello‑Resilient‑World!";
        byte[] bytes = payload.getBytes("UTF-8");

        // write using the OutputStream API inherited from ResilientOutputStreamBase
        rfos.write(bytes);
        // not yet flushed – the file may still be empty because of buffering
        assertEquals("File should be empty before flush", 0, tempFile.length());

        rfos.flush(); // force buffered data to the file

        // read back the file content
        byte[] readBack = new byte[bytes.length];
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            int read = fis.read(readBack);
            assertEquals("All bytes must be read", bytes.length, read);
        }
        assertArrayEquals("File content must match the payload", bytes, readBack);
    }

    /** 
     * The {@code openNewOutputStream()} method is used by the recovery
     * mechanism. It should always open the file in *append* mode and
     * return a {@link BufferedOutputStream}.
     */
    @Test
    public void openNewOutputStreamCreatesAppendableBufferedStream() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);

        // close the original stream to force a re‑open via the protected method
        rfos.close();

        // invoke the package‑private method directly (test class is in the same package)
        OutputStream newOs = rfos.openNewOutputStream();

        assertNotNull("openNewOutputStream must not return null", newOs);
        assertTrue("Returned stream should be a BufferedOutputStream",
                newOs instanceof BufferedOutputStream);

        // write something using the newly opened stream
        String extra = "append‑line";
        newOs.write(extra.getBytes("UTF-8"));
        newOs.flush();
        newOs.close();

        // verify that the content was appended to the file
        String fileContent = new String(readAllBytes(tempFile), "UTF-8");
        assertThat(fileContent, containsString(extra));
    }

    /** 
     * Passing {@code null} as the file argument must result in a
     * {@link NullPointerException} from {@link FileOutputStream}.
     */
    @Test(expected = NullPointerException.class)
    public void constructorRejectsNullFile() throws Exception {
        // The FileOutputStream ctor throws NPE when the File argument is null.
        new ResilientFileOutputStream(null, false, 1024);
    }

    // -----------------------------------------------------------------------
    // Helper method to read an entire file into a byte array (Java 7+ style)
    // -----------------------------------------------------------------------
    private static byte[] readAllBytes(File file) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             InputStream is = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = is.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            return baos.toByteArray();
        }
    }
}
