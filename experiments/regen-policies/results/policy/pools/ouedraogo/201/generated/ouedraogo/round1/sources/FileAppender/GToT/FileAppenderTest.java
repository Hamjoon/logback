package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class FileAppenderTest {

    private static final String TEST_CONTENT = "Hello Logback!";
    private File tempDir;
    private File tempFile;

    /**
     * Minimal {@link Context} implementation that returns {@code null} for any object
     * lookup. This is sufficient for the tests because the {@link FileAppender}
     * only uses the context to retrieve the filename‑collision map.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        // The remaining methods of {@link Context} are not needed for these tests.
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(ch.qos.logback.core.status.Status status) {}
        @Override public void addWarn(ch.qos.logback.core.status.Status status) {}
        @Override public void addError(ch.qos.logback.core.status.Status status) {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
    }

    /**
     * Very small {@link Encoder} that simply converts a {@link String}
     * to UTF‑8 bytes. Header, footer and close operations are no‑ops.
     */
    private static class StringEncoder implements Encoder<String> {
        @Override
        public byte[] encode(String event) {
            return event == null ? null : event.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }

        @Override public byte[] headerBytes() { return null; }
        @Override public byte[] footerBytes() { return null; }
        @Override public void close() throws IOException {}
        @Override public void init(java.io.OutputStream os) throws IOException {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * Test subclass that makes the protected {@code writeOut} method public
     * so that we can invoke it from the test code.
     */
    private static class TestableFileAppender extends FileAppender<String> {
        public void publicWriteOut(String event) throws IOException {
            writeOut(event);
        }

        // expose the protected lock for verification (if needed)
        public java.util.concurrent.locks.ReentrantLock getLock() {
            return this.streamWriteLock;
        }
    }

    @Before
    public void setUp() throws IOException {
        tempDir = new File(System.getProperty("java.io.tmpdir"), "faTestDir");
        assertTrue("Unable to create temporary directory", tempDir.mkdir() || tempDir.isDirectory());
        tempFile = new File(tempDir, "test.log");
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempDir != null && tempDir.isDirectory()) {
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }
    }

    /* --------------------------------------------------------------
     *  1.  Public method signatures extraction (documented in comments)
     * -------------------------------------------------------------- */

    // The extracted signatures are verified by the existence of the following tests.

    /* --------------------------------------------------------------
     *  2.  Basic functionality tests for each public method
     * -------------------------------------------------------------- */

    @Test
    public void testSetAndGetFile_TrimsSpaces() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setFile("  " + tempFile.getAbsolutePath() + "  ");
        assertEquals("File name should be trimmed", tempFile.getAbsolutePath(), appender.getFile());
        assertEquals("rawFileProperty should match", tempFile.getAbsolutePath(), appender.rawFileProperty());
    }

    @Test
    public void testSetFile_Null() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setFile(null);
        assertNull("File name should be null when setFile(null) is called", appender.getFile());
    }

    @Test
    public void testIsAppend_DefaultsToTrue() {
        TestableFileAppender appender = new TestableFileAppender();
        assertTrue("Default append flag must be true", appender.isAppend());
    }

    @Test
    public void testSetAppend_ChangesFlag() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setAppend(false);
        assertFalse(appender.isAppend());
    }

    @Test
    public void testIsPrudent_DefaultsToFalse() {
        TestableFileAppender appender = new TestableFileAppender();
        assertFalse("Prudent mode should be false by default", appender.isPrudent());
    }

    @Test
    public void testSetPrudent_EnablesMode() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setPrudent(true);
        assertTrue(appender.isPrudent());
    }

    @Test
    public void testSetBufferSize_UpdatesValue() {
        TestableFileAppender appender = new TestableFileAppender();
        FileSize size = new FileSize(1024L);
        appender.setBufferSize(size);
        // No getter for bufferSize, but we can indirectly verify via reflection
        try {
            java.lang.reflect.Field f = FileAppender.class.getDeclaredField("bufferSize");
            f.setAccessible(true);
            FileSize stored = (FileSize) f.get(appender);
            assertEquals("Buffer size should be updated", size, stored);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testStart_WithNullFile_AddsErrorAndDoesNotStart() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new SimpleContext());
        appender.start();
        assertFalse("Appender must not be started when file is null", appender.isStarted());
    }

    @Test
    public void testStart_PrudentForcesAppendTrue() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new SimpleContext());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setAppend(false); // user tries to disable append
        appender.start();
        assertTrue("Append must be forced to true in prudent mode", appender.isAppend());
        assertTrue("Appender should have started", appender.isStarted());
        // clean up
        appender.stop();
    }

    @Test
    public void testOpenFile_CreatesMissingParentDirectories() throws IOException {
        // create a nested path that does not exist yet
        File nestedDir = new File(tempDir, "nested/level");
        File nestedFile = new File(nestedDir, "nested.log");
        assertFalse("Parent directory must not exist before test", nestedDir.exists());

        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new SimpleContext());
        appender.setFile(nestedFile.getAbsolutePath());
        appender.start(); // start will invoke openFile internally

        assertTrue("Parent directories should have been created", nestedDir.isDirectory());
        assertTrue("File should exist after start()", nestedFile.isFile());

        // cleanup
        appender.stop();
    }

    @Test
    public void testWriteOut_NonPrudent_WritesToFile() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new SimpleContext());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(true);
        appender.setEncoder(new StringEncoder());
        appender.start();

        // write a single event
        appender.publicWriteOut(TEST_CONTENT);
        appender.stop();

        // verify file content
        String content = new String(java.nio.file.Files.readAllBytes(tempFile.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        assertEquals("File content must match the encoded event", TEST_CONTENT, content);
    }

    @Test
    public void testWriteOut_Prudent_UsesSafeWritePath() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new SimpleContext());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setAppend(true);
        appender.setEncoder(new StringEncoder());
        appender.start();

        // first write
        appender.publicWriteOut(TEST_CONTENT);
        // second write to verify that the file pointer is correctly moved
        appender.publicWriteOut(TEST_CONTENT);
        appender.stop();

        String content = new String(java.nio.file.Files.readAllBytes(tempFile.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        assertEquals("Two writes in prudent mode must be concatenated", TEST_CONTENT + TEST_CONTENT, content);
    }

    @Test
    public void testSafeWriteOut_IgnoresEmptyByteArray() throws IOException {
        // Encoder that returns an empty array – safeWriteOut should return early
        Encoder<String> emptyEncoder = new Encoder<String>() {
            @Override public byte[] encode(String event) { return new byte[0]; }
            @Override public byte[] headerBytes() { return null; }
            @Override public byte[] footerBytes() { return null; }
            @Override public void close() {}
            @Override public void init(OutputStream os) {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new SimpleContext());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setEncoder(emptyEncoder);
        appender.start();

        // No exception should be thrown and file should stay empty
        appender.publicWriteOut("any");
        appender.stop();

        assertEquals("File should remain empty when encoder returns empty byte array", 0, tempFile.length());
    }

    @Test
    public void testCollisionDetection_PreventsStart() {
        // Prepare a context containing a collision map with the same file name
        SimpleContext ctx = new SimpleContext();
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("previousAppender", tempFile.getAbsolutePath());
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(ctx);
        appender.setFile(tempFile.getAbsolutePath());

        appender.start();

        assertFalse("Appender must not start when a filename collision is detected", appender.isStarted());
        // the collision map should now contain this appender's name as well (null name -> no entry)
        assertEquals("Collision map size must remain unchanged", 1, collisionMap.size());
    }

    @Test
    public void testStop_CleansCollisionMapEntry() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> collisionMap = new HashMap<>();
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(ctx);
        appender.setName("myAppender");
        appender.setFile(tempFile.getAbsolutePath());

        // start should add the entry
        appender.start();
        assertTrue("Map should contain the appender after start", collisionMap.containsKey("myAppender"));

        // stop should remove it
        appender.stop();
        assertFalse("Map should not contain the appender after stop", collisionMap.containsKey("myAppender"));
    }

    /* --------------------------------------------------------------
     *  4.  Helper methods (none needed beyond those above)
     * -------------------------------------------------------------- */

}
