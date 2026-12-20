package ch.qos.logback.core.recovery;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.*;
import java.nio.channels.FileChannel;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    private File tempFile;
    private ResilientFileOutputStream rfos;

    @Before
    public void setUp() throws Exception {
        // create a temporary file that will be deleted after each test
        tempFile = File.createTempFile("rfos-test-", ".log");
        // ensure the file is empty before each test
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("");
        }
        rfos = new ResilientFileOutputStream(tempFile, false, 8192);
    }

    @After
    public void tearDown() throws Exception {
        if (rfos != null) {
            rfos.close();
        }
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /*** Constructor ***/
    @Test
    public void constructorCreatesStreamAndPreservesFileReference() throws Exception {
        assertNotNull("Underlying OutputStream should be created", getUnderlyingOutputStream(rfos));
        assertEquals("File reference must be the same as supplied", tempFile, rfos.getFile());
    }

    @Test(expected = FileNotFoundException.class)
    public void constructorThrowsWhenFileIsADirectory() throws Exception {
        // Passing a directory instead of a regular file should trigger FileNotFoundException
        File dir = new File(tempFile.getParentFile(), "rfos-dir");
        assertTrue("Directory creation failed", dir.mkdir());
        try {
            new ResilientFileOutputStream(dir, false, 1024);
        } finally {
            // clean up the directory
            dir.delete();
        }
    }

    /*** getFile ***/
    @Test
    public void getFileReturnsExactFileInstance() {
        assertSame("getFile must return the exact instance given to the constructor", tempFile, rfos.getFile());
    }

    /*** getChannel ***/
    @Test
    public void getChannelReturnsNonNullWhenOpen() throws IOException {
        FileChannel channel = rfos.getChannel();
        assertNotNull("Channel should be non‑null while the stream is open", channel);
        assertTrue("Channel should be open", channel.isOpen());
    }

    @Test
    public void getChannelReturnsNullAfterStreamClosed() throws Exception {
        // close the stream – ResilientOutputStreamBase sets its internal 'os' to null
        rfos.close();

        // Use reflection to ensure the internal os field is indeed null (defensive check)
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        assertNull("Internal os field must be null after close()", osField.get(rfos));

        // Now the public method must return null
        assertNull("Channel must be null after the stream has been closed", rfos.getChannel());
    }

    /*** getDescription (package‑private) ***/
    @Test
    public void getDescriptionFormatsFilePathCorrectly() {
        // The method is package‑private, so we can call it directly from the test class
        String description = rfos.getDescription();
        assertEquals("Description must contain the file in brackets", "file [" + tempFile + "]", description);
    }

    /*** openNewOutputStream ***/
    @Test
    public void openNewOutputStreamReopensFileInAppendMode() throws IOException {
        // Write some data, close the stream, then force a new output stream via the protected method
        String firstChunk = "first";
        rfos.write(firstChunk.getBytes());
        rfos.flush();
        rfos.close();

        // Force recreation of the underlying stream
        OutputStream reopened = rfos.openNewOutputStream();
        assertNotNull("Reopened OutputStream must not be null", reopened);
        assertTrue("Reopened stream should be a BufferedOutputStream", reopened instanceof BufferedOutputStream);

        // Append second chunk
        String secondChunk = "second";
        reopened.write(secondChunk.getBytes());
        reopened.flush();
        reopened.close();

        // Verify file now contains both chunks concatenated
        String content = readFileContent(tempFile);
        assertEquals("File content must be the concatenation of both writes", firstChunk + secondChunk, content);
    }

    /*** toString ***/
    @Test
    public void toStringContainsClassNameAndIdentityHashCode() {
        String s = rfos.toString();
        // Expected pattern: c.q.l.c.recovery.ResilientFileOutputStream@<hash>
        assertThat(s, matchesPattern("^c\\.q\\.l\\.c\\.recovery\\.ResilientFileOutputStream@[0-9a-fA-F]+$"));
        // Verify that the hash part equals System.identityHashCode(this)
        String hashPart = s.substring(s.indexOf('@') + 1);
        int expectedHash = System.identityHashCode(rfos);
        assertEquals("Hash code part of toString must match System.identityHashCode()", Integer.toHexString(expectedHash), hashPart);
    }

    /*** Helper methods ***/
    private OutputStream getUnderlyingOutputStream(ResilientFileOutputStream instance) throws Exception {
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        return (OutputStream) osField.get(instance);
    }

    private String readFileContent(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toString("UTF-8");
        }
    }
}
