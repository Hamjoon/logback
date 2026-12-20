package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#buildClone()}.
 * The test verifies that the clone is a distinct instance and that the
 * internal list of files is deep‑copied (modifications to one list do
 * not affect the other).
 *
 * NOTE: The {@code ConfigurationWatchList} API in the version used by the
 * test suite does not expose public setters/getters for the scalar
 * properties (refresh period and reconfigure‑on‑change flag).  Therefore
 * this test focuses on the deep‑copy behaviour of the file watch list,
 * which is the essential contract of {@code buildClone()}.
 */
public class ConfigurationWatchList_buildClone_1_STest {

    @Test
    public void testBuildClone() {
        // -----------------------------------------------------------------
        // Arrange – create an original ConfigurationWatchList and populate it
        // -----------------------------------------------------------------
        ConfigurationWatchList original = new ConfigurationWatchList();
        original.addFile(new File("file1.xml"));
        original.addFile(new File("file2.xml"));

        // -----------------------------------------------------------------
        // Act – build a clone
        // -----------------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // -----------------------------------------------------------------
        // Assert – the clone is a different object
        // -----------------------------------------------------------------
        assertNotSame("clone must be a different instance", original, clone);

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
        original.addFile(new File("file3.xml"));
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
        clone.addFile(new File("file4.xml"));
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
