package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Fixed test for {@link ElementSelector#getPrefixMatchLength(ElementPath)}.
 *
 * The original test used {@code ElementPath.addElement(String)} which is not
 * present in the version of Logback used for the kata.  To build an
 * {@code ElementPath} we now populate its internal list via reflection.
 */
public class ElementSelector_getPrefixMatchLength_4_STest {

    @Test
    public void testGetPrefixMatchLength() throws Exception {
        // selector that expects two elements: configuration/appender
        ElementSelector selector = new ElementSelector("configuration/appender");

        // build a path that contains three elements: configuration, appender, file
        ElementPath path = new ElementPath();
        setPathElements(path, "configuration", "appender", "file");

        // The prefix that matches the selector is the first two elements
        int matchLength = selector.getPrefixMatchLength(path);
        assertEquals("Expected two matching elements", 2, matchLength);

        // A selector that only matches the first element
        ElementSelector selector2 = new ElementSelector("configuration/logger");
        int matchLength2 = selector2.getPrefixMatchLength(path);
        assertEquals("Expected only the first element to match", 1, matchLength2);

        // A selector that does not match any element
        ElementSelector selector3 = new ElementSelector("service");
        int matchLength3 = selector3.getPrefixMatchLength(path);
        assertEquals("Expected no matching elements", 0, matchLength3);
    }

    /**
     * Populates the internal list of {@link ElementPath} with the supplied
     * element names using reflection. This works regardless of the visibility
     * of the {@code addElement} method in the Logback version under test.
     *
     * @param path   the {@code ElementPath} instance to modify
     * @param elems  the element names to set
     * @throws Exception if reflection fails
     */
    private static void setPathElements(ElementPath path, String... elems) throws Exception {
        // The field name used in Logback's ElementPath implementation
        Field elementsField = ElementPath.class.getDeclaredField("elements");
        elementsField.setAccessible(true);
        List<String> list = new ArrayList<>(Arrays.asList(elems));
        elementsField.set(path, list);
    }
}
