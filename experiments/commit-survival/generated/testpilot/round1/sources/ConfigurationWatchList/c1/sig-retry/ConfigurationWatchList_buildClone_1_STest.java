package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#buildClone()}.
 *
 * The original test used API that is not present in the version of
 * {@code ConfigurationWatchList} available on the class‑path (e.g. {@code addFile(String)}
 * and {@code getRefreshPeriod()}).  This fixed version adapts to the actual public API:
 *
 * <ul>
 *   <li>Files are added via {@code addFile(File)}.</li>
 *   <li>The watched list is obtained as {@code List<File>} (not {@code List<URL>}).</li>
 *   <li>The refresh period is verified via reflection because the getter is not public.</li>
 * </ul>
 */
public class ConfigurationWatchList_buildClone_1_STest {

    @Test
    public void testBuildClone() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a ConfigurationWatchList and populate it
        // ------------------------------------------------------------
        ConfigurationWatchList original = new ConfigurationWatchList();
        // set refresh period (public setter exists)
        original.setRefreshPeriod(12_345L);

        // add files (public addFile(File) exists)
        original.addFile(new File("src/test/resources/logback-test1.xml"));
        original.addFile(new File("src/test/resources/logback-test2.xml"));

        // ------------------------------------------------------------
        // Act – build a clone
        // ------------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // ------------------------------------------------------------
        // Assert – the clone is a different instance
        // ------------------------------------------------------------
        assertNotSame("Clone should be a different object", original, clone);

        // ------------------------------------------------------------
        // Assert – scalar properties are copied (refresh period)
        // ------------------------------------------------------------
        long originalRefresh = (Long) getPrivateField(original, "refreshPeriod");
        long cloneRefresh    = (Long) getPrivateField(clone,    "refreshPeriod");
        assertEquals("Refresh period must be copied", originalRefresh, cloneRefresh);

        // ------------------------------------------------------------
        // Assert – the list of watched files is copied (same content, different list object)
        // ------------------------------------------------------------
        List<File> originalList = original.getCopyOfFileWatchList();
        List<File> cloneList    = clone.getCopyOfFileWatchList();

        assertNotSame("The internal list objects must be different", originalList, cloneList);
        assertThat("Clone must contain the same Files as the original",
                cloneList, Matchers.containsInAnyOrder(originalList.toArray()));

        // ------------------------------------------------------------
        // Assert – modifications to the original after cloning do NOT affect the clone
        // ------------------------------------------------------------
        original.addFile(new File("src/test/resources/logback-test3.xml"));
        List<File> updatedOriginalList = original.getCopyOfFileWatchList();

        // The clone's list should stay unchanged
        assertEquals("Clone's list size must stay unchanged after original is modified",
                2, cloneList.size());
        assertThat("Clone's list must still contain only the first two Files",
                cloneList, Matchers.containsInAnyOrder(
                        originalList.get(0), originalList.get(1)));

        // Ensure the new File is present only in the original list
        assertEquals("Original list should now contain three entries", 3, updatedOriginalList.size());
        assertThat("Original list must contain the newly added File",
                updatedOriginalList, Matchers.hasItem(
                        new File("src/test/resources/logback-test3.xml")));
    }

    /**
     * Utility to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
