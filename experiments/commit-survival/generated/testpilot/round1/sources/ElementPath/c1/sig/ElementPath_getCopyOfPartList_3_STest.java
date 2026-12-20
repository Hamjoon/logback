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
        // Arrange: create an ElementPath and populate it with a few elements.
        ElementPath path = new ElementPath();
        path.addElement("alpha");
        path.addElement("beta");
        path.addElement("gamma");

        // Act: obtain a copy of the internal part list.
        List<String> copy = path.getCopyOfPartList();

        // Assert: the copy contains the same elements in the same order.
        assertThat(copy, Matchers.contains("alpha", "beta", "gamma"));
        // The returned list must be a different instance from the internal list.
        assertNotSame(copy, path.getCopyOfPartList());

        // Modify the returned list and verify that the original ElementPath is unaffected.
        copy.add("delta");
        assertEquals("Original path should still have three elements", 3, path.getCopyOfPartList().size());
        assertThat(path.getCopyOfPartList(), Matchers.contains("alpha", "beta", "gamma"));

        // A subsequent call should still return a fresh copy reflecting the unchanged state.
        List<String> secondCopy = path.getCopyOfPartList();
        assertThat(secondCopy, Matchers.contains("alpha", "beta", "gamma"));
        assertNotSame(copy, secondCopy);
    }
}
