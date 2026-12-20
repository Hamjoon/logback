package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 */
public class ElementPath_getCopyOfPartList_3_STest {

    /**
     * Populates the given {@link ElementPath} with the supplied elements using reflection.
     * This approach works regardless of the visibility or exact name of the mutating method
     * in {@code ElementPath}.
     */
    private void populatePath(ElementPath path, String... elements) throws Exception {
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internalList = (List<String>) partListField.get(path);
        for (String e : elements) {
            internalList.add(e);
        }
    }

    @Test
    public void testGetCopyOfPartList() throws Exception {
        // Arrange: create an ElementPath and populate it with a few elements.
        ElementPath path = new ElementPath();
        populatePath(path, "alpha", "beta", "gamma");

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
