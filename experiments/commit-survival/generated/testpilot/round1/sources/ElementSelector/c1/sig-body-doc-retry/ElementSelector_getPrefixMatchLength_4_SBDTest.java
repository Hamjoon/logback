package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SBDTest {

    /**
     * Helper that adds the supplied element names to an {@link ElementPath}
     * using reflection. This works regardless of the exact public API
     * (e.g. {@code addElement}, {@code add}, or direct field access) that the
     * version of Logback under test provides.
     */
    private static void addElements(ElementPath path, String... elements) {
        for (String e : elements) {
            try {
                // try the most common public method first
                Method m = ElementPath.class.getMethod("addElement", String.class);
                m.invoke(path, e);
                continue;
            } catch (NoSuchMethodException ignored) {
                // fall‑through
            } catch (Exception ex) {
                throw new RuntimeException("Failed to invoke addElement on ElementPath", ex);
            }

            try {
                Method m = ElementPath.class.getMethod("add", String.class);
                m.invoke(path, e);
                continue;
            } catch (NoSuchMethodException ignored) {
                // fall‑through
            } catch (Exception ex) {
                throw new RuntimeException("Failed to invoke add on ElementPath", ex);
            }

            // As a last resort, manipulate the internal list directly
            try {
                Field f = ElementPath.class.getDeclaredField("elements");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<String> list = (List<String>) f.get(path);
                list.add(e);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to add element to ElementPath", ex);
            }
        }
    }

    @Test
    public void testGetPrefixMatchLength() {
        // 1. Normal full match
        ElementSelector selectorFull = new ElementSelector("a/b/c");
        ElementPath pathFull = new ElementPath();
        addElements(pathFull, "a", "b", "c");
        assertEquals("Full prefix match should be 3", 3,
                selectorFull.getPrefixMatchLength(pathFull));

        // 2. Partial match (different length, common prefix of length 2)
        ElementSelector selectorPartial = new ElementSelector("a/b/c/d");
        ElementPath pathPartial = new ElementPath();
        addElements(pathPartial, "a", "b", "x");
        assertEquals("Partial prefix match should be 2", 2,
                selectorPartial.getPrefixMatchLength(pathPartial));

        // 3. No match at all
        ElementSelector selectorNone = new ElementSelector("x/y/z");
        ElementPath pathNone = new ElementPath();
        addElements(pathNone, "a", "b");
        assertEquals("No common prefix should yield 0", 0,
                selectorNone.getPrefixMatchLength(pathNone));

        // 4. Null argument – should safely return 0
        assertEquals("Null argument should yield 0", 0,
                selectorFull.getPrefixMatchLength(null));

        // 5. Empty selector (no parts) – any path yields 0
        ElementSelector selectorEmpty = new ElementSelector("");
        ElementPath anyPath = new ElementPath();
        addElements(anyPath, "anything");
        assertEquals("Empty selector should yield 0", 0,
                selectorEmpty.getPrefixMatchLength(anyPath));

        // 6. Empty path – any selector yields 0
        ElementPath emptyPath = new ElementPath(); // no elements added
        assertEquals("Empty path should yield 0", 0,
                selectorFull.getPrefixMatchLength(emptyPath));
    }
}
