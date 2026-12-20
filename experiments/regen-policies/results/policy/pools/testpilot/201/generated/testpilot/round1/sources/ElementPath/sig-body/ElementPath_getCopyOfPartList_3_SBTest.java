package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

public class ElementPath_getCopyOfPartList_3_SBTest {

    @Test
    public void testGetCopyOfPartList() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Verify that an empty path returns an empty copy
        List<String> emptyCopy = path.getCopyOfPartList();
        assertTrue("Copy of empty part list should be empty", emptyCopy.isEmpty());

        // Populate the path with a couple of parts
        path.add("first");
        path.add("second");

        // Retrieve a copy and verify its contents
        List<String> copy = path.getCopyOfPartList();
        assertThat("Copy should contain the added parts in order", copy, Matchers.contains("first", "second"));

        // Modify the returned copy
        copy.add("third");

        // Retrieve a new copy from the original path and ensure it has not been affected
        List<String> afterModification = path.getCopyOfPartList();
        assertThat("Original path should not contain the newly added element in the copy", afterModification,
                Matchers.not(Matchers.hasItem("third")));
        assertEquals("Original path should still have exactly two elements", 2, afterModification.size());

        // Ensure that each call returns a distinct list instance
        assertNotSame("Each call to getCopyOfPartList should return a new list instance", copy, afterModification);
    }
}
