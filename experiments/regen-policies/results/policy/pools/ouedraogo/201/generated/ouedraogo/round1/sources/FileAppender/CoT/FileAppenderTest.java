package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link FileAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API (setFile, isAppend, rawFileProperty, getFile, isPrudent, setPrudent,
 *       setAppend, setBufferSize, start, stop, openFile)</li>
 *   <li>Edge‑cases such as null/blank file names, prudent mode forcing append,
 *       parent‑directory creation, filename‑collision detection and removal.</li>
 *   <li>Protected behaviour exercised via a concrete test subclass.</li>
 * </ul>
 */
public class FileAppenderTest {

    /** a temporary directory used for all file‑system tests */
    private File tempDir;

    /** a concrete subclass that exposes protected members for testing */
    private static class TestableFileAppender extends FileAppender<String> {

        /** expose protected methods */
        public boolean callCheckForFileCollisionInPreviousFileAppenders() {
            return super.checkForFileCollisionInPreviousFileAppenders();
        }

        public void callAddErrorForCollision(String opt, String val, String appender) {
            super.addErrorForCollision(opt, val, appender);
        }

        public void callSafeWriteOut(String event) {
            super.safeWriteOut(event);
        }

        public void callSafeWriteBytes(byte[] bytes) {
            super.safeWriteBytes(bytes);
        }

        public void callReleaseFileLock(java.nio.channels.FileLock lock) {
            super.releaseFileLock(lock);
        }
    }

    /** a very small Encoder implementation used for safeWriteOut tests */
    private static class SimpleStringEncoder implements Encoder<String> {
        private Context context;

        @Override
        public byte[] encode(String event) {
            return event == null ? null : event.getBytes();
        }

        @Override
        public void close() { }

        @Override
        public void init(OutputStream os) { }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("faTest").toFile();
        tempDir.deleteOnExit();
    }

