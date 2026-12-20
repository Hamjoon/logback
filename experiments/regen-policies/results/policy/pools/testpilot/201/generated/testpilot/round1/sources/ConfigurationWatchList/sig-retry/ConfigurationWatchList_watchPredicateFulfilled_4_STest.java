package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.attribute.FileTime;

import static org.junit.Assert.*;

public class ConfigurationWatchList_watchPredicateFulfilled_4_STest {

    @Test
    public void testWatchPredicateFulfilled() throws Exception {
        // 1. Create a temporary configuration file
        File tempConfig = File.createTempFile("logback-test", ".xml");
        tempConfig.deleteOnExit();

        // Write an initial (minimal) configuration
        try (FileWriter fw = new FileWriter(tempConfig)) {
            fw.write("<configuration></configuration>");
        }

        // 2. Initialise a ConfigurationWatchList and register the temp file
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // The watch list needs a Context for its internal logger; ContextBase is a simple concrete implementation
        watchList.setContext(new ContextBase());

        // Register the file.  In the Logback version used for the kata the public API accepts a File.
        watchList.addFile(tempConfig);

        // 3. The predicate must be *not* fulfilled right after registration
        assertFalse("Predicate should be false before any change", watchList.watchPredicateFulfilled());

        // 4. Modify the file content (and ensure the timestamp changes)
        // Sleep a little to guarantee a different last‑modified time on platforms with coarse granularity
        Thread.sleep(1100);
        try (FileWriter fw = new FileWriter(tempConfig, true)) {
            fw.write("<!-- change to trigger checksum recomputation -->");
        }
        // Force the file system to flush the change (especially on Windows)
        Files.setLastModifiedTime(tempConfig.toPath(),
                FileTime.fromMillis(System.currentTimeMillis()));

        // 5. Now the predicate must be fulfilled because the file checksum differs
        assertTrue("Predicate should be true after the file content changes", watchList.watchPredicateFulfilled());

        // 6. A subsequent call without further changes should return false again
        // (the method updates its internal state after a true result)
        assertFalse("Predicate should reset after being consumed", watchList.watchPredicateFulfilled());
    }
}
