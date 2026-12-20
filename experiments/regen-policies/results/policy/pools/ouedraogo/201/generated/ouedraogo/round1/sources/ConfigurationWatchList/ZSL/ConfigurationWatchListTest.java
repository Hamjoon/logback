package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.MD5Util;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;
    private File tempFile1;
    private File tempFile2;
    private File tempPropertiesFile;

    @Before
    public void setUp() throws Exception {
        watchList = new ConfigurationWatchList();

        // create temporary files
        tempFile1 = File.createTempFile("watchlistTest1", ".xml");
        tempFile2 = File.createTempFile("watchlistTest2", ".xml");
        tempPropertiesFile = File.createTempFile("watchlistProps", CoreConstants.PROPERTIES_FILE_EXTENSION);

        // ensure they are deleted on exit
        tempFile1.deleteOnExit();
        tempFile2.deleteOnExit();
        tempPropertiesFile.deleteOnExit();

        // write some content so that files are not empty (helps MD5)
        try (FileWriter fw = new FileWriter(tempFile1)) {
            fw.write("<configuration>test1</configuration>");
        }
        try (FileWriter fw = new FileWriter(tempFile2)) {
            fw.write("<configuration>test2</configuration>");
        }
        try (FileWriter fw = new FileWriter(tempPropertiesFile)) {
            fw.write("propKey=propValue");
        }
    }

    @After
    public void tearDown() {
        watchList.clear();
    }

    /** Helper to read a private field via reflection. */
    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /** Helper to set a private field via reflection. */
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testSetMainURLAddsFileToWatch() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        watchList.setMainURL(fileUrl);

        // mainURL should be stored
        assertEquals(fileUrl, watchList.getMainURL());

        // fileWatchList must contain the converted file
        List<File> files = watchList.getCopyOfFileWatchList();
        assertEquals(1, files.size());
        assertEquals(tempFile1.getAbsolutePath(), files.get(0).getAbsolutePath());

        // lastModifiedList should have been populated
        List<Long> lm = getPrivateField(watchList, "lastModifiedList");
        assertEquals(1, lm.size());
        assertEquals(tempFile1.lastModified(), lm.get(0).longValue());
    }

    @Test
    public void testAddToWatchListFileAndHttp() throws Exception {
        // file URL
        URL fileUrl = tempFile2.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        List<File> files = watchList.getCopyOfFileWatchList();
        assertEquals(1, files.size());
        assertEquals(tempFile2.getAbsolutePath(), files.get(0).getAbsolutePath());

        // http URL (no network call, just list population)
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.addToWatchList(httpUrl);

        List<URL> urlList = getPrivateField(watchList, "urlWatchList");
        assertEquals(1, urlList.size());
        assertEquals(httpUrl, urlList.get(0));

        List<byte[]> hashList = getPrivateField(watchList, "lastHashList");
        assertEquals(1, hashList.size());
        assertArrayEquals(ConfigurationWatchList.BUF_ZERO, hashList.get(0));
    }

    @Test
    public void testWatchPredicateFulfilledVariousScenarios() throws Exception {
        // 1. No main URL and empty lists => false
        assertFalse(watchList.watchPredicateFulfilled());

        // 2. Main URL present and file list non‑empty => true
        watchList.setMainURL(tempFile1.toURI().toURL());
        assertTrue(watchList.watchPredicateFulfilled());

        watchList.clear();

        // 3. URL list contains a .properties URL => true
        URL propsUrl = tempPropertiesFile.toURI().toURL();
        watchList.addToWatchList(propsUrl);
        assertTrue(watchList.watchPredicateFulfilled());

        watchList.clear();

        // 4. File list contains a .properties file => true
        watchList.addToWatchList(tempPropertiesFile.toURI().toURL());
        assertTrue(watchList.watchPredicateFulfilled());

        watchList.clear();

        // 5. None of the above => false
        watchList.addToWatchList(tempFile1.toURI().toURL());
        assertFalse(watchList.watchPredicateFulfilled());
    }

    @Test
    public void testEmptyWatchLists() throws Exception {
        assertTrue(watchList.emptyWatchLists());

        watchList.addToWatchList(tempFile1.toURI().toURL());
        assertFalse(watchList.emptyWatchLists());

        watchList.clear();
        assertTrue(watchList.emptyWatchLists());

        watchList.addToWatchList(new URL("http://example.com/"));
        assertFalse(watchList.emptyWatchLists());
    }

    @Test
    public void testChangeDetectedInFile() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());

        // initially no change
        assertNull(watchList.changeDetectedInFile());

        // modify the file's last modified timestamp
        Thread.sleep(10); // ensure timestamp changes
        boolean touched = tempFile1.setLastModified(System.currentTimeMillis());
        assertTrue("Failed to change file timestamp", touched);

        File changed = watchList.changeDetectedInFile();
        assertNotNull(changed);
        assertEquals(tempFile1.getAbsolutePath(), changed.getAbsolutePath());

        // subsequent call should return null because the internal list was updated
        assertNull(watchList.changeDetectedInFile());
    }

    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());
        watchList.addToWatchList(new URL("http://example.com/config.xml"));

        ConfigurationWatchList clone = watchList.buildClone();

        // main URL should be the same instance (as per implementation)
        assertEquals(watchList.getMainURL(), clone.getMainURL());

        // file list must be equal but not the same reference
        List<File> originalFiles = watchList.getCopyOfFileWatchList();
        List<File> cloneFiles = clone.getCopyOfFileWatchList();
        assertEquals(originalFiles, cloneFiles);
        assertNotSame(originalFiles, cloneFiles);

        // internal lists must be independent
        List<File> originalInternal = getPrivateField(watchList, "fileWatchList");
        List<File> cloneInternal = getPrivateField(clone, "fileWatchList");
        assertEquals(originalInternal, cloneInternal);
        assertNotSame(originalInternal, cloneInternal);

        // modify original and ensure clone is unaffected
        watchList.clear();
        assertTrue(watchList.emptyWatchLists());
        assertFalse(clone.emptyWatchLists());
    }

    @Test
    public void testHasAtLeastOneWatchableFile() throws Exception {
        assertFalse(watchList.hasAtLeastOneWatchableFile());
        watchList.addToWatchList(tempFile1.toURI().toURL());
        assertTrue(watchList.hasAtLeastOneWatchableFile());
    }

    @Test
    public void testIsWatchableProtocolStatic() throws Exception {
        assertTrue(ConfigurationWatchList.isWatchableProtocol("file"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("FILE"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("http"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("https"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("ftp"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol((String) null));

        URL fileUrl = tempFile1.toURI().toURL();
        URL httpUrl = new URL("http://example.com/");
        URL nullUrl = null;

        assertTrue(ConfigurationWatchList.isWatchableProtocol(fileUrl));
        assertTrue(ConfigurationWatchList.isWatchableProtocol(httpUrl));
        assertFalse(ConfigurationWatchList.isWatchableProtocol(nullUrl));
    }

    @Test
    public void testGetUrlAndFileWatchListAsString() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.addToWatchList(fileUrl);
        watchList.addToWatchList(httpUrl);

        String fileStr = watchList.getFileWatchListAsStr();
        assertTrue(fileStr.contains(tempFile1.getPath()));

        String urlStr = watchList.getUrlWatchListAsStr();
        assertTrue(urlStr.contains(httpUrl.toString()));
    }

    @Test
    public void testComputeHashViaReflection() throws Exception {
        // Use reflection to invoke the private computeHash method
        java.lang.reflect.Method m = ConfigurationWatchList.class.getDeclaredMethod("computeHash", String.class);
        m.setAccessible(true);

        // Normal non‑empty string
        byte[] hash1 = (byte[]) m.invoke(watchList, "some content");
        assertNotNull(hash1);
        assertEquals(16, hash1.length); // MD5 produces 16 bytes

        // Empty string should return null
        byte[] hash2 = (byte[]) m.invoke(watchList, "");
        assertNull(hash2);

        // Null input should return null
        byte[] hash3 = (byte[]) m.invoke(watchList, (Object) null);
        assertNull(hash3);
    }

    @Test
    public void testChangeDetectedInURLWhenListIsEmpty() throws Exception {
        // No URLs added – method should simply return null without attempting network I/O
        assertNull(watchList.changeDetectedInURL());
    }
}
