package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#buildClone()}.
 * The test verifies that the clone is a distinct instance,
 * that scalar properties are copied, and that the internal
 * list of files is deep‑copied (modifications to one list do
 * not affect the other).
 */
public class ConfigurationWatchList_buildClone_1_STest {

    @Test
    public void testBuildClone() {
        // -----------------------------------------------------------------
        // Arrange – create an original ConfigurationWatchList and populate it
        // -----------------------------------------------------------------
        ConfigurationWatchList original = new ConfigurationWatchList();
        original.setRefreshPeriod(123L);
        original.setReconfigureOnChange(true);
        original.addFile("file1.xml");
        original.addFile("file2.xml");

        // -----------------------------------------------------------------
        // Act – build a clone
        // -----------------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // -----------------------------------------------------------------
        // Assert – the clone is a different object
        // -----------------------------------------------------------------
        assertNotSame("clone must be a different instance", original, clone);

        // -----------------------------------------------------------------
        // Assert – scalar properties are copied correctly
        // -----------------------------------------------------------------
        assertEquals("refresh period must be copied",
                original.getRefreshPeriod(), clone.getRefreshPeriod());
        assertEquals("reconfigureOnChange flag must be copied",
                original.isReconfigureOnChange(), clone.isReconfigureOnChange());

        // -----------------------------------------------------------------
        // Assert – the file watch list is copied (deep copy)
        // -----------------------------------------------------------------
        List<File> originalList = original.getCopyOfFileWatchList();
        List<File> cloneList = clone.getCopyOfFileWatchList();

        // Both lists should contain the two files we added
        assertEquals("both lists should have the same size initially", 2, originalList.size());
        assertEquals("clone list should have the same size initially", 2, cloneList.size());
        assertTrue("original list should contain file1.xml",
                originalList.stream().anyMatch(f -> f.getName().equals("file1.xml")));
        assertTrue("clone list should contain file1.xml",
                cloneList.stream().anyMatch(f -> f.getName().equals("file1.xml")));

        // -----------------------------------------------------------------
        // Mutate the original after cloning and verify the clone is unaffected
        // -----------------------------------------------------------------
        original.addFile("file3.xml");
        List<File> originalListAfter = original.getCopyOfFileWatchList();
        List<File> cloneListAfter = clone.getCopyOfFileWatchList();

        assertEquals("original list should now contain three entries", 3, originalListAfter.size());
        assertEquals("clone list must remain unchanged (still two entries)", 2, cloneListAfter.size());
        assertTrue("original list should contain file3.xml",
                originalListAfter.stream().anyMatch(f -> f.getName().equals("file3.xml")));
        assertFalse("clone list must not contain file3.xml",
                cloneListAfter.stream().anyMatch(f -> f.getName().equals("file3.xml")));

        // -----------------------------------------------------------------
        // Mutate the clone and verify the original is unaffected
        // -----------------------------------------------------------------
        clone.addFile("file4.xml");
        List<File> originalListFinal = original.getCopyOfFileWatchList();
        List<File> cloneListFinal = clone.getCopyOfFileWatchList();

        assertEquals("original list must still have three entries", 3, originalListFinal.size());
        assertEquals("clone list must now have three entries", 3, cloneListFinal.size());
        assertTrue("clone list should contain file4.xml",
                cloneListFinal.stream().anyMatch(f -> f.getName().equals("file4.xml")));
        assertFalse("original list must not contain file4.xml",
                originalListFinal.stream().anyMatch(f -> f.getName().equals("file4.xml")));
    }
}
