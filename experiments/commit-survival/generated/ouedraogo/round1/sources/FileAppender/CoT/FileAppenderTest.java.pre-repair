package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class FileAppenderTest {

    /*** Helper classes ***/

    /** Simple encoder that converts a String event to UTF‑8 bytes. */
    private static class StringEncoder implements Encoder<String> {
        @Override
        public byte[] encode(String event) {
            return event == null ? null : event.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }

        @Override
        public void close() { /* no‑op */ }

        @Override
        public void init(java.io.OutputStream os) { /* no‑op */ }

        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public Context getContext() { return null; }
    }

    /**
     * Subclass of {@link FileAppender} that exposes the protected methods we need
     * for testing (writeOut, safeWriteOut, safeWriteBytes, releaseFileLock).
     */
    private static class TestableFileAppender extends FileAppender<String> {

        /** expose writeOut so the test can invoke it directly */
        public void invokeWriteOut(String event) throws IOException {
            super.writeOut(event);
        }

        /** expose releaseFileLock for direct testing */
        public void invokeReleaseFileLock(java.nio.channels.FileLock lock) {
            super.releaseFileLock(lock);
        }
    }

    private TestableFileAppender appender;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        appender = new TestableFileAppender();
        // a temporary directory for file‑related tests
        tempDir = Files.createTempDirectory("faTest").toFile();
        // ensure the appender has a simple encoder – required for writeOut
        appender.setEncoder(new StringEncoder());
    }

    @After
    public void tearDown() {
        // clean up any files created during the tests
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /*** 1. Public method signatures ***/
    // The following public methods are present in FileAppender:
    //   void setFile(String file)
    //   boolean isAppend()
    //   String rawFileProperty()
    //   String getFile()
    //   void start()
    //   void stop()
    //   boolean isPrudent()
    //   void setPrudent(boolean prudent)
    //   void setAppend(boolean append)
    //   void setBufferSize(FileSize bufferSize)
    //   void openFile(String file_name) throws IOException
    //   boolean isPrudent()
    //   void setPrudent(boolean prudent)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testSetFileTrimsSpaces() {
        appender.setFile("   mylog.txt   ");
        assertEquals("mylog.txt", appender.getFile());
    }

    @Test
    public void testSetFileNull() {
        appender.setFile(null);
        assertNull(appender.getFile());
    }

    @Test
    public void testIsAppendDefaultTrue() {
        // default value is true
        assertTrue(appender.isAppend());
    }

    @Test
    public void testRawFilePropertyMatchesFile() {
        appender.setFile("raw.txt");
        assertEquals("raw.txt", appender.rawFileProperty());
    }

    @Test
    public void testPrudentFlagDefaultFalseAndSetter() {
        assertFalse(appender.isPrudent());
        appender.setPrudent(true);
        assertTrue(appender.isPrudent());
    }

    @Test
    public void testSetAppendChangesFlag() {
        appender.setAppend(false);
        assertFalse(appender.isAppend());
        appender.setAppend(true);
        assertTrue(appender.isAppend());
    }

    @Test
    public void testSetBufferSizeReflectively() throws Exception {
        FileSize newSize = new FileSize(4096);
        appender.setBufferSize(newSize);

        // bufferSize is private – use reflection to verify the change
        Field bufField = FileAppender.class.getDeclaredField("bufferSize");
        bufField.setAccessible(true);
        FileSize actual = (FileSize) bufField.get(appender);
        assertEquals(4096L, actual.getSize());
    }

    /*** 3. Edge case & exception tests ***/

    @Test
    public void testOpenFileCreatesFileAndParentDirectories() throws IOException {
        // target file in a non‑existent sub‑directory
        File target = new File(tempDir, "subdir/log.txt");
        assertFalse(target.getParentFile().exists());

        appender.openFile(target.getAbsolutePath());

        // parent directory should have been created
        assertTrue(target.getParentFile().exists());
        // file should now exist
        assertTrue(target.exists());

        // output stream must be a ResilientFileOutputStream pointing to the same file
        assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) appender.getOutputStream();
        assertEquals(target.getAbsolutePath(), rfos.getFile().getAbsolutePath());
    }

    @Test(expected = IOException.class)
    public void testOpenFileThrowsWhenPathIsDirectory() throws IOException {
        // use the temporary directory itself as the "file" argument – this should cause
        // ResilientFileOutputStream to throw a FileNotFoundException (subclass of IOException)
        appender.openFile(tempDir.getAbsolutePath());
    }

    @Test
    public void testWriteOutInPrudentModeWritesBytes() throws Exception {
        // configure prudent mode and open a real file
        appender.setPrudent(true);
        File logFile = new File(tempDir, "prudent.log");
        appender.openFile(logFile.getAbsolutePath());

        // invoke the protected writeOut via the test subclass
        String message = "prudent‑test‑message";
        appender.invokeWriteOut(message);

        // verify that the file now contains the encoded message
        byte[] content = Files.readAllBytes(logFile.toPath());
        assertArrayEquals(message.getBytes(java.nio.charset.StandardCharsets.UTF_8), content);
    }

    @Test
    public void testReleaseFileLockHandlesNullGracefully() {
        // should not throw any exception
        appender.invokeReleaseFileLock(null);
    }

    /*** 4. Additional sanity checks for start/stop (no‑exception path) ***/

    @Test
    public void testStartWithoutFileLogsErrorButDoesNotThrow() {
        // No file is set – start() should record an error but not throw
        // We simply verify that calling start() does not raise an exception.
        appender.start();
        assertFalse(appender.isStarted()); // because of missing file
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        // stop() should be a no‑op when the appender hasn't been started
        // No exception should be thrown.
        appender.stop();
        assertFalse(appender.isStarted());
    }
}
