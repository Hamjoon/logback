package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the deprecated {@code changeDetected()} method of {@link ConfigurationWatchList}.
 * <p>
 * The original test used public API that is no longer present in recent Logback versions.
 * This version prepares the {@link ConfigurationWatchList} instance via reflection,
 * setting the internal fields that were previously configured through the removed
 * {@code addWatchFile}, {@code setRefreshPeriod}, {@code start} and {@code stop}
 * methods.
 * </p>
 */
public class ConfigurationWatchList_changeDetected_9_SDTest {

    /**
     * Utility to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + name + "' on " + target, e);
        }
    }

    /**
     * Utility to get a (possibly private) field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to get field '" + name + "' from " + target, e);
        }
    }

    @Test
    public void testChangeDetected() throws IOException, InterruptedException {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary file to be watched
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("cwl-test-", ".log");
        tempFile.deleteOnExit();

        // Write initial content
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("initial");
        }

        // -----------------------------------------------------------------
        // 2. Build and initialise the ConfigurationWatchList via reflection
        // -----------------------------------------------------------------
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // set the required Context (used by the base class)
        setField(watchList, "context", new ContextBase());

        // initialise the internal list of files to watch
        List<File> internalWatchList = new ArrayList<>();
        internalWatchList.add(tempFile);
        setField(watchList, "watchList", internalWatchList);

        // force immediate checks (refresh period = 0)
        setField(watchList, "refreshPeriod", 0L);

        // mark the watch list as started – this mimics the effect of start()
        setField(watchList, "started", true);

        // ensure the first check will be performed
        setField(watchList, "lastCheck", 0L);

        // -----------------------------------------------------------------
        // 3. No change should be reported right after initialisation
        // -----------------------------------------------------------------
        assertNull("No change should be detected immediately after start",
                watchList.changeDetected());

        // -----------------------------------------------------------------
        // 4. Modify the file (ensure timestamp granularity)
        // -----------------------------------------------------------------
        Thread.sleep(1100); // guarantee a new modification timestamp
        Files.write(tempFile.toPath(),
                "appended".getBytes(),
                StandardOpenOption.APPEND);

        // -----------------------------------------------------------------
        // 5. The change should now be detected
        // -----------------------------------------------------------------
        File changed = watchList.changeDetected();
        assertNotNull("A change should be detected after the file is modified", changed);
        assertEquals("The reported changed file should be the watched file",
                tempFile.getAbsolutePath(),
                changed.getAbsolutePath());

        // -----------------------------------------------------------------
        // 6. Subsequent call without further modifications should return null
        // -----------------------------------------------------------------
        assertNull("After reporting the change, further calls should return null until next modification",
                watchList.changeDetected());
    }
}
