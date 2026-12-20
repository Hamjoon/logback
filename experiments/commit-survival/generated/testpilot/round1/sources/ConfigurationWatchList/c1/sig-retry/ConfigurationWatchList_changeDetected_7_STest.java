package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test for {@link ConfigurationWatchList#changeDetected()}.
 *
 * The test creates a temporary file, registers it with a {@link ConfigurationWatchList},
 * forces the refresh period to zero (so the watch list checks the file on every call),
 * and then verifies that {@code changeDetected()} returns {@code false} before the file
 * is modified and {@code true} after the modification. A subsequent call should return
 * {@code false} again because the change has been consumed.
 *
 * This version uses reflection to accommodate possible differences in the
 * {@code ConfigurationWatchList} API (e.g., missing {@code setRefreshPeriod} or
 * {@code addFile} methods) across Logback versions.
 */
public class ConfigurationWatchList_changeDetected_7_STest {

    @Test
    public void testChangeDetected() throws IOException, InterruptedException, Exception {
        // Create a temporary file and write initial content.
        File tempFile = File.createTempFile("cwl-test-", ".txt");
        tempFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("initial");
        }

        // Initialise the watch list.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // --------------------------------------------------------------------
        // Set the refresh period to zero via reflection (if the method exists).
        // --------------------------------------------------------------------
        try {
            Method setRefreshPeriod = ConfigurationWatchList.class
                    .getMethod("setRefreshPeriod", long.class);
            setRefreshPeriod.invoke(watchList, 0L);
        } catch (NoSuchMethodException ignored) {
            // Fall back to directly setting the private field named "refreshPeriod".
            Field refreshPeriodField = ConfigurationWatchList.class
                    .getDeclaredField("refreshPeriod");
            refreshPeriodField.setAccessible(true);
            refreshPeriodField.setLong(watchList, 0L);
        }

        // ---------------------------------------------------------------
        // Register the temporary file with the watch list (reflectively).
        // ---------------------------------------------------------------
        try {
            Method addFile = ConfigurationWatchList.class
                    .getMethod("addFile", String.class);
            addFile.invoke(watchList, tempFile.getAbsolutePath());
        } catch (NoSuchMethodException e1) {
            try {
                Method addFile = ConfigurationWatchList.class
                        .getMethod("addFile", File.class);
                addFile.invoke(watchList, tempFile);
            } catch (NoSuchMethodException e2) {
                // As a last resort, manipulate the internal list of files directly.
                // The internal field name varies between Logback versions; we try a few.
                Field filesField = null;
                for (String possibleName : new String[]{"files", "fileWatchers", "watchedFiles"}) {
                    try {
                        filesField = ConfigurationWatchList.class.getDeclaredField(possibleName);
                        break;
                    } catch (NoSuchFieldException ignored) {
                        // try next name
                    }
                }
                if (filesField == null) {
                    throw new IllegalStateException("Unable to locate a field to register files in ConfigurationWatchList");
                }
                filesField.setAccessible(true);
                Object collection = filesField.get(watchList);
                // The collection is typically a java.util.List or Set.
                // Use reflection to add the file path.
                Method addMethod = collection.getClass().getMethod("add", Object.class);
                addMethod.invoke(collection, tempFile.getAbsolutePath());
            }
        }

        // First call establishes the baseline – we ignore its result.
        watchList.changeDetected();

        // No change should be reported yet.
        assertFalse("No change should be detected before the file is modified",
                watchList.changeDetected());

        // Modify the file (ensure the OS updates the last‑modified timestamp).
        Thread.sleep(10); // tiny pause to guarantee a different timestamp
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("modified");
        }

        // Now the watch list must detect the change.
        assertTrue("Change should be detected after the file is modified",
                watchList.changeDetected());

        // After the change has been reported, the next call should be false again.
        assertFalse("Subsequent call should not report the same change again",
                watchList.changeDetected());
    }
}
