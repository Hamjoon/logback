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
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class FileUtilTest {

    /** Simple stub implementation of {@link Context} – only the methods used by {@link FileUtil}
     *  are given a concrete (no‑op) implementation. */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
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

    private FileUtil fileUtil;
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        fileUtil = new FileUtil(new DummyContext());
        tempDir = Files.createTempDirectory("fileutiltest");
    }

    @After
    public void tearDown() throws IOException {
        // Recursively delete temporary directory
        Files.walk(tempDir)
                .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
    }

    // -----------------------------------------------------------------------
    //  Public method signatures (extracted)
    // -----------------------------------------------------------------------
    // public FileUtil(Context context)
    // public static URL fileToURL(File file)
    // public static boolean createMissingParentDirectories(File file)
    // public String resourceAsString(ClassLoader classLoader, String resourceName)
    // public void copy(String src, String destination) throws RolloverFailure
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    //  Basic test cases
    // -----------------------------------------------------------------------
    @Test
    public void testFileToURL_normalFile() throws MalformedURLException {
        File f = new File("someFile.txt");
        URL url = FileUtil.fileToURL(f);
        assertEquals(f.toURI().toURL(), url);
    }

    @Test
    public void testCreateMissingParentDirectories_noParent() {
        // file created in the current working directory – no parent component
        File f = new File("orphan.txt");
        assertTrue(FileUtil.createMissingParentDirectories(f));
    }

    @Test
    public void testCreateMissingParentDirectories_createsDirectories() throws IOException {
        Path nested = tempDir.resolve("a/b/c");
        File f = nested.resolve("myfile.txt").toFile();
        assertFalse(f.getParentFile().exists());

        boolean result = FileUtil.createMissingParentDirectories(f);
        assertTrue(result);
        assertTrue(f.getParentFile().exists());
        assertTrue(f.getParentFile().isDirectory());
    }

    @Test
    public void testCreateMissingParentDirectories_parentAlreadyExists() throws IOException {
        Path existing = tempDir.resolve("existing");
        Files.createDirectories(existing);
        File f = existing.resolve("child.txt").toFile();

        boolean result = FileUtil.createMissingParentDirectories(f);
        assertTrue(result);
        assertTrue(f.getParentFile().exists());
    }

    @Test
    public void testCreateMissingParentDirectories_cannotCreate() throws IOException {
        // Create a *file* that will be used as the “parent” of another file.
        Path fileAsParent = tempDir.resolve("fileParent.txt");
        Files.createFile(fileAsParent);
        // The child file's parent is a regular file, not a directory.
        File child = new File(fileAsParent.toFile(), "child.txt");
        boolean result = FileUtil.createMissingParentDirectories(child);
        assertFalse(result);
        // The “parent” still exists as a file, not a directory.
        assertTrue(fileAsParent.toFile().isFile());
    }

    @Test
    public void testResourceAsString_success() throws Exception {
        // Create a temporary directory that will act as a class‑path root.
        Path resourceRoot = Files.createTempDirectory(tempDir, "resRoot");
        Path resFile = resourceRoot.resolve("testResource.txt");
        String expected = "Hello, FileUtil!";
        Files.write(resFile, expected.getBytes());

        URLClassLoader cl = new URLClassLoader(new URL[]{resourceRoot.toUri().toURL()});
        String actual = fileUtil.resourceAsString(cl, "testResource.txt");
        assertEquals(expected, actual);
        cl.close();
    }

    @Test
    public void testResourceAsString_notFound() {
        ClassLoader cl = this.getClass().getClassLoader();
        String result = fileUtil.resourceAsString(cl, "nonexistent.resource");
        assertNull(result);
    }

    @Test
    public void testResourceAsString_ioException() throws Exception {
        // Build a URL that throws IOException when its stream is opened.
        URL badUrl = new URL(null, "bad://resource", new URLStreamHandler() {
            @Override protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {
                    @Override public void connect() {}
                    @Override public InputStream getInputStream() throws IOException {
                        throw new IOException("Simulated read failure");
                    }
                };
            }
        });

        ClassLoader mockCl = new ClassLoader() {
            @Override public URL getResource(String name) {
                return badUrl;
            }
        };

        String result = fileUtil.resourceAsString(mockCl, "any");
        assertNull(result);
    }

    @Test
    public void testCopy_successful() throws Exception {
        Path src = tempDir.resolve("src.txt");
        Path dst = tempDir.resolve("dst.txt");
        byte[] data = "Copy me!".getBytes();
        Files.write(src, data);

        fileUtil.copy(src.toString(), dst.toString());

        assertTrue(Files.exists(dst));
        assertArrayEquals(data, Files.readAllBytes(dst));
    }

    @Test(expected = RolloverFailure.class)
    public void testCopy_sourceDoesNotExist() throws Exception {
        Path src = tempDir.resolve("doesNotExist.txt");
        Path dst = tempDir.resolve("dst.txt");
        fileUtil.copy(src.toString(), dst.toString());
    }

    @Test(expected = RolloverFailure.class)
    public void testCopy_destinationIsDirectory() throws Exception {
        Path src = tempDir.resolve("src.txt");
        Files.write(src, "data".getBytes());

        // Destination is an existing directory – opening a FileOutputStream on a directory fails.
        Path dstDir = tempDir.resolve("dstDir");
        Files.createDirectory(dstDir);

        fileUtil.copy(src.toString(), dstDir.toString());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception handling tests (identified)
    // -----------------------------------------------------------------------
    @Test
    public void testFileToURL_nullFile() {
        try {
            FileUtil.fileToURL(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // Expected – the implementation does not guard against null.
        }
    }

    @Test
    public void testCopy_nullSource() throws Exception {
        try {
            fileUtil.copy(null, tempDir.resolve("dest.txt").toString());
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // Expected
        }
    }

    @Test
    public void testCopy_nullDestination() throws Exception {
        Path src = tempDir.resolve("src.txt");
        Files.write(src, "x".getBytes());
        try {
            fileUtil.copy(src.toString(), null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // Expected
        }
    }
}
