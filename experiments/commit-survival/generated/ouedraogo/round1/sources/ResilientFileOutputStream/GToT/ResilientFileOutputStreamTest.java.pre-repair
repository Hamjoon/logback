package ch.qos.logback.core.recovery;

import org.junit.*;
import java.io.*;
import java.nio.channels.FileChannel;
import static org.junit.Assert.*;

public class ResilientFileOutputStreamTest {

    private static final long BUFFER_SIZE = 8192L;

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Helper that creates a ResilientFileOutputStream for a fresh temporary file.
     */
    private ResilientFileOutputStream createRfos(File file, boolean append) throws IOException {
        return new ResilientFileOutputStream(file, append, BUFFER_SIZE);
    }

    /*** PUBLIC METHOD LIST ***
     *  ResilientFileOutputStream(File file, boolean append, long bufferSize) throws FileNotFoundException
     *  FileChannel getChannel()
     *  File getFile()
     *  String toString()
     */

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void constructorCreatesStreamAndChannel() throws IOException {
        File tempFile = temporaryFolder.newFile("basic.txt");
        ResilientFileOutputStream rfos = createRfos(tempFile, false);

        // The file reference must be the same
        assertEquals(tempFile.getAbsoluteFile(), rfos.getFile().getAbsoluteFile());

        // A channel should be available while the stream is open
        FileChannel channel = rfos.getChannel();
        assertNotNull("Channel must be non‑null after construction", channel);
        assertTrue("Channel must be open", channel.isOpen());

        // Clean up
        rfos.close();
    }

    @Test
    public void getChannelReturnsNullAfterClose() throws IOException {
        File tempFile = temporaryFolder.newFile("afterClose.txt");
        ResilientFileOutputStream rfos = createRfos(tempFile, false);
        assertNotNull("Channel should be non‑null before close", rfos.getChannel());

        rfos.close(); // close the stream – implementation in base class clears the underlying stream

        assertNull("Channel must be null after close", rfos.getChannel());
    }

    @Test
    public void getFileReturnsOriginalFile() throws IOException {
        File tempFile = temporaryFolder.newFile("getFile.txt");
        ResilientFileOutputStream rfos = createRfos(tempFile, true);
        assertEquals("getFile must return the file supplied to the constructor",
                tempFile.getAbsoluteFile(), rfos.getFile().getAbsoluteFile());
        rfos.close();
    }

    @Test
    public void toStringContainsClassNameAndIdentityHashCode() throws IOException {
        File tempFile = temporaryFolder.newFile("toString.txt");
        ResilientFileOutputStream rfos = createRfos(tempFile, false);
        String s = rfos.toString();

        assertTrue("toString must contain class name", s.startsWith("c.q.l.c.recovery.ResilientFileOutputStream@"));
        // the part after '@' should be a positive integer (the identity hash code)
        String hashPart = s.substring(s.indexOf('@') + 1);
        try {
            int hash = Integer.parseInt(hashPart);
            assertTrue("Identity hash code must be non‑negative", hash >= 0);
        } catch (NumberFormatException e) {
            fail("Identity hash code part is not a number: " + hashPart);
        }
        rfos.close();
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = FileNotFoundException.class)
    public void constructorThrowsWhenParentDirectoryDoesNotExist() throws IOException {
        // Create a file inside a non‑existent directory
        File nonExistentDir = new File(temporaryFolder.getRoot(), "no_such_dir");
        File badFile = new File(nonExistentDir, "bad.txt");
        // The constructor should attempt to open a FileOutputStream and therefore fail
        new ResilientFileOutputStream(badFile, false, BUFFER_SIZE);
    }

    @Test
    public void openNewOutputStreamReopensFileInAppendMode() throws IOException {
        // Initial file with some content
        File tempFile = temporaryFolder.newFile("reopen.txt");
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("first");
        }

        ResilientFileOutputStream rfos = createRfos(tempFile, false);
        // Simulate a failure that forces the base class to call openNewOutputStream()
        // The method is package‑private, so we can call it directly from the test class.
        OutputStream newOs = rfos.openNewOutputStream();
        assertNotNull("openNewOutputStream must return a non‑null OutputStream", newOs);
        assertTrue("Returned stream should be a BufferedOutputStream", newOs instanceof BufferedOutputStream);

        // Write additional data using the newly opened stream
        newOs.write("second".getBytes());
        newOs.flush();
        newOs.close();

        // Verify that the file now contains both fragments (append mode)
        String content = readFileContent(tempFile);
        assertEquals("File content must be the concatenation of both writes", "firstsecond", content);
        rfos.close();
    }

    // -------------------------------------------------------------------------
    // Utility methods
    // -------------------------------------------------------------------------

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
