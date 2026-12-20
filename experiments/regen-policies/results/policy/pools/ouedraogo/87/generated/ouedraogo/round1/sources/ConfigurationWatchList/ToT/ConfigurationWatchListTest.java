package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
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
        // ensure they exist on disk
        assertTrue(tempFile1.exists());
        assertTrue(tempFile2.exists());
    }

    @After
    public void tearDown() {
        // clean up temporary files
        if (tempFile1 != null && tempFile1.exists()) {
            tempFile1.delete();
        }
        if (tempFile2 != null && tempFile2.exists()) {
            tempFile2.delete();
        }
    }

    /*** 1. buildClone ***/
    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        // arrange: add a main URL and an extra file to watch
        URL url1 = tempFile1.toURI().toURL();
        watchList.setMainURL(url1);          // adds tempFile1
        watchList.addToWatchList(tempFile2.toURI().toURL()); // adds tempFile2

        // act: clone
        ConfigurationWatchList clone = watchList.buildClone();

        // assert: clone contains the same data at this moment
        assertEquals(watchList.getMainURL(), clone.getMainURL());
        assertEquals(watchList.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());

        // mutate original after cloning
        watchList.clear(); // clears original lists
        watchList.setMainURL(null); // set to null again

        // clone must stay unchanged
        assertNotNull(clone.getMainURL());
        assertEquals(2, clone.getCopyOfFileWatchList().size());
        assertTrue(clone.getCopyOfFileWatchList().contains(tempFile1));
        assertTrue(clone.getCopyOfFileWatchList().contains(tempFile2));
    }

    /*** 2. clear ***/
    @Test
    public void testClearResetsState() throws Exception {
        // arrange
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        // pre‑condition checks
        assertNotNull(watchList.getMainURL());
        assertEquals(2, watchList.getCopyOfFileWatchList().size());

        // act
        watchList.clear();

        // assert
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /*** 3. setMainURL – null value ***/
    @Test
    public void testSetMainURLWithNullDoesNotAddFile() {
        // act
        watchList.setMainURL(null);

        // assert
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /*** 4. setMainURL – valid file URL ***/
    @Test
    public void testSetMainURLAddsFileAndRecordsLastModified() throws Exception {
        URL fileUrl = tempFile1.toURI().toURL();

        // act
        watchList.setMainURL(fileUrl);

        // assert
        assertEquals(fileUrl, watchList.getMainURL());
        List<File> list = watchList.getCopyOfFileWatchList();
        assertEquals(1, list.size());
        assertEquals(tempFile1, list.get(0));
        // changeDetected should be false because we just recorded the current timestamp
        assertFalse(watchList.changeDetected());
    }

    /*** 5. addToWatchList – non‑file URL ***/
    @Test
    public void testAddToWatchListIgnoresNonFileURL() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");

        // act
        watchList.addToWatchList(httpUrl);

        // assert: nothing was added
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
        // changeDetected must be false (no files to compare)
        assertFalse(watchList.changeDetected());
    }

    /*** 6. getCopyOfFileWatchList returns defensive copy ***/
    @Test
    public void testGetCopyOfFileWatchListIsDefensive() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());

        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals(1, copy.size());

        // modify the returned list
        copy.clear();

        // internal list must stay unchanged
        assertEquals(1, watchList.getCopyOfFileWatchList().size());
    }

    /*** 7. changeDetected – no change ***/
    @Test
    public void testChangeDetectedReturnsFalseWhenNoModification() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());

        // no external modification
        assertFalse(watchList.changeDetected());
    }

    /*** 8. changeDetected – detects modification ***/
    @Test
    public void testChangeDetectedDetectsFileModification() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());

        // touch the file (increase last modified timestamp)
        long newTime = System.currentTimeMillis() + 2000; // ensure later than original
        assertTrue(tempFile1.setLastModified(newTime));

        // now changeDetected must be true
        assertTrue(watchList.changeDetected());
    }

    /*** 9. convertToFile – private method – file protocol ***/
    @Test
    public void testConvertToFileHandlesFileProtocol() throws Exception {
        // use reflection to access the private method
        Method m = ConfigurationWatchList.class.getDeclaredMethod("convertToFile", URL.class);
        m.setAccessible(true);

        URL fileUrl = tempFile1.toURI().toURL();
        File result = (File) m.invoke(watchList, fileUrl);
        assertNotNull(result);
        assertEquals(tempFile1.getAbsolutePath(), result.getAbsolutePath());
    }

    /*** 10. convertToFile – private method – non‑file protocol ***/
    @Test
    public void testConvertToFileReturnsNullForNonFileProtocol() throws Exception {
        Method m = ConfigurationWatchList.class.getDeclaredMethod("convertToFile", URL.class);
        m.setAccessible(true);

        URL httpUrl = new URL("http://example.com/config.xml");
        File result = (File) m.invoke(watchList, httpUrl);
        assertNull(result);
        // internal state must stay untouched
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());
    }

    /*** 11. changeDetected with multiple files, one changes ***/
    @Test
    public void testChangeDetectedMultipleFilesOnlyOneChanged() throws Exception {
        watchList.addToWatchList(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        // modify only tempFile2
        long later = System.currentTimeMillis() + 3000;
        assertTrue(tempFile2.setLastModified(later));

        assertTrue(watchList.changeDetected());
    }

    /*** 12. changeDetected with zero watched files ***/
    @Test
    public void testChangeDetectedWithEmptyWatchList() {
        // No files have been added
        assertFalse(watchList.changeDetected());
    }
}
