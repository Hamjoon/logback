package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.MD5Util;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;

    @Before
    public void setUp() {
        watchList = new ConfigurationWatchList();
    }

    @After
    public void tearDown() {
        watchList.clear();
    }

    /** Helper to create a temporary file with given name suffix. */
    private File createTempFile(String prefix, String suffix) throws IOException {
        File tmp = File.createTempFile(prefix, suffix);
        tmp.deleteOnExit();
        // write something so the file actually exists on disk
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write("initial");
        }
        return tmp;
    }

    @Test
    public void testSetMainURLAddsFileAndSetsMainURL() throws Exception {
        File tmp = createTempFile("config", ".xml");
        URL fileUrl = tmp.toURI().toURL();

        watchList.setMainURL(fileUrl);

        assertEquals(fileUrl, watchList.getMainURL());
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(1, copy.size());
        assertEquals(tmp.getAbsolutePath(), copy.get(0).getAbsolutePath());
    }

    @Test
    public void testSetMainURLWithNullDoesNotThrow() {
        watchList.setMainURL(null);
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchListFileAndHttp() throws Exception {
        // file URL
        File tmp = createTempFile("filewatch", ".txt");
        URL fileUrl = tmp.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        assertEquals(1, watchList.getCopyOfFileWatchList().size());

        // http URL (no network call yet)
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.addToWatchList(httpUrl);
        assertEquals(1, watchList.getUrlWatchListAsStr().split(",").length);
        assertTrue(watchList.getUrlWatchListAsStr().contains(httpUrl.toString()));
    }

    @Test
    public void testWatchPredicateFulfilledVariousScenarios() throws Exception {
        // 1) mainURL non‑null and file list non‑empty → true
        File tmp = createTempFile("main", ".xml");
        watchList.setMainURL(tmp.toURI().toURL());
        assertTrue(watchList.watchPredicateFulfilled());

        // 2) URL list contains a *.properties file → true
        watchList.clear();
        URL propsUrl = new URL("http://example.com/app.properties");
        watchList.addToWatchList(propsUrl);
        assertTrue(watchList.watchPredicateFulfilled());

        // 3) File list contains a *.properties file → true
        watchList.clear();
        File propsFile = createTempFile("config", ".properties");
        watchList.addToWatchList(propsFile.toURI().toURL());
        assertTrue(watchList.watchPredicateFulfilled());

        // 4) No main URL, no .properties → false
        watchList.clear();
        URL otherUrl = new URL("http://example.com/app.xml");
        watchList.addToWatchList(otherUrl);
        assertFalse(watchList.watchPredicateFulfilled());
    }

    @Test
    public void testEmptyWatchListsAfterClearAndWhenNotEmpty() throws Exception {
        assertTrue(watchList.emptyWatchLists());

        File tmp = createTempFile("some", ".txt");
        watchList.addToWatchList(tmp.toURI().toURL());
        assertFalse(watchList.emptyWatchLists());

        watchList.clear();
        assertTrue(watchList.emptyWatchLists());
    }

    @Test
    public void testChangeDetectedInFileDetectsModification() throws Exception {
        File tmp = createTempFile("detect", ".txt");
        watchList.addToWatchList(tmp.toURI().toURL());

        // first call – no change yet
        assertNull(watchList.changeDetectedInFile());

        // ensure file timestamp changes
        Thread.sleep(1100);
        try (FileWriter fw = new FileWriter(tmp, true)) {
            fw.write("more data");
        }

        File changed = watchList.changeDetectedInFile();
        assertNotNull(changed);
        assertEquals(tmp.getAbsolutePath(), changed.getAbsolutePath());

        // subsequent call – now up‑to‑date
        assertNull(watchList.changeDetectedInFile());
    }

    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        File tmp1 = createTempFile("orig1", ".xml");
        File tmp2 = createTempFile("orig2", ".properties");
        watchList.setMainURL(tmp1.toURI().toURL());
        watchList.addToWatchList(tmp2.toURI().toURL());

        ConfigurationWatchList clone = watchList.buildClone();

        // same content initially
        assertEquals(watchList.getMainURL(), clone.getMainURL());
        assertEquals(watchList.getCopyOfFileWatchList().size(), clone.getCopyOfFileWatchList().size());

        // modify original – clone should stay unchanged
        watchList.clear();
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());

        assertNotNull(clone.getMainURL());
        assertEquals(2, clone.getCopyOfFileWatchList().size());
    }

    @Test
    public void testHasAtLeastOneWatchableFile() throws Exception {
        assertFalse(watchList.hasAtLeastOneWatchableFile());

        File tmp = createTempFile("one", ".xml");
        watchList.addToWatchList(tmp.toURI().toURL());
        assertTrue(watchList.hasAtLeastOneWatchableFile());
    }

    @Test
    public void testIsWatchableProtocolStaticMethod() throws Exception {
        assertTrue(ConfigurationWatchList.isWatchableProtocol("file"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("FILE")); // case‑insensitive
        assertTrue(ConfigurationWatchList.isWatchableProtocol("http"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("https"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("ftp"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol(null));

        URL fileUrl = new File("dummy.txt").toURI().toURL();
        assertTrue(ConfigurationWatchList.isWatchableProtocol(fileUrl));

        URL httpUrl = new URL("http://example.com");
        assertTrue(ConfigurationWatchList.isWatchableProtocol(httpUrl));

        URL ftpUrl = new URL("ftp://example.com");
        assertFalse(ConfigurationWatchList.isWatchableProtocol(ftpUrl));
    }

    @Test
    public void testGetUrlAndFileWatchListAsStringFormatting() throws Exception {
        URL httpUrl = new URL("http://example.com/a.xml");
        URL httpsUrl = new URL("https://example.com/b.properties");
        watchList.addToWatchList(httpUrl);
        watchList.addToWatchList(httpsUrl);

        String urlStr = watchList.getUrlWatchListAsStr();
        assertTrue(urlStr.contains(httpUrl.toString()));
        assertTrue(urlStr.contains(httpsUrl.toString()));
        assertTrue(urlStr.contains(", ")); // separator

        File f1 = createTempFile("file1", ".txt");
        File f2 = createTempFile("file2", ".properties");
        watchList.addToWatchList(f1.toURI().toURL());
        watchList.addToWatchList(f2.toURI().toURL());

        String fileStr = watchList.getFileWatchListAsStr();
        assertTrue(fileStr.contains(f1.getPath()));
        assertTrue(fileStr.contains(f2.getPath()));
        assertTrue(fileStr.contains(", "));
    }

    @Test
    public void testGetCopyOfFileWatchListReturnsNewInstance() throws Exception {
        File tmp = createTempFile("copytest", ".xml");
        watchList.addToWatchList(tmp.toURI().toURL());

        List<File> copy1 = watchList.getCopyOfFileWatchList();
        List<File> copy2 = watchList.getCopyOfFileWatchList();

        assertNotSame(copy1, copy2);
        assertEquals(1, copy1.size());
        assertEquals(1, copy2.size());

        // modifying the returned list must not affect the internal list
        copy1.clear();
        assertEquals(1, watchList.getCopyOfFileWatchList().size());
    }
}
