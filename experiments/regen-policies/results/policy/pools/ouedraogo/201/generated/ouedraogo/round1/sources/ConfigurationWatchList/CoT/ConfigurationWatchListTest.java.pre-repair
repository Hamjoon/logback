package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.MD5Util;
import org.junit.Test;
import java.io.File;
import java.net.URL;
import java.util.List;
import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    /* -----------------------------------------------------------
     *  Basic “happy‑path” tests
     * ----------------------------------------------------------- */

    @Test
    public void testBuildCloneCopiesState() throws Exception {
        ConfigurationWatchList orig = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        orig.setMainURL(fileUrl);
        orig.addToWatchList(fileUrl);               // adds as file watch
        ConfigurationWatchList clone = orig.buildClone();

        assertEquals(orig.getMainURL(), clone.getMainURL());
        assertEquals(orig.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());
        assertEquals(orig.emptyWatchLists(), clone.emptyWatchLists());

        // modify original – clone must stay unchanged
        orig.clear();
        assertNotNull(clone.getMainURL());
        assertFalse(clone.emptyWatchLists());
    }

    @Test
    public void testClearResetsAllFields() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        cwl.setMainURL(fileUrl);
        cwl.addToWatchList(fileUrl);
        cwl.clear();

        assertNull(cwl.getMainURL());
        assertTrue(cwl.emptyWatchLists());
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
        assertTrue(cwl.getUrlWatchListAsStr().isEmpty());
    }

    @Test
    public void testSetMainURLAddsFileWhenFileProtocol() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        cwl.setMainURL(fileUrl);
        assertEquals(fileUrl, cwl.getMainURL());
        assertFalse(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testSetMainURLWithNull() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(null);
        assertNull(cwl.getMainURL());
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testWatchPredicateFulfilledWhenMainAndFilePresent() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        cwl.setMainURL(fileUrl);          // adds file to watch list
        assertTrue(cwl.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateFulfilledWhenUrlListContainsProperties() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL propsUrl = new URL("http://example.com/config" + CoreConstants.PROPERTIES_FILE_EXTENSION);
        cwl.addToWatchList(propsUrl);
        assertTrue(cwl.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateFulfilledWhenFileListContainsProperties() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample" + CoreConstants.PROPERTIES_FILE_EXTENSION)
                .toURI().toURL();
        cwl.addToWatchList(fileUrl);
        assertTrue(cwl.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateNotFulfilledWhenNoWatchableItems() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        assertFalse(cwl.watchPredicateFulfilled());
    }

    @Test
    public void testAddToWatchListFileProtocol() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        cwl.addToWatchList(fileUrl);
        assertEquals(1, cwl.getCopyOfFileWatchList().size());
        assertEquals("", cwl.getUrlWatchListAsStr());
    }

    @Test
    public void testAddToWatchListHttpProtocol() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL httpUrl = new URL("http://example.com/config.xml");
        cwl.addToWatchList(httpUrl);
        assertEquals("", cwl.getFileWatchListAsStr());
        assertEquals(httpUrl.toString(), cwl.getUrlWatchListAsStr());
    }

    @Test
    public void testAddToWatchListUnsupportedProtocolIsIgnored() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL ftpUrl = new URL("ftp://example.com/file.txt");
        cwl.addToWatchList(ftpUrl);
        assertTrue(cwl.emptyWatchLists());
    }

    @Test
    public void testGetCopyOfFileWatchListIsIndependent() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        cwl.addToWatchList(fileUrl);
        List<File> copy = cwl.getCopyOfFileWatchList();
        copy.clear();
        assertFalse(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testEmptyWatchListsWhenBothListsEmpty() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        assertTrue(cwl.emptyWatchLists());
    }

    @Test
    public void testChangeDetectedReturnsFileWhenModified() throws Exception {
        File temp = File.createTempFile("cwlTest", ".txt");
        temp.deleteOnExit();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL fileUrl = temp.toURI().toURL();
        cwl.addToWatchList(fileUrl);
        // initially no change
        assertNull(cwl.changeDetectedInFile());
        // modify timestamp
        boolean ok = temp.setLastModified(System.currentTimeMillis() + 5000);
        assertTrue(ok);
        File changed = cwl.changeDetectedInFile();
        assertNotNull(changed);
        assertEquals(temp.getAbsolutePath(), changed.getAbsolutePath());
    }

    @Test
    public void testDeprecatedChangeDetectedDelegatesToFileVersion() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File temp = File.createTempFile("cwlTest2", ".txt");
        temp.deleteOnExit();
        URL fileUrl = temp.toURI().toURL();
        cwl.addToWatchList(fileUrl);
        assertNull(cwl.changeDetected()); // no change yet
        temp.setLastModified(System.currentTimeMillis() + 5000);
        assertNotNull(cwl.changeDetected()); // now a change is reported
    }

    @Test
    public void testHasAtLeastOneWatchableFile() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        assertFalse(cwl.hasAtLeastOneWatchableFile());
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        cwl.addToWatchList(fileUrl);
        assertTrue(cwl.hasAtLeastOneWatchableFile());
    }

    @Test
    public void testIsWatchableProtocolWithUrl() throws Exception {
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        assertTrue(ConfigurationWatchList.isWatchableProtocol(fileUrl));
        URL httpUrl = new URL("http://example.com");
        assertTrue(ConfigurationWatchList.isWatchableProtocol(httpUrl));
        URL ftpUrl = new URL("ftp://example.com");
        assertFalse(ConfigurationWatchList.isWatchableProtocol(ftpUrl));
        assertFalse(ConfigurationWatchList.isWatchableProtocol((URL) null));
    }

    @Test
    public void testIsWatchableProtocolWithString() {
        assertTrue(ConfigurationWatchList.isWatchableProtocol("file"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("HTTP"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("https"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("ftp"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol((String) null));
    }

    @Test
    public void testGetUrlWatchListAsStrAndFileWatchListAsStr() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL httpUrl = new URL("http://example.com/config.xml");
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        cwl.addToWatchList(httpUrl);
        cwl.addToWatchList(fileUrl);
        assertEquals(httpUrl.toString(), cwl.getUrlWatchListAsStr());
        assertEquals(new File("src/test/resources/sample.properties").getPath(),
                     cwl.getFileWatchListAsStr());
    }

    /* -----------------------------------------------------------
     *  Edge‑case / exception tests
     * ----------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAddToWatchListNullUrlThrowsNPE() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.addToWatchList(null); // url.getProtocol() will NPE
    }

    @Test
    public void testWatchPredicateNotFulfilledWhenEmpty() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        assertFalse(cwl.watchPredicateFulfilled());
    }

    @Test
    public void testChangeDetectedInFileWithDeletedFile() throws Exception {
        File temp = File.createTempFile("cwlDeleted", ".txt");
        temp.deleteOnExit();
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.addToWatchList(temp.toURI().toURL());

        // delete the file – lastModified becomes 0
        assertTrue(temp.delete());

        File changed = cwl.changeDetectedInFile();
        assertNotNull(changed);
        assertEquals(temp.getAbsolutePath(), changed.getAbsolutePath());
    }

    @Test
    public void testChangeDetectedInFileWithEmptyWatchList() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        assertNull(cwl.changeDetectedInFile());
    }

    @Test
    public void testComputeHashPrivateMethodReturnsNullForEmptyResponse() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        java.lang.reflect.Method m = ConfigurationWatchList.class
                .getDeclaredMethod("computeHash", String.class);
        m.setAccessible(true);
        assertNull(m.invoke(cwl, (String) null));
        assertNull(m.invoke(cwl, ""));
        assertNull(m.invoke(cwl, "   "));
    }

    @Test
    public void testConvertToFileReturnsNullForNonFileProtocol() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        java.lang.reflect.Method m = ConfigurationWatchList.class
                .getDeclaredMethod("convertToFile", URL.class);
        m.setAccessible(true);
        URL httpUrl = new URL("http://example.com");
        Object result = m.invoke(cwl, httpUrl);
        assertNull(result);
    }

    @Test
    public void testBuildCloneDeepCopyIndependence() throws Exception {
        ConfigurationWatchList original = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        original.addToWatchList(fileUrl);
        ConfigurationWatchList clone = original.buildClone();

        // mutate original
        original.clear();

        // clone must still contain the file
        assertFalse(clone.emptyWatchLists());
        assertEquals(1, clone.getCopyOfFileWatchList().size());
    }

    @Test
    public void testClearAfterWatchPredicateTrueMakesItFalse() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL fileUrl = new File("src/test/resources/sample.properties").toURI().toURL();
        cwl.addToWatchList(fileUrl);
        assertTrue(cwl.watchPredicateFulfilled());
        cwl.clear();
        assertFalse(cwl.watchPredicateFulfilled());
    }
}
