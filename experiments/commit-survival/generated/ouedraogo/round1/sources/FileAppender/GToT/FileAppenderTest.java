package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API correctness (setters, getters, start/stop, etc.)</li>
 *   <li>Edge‑case handling (null values, whitespace trimming, prudent mode interaction)</li>
 *   <li>Collision detection with previously created appenders</li>
 *   <li>File creation, parent‑directory creation and buffer‑size handling</li>
 *   <li>Safe writing in prudent mode</li>
 * </ul>
 *
 * All tests use real objects – no Mockito or other mocking frameworks are employed,
 * as required by the task description.
 */
public class FileAppenderTest {

    private static final String TEST_DIR = "target/fileappender-test";
    private File testDir;
    private Context context;

    /** Simple {@link Encoder} that encodes a String event as UTF‑8 bytes. */
    private static class StringEncoder implements Encoder<String> {

        @Override
        public byte[] encode(String event) {
            return event == null ? null : event.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }

        @Override
        public void close() throws IOException {
            // nothing to close
        }

        @Override
        public void init(java.io.OutputStream os) throws IOException {
            // no init needed
        }
    }

    @Before
    public void setUp() {
        // create a clean temporary directory for all file operations
        testDir = new File(TEST_DIR);
        if (testDir.exists()) {
            deleteRecursively(testDir);
        }
        assertTrue("Unable to create test directory", testDir.mkdirs());

        // a real Context implementation from Logback (allowed in the classpath)
        context = new ContextBase();
    }

    @After
    public void tearDown() {
        if (testDir.exists()) {
            deleteRecursively(testDir);
        }
    }

    /** Utility to delete a directory tree. */
    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** ------------------- 1. setFile / getFile / rawFileProperty ------------------- */

