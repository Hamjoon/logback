package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#getCopyOfFileWatchList()}.
 * The test verifies that the method returns a fresh copy of the internal
 * watch list, that modifications to the returned list do not affect the
 * original list, and that successive calls produce distinct list instances.
 */
public class ConfigurationWatchList_getCopyOfFileWatchList_6_SBTest {

    @Test
    public void testGetCopyOfFileWatchList() throws Exception {
        // Arrange: create a watch list and add a temporary file
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        File tempFile = File.createTempFile("cwl-test", ".tmp");
        tempFile.deleteOnExit();

        // The public API of ConfigurationWatchList in the current version
        // accepts a file name (String) rather than a File object.
        watchList.addFile(tempFile.getAbsolutePath());

        // Act: obtain a copy of the internal list
        List<File> copy1 = watchList.getCopyOfFileWatchList();

        // Assert: the copy reflects the added file
        assertThat(copy1, Matchers.hasSize(1));
        assertThat(copy1, Matchers.contains(tempFile));

        // The returned list must be a new instance (not the internal list)
        List<File> copy2 = watchList.getCopyOfFileWatchList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Modify the first copy and ensure the internal list is unchanged
        copy1.clear();
        List<File> afterModification = watchList.getCopyOfFileWatchList();
        assertThat("Internal list should remain unchanged after external modification",
                afterModification, Matchers.hasSize(1));
        assertThat(afterModification, Matchers.contains(tempFile));
    }
}
