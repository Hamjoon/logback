package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListTest {

    /* ----------------------------------------------------------------------
     *  1. Public methods extracted from ConfigurationWatchList
     * ----------------------------------------------------------------------
     *
     * public ConfigurationWatchList buildClone()
     * public void clear()
     * public void setMainURL(URL mainURL)
     * public void addToWatchList(URL url)
     * public URL getMainURL()
     * public List<File> getCopyOfFileWatchList()
     * public boolean changeDetected()
     *
     * ---------------------------------------------------------------------- */

    /** Helper to create a temporary file that will be automatically deleted on exit. */
    private File createTempFile() throws IOException {
        File f = File.createTempFile("cwltest", ".tmp");
        f.deleteOnExit();
        return f;
    }

    /** Helper to obtain a file:// URL for a given file. */
    private URL toFileURL(File f) throws IOException {
        return f.toURI().toURL();
    }

    /** Helper to obtain a non‑file URL (http). */
    private URL httpURL() throws Exception {
        return new URL("http://www.example.com/");
    }

    /* ----------------------------------------------------------------------
     *  2. Basic test cases for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetMainURL() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        assertNull(cwl.getMainURL());

        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        cwl.setMainURL(url);
        assertEquals(url, cwl.getMainURL());

        // mainURL should also be added to the watch list
        List<File> watchList = cwl.getCopyOfFileWatchList();
        assertThat(watchList, hasSize(1));
        assertEquals(tmp.getAbsoluteFile(), watchList.get(0).getAbsoluteFile());
    }

    @Test
    public void testSetMainURLWithNull() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        cwl.setMainURL(null);
        assertNull(cwl.getMainURL());
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testAddToWatchListWithFileURL() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        cwl.addToWatchList(url);

        List<File> list = cwl.getCopyOfFileWatchList();
        assertThat(list, hasSize(1));
        assertEquals(tmp.getAbsoluteFile(), list.get(0).getAbsoluteFile());
    }

    @Test
    public void testAddToWatchListWithNonFileURL() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL url = httpURL();
        cwl.addToWatchList(url);

        // non‑file URLs are ignored, so the watch list stays empty
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testClear() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        cwl.setMainURL(url);
        assertNotNull(cwl.getMainURL());
        assertFalse(cwl.getCopyOfFileWatchList().isEmpty());

        cwl.clear();
        assertNull(cwl.getMainURL());
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testChangeDetected_NoChange() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        cwl.addToWatchList(url);
        assertFalse(cwl.changeDetected());
    }

    @Test
    public void testChangeDetected_WithChange() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        cwl.addToWatchList(url);
        assertFalse(cwl.changeDetected());

        // modify the file's timestamp
        long newTime = System.currentTimeMillis() + 5000;
        assertTrue(tmp.setLastModified(newTime));
        assertTrue(cwl.changeDetected());
    }

    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        ConfigurationWatchList original = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        original.setMainURL(url);
        original.addToWatchList(url);

        ConfigurationWatchList clone = original.buildClone();

        // Verify fields are equal
        assertEquals(original.getMainURL(), clone.getMainURL());
        assertEquals(original.getCopyOfFileWatchList(), clone.getCopyOfFileWatchList());

        // Modify original and ensure clone does NOT change
        original.clear();
        assertNull(original.getMainURL());
        assertTrue(original.getCopyOfFileWatchList().isEmpty());

        assertNotNull(clone.getMainURL());
        assertFalse(clone.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testGetCopyOfFileWatchListIsIndependent() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        cwl.addToWatchList(url);

        List<File> copy = cwl.getCopyOfFileWatchList();
        assertThat(copy, hasSize(1));

        // modify the returned list
        copy.clear();
        // internal list should remain unchanged
        assertThat(cwl.getCopyOfFileWatchList(), hasSize(1));
    }

    /* ----------------------------------------------------------------------
     *  3. Edge‑case and exception‑handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvertToFileWithFileProtocol() throws Exception {
        // convertToFile is package‑private, so we can call it directly from the same package
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        File result = cwl.convertToFile(url);
        assertNotNull(result);
        assertEquals(tmp.getAbsoluteFile(), result.getAbsoluteFile());
    }

    @Test
    public void testConvertToFileWithNonFileProtocol() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL url = httpURL();
        File result = cwl.convertToFile(url);
        assertNull(result);
        // No exception should be thrown; the method logs info internally.
    }

    @Test
    public void testSetMainURLWithNonFileURLDoesNotAddToWatchList() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        URL url = httpURL();
        cwl.setMainURL(url);
        assertEquals(url, cwl.getMainURL());
        // Since the URL is not a file, the watch list must stay empty
        assertTrue(cwl.getCopyOfFileWatchList().isEmpty());
    }

    @Test
    public void testChangeDetectedWithEmptyWatchListReturnsFalse() {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        assertFalse(cwl.changeDetected());
    }

    @Test
    public void testAddDuplicateFileToWatchList() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        cwl.addToWatchList(url);
        cwl.addToWatchList(url); // duplicate

        // The implementation allows duplicates, so size should be 2
        assertThat(cwl.getCopyOfFileWatchList(), hasSize(2));

        // Change detection should still work (true if any entry changed)
        long newTime = System.currentTimeMillis() + 5000;
        assertTrue(tmp.setLastModified(newTime));
        assertTrue(cwl.changeDetected());
    }

    @Test
    public void testClearAfterChangeDetectedResetsState() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp = createTempFile();
        URL url = toFileURL(tmp);
        cwl.addToWatchList(url);
        assertFalse(cwl.changeDetected());

        // modify file
        long newTime = System.currentTimeMillis() + 5000;
        assertTrue(tmp.setLastModified(newTime));
        assertTrue(cwl.changeDetected());

        // clear should reset everything; subsequent call must be false
        cwl.clear();
        assertFalse(cwl.changeDetected());
    }

    /* ----------------------------------------------------------------------
     *  4. Additional sanity checks (optional but useful)
     * ---------------------------------------------------------------------- */

    @Test
    public void testMultipleFilesChangeDetection() throws Exception {
        ConfigurationWatchList cwl = new ConfigurationWatchList();
        File tmp1 = createTempFile();
        File tmp2 = createTempFile();
        cwl.addToWatchList(toFileURL(tmp1));
        cwl.addToWatchList(toFileURL(tmp2));

        assertFalse(cwl.changeDetected());

        // modify only the second file
        long newTime = System.currentTimeMillis() + 5000;
        assertTrue(tmp2.setLastModified(newTime));

        assertTrue(cwl.changeDetected());
    }
}
