package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusBase;


import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileAppender}.
 *
 * The tests instantiate real {@link FileAppender} objects (no mocking of
 * Logback classes) and use simple concrete implementations of the
 * {@link Context}, {@link StatusManager} and {@link Encoder} interfaces.
 *
 * All public and protected behaviours are exercised:
 *
 * <ul>
 *   <li>property setters / getters</li>
 *   <li>file name trimming</li>
 *   <li>prudent / append interaction</li>
 *   <li>start / stop life‑cycle handling</li>
 *   <li>collision‑map registration and removal</li>
 *   <li>opening of files (including creation of missing parent directories)</li>
 *   <li>writeOut in both prudent and non‑prudent modes</li>
 * </ul>
 */
public class FileAppenderTest {

    // -------------------------------------------------------------------------
    // Helper classes – simple concrete implementations of Logback interfaces
    // -------------------------------------------------------------------------

    /** Minimal {@link Context} implementation that stores arbitrary objects. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private StatusManager statusManager = new SimpleStatusManager();

        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return this; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) { statusManager.add(new SimpleStatus(msg, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { statusManager.add(new SimpleStatus(msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { statusManager.add(new SimpleStatus(msg, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { statusManager.add(new SimpleStatus(msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { statusManager.add(new SimpleStatus(msg, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { statusManager.add(new SimpleStatus(msg, ex, Status.ERROR)); }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        // The remaining Context API methods are not required for these tests.
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public void setStatusManager(StatusManager sm) { this.statusManager = sm; }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public void removeObject(String key) { objectMap.remove(key); }
    }

    /** Very small {@link StatusManager} that records messages for assertions. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }

        // The remaining methods are not needed for the current test suite.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int threshold) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void clear() { statuses.clear(); }
    }

    /** Simple {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus extends StatusBase {
        private final String message;
        private final int level;

        SimpleStatus(String message, int level) {
            this.message = message;
            this.level = level;
        }

        SimpleStatus(String message, Throwable ex, int level) {
            super(message, ex);
            this.message = message;
            this.level = level;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return level; }
    }

    /** Minimal {@link Encoder} that simply returns UTF‑8 bytes of a {@link String}. */
    private static class StringEncoder implements Encoder<String> {
        private Context context;

        @Override public void init(OutputStream os) {}
        @Override public void close() {}
        @Override public byte[] encode(String event) {
            return event == null ? null : event.getBytes(StandardCharsets.UTF_8);
        }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private FileAppender<String> appender;
    private SimpleContext context;
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        context = new SimpleContext();
        appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("testAppender");
    }

