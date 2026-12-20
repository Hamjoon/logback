package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.MD5Util;
import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;
    private File tempFile;
    private File tempPropFile;

    @Before
    public void setUp() throws IOException {
        watchList = new ConfigurationWatchList();
        // regular temporary file (no .properties suffix)
        tempFile = File.createTempFile("watchlist-test", ".txt");
        tempFile.deleteOnExit();

        // temporary .properties file
        tempPropFile = File.createTempFile("watchlist-test", ".properties");
        tempPropFile.deleteOnExit();

        // write something so the file actually exists on disk
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("initial");
        }
        try (FileWriter fw = new FileWriter(tempPropFile)) {
            fw.write("prop");
        }
    }

    @After
    public void tearDown() {
        watchList.clear();
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempPropFile != null && tempPropFile.exists()) {
            tempPropFile.delete();
        }
    }

    /* --------------------------------------------------------------------- *
     *  Public method extraction (for reference – not part of the test code) *
     * --------------------------------------------------------------------- *
     * public ConfigurationWatchList buildClone()
     * public void clear()
     * public void setMainURL(URL mainURL)
     * public boolean watchPredicateFulfilled()
     * public void addToWatchList(URL url)
     * public URL getMainURL()
     * public List<File> getCopyOfFileWatchList()
     * public boolean emptyWatchLists()
     * public File changeDetected()
     * public File changeDetectedInFile()
     * public URL changeDetectedInURL()
     * public boolean hasAtLeastOneWatchableFile()
     * public static boolean isWatchableProtocol(URL url)
     * public static boolean isWatchableProtocol(String protocolStr)
     * public String getUrlWatchListAsStr()
     * public String getFileWatchListAsStr()
     */

    /* --------------------------- buildClone --------------------------- */

    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        URL fileUrl = tempFile.toURI().toURL();
        watchList.setMainURL(fileUrl);               // adds file to watch list
        watchList.addToWatchList(new URL("http://example.com")); // adds http URL

        ConfigurationWatchList clone = watchList.buildClone();

        // Verify mainURL is the same instance (shallow copy is expected)
        assertSame(watchList.getMainURL(), clone.getMainURL());

        // Verify that the internal lists are independent objects
        assertNotSame(watchList.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());
        assertEquals(watchList.getCopyOfFileWatchList().size(),
                     clone.getCopyOfFileWatchList().size());

        // Mutate original and ensure clone does not change
        watchList.clear();
        assertTrue(watchList.emptyWatchLists());
        assertFalse(clone.emptyWatchLists()); // clone should still contain the entries
    }

    /* ------------------------------ clear ----------------------------- */

    @Test
    public void testClearResetsAllState() throws Exception {
        watchList.setMainURL(tempFile.toURI().toURL());
        watchList.addToWatchList(new URL("https://example.org"));
        assertFalse(watchList.emptyWatchLists());

        watchList.clear();
        assertNull(watchList.getMainURL());
        assertTrue(watchList.emptyWatchLists());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /* ---------------------------- setMainURL -------------------------- */

    @Test
    public void testSetMainURLAddsFileWhenNotNull() throws Exception {
        URL fileUrl = tempFile.toURI().toURL();
        watchList.setMainURL(fileUrl);
        assertEquals(fileUrl, watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().contains(tempFile));
    }

    @Test
    public void testSetMainURLAcceptsNull() {
        watchList.setMainURL(null);
        assertNull(watchList.getMainURL());
        // No exception and no file added
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /* -------------------------- watchPredicateFulfilled -------------------------- */

    @Test
    public void testWatchPredicateFulfilledWhenMainURLAndFileListPresent() throws Exception {
        watchList.setMainURL(tempFile.toURI().toURL());
        // file already added by setMainURL
        assertTrue(watchList.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateFulfilledWhenUrlListContainsProperties() throws Exception {
        // add a .properties URL (file protocol)
        watchList.addToWatchList(tempPropFile.toURI().toURL());
        assertTrue(watchList.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateFulfilledWhenFileListContainsProperties() throws Exception {
        // add a .properties file via setMainURL (null mainURL, then add manually)
        watchList.addToWatchList(tempPropFile.toURI().toURL());
        assertTrue(watchList.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateNotFulfilledWhenNoCriteriaMet() throws Exception {
        // only a plain file without .properties and no mainURL
        watchList.addToWatchList(tempFile.toURI().toURL());
        assertFalse(watchList.watchPredicateFulfilled());
    }

    /* --------------------------- addToWatchList --------------------------- */

    @Test
    public void testAddToWatchListFileProtocolAddsFile() throws Exception {
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        assertTrue(watchList.getCopyOfFileWatchList().contains(tempFile));
    }

    @Test
    public void testAddToWatchListHttpProtocolAddsUrl() throws Exception {
        URL httpUrl = new URL("http://example.com");
        watchList.addToWatchList(httpUrl);
        assertEquals(httpUrl.toString(), watchList.getUrlWatchListAsStr());
    }

    @Test
    public void testAddToWatchListUnsupportedProtocolIsIgnored() throws Exception {
        URL ftpUrl = new URL("ftp://example.com/resource");
        watchList.addToWatchList(ftpUrl);
        assertTrue(watchList.getUrlWatchListAsStr().isEmpty());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /* ---------------------------- getMainURL ---------------------------- */

    @Test
    public void testGetMainURLReturnsPreviouslySetUrl() throws Exception {
        URL url = tempFile.toURI().toURL();
        watchList.setMainURL(url);
        assertEquals(url, watchList.getMainURL());
    }

    /* --------------------- getCopyOfFileWatchList --------------------- */

    @Test
    public void testGetCopyOfFileWatchListIsIndependent() throws Exception {
        watchList.addToWatchList(tempFile.toURI().toURL());
        List<File> copy = watchList.getCopyOfFileWatchList();
        assertTrue(copy.contains(tempFile));
        // Mutate the copy – should not affect internal list
        copy.clear();
        assertFalse(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /* --------------------------- emptyWatchLists -------------------------- */

    @Test
    public void testEmptyWatchListsWhenBothListsEmpty() {
        assertTrue(watchList.emptyWatchLists());
    }

    @Test
    public void testEmptyWatchListsWhenFileListNotEmpty() throws Exception {
        watchList.addToWatchList(tempFile.toURI().toURL());
        assertFalse(watchList.emptyWatchLists());
    }

    @Test
    public void testEmptyWatchListsWhenUrlListNotEmpty() throws Exception {
        watchList.addToWatchList(new URL("http://example.com"));
        assertFalse(watchList.emptyWatchLists());
    }

    /* -------------------------- changeDetected (deprecated) -------------------------- */

    @Test
    public void testChangeDetectedDelegatesToChangeDetectedInFile() throws Exception {
        // No change yet
        assertNull(watchList.changeDetected());

        // Modify the file after it has been added
        watchList.addToWatchList(tempFile.toURI().toURL());
        long originalLastMod = tempFile.lastModified();
        // Force a modification
        Thread.sleep(10);
        try (FileWriter fw = new FileWriter(tempFile, true)) {
            fw.append("more");
        }
        assertNotEquals(originalLastMod, tempFile.lastModified());

        File changed = watchList.changeDetected();
        assertNotNull(changed);
        assertEquals(tempFile.getAbsolutePath(), changed.getAbsolutePath());
    }

    /* ----------------------- changeDetectedInFile ----------------------- */

    @Test
    public void testChangeDetectedInFileReturnsNullWhenNoChange() throws Exception {
        watchList.addToWatchList(tempFile.toURI().toURL());
        assertNull(watchList.changeDetectedInFile());
    }

    @Test
    public void testChangeDetectedInFileDetectsModification() throws Exception {
        watchList.addToWatchList(tempFile.toURI().toURL());

        // Change the file after it has been recorded
        Thread.sleep(10);
        try (FileWriter fw = new FileWriter(tempFile, true)) {
            fw.append("changed");
        }

        File changed = watchList.changeDetectedInFile();
        assertNotNull(changed);
        assertEquals(tempFile.getAbsolutePath(), changed.getAbsolutePath());

        // Subsequent call should now return null because internal timestamp was updated
        assertNull(watchList.changeDetectedInFile());
    }

    /* ------------------------ changeDetectedInURL (limited) ------------------------ */

    @Test
    public void testChangeDetectedInURLReturnsNullWhenUrlListEmpty() {
        assertNull(watchList.changeDetectedInURL());
    }

    /* -------------------------- hasAtLeastOneWatchableFile -------------------------- */

    @Test
    public void testHasAtLeastOneWatchableFileWhenEmpty() {
        assertFalse(watchList.hasAtLeastOneWatchableFile());
    }

    @Test
    public void testHasAtLeastOneWatchableFileWhenFileAdded() throws Exception {
        watchList.addToWatchList(tempFile.toURI().toURL());
        assertTrue(watchList.hasAtLeastOneWatchableFile());
    }

    /* -------------------------- isWatchableProtocol -------------------------- */

    @Test
    public void testIsWatchableProtocolWithUrl() throws Exception {
        assertTrue(ConfigurationWatchList.isWatchableProtocol(new URL("file:///tmp/config.xml")));
        assertTrue(ConfigurationWatchList.isWatchableProtocol(new URL("http://example.com")));
        assertTrue(ConfigurationWatchList.isWatchableProtocol(new URL("https://example.com")));
        assertFalse(ConfigurationWatchList.isWatchableProtocol(new URL("ftp://example.com")));
        assertFalse(ConfigurationWatchList.isWatchableProtocol((URL) null));
    }

    @Test
    public void testIsWatchableProtocolWithString() {
        assertTrue(ConfigurationWatchList.isWatchableProtocol("file"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("FILE")); // case‑insensitive
        assertTrue(ConfigurationWatchList.isWatchableProtocol("http"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("https"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("ftp"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol(null));
    }

    /* -------------------------- getUrlWatchListAsStr -------------------------- */

    @Test
    public void testGetUrlWatchListAsStrFormatting() throws Exception {
        URL url1 = new URL("http://example.com/a");
        URL url2 = new URL("https://example.com/b");
        watchList.addToWatchList(url1);
        watchList.addToWatchList(url2);
        String result = watchList.getUrlWatchListAsStr();
        assertTrue(result.contains(url1.toString()));
        assertTrue(result.contains(url2.toString()));
        assertTrue(result.contains(", ")); // ensure comma‑separated format
    }

    /* -------------------------- getFileWatchListAsStr -------------------------- */

    @Test
    public void testGetFileWatchListAsStrFormatting() throws Exception {
        watchList.addToWatchList(tempFile.toURI().toURL());
        watchList.addToWatchList(tempPropFile.toURI().toURL());

        String result = watchList.getFileWatchListAsStr();
        assertTrue(result.contains(tempFile.getPath()));
        assertTrue(result.contains(tempPropFile.getPath()));
        assertTrue(result.contains(", "));
    }

    /* -------------------------- Helper methods -------------------------- */

    /**
     * Utility to pause a little to ensure the file system registers a new
     * modification timestamp (some filesystems have coarse granularity).
     */
    private void pauseForFileSystem() {
        try {
            Thread.sleep(20);
        } catch (InterruptedException ignored) {
        }
    }
}
