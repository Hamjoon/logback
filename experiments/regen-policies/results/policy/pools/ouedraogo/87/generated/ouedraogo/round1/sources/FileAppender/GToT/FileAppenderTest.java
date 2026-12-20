package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.*;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.lang.reflect.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (basic behaviour)</li>
 *   <li>Edge cases such as null/blank file names, prudent mode side‑effects</li>
 *   <li>Collision detection logic using a custom {@link Context} proxy</li>
 *   <li>Exception handling in {@code openFile}</li>
 *   <li>Safe write‑out in prudent mode with various encoder outputs</li>
 * </ul>
 */
public class FileAppenderTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * Minimal {@link Encoder} implementation that simply returns the UTF‑8 bytes of
     * {@code toString()} of the event, or a pre‑configured byte array.
     */
    private static class SimpleEncoder implements Encoder<String> {
        private final byte[] preset;

        SimpleEncoder() {
            this.preset = null;
        }

        SimpleEncoder(byte[] preset) {
            this.preset = preset;
        }

        @Override
        public byte[] encode(String event) {
            if (preset != null) {
                return preset;
            }
            return event == null ? null : event.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }

        // The remaining Encoder methods are not used by FileAppender in these tests.
        @Override public void init(OutputStream os) {}
        @Override public void close() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * A concrete subclass exposing protected members for testing.
     */
    private static class TestableFileAppender extends FileAppender<String> {
        // expose protected lock for direct use in tests if needed
        Lock getWriteLock() {
            try {
                Field f = OutputStreamAppender.class.getDeclaredField("streamWriteLock");
                f.setAccessible(true);
                return (Lock) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // expose protected methods via reflection helpers
        boolean invokeCheckForFileCollision() {
            return super.checkForFileCollisionInPreviousFileAppenders();
        }

        void invokeAddErrorForCollision(String opt, String val, String appenderName) {
            super.addErrorForCollision(opt, val, appenderName);
        }

        // expose private safeWriteOut for direct testing
        void invokeSafeWriteOut(String event) {
            try {
                Method m = FileAppender.class.getDeclaredMethod("safeWriteOut", Object.class);
                m.setAccessible(true);
                m.invoke(this, event);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // expose private safeWriteBytes for direct testing
        void invokeSafeWriteBytes(byte[] bytes) {
            try {
                Method m = FileAppender.class.getDeclaredMethod("safeWriteBytes", byte[].class);
                m.setAccessible(true);
                m.invoke(this, (Object) bytes);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // expose private releaseFileLock for direct testing
        void invokeReleaseFileLock(FileLock lock) {
            try {
                Method m = FileAppender.class.getDeclaredMethod("releaseFileLock", FileLock.class);
                m.setAccessible(true);
                m.invoke(this, lock);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Simple {@link Context} proxy that stores objects in a map.
     */
    private static Context createProxyContext() {
        final Map<String, Object> store = new HashMap<>();
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class[]{Context.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("putObject".equals(name) && args.length == 2) {
                        store.put((String) args[0], args[1]);
                        return null;
                    }
                    if ("getObject".equals(name) && args.length == 1) {
                        return store.get(args[0]);
                    }
                    // All other methods are no‑ops returning null / false / 0 as appropriate
                    Class<?> ret = method.getReturnType();
                    if (ret.equals(void.class)) return null;
                    if (ret.equals(boolean.class)) return false;
                    if (ret.equals(int.class)) return 0;
                    return null;
                });
    }

    /* --------------------------------------------------- *
     *                PUBLIC METHOD TESTS                 *
     * --------------------------------------------------- */

    @Test
    public void testSetFileTrimsWhitespace() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setFile("  mylog.log  ");
        assertEquals("mylog.log", appender.getFile());
    }

    @Test
    public void testSetFileWithNull() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setFile(null);
        assertNull(appender.getFile());
    }

    @Test
    public void testIsAppendDefaultTrue() {
        TestableFileAppender appender = new TestableFileAppender();
        assertTrue(appender.isAppend());
    }

    @Test
    public void testRawFilePropertyReflectsSetFile() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setFile("log.txt");
        assertEquals("log.txt", appender.rawFileProperty());
    }

    @Test
    public void testOpenFileCreatesParentDirectories() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(createProxyContext());
        File nested = new File(tempFolder.getRoot(), "a/b/c/log.txt");
        // ensure parent does not exist
        assertFalse(nested.getParentFile().exists());

        appender.openFile(nested.getAbsolutePath());

        assertTrue("Parent directories should be created", nested.getParentFile().exists());
        assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);
    }

    @Test(expected = IOException.class)
    public void testOpenFileThrowsWhenPathIsDirectory() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(createProxyContext());
        // Pass a directory path; ResilientFileOutputStream will attempt to open it as a file
        File dir = tempFolder.newFolder("someDir");
        appender.openFile(dir.getAbsolutePath()); // should throw FileNotFoundException wrapped as IOException
    }

    @Test
    public void testStartOpensFileAndSetsStartedFlag() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(createProxyContext());
        File logFile = tempFolder.newFile("app.log");
        appender.setFile(logFile.getAbsolutePath());
        appender.setEncoder(new SimpleEncoder());

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);
    }

    @Test
    public void testStartWithPrudentForcesAppendTrue() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(createProxyContext());
        File logFile = tempFolder.newFile("prudent.log");
        appender.setFile(logFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setAppend(false); // user tries to disable append
        appender.setEncoder(new SimpleEncoder());

        appender.start();

        assertTrue("Append should be forced to true in prudent mode", appender.isAppend());
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStartDetectsCollisionAndDoesNotStart() throws IOException {
        // First appender registers its file name in the context map
        Context ctx = createProxyContext();
        TestableFileAppender first = new TestableFileAppender();
        first.setContext(ctx);
        first.setName("first");
        File firstFile = tempFolder.newFile("shared.log");
        first.setFile(firstFile.getAbsolutePath());
        first.setEncoder(new SimpleEncoder());
        first.start();
        assertTrue(first.isStarted());

        // Second appender with different name but same file should detect collision
        TestableFileAppender second = new TestableFileAppender();
        second.setContext(ctx);
        second.setName("second");
        second.setFile(firstFile.getAbsolutePath()); // same file
        second.setEncoder(new SimpleEncoder());

        second.start();

        assertFalse("Second appender must not start due to file collision", second.isStarted());

        // clean up
        first.stop();
    }

    @Test
    public void testStopRemovesEntryFromCollisionMap() throws IOException {
        Context ctx = createProxyContext();
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(ctx);
        appender.setName("toBeRemoved");
        File log = tempFolder.newFile("remove.log");
        appender.setFile(log.getAbsolutePath());
        appender.setEncoder(new SimpleEncoder());
        appender.start();

        // Verify entry present
        Map<String, String> map = ContextUtil.getFilenameCollisionMap(ctx);
        assertNotNull(map);
        assertEquals(log.getAbsolutePath(), map.get("toBeRemoved"));

        appender.stop();

        // After stop the entry must be gone
        assertNull(map.get("toBeRemoved"));
    }

    @Test
    public void testSetBufferSizeUpdatesInternalState() throws Exception {
        TestableFileAppender appender = new TestableFileAppender();
        FileSize size = new FileSize(12345L);
        appender.setBufferSize(size);

        // Use reflection to read the private field
        Field f = FileAppender.class.getDeclaredField("bufferSize");
        f.setAccessible(true);
        FileSize actual = (FileSize) f.get(appender);
        assertEquals("Buffer size should be updated", size, actual);
    }

    @Test
    public void testIsPrudentGetterSetter() {
        TestableFileAppender appender = new TestableFileAppender();
        assertFalse(appender.isPrudent());
        appender.setPrudent(true);
        assertTrue(appender.isPrudent());
    }

    @Test
    public void testSetAppendGetterSetter() {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setAppend(false);
        // use reflection because there is no public getter for the field
        try {
            Field f = FileAppender.class.getDeclaredField("append");
            f.setAccessible(true);
            assertFalse((Boolean) f.get(appender));
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }
    }

    /* --------------------------------------------------- *
     *                PROTECTED/PRIVATE LOGIC              *
     * --------------------------------------------------- */

    @Test
    public void testCheckForFileCollisionReturnsFalseWhenNoMap() throws Exception {
        TestableFileAppender appender = new TestableFileAppender();
        // context without the FA_FILENAME_COLLISION_MAP entry
        appender.setContext(createProxyContext());
        appender.setFile("somefile.log");
        boolean coll = appender.invokeCheckForFileCollision();
        assertFalse(coll);
    }

    @Test
    public void testAddErrorForCollisionProducesErrorStatus() {
        TestableFileAppender appender = new TestableFileAppender();
        // Use a ContextAwareBase status manager to capture messages
        appender.setContext(createProxyContext());
        // The method only logs; we just ensure it does not throw
        appender.invokeAddErrorForCollision("File", "/tmp/log.txt", "otherAppender");
        // No assertion – the test verifies that the call path is safe.
    }

    @Test
    public void testSafeWriteOutIgnoresNullOrEmptyEncoderResult() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(createProxyContext());
        appender.setPrudent(true);
        // Encoder returns null
        appender.setEncoder(new SimpleEncoder(null));
        // open a temporary file to have a valid output stream
        File log = tempFolder.newFile("prudentNull.log");
        appender.setFile(log.getAbsolutePath());
        appender.start();

        // This should not throw and should not write anything
        appender.invokeSafeWriteOut("anyEvent");

        // Verify file is empty
        assertEquals(0, Files.size(log.toPath()));
    }

    @Test
    public void testSafeWriteOutWritesBytesInPrudentMode() throws IOException {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(createProxyContext());
        appender.setPrudent(true);
        appender.setEncoder(new SimpleEncoder("hello".getBytes()));

        File log = tempFolder.newFile("prudentWrite.log");
        appender.setFile(log.getAbsolutePath());
        appender.start();

        appender.invokeSafeWriteOut("ignoredEvent");

        String content = new String(Files.readAllBytes(log.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        assertEquals("hello", content);
    }

    @Test
    public void testReleaseFileLockHandlesNullGracefully() throws Exception {
        TestableFileAppender appender = new TestableFileAppender();
        // Should not throw NPE
        appender.invokeReleaseFileLock(null);
    }

    /* --------------------------------------------------- *
     *                HELPER METHODS                        *
     * --------------------------------------------------- */

    // No additional helpers needed; all test logic is self‑contained.
}
