package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link ConfigurationWatchList#hasAtLeastOneWatchableFile()}.
 * The test verifies that the method returns {@code false} when no files have been
 * registered and {@code true} after a watchable file is added.
 */
public class ConfigurationWatchList_hasAtLeastOneWatchableFile_13_SBTest {

    @Test
    public void testHasAtLeastOneWatchableFile() throws IOException {
        // Arrange: create a mock Context required by the constructor.
        Context mockContext = Mockito.mock(Context.class);
        ConfigurationWatchList watchList = new ConfigurationWatchList(mockContext);

        // Initially the watch list should be empty.
        assertFalse("Watch list should be empty initially",
                watchList.hasAtLeastOneWatchableFile());

        // Create a temporary file that will act as a watchable configuration file.
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        // Act: add the temporary file to the watch list.
        // ConfigurationWatchList provides an addFile(String) overload.
        watchList.addFile(tempFile.getAbsolutePath());

        // Assert: now the watch list contains at least one watchable file.
        assertTrue("Watch list should report at least one watchable file after addition",
                watchList.hasAtLeastOneWatchableFile());
    }
}
