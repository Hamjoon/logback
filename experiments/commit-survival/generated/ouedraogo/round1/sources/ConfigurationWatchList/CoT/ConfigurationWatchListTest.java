package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;
    private File tempFile1;
    private File tempFile2;

    /*** -----------------------------------------------------------------
     *  List of public methods (including signatures) in ConfigurationWatchList
     *  -----------------------------------------------------------------
     *  public ConfigurationWatchList buildClone()
     *  public void clear()
     *  public void setMainURL(URL mainURL)
     *  public void addToWatchList(URL url)
     *  public URL getMainURL()
     *  public List<File> getCopyOfFileWatchList()
     *  public boolean changeDetected()
     *  (package‑private) File convertToFile(URL url)
     *  ----------------------------------------------------------------- ***/

    @Before
    public void setUp() throws IOException {
        watchList = new ConfigurationWatchList();
        tempFile1 = File.createTempFile("watchlist-test1", ".tmp");
        tempFile2 = File.createTempFile("watchlist-test2", ".tmp");
        // Ensure the files exist and have a known lastModified timestamp
        tempFile1.deleteOnExit();
        tempFile2.deleteOnExit();
    }

    @After
    public void tearDown() {
        watchList.clear();
        // Cleanup is handled by deleteOnExit()
    }

    /*** ------------------- Basic functionality tests ------------------- ***/

    @Test
    public void testSetMainURL_Null() {
        watchList.setMainURL(null);
        assertNull("mainURL should be null after setting null", watchList.getMainURL());
        assertTrue("watch list should be empty when mainURL is null",
                watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testSetMainURL_FileURL() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        watchList.setMainURL(fileUrl);

        assertEquals("mainURL should be the one we set", fileUrl, watchList.getMainURL());

        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals("watch list should contain exactly one file", 1, list.size());
        assertEquals("watch list should contain the file represented by the URL",
                tempFile1.getAbsoluteFile(), list.get(0).getAbsoluteFile());
    }

    @Test
    public void testAddToWatchList_FileURL() throws Exception {
        URL fileUrl = tempFile2.toURI().toURL();
        watchList.addToWatchList(fileUrl);

        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFile2.getAbsoluteFile(), list.get(0).getAbsoluteFile());
    }

    @Test
    public void testAddToWatchList_NonFileURL() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.addToWatchList(httpUrl);

        assertTrue("Non‑file URLs must be ignored, watch list should stay empty",
                watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testChangeDetected_NoChange() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        watchList.addToWatchList(fileUrl);

        assertFalse("Immediately after adding, no change should be detected", watchList.changeDetected());
    }

    @Test
    public void testChangeDetected_AfterModification() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        watchList.addToWatchList(fileUrl);

        // Modify the file's last modified timestamp
        long newTime = System.currentTimeMillis() + 5000;
        assertTrue("Failed to update file timestamp", tempFile1.setLastModified(newTime));

        assertTrue("After modifying the file, changeDetected should return true", watchList.changeDetected());
    }

    @Test
    public void testClear() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        watchList.setMainURL(fileUrl);
        watchList.addToWatchList(tempFile2.toURI().toURL());

        watchList.clear();

        assertNull("mainURL must be null after clear()", watchList.getMainURL());
        assertTrue("fileWatchList must be empty after clear()", watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testBuildClone_DeepCopy() throws Exception {
        // Populate original watch list
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        ConfigurationWatchList clone = watchList.buildClone();

        // Verify clone has same content initially
        assertEquals("Clone should have same mainURL", watchList.getMainURL(), clone.getMainURL());
        assertEquals("Clone should have same number of watched files",
                watchList.getCopyOfFileWatchList().size(),
                clone.getCopyOfFileWatchList().size());

        // Modify original after cloning
        File tempFile3 = File.createTempFile("watchlist-test3", ".tmp");
        tempFile3.deleteOnExit();
        watchList.addToWatchList(tempFile3.toURI().toURL());

        // Clone must remain unchanged
        assertEquals("Clone's watch list size must stay unchanged after original is modified",
                2, clone.getCopyOfFileWatchList().size());
        assertEquals("Clone's mainURL must stay unchanged after original is modified",
                tempFile1.toURI().toURL(), clone.getMainURL());
    }

    /*** ------------------- Edge‑case & exception tests ------------------- ***/

    @Test
    public void testSetMainURL_NonFileProtocol_IgnoresURL() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.setMainURL(httpUrl);

        assertEquals("mainURL should be stored even if not a file protocol",
                httpUrl, watchList.getMainURL());
        // However, it must not be added to the file watch list
        assertTrue("Non‑file mainURL must not be added to watch list",
                watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testConvertToFile_UnsupportedProtocolReturnsNull() throws Exception {
        // convertToFile is package‑private, so we can call it directly from the test class
        URL httpUrl = new URL("http://example.com/config.xml");
        File result = watchList.convertToFile(httpUrl);
        assertNull("convertToFile should return null for non‑file URLs", result);
    }

    @Test
    public void testChangeDetected_MultipleFilesMixedChanges() throws Exception {
        // Add two files
        watchList.addToWatchList(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        // No change yet
        assertFalse(watchList.changeDetected());

        // Change one file
        long newTime = System.currentTimeMillis() + 10000;
        assertTrue(tempFile2.setLastModified(newTime));

        assertTrue("changeDetected must be true when any watched file changes", watchList.changeDetected());
    }

    @Test
    public void testAddToWatchList_DuplicateFile() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        watchList.addToWatchList(fileUrl); // duplicate

        List<File> list = watchList.getCopyOfFileWatchList();
        // The implementation does not deduplicate, so size should be 2
        assertEquals("Duplicate adds are allowed; size should reflect both entries", 2, list.size());
    }

    @Test
    public void testBuildClone_IndependenceOfInternalLists() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());
        ConfigurationWatchList clone = watchList.buildClone();

        // Clear original and ensure clone is unaffected
        watchList.clear();

        assertNotNull("Clone's mainURL should stay null (was never set)", clone.getMainURL());
        assertEquals("Clone should still contain the file after original cleared",
                1, clone.getCopyOfFileWatchList().size());
    }
}
