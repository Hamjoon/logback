package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;

import static org.junit.Assert.*;

public class FileUtilTest {

    /** --------------------------------------------------------------------
     *  Minimal implementations of Context and StatusManager so that
     *  FileUtil can be instantiated without pulling in the whole Logback
     *  infrastructure.  They simply record the Status objects that are added
     *  so that tests can inspect error messages if they wish.
     *  ----------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public void add(Status status, int i) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        // The remaining methods are not needed for the tests – provide no‑op
        // implementations.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, boolean b) {}
        @Override public void add(Status status, int i, boolean b, boolean b2) {}
        @Override public void add(Status status, boolean b, boolean b2) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3) {}
        @Override public void add(Status status, boolean b, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4) {}
        @Override public void add(Status status, boolean b, boolean b2, boolean b3, boolean b4) {}
        @Override public boolean isErrorFree() { return statusList.stream().noneMatch(s -> s.getLevel() == Status.ERROR); }
        @Override public void clear() { statusList.clear(); }
    }

    private static class TestContext implements Context {

        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "test";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private FileUtil fileUtil;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        // create a temporary directory that will be used by several tests
        tempDir = File.createTempFile("fileutiltest", "");
        assertTrue(tempDir.delete());
        assertTrue(tempDir.mkdir());

        fileUtil = new FileUtil(new TestContext());
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : Objects.requireNonNull(f.listFiles())) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** --------------------  fileToURL  ----------------------------------- */
    @Test
    public void fileToURL_convertsFileToUrl() throws Exception {
        File f = new File(tempDir, "sample.txt");
        assertTrue(f.createNewFile());

        URL url = FileUtil.fileToURL(f);
        assertNotNull(url);
        // The URL should be the same as the one produced by the File API
        assertEquals(f.toURI().toURL(), url);
    }

    /** --------------------  createMissingParentDirectories  -------------- */
    @Test
    public void createMissingParentDirectories_noParent_returnsTrue() {
        // a file created directly in the temporary directory – its parent exists
        File f = new File("orphan.txt"); // no parent component
        assertTrue(FileUtil.createMissingParentDirectories(f));
    }

    @Test
    public void createMissingParentDirectories_createsMissingDirs() throws IOException {
        File nested = new File(tempDir, "a/b/c/d.txt");
        // ensure the parent hierarchy does not exist
        assertFalse(nested.getParentFile().exists());

        boolean result = FileUtil.createMissingParentDirectories(nested);
        assertTrue("Method should return true when directories are created", result);
        assertTrue("Parent directories must now exist", nested.getParentFile().exists());
        // clean up created dirs
        deleteRecursively(new File(tempDir, "a"));
    }

    /** --------------------  resourceAsString  ----------------------------- */
    @Test
    public void resourceAsString_readsExistingResource() throws Exception {
        // create a temporary directory that will act as a custom class‑loader source
        File resourcesDir = new File(tempDir, "resources");
        assertTrue(resourcesDir.mkdir());

        String resourceName = "myresource.txt";
        File resourceFile = new File(resourcesDir, resourceName);
        String expectedContent = "Hello Logback\nSecond line";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(resourceFile), "UTF-8")) {
            w.write(expectedContent);
        }

        // Build a URLClassLoader that points to the temporary resources directory
        URLClassLoader ucl = new URLClassLoader(new URL[]{resourcesDir.toURI().toURL()});

        String actual = fileUtil.resourceAsString(ucl, resourceName);
        assertEquals("Content read from the resource must match", expectedContent, actual);
    }

    @Test
    public void resourceAsString_missingResource_returnsNull() {
        ClassLoader dummy = new ClassLoader() {
            @Override public URL getResource(String name) { return null; }
        };
        String result = fileUtil.resourceAsString(dummy, "doesNotExist.txt");
        assertNull("When resource cannot be found the method must return null", result);
    }

    /** --------------------  copy  ---------------------------------------- */
    @Test
    public void copy_copiesFileSuccessfully() throws Exception {
        // source file with known content
        File src = new File(tempDir, "src.txt");
        String data = "The quick brown fox jumps over the lazy dog";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(src), "UTF-8")) {
            w.write(data);
        }

        File dest = new File(tempDir, "dest.txt");
        // invoke copy
        fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // verify destination exists and contains identical data
        assertTrue("Destination file must exist after copy", dest.exists());
        String copied;
        try (Reader r = new InputStreamReader(new FileInputStream(dest), "UTF-8")) {
            char[] buf = new char[1024];
            int n = r.read(buf);
            copied = new String(buf, 0, n);
        }
        assertEquals("Copied content must be identical to source", data, copied);
    }

    @Test(expected = RolloverFailure.class)
    public void copy_nonExistingSource_throwsRolloverFailure() throws Exception {
        File nonExisting = new File(tempDir, "doesNotExist.txt");
        File dest = new File(tempDir, "dest.txt");
        // This must throw RolloverFailure because the source cannot be opened
        fileUtil.copy(nonExisting.getAbsolutePath(), dest.getAbsolutePath());
    }
}
