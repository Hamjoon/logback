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
import org.mockito.Mockito;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileUtilTest {

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation used by the tests.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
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

    private Context context;
    private FileUtil fileUtil;

    @Before
    public void setUp() {
        context = new SimpleContext();
        fileUtil = new FileUtil(context);
    }

    @After
    public void tearDown() throws IOException {
        // No global resources to clean – each test cleans its own temp files.
    }

    /** --------------------------------------------------------------------
     *  1. fileToURL – normal case
     *  -------------------------------------------------------------------- */
    @Test
    public void testFileToURL_normal() throws Exception {
        File temp = File.createTempFile("fileutil", ".txt");
        temp.deleteOnExit();

        URL url = FileUtil.fileToURL(temp);
        assertNotNull(url);
        assertEquals(temp.getAbsoluteFile().toURI().toURL(), url);
    }

    /** --------------------------------------------------------------------
     *  2. fileToURL – null argument (expected NPE)
     *  -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testFileToURL_nullFile() {
        FileUtil.fileToURL(null);
    }

    /** --------------------------------------------------------------------
     *  3. createMissingParentDirectories – no parent specified
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateMissingParentDirectories_noParent() throws Exception {
        // Relative filename without any directory component
        File file = new File("orphan.txt");
        assertTrue(FileUtil.createMissingParentDirectories(file));
    }

    /** --------------------------------------------------------------------
     *  4. createMissingParentDirectories – parent does not exist and can be created
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateMissingParentDirectories_createsParents() throws Exception {
        Path tmpDir = Files.createTempDirectory("parentTest");
        File parent = tmpDir.resolve("a/b/c").toFile(); // does NOT exist yet
        File child = new File(parent, "file.txt");

        // sanity check – parent does not exist
        assertFalse(parent.exists());

        boolean result = FileUtil.createMissingParentDirectories(child);
        assertTrue(result);
        assertTrue(parent.isDirectory());

        // clean up
        deleteRecursively(tmpDir.toFile());
    }

    /** --------------------------------------------------------------------
     *  5. createMissingParentDirectories – parent is an existing file (cannot be a directory)
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateMissingParentDirectories_parentIsFile() throws Exception {
        Path tmpDir = Files.createTempDirectory("badParent");
        File existingFile = Files.createTempFile(tmpDir, "existing", ".txt").toFile();

        // Use the existing regular file as the “parent” of the new file
        File child = new File(existingFile, "child.txt");

        boolean result = FileUtil.createMissingParentDirectories(child);
        assertFalse(result);
        assertFalse(child.getParentFile().exists() && child.getParentFile().isDirectory());

        deleteRecursively(tmpDir.toFile());
    }

    /** --------------------------------------------------------------------
     *  6. resourceAsString – successful read
     *  -------------------------------------------------------------------- */
    @Test
    public void testResourceAsString_success() throws Exception {
        // Create a temporary file that will act as the resource
        File resourceFile = File.createTempFile("resource", ".txt");
        resourceFile.deleteOnExit();
        String expected = "Hello, FileUtil!";
        try (Writer w = new FileWriter(resourceFile)) {
            w.write(expected);
        }

        // Simple ClassLoader that returns the URL of the temporary file for a known name
        class TestClassLoader extends ClassLoader {
            private final String name;
            private final URL url;
            TestClassLoader(String name, URL url) {
                super(ClassLoader.getSystemClassLoader());
                this.name = name;
                this.url = url;
            }
            @Override
            public URL getResource(String resName) {
                return name.equals(resName) ? url : null;
            }
        }

        String resourceName = "myTestResource.txt";
        TestClassLoader loader = new TestClassLoader(resourceName, resourceFile.toURI().toURL());

        String result = fileUtil.resourceAsString(loader, resourceName);
        assertNotNull(result);
        assertEquals(expected, result);
    }

    /** --------------------------------------------------------------------
     *  7. resourceAsString – resource not found
     *  -------------------------------------------------------------------- */
    @Test
    public void testResourceAsString_notFound() {
        ClassLoader emptyLoader = new ClassLoader() {
            @Override public URL getResource(String name) { return null; }
        };
        String result = fileUtil.resourceAsString(emptyLoader, "doesNotExist.txt");
        assertNull(result);
    }

    /** --------------------------------------------------------------------
     *  8. resourceAsString – IOException while opening the stream
     *  -------------------------------------------------------------------- */
    @Test
    public void testResourceAsString_ioException() throws Exception {
        // Mock a URL that throws IOException on openConnection()
        URL mockedUrl = Mockito.mock(URL.class);
        URLConnection mockedConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockedUrl.openConnection()).thenReturn(mockedConn);
        Mockito.doThrow(new IOException("simulated IO error"))
               .when(mockedConn).getInputStream();

        ClassLoader mockedLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(mockedLoader.getResource(Mockito.anyString())).thenReturn(mockedUrl);

        String result = fileUtil.resourceAsString(mockedLoader, "anyName");
        assertNull(result);
    }

    /** --------------------------------------------------------------------
     *  9. copy – happy path
     *  -------------------------------------------------------------------- */
    @Test
    public void testCopy_success() throws Exception {
        // source file with known content
        File src = File.createTempFile("src", ".txt");
        src.deleteOnExit();
        String data = "The quick brown fox jumps over the lazy dog.";
        Files.write(src.toPath(), data.getBytes());

        // destination file (does not exist yet)
        File dest = new File(src.getParentFile(), "dest.txt");
        dest.deleteOnExit();

        fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        assertTrue(dest.exists());
        String copied = new String(Files.readAllBytes(dest.toPath()));
        assertEquals(data, copied);
    }

    /** --------------------------------------------------------------------
     * 10. copy – source does not exist → RolloverFailure
     *  -------------------------------------------------------------------- */
    @Test
    public void testCopy_sourceMissing_throwsRolloverFailure() throws Exception {
        File src = new File("nonexistentFile12345.tmp");
        File dest = File.createTempFile("dest", ".tmp");
        dest.deleteOnExit();

        try {
            fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());
            fail("Expected RolloverFailure to be thrown");
        } catch (RolloverFailure e) {
            assertThat(e.getMessage(), containsString("Failed to copy"));
        }
    }

    /** --------------------------------------------------------------------
     *  Helper – recursive delete for temporary directories
     *  -------------------------------------------------------------------- */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
