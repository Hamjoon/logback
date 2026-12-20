package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Fixed test for {@link ElementSelector#getTailMatchLength(ElementPath)}.
 *
 * The original test used {@code ElementPath.addElement(String)} which is not
 * part of the public API in the version of Logback bundled with the
 * evaluation environment.  To keep the test independent of the concrete
 * implementation we add the elements via reflection, which works for both
 * older and newer releases (public, protected or package‑private method).
 */
public class ElementSelector_getTailMatchLength_2_SDTest {

    /**
     * Helper that adds the supplied element names to the given {@link ElementPath}
     * using reflection.  If the underlying method is not present the test will
     * fail with a clear message.
     */
    private static void addElements(ElementPath path, String... elements) {
        try {
            Method addElement = ElementPath.class.getDeclaredMethod("addElement", String.class);
            addElement.setAccessible(true);
            for (String e : elements) {
                addElement.invoke(path, e);
            }
        } catch (NoSuchMethodException nsme) {
            fail("ElementPath does not have an addElement(String) method: " + nsme);
        } catch (Exception ex) {
            fail("Failed to add elements to ElementPath via reflection: " + ex);
        }
    }

    @Test
    public void testGetTailMatchLength() {
        // Build an ElementPath representing: x/a/b/c
        ElementPath path = new ElementPath();
        addElements(path, "x", "a", "b", "c");

        // Exact match – tail length should be 3 (a/b/c)
        ElementSelector selectorExact = new ElementSelector("a/b/c");
        assertEquals("Exact tail match failed", 3, selectorExact.getTailMatchLength(path));

        // Partial match – tail length should be 2 (b/c)
        ElementSelector selectorPartial = new ElementSelector("b/c");
        assertEquals("Partial tail match failed", 2, selectorPartial.getTailMatchLength(path));

        // No match – tail length should be 0
        ElementSelector selectorNone = new ElementSelector("d/e");
        assertEquals("No tail match should return 0", 0, selectorNone.getTailMatchLength(path));
    }
}
