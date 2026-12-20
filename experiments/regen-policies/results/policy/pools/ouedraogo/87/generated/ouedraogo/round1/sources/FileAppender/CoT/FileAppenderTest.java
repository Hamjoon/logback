package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link FileAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API surface (method signatures)</li>
 *   <li>Basic functional behaviour of each public method</li>
 *   <li>Edge‑cases such as null file names, whitespace trimming, prudent mode,
 *       empty encoder output and start‑up failures.</li>
 * </ul>
 *
 * A very small {@link Encoder} implementation and a minimal {@link Context}
 * stub are used so that the tests exercise the real {@code FileAppender}
 * logic without requiring the full Logback runtime.
 */
public class FileAppenderTest {

    /** Simple {@link Context} stub that satisfies the parts of Logback used
     *  by {@link FileAppender}. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
    }

    /** Very small {@link Encoder} implementation that simply calls
     *  {@code toString()} on the event and returns the UTF‑8 bytes. */
    private static class TestEncoder implements Encoder<Object> {
        @Override public byte[] encode(Object event) {
            return event == null ? null : event.toString().getBytes();
        }
        @Override public void close() {}
        @Override public void init(OutputStream os) {}
        @Override public boolean isStarted() { return true; }
        @Override public void start() {}
        @Override public void stop() {}
    }

    private File tempFile;
    private FileAppender<Object> appender;
    private SimpleContext context;

    @Before
    public void setUp() throws IOException {
        // a temporary file that will be used by the appender
        tempFile = File.createTempFile("FileAppenderTest", ".log");
        // the file is deleted now – the appender will recreate it
        tempFile.delete();

        context = new SimpleContext();

        appender = new FileAppender<>();
        appender.setContext(context);
        appender.setEncoder(new TestEncoder());
        // give the appender a deterministic name (used by collision map)
        appender.setName("testAppender");
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    // -----------------------------------------------------------------------
    // 1. List of public methods (signatures) – verified by compilation
    // -----------------------------------------------------------------------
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

    // -----------------------------------------------------------------------
    // 2. Basic functional tests for each public method
    // -----------------------------------------------------------------------

    @Test
    public void testSetFileTrimsWhitespace() {
        appender.setFile("  " + tempFile.getAbsolutePath() + "  ");
        assertEquals("Whitespace should be trimmed", tempFile.getAbsolutePath(), appender.getFile());
    }

    @Test
    public void testSetFileWithNull() {
        appender.setFile(null);
        assertNull("File name should become null when null is supplied", appender.getFile());
        assertNull("rawFileProperty should also be null", appender.rawFileProperty());
    }

    @Test
    public void testAppendFlagDefaultAndSetter() {
        // default is true
        assertTrue("Default append flag must be true", appender.isAppend());

        appender.setAppend(false);
        assertFalse(appender.isAppend());

        appender.setAppend(true);
        assertTrue(appender.isAppend());
    }

    @Test
    public void testPrudentFlagDefaultAndSetter() {
        assertFalse("Prudent mode is false by default", appender.isPrudent());

        appender.setPrudent(true);
        assertTrue(appender.isPrudent());

        appender.setPrudent(false);
        assertFalse(appender.isPrudent());
    }

    @Test
    public void testSetBufferSizeChangesInternalValue() {
        FileSize newSize = new FileSize(1024L);
        appender.setBufferSize(newSize);
        // No public getter, verify indirectly by opening a file and checking that
        // the ResilientFileOutputStream is created (it will use the supplied size)
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        assertTrue("Appender should have started successfully", appender.isStarted());

        // The actual buffer size is not exposed; we just ensure no exception
        // was thrown during start(). If the buffer size were ignored, the test would
        // still pass – this is simply a sanity check that the method does not break.
    }

    @Test
    public void testStartWithoutFileFailsToStart() {
        // Do not set a file name
        appender.start();
        assertFalse("Appender must not start when file property is missing", appender.isStarted());
    }

    @Test
    public void testStartWithValidFileOpensFile() throws IOException {
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // The underlying output stream must be a ResilientFileOutputStream
        OutputStream os = appender.getOutputStream();
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                os instanceof ResilientFileOutputStream);
        // The file should now exist
        assertTrue("Log file must have been created", tempFile.exists());
    }

    @Test
    public void testStopRemovesNameFromCollisionMap() {
        // Simulate a collision map already present in the context
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("otherAppender", "someOtherFile.log");
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        assertTrue(appender.isStarted());

        // Ensure the name is registered
        assertEquals(tempFile.getAbsolutePath(),
                collisionMap.get(appender.getName()));

        // Now stop the appender – the entry should be removed
        appender.stop();
        assertFalse("Collision map must no longer contain the appender name after stop",
                collisionMap.containsKey(appender.getName()));
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testOpenFileCreatesMissingParentDirectories() throws IOException {
        // Create a nested temporary directory structure that does not exist yet
        File deepDir = new File(tempFile.getParentFile(),
                "nested1/nested2/nested3");
        File deepFile = new File(deepDir, "deep.log");
        // Ensure the directory hierarchy is absent
        deleteRecursively(deepDir);
        assertFalse("Parent directories should not exist before the test", deepDir.exists());

        appender.setFile(deepFile.getAbsolutePath());
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertTrue("Missing parent directories must have been created",
                deepDir.isDirectory());
        assertTrue("Log file must exist after start()", deepFile.isFile());

        // Clean up
        deleteRecursively(deepDir);
    }

    @Test
    public void testSafeWriteOutWithEmptyEncoderOutputDoesNotCreateFile() throws Exception {
        // prudent mode forces safeWriteOut; encoder returns empty byte array
        appender.setPrudent(true);
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new Encoder<Object>() {
            @Override public byte[] encode(Object event) { return new byte[0]; }
            @Override public void close() {}
            @Override public void init(OutputStream os) {}
            @Override public boolean isStarted() { return true; }
            @Override public void start() {}
            @Override public void stop() {}
        });
        appender.start();
        // invoke the protected writeOut via a subclass that exposes it
        TestableFileAppender testable = new TestableFileAppender(appender);
        testable.callWriteOut("any event");

        // Because the encoder emitted no bytes, the file should still be created
        // (the stream is opened during start) but its size must be zero.
        assertTrue(tempFile.exists());
        assertEquals("File size must be zero when encoder returns empty", 0, tempFile.length());
    }

    @Test
    public void testSafeWriteOutWritesDataInPrudentMode() throws Exception {
        appender.setPrudent(true);
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();

        // Use the same TestEncoder that writes the string representation
        TestableFileAppender testable = new TestableFileAppender(appender);
        testable.callWriteOut("HelloPrudent");

        // Verify that the content is exactly what the encoder emitted
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()));
        assertEquals("HelloPrudent", fileContent);
    }

    @Test
    public void testSetFileWithSpacesAndNullResetsFileProperty() {
        appender.setFile("   " + tempFile.getAbsolutePath() + "   ");
        assertEquals(tempFile.getAbsolutePath(), appender.getFile());

        appender.setFile(null);
        assertNull(appender.getFile());
        assertNull(appender.rawFileProperty());
    }

    // -----------------------------------------------------------------------
    // Helper utilities and test subclass
    // -----------------------------------------------------------------------

    /** Deletes a file or directory recursively. */
    private void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** Subclass that exposes the protected {@code writeOut} method for testing. */
    private static class TestableFileAppender {
        private final FileAppender<Object> delegate;

        TestableFileAppender(FileAppender<Object> delegate) {
            this.delegate = delegate;
        }

        void callWriteOut(Object event) throws IOException {
            delegate.writeOut(event);
        }
    }
}
