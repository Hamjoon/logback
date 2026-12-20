package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.net.URLDecoder;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;
    private File tempFile1;
    private File tempFile2;
    private URL tempFile1Url;
    private URL tempFile2Url;

    @Before
    public void setUp() throws Exception {
        watchList = new ConfigurationWatchList();

        // create two temporary files that will be used in several tests
        tempFile1 = File.createTempFile("cwlTest1", ".txt");
        tempFile1.deleteOnExit();
        tempFile1Url = tempFile1.toURI().toURL();

        tempFile2 = File.createTempFile("cwlTest2", ".txt");
        tempFile2.deleteOnExit();
        tempFile2Url = tempFile2.toURI().toURL();

        // make sure the files have a known lastModified value
        tempFile1.setLastModified(System.currentTimeMillis());
        tempFile2.setLastModified(System.currentTimeMillis());
    }

    @After
    public void tearDown() {
        // clean up – the files are already marked deleteOnExit,
        // but we also delete them now to avoid side‑effects on other tests
        if (tempFile1 != null && tempFile1.exists()) {
            tempFile1.delete();
        }
        if (tempFile2 != null && tempFile2.exists()) {
            tempFile2.delete();
        }
    }

    // -------------------------------------------------------------------------
    //  Tests for setMainURL and addToWatchList (indirectly exercising
    //  convertToFile, fileWatchList and lastModifiedList)
    // -------------------------------------------------------------------------

    @Test
    public void testSetMainURL_WithFileUrl_AddsFileToWatchList() throws Exception {
        // pre‑condition
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());

        // act
        watchList.setMainURL(tempFile1Url);

        // verify mainURL is stored
        assertEquals(tempFile1Url, watchList.getMainURL());

        // verify that the file was added to the watch list and its lastModified
        // snapshot was stored
        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFile1.getAbsolutePath(), list.get(0).getAbsolutePath());

        // The internal lastModifiedList is not directly visible, but we can
        // infer its correctness via changeDetected()
        assertFalse("No changes should be detected immediately after adding", watchList.changeDetected());
    }

    @Test
    public void testSetMainURL_WithNull_DoesNotAddToWatchList() {
        watchList.setMainURL(null);
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchList_WithNonFileProtocol_IgnoresUrl() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.addToWatchList(httpUrl);

        // The method should have logged an info message and ignored the URL.
        // Since we cannot capture the log easily without mocks, we simply assert
        // that the watch list stays empty.
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchList_WithFileProtocol_AddsFile() throws Exception {
        watchList.addToWatchList(tempFile2Url);
        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFile2.getAbsolutePath(), list.get(0).getAbsolutePath());
    }

    // -------------------------------------------------------------------------
    //  Tests for convertToFile (package‑private method)
    // -------------------------------------------------------------------------

    @Test
    public void testConvertToFile_WithFileProtocol_ReturnsFile() throws Exception {
        File result = watchList.convertToFile(tempFile1Url);
        assertNotNull(result);
        assertEquals(tempFile1.getAbsolutePath(), result.getAbsolutePath());
    }

    @Test
    public void testConvertToFile_WithEncodedPath_DecodesCorrectly() throws Exception {
        // Create a file whose path contains a space (which will be encoded as %20)
        File spacedFile = File.createTempFile("cwl spaced", ".txt");
        spacedFile.deleteOnExit();
        String pathWithSpace = spacedFile.getAbsolutePath().replace(" ", "%20");
        URL encodedUrl = new URL("file", "", pathWithSpace);
        File result = watchList.convertToFile(encodedUrl);
        assertNotNull(result);
        assertEquals(spacedFile.getAbsolutePath(), result.getAbsolutePath());
    }

    @Test
    public void testConvertToFile_WithNonFileProtocol_ReturnsNull() throws Exception {
        URL httpUrl = new URL("http://example.com");
        File result = watchList.convertToFile(httpUrl);
        assertNull(result);
    }

    // -------------------------------------------------------------------------
    //  Tests for changeDetected()
    // -------------------------------------------------------------------------

    @Test
    public void testChangeDetected_NoChangeReturnsFalse() throws Exception {
        watchList.addToWatchList(tempFile1Url);
        assertFalse(watchList.changeDetected());
    }

    @Test
    public void testChangeDetected_AfterExternalModificationReturnsTrue() throws Exception {
        watchList.addToWatchList(tempFile1Url);
        assertFalse("Initially there should be no change", watchList.changeDetected());

        // Modify the file's lastModified timestamp
        long newTimestamp = System.currentTimeMillis() + 5000;
        boolean ok = tempFile1.setLastModified(newTimestamp);
        assertTrue("Failed to modify temp file timestamp", ok);

        assertTrue("Change should be detected after file modification", watchList.changeDetected());
    }

    // -------------------------------------------------------------------------
    //  Tests for buildClone()
    // -------------------------------------------------------------------------

    @Test
    public void testBuildClone_CopiesStateButIsIndependent() throws Exception {
        // Setup original watch list
        watchList.setMainURL(tempFile1Url);
        watchList.addToWatchList(tempFile2Url);

        ConfigurationWatchList clone = watchList.buildClone();

        // Verify that the clone has the same visible state
        assertEquals(watchList.getMainURL(), clone.getMainURL());

        List<File> originalFiles = watchList.getCopyOfFileWatchList();
        List<File> cloneFiles = clone.getCopyOfFileWatchList();
        assertEquals(originalFiles, cloneFiles);
        assertNotSame(originalFiles, cloneFiles); // ensure a new list instance

        // Mutate original and ensure clone does NOT change
        watchList.clear();
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());

        // Clone should retain its data
        assertEquals(tempFile1Url, clone.getMainURL());
        List<File> cloneFilesAfterOriginalClear = clone.getCopyOfFileWatchList();
        assertEquals(2, cloneFilesAfterOriginalClear.size());
    }

    // -------------------------------------------------------------------------
    //  Tests for clear()
    // -------------------------------------------------------------------------

    @Test
    public void testClear_EmptiesAllInternalState() throws Exception {
        watchList.setMainURL(tempFile1Url);
        watchList.addToWatchList(tempFile2Url);
        assertNotNull(watchList.getMainURL());
        assertEquals(2, watchList.getCopyOfFileWatchList().size());

        watchList.clear();

        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
        // changeDetected should be false because there are no files to check
        assertFalse(watchList.changeDetected());
    }
}
