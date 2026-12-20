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
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class FileUtilTest {

    /** Simple stub implementation of {@link Context}. */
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
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    // -------------------------------------------------------------------------
    // fileToURL
    // -------------------------------------------------------------------------

    @Test
    public void fileToURL_convertsFileToUrl() throws Exception {
        File temp = tmpFolder.newFile("sample.txt");
        URL url = FileUtil.fileToURL(temp);
        assertNotNull(url);
        assertEquals("file", url.getProtocol());
        // The URL path should end with the file name (platform‑independent)
        assertTrue(url.getPath().endsWith("/sample.txt") || url.getPath().endsWith("\\sample.txt"));
    }

    // -------------------------------------------------------------------------
    // createMissingParentDirectories
    // -------------------------------------------------------------------------

    @Test
    public void createMissingParentDirectories_noParent_returnsTrue() {
        // Relative file without any path component -> parent == null
        File file = new File("orphan.txt");
        assertTrue(FileUtil.createMissingParentDirectories(file));
    }

    @Test
    public void createMissingParentDirectories_createsNestedParents() throws IOException {
        File nested = new File(tmpFolder.getRoot(), "a/b/c/d.txt");
        // Ensure the parent does not exist at the start
        assertFalse(nested.getParentFile().exists());

        boolean result = FileUtil.createMissingParentDirectories(nested);
        assertTrue(result);
        assertTrue(nested.getParentFile().exists());
        assertTrue(nested.getParentFile().isDirectory());
    }

    @Test
    public void createMissingParentDirectories_alreadyExists_returnsTrue() throws IOException {
        File parent = tmpFolder.newFolder("existingParent");
        File child = new File(parent, "child.txt");
        // parent already exists
        assertTrue(parent.exists());
        boolean result = FileUtil.createMissingParentDirectories(child);
        assertTrue(result);
    }

    // -------------------------------------------------------------------------
    // resourceAsString
    // -------------------------------------------------------------------------

    @Test
    public void resourceAsString_readsExistingResource() throws Exception {
        // Create a temporary file that will act as a "resource"
        File resFile = tmpFolder.newFile("hello.txt");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(resFile), "UTF-8")) {
            w.write("Hello World!\nSecond line.");
        }

        // Build a ClassLoader that points to the temporary folder
        URLClassLoader cl = new URLClassLoader(new URL[] { tmpFolder.getRoot().toURI().toURL() });

        FileUtil util = new FileUtil(new DummyContext());
        String content = util.resourceAsString(cl, "hello.txt");
        assertNotNull(content);
        assertEquals("Hello World!\nSecond line.", content);
    }

    @Test
    public void resourceAsString_missingResourceReturnsNull() throws Exception {
        URLClassLoader cl = new URLClassLoader(new URL[] { tmpFolder.getRoot().toURI().toURL() });
        FileUtil util = new FileUtil(new DummyContext());
        String result = util.resourceAsString(cl, "nonexistent.txt");
        assertNull(result);
    }

    // -------------------------------------------------------------------------
    // copy
    // -------------------------------------------------------------------------

    @Test
    public void copy_copiesFileContentSuccessfully() throws Exception {
        // source file with known content
        File src = tmpFolder.newFile("src.txt");
        String payload = "The quick brown fox jumps over the lazy dog.";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(src), "UTF-8")) {
            w.write(payload);
        }

        File dest = new File(tmpFolder.getRoot(), "dest.txt");

        FileUtil util = new FileUtil(new DummyContext());
        util.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // Verify destination content matches source
        assertTrue(dest.exists());
        String copied;
        try (Reader r = new InputStreamReader(new FileInputStream(dest), "UTF-8")) {
            char[] buf = new char[1024];
            int len = r.read(buf);
            copied = new String(buf, 0, len);
        }
        assertEquals(payload, copied);
    }

    @Test(expected = RolloverFailure.class)
    public void copy_whenSourceDoesNotExist_throwsRolloverFailure() throws Exception {
        File src = new File(tmpFolder.getRoot(), "doesNotExist.txt");
        File dest = tmpFolder.newFile("dest.txt");

        FileUtil util = new FileUtil(new DummyContext());
        util.copy(src.getAbsolutePath(), dest.getAbsolutePath());
    }

    @Test
    public void copy_whenDestinationCannotBeCreated_throwsRolloverFailure() throws Exception {
        // Create a source file with some data
        File src = tmpFolder.newFile("src2.txt");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(src), "UTF-8")) {
            w.write("data");
        }

        // Create a directory and make it read‑only so that a file cannot be created inside it
        File readOnlyDir = tmpFolder.newFolder("readonly");
        assertTrue(readOnlyDir.setWritable(false));

        File dest = new File(readOnlyDir, "cannotCreate.txt");

        FileUtil util = new FileUtil(new DummyContext());
        try {
            util.copy(src.getAbsolutePath(), dest.getAbsolutePath());
            fail("Expected RolloverFailure to be thrown");
        } catch (RolloverFailure e) {
            // Expected – verify that the message contains source and destination paths
            assertTrue(e.getMessage().contains(src.getAbsolutePath()));
            assertTrue(e.getMessage().contains(dest.getAbsolutePath()));
        } finally {
            // Restore write permission so the temporary folder can be cleaned up
            readOnlyDir.setWritable(true);
        }
    }
}
