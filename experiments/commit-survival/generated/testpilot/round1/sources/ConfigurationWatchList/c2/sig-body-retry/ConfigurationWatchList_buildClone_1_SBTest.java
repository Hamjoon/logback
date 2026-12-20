package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Fixed test for {@link ConfigurationWatchList#buildClone()}.
 *
 * The original test used non‑existent getter methods
 * {@code getFileWatchList()} and {@code getLastModifiedList()}.
 * Those fields are package‑private in the Logback version used,
 * therefore we access them via reflection.
 */
public class ConfigurationWatchList_buildClone_1_SBTest {

    @Test
    public void testBuildClone() throws Exception {
        // ----- arrange -------------------------------------------------------
        ConfigurationWatchList original = new ConfigurationWatchList();

        // set mainURL via reflection (no public setter)
        URL mainUrl = new URL("file:/tmp/main.xml");
        Field mainUrlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainUrlField.setAccessible(true);
        mainUrlField.set(original, mainUrl);

        // prepare file watch list
        List<File> files = new ArrayList<>();
        files.add(new File("src/test/resources/file1.xml"));
        files.add(new File("src/test/resources/file2.xml"));
        Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileWatchListField.setAccessible(true);
        fileWatchListField.set(original, new ArrayList<>(files));

        // prepare last‑modified list
        List<Long> lastModified = new ArrayList<>();
        lastModified.add(123L);
        lastModified.add(456L);
        Field lastModifiedField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lastModifiedField.setAccessible(true);
        lastModifiedField.set(original, new ArrayList<>(lastModified));

        // ----- act -----------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // ----- assert --------------------------------------------------------
        // main URL must be equal
        assertEquals(mainUrl, clone.getMainURL());

        // file watch list must be equal but not the same instance
        List<File> cloneFileWatchList = getFieldValue(clone, "fileWatchList");
        List<File> originalFileWatchList = getFieldValue(original, "fileWatchList");
        assertEquals(files, cloneFileWatchList);
        assertNotSame(originalFileWatchList, cloneFileWatchList);

        // last‑modified list must be equal but not the same instance
        List<Long> cloneLastModified = getFieldValue(clone, "lastModifiedList");
        List<Long> originalLastModified = getFieldValue(original, "lastModifiedList");
        assertEquals(lastModified, cloneLastModified);
        assertNotSame(originalLastModified, cloneLastModified);

        // modifications to the original after cloning must not affect the clone
        originalFileWatchList.add(new File("src/test/resources/file3.xml"));
        originalLastModified.add(789L);
        assertEquals(2, cloneFileWatchList.size());
        assertEquals(2, cloneLastModified.size());
    }

    /**
     * Utility method that reads a private field (named {@code fieldName})
     * from a {@link ConfigurationWatchList} instance via reflection.
     *
     * @param instance the object to read from
     * @param fieldName the name of the field
     * @param <T> the expected type of the field
     * @return the field value
     * @throws RuntimeException if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static <T> T getFieldValue(ConfigurationWatchList instance, String fieldName) {
        try {
            Field f = ConfigurationWatchList.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(instance);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "'", e);
        }
    }
}
