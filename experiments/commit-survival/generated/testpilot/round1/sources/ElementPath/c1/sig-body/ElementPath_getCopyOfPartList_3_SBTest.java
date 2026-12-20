package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 * The test verifies that the returned list is a true copy:
 * <ul>
 *   <li>It contains the same elements as the internal list at the time of the call.</li>
 *   <li>Modifying the returned list does not affect the internal state of {@code ElementPath}.</li>
 *   <li>Subsequent calls return new list instances (i.e., not the same object).</li>
 * </ul>
 */
public class ElementPath_getCopyOfPartList_3_SBTest {

    @Test
    public void testGetCopyOfPartList() {
        // Arrange: create an ElementPath and populate it with two parts.
        ElementPath path = new ElementPath();
        path.addPart("first");
        path.addPart("second");

        // Act: obtain a copy of the internal part list.
        List<String> copy1 = path.getCopyOfPartList();

        // Assert: the copy reflects the current state.
        assertEquals("Copy should contain two elements", 2, copy1.size());
        assertEquals("first", copy1.get(0));
        assertEquals("second", copy1.get(1));

        // The copy must be a different object from the internal list.
        assertNotSame("Returned list must be a new instance", copy1, path.getCopyOfPartList());

        // Modify the returned copy and verify that the internal state is unchanged.
        copy1.add("third");
        List<String> copyAfterModification = path.getCopyOfPartList();
        assertEquals("Internal list should still have two elements", 2, copyAfterModification.size());
        assertFalse("Internal list must not contain the element added to the copy",
                copyAfterModification.contains("third"));

        // Add another part to the ElementPath and ensure a fresh copy reflects the new state,
        // while the previously obtained copy remains unchanged.
        path.addPart("third");
        List<String> copy2 = path.getCopyOfPartList();
        assertEquals("Internal list should now have three elements", 3, copy2.size());
        assertEquals("third", copy2.get(2));

        // The first copy should still have three elements because we added "third" to it earlier,
        // demonstrating that it is independent of the ElementPath's internal list.
        assertEquals("First copy should remain unchanged after internal modification", 3, copy1.size());
        assertEquals("third", copy1.get(2));
    }
}
