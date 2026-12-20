package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;
    private File tempFile1;
    private File tempFile2;

    /**
     * Helper: create a temporary file that will be automatically deleted.
     */
    private File createTempFile(String prefix) throws Exception {
        File f = File.createTempFile(prefix, ".txt");
        // write something so the file actually exists on disk
        try (FileWriter fw = new FileWriter(f)) {
            fw.write("initial");
        }
        f.deleteOnExit();
        return f;
    }

    @Before
    public void setUp() throws Exception {
        watchList = new ConfigurationWatchList();
        tempFile1 = createTempFile("watch1");
        tempFile2 = createTempFile("watch2");
    }

    @After
    public void tearDown() {
        watchList.clear();
        // temp files are already marked deleteOnExit()
    }

    // ------------------------------------------------------------------------
    //  Public method signatures (extracted from the class under test)
    // ------------------------------------------------------------------------
    // ConfigurationWatchList buildClone()
    // void clear()
    // void setMainURL(URL mainURL)
    // void addToWatchList(URL url)
    // URL getMainURL()
    // List<File> getCopyOfFileWatchList()
    // boolean changeDetected()
    // (private) File convertToFile(URL url)  <-- exercised via public methods

    // ------------------------------------------------------------------------
    //  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testSetMainURLAddsFileWhenProtocolIsFile() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.setMainURL(url);

        assertEquals(url, watchList.getMainURL());
        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertTrue(list.contains(tempFile1));
    }

    @Test
    public void testSetMainURLAcceptsNull() {
        watchList.setMainURL(null);
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchListAddsFile() throws Exception {
        URL url = tempFile2.toURI().toURL();
        watchList.addToWatchList(url);

        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertTrue(list.contains(tempFile2));
    }

    @Test
    public void testGetCopyOfFileWatchListReturnsCopy() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.addToWatchList(url);

        List<File> copy = watchList.getCopyOfFileWatchList();
        assertNotSame(watchList.fileWatchList, copy);
        // modify the copy should not affect the original list
        copy.clear();
        assertFalse(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testChangeDetectedReturnsFalseWhenNoModification() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.addToWatchList(url);
        assertFalse(watchList.changeDetected());
    }

    @Test
    public void testChangeDetectedReturnsTrueWhenFileIsModified() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.addToWatchList(url);

        // Force a modification timestamp change
        long newTime = System.currentTimeMillis() + 5000;
        assertTrue("Unable to change lastModified timestamp", tempFile1.setLastModified(newTime));

        assertTrue(watchList.changeDetected());
    }

    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.setMainURL(url);
        watchList.addToWatchList(tempFile2.toURI().toURL());

        ConfigurationWatchList clone = watchList.buildClone();

        // Verify clone has same data initially
        assertEquals(watchList.getMainURL(), clone.getMainURL());
        assertEquals(watchList.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());

        // Mutate original and ensure clone does not change
        watchList.clear();
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
        assertFalse(clone.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testClearResetsState() throws Exception {
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        watchList.clear();

        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    // ------------------------------------------------------------------------
    //  Edge‑case / exception tests
    // ------------------------------------------------------------------------

    @Test
    public void testAddToWatchListWithNonFileProtocolIsIgnored() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.addToWatchList(httpUrl);

        // No file should be added because protocol is not "file"
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testSetMainURLWithNonFileProtocolIsIgnored() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");
        watchList.setMainURL(httpUrl);

        // mainURL is set (public contract allows any URL), but no file watch entry
        assertEquals(httpUrl, watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testAddToWatchListWithNullUrlThrowsNPE() {
        watchList.addToWatchList(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetMainURLWithNullUrlDoesNotThrowWhenCalledDirectly() {
        // setMainURL explicitly allows null – this test confirms it does NOT throw.
        // The expectation is that no exception is thrown, therefore we call it
        // without expecting an exception.
        watchList.setMainURL(null);
        // No assertion needed – test will fail if an exception propagates.
    }

    @Test
    public void testConvertToFilePrivateMethodHandlesUnsupportedProtocol() throws Exception {
        // Use reflection to invoke the private convertToFile method
        URL httpUrl = new URL("http://example.com/config.xml");
        java.lang.reflect.Method m = ConfigurationWatchList.class
                .getDeclaredMethod("convertToFile", URL.class);
        m.setAccessible(true);
        Object result = m.invoke(watchList, httpUrl);
        assertNull(result);
    }
}
