package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link ConfigurationWatchList#addToWatchList(java.net.URL)}.
 *
 * The original test accessed non‑public methods {@code getWatchList()} and
 * {@code getFileWatchdogs()}. Those methods are package‑private in the
 * Logback source, therefore they are not visible from the test class.
 *
 * This fixed version uses reflection to read the private fields that back
 * those methods, keeping the original intent of the test while allowing it
 * to compile and run.
 */
public class ConfigurationWatchList_addToWatchList_4_SBTest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Create a temporary file that will act as a configuration file.
        File tempFile = File.createTempFile("logback-test-", ".xml");
        tempFile.deleteOnExit();
        // Use the canonical file for reliable equality checks.
        tempFile = tempFile.getCanonicalFile();

        // Convert the file to a URL (the method under test expects a URL).
        URL fileUrl = tempFile.toURI().toURL();

        // Instantiate the class under test.
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // Invoke the method under test.
        watchList.addToWatchList(fileUrl);

        // -----------------------------------------------------------------
        // Verify that the internal watch list now contains the file.
        // The field is named "watchList" inside ConfigurationWatchList.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<File> internalWatchList = (List<File>) getPrivateField(watchList, "watchList");
        assertNotNull("Watch list should not be null", internalWatchList);
        assertTrue("Watch list should contain the added file",
                internalWatchList.contains(tempFile));

        // -----------------------------------------------------------------
        // Verify that a watchdog has been created for the file.
        // The map is stored in a private field called "fileWatchdogs".
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<File, ?> fileWatchdogs = (Map<File, ?>) getPrivateField(watchList, "fileWatchdogs");
        assertNotNull("FileWatchdogs map should not be null", fileWatchdogs);
        assertTrue("A FileWatchdog should be registered for the added file",
                fileWatchdogs.containsKey(tempFile));
    }

    /**
     * Utility method to read a private (or package‑private) field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the exact name of the field
     * @return the value stored in the field
     * @throws Exception if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
