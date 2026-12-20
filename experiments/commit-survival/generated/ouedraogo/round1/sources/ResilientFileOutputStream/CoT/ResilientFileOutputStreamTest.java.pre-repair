package ch.qos.logback.core.recovery;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.nio.channels.FileChannel;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    private File testFile;
    private ResilientFileOutputStream resilientStream;

    private static final long BUFFER_SIZE = 1024L;

    @Before
    public void setUp() throws IOException {
        testFile = temporaryFolder.newFile("test.log");
    }

    @After
    public void tearDown() throws IOException {
        if (resilientStream != null) {
            resilientStream.close();
        }
    }

    /**
     * Public methods extracted from ResilientFileOutputStream:
     *  - ResilientFileOutputStream(File file, boolean append, long bufferSize) throws FileNotFoundException
     *  - FileChannel getChannel()
     *  - File getFile()
     *  - String toString()
     */

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorCreatesFileAndCanWrite() throws Exception {
        resilientStream = new ResilientFileOutputStream(testFile, false, BUFFER_SIZE);
        assertNotNull("OutputStream should not be null after construction", resilientStream);

        String payload = "Hello, Resilient!";
        resilientStream.write(payload.getBytes());
        resilientStream.flush();

        // Verify file content
        String fileContent = readFile(testFile);
        assertEquals("File should contain the written payload", payload, fileContent);
    }

    @Test
    public void testAppendFlagAppendsData() throws Exception {
        // first write without append
        resilientStream = new ResilientFileOutputStream(testFile, false, BUFFER_SIZE);
        resilientStream.write("First".getBytes());
        resilientStream.close();

        // second stream with append = true
        resilientStream = new ResilientFileOutputStream(testFile, true, BUFFER_SIZE);
        resilientStream.write("Second".getBytes());
        resilientStream.flush();

        String fileContent = readFile(testFile);
        assertEquals("File should contain concatenated data when append=true", "FirstSecond", fileContent);
    }

    @Test
    public void testGetFileReturnsOriginalFile() throws Exception {
        resilientStream = new ResilientFileOutputStream(testFile, false, BUFFER_SIZE);
        assertSame("getFile() must return the same File instance passed to the constructor", testFile, resilientStream.getFile());
    }

    @Test
    public void testGetChannelReturnsNonNullWhenOpen() throws Exception {
        resilientStream = new ResilientFileOutputStream(testFile, false, BUFFER_SIZE);
        FileChannel channel = resilientStream.getChannel();
        assertNotNull("Channel should be non‑null while the stream is open", channel);
        assertTrue("Channel should be open", channel.isOpen());
    }

    @Test
    public void testGetChannelReturnsNullAfterClose() throws Exception {
        resilientStream = new ResilientFileOutputStream(testFile, false, BUFFER_SIZE);
        resilientStream.close();
        assertNull("Channel should be null after the stream is closed", resilientStream.getChannel());
    }

    @Test
    public void testToStringContainsClassNameAndIdentityHash() throws Exception {
        resilientStream = new ResilientFileOutputStream(testFile, false, BUFFER_SIZE);
        String toString = resilientStream.toString();

        // Expected pattern: c.q.l.c.recovery.ResilientFileOutputStream@<hash>
        assertThat(toString, matchesPattern("^c\\.q\\.l\\.c\\.recovery\\.ResilientFileOutputStream@[0-9a-fA-F]+$"));
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = FileNotFoundException.class)
    public void testConstructorThrowsFileNotFoundExceptionForNonWritableDirectory() throws Exception {
        // Create a directory and make it read‑only
        File readOnlyDir = temporaryFolder.newFolder("readonly");
        assertTrue(readOnlyDir.setWritable(false));

        File impossibleFile = new File(readOnlyDir, "cannotCreate.log");
        // This should fail because the parent directory is not writable
        new ResilientFileOutputStream(impossibleFile, false, BUFFER_SIZE);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsNullPointerExceptionWhenFileIsNull() throws Exception {
        new ResilientFileOutputStream(null, false, BUFFER_SIZE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorThrowsIllegalArgumentExceptionForNegativeBufferSize() throws Exception {
        new ResilientFileOutputStream(testFile, false, -1);
    }

    @Test
    public void testWriteAfterCloseThrowsIOException() throws Exception {
        resilientStream = new ResilientFileOutputStream(testFile, false, BUFFER_SIZE);
        resilientStream.close();

        try {
            resilientStream.write('a');
            fail("Expected IOException when writing after close");
        } catch (IOException e) {
            // expected
        }
    }

    @Test
    public void testFlushAfterCloseDoesNotThrow() throws Exception {
        resilientStream = new ResilientFileOutputStream(testFile, false, BUFFER_SIZE);
        resilientStream.close();

        // According to OutputStream contract, flush after close may be a no‑op or throw IOException.
        // The base class in Logback swallows the exception, so we just ensure no unexpected exception propagates.
        resilientStream.flush(); // should not throw
    }

    // ----------------------------------------------------------------------
    // Helper methods
    // ----------------------------------------------------------------------
    private String readFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader isr = new InputStreamReader(fis);
             BufferedReader br = new BufferedReader(isr)) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }
}
