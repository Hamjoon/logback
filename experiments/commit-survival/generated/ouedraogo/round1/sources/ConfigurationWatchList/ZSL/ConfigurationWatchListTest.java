package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;
    private File tempFile1;
    private File tempFile2;
    private URL tempUrl1;
    private URL tempUrl2;

    @Before
    public void setUp() throws IOException {
        watchList = new ConfigurationWatchList();

        // create two temporary files that will be used in the tests
        tempFile1 = File.createTempFile("cwl-test-1", ".tmp");
        tempFile1.deleteOnExit();
        tempUrl1 = tempFile1.toURI().toURL();

        tempFile2 = File.createTempFile("cwl-test-2", ".tmp");
        tempFile2.deleteOnExit();
        tempUrl2 = tempFile2.toURI().toURL();

        // make sure we have deterministic timestamps
        long now = System.currentTimeMillis();
        tempFile1.setLastModified(now);
        tempFile2.setLastModified(now);
    }

    @After
    public void tearDown() {
        // clean up – the files are already marked deleteOnExit,
        // but we also clear the watch list to avoid side effects between tests
        watchList.clear();
    }

    @Test
    public void testSetMainURLAddsFileWhenNotNull() {
        watchList.setMainURL(tempUrl1);
        assertEquals("mainURL must be stored", tempUrl1, watchList.getMainURL());

        List<File> files = watchList.getCopyOfFileWatchList();
        assertThat(files, hasSize(1));
        assertEquals(tempFile1.getAbsoluteFile(), files.get(0).getAbsoluteFile());
    }

    @Test
    public void testSetMainURLWithNullDoesNotAddFile() {
        watchList.setMainURL(null);
        assertNull("mainURL should be null", watchList.getMainURL());
        assertTrue("file watch list must stay empty", watchList.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchListAddsAdditionalFiles() {
        watchList.addToWatchList(tempUrl1);
        watchList.addToWatchList(tempUrl2);

        List<File> files = watchList.getCopyOfFileWatchList();
        assertThat(files, hasSize(2));
        assertThat(files, containsInAnyOrder(
                tempFile1.getAbsoluteFile(),
                tempFile2.getAbsoluteFile()));
    }

    @Test
    public void testGetCopyOfFileWatchListReturnsIndependentCopy() {
        watchList.addToWatchList(tempUrl1);
        List<File> copy = watchList.getCopyOfFileWatchList();

        // modify the returned list – original must stay unchanged
        copy.add(new File("dummy"));
        assertThat("original list size must stay 1", watchList.getCopyOfFileWatchList(), hasSize(1));
    }

    @Test
    public void testChangeDetectedDetectsModification() throws IOException, InterruptedException {
        watchList.addToWatchList(tempUrl1);
        assertFalse("no change should be detected initially", watchList.changeDetected());

        // modify the file's last modified timestamp
        long newTime = System.currentTimeMillis() + 2000;
        boolean ok = tempFile1.setLastModified(newTime);
        assertTrue("setting lastModified should succeed", ok);

        // give the OS a moment to register the change (some filesystems have 1‑second granularity)
        Thread.sleep(10);

        assertTrue("change should now be detected", watchList.changeDetected());
    }

    @Test
    public void testClearResetsAllState() {
        watchList.setMainURL(tempUrl1);
        watchList.addToWatchList(tempUrl2);

        assertNotNull(watchList.getMainURL());
        assertThat(watchList.getCopyOfFileWatchList(), hasSize(2));

        watchList.clear();

        assertNull("mainURL must be cleared", watchList.getMainURL());
        assertTrue("file watch list must be cleared", watchList.getCopyOfFileWatchList().isEmpty());
        // lastModifiedList is internal – we verify indirectly via changeDetected()
        assertFalse("changeDetected must be false after clear", watchList.changeDetected());
    }

    @Test
    public void testBuildCloneCreatesDeepCopy() {
        watchList.setMainURL(tempUrl1);
        watchList.addToWatchList(tempUrl2);

        ConfigurationWatchList clone = watchList.buildClone();

        // mainURL reference should be the same (URL is immutable)
        assertEquals(watchList.getMainURL(), clone.getMainURL());

        // the file list must be equal but not the same instance
        assertEquals(watchList.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());
        assertNotSame(watchList.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());

        // modify original and ensure clone is unaffected
        watchList.clear();
        assertNull(watchList.getMainURL());
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty());

        assertNotNull("clone must retain its mainURL after original is cleared", clone.getMainURL());
        assertThat(clone.getCopyOfFileWatchList(), hasSize(2));
    }

    @Test
    public void testConvertToFileHandlesNonFileProtocol() throws Exception {
        URL httpUrl = new URL("http://example.com/");
        // convertToFile is package‑private, therefore directly accessible from this test class
        File result = watchList.convertToFile(httpUrl);
        assertNull("convertToFile must return null for non‑file URLs", result);
    }

    @Test
    public void testConvertToFileDecodesFileUrlCorrectly() throws Exception {
        // create a file with a space in its name to test URL decoding
        File spacedFile = File.createTempFile("cwl test space", ".tmp");
        spacedFile.deleteOnExit();
        URL spacedUrl = spacedFile.toURI().toURL();

        File result = watchList.convertToFile(spacedUrl);
        assertNotNull("convertToFile should return a File for a file URL", result);
        assertEquals(spacedFile.getAbsoluteFile(), result.getAbsoluteFile());
    }
}
