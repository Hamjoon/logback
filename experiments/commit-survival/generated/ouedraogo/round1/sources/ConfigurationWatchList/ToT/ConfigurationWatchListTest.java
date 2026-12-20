package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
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

    @Before
    public void setUp() throws IOException {
        watchList = new ConfigurationWatchList();
        // create two temporary files that will be used in several tests
        tempFile1 = File.createTempFile("cwl-test1-", ".tmp");
        tempFile2 = File.createTempFile("cwl-test2-", ".tmp");
        // write something so the file actually exists on disk
        try (FileWriter fw = new FileWriter(tempFile1)) {
            fw.write("initial");
        }
        try (FileWriter fw = new FileWriter(tempFile2)) {
            fw.write("initial");
        }
        // ensure the timestamps are stable
        tempFile1.setLastModified(System.currentTimeMillis());
        tempFile2.setLastModified(System.currentTimeMillis());
    }

    @After
    public void tearDown() {
        if (tempFile1 != null && tempFile1.exists()) {
            tempFile1.delete();
        }
        if (tempFile2 != null && tempFile2.exists()) {
            tempFile2.delete();
        }
    }

    /*** buildClone ***/
    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        // arrange
        URL url = tempFile1.toURI().toURL();
        watchList.setMainURL(url);
        watchList.addToWatchList(tempFile2.toURI().toURL());

        // act
        ConfigurationWatchList clone = watchList.buildClone();

        // assert – same logical content
        assertEquals(watchList.getMainURL(), clone.getMainURL());
        assertEquals(watchList.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());

        // mutate original and verify clone is not affected
        watchList.clear();
        assertNotNull(clone.getMainURL());
        assertFalse(clone.getCopyOfFileWatchList().isEmpty());

        // mutate clone and verify original is not affected
        clone.addToWatchList(tempFile1.toURI().toURL()); // duplicate entry
        assertEquals(2, clone.getCopyOfFileWatchList().size());
        assertEquals(0, watchList.getCopyOfFileWatchList().size());
    }

    /*** clear ***/
    @Test
    public void testClearResetsAllState() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.setMainURL(url);
        watchList.addToWatchList(tempFile2.toURI().toURL());

        watchList.clear();

        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /*** setMainURL – null value ***/
    @Test
    public void testSetMainURLWithNullDoesNotAddFile() {
        watchList.setMainURL(null);
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /*** setMainURL – file URL ***/
    @Test
    public void testSetMainURLWithFileAddsToWatchList() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.setMainURL(url);

        assertEquals(url, watchList.getMainURL());
        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFile1.getAbsolutePath(), list.get(0).getAbsolutePath());
    }

    /*** addToWatchList – file URL ***/
    @Test
    public void testAddToWatchListAddsFile() throws Exception {
        URL url = tempFile2.toURI().toURL();
        watchList.addToWatchList(url);

        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFile2.getAbsolutePath(), list.get(0).getAbsolutePath());
    }

    /*** addToWatchList – non‑file URL ***/
    @Test
    public void testAddToWatchListIgnoresNonFileUrl() throws Exception {
        URL url = new URL("http://example.com/");
        watchList.addToWatchList(url);

        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /*** getMainURL ***/
    @Test
    public void testGetMainURLReturnsPreviouslySetValue() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.setMainURL(url);
        assertSame(url, watchList.getMainURL());
    }

    /*** getCopyOfFileWatchList returns defensive copy ***/
    @Test
    public void testGetCopyOfFileWatchListIsDefensive() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());
        List<File> copy = watchList.getCopyOfFileWatchList();

        // modify the returned list
        copy.clear();

        // internal list must stay unchanged
        assertEquals(1, watchList.getCopyOfFileWatchList().size());
    }

    /*** changeDetected – no change ***/
    @Test
    public void testChangeDetectedReturnsFalseWhenUnchanged() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());
        assertFalse(watchList.changeDetected());
    }

    /*** changeDetected – file modified ***/
    @Test
    public void testChangeDetectedReturnsTrueWhenFileIsModified() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());

        // make a visible change to the file
        Thread.sleep(10); // ensure timestamp will differ
        try (FileWriter fw = new FileWriter(tempFile1, true)) {
            fw.append("more");
        }
        tempFile1.setLastModified(System.currentTimeMillis());

        assertTrue(watchList.changeDetected());
    }

    /*** changeDetected – multiple files, one changed ***/
    @Test
    public void testChangeDetectedDetectsChangeInAnyWatchedFile() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        // modify only the second file
        Thread.sleep(10);
        try (FileWriter fw = new FileWriter(tempFile2, true)) {
            fw.append("update");
        }
        tempFile2.setLastModified(System.currentTimeMillis());

        assertTrue(watchList.changeDetected());
    }

    /*** convertToFile – file protocol ***/
    @Test
    public void testConvertToFileHandlesFileProtocol() throws Exception {
        URL url = tempFile1.toURI().toURL(); // guaranteed to be a "file:" URL
        File result = watchList.convertToFile(url);
        assertNotNull(result);
        assertEquals(tempFile1.getAbsolutePath(), result.getAbsolutePath());
    }

    /*** convertToFile – non‑file protocol ***/
    @Test
    public void testConvertToFileReturnsNullForNonFileProtocol() throws Exception {
        URL url = new URL("ftp://example.com/resource");
        File result = watchList.convertToFile(url);
        assertNull(result);
    }

    /*** addAsFileToWatch – duplicate entries are allowed ***/
    @Test
    public void testDuplicateFilesAreBothRecorded() throws Exception {
        URL url = tempFile1.toURI().toURL();
        watchList.addToWatchList(url);
        watchList.addToWatchList(url); // add the same file again

        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(2, list.size());
        assertEquals(tempFile1.getAbsolutePath(), list.get(0).getAbsolutePath());
        assertEquals(tempFile1.getAbsolutePath(), list.get(1).getAbsolutePath());
    }
}
