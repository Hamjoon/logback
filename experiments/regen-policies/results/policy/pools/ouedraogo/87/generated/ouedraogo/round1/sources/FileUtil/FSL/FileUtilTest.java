package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLClassLoader;
import java.util.Collections;

/**
 * Unit tests for {@link FileUtil}.
 * <p>
 * The tests exercise all public and package‑private methods of {@code FileUtil}
 * without using any external mocking frameworks.  A minimal {@link Context}
 * implementation is provided because {@code FileUtil} extends
 * {@link ContextAwareBase} which requires a {@code Context} instance.
 */
public class FileUtilTest {

    /** Minimal {@link Context} implementation – only the methods required by the base class. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Helper ClassLoader that returns a given file for a specific resource name. */
    private static class SingleResourceClassLoader extends ClassLoader {
        private final String resourceName;
        private final File resourceFile;

        SingleResourceClassLoader(String resourceName, File resourceFile) {
            super(FileUtilTest.class.getClassLoader());
            this.resourceName = resourceName;
            this.resourceFile = resourceFile;
        }

        @Override
        public URL getResource(String name) {
            if (resourceName.equals(name)) {
                try {
                    return resourceFile.toURI().toURL();
                } catch (Exception e) {
                    return null;
                }
            }
            return super.getResource(name);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  fileToURL                                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFileToURL_ValidFile() throws IOException {
        File tmp = File.createTempFile("fileutil-test", ".txt");
        tmp.deleteOnExit();

        URL url = FileUtil.fileToURL(tmp);
        assertNotNull("URL must not be null", url);
        assertEquals("URL protocol must be 'file'", "file", url.getProtocol());

        // The URL path should end with the file name (platform‑independent check)
        assertTrue("URL path should contain the temporary file name",
                url.getPath().endsWith(tmp.getName()));
    }

    /* --------------------------------------------------------------------- */
    /*  createMissingParentDirectories                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateMissingParentDirectories_NoParent() {
        // Relative file without any directory component -> parent is null
        File file = new File("orphan.txt");
        assertTrue(FileUtil.createMissingParentDirectories(file));
    }

    @Test
    public void testCreateMissingParentDirectories_CreatesParents() throws IOException {
        File baseDir = new File(System.getProperty("java.io.tmpdir"));
        File nested = new File(baseDir, "fileutil-test-dir/subdir/file.txt");

        // Ensure the parent does not exist before the call
        File parent = nested.getParentFile();
        deleteRecursively(parent);

        assertFalse("Parent must not exist before test", parent.exists());

        boolean result = FileUtil.createMissingParentDirectories(nested);
        assertTrue("Method should return true when parents are created", result);
        assertTrue("Parent directories must now exist", parent.exists());

        // Cleanup
        deleteRecursively(parent);
    }

    /** Recursively delete a file / directory tree – used only by the test. */
    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /* --------------------------------------------------------------------- */
    /*  resourceAsString                                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testResourceAsString_Found() throws IOException {
        // Create a temporary file that will act as the resource
        File resourceFile = File.createTempFile("resource", ".txt");
        resourceFile.deleteOnExit();
        String content = "Hello, FileUtil!\nSecond line.";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(resourceFile), "UTF-8")) {
            w.write(content);
        }

        String resourceName = "myTestResource.txt";
        ClassLoader cl = new SingleResourceClassLoader(resourceName, resourceFile);
        FileUtil fu = new FileUtil(new SimpleContext());

        String result = fu.resourceAsString(cl, resourceName);
        assertNotNull("Result must not be null when resource exists", result);
        assertEquals("Content must match exactly", content, result);
    }

    @Test
    public void testResourceAsString_NotFound() {
        ClassLoader cl = new ClassLoader() {
            @Override public URL getResource(String name) { return null; }
        };
        FileUtil fu = new FileUtil(new SimpleContext());

        String result = fu.resourceAsString(cl, "nonexistent.txt");
        assertNull("Result must be null when resource cannot be located", result);
    }

    /* --------------------------------------------------------------------- */
    /*  copy                                                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCopy_Successful() throws Exception {
        // Prepare source file with known content
        File src = File.createTempFile("copy-src", ".bin");
        src.deleteOnExit();
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(data);
        }

        // Destination file (does not exist yet)
        File dest = new File(src.getParentFile(), "copy-dest.bin");
        dest.deleteOnExit();

        FileUtil fu = new FileUtil(new SimpleContext());
        fu.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // Verify the destination file exists and its content matches the source
        assertTrue("Destination file must exist after copy", dest.exists());

        byte[] copied = new byte[data.length];
        try (FileInputStream fis = new FileInputStream(dest)) {
            int read = fis.read(copied);
            assertEquals("Number of bytes read must equal original length", data.length, read);
        }

        assertArrayEquals("Copied bytes must be identical to source bytes", data, copied);
    }

    @Test(expected = RolloverFailure.class)
    public void testCopy_SourceDoesNotExist_ThrowsRolloverFailure() throws Exception {
        File src = new File(System.getProperty("java.io.tmpdir"), "nonexistent-source-" + System.nanoTime());
        File dest = File.createTempFile("copy-dest", ".bin");
        dest.deleteOnExit();

        FileUtil fu = new FileUtil(new SimpleContext());
        fu.copy(src.getAbsolutePath(), dest.getAbsolutePath());
    }

    @Test
    public void testCopy_DestinationCannotBeCreated_ThrowsRolloverFailure() throws Exception {
        // Create a source file with some data
        File src = File.createTempFile("src", ".txt");
        src.deleteOnExit();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(src), "UTF-8")) {
            w.write("data");
        }

        // Create a directory and make it read‑only so that a file cannot be created inside it
        File readOnlyDir = new File(src.getParentFile(), "readonly-" + System.nanoTime());
        assertTrue(readOnlyDir.mkdir());
        readOnlyDir.setWritable(false);

        File dest = new File(readOnlyDir, "cannot-create.txt");

        FileUtil fu = new FileUtil(new SimpleContext());

        try {
            fu.copy(src.getAbsolutePath(), dest.getAbsolutePath());
            fail("Expected RolloverFailure due to inability to create destination file");
        } catch (RolloverFailure e) {
            // Expected – verify that the message contains both paths
            assertTrue(e.getMessage().contains(src.getAbsolutePath()));
            assertTrue(e.getMessage().contains(dest.getAbsolutePath()));
        } finally {
            // Restore write permission so the temporary directory can be cleaned up
            readOnlyDir.setWritable(true);
            deleteRecursively(readOnlyDir);
        }
    }
}
