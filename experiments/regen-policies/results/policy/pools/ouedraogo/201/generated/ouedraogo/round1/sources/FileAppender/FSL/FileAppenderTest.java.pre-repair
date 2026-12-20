package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class FileAppenderTest {

    private Context context;
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        context = new ContextBase();
        tempFile = File.createTempFile("FileAppenderTest", ".log");
        tempFile.deleteOnExit();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /** Simple encoder that turns a String into UTF‑8 bytes. */
    private static class SimpleStringEncoder implements Encoder<String> {
        private Context context;

        @Override
        public byte[] encode(String event) {
            return event == null ? null : event.getBytes(StandardCharsets.UTF_8);
        }

        @Override public byte[] headerBytes() { return null; }
        @Override public byte[] footerBytes() { return null; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setCharset(java.nio.charset.Charset charset) {}
        @Override public java.nio.charset.Charset getCharset() { return StandardCharsets.UTF_8; }
    }

    /** Subclass exposing the protected writeOut method for testing. */
    private static class TestableFileAppender extends FileAppender<String> {
        public void invokeWriteOut(String event) throws IOException {
            super.writeOut(event);
        }
    }

    @Test
    public void testSetFileTrimsSpaces() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile("  mylog.txt  ");
        assertEquals("mylog.txt", appender.getFile());
        assertEquals("mylog.txt", appender.rawFileProperty());
    }

    @Test
    public void testAppendFlagDefaultAndSetter() {
        FileAppender<String> appender = new FileAppender<>();
        assertTrue(appender.isAppend()); // default true
        appender.setAppend(false);
        assertFalse(appender.isAppend());
    }

    @Test
    public void testPrudentFlagDefaultAndSetter() {
        FileAppender<String> appender = new FileAppender<>();
        assertFalse(appender.isPrudent()); // default false
        appender.setPrudent(true);
        assertTrue(appender.isPrudent());
    }

    @Test
    public void testSetBufferSizeChangesInternalValue() throws Exception {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        FileSize newSize = new FileSize(12345L);
        appender.setBufferSize(newSize);

        // Use reflection to read the private field
        java.lang.reflect.Field f = FileAppender.class.getDeclaredField("bufferSize");
        f.setAccessible(true);
        FileSize actual = (FileSize) f.get(appender);
        assertEquals(newSize, actual);
    }

    @Test
    public void testStartFailsWhenFileIsNull() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("nullFileAppender");
        appender.start();

        assertFalse(appender.isStarted());

        StatusManager sm = appender.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        boolean found = errors.stream()
                .anyMatch(s -> s.getMessage().contains("\"File\" property not set"));
        assertTrue("Expected error about missing file property", found);
    }

    @Test
    public void testPrudentModeForcesAppendTrue() {
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("prudentAppender");
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setAppend(false); // user tries to disable append

        appender.start();

        // Append must have been forced to true
        assertTrue(appender.isAppend());
        assertTrue(appender.isStarted());
    }

    @Test
    public void testCollisionDetectionPreventsStart() {
        // Simulate a previous appender that used the same file name
        Map<String, String> map = ContextUtil.getFilenameCollisionMap(context);
        map.put("previous", tempFile.getAbsolutePath());

        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("collidingAppender");
        appender.setFile(tempFile.getAbsolutePath());

        appender.start();

        assertFalse(appender.isStarted());

        // Verify that an error about collisions was added
        List<Status> errors = appender.getStatusManager().getCopyOfStatusList();
        boolean found = errors.stream()
                .anyMatch(s -> s.getMessage().contains("Collisions detected with FileAppender"));
        assertTrue("Expected collision error", found);
    }

    @Test
    public void testOpenFileHandlesIOExceptionGracefully() throws Exception {
        // Use a directory path (cannot be opened as a file) to trigger FileNotFoundException
        File dir = Files.createTempDirectory("dirForFileAppenderTest").toFile();
        dir.deleteOnExit();

        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("ioExceptionAppender");
        appender.setFile(dir.getAbsolutePath()); // directory, not a file

        appender.start();

        assertFalse(appender.isStarted());

        List<Status> errors = appender.getStatusManager().getCopyOfStatusList();
        boolean found = errors.stream()
                .anyMatch(s -> s.getMessage().contains("openFile"));
        assertTrue("Expected error about openFile failure", found);

        dir.delete();
    }

    @Test
    public void testWriteOutInPrudentModeWritesToFile() throws Exception {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(context);
        appender.setName("prudentWriteAppender");
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        appender.setEncoder(new SimpleStringEncoder());
        appender.start();
        assertTrue(appender.isStarted());

        // Write a test string
        appender.invokeWriteOut("hello-prudent");

        // Verify content on disk
        String content = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertEquals("hello-prudent", content);
    }

    @Test
    public void testWriteOutSkipsEmptyEncodedMessage() throws Exception {
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(context);
        appender.setName("skipEmptyAppender");
        appender.setFile(tempFile.getAbsolutePath());
        appender.setPrudent(true);
        // Encoder that returns empty array
        appender.setEncoder(new Encoder<String>() {
            @Override public byte[] encode(String event) { return new byte[0]; }
            @Override public byte[] headerBytes() { return null; }
            @Override public byte[] footerBytes() { return null; }
            @Override public void setContext(Context ctx) {}
            @Override public Context getContext() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setCharset(java.nio.charset.Charset charset) {}
            @Override public java.nio.charset.Charset getCharset() { return StandardCharsets.UTF_8; }
        });
        appender.start();

        appender.invokeWriteOut("anything");

        // File should stay empty
        assertEquals(0L, tempFile.length());
    }

    @Test
    public void testStopRemovesNameFromCollisionMap() {
        Map<String, String> map = ContextUtil.getFilenameCollisionMap(context);
        map.put("toBeRemoved", tempFile.getAbsolutePath());

        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setName("toBeRemoved");
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();

        // After stop the entry must be gone
        assertFalse(map.containsKey("toBeRemoved"));
    }
}
