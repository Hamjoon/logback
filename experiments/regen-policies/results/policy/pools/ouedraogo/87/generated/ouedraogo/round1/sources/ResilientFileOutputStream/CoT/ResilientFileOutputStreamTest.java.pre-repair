package ch.qos.logback.core.recovery;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.*;
import java.nio.channels.FileChannel;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientFileOutputStreamTest {

    private File tempFile;
    private ResilientFileOutputStream rfos;

    @Before
    public void setUp() throws Exception {
        tempFile = File.createTempFile("rfos-test-", ".log");
        // make sure the file is empty before each test
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.getChannel().truncate(0);
        }
        // default buffer size 1024, not appending, will be recreated in each test that needs it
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

    /*** 1. Constructor basic behavior ***/
    @Test
    public void constructorCreatesFileAndStream() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        assertNotNull("Underlying OutputStream should be created", rfos);
        assertTrue("File should exist after construction", tempFile.exists());
        assertFalse("File should be empty initially", tempFile.length() > 0);
    }

    @Test(expected = FileNotFoundException.class)
    public void constructorThrowsWhenParentDirectoryDoesNotExist() throws Exception {
        File badDir = new File(tempFile.getParentFile(), "nonexistent-dir-" + System.nanoTime());
        File badFile = new File(badDir, "bad.log");
        new ResilientFileOutputStream(badFile, false, 1024);
    }

    @Test(expected = NullPointerException.class)
    public void constructorThrowsWhenFileIsNull() throws Exception {
        new ResilientFileOutputStream(null, false, 1024);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsWhenBufferSizeIsZero() throws Exception {
        // BufferedOutputStream throws IllegalArgumentException for size <= 0
        new ResilientFileOutputStream(tempFile, false, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsWhenBufferSizeIsNegative() throws Exception {
        new ResilientFileOutputStream(tempFile, false, -10);
    }

    /*** 2. getFile ***/
    @Test
    public void getFileReturnsOriginalFile() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        assertSame("getFile should return the same File instance passed to the ctor",
                tempFile, rfos.getFile());
    }

    /*** 3. getChannel ***/
    @Test
    public void getChannelReturnsNonNullWhenOpen() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        FileChannel ch = rfos.getChannel();
        assertNotNull("Channel should be non‑null while stream is open", ch);
        assertTrue("Channel must be open", ch.isOpen());
    }

    @Test
    public void getChannelReturnsNullAfterClose() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        rfos.close();
        assertNull("Channel should be null after the stream is closed", rfos.getChannel());
    }

    /*** 4. toString ***/
    @Test
    public void toStringContainsClassNameAndIdentityHashCode() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        String s = rfos.toString();
        // pattern: c.q.l.c.recovery.ResilientFileOutputStream@<hex>
        assertThat(s, matchesPattern("c\\.q\\.l\\.c\\.recovery\\.ResilientFileOutputStream@[0-9a-fA-F]+"));
    }

    /*** 5. getDescription (package‑private) ***/
    @Test
    public void getDescriptionReturnsCorrectString() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        // use reflection because the method has package‑private visibility
        java.lang.reflect.Method m = ResilientFileOutputStream.class.getDeclaredMethod("getDescription");
        m.setAccessible(true);
        String desc = (String) m.invoke(rfos);
        assertEquals("file [" + tempFile + "]", desc);
    }

    /*** 6. write / flush / close behavior ***/
    @Test
    public void writeBytesArePersisted() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        String payload = "hello world";
        rfos.write(payload.getBytes());
        rfos.flush(); // ensure BufferedOutputStream flushes
        rfos.close();

        byte[] content = readAllBytes(tempFile);
        assertArrayEquals(payload.getBytes(), content);
    }

    @Test(expected = IOException.class)
    public void writeAfterCloseThrowsIOException() throws Exception {
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        rfos.close();
        rfos.write('a'); // should fail
    }

    /*** 7. openNewOutputStream (package‑private) ***/
    @Test
    public void openNewOutputStreamCreatesAppendableStream() throws Exception {
        // first write something
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        rfos.write("first".getBytes());
        rfos.flush();

        // invoke openNewOutputStream via reflection
        java.lang.reflect.Method m = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        m.setAccessible(true);
        OutputStream newOs = (OutputStream) m.invoke(rfos);
        assertNotNull(newOs);

        // write second payload using the newly opened stream
        newOs.write("second".getBytes());
        newOs.flush();
        newOs.close();

        // verify that the file now contains both payloads (append semantics)
        byte[] all = readAllBytes(tempFile);
        assertEquals("firstsecond", new String(all, "UTF-8"));
    }

    /*** 8. Append flag behavior ***/
    @Test
    public void appendTrueKeepsExistingContent() throws Exception {
        // write initial content
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write("init".getBytes());
        }

        // open with append = true
        rfos = new ResilientFileOutputStream(tempFile, true, 1024);
        rfos.write("more".getBytes());
        rfos.close();

        assertEquals("initmore", readAllAsString(tempFile));
    }

    @Test
    public void appendFalseOverwritesExistingContent() throws Exception {
        // write initial content
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write("init".getBytes());
        }

        // open with append = false (overwrite)
        rfos = new ResilientFileOutputStream(tempFile, false, 1024);
        rfos.write("new".getBytes());
        rfos.close();

        assertEquals("new", readAllAsString(tempFile));
    }

    /*** Helper methods ***/
    private byte[] readAllBytes(File f) throws IOException {
        try (FileInputStream fis = new FileInputStream(f)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[256];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        }
    }

    private String readAllAsString(File f) throws IOException {
        return new String(readAllBytes(f), "UTF-8");
    }
}
