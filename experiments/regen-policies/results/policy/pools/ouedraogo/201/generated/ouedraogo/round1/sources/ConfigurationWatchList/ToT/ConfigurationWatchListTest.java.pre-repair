package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.MD5Util;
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
    private File tempFile1;
    private File tempFile2;
    private File propertiesFile;

    @Before
    public void setUp() throws IOException {
        watchList = new ConfigurationWatchList();

        // create temporary files used by several tests
        tempFile1 = File.createTempFile("cwl_test1", ".txt");
        tempFile2 = File.createTempFile("cwl_test2", ".xml");
        propertiesFile = File.createTempFile("cwl_test", CoreConstants.PROPERTIES_FILE_EXTENSION);

        // ensure files exist on disk
        writeStringToFile(tempFile1, "initial");
        writeStringToFile(tempFile2, "initial");
        writeStringToFile(propertiesFile, "prop=val");
    }

    @After
    public void tearDown() {
        // clean up temporary files
        if (tempFile1 != null && tempFile1.exists()) tempFile1.delete();
        if (tempFile2 != null && tempFile2.exists()) tempFile2.delete();
        if (propertiesFile != null && propertiesFile.exists()) propertiesFile.delete();
        watchList.clear();
    }

    private void writeStringToFile(File file, String content) throws IOException {
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(content);
        }
    }

    /*** buildClone ***/
    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        // populate original watch list
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());
        watchList.addToWatchList(new URL("http://example.com"));

        ConfigurationWatchList clone = watchList.buildClone();

        // verify fields are equal
        assertEquals(watchList.getMainURL(), clone.getMainURL());
        assertEquals(watchList.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());

        // modify original after cloning
        watchList.addToWatchList(propertiesFile.toURI().toURL());

        // clone must stay unchanged
        assertFalse(clone.getCopyOfFileWatchList().contains(propertiesFile));
        assertEquals(2, clone.getCopyOfFileWatchList().size());
    }

    /*** clear ***/
    @Test
    public void testClearResetsAllState() throws Exception {
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());
        watchList.addToWatchList(new URL("https://example.org"));
        assertFalse(watchList.emptyWatchLists());

        watchList.clear();

        assertNull(watchList.getMainURL());
        assertTrue(watchList.emptyWatchLists());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /*** setMainURL – null and file URL ***/
    @Test
    public void testSetMainURLHandlesNullAndFile() throws Exception {
        // null should simply reset mainURL
        watchList.setMainURL(null);
        assertNull(watchList.getMainURL());

        // file URL should add the file to the watch list
        URL fileUrl = tempFile1.toURI().toURL();
        watchList.setMainURL(fileUrl);
        assertEquals(fileUrl, watchList.getMainURL());
        List<File> files = watchList.getCopyOfFileWatchList();
        assertEquals(1, files.size());
        assertEquals(tempFile1.getAbsolutePath(), files.get(0).getAbsolutePath());
    }

    /*** watchPredicateFulfilled – various branches ***/
    @Test
    public void testWatchPredicateFulfilledMainUrlAndFileList() throws Exception {
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());
        assertTrue(watchList.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateFulfilledUrlListContainsProperties() throws Exception {
        URL propsUrl = new URL("file:/some/path/config" + CoreConstants.PROPERTIES_FILE_EXTENSION);
        watchList.addToWatchList(propsUrl);
        assertTrue(watchList.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateFulfilledFileListContainsProperties() throws Exception {
        watchList.addToWatchList(propertiesFile.toURI().toURL());
        assertTrue(watchList.watchPredicateFulfilled());
    }

    @Test
    public void testWatchPredicateFulfilledNegativeCase() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());
        // no mainURL, no .properties files
        assertFalse(watchList.watchPredicateFulfilled());
    }

    /*** addToWatchList – file and http/https ***/
    @Test
    public void testAddToWatchListFileProtocol() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        List<File> files = watchList.getCopyOfFileWatchList();
        assertEquals(1, files.size());
        assertEquals(tempFile1.getAbsolutePath(), files.get(0).getAbsolutePath());
    }

    @Test
    public void testAddToWatchListHttpAndHttpsProtocols() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");
        URL httpsUrl = new URL("https://example.com/config.xml");

        watchList.addToWatchList(httpUrl);
        watchList.addToWatchList(httpsUrl);

        // urlWatchList is not directly exposed; we use the string representation helper
        String urlListStr = watchList.getUrlWatchListAsStr();
        assertTrue(urlListStr.contains(httpUrl.toString()));
        assertTrue(urlListStr.contains(httpsUrl.toString()));
    }

    /*** emptyWatchLists ***/
    @Test
    public void testEmptyWatchListsBehaviour() throws Exception {
        assertTrue(watchList.emptyWatchLists());

        watchList.addToWatchList(tempFile1.toURI().toURL());
        assertFalse(watchList.emptyWatchLists());

        watchList.clear();
        assertTrue(watchList.emptyWatchLists());
    }

    /*** changeDetectedInFile – detection of modification ***/
    @Test
    public void testChangeDetectedInFileDetectsModification() throws Exception {
        // add file to watch list
        watchList.addToWatchList(tempFile1.toURI().toURL());

        // initially no change
        assertNull(watchList.changeDetectedInFile());

        // modify file content and timestamp
        Thread.sleep(1000); // ensure timestamp granularity
        writeStringToFile(tempFile1, "modified content");
        tempFile1.setLastModified(System.currentTimeMillis());

        File changed = watchList.changeDetectedInFile();
        assertNotNull(changed);
        assertEquals(tempFile1.getAbsolutePath(), changed.getAbsolutePath());

        // subsequent call should return null because the stored timestamp was updated
        assertNull(watchList.changeDetectedInFile());
    }

    /*** hasAtLeastOneWatchableFile ***/
    @Test
    public void testHasAtLeastOneWatchableFile() throws Exception {
        assertFalse(watchList.hasAtLeastOneWatchableFile());

        watchList.addToWatchList(tempFile1.toURI().toURL());
        assertTrue(watchList.hasAtLeastOneWatchableFile());
    }

    /*** isWatchableProtocol static methods ***/
    @Test
    public void testIsWatchableProtocolString() {
        assertTrue(ConfigurationWatchList.isWatchableProtocol(ConfigurationWatchList.FILE_PROTOCOL_STR));
        assertTrue(ConfigurationWatchList.isWatchableProtocol(ConfigurationWatchList.HTTP_PROTOCOL_STR));
        assertTrue(ConfigurationWatchList.isWatchableProtocol(ConfigurationWatchList.HTTPS_PROTOCOL_STR));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("ftp"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol(null));
    }

    @Test
    public void testIsWatchableProtocolUrl() throws Exception {
        assertTrue(ConfigurationWatchList.isWatchableProtocol(new URL("file:/tmp/file.txt")));
        assertTrue(ConfigurationWatchList.isWatchableProtocol(new URL("http://example.com")));
        assertTrue(ConfigurationWatchList.isWatchableProtocol(new URL("https://example.com")));
        assertFalse(ConfigurationWatchList.isWatchableProtocol(new URL("ftp://example.com")));
        assertFalse(ConfigurationWatchList.isWatchableProtocol((URL) null));
    }

    /*** getUrlWatchListAsStr and getFileWatchListAsStr ***/
    @Test
    public void testGetUrlAndFileWatchListAsStr() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();
        URL httpUrl = new URL("http://example.com/conf.xml");
        watchList.addToWatchList(fileUrl);
        watchList.addToWatchList(httpUrl);

        String urlStr = watchList.getUrlWatchListAsStr();
        assertTrue(urlStr.contains(httpUrl.toString()));

        String fileStr = watchList.getFileWatchListAsStr();
        assertTrue(fileStr.contains(tempFile1.getAbsolutePath()));
    }

    /*** convertToFile – non‑file protocol returns null and logs info ***/
    @Test
    public void testConvertToFileWithNonFileProtocol() throws Exception {
        URL httpUrl = new URL("http://example.com");
        // use reflection to invoke the package‑private method
        java.lang.reflect.Method m = ConfigurationWatchList.class.getDeclaredMethod("convertToFile", URL.class);
        m.setAccessible(true);
        File result = (File) m.invoke(watchList, httpUrl);
        assertNull(result);
        // No exception should be thrown; info message is logged internally.
    }

    /*** computeHash – indirect test via MD5Util**/
    @Test
    public void testComputeHashProducesConsistentResult() throws Exception {
        // Access the private computeHash method via reflection
        java.lang.reflect.Method computeHashMethod = ConfigurationWatchList.class
                .getDeclaredMethod("computeHash", String.class);
        computeHashMethod.setAccessible(true);

        String input = "some string to hash";
        byte[] hash1 = (byte[]) computeHashMethod.invoke(watchList, input);
        byte[] hash2 = (byte[]) computeHashMethod.invoke(watchList, input);

        assertNotNull(hash1);
        assertArrayEquals(hash1, hash2);

        // Different input yields different hash
        byte[] hash3 = (byte[]) computeHashMethod.invoke(watchList, "different");
        assertFalse(java.util.Arrays.equals(hash1, hash3));
    }

    /*** ensure that adding a non‑watchable protocol does not affect lists ***/
    @Test
    public void testAddToWatchListIgnoresUnsupportedProtocol() throws Exception {
        URL ftpUrl = new URL("ftp://example.com/file.txt");
        // The method assumes caller validated the protocol; we call it directly.
        watchList.addToWatchList(ftpUrl);
        // Neither file nor url list should contain the ftp URL
        assertTrue(watchList.emptyWatchLists());
    }
}
