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
import org.junit.Before;
import org.junit.After;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class FileUtilTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of the {@link Context} interface.
     *  All methods return harmless defaults – this is sufficient for the
     *  {@link FileUtil} constructor and the inherited {@code addError(...)}
     *  calls used in the tests.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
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

    @Before
    public void setUp() {
        fileUtil = new FileUtil(new SimpleContext());
    }

    @After
    public void tearDown() {
        fileUtil = null;
    }

    // --------------------------------------------------------------------
    //  1.  fileToURL(File)
    // --------------------------------------------------------------------
    @Test
    public void testFileToURL_ValidFile() throws Exception {
        File tmp = File.createTempFile("fileutil-test", ".txt");
        tmp.deleteOnExit();

        URL url = FileUtil.fileToURL(tmp);
        assertNotNull(url);
        assertEquals("file", url.getProtocol());
        assertTrue(url.getPath().endsWith(tmp.getName()));
    }

    @Test(expected = NullPointerException.class)
    public void testFileToURL_NullFile() {
        FileUtil.fileToURL(null);
    }

    // --------------------------------------------------------------------
    //  2.  createMissingParentDirectories(File)
    // --------------------------------------------------------------------
    @Test
    public void testCreateMissingParentDirectories_NoParent() throws Exception {
        // A file in the current working directory has no parent directory component.
        File file = new File("plainFile.txt");
        assertTrue(FileUtil.createMissingParentDirectories(file));
    }

    @Test
    public void testCreateMissingParentDirectories_AlreadyExists() throws Exception {
        File parent = new File(System.getProperty("java.io.tmpdir"), "parentExists");
        assertTrue(parent.mkdirs());
        File child = new File(parent, "child.txt");
        assertTrue(FileUtil.createMissingParentDirectories(child));
        // Clean up
        assertTrue(parent.delete());
    }

    @Test
    public void testCreateMissingParentDirectories_Created() throws Exception {
        File parent = new File(System.getProperty("java.io.tmpdir"),
                "parentCreated_" + System.nanoTime());
        File child = new File(parent, "child.txt");
        // parent does NOT exist yet
        assertFalse(parent.exists());
        assertTrue(FileUtil.createMissingParentDirectories(child));
        assertTrue(parent.isDirectory());

        // clean up
        assertTrue(parent.delete());
    }

    // --------------------------------------------------------------------
    //  3.  resourceAsString(ClassLoader, String)
    // --------------------------------------------------------------------
    @Test
    public void testResourceAsString_ExistingResource() throws Exception {
        // Use a well‑known resource that is guaranteed to be on the classpath:
        // the byte‑code of java.lang.String.class (it is a binary file but can be read as chars)
        String resourceName = "java/lang/String.class";
        String content = fileUtil.resourceAsString(getClass().getClassLoader(), resourceName);
        assertNotNull(content);
        // The content should contain the magic number of a class file (0xCAFEBABE) when interpreted as chars.
        assertTrue(content.length() > 0);
    }

    @Test
    public void testResourceAsString_NonExistingResource() throws Exception {
        String missing = "this/resource/does/not/exist.xyz";
        String result = fileUtil.resourceAsString(getClass().getClassLoader(), missing);
        assertNull(result);
    }

    // --------------------------------------------------------------------
    //  4.  copy(String, String)
    // --------------------------------------------------------------------
    @Test
    public void testCopy_Successful() throws Exception {
        // create source file with known content
        File src = File.createTempFile("src", ".txt");
        File dest = new File(src.getParentFile(),
                "dest_" + System.nanoTime() + ".txt");
        src.deleteOnExit();
        dest.deleteOnExit();

        String data = "The quick brown fox jumps over the lazy dog.";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(src), "UTF-8")) {
            w.write(data);
        }

        fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // verify destination content matches source
        String copied;
        try (Reader r = new InputStreamReader(new FileInputStream(dest), "UTF-8")) {
            char[] buf = new char[1024];
            int len = r.read(buf);
            copied = new String(buf, 0, len);
        }
        assertEquals(data, copied);
    }

    @Test
    public void testCopy_SourceDoesNotExist() {
        File src = new File(System.getProperty("java.io.tmpdir"),
                "nonexistent_" + System.nanoTime() + ".txt");
        File dest = new File(src.getParentFile(),
                "dest_" + System.nanoTime() + ".txt");
        assertFalse(src.exists());

        try {
            fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());
            fail("Expected RolloverFailure to be thrown");
        } catch (RolloverFailure e) {
            assertTrue(e.getMessage().contains("Failed to copy"));
        }
    }

    @Test
    public void testCopy_DestinationCannotBeCreated() throws Exception {
        // Create a read‑only directory and try to write into it.
        File readOnlyDir = new File(System.getProperty("java.io.tmpdir"),
                "readonly_" + System.nanoTime());
        assertTrue(readOnlyDir.mkdir());
        assertTrue(readOnlyDir.setWritable(false, false));

        File src = File.createTempFile("src", ".txt");
        src.deleteOnExit();

        // Write something to source so that copy attempts to open it.
        try (Writer w = new OutputStreamWriter(new FileOutputStream(src), "UTF-8")) {
            w.write("data");
        }

        File dest = new File(readOnlyDir, "dest.txt");

        try {
            fileUtil.copy(src.getAbsolutePath(), dest.getAbsolutePath());
            fail("Expected RolloverFailure because destination directory is not writable");
        } catch (RolloverFailure e) {
            assertTrue(e.getMessage().contains("Failed to copy"));
        } finally {
            // restore writability so the temp directory can be deleted
            readOnlyDir.setWritable(true, false);
            readOnlyDir.delete();
        }
    }

    // --------------------------------------------------------------------
    //  5.  Public method list (for documentation purpose)
    // --------------------------------------------------------------------
    // The following signatures are extracted from FileUtil:
    //   public FileUtil(Context context)
    //   public static URL fileToURL(File file)
    //   static public boolean createMissingParentDirectories(File file)
    //   public String resourceAsString(ClassLoader classLoader, String resourceName)
    //   public void copy(String src, String destination) throws RolloverFailure
}
