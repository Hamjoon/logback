package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#buildClone()}.
 */
public class ConfigurationWatchList_buildClone_1_STest {

    @Test
    public void testBuildClone() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a ConfigurationWatchList and populate it
        // ------------------------------------------------------------
        ConfigurationWatchList original = new ConfigurationWatchList();
        original.setRefreshPeriod(12345L);
        original.addFile("src/test/resources/logback-test1.xml");
        original.addFile("src/test/resources/logback-test2.xml");

        // ------------------------------------------------------------
        // Act – build a clone
        // ------------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // ------------------------------------------------------------
        // Assert – the clone is a different instance
        // ------------------------------------------------------------
        assertNotSame("Clone should be a different object", original, clone);

        // ------------------------------------------------------------
        // Assert – simple scalar properties are copied correctly
        // ------------------------------------------------------------
        assertEquals("Refresh period must be copied", original.getRefreshPeriod(), clone.getRefreshPeriod());

        // ------------------------------------------------------------
        // Assert – the list of watched URLs is copied (same content, different list object)
        // ------------------------------------------------------------
        List<URL> originalList = original.getCopyOfFileWatchList();
        List<URL> cloneList    = clone.getCopyOfFileWatchList();

        assertNotSame("The internal list objects must be different", originalList, cloneList);
        assertThat("Clone must contain the same URLs as the original",
                cloneList, Matchers.containsInAnyOrder(originalList.toArray()));

        // ------------------------------------------------------------
        // Assert – modifications to the original after cloning do NOT affect the clone
        // ------------------------------------------------------------
        original.addFile("src/test/resources/logback-test3.xml");
        List<URL> updatedOriginalList = original.getCopyOfFileWatchList();

        // The clone's list should stay unchanged
        assertEquals("Clone's list size must stay unchanged after original is modified",
                2, cloneList.size());
        assertThat("Clone's list must still contain only the first two URLs",
                cloneList, Matchers.containsInAnyOrder(
                        originalList.get(0), originalList.get(1)));

        // Ensure the new URL is present only in the original list
        assertEquals("Original list should now contain three entries", 3, updatedOriginalList.size());
        assertThat("Original list must contain the newly added URL",
                updatedOriginalList, Matchers.hasItem(
                        new URL("file", "", "src/test/resources/logback-test3.xml")));
    }
}