    @Test
    public void testSetFileTrimsWhitespace() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile("  " + testDir.getAbsolutePath() + "/log.txt  ");
        assertEquals(testDir.getAbsolutePath() + "/log.txt", appender.getFile());
        assertEquals(testDir.getAbsolutePath() + "/log.txt", appender.rawFileProperty());
    }

    @Test
    public void testSetFileWithNull() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(null);
        assertNull(appender.getFile());
        assertNull(appender.rawFileProperty());
    }

    /** ------------------- 2. isAppend / setAppend ------------------- */

    @Test
    public void testDefaultAppendIsTrue() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        assertTrue(appender.isAppend());
    }

    @Test
    public void testSetAppendChangesValue() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setAppend(false);
        assertFalse(appender.isAppend());
    }

    /** ------------------- 3. isPrudent / setPrudent ------------------- */

    @Test
    public void testDefaultPrudentIsFalse() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        assertFalse(appender.isPrudent());
    }

    @Test
    public void testSetPrudent() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setPrudent(true);
        assertTrue(appender.isPrudent());
    }

    /** ------------------- 4. setBufferSize ------------------- */

    @Test
    public void testSetBufferSize() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        FileSize newSize = new FileSize(1024L * 1024L); // 1 MB
        appender.setBufferSize(newSize);
        // No direct getter – we verify indirectly by opening a file and checking that no exception is thrown.
        appender.setFile(testDir.getAbsolutePath() + "/bufferSizeTest.log");
        appender.start(); // should succeed with the custom buffer size
        assertTrue(appender.isStarted());
        appender.stop();
    }

    /** ------------------- 5. start() – normal operation ------------------- */

    @Test
    public void testStartOpensFileWhenFileIsSet() throws IOException {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        File logFile = new File(testDir, "normalStart.log");
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("Log file must exist after start()", logFile.exists());

        // write a single event and verify that the file contains the expected bytes
        appender.doAppend("hello");
        appender.stop();

        String content = new String(java.nio.file.Files.readAllBytes(logFile.toPath()),
                java.nio.charset.StandardCharsets.UTF_8);
        assertEquals("hello", content);
    }

    /** ------------------- 6. start() – file property not set ------------------- */

    @Test
    public void testStartWithoutFileLogsErrorAndDoesNotStart() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setEncoder(new StringEncoder());
        appender.start();

        assertFalse("Appender must not start when file property is missing", appender.isStarted());
    }

    /** ------------------- 7. start() – prudent mode forces append=true ------------------- */

    @Test
    public void testStartPrudentModeForcesAppendTrue() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setPrudent(true);
        appender.setAppend(false); // user explicitly turned off append
        File logFile = new File(testDir, "prudent.log");
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());

        appender.start();

        // The start() method must have overridden the append flag
        assertTrue("Append must be true in prudent mode", appender.isAppend());
        assertTrue(appender.isStarted());

        // Append a line, stop, then append another line – the file should contain both lines
        appender.doAppend("first");
        appender.stop();

        appender = new FileAppender<>();
        appender.setContext(context);
        appender.setPrudent(true);
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());
        appender.start();
        appender.doAppend("second");
        appender.stop();

        String content = new String(java.nio.file.Files.readAllBytes(logFile.toPath()),
                java.nio.charset.StandardCharsets.UTF_8);
        assertEquals("firstsecond", content);
    }

    /** ------------------- 8. openFile creates missing parent directories ------------------- */

    @Test
    public void testOpenFileCreatesMissingParents() throws IOException {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setEncoder(new StringEncoder());

        // Define a nested path where intermediate directories do not exist
        File nestedFile = new File(testDir, "a/b/c/d.log");
        assertFalse("Parent directories must not exist before test", nestedFile.getParentFile().exists());

        appender.openFile(nestedFile.getAbsolutePath());

        assertTrue("Parent directories should be created", nestedFile.getParentFile().exists());
        assertTrue("Log file should be created", nestedFile.exists());

        // Clean up
        appender.stop();
    }

    /** ------------------- 9. checkForFileCollisionInPreviousFileAppenders ------------------- */

    @Test
    public void testCollisionDetectionDetectsEarlierAppender() {
        // Prepare a context with a pre‑existing filename map
        Map<String, String> collisionMap = new HashMap<>();
        String existingAppenderName = "earlierAppender";
        String conflictedFile = testDir.getAbsolutePath() + "/collision.log";
        collisionMap.put(existingAppenderName, conflictedFile);
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        // First appender – should register its name without colliding
        FileAppender<String> first = new FileAppender<>();
        first.setContext(context);
        first.setName("first");
        first.setFile(conflictedFile);
        first.setEncoder(new StringEncoder());
        first.start();
        assertTrue(first.isStarted());

        // Second appender with the same file name – collision must be reported and start must fail
        FileAppender<String> second = new FileAppender<>();
        second.setContext(context);
        second.setName("second");
        second.setFile(conflictedFile);
        second.setEncoder(new StringEncoder());
        second.start();

        assertFalse("Second appender must not start because of filename collision", second.isStarted());
    }

    /** ------------------- 10. safeWriteOut in prudent mode ------------------- */

    @Test
    public void testSafeWriteOutWritesWhenPrudentIsTrue() throws IOException {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setPrudent(true);
        appender.setAppend(true);
        File logFile = new File(testDir, "prudentSafeWrite.log");
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());

        appender.start();
        assertTrue(appender.isStarted());

        // Write several events – safeWriteOut should acquire a file lock each time
        appender.doAppend("event1");
        appender.doAppend("event2");
        appender.stop();

        String content = new String(java.nio.file.Files.readAllBytes(logFile.toPath()),
                java.nio.charset.StandardCharsets.UTF_8);
        assertEquals("event1event2", content);
    }

    /** ------------------- 11. releaseFileLock handles null and invalid locks gracefully ------------------- */

    @Test
    public void testReleaseFileLockWithNullAndInvalidLockDoesNotThrow() throws Exception {
        // Directly invoke the private method via reflection to ensure it tolerates null.
        FileAppender<String> appender = new FileAppender<>();
        java.lang.reflect.Method method = FileAppender.class.getDeclaredMethod("releaseFileLock", FileLock.class);
        method.setAccessible(true);
        // null argument – must not throw
        method.invoke(appender, new Object[]{null});

        // Create a dummy FileLock that reports invalid – we cannot instantiate FileLock directly,
        // so we use a subclass of java.nio.channels.FileLock with overridden methods.
        FileChannel dummyChannel = java.nio.channels.FileChannel.open(java.nio.file.Files.createTempFile("dummy", ".tmp"));
        FileLock invalidLock = new FileLock(dummyChannel, 0, 1, false) {
            @Override
            public boolean isValid() {
                return false;
            }

            @Override
            public void release() throws IOException {
                // should not be called because isValid() is false
            }
        };
        // Should not throw any exception
        method.invoke(appender, invalidLock);
        dummyChannel.close();
    }

    /** ------------------- 12. stop() removes entry from collision map ------------------- */

    @Test
    public void testStopRemovesFromCollisionMap() {
        Map<String, String> collisionMap = new HashMap<>();
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("toBeRemoved");
        appender.setFile(testDir.getAbsolutePath() + "/remove.log");
        appender.setEncoder(new StringEncoder());
        appender.start();

        assertTrue(collisionMap.containsKey("toBeRemoved"));
        appender.stop();
        assertFalse("Appender name must be removed from collision map on stop()", collisionMap.containsKey("toBeRemoved"));
    }
}
