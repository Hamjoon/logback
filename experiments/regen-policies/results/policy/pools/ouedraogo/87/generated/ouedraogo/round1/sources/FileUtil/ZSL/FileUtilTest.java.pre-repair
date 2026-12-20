package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class FileUtilTest {

    /**
     * Minimal {@link Context} implementation used only for the purpose of the
     * tests. It provides a {@link StatusManager} that simply records the last
     * error message, allowing us to verify that {@link FileUtil#addError(String)}
     * was invoked when expected.
     */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Very small {@link StatusManager} that captures the last error message.
     */
    private static class SimpleStatusManager implements StatusManager {
        private String lastErrorMessage = null;

        @Override public void add(Status status) {
            // Not needed for this test suite
        }

        @Override public void addInfo(String msg) { /* ignore */ }
        @Override public void addInfo(String msg, Throwable ex) { /* ignore */ }
        @Override public void addWarn(String msg) { /* ignore */ }
        @Override public void addWarn(String msg, Throwable ex) { /* ignore */ }
        @Override public void addError(String msg) { lastErrorMessage = msg; }
        @Override public void addError(String msg, Throwable ex) { lastErrorMessage = msg; }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    private SimpleContext context;
    private FileUtil fileUtil;

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Before
    public void setUp() {
        context = new SimpleContext();
        fileUtil = new FileUtil(context);
    }

    /* --------------------------------------------------------------
     * Tests for static method fileToURL(File)
     * -------------------------------------------------------------- */
    @Test
    public void testFileToURL_ValidFile() throws IOException {
        File tempFile = tempFolder.newFile("sample.txt");
        URL url = FileUtil.fileToURL(tempFile);
        assertNotNull(url);
        assertEquals(tempFile.getAbsoluteFile().toURI().toURL(), url);
    }

    /* --------------------------------------------------------------
     * Tests for static method createMissingParentDirectories(File)
     * -------------------------------------------------------------- */
    @Test
    public void testCreateMissingParentDirectories_NoParent() {
        // A relative file without any directory component
        File file = new File("orphan.txt");
        assertTrue(FileUtil.createMissingParentDirectories(file));
    }

    @Test
    public void testCreateMissingParentDirectories_ParentCreated() throws IOException {
        File parent = new File(tempFolder.getRoot(), "nonexistent/subdir");
        File child = new File(parent, "myfile.txt");
        // Ensure the parent does not exist
        assertFalse(parent.exists());

        boolean result = FileUtil.createMissingParentDirectories(child);
        assertTrue(result);
        assertTrue(parent.exists());
        assertTrue(parent.isDirectory());
    }

    @Test
    public void testCreateMissingParentDirectories_ParentAlreadyExists() throws IOException {
        File existingParent = tempFolder.newFolder("existing");
        File child = new File(existingParent, "file.txt");
        assertTrue(existingParent.exists());

        boolean result = FileUtil.createMissingParentDirectories(child);
        assertTrue(result);
        assertTrue(existingParent.exists());
    }

    @Test
    public void testCreateMissingParentDirectories_FailureWhenParentIsFile() throws IOException {
        // Create a regular file that will be used as the "parent"
        File fileAsParent = tempFolder.newFile("notADir");
        File child = new File(fileAsParent, "child.txt"); // parent is a file, not a directory

        boolean result = FileUtil.createMissingParentDirectories(child);
        // mkdirs() will fail because the path component is an existing file
        assertFalse(result);
    }

    /* --------------------------------------------------------------
     * Tests for instance method resourceAsString(ClassLoader, String)
     * -------------------------------------------------------------- */
    @Test
    public void testResourceAsString_FoundResource() throws Exception {
        // Create a temporary file that will be used as a fake resource
        File resourceFile = tempFolder.newFile("resource.txt");
        String expectedContent = "Hello, Logback!";
        try (Writer w = new FileWriter(resourceFile)) {
            w.write(expectedContent);
        }

        // Build a simple ClassLoader that returns the URL of the temp file
        ClassLoader testClassLoader = new ClassLoader() {
            @Override
            public URL getResource(String name) {
                // ignore the name – always return the URL of our temp file
                try {
                    return resourceFile.toURI().toURL();
                } catch (Exception e) {
                    return null;
                }
            }
        };

        String result = fileUtil.resourceAsString(testClassLoader, "anyNameWillDo");
        assertNotNull(result);
        assertEquals(expectedContent, result);
    }

    @Test
    public void testResourceAsString_ResourceNotFound() {
        ClassLoader emptyClassLoader = new ClassLoader() {
            @Override
            public URL getResource(String name) {
                return null; // simulate missing resource
            }
        };

        String result = fileUtil.resourceAsString(emptyClassLoader, "doesNotExist.txt");
        assertNull(result);
        // Verify that an error was recorded in the context's status manager
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertNotNull(sm.getLastErrorMessage());
        assertTrue(sm.getLastErrorMessage().contains("Failed to find resource"));
    }

    /* --------------------------------------------------------------
     * Tests for instance method copy(String, String)
     * -------------------------------------------------------------- */
    @Test
    public void testCopy_SuccessfulCopy() throws Exception {
        // Prepare source file with known content
        File src = tempFolder.newFile("src.txt");
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(data);
        }

        // Destination file does not exist yet
        File dest = new File(tempFolder.getRoot(), "dest.txt");
        assertFalse(dest.exists());

        // Perform copy
        fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // Verify destination exists and content matches source
        assertTrue(dest.exists());
        byte[] copied = Files.readAllBytes(dest.toPath());
        assertArrayEquals(data, copied);
    }

    @Test(expected = RolloverFailure.class)
    public void testCopy_SourceDoesNotExist_ShouldThrowRolloverFailure() throws Exception {
        File src = new File(tempFolder.getRoot(), "nonexistent.txt");
        File dest = tempFolder.newFile("shouldNotMatter.txt");
        // Ensure src truly does not exist
        assertFalse(src.exists());

        fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());
    }

    @Test
    public void testCopy_DestinationCannotBeCreated_ShouldThrowRolloverFailure() throws Exception {
        // Create a source file with some content
        File src = tempFolder.newFile("src2.txt");
        try (Writer w = new FileWriter(src)) {
            w.write("content");
        }

        // Create a *file* where the destination directory should be, making it impossible to create the directory
        File blockingFile = tempFolder.newFile("blocking");
        File dest = new File(blockingFile, "dest.txt"); // parent is a regular file

        try {
            fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());
            fail("Expected RolloverFailure due to inability to create destination directory");
        } catch (RolloverFailure e) {
            // Expected path – verify that an error message was added to the status manager
            SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
            assertNotNull(sm.getLastErrorMessage());
            assertTrue(sm.getLastErrorMessage().contains("Failed to copy"));
        }
    }
}