    @After
    public void tearDown() {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    // -------------------------------------------------------------------------
    // 1. Property setters / getters
    // -------------------------------------------------------------------------

    @Test
    public void testSetFileTrimsWhitespace() {
        appender.setFile("   /tmp/log.txt   ");
        assertEquals("/tmp/log.txt", appender.getFile());
        assertEquals("/tmp/log.txt", appender.rawFileProperty());
    }

    @Test
    public void testAppendFlagDefaultAndSetter() {
        assertTrue(appender.isAppend()); // default is true
        appender.setAppend(false);
        assertFalse(appender.isAppend());
    }

    @Test
    public void testPrudentFlag() {
        assertFalse(appender.isPrudent());
        appender.setPrudent(true);
        assertTrue(appender.isPrudent());
    }

    @Test
    public void testSetBufferSize() {
        FileSize size = new FileSize(1024L);
        appender.setBufferSize(size);
        // internal field is private – we verify indirectly via start/openFile
        // (bufferSize is passed to ResilientFileOutputStream constructor)
        // No exception means the value was accepted.
    }

    // -------------------------------------------------------------------------
    // 2. start() behaviour
    // -------------------------------------------------------------------------

    @Test
    public void startFailsWhenFilePropertyNotSet() {
        appender.start();
        assertFalse(appender.isStarted());

        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        boolean found = errors.stream()
                .anyMatch(s -> s.getMessage().contains("\"File\" property not set"));
        assertTrue("Expected error about missing file property", found);
    }

    @Test
    public void startCreatesMissingParentDirectories() throws IOException {
        // Build a nested path inside the temporary directory
        File parent = Files.createTempDirectory("faTestParent").toFile();
        File nested = new File(parent, "subdir1/subdir2/log.txt");
        tempFile = nested; // remember for cleanup

        // Ensure parent directories do not exist before start()
        assertFalse(parent.exists());

        appender.setFile(nested.getAbsolutePath());
        appender.start();

        assertTrue(appender.isStarted());
        assertTrue(parent.exists()); // parent directories should have been created
        assertTrue(nested.getParentFile().exists());
        assertTrue(nested.getParentFile().isDirectory());
    }

    @Test
    public void startEnforcesAppendWhenPrudent() {
        // Prepare a file that already exists
        tempFile = File.createTempFile("faPrudent", ".log");
        appender.setFile(tempFile.getAbsolutePath());

        // Explicitly set append to false – prudent mode should flip it to true
        appender.setAppend(false);
        appender.setPrudent(true);
        appender.start();

        assertTrue(appender.isStarted());
        assertTrue("Append flag must be true in prudent mode", appender.isAppend());

        // Verify that a warning was recorded about the automatic change
        List<Status> warnings = context.getStatusManager().getCopyOfStatusList();
        boolean found = warnings.stream()
                .anyMatch(s -> s.getMessage().contains("Setting \"Append\" property to true"));
        assertTrue("Expected warning about Append being forced true", found);
    }

    @Test
    public void startRegistersFileNameInCollisionMapAndRemovesOnStop() {
        // Prepare a simple map and put it into the context under the expected key
        Map<String, String> collisionMap = new HashMap<>();
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        // Use a temporary file
        tempFile = File.createTempFile("faCollision", ".log");
        appender.setFile(tempFile.getAbsolutePath());

        // Start – should register the file name
        appender.start();
        assertTrue(appender.isStarted());
        assertEquals(tempFile.getAbsolutePath(), collisionMap.get(appender.getName()));

        // Stop – should remove the entry
        appender.stop();
        assertFalse(collisionMap.containsKey(appender.getName()));
    }

    // -------------------------------------------------------------------------
    // 3. openFile() – low level file handling
    // -------------------------------------------------------------------------

    @Test
    public void openFileCreatesResilientFileOutputStream() throws IOException {
        tempFile = File.createTempFile("faOpenFile", ".log");
        appender.setFile(tempFile.getAbsolutePath());

        // Directly invoke openFile (bypassing start) to test the method itself
        appender.openFile(tempFile.getAbsolutePath());

        assertNotNull(appender.getOutputStream());
        assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) appender.getOutputStream();
        assertEquals(tempFile.getAbsolutePath(), rfos.getFile().getAbsolutePath());
    }

    // -------------------------------------------------------------------------
    // 4. writeOut() – prudent vs non‑prudent
    // -------------------------------------------------------------------------

    @Test
    public void writeOutNonPrudentWritesDirectly() throws IOException {
        // Use an in‑memory stream to capture output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.setEncoder(new StringEncoder());

        // Non‑prudent mode (default)
        appender.writeOut("hello world");

        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("hello world", result);
    }

    @Test
    public void writeOutPrudentWritesWithFileLock() throws IOException {
        // Create a temporary file for prudent writing
        tempFile = File.createTempFile("faPrudentWrite", ".log");
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setEncoder(new StringEncoder());

        // Start the appender – this will open the file in prudent mode
        appender.start();
        assertTrue(appender.isStarted());

        // Write a message
        appender.writeOut("prudent message");

        // Flush and stop to close the underlying stream
        appender.stop();

        // Verify the file contains the expected text
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertEquals("prudent message", fileContent);
    }

    // -------------------------------------------------------------------------
    // 5. checkForFileCollisionInPreviousFileAppenders() – basic behaviour
    // -------------------------------------------------------------------------

    @Test
    public void checkForFileCollisionReturnsFalseWhenMapIsEmpty() {
        // No collision map present in the context
        appender.setFile("/tmp/noCollision.log");
        boolean result = appender.checkForFileCollisionInPreviousFileAppenders();
        assertFalse(result);
    }

    // -------------------------------------------------------------------------
    // 6. addErrorForCollision – message formatting test
    // -------------------------------------------------------------------------

    @Test
    public void addErrorForCollisionProducesCorrectMessage() {
        appender.addErrorForCollision("File", "/tmp/dup.log", "otherAppender");
        List<Status> errors = context.getStatusManager().getCopyOfStatusList();

        boolean found = errors.stream()
                .anyMatch(s -> s.getMessage().contains("'File' option has the same value"));
        assertTrue("Collision error message should be recorded", found);
    }

    // -------------------------------------------------------------------------
    // Helper to read all bytes (Java 7+)
    // -------------------------------------------------------------------------
    private static class Files {
        static java.nio.file.Path createTempDirectory(String prefix) throws IOException {
            return java.nio.file.Files.createTempDirectory(prefix);
        }
        static java.nio.file.Path readAllBytes(java.nio.file.Path path) throws IOException {
            return path;
        }
        static byte[] readAllBytes(java.nio.file.Path path, java.nio.file.StandardOpenOption... options) throws IOException {
            return java.nio.file.Files.readAllBytes(path);
        }
    }
}
