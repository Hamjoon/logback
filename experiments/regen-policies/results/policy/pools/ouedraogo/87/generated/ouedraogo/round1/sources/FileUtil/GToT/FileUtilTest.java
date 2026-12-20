package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class FileUtilTest {

    /* -------------------------------------------------------------
     *  Helper: a minimal stub implementation of the Context interface
     * ------------------------------------------------------------- */
    private static class StubContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private FileUtil fileUtil;
    private StubContext stubContext;

    @Before
    public void setUp() {
        stubContext = new StubContext();
        fileUtil = new FileUtil(stubContext);
    }

    @After
    public void tearDown() {
        fileUtil = null;
        stubContext = null;
    }

    /* -------------------------------------------------------------
     *  1. fileToURL – basic functionality
     * ------------------------------------------------------------- */
    @Test
    public void testFileToURL_basic() throws Exception {
        File temp = File.createTempFile("fileutil-test", ".txt");
        temp.deleteOnExit();

        URL url = FileUtil.fileToURL(temp);
        assertNotNull(url);
        assertEquals(temp.getAbsoluteFile().toURI().toURL(), url);
    }

    @Test(expected = NullPointerException.class)
    public void testFileToURL_nullFile() {
        FileUtil.fileToURL(null);
    }

    /* -------------------------------------------------------------
     *  2. createMissingParentDirectories – various scenarios
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMissingParentDirectories_noParent() throws IOException {
        File fileWithoutParent = new File("orphan.txt"); // relative file, no parent component
        assertTrue(FileUtil.createMissingParentDirectories(fileWithoutParent));
    }

    @Test
    public void testCreateMissingParentDirectories_existingParents() throws IOException {
        File parent = Files.createTempDirectory("parentDir").toFile();
        File child = new File(parent, "child.txt");
        assertTrue(FileUtil.createMissingParentDirectories(child));
        assertTrue(parent.exists() && parent.isDirectory());
        // cleanup
        child.delete(); // may not exist yet
        parent.delete();
    }

    @Test
    public void testCreateMissingParentDirectories_cannotCreate() throws IOException {
        // Create a regular file that will be used as the "parent"
        File badParent = File.createTempFile("badParent", ".tmp");
        badParent.deleteOnExit();

        // Attempt to treat the file as a directory for the child
        File child = new File(badParent, "child.txt");
        // Since badParent is a file, mkdirs() will fail and exists() will be false
        assertFalse(FileUtil.createMissingParentDirectories(child));
    }

    /* -------------------------------------------------------------
     *  3. resourceAsString – normal case
     * ------------------------------------------------------------- */
    @Test
    public void testResourceAsString_success() throws Exception {
        // create a temporary directory that will act as a classpath root
        File root = Files.createTempDirectory("resourceRoot").toFile();
        root.deleteOnExit();

        // write a simple text file
        File resourceFile = new File(root, "sample.txt");
        String content = "Hello FileUtil!";
        try (Writer w = new FileWriter(resourceFile)) {
            w.write(content);
        }

        // build a URLClassLoader that points to the temporary directory
        URLClassLoader urlClassLoader = new URLClassLoader(new URL[]{root.toURI().toURL()}, null);

        String result = fileUtil.resourceAsString(urlClassLoader, "sample.txt");
        assertNotNull(result);
        assertEquals(content, result);
    }

    @Test
    public void testResourceAsString_notFound() {
        // Use the system classloader which certainly does not contain this resource
        String result = fileUtil.resourceAsString(ClassLoader.getSystemClassLoader(),
                "nonexistent_resource_$$$.txt");
        assertNull(result);
    }

    @Test
    public void testResourceAsString_ioExceptionDuringRead() throws Exception {
        // URL that throws IOException when openConnection().getInputStream() is called
        URL errorUrl = new URL(null, "error://test", new URLStreamHandler() {
            @Override protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {
                    @Override public void connect() {}
                    @Override public InputStream getInputStream() throws IOException {
                        throw new IOException("simulated read failure");
                    }
                };
            }
        });

        // Custom ClassLoader that returns the above URL for any resource name
        ClassLoader faultyLoader = new ClassLoader(null) {
            @Override public URL getResource(String name) {
                return errorUrl;
            }
        };

        String result = fileUtil.resourceAsString(faultyLoader, "anyName");
        assertNull(result);
        // No exception should escape; the method handles it internally.
    }

    /* -------------------------------------------------------------
     *  4. copy – happy path
     * ------------------------------------------------------------- */
    @Test
    public void testCopy_successful() throws Exception {
        // source file with known content
        File src = File.createTempFile("copySrc", ".txt");
        src.deleteOnExit();
        byte[] data = "Copy this content".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(data);
        }

        // destination file (does not exist yet)
        File dest = File.createTempFile("copyDest", ".txt");
        dest.delete(); // we want the method to create it
        dest.deleteOnExit();

        fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // verify content equality
        byte[] copied = Files.readAllBytes(dest.toPath());
        assertArrayEquals(data, copied);
    }

    @Test(expected = RolloverFailure.class)
    public void testCopy_sourceDoesNotExist() throws Exception {
        File nonExisting = new File("this_file_should_not_exist_12345.tmp");
        File dest = File.createTempFile("copyDest2", ".txt");
        dest.deleteOnExit();

        fileUtil.copy(nonExisting.getAbsolutePath(), dest.getAbsolutePath());
    }

    @Test(expected = RolloverFailure.class)
    public void testCopy_destinationIsDirectory() throws Exception {
        // source exists
        File src = File.createTempFile("copySrc2", ".txt");
        src.deleteOnExit();
        try (Writer w = new FileWriter(src)) {
            w.write("data");
        }

        // destination is a directory
        File destDir = Files.createTempDirectory("destDir").toFile();
        destDir.deleteOnExit();

        fileUtil.copy(src.getAbsolutePath(), destDir.getAbsolutePath());
    }

    /* -------------------------------------------------------------
     *  5. Constructor – basic sanity (no exception expected)
     * ------------------------------------------------------------- */
    @Test
    public void testConstructor_setsContext() {
        assertSame(stubContext, fileUtil.getContext());
    }
}
