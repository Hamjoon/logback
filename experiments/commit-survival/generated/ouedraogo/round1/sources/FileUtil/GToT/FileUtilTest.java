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
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class FileUtilTest {

    /** Simple concrete Context implementation required by FileUtil constructor. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private FileUtil fileUtil;
    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        fileUtil = new FileUtil(context);
    }

    @After
    public void tearDown() {
        // nothing to clean up globally – each test cleans its own temp files
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for static method fileToURL(File)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFileToURL_NormalFile() throws Exception {
        Path temp = Files.createTempFile("fileutil-test", ".txt");
        File file = temp.toFile();
        URL url = FileUtil.fileToURL(file);
        assertNotNull(url);
        assertEquals(file.toURI().toURL(), url);
        Files.deleteIfExists(temp);
    }

    @Test(expected = NullPointerException.class)
    public void testFileToURL_NullFile() {
        // The method does not guard against null, so a NPE is expected
        FileUtil.fileToURL(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for static method createMissingParentDirectories(File)            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateMissingParentDirectories_NoParent() throws Exception {
        // A file in the current working directory has a parent (the cwd),
        // but we can simulate a "no parent" by using just a name without path separators.
        File file = new File("orphanFile.tmp");
        // Ensure the file does not exist – we are only interested in parent handling.
        assertTrue(FileUtil.createMissingParentDirectories(file));
        // clean up if somehow created
        file.delete();
    }

    @Test
    public void testCreateMissingParentDirectories_CreateParents() throws Exception {
        Path baseDir = Files.createTempDirectory("parentTest");
        File parent = new File(baseDir.toFile(), "a/b/c");
        File child = new File(parent, "file.txt");

        // parent directory does not exist yet
        assertFalse(parent.exists());

        boolean result = FileUtil.createMissingParentDirectories(child);
        assertTrue("Parent directories should be created", result);
        assertTrue("Parent directory must now exist", parent.exists());

        // clean up
        Files.deleteIfExists(child.toPath());
        Files.walk(baseDir)
                .sorted((p1, p2) -> p2.compareTo(p1)) // delete children first
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
    }

    @Test
    public void testCreateMissingParentDirectories_FailureDueToReadOnlyParent() throws Exception {
        // Create a temp directory and make it read‑only; then try to create a sub‑directory inside it.
        Path readOnlyRoot = Files.createTempDirectory("readonlyRoot");
        File readOnlyDir = readOnlyRoot.toFile();
        assertTrue(readOnlyDir.setWritable(false, false)); // make it non‑writable for everyone

        File child = new File(readOnlyDir, "subdir/file.txt");
        boolean result = FileUtil.createMissingParentDirectories(child);
        // Creation should fail because the parent directory is not writable.
        assertFalse(result);
        assertFalse(new File(readOnlyDir, "subdir").exists());

        // restore writability so the temp directory can be deleted
        readOnlyDir.setWritable(true, false);
        Files.deleteIfExists(readOnlyRoot);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for resourceAsString(ClassLoader, String)                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testResourceAsString_FoundResource() throws Exception {
        // Create a temporary directory that will act as a class‑path root.
        Path root = Files.createTempDirectory("resourceRoot");
        Path resourceFile = root.resolve("testResource.txt");
        String content = "Hello‑World‑Resource";
        Files.write(resourceFile, content.getBytes());

        // Build a URLClassLoader that points to the temporary directory.
        try (URLClassLoader loader = new URLClassLoader(new URL[]{root.toUri().toURL()})) {
            String result = fileUtil.resourceAsString(loader, "testResource.txt");
            assertNotNull(result);
            assertEquals(content, result);
        } finally {
            // cleanup
            Files.deleteIfExists(resourceFile);
            Files.deleteIfExists(root);
        }
    }

    @Test
    public void testResourceAsString_ResourceNotFound() {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        String result = fileUtil.resourceAsString(loader, "nonexistent_resource_12345.txt");
        assertNull(result);
    }

    @Test
    public void testResourceAsString_IOExceptionDuringRead() throws Exception {
        // Create a file, obtain its URL, then delete the file before reading.
        Path root = Files.createTempDirectory("ioExceptionRoot");
        Path tempFile = root.resolve("temp.txt");
        Files.write(tempFile, "data".getBytes());
        URL url = tempFile.toUri().toURL();

        // Custom ClassLoader that returns the URL we just created.
        ClassLoader loader = new ClassLoader() {
            @Override
            public URL getResource(String name) {
                if ("temp.txt".equals(name)) {
                    return url;
                }
                return null;
            }
        };

        // Delete the file to provoke a FileNotFoundException when the method tries to open it.
        Files.deleteIfExists(tempFile);

        String result = fileUtil.resourceAsString(loader, "temp.txt");
        assertNull(result);

        // cleanup
        Files.deleteIfExists(root);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for copy(String, String)                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCopy_NormalCopy() throws Exception {
        // Prepare source file with known content.
        Path srcPath = Files.createTempFile("src", ".txt");
        byte[] data = "Copy‑Test‑Data".getBytes();
        Files.write(srcPath, data);

        // Destination file path (does not exist yet).
        Path dstPath = Files.createTempFile("dst", ".txt");
        Files.deleteIfExists(dstPath); // ensure it does not exist before copy

        fileUtil.copy(srcPath.toString(), dstPath.toString());

        // Verify destination now exists and content matches source.
        assertTrue(Files.exists(dstPath));
        byte[] copied = Files.readAllBytes(dstPath);
        assertArrayEquals(data, copied);

        // clean up
        Files.deleteIfExists(srcPath);
        Files.deleteIfExists(dstPath);
    }

    @Test
    public void testCopy_SourceDoesNotExist() throws Exception {
        Path srcPath = Files.createTempFile("nonexistent", ".txt");
        Files.deleteIfExists(srcPath); // make sure it really does not exist

        Path dstPath = Files.createTempFile("dst", ".txt");
        Files.deleteIfExists(dstPath);

        try {
            fileUtil.copy(srcPath.toString(), dstPath.toString());
            fail("Expected RolloverFailure due to missing source file");
        } catch (RolloverFailure e) {
            assertTrue(e.getMessage().contains(srcPath.toString()));
        } finally {
            Files.deleteIfExists(dstPath);
        }
    }

    @Test
    public void testCopy_DestinationNotWritable() throws Exception {
        // Source file with content.
        Path srcPath = Files.createTempFile("src", ".txt");
        Files.write(srcPath, "data".getBytes());

        // Create a read‑only directory and try to write inside it.
        Path readOnlyDir = Files.createTempDirectory("roDir");
        File roDirFile = readOnlyDir.toFile();
        assertTrue(roDirFile.setWritable(false, false));

        Path dstPath = readOnlyDir.resolve("dest.txt");

        try {
            fileUtil.copy(srcPath.toString(), dstPath.toString());
            fail("Expected RolloverFailure because destination directory is not writable");
        } catch (RolloverFailure e) {
            assertTrue(e.getMessage().contains(dstPath.toString()));
        } finally {
            // restore write permission so the temporary directory can be removed
            roDirFile.setWritable(true, false);
            Files.deleteIfExists(srcPath);
            Files.deleteIfExists(dstPath);
            Files.deleteIfExists(readOnlyDir);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for constructor and inheritance (basic sanity)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructor_SetsContext() {
        assertSame(context, fileUtil.getContext());
    }
}
