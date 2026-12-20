package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    /**
     * Helper method to create a temporary file with given content.
     */
    private File createTempFile(String prefix, String suffix, String content) throws IOException {
        File tmp = File.createTempFile(prefix, suffix);
        tmp.deleteOnExit();
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write(content);
        }
        return tmp;
    }

    @Test
    public void testSetMainURLAddsFileAndRetrievable() throws Exception {
        File tmp = createTempFile("cfgwatch", ".txt", "initial");
        URL fileUrl = tmp.toURI().toURL();

        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(fileUrl);

        // mainURL should be stored
        assertEquals(fileUrl, cwl.getMainURL());

        // the file should be present in the watch list
        List<File> watchList = cwl.getCopyOfFileWatchList();
        assertEquals(1, watchList.size());
        assertEquals(tmp.getAbsolutePath(), watchList.get(0).getAbsolutePath());
    }

    @Test
    public void testSetMainURLWithNullDoesNotAdd() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(null);
        assertNull(cwl.getMainURL());
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchListWithNonFileURLIsIgnored() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL httpUrl = new URL("http://example.com/config.xml");
        cwl.addToWatchList(httpUrl);

        // non‑file URL must not be added to the internal lists
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testConvertToFileAcceptsFileProtocol() throws Exception {
        File tmp = createTempFile("conv", ".txt", "data");
        URL fileUrl = tmp.toURI().toURL();

        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File converted = cwl.convertToFile(fileUrl);
        assertNotNull(converted);
        assertEquals(tmp.getAbsolutePath(), converted.getAbsolutePath());
    }

    @Test
    public void testConvertToFileRejectsNonFileProtocol() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL httpUrl = new URL("http://example.com");
        File converted = cwl.convertToFile(httpUrl);
        assertNull(converted);
    }

    @Test
    public void testChangeDetectedDetectsModification() throws Exception {
        File tmp = createTempFile("watch", ".txt", "v1");
        URL fileUrl = tmp.toURI().toURL();

        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(fileUrl);

        // No change yet
        assertFalse(cwl.changeDetected());

        // Modify the file (change lastModified)
        Thread.sleep(10); // ensure timestamp granularity
        try (FileWriter fw = new FileWriter(tmp, true)) {
            fw.append("more");
        }
        tmp.setLastModified(System.currentTimeMillis());

        // Now a change should be detected
        assertTrue(cwl.changeDetected());
    }

    @Test
    public void testChangeDetectedWhenFileUnchanged() throws Exception {
        File tmp = createTempFile("watch2", ".txt", "steady");
        URL fileUrl = tmp.toURI().toURL();

        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(fileUrl);

        // Re‑check without touching the file
        assertFalse(cwl.changeDetected());
    }

    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        File tmp1 = createTempFile("clone1", ".txt", "a");
        File tmp2 = createTempFile("clone2", ".txt", "b");
        URL url1 = tmp1.toURI().toURL();
        URL url2 = tmp2.toURI().toURL();

        ConfigurationWatchList original = new ConfigurationWatchList();
        original.setMainURL(url1);
        original.addToWatchList(url2);

        ConfigurationWatchList clone = original.buildClone();

        // Verify mainURL copy
        assertEquals(original.getMainURL(), clone.getMainURL());

        // Verify watch lists contain same elements initially
        assertEquals(original.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());

        // Mutate original and ensure clone is unaffected
        original.clear();
        assertNull(original.getMainURL());
        assertTrue(original.getCopyOfFileWatchList().isEmpty());

        // Clone should still retain data
        assertEquals(url1, clone.getMainURL());
        assertEquals(2, clone.getCopyOfFileWatchList().size());
    }

    @Test
    public void testClearResetsState() throws Exception {
        File tmp = createTempFile("clear", ".txt", "x");
        URL fileUrl = tmp.toURI().toURL();

        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(fileUrl);
        cwl.addToWatchList(fileUrl); // add a second entry

        cwl.clear();

        assertNull(cwl.getMainURL());
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
        // changeDetected should be false because there are no files to check
        assertFalse(cwl.changeDetected());
    }

    @Test
    public void testGetCopyOfFileWatchListIsDefensiveCopy() throws Exception {
        File tmp = createTempFile("defcopy", ".txt", "y");
        URL fileUrl = tmp.toURI().toURL();

        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(fileUrl);

        List<File> copy = cwl.getCopyOfFileWatchList();
        assertEquals(1, copy.size());

        // Modify the returned list
        copy.clear();

        // Internal list must stay unchanged
        List<File> internal = cwl.getCopyOfFileWatchList();
        assertEquals(1, internal.size());
    }
}