    @After
    public void tearDown() {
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

    /** --------------------------------------------------------------------
     *  1. Public method signatures extracted from FileAppender
     * -------------------------------------------------------------------- */
    // public void setFile(String file)
    // public boolean isAppend()
    // public final String rawFileProperty()
    // public String getFile()
    // public void start()
    // public void stop()
    // public boolean isPrudent()
    // public void setPrudent(boolean prudent)
    // public void setAppend(boolean append)
    // public void setBufferSize(FileSize bufferSize)
    // public void openFile(String file_name) throws IOException

    /** --------------------------------------------------------------------
     *  2. Basic functionality tests for the public API
     * -------------------------------------------------------------------- */

    @Test
    public void testSetFileAndGetters() {
        TestableFileAppender appender = new TestableFileAppender();
        // null handling
        appender.setFile(null);
        assertNull(appender.getFile());
        assertNull(appender.rawFileProperty());

        // trimming of whitespace
        appender.setFile("  " + tempDir.getAbsolutePath() + "/log.txt  ");
        String expected = tempDir.getAbsolutePath() + "/log.txt";
        assertEquals(expected, appender.getFile());
        assertEquals(expected, appender.rawFileProperty());
    }

    @Test
    public void testAppendFlag() {
        TestableFileAppender appender = new TestableFileAppender();
        assertTrue(appender.isAppend()); // default true
        appender.setAppend(false);
        assertFalse(appender.isAppend());
    }

    @Test
    public void testPrudentFlag() {
        TestableFileAppender appender = new TestableFileAppender();
        assertFalse(appender.isPrudent());
        appender.setPrudent(true);
        assertTrue(appender.isPrudent());
    }

    @Test
    public void testSetBufferSize() {
        TestableFileAppender appender = new TestableFileAppender();
        FileSize fs = new FileSize(12345L);
        appender.setBufferSize(fs);
        // Use reflection to verify the private field was updated
        try {
            java.lang.reflect.Field f = FileAppender.class.getDeclaredField("bufferSize");
            f.setAccessible(true);
            FileSize actual = (FileSize) f.get(appender);
            assertEquals(fs, actual);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testOpenFileCreatesParentDirectories() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        // a nested directory that does not exist yet
        File nestedFile = new File(tempDir, "a/b/c/log.txt");
        assertFalse(nestedFile.getParentFile().exists());

        appender.openFile(nestedFile.getAbsolutePath());

        // parent directories must have been created
        assertTrue(nestedFile.getParentFile().exists());
        // the file itself must exist (ResilientFileOutputStream creates it lazily,
        // but the stream is opened, which creates the file)
        assertTrue(nestedFile.exists());
    }

    @Test
    public void testStartWithoutFileDoesNotStart() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new ContextBase()); // minimal context
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartWithFileAndNoCollision() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new ContextBase());
        File logFile = new File(tempDir, "app.log");
        appender.setFile(logFile.getAbsolutePath());
        appender.start();
        assertTrue(appender.isStarted());
        // after start, the file should exist
        assertTrue(logFile.exists());
        // stop should clean up
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testPrudentModeForcesAppendTrue() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new ContextBase());
        appender.setPrudent(true);
        appender.setAppend(false); // user tries to set false
        File logFile = new File(tempDir, "prudent.log");
        appender.setFile(logFile.getAbsolutePath());
        appender.start();
        // start() must have forced append to true
        assertTrue(appender.isAppend());
        assertTrue(appender.isStarted());
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     * -------------------------------------------------------------------- */

    @Test
    public void testCollisionDetectionPreventsStart() throws IOException {
        // Prepare a context with an existing filename‑collision map entry
        ContextBase context = new ContextBase();
        Map<String, String> map = new HashMap<>();
        map.put("firstAppender", "shared.log");
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, map);

        // First appender – will register its name and filename
        TestableFileAppender first = new TestableFileAppender();
        first.setContext(context);
        first.setName("firstAppender");
        first.setFile(new File(tempDir, "shared.log").getAbsolutePath());
        first.start();
        assertTrue(first.isStarted());

        // Second appender – same file name, different name => collision
        TestableFileAppender second = new TestableFileAppender();
        second.setContext(context);
        second.setName("secondAppender");
        second.setFile(new File(tempDir, "shared.log").getAbsolutePath());
        second.start();

        // Collision should have prevented start
        assertFalse(second.isStarted());

        // stop() on the first appender must remove its entry from the map
        first.stop();
        assertNull(map.get("firstAppender"));
    }

    @Test
    public void testSafeWriteOutIgnoresNullOrEmptyEncodedBytes() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(new ContextBase());
        appender.setEncoder(new Encoder<String>() {
            @Override public byte[] encode(String event) { return null; }
            @Override public void close() {}
            @Override public void init(OutputStream os) {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        });
        // No exception should be thrown even though encode returns null
        appender.callSafeWriteOut("any");
    }

    @Test
    public void testSafeWriteBytesHandlesNullChannelGracefully() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        // Manually set a ResilientFileOutputStream with a null channel
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(
                new File(tempDir, "dummy.log"), true, 8192);
        // Use reflection to set the private outputStream field of the superclass
        try {
            java.lang.reflect.Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
            outField.setAccessible(true);
            outField.set(appender, rfos);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // Force the channel to null via reflection (ResilientFileOutputStream#getChannel is final,
        // so we cannot change it; instead we simply close the stream which makes the channel null)
        rfos.close();

        // The method must simply return without throwing
        appender.callSafeWriteBytes("data".getBytes());
    }

    @Test
    public void testReleaseFileLockIgnoresInvalidLock() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        // Passing null must be a no‑op and must not throw
        appender.callReleaseFileLock(null);
    }

    /** --------------------------------------------------------------------
     *  4. Helper Context implementation (minimal) used in tests
     * -------------------------------------------------------------------- */
    private static class ContextBase implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private StatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void addCompositeStatusListener(ch.qos.logback.core.spi.CompositeStatusListener listener) { }
        @Override public void removeCompositeStatusListener(ch.qos.logback.core.spi.CompositeStatusListener listener) { }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) { }
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) { }
        @Override public void addTurboFilter(ch.qos.logback.core.turbo.TurboFilter filter) { }
        @Override public void removeTurboFilter(ch.qos.logback.core.turbo.TurboFilter filter) { }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void setStatusManager(StatusManager statusManager) { this.statusManager = statusManager; }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) { }
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void addProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public void reset() { objectMap.clear(); }
    }

    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) { }
        @Override public void addAll(java.util.List<Status> statusList) { }
        @Override public int getCount() { return 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public java.util.List<Status> getCopyOfStatusList(int i) { return java.util.Collections.emptyList(); }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status) { }
        @Override public void addAll(Iterable<Status> statusIterable) { }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) { }
    }
}
