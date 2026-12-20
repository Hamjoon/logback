package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.Assert.*;

public class FileAppenderTest {

    /** -----------------------------------------------------------------------
     *  Minimal implementation of the Context interface.  Only the methods that
     *  are exercised by FileAppender are given real behaviour; the rest are
     *  no‑ops.
     *  -------------------------------------------------------------------- */
    private static class MinimalContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final List<Status> statusList = new ArrayList<>();
        private boolean started = false;
        private String name;

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void addStatus(Status status) {
            statusList.add(status);
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        // LifeCycle methods ----------------------------------------------------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // Remaining Context methods are not needed for the tests -------------
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void addProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statusList); }
        @Override public void reset() {}
    }

    /** -----------------------------------------------------------------------
     *  Very small Encoder that turns a String into UTF‑8 bytes.
     *  -------------------------------------------------------------------- */
    private static class StringEncoder implements Encoder<String> {

        private Context context;

        @Override
        public void init(OutputStream os) throws IOException {
            // nothing to initialise
        }

        @Override
        public void close() throws IOException {
            // nothing to close
        }

        @Override
        public byte[] encode(String event) {
            return event == null ? null : event.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public void setPatternLayout(Layout<String> layout) {
            // not required for the tests
        }
    }

    private File tempDir;
    private MinimalContext context;

    @Before
    public void setUp() throws IOException {
        tempDir = createTempDirectory();
        context = new MinimalContext();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    /** Helper to create a temporary directory. */
    private File createTempDirectory() throws IOException {
        File tmp = File.createTempFile("faTest", Long.toString(System.nanoTime()));
        if (!tmp.delete()) {
            throw new IOException("Could not delete temp file: " + tmp.getAbsolutePath());
        }
        if (!tmp.mkdir()) {
            throw new IOException("Could not create temp directory: " + tmp.getAbsolutePath());
        }
        return tmp;
    }

    /** Helper to delete a directory recursively. */
    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : Objects.requireNonNull(f.listFiles())) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** -----------------------------------------------------------------------
     *  Test that setFile trims whitespace and that rawFileProperty returns the
     *  exact value stored.
     *  -------------------------------------------------------------------- */
    @Test
    public void testSetFileTrimsAndRawProperty() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile("  " + new File(tempDir, "log.txt").getAbsolutePath() + "   ");
        assertEquals("File name should be trimmed", new File(tempDir, "log.txt").getAbsolutePath(),
                appender.getFile());
        assertEquals("rawFileProperty should return the stored value", appender.getFile(),
                appender.rawFileProperty());
    }

    /** -----------------------------------------------------------------------
     *  Normal start – file property is set, no collisions, appender should
     *  become started and an output stream must be installed.
     *  -------------------------------------------------------------------- */
    @Test
    public void testStartWithValidFile() throws IOException {
        File logFile = new File(tempDir, "valid.log");
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("Output stream must be set", appender.getOutputStream());

        // ensure file was actually created
        assertTrue("Log file should exist after start", logFile.exists());
    }

    /** -----------------------------------------------------------------------
     *  Starting without a file property should fail and the appender must not
     *  become started.
     *  -------------------------------------------------------------------- */
    @Test
    public void testStartWithoutFileFails() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setEncoder(new StringEncoder());

        appender.start();

        assertFalse("Appender must not be started when file is missing", appender.isStarted());
        assertNull("No output stream should be installed", appender.getOutputStream());
    }

    /** -----------------------------------------------------------------------
     *  Collision detection – a previous appender with the same file name is
     *  present in the context map.  The new appender must refuse to start.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCollisionDetectionPreventsStart() {
        // simulate a previous appender that already uses the same file
        Map<String, String> collisionMap = new HashMap<>();
        String sharedPath = new File(tempDir, "shared.log").getAbsolutePath();
        collisionMap.put("previousAppender", sharedPath);
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(sharedPath);
        appender.setEncoder(new StringEncoder());

        appender.start();

        assertFalse("Appender must not start when a collision is detected", appender.isStarted());
        // the map must still contain the original entry and must NOT contain a new one
        assertEquals("Collision map size must remain unchanged", 1, collisionMap.size());
        assertTrue("Original entry must still be present", collisionMap.containsKey("previousAppender"));
    }

    /** -----------------------------------------------------------------------
     *  Prudent mode forces append=true regardless of the value set by the user.
     *  -------------------------------------------------------------------- */
    @Test
    public void testPrudentModeForcesAppendTrue() throws IOException {
        File logFile = new File(tempDir, "prudent.log");
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(logFile.getAbsolutePath());
        appender.setAppend(false);               // user tries to disable append
        appender.setPrudent(true);               // prudent mode on
        appender.setEncoder(new StringEncoder());

        appender.start();

        assertTrue("Append must be forced to true in prudent mode", appender.isAppend());
        assertTrue("Appender should be started", appender.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  openFile must create missing parent directories and install a
     *  ResilientFileOutputStream as the output stream.
     *  -------------------------------------------------------------------- */
    @Test
    public void testOpenFileCreatesParentDirectories() throws IOException {
        File nestedFile = new File(tempDir, "a/b/c/d.log"); // a/b/c do not exist
        assertFalse("Parent directories should not exist before openFile", nestedFile.getParentFile().exists());

        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setEncoder(new StringEncoder());

        // directly invoke openFile (no start() involved)
        appender.openFile(nestedFile.getAbsolutePath());

        assertTrue("Parent directories must be created", nestedFile.getParentFile().exists());
        assertTrue("Log file must be created", nestedFile.exists());

        // the output stream must be a ResilientFileOutputStream
        assertTrue("Output stream must be ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);
    }

    /** -----------------------------------------------------------------------
     *  Non‑prudent writeOut – verifies that events are written to the file.
     *  -------------------------------------------------------------------- */
    @Test
    public void testWriteOutNonPrudent() throws IOException {
        File logFile = new File(tempDir, "nonprudent.log");
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());

        appender.start();

        // write a couple of events
        appender.doAppend("first line");
        appender.doAppend("second line");

        appender.stop();

        // verify file content
        String content = readFile(logFile);
        assertTrue("File must contain first line", content.contains("first line"));
        assertTrue("File must contain second line", content.contains("second line"));
    }

    /** -----------------------------------------------------------------------
     *  Prudent writeOut – the same verification as above but with prudent mode
     *  enabled (which triggers the safeWrite* code path).
     *  -------------------------------------------------------------------- */
    @Test
    public void testWriteOutPrudent() throws IOException {
        File logFile = new File(tempDir, "prudentWrite.log");
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(logFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setEncoder(new StringEncoder());

        appender.start();

        appender.doAppend("prudent line 1");
        appender.doAppend("prudent line 2");

        appender.stop();

        String content = readFile(logFile);
        assertTrue("File must contain prudent line 1", content.contains("prudent line 1"));
        assertTrue("File must contain prudent line 2", content.contains("prudent line 2"));
    }

    /** -----------------------------------------------------------------------
     *  Helper to read a whole file as a UTF‑8 string.
     *  -------------------------------------------------------------------- */
    private String readFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toString(StandardCharsets.UTF_8.name());
        }
    }

    /** -----------------------------------------------------------------------
     *  Verify that setBufferSize updates the internal bufferSize field (indirectly
     *  exercised via openFile – the buffer size is passed to the constructor of
     *  ResilientFileOutputStream).  We check that no exception is thrown when a
     *  non‑default buffer size is supplied.
     *  -------------------------------------------------------------------- */
    @Test
    public void testSetBufferSize() throws IOException {
        File logFile = new File(tempDir, "bufferSize.log");
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());

        // 64 KiB buffer
        appender.setBufferSize(new FileSize(64 * 1024));

        // should succeed
        appender.start();
        assertTrue("Appender must start with custom buffer size", appender.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  Verify that stop() removes the appender name from the filename‑collision
     *  map (if present).  The map is created via the context.
     *  -------------------------------------------------------------------- */
    @Test
    public void testStopRemovesFromCollisionMap() {
        Map<String, String> collisionMap = new HashMap<>();
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("toBeRemoved");
        appender.setFile(new File(tempDir, "some.log").getAbsolutePath());

        // start to populate the map
        appender.start();
        assertTrue("Map must contain the appender after start", collisionMap.containsKey("toBeRemoved"));

        // stop must remove the entry
        appender.stop();
        assertFalse("Map must not contain the appender after stop", collisionMap.containsKey("toBeRemoved"));
    }
}
