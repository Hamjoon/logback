package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.FilterReply;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileAppender}.
 *
 * The tests purposefully avoid using any external mocking framework.
 * A small concrete subclass {@code TestFileAppender} is introduced to
 * expose protected members and to replace the context‑related behaviour
 * (collision detection, status handling) with simple in‑memory
 * structures. This keeps the test focused on the logic inside {@code FileAppender}
 * while respecting the restriction to use only library classes that appear
 * in the supplied source or dependency signatures.
 */
public class FileAppenderTest {

    /** Simple encoder for {@code String} events. */
    private static class StringEncoder extends Encoder<String> {
        private OutputStream os;

        @Override
        public void init(OutputStream os) {
            this.os = os;
        }

        @Override
        public byte[] encode(String event) {
            return event == null ? null : event.getBytes(StandardCharsets.UTF_8);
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
            if (os != null) {
                os.close();
            }
        }
    }

    /**
     * Test‑specific subclass that overrides context‑related methods so that the
     * tests do not depend on the full Logback context implementation.
     */
    private static class TestFileAppender extends FileAppender<String> {
        // capture messages that would normally be sent to the StatusManager
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        // a tiny in‑memory map used for the collision‑detection logic
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override
        public void setContext(Context context) {
            // No‑op – the test does not need a real Context.
        }

        @Override
        public Context getContext() {
            // Return null – the overridden methods never dereference it.
            return null;
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable t) {
            errors.add(msg + " : " + t.getMessage());
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        /** Expose the protected {@code writeOut} for testing. */
        public void invokeWriteOut(String event) throws IOException {
            super.writeOut(event);
        }

        /** Helper to clear captured messages between tests. */
        public void clearCapturedMessages() {
            infos.clear();
            warns.clear();
            errors.clear();
        }
    }

    private TestFileAppender appender;
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        appender = new TestFileAppender();
        // use a unique temporary file for each test
        tempFile = File.createTempFile("fa-test-", ".log");
        // delete the file now – we want the appender to create it
        assertTrue(tempFile.delete());
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    @Test
    public void testSetAndGetFileTrimsSpaces() {
        String pathWithSpaces = "   " + tempFile.getAbsolutePath() + "   ";
        appender.setFile(pathWithSpaces);
        assertEquals(tempFile.getAbsolutePath(), appender.getFile());
        assertEquals(tempFile.getAbsolutePath(), appender.rawFileProperty());
    }

    @Test
    public void testAppendFlagDefaultAndSetter() {
        // default must be true
        assertTrue(appender.isAppend());

        appender.setAppend(false);
        assertFalse(appender.isAppend());

        appender.setAppend(true);
        assertTrue(appender.isAppend());
    }

    @Test
    public void testPrudentFlagDefaultAndSetter() {
        assertFalse(appender.isPrudent());

        appender.setPrudent(true);
        assertTrue(appender.isPrudent());

        // when prudent is true, start() must force append = true
        appender.setAppend(false);
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();

        assertTrue(appender.isAppend()); // forced by start()
        appender.stop();
    }

    @Test
    public void testStartAndStopLifecycle() {
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        assertTrue(appender.isStarted());

        // after stop the appender must be marked as not started
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testOpenFileCreatesParentDirectories() throws IOException {
        // create a nested directory structure that does not exist yet
        File nestedDir = new File(tempFile.getParentFile(), "nested/dir");
        File nestedFile = new File(nestedDir, "inner.log");
        assertFalse(nestedDir.exists());

        appender.openFile(nestedFile.getAbsolutePath());

        // the parent directories must have been created
        assertTrue(nestedDir.isDirectory());

        // the output stream must be a ResilientFileOutputStream pointing to the file
        OutputStream os = appender.getOutputStream();
        assertTrue(os instanceof ResilientFileOutputStream);
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) os;
        assertEquals(nestedFile.getAbsolutePath(), rfos.getFile().getAbsolutePath());

        // clean up
        rfos.close();
        nestedFile.delete();
        nestedDir.delete();
        nestedDir.getParentFile().delete(); // delete "nested"
    }

    @Test
    public void testSetBufferSizeIsAccepted() {
        FileSize newSize = new FileSize(1024L);
        appender.setBufferSize(newSize);
        // there is no public getter, we just verify that no exception is thrown
        // and that the info message has been recorded.
        assertTrue(appender.infos.stream().anyMatch(m -> m.contains("Setting bufferSize")));
    }

    @Test
    public void testSafeWriteOutWritesContentWhenPrudent() throws Exception {
        // configure the appender for prudent mode and a simple encoder
        appender.setPrudent(true);
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());

        // start will open the file (collision detection is overridden to be safe)
        appender.start();
        assertTrue(appender.isStarted());

        // invoke the protected writeOut via the public helper
        String testMessage = "Prudent write test";
        appender.invokeWriteOut(testMessage);

        // stop to flush/close the stream
        appender.stop();

        // verify that the file now contains the written message
        byte[] content = java.nio.file.Files.readAllBytes(tempFile.toPath());
        assertEquals(testMessage, new String(content, StandardCharsets.UTF_8));
    }

    @Test
    public void testSafeWriteOutIgnoresNullOrEmptyEncoding() throws Exception {
        appender.setPrudent(true);
        appender.setFile(tempFile.getAbsolutePath());

        // Encoder that returns null for encode()
        Encoder<String> nullEncoder = new Encoder<String>() {
            @Override public void init(OutputStream os) {}
            @Override public byte[] encode(String event) { return null; }
            @Override public byte[] headerBytes() { return null; }
            @Override public byte[] footerBytes() { return null; }
            @Override public void close() {}
        };
        appender.setEncoder(nullEncoder);
        appender.start();

        // should not throw and should not write anything
        appender.invokeWriteOut("anything");

        appender.stop();

        assertEquals(0, tempFile.length());
    }

    @Test
    public void testReleaseFileLockHandlesNullGracefully() throws Exception {
        // The private method releaseFileLock is exercised indirectly via safeWriteOut.
        // Here we simply ensure that no exception is thrown when the lock is null.
        appender.setPrudent(true);
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(new StringEncoder());
        appender.start();

        // Force a situation where the channel is null – we achieve this by replacing
        // the output stream with a stub that returns null for getChannel().
        ResilientFileOutputStream stub = new ResilientFileOutputStream(
                new File(tempFile.getAbsolutePath()), true, FileAppender.DEFAULT_BUFFER_SIZE) {
            @Override public java.nio.channels.FileChannel getChannel() { return null; }
        };
        appender.setOutputStream(stub);

        // This will call safeWriteOut which will encounter a null channel and simply return.
        appender.invokeWriteOut("no‑channel");
        appender.stop();

        // No exception means the test passes.
        assertTrue(true);
    }

    @Test
    public void testAddErrorForCollisionProducesMessage() {
        // Directly call the protected helper via a subclass accessor.
        TestFileAppender subclass = new TestFileAppender() {
            void callAddErrorForCollision() {
                super.addErrorForCollision("File", "/tmp/log.txt", "APPENDER-1");
            }
        };
        subclass.callAddErrorForCollision();
        assertEquals(1, subclass.errors.size());
        assertTrue(subclass.errors.get(0).contains("File"));
        assertTrue(subclass.errors.get(0).contains("APPENDER-1"));
    }
}
