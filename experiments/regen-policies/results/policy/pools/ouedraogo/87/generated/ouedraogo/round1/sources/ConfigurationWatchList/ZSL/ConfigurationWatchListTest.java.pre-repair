package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListTest {

    private ConfigurationWatchList watchList;
    private File tempFile1;
    private File tempFile2;

    @Before
    public void setUp() throws Exception {
        watchList = new ConfigurationWatchList();
        tempFile1 = File.createTempFile("cfgwatch1", ".tmp");
        tempFile2 = File.createTempFile("cfgwatch2", ".tmp");
        // Ensure the files exist on disk
        assertTrue(tempFile1.exists());
        assertTrue(tempFile2.exists());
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

    /**
     * Verify that setMainURL stores the URL, adds the corresponding file to the watch list
     * and that change detection works when the file is unchanged.
     */
    @Test
    public void testSetMainURLAddsFileAndDetectsNoChange() throws Exception {
        URL url = tempFile1.toURI().toURL();

        watchList.setMainURL(url);

        assertEquals("Main URL should be stored", url, watchList.getMainURL());

        List<File> copy = watchList.getCopyOfFileWatchList();
        assertEquals("Watch list should contain exactly one file", 1, copy.size());
        assertEquals("The watched file should be the temp file", tempFile1.getAbsolutePath(),
                copy.get(0).getAbsolutePath());

        // No modification has happened yet
        assertFalse("changeDetected should be false when files are unchanged", watchList.changeDetected());
    }

    /**
     * Verify that passing a {@code null} URL does not add anything to the watch list.
     */
    @Test
    public void testSetMainURLWithNull() {
        watchList.setMainURL(null);

        assertNull("Main URL should be null", watchList.getMainURL());
        assertTrue("Watch list must be empty", watchList.getCopyOfFileWatchList().isEmpty());
    }

    /**
     * Verify that a non‑file URL is ignored (no file is added to the watch list).
     */
    @Test
    public void testAddToWatchListWithNonFileURL() throws Exception {
        URL httpUrl = new URL("http://example.com/config.xml");

        watchList.addToWatchList(httpUrl);

        assertTrue("Watch list must stay empty for non‑file URLs",
                watchList.getCopyOfFileWatchList().isEmpty());
    }

    /**
     * Verify that {@link ConfigurationWatchList#changeDetected()} returns {@code true}
     * after a watched file's last‑modified timestamp changes.
     */
    @Test
    public void testChangeDetectedWhenFileIsModified() throws Exception {
        // add two files
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        assertFalse("Initially no change should be detected", watchList.changeDetected());

        // modify the second file
        long newTime = System.currentTimeMillis() + 5000;
        assertTrue("Failed to modify file timestamp", tempFile2.setLastModified(newTime));

        assertTrue("changeDetected must be true after file modification",
                watchList.changeDetected());
    }

    /**
     * Verify that {@code changeDetected()} stays {@code false} when none of the watched
     * files have been altered.
     */
    @Test
    public void testChangeDetectedRemainsFalseWhenUnchanged() throws Exception {
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        assertFalse("No change should be detected when files are untouched", watchList.changeDetected());
    }

    /**
     * Verify that {@link ConfigurationWatchList#clear()} resets all internal state.
     */
    @Test
    public void testClearResetsState() throws Exception {
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        watchList.clear();

        assertNull("Main URL must be null after clear()", watchList.getMainURL());
        assertTrue("File watch list must be empty after clear()", watchList.getCopyOfFileWatchList().isEmpty());
        assertFalse("changeDetected must be false after clear()", watchList.changeDetected());
    }

    /**
     * Verify that {@link ConfigurationWatchList#buildClone()} creates an independent copy
     * with the same data but unaffected by later modifications to the original.
     */
    @Test
    public void testBuildCloneCreatesIndependentCopy() throws Exception {
        // Populate original watch list
        watchList.setMainURL(tempFile1.toURI().toURL());
        watchList.addToWatchList(tempFile2.toURI().toURL());

        ConfigurationWatchList clone = watchList.buildClone();

        // Verify that the main URL reference is the same (as per implementation)
        assertSame("Clone should reference the same main URL object", watchList.getMainURL(), clone.getMainURL());

        // Verify that the file lists are equal but independent objects
        assertEquals("Clone should have same number of watched files",
                watchList.getCopyOfFileWatchList().size(),
                clone.getCopyOfFileWatchList().size());

        for (int i = 0; i < watchList.getCopyOfFileWatchList().size(); i++) {
            File originalFile = watchList.getCopyOfFileWatchList().get(i);
            File clonedFile = clone.getCopyOfFileWatchList().get(i);
            assertEquals("File paths must be equal in clone", originalFile.getAbsolutePath(),
                    clonedFile.getAbsolutePath());
        }

        // Verify that the internal lastModified lists are equal at the moment of cloning
        assertEquals("lastModifiedList size must match", watchList.lastModifiedList.size(),
                clone.lastModifiedList.size());
        for (int i = 0; i < watchList.lastModifiedList.size(); i++) {
            assertEquals("lastModified timestamps must match at clone time",
                    watchList.lastModifiedList.get(i), clone.lastModifiedList.get(i));
        }

        // Change the original (touch one file) and ensure the clone does NOT see the change
        long newTime = System.currentTimeMillis() + 8000;
        assertTrue("Failed to modify original file timestamp", tempFile1.setLastModified(newTime));

        assertTrue("Original should detect change after modification", watchList.changeDetected());
        assertFalse("Clone must NOT detect change caused after cloning", clone.changeDetected());

        // Also verify that modifications to the clone do not affect the original
        clone.clear();
        assertNull("Original main URL must stay unchanged after clone is cleared", watchList.getMainURL());
        assertEquals("Original file watch list size must stay unchanged after clone is cleared",
                2, watchList.getCopyOfFileWatchList().size());
    }

    /**
     * Directly test the private {@code convertToFile} logic via the public path
     * (setMainURL / addToWatchList) for a file URL containing encoded characters.
     */
    @Test
    public void testConvertToFileHandlesEncodedPath() throws Exception {
        // Create a file with a space in its name to force URL encoding
        File spacedFile = new File(tempFile1.getParentFile(),
                "spaced name " + System.nanoTime() + ".tmp");
        assertTrue("Failed to create file with spaces", spacedFile.createNewFile());

        try {
            URL url = spacedFile.toURI().toURL(); // URL will contain %20
            watchList.addToWatchList(url);

            List<File> watched = watchList.getCopyOfFileWatchList();
            assertEquals("One file should be watched", 1, watched.size());
            assertEquals("Decoded file path must match original",
                    spacedFile.getAbsolutePath(),
                    watched.get(0).getAbsolutePath());
        } finally {
            spacedFile.delete();
        }
    }
}
