package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/**
 * Tests for {@link FileUtil#resourceAsString(ClassLoader, String)}.
 */
public class FileUtil_resourceAsString_3_SBTest {

    /**
     * Minimal {@link Context} implementation required by {@link FileUtil}.
     */
    private static class DummyContext implements Context {

        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) { /* no‑op */ }
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) { /* no‑op */ }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) { /* no‑op */ }
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) { /* no‑op */ }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
        @Override public void reset() { /* no‑op */ }
    }

    /**
     * Subclass of {@link FileUtil} that captures error messages for verification.
     */
    private static class TestFileUtil extends FileUtil {
        private String capturedError;

        TestFileUtil(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            capturedError = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            capturedError = msg;
        }

        String getCapturedError() {
            return capturedError;
        }

        void clearError() {
            capturedError = null;
        }
    }

    @Test
    public void testResourceAsString() throws Exception {
        // ----- 1. Successful read of an existing resource -----------------
        // Create a temporary file that will act as a class‑path resource
        Path tempDir = Files.createTempDirectory("fileutil-test");
        Path tempFile = Files.createFile(tempDir.resolve("testResource.txt"));
        String expectedContent = "Hello Logback!";
        Files.writeString(tempFile, expectedContent);

        // Build a ClassLoader that points to the temporary directory
        URLClassLoader loader = new URLClassLoader(new URL[]{tempDir.toUri().toURL()}, null);

        // Use a FileUtil instance that captures error messages
        TestFileUtil fileUtil = new TestFileUtil(new DummyContext());

        // No error should be recorded for a successful read
        String actual = fileUtil.resourceAsString(loader, "testResource.txt");
        assertEquals("Content read from resource must match", expectedContent, actual);
        assertNull("No error should have been recorded for a successful read",
                fileUtil.getCapturedError());

        // ----- 2. Missing resource handling ---------------------------------
        // Reset the captured error
        fileUtil.clearError();

        String missing = fileUtil.resourceAsString(loader, "nonexistent.txt");
        assertNull("Method should return null when resource is missing", missing);

        // Verify that an appropriate error message was recorded
        String errorMsg = fileUtil.getCapturedError();
        assertNotNull("An error message must be recorded for missing resource", errorMsg);
        assertTrue("Error message should mention the missing resource name",
                errorMsg.contains("Failed to find resource [nonexistent.txt]"));
    }
}
