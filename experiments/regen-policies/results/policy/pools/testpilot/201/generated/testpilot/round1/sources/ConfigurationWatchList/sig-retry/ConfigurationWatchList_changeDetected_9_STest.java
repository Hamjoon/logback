package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;

import static org.junit.Assert.*;

public class ConfigurationWatchList_changeDetected_9_STest {

    @Test
    public void testChangeDetected() throws Exception {
        // 1. Create a temporary configuration file
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        // 2. Write initial content to the file
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("<configuration></configuration>");
        }

        // 3. Mock a Logback Context (required by the watch list)
        Context mockContext = Mockito.mock(Context.class);

        // 4. Build a ConfigurationWatchList using the no‑arg constructor
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        watchList.setContext(mockContext);
        watchList.setMainWatchURL(tempFile.getAbsolutePath()); // main config file
        watchList.setRefreshPeriod(0L);                         // check on every call
        // make sure the file is registered for watching
        watchList.addFile(tempFile.getAbsolutePath());

        // 5. Initialise internal state (populate the last‑modified map)
        watchList.start();

        // 6. No change has been made yet – changeDetected() should return null
        assertNull("No change should be detected initially", watchList.changeDetected());

        // 7. Modify the file to trigger a change detection
        //    Ensure the file's last‑modified timestamp actually changes
        Thread.sleep(10);
        try (FileWriter writer = new FileWriter(tempFile, true)) {
            writer.write("\n<!-- change -->");
        }

        // 8. Now changeDetected() should return the file that changed
        File changedFile = watchList.changeDetected();
        assertNotNull("A change should be detected after the file is modified", changedFile);
        assertEquals("The detected file should be the temporary file we modified",
                tempFile.getAbsolutePath(),
                changedFile.getAbsolutePath());
    }
}
