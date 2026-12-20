package ch.qos.logback.core;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileAppender}.
 *
 * The tests deliberately avoid any external mocking framework – they build
 * concrete instances of the required Logback classes (or very small test‑only
 * stubs) and exercise the public API of {@code FileAppender}.
 *
 * The suite covers:
 *
 * <ul>
 *   <li>basic property setters/getters (file name, append, prudent, buffer size)</li>
 *   <li>the {@code start()} life‑cycle method, including collision detection</li>
 *   <li>the {@code stop()} method and its interaction with the collision map</li>
 *   <li>opening a file (parent directory creation)</li>
 *   <li>prudent mode write‑out (locking, writing and flushing)</li>
 * </ul>
 *
 * All temporary files are created inside the system temporary directory and
 * deleted after the test run.
 */
public class FileAppenderTest {

    /** Simple {@link Context} implementation that stores objects in a map. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name = "testContext";

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void putProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(); }
        @Override public Properties getCopyOfPropertyMapAsProperties() { return new Properties(); }
        @Override public void addProperty(String key, String value) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** Very small {@link Encoder} that simply returns the UTF‑8 bytes of the input string. */
    private static class StringEncoder implements Encoder<String>, ContextAware {
        private ContextAwareBase delegate = new ContextAwareBase();

        @Override public void start() {}
        @Override public void stop() {}
        @Override public byte[] encode(String event) {
            return event == null ? null : event.getBytes(StandardCharsets.UTF_8);
        }
        @Override public void close() {}
        @Override public void setContext(Context context) { delegate.setContext(context); }
        @Override public Context getContext() { return delegate.getContext(); }
        @Override public void addInfo(String msg) { delegate.addInfo(msg); }
        @Override public void addInfo(String msg, Throwable ex) { delegate.addInfo(msg, ex); }
        @Override public void addWarn(String msg) { delegate.addWarn(msg); }
        @Override public void addWarn(String msg, Throwable ex) { delegate.addWarn(msg, ex); }
        @Override public void addError(String msg) { delegate.addError(msg); }
        @Override public void addError(String msg, Throwable ex) { delegate.addError(msg, ex); }
    }

    /**
     * Exposes the protected {@code writeOut} method so that we can trigger
     * the prudent‑mode code path from the test.
     */
    private static class TestableFileAppender extends FileAppender<String> {
        void invokeWriteOut(String event) throws IOException {
            super.writeOut(event);
        }
    }

    private SimpleContext context;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        context = new SimpleContext();
        tempDir = new File(System.getProperty("java.io.tmpdir"),
                "FileAppenderTest-" + System.nanoTime());
        assertTrue("Could not create temp directory", tempDir.mkdirs());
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

