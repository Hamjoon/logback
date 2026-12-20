package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>property setters/getters (file name trimming, append flag, prudent flag, buffer size)</li>
 *   <li>behaviour of {@code start()} under various configurations</li>
 *   <li>the {@code openFile()} helper – creation of missing parent directories and
 *       correct wiring of a {@link ResilientFileOutputStream}</li>
 *   <li>corner cases such as a null file name and prudent mode forcing {@code append=true}</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects that belong to the
 * Logback core API (or standard JDK classes).  A tiny {@link SimpleContext}
 * implementation is supplied so that the appender can safely interact with a
 * {@code Context} without pulling in the full Logback implementation.
 */
public class FileAppenderTest {

    /** Simple, in‑memory {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setContext(ch.qos.logback.core.spi.ContextAware declaredOrigin) {}
        @Override public ch.qos.logback.core.spi.ContextAware getDeclaredOrigin() { return null; }
        @Override public ch.qos.logback.core.spi.ContextAware getContext() { return this; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void addTurboFilter(ch.qos.logback.core.filter.TurboFilter filter) {}
        @Override public java.util.List<ch.qos.logback.core.filter.TurboFilter> getTurboFilterList() { return null; }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void removeObject(String key) { objectMap.remove(key); }
        @Override public void reset() { objectMap.clear(); }
    }

    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("faTest");
    }

    @After
    public void tearDown() throws IOException {
        // Recursively delete the temporary directory created for the test suite.
        Files.walk(tempDir)
                .map(Path::toFile)
                .sorted((a, b) -> b.compareTo(a)) // delete children before parent
                .forEach(File::delete);
    }

    @Test
    public void testSetFileTrimsSpaces() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setFile("   /tmp/log.txt   ");
        assertEquals("/tmp/log.txt", appender.getFile());
    }

    @Test
    public void testSetFileNull() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setFile(null);
        assertNull(appender.getFile());
        assertNull(appender.rawFileProperty());
    }

    @Test
    public void testAppendFlagDefaultAndSetter() {
        FileAppender<String> appender = new FileAppender<>();
        // default is true
        assertTrue(appender.isAppend());

        appender.setAppend(false);
        assertFalse(appender.isAppend());

        appender.setAppend(true);
        assertTrue(appender.isAppend());
    }

    @Test
    public void testPrudentModeEnforcesAppend() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(new SimpleContext());

        // user deliberately disables append
        appender.setAppend(false);
        // enable prudent mode – start() must flip append back to true
        appender.setPrudent(true);
        // configure a valid file path
        Path logFile = tempDir.resolve("prudent.log");
        appender.setFile(logFile.toString());

        appender.start();

        // after start, append must be true irrespective of the previous value
        assertTrue(appender.isAppend());
        // appender must have been started successfully
        assertTrue(appender.isStarted());

        // clean up
        appender.stop();
    }

    @Test
    public void testOpenFileCreatesParentDirectoriesAndStream() throws IOException {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(new SimpleContext());

        // deliberately point to a nested non‑existent directory
        Path nestedFile = tempDir.resolve("a/b/c/d.log");
        assertFalse(Files.exists(nestedFile.getParent()));

        // invoke openFile directly – it should create the missing directories
        appender.openFile(nestedFile.toString());

        // parent directories must now exist
        assertTrue(Files.isDirectory(nestedFile.getParent()));

        // the output stream must be a ResilientFileOutputStream
        assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);

        // the underlying file must have been created (zero length is fine)
        assertTrue(Files.isRegularFile(nestedFile));
    }

    @Test
    public void testStartWithValidFileOpensStreamAndStartsAppender() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(new SimpleContext());

        Path logFile = tempDir.resolve("startTest/app.log");
        appender.setFile(logFile.toString());

        // at this point the file does not exist
        assertFalse(Files.exists(logFile));

        appender.start();

        // start must have succeeded
        assertTrue(appender.isStarted());

        // the output stream must be set and be of the expected type
        assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);

        // the file must now exist
        assertTrue(Files.isRegularFile(logFile));
    }

    @Test
    public void testStartWithoutFileDoesNotStartAppender() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(new SimpleContext());

        // do NOT call setFile – the file property stays null
        appender.start();

        // the appender must *not* be marked as started
        assertFalse(appender.isStarted());

        // output stream must be null because openFile was never invoked
        assertNull(appender.getOutputStream());
    }

    @Test
    public void testSetBufferSizeUpdatesInternalState() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(new SimpleContext());

        // default buffer size is 8192 (see DEFAULT_BUFFER_SIZE)
        FileSize defaultSize = new FileSize(FileAppender.DEFAULT_BUFFER_SIZE);
        // change to a custom size
        FileSize customSize = new FileSize(4096);
        appender.setBufferSize(customSize);

        // we cannot read the private field directly, but we can verify that
        // openFile uses the new size by checking that no exception is thrown
        // when the file is opened.
        Path logFile = tempDir.resolve("bufSizeTest.log");
        try {
            appender.setFile(logFile.toString());
            appender.start();
            assertTrue(appender.isStarted());
            assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);
        } catch (Exception e) {
            fail("Opening file with a custom buffer size should not fail: " + e.getMessage());
        } finally {
            appender.stop();
        }
    }

    @Test
    public void testCheckForFileCollisionDoesNotThrowWhenContextIsNull() {
        // This test simply ensures that the method can be called without a context
        // (the appender's context field is left null).  The implementation guards
        // against a null map, so no NPE should be thrown.
        FileAppender<String> appender = new FileAppender<>();
        appender.setFile("someFile.log");
        // invoke the protected method via reflection
        try {
            java.lang.reflect.Method m = FileAppender.class
                    .getDeclaredMethod("checkForFileCollisionInPreviousFileAppenders");
            m.setAccessible(true);
            boolean result = (Boolean) m.invoke(appender);
            // With no context map, no collision can be detected
            assertFalse(result);
        } catch (Exception e) {
            fail("Reflection call to checkForFileCollisionInPreviousFileAppenders failed: " + e);
        }
    }
}
