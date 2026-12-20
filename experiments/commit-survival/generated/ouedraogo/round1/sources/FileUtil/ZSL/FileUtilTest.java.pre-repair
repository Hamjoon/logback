package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class FileUtilTest {

    /** Simple {@link Context} implementation that records error messages via a {@link RecordingStatusManager}. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** {@link StatusManager} that simply records all added {@link Status} objects. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public int getCount() { return statuses.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(ch.qos.logback.core.status.InfoStatus.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(ch.qos.logback.core.status.InfoStatus.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(ch.qos.logback.core.status.WarnStatus.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(ch.qos.logback.core.status.WarnStatus.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(ch.qos.logback.core.status.ErrorStatus.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(ch.qos.logback.core.status.ErrorStatus.ERROR, msg, ex)); }
        @Override public void addStatus(Status status) { add(status); }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }

        public List<String> getErrorMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statuses) {
                if (s.getLevel() == ch.qos.logback.core.status.ErrorStatus.ERROR) {
                    msgs.add(s.getMessage());
                }
            }
            return msgs;
        }
    }

    /** Minimal {@link Status} implementation required by {@link RecordingStatusManager}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return null; }
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public void setOrigin(Object origin) {}
    }

    private FileUtil fileUtil;
    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        fileUtil = new FileUtil(context);
    }

    @Test
    public void testFileToURL_ValidFile() throws Exception {
        File tempFile = File.createTempFile("fileutiltest", ".tmp");
        tempFile.deleteOnExit();

        URL url = FileUtil.fileToURL(tempFile);
        assertNotNull(url);
        assertEquals("file", url.getProtocol());

        // The URL path should end with the temporary file name
        assertTrue(url.getPath().endsWith(tempFile.getName()));
    }

    @Test
    public void testCreateMissingParentDirectories_NoParent() {
        // A file without any parent directory component (just a name)
        File file = new File("simpleName.txt");
        boolean result = FileUtil.createMissingParentDirectories(file);
        assertTrue("Method should return true when there is no parent", result);
    }

    @Test
    public void testCreateMissingParentDirectories_WithParents() throws Exception {
        File tempDir = new File(System.getProperty("java.io.tmpdir"));
        File nested = new File(tempDir, "a/b/c/dummy.txt");
        // Ensure the parent chain does not exist
        File parent = nested.getParentFile();
        deleteRecursively(parent);

        assertFalse(parent.exists());

        boolean created = FileUtil.createMissingParentDirectories(nested);
        assertTrue("Parent directories should be created", created);
        assertTrue("Parent directory must exist after creation", parent.exists());

        // Cleanup
        deleteRecursively(parent);
    }

    private void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    @Test
    public void testResourceAsString_Success() throws Exception {
        // Create a temporary directory that will act as a classpath root
        File classpathRoot = new File(System.getProperty("java.io.tmpdir"), "fileutil_res_test_" + System.nanoTime());
        assertTrue(classpathRoot.mkdir());

        // Create a resource file inside that directory
        File resourceFile = new File(classpathRoot, "testResource.txt");
        String expectedContent = "Hello, FileUtil!\nSecond line.";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(resourceFile), "UTF-8")) {
            w.write(expectedContent);
        }

        // Build a URLClassLoader that points at the temporary directory
        URL[] urls = new URL[]{classpathRoot.toURI().toURL()};
        try (URLClassLoader ucl = new URLClassLoader(urls, null)) {
            String actual = fileUtil.resourceAsString(ucl, "testResource.txt");
            assertNotNull("Resource should be found", actual);
            assertEquals(expectedContent, actual);
        } finally {
            deleteRecursively(classpathRoot);
        }
    }

    @Test
    public void testResourceAsString_NotFound() throws Exception {
        // Empty classloader (no resources)
        URLClassLoader emptyLoader = new URLClassLoader(new URL[0], null);
        String result = fileUtil.resourceAsString(emptyLoader, "nonexistent.txt");
        assertNull("Result should be null when resource is missing", result);

        // Verify that an error was recorded in the context's status manager
        List<String> errors = ((RecordingStatusManager) context.getStatusManager()).getErrorMessages();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Failed to find resource [nonexistent.txt]"));
    }

    @Test
    public void testCopy_Success() throws Exception {
        // Prepare source file with known content
        File src = File.createTempFile("src", ".txt");
        src.deleteOnExit();
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(data);
        }

        // Destination file
        File dest = File.createTempFile("dest", ".txt");
        dest.deleteOnExit();

        // Perform copy
        fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // Verify content equality
        byte[] srcContent = readAllBytes(src);
        byte[] destContent = readAllBytes(dest);
        assertArrayEquals("Destination file must contain the same bytes as source", srcContent, destContent);
    }

    @Test
    public void testCopy_Failure() throws Exception {
        // Non‑existent source path
        String bogusSrc = "/path/that/does/not/exist_" + System.nanoTime();
        File dest = File.createTempFile("destFail", ".txt");
        dest.deleteOnExit();

        try {
            fileUtil.copy(bogusSrc, dest.getAbsolutePath());
            fail("Expected RolloverFailure to be thrown");
        } catch (RolloverFailure e) {
            assertTrue(e.getMessage().contains("Failed to copy"));
        }

        // Verify that an error status was recorded
        List<String> errors = ((RecordingStatusManager) context.getStatusManager()).getErrorMessages();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("Failed to copy"));
    }

    private byte[] readAllBytes(File file) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            return baos.toByteArray();
        }
    }
}
