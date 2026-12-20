package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 *
 * The original test used {@code ElementPath.addElement(String)} which is not
 * present in the current version of {@code ElementPath}.  To keep the test
 * meaningful we populate the internal list via reflection – this is safe
 * because the test resides in the same package and the field name is known.
 */
public class ElementPath_getCopyOfPartList_3_STest {

    /**
     * Helper that injects a list of element names into an {@link ElementPath}
     * instance using reflection.
     *
     * @param path the {@code ElementPath} to populate
     * @param elements the element names to set
     * @throws Exception if reflection fails
     */
    private void setPathElements(ElementPath path, List<String> elements) throws Exception {
        // The internal field name in Logback's ElementPath implementation is
        // "partList".  It is a mutable {@code List<String>}.
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        partListField.set(path, new ArrayList<>(elements));
    }

    @Test
    public void testGetCopyOfPartList() throws Exception {
        // 1. Verify that a fresh ElementPath returns an empty copy.
        ElementPath path = new ElementPath();
        List<String> emptyCopy = path.getCopyOfPartList();
        assertTrue("Copy of an empty path must be empty", emptyCopy.isEmpty());

        // 2. Populate the path via reflection.
        List<String> expected = new ArrayList<>();
        expected.add("root");
        expected.add("child");
        setPathElements(path, expected);

        // 3. Obtain a copy and verify its contents and order.
        List<String> copy = path.getCopyOfPartList();
        assertThat("Copy must contain the added elements in order",
                copy, Matchers.contains("root", "child"));

        // 4. Mutate the returned list and ensure the internal state of ElementPath is untouched.
        copy.add("extra");
        List<String> afterMutation = path.getCopyOfPartList();
        assertThat("Internal list must not be affected by modifications to the copy",
                afterMutation, Matchers.not(Matchers.hasItem("extra")));
        assertEquals("Internal list size must remain unchanged after external mutation",
                2, afterMutation.size());
    }
}
