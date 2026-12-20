package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 */
public class ElementPath_getCopyOfPartList_3_STest {

    @Test
    public void testGetCopyOfPartList() {
        // Create a fresh ElementPath – it should start empty.
        ElementPath path = new ElementPath();
        List<String> emptyCopy = path.getCopyOfPartList();
        assertTrue("Copy of an empty path must be empty", emptyCopy.isEmpty());

        // Populate the path.
        path.addElement("root");
        path.addElement("child");

        // Obtain a copy and verify its contents and order.
        List<String> copy = path.getCopyOfPartList();
        assertThat("Copy must contain the added elements in order",
                copy, Matchers.contains("root", "child"));

        // Mutate the returned list and ensure the internal state of ElementPath is untouched.
        copy.add("extra");
        List<String> afterMutation = path.getCopyOfPartList();
        assertThat("Internal list must not be affected by modifications to the copy",
                afterMutation, Matchers.not(Matchers.hasItem("extra")));
        assertEquals("Internal list size must remain unchanged after external mutation",
                2, afterMutation.size());
    }
}