    /** --------------------------------------------------------------
     *  BASIC PROPERTY SETTERS / GETTERS
     *  -------------------------------------------------------------- */
    @Test
    public void testFileAndAppendProperties() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);

        // default append is true
        assertTrue(appender.isAppend());

        // change append
        appender.setAppend(false);
        assertFalse(appender.isAppend());

        // set file name (trailing spaces must be trimmed)
        appender.setFile("  " + tempDir.getAbsolutePath() + "/log.txt  ");
        assertEquals(tempDir.getAbsolutePath() + "/log.txt", appender.getFile());
        assertEquals(appender.getFile(), appender.rawFileProperty());
    }

    @Test
    public void testPrudentAndBufferSize() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);

        // default prudent is false
        assertFalse(appender.isPrudent());

        appender.setPrudent(true);
        assertTrue(appender.isPrudent());

        // buffer size change
        FileSize newSize = new FileSize(1024L);
        appender.setBufferSize(newSize);
        // No direct getter – we verify indirectly by opening a file
        appender.setFile(new File(tempDir, "bufsize.txt").getAbsolutePath());
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
    }

    /** --------------------------------------------------------------
     *  LIFECYCLE: start() & stop()
     *  -------------------------------------------------------------- */
    @Test
    public void testStartAndStopWithoutFile() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        // No file set – start should fail and the appender stays stopped
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartCreatesParentDirectories() throws IOException {
        File deepFile = new File(tempDir,
                "a/b/c/d/e/f/log.txt"); // many missing directories
        assertFalse(deepFile.getParentFile().exists());

        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(deepFile.getAbsolutePath());
        appender.start();

        assertTrue("Parent directories must have been created",
                deepFile.getParentFile().exists());
        assertTrue(appender.isStarted());

        // clean up
        appender.stop();
    }

    @Test
    public void testStartWithPrudentForcesAppendTrue() throws IOException {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setPrudent(true);
        appender.setAppend(false); // user tries to disable append
        appender.setFile(new File(tempDir, "prudent.txt").getAbsolutePath());

        appender.start();

        // In prudent mode the appender must have forced append to true
        assertTrue("Append must be forced to true in prudent mode",
                appender.isAppend());
        assertTrue(appender.isStarted());

        appender.stop();
    }

    @Test
    public void testCollisionDetectionBetweenTwoAppenders() throws IOException {
        // First appender – should start normally and register its file name
        FileAppender<String> first = new FileAppender<>();
        first.setContext(context);
        first.setName("first");
        File firstFile = new File(tempDir, "collision.txt");
        first.setFile(firstFile.getAbsolutePath());
        first.start();
        assertTrue(first.isStarted());

        // Second appender – same file name, different name
        FileAppender<String> second = new FileAppender<>();
        second.setContext(context);
        second.setName("second");
        second.setFile(firstFile.getAbsolutePath());

        second.start();

        // Because of the collision the second appender must NOT be started
        assertFalse(second.isStarted());

        // After stopping the first appender the entry must be removed from the map
        first.stop();
        Map<String, String> map = ContextUtil.getFilenameCollisionMap(context);
        assertFalse("Collision map must not contain the first appender after stop",
                map.containsKey("first"));
    }

    /** --------------------------------------------------------------
     *  PRUDENT MODE WRITE OUT
     *  -------------------------------------------------------------- */
    @Test
    public void testPrudentWriteOutWritesBytesToFile() throws Exception {
        File logFile = new File(tempDir, "prudentWrite.txt");
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(context);
        appender.setPrudent(true);
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());
        appender.start();

        assertTrue("Appender must be started", appender.isStarted());

        // Write two events – the second write should append after the first
        appender.invokeWriteOut("first line");
        appender.invokeWriteOut(System.lineSeparator() + "second line");

        appender.stop();

        // Verify file content
        String content = readFile(logFile);
        assertEquals("first line" + System.lineSeparator() + "second line", content);
    }

    private String readFile(File f) throws IOException {
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toString(StandardCharsets.UTF_8.name());
        }
    }

    /** --------------------------------------------------------------
     *  INTERNAL HELPERS (addErrorForCollision) – exercised via public API
     *  -------------------------------------------------------------- */
    @Test
    public void testAddErrorForCollisionMessageIsLogged() throws IOException {
        // The message is emitted via addError – we capture it by providing a
        // custom ContextAwareBase that records the last error message.
        class RecordingContext extends SimpleContext {
            String lastError;

            @Override public void addError(String msg) {
                lastError = msg;
            }
        }

        RecordingContext rc = new RecordingContext();

        FileAppender<String> app = new FileAppender<>();
        app.setContext(rc);
        app.setName("first");
        File f = new File(tempDir, "collision2.txt");
        app.setFile(f.getAbsolutePath());
        app.start(); // registers the file name

        // second appender with same file name
        FileAppender<String> second = new FileAppender<>();
        second.setContext(rc);
        second.setName("second");
        second.setFile(f.getAbsolutePath());
        second.start(); // should trigger collision

        assertNotNull("An error message must have been recorded", rc.lastError);
        assertTrue("Error must mention the colliding option name",
                rc.lastError.contains("'File' option has the same value"));
        assertTrue("Error must mention the earlier appender name",
                rc.lastError.contains("[first]"));
    }

}
