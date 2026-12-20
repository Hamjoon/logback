package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#getCopyOfFileWatchList()}.
 * The test verifies that the returned list is a snapshot (a copy) of the
 * internal watch list and that subsequent modifications to the returned list
 * do not affect the internal state of {@link ConfigurationWatchList}.
 */
public class ConfigurationWatchList_getCopyOfFileWatchList_7_STest {

    @Test
    public void testGetCopyOfFileWatchList() throws Exception {
        // Arrange: create a watch list and add two temporary files.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        File tmpFile1 = File.createTempFile("cwl-test-1", ".tmp");
        File tmpFile2 = File.createTempFile("cwl-test-2", ".tmp");
        // Ensure the files are deleted on JVM exit – they are only needed for the test.
        tmpFile1.deleteOnExit();
        tmpFile2.deleteOnExit();

        // The current Logback API provides addFile(File) rather than addFile(String).
        watchList.addFile(tmpFile1);
        watchList.addFile(tmpFile2);

        // Act: obtain a copy of the internal list.
        List<File> copy1 = watchList.getCopyOfFileWatchList();

        // Assert: the copy contains exactly the two files we added.
        assertNotNull("Copy of watch list should not be null", copy1);
        assertEquals("Copy should contain two entries", 2, copy1.size());
        assertTrue("Copy should contain first temp file", copy1.contains(tmpFile1));
        assertTrue("Copy should contain second temp file", copy1.contains(tmpFile2));

        // Act again: modify the returned list and request another copy.
        copy1.clear();
        List<File> copy2 = watchList.getCopyOfFileWatchList();

        // Assert: the internal list was not affected by the clear operation on copy1.
        assertEquals("Internal list should still contain two entries after external modification",
                2, copy2.size());
        assertTrue("Second copy should still contain first temp file", copy2.contains(tmpFile1));
        assertTrue("Second copy should still contain second temp file", copy2.contains(tmpFile2));

        // Additionally, verify that the two copies are distinct objects.
        assertNotSame("Each call should return a new List instance", copy1, copy2);
    }
}
