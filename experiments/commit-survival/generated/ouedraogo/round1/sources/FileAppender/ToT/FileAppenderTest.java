package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileAppender}.
 *
 * <p>The tests intentionally avoid any third‑party mocking frameworks.
 * All collaborators are real, minimal implementations that are sufficient
 * for exercising the behaviour of {@code FileAppender}.</p>
 */
public class FileAppenderTest {

    /** Simple {@link Context} implementation that stores objects in a map. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private StatusManager statusManager = new SimpleStatusManager();

        @Override public void setObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) { statusManager.add(new SimpleStatus(Status.INFO, msg, this)); }
        @Override public void addInfo(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.INFO, msg, ex, this)); }
        @Override public void addWarn(String msg) { statusManager.add(new SimpleStatus(Status.WARN, msg, this)); }
        @Override public void addWarn(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.WARN, msg, ex, this)); }
        @Override public void addError(String msg) { statusManager.add(new SimpleStatus(Status.ERROR, msg, this)); }
        @Override public void addError(String msg, Throwable ex) { statusManager.add(new SimpleStatus(Status.ERROR, msg, ex, this)); }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Context getContext() { return this; }
        @Override public void setContext(Context context) { /* no‑op – this is the root context */ }
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
    }

    /** Very small {@link StatusManager} that just records statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final java.util.List<Status> list = new java.util.ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public int getCount() { return list.size(); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(list); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex, null)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex, null)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex, null)); }
        // The remaining methods are not required for the tests.
        @Override public void add(Status status, int maxSize) {}
        @Override public java.util.List<Status> getCopyOfStatusList(int maxSize) { return null; }
        @Override public void clear() {}
    }

    /** Minimal {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private final Context origin;

        SimpleStatus(int level, String message, Context origin) {
            this(level, message, null, origin);
        }

        SimpleStatus(int level, String message, Throwable throwable, Context origin) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
            this.origin = origin;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Context getOrigin() { return origin; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Trivial encoder that writes the {@code toString()} representation of the event. */
    private static class StringEncoder<E> implements Encoder<E> {
        @Override public byte[] encode(E event) {
            return event == null ? null : event.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }
        @Override public byte[] headerBytes() { return null; }
        @Override public byte[] footerBytes() { return null; }
        @Override public void close() throws IOException {}
        @Override public void init(java.io.OutputStream os) throws IOException {}
        @Override public String getContentType() { return "text/plain"; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    private FileAppender<String> appender;
    private SimpleContext context;
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        context = new SimpleContext();
        appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("testAppender");
        // use a temporary file for every test; it will be deleted in @After
        tempFile = File.createTempFile("logback-test-", ".log");
        // ensure the file does not exist before the appender opens it
        assertTrue(tempFile.delete());
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /** 1. Verify that {@code setFile} trims surrounding whitespace. */
    @Test
    public void setFileTrimsWhitespace() {
        appender.setFile("   " + tempFile.getAbsolutePath() + "   ");
        assertEquals(tempFile.getAbsolutePath(), appender.getFile());
    }

    /** 2. Normal start – file is set, no collisions, appender becomes started and
     *    holds a {@link ResilientFileOutputStream}. */
    @Test
    public void startOpensFileWhenFileIsSet() throws Exception {
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder<>());
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("Output stream must be a ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);
        assertTrue("Log file must exist after start", tempFile.exists());
    }

    /** 3. Starting without configuring a file must leave the appender stopped. */
    @Test
    public void startFailsWhenFileNotSet() {
        appender.setEncoder(new StringEncoder<>());
        appender.start();

        assertFalse("Appender must not be started when file is missing", appender.isStarted());
    }

    /** 4. Collision detection – if a previous appender already uses the same file,
     *    start must abort and the appender stays stopped. */
    @Test
    public void startDetectsFileCollisionAndAborts() {
        // Prepare the collision map in the context
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("previousAppender", tempFile.getAbsolutePath());
        context.setObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder<>());
        appender.start();

        assertFalse("Appender must not start when a filename collision is detected", appender.isStarted());
        // the map should still contain the previous entry and NOT add a new one for this appender
        assertEquals("Collision map size must remain 1", 1, collisionMap.size());
        assertTrue("Collision map must still contain the previous entry",
                collisionMap.containsKey("previousAppender"));
    }

    /** 5. In prudent mode the {@code append} flag is forced to {@code true}. */
    @Test
    public void prudentModeForcesAppendTrue() throws Exception {
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);          // user tried to disable append
        appender.setPrudent(true);          // prudent mode enabled
        appender.setEncoder(new StringEncoder<>());
        appender.start();

        assertTrue("Append flag must be forced to true in prudent mode", appender.isAppend());
        // also verify that the file was opened successfully
        assertTrue("File must exist after start", tempFile.exists());
    }

    /** 6. {@code openFile} must create missing parent directories. */
    @Test
    public void openFileCreatesMissingParentDirectories() throws Exception {
        File nestedDir = new File(tempFile.getParentFile(), "nested/dir/structure");
        File nestedFile = new File(nestedDir, "deep.log");
        assertFalse("Parent directories must not exist before start", nestedDir.exists());

        appender.setFile(nestedFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder<>());
        appender.start();

        assertTrue("Parent directories must be created", nestedDir.isDirectory());
        assertTrue("Log file must be created", nestedFile.isFile());
    }

    /** 7. In prudent mode a log event must be written safely to the file. */
    @Test
    public void safeWriteOutWritesBytesWhenPrudent() throws Exception {
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setEncoder(new StringEncoder<>());
        appender.start();

        String message = "prudent‑test‑message";
        appender.doAppend(message);   // triggers writeOut → safeWriteOut

        // read back the file content
        String fileContent = new String(java.nio.file.Files.readAllBytes(tempFile.toPath()),
                java.nio.charset.StandardCharsets.UTF_8);
        assertTrue("File must contain the logged message", fileContent.contains(message));
    }

    /** 8. After {@code stop()}, the appender's name must be removed from the collision map. */
    @Test
    public void stopRemovesNameFromCollisionMap() throws Exception {
        // put an empty map into the context so that start will populate it
        Map<String, String> collisionMap = new HashMap<>();
        context.setObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder<>());
        appender.start();

        assertTrue("Collision map must contain the appender after start",
                collisionMap.containsKey(appender.getName()));

        appender.stop();

        assertFalse("Collision map must no longer contain the appender after stop",
                collisionMap.containsKey(appender.getName()));
    }
}
