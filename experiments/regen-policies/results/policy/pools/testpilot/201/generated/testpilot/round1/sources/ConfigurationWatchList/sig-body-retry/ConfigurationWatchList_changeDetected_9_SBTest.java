package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.PrintWriter;
import java.io.FileWriter;

/**
 * Tests for {@link ConfigurationWatchList#changeDetected()}.
 */
public class ConfigurationWatchList_changeDetected_9_SBTest {

    @Test
    public void testChangeDetected() throws Exception {
        // 1. Create a temporary configuration file.
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        try (PrintWriter pw = new PrintWriter(tempFile)) {
            pw.println("<configuration></configuration>");
        }

        // 2. Build a ConfigurationWatchList and register the file.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        // give the watch list a context – required by the implementation
        watchList.setContext(new ContextBase());
        // register the file using the API that is actually available
        watchList.addFile(tempFile.getAbsolutePath());

        // 3. No change should be reported immediately after registration.
        assertNull("No change should be detected right after registration",
                watchList.changeDetected());

        // 4. Modify the file – ensure the OS registers a different timestamp.
        Thread.sleep(1000); // guarantee a different lastModified value
        try (PrintWriter pw = new PrintWriter(new FileWriter(tempFile, true))) {
            pw.println("<!-- modification -->");
        }

        // 5. Now changeDetected() must return the file that changed.
        File changed = watchList.changeDetected();
        assertNotNull("A change should be detected after the file is modified", changed);
        assertEquals("The returned file should be the one we modified",
                tempFile.getAbsolutePath(), changed.getAbsolutePath());
    }
}
