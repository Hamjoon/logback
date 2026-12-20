package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.lang.reflect.Method;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 * The test verifies that the returned list contains the expected elements
 * and that it is a defensive copy (modifying it does not affect the internal state).
 *
 * This version uses reflection to add elements to {@link ElementPath} because
 * the concrete method name varies between Logback versions (e.g. {@code addElement}
 * or {@code add}). Using reflection makes the test robust across those versions.
 */
public class ElementPath_getCopyOfPartList_3_SBTest {

    /**
     * Adds a part to the given {@link ElementPath} using reflection.
     * Tries {@code addElement(String)} first, then falls back to {@code add(String)}.
     *
     * @param path the ElementPath instance
     * @param part the part to add
     */
    private static void addPart(ElementPath path, String part) {
        try {
            // Preferred name in older Logback releases
            Method m = ElementPath.class.getDeclaredMethod("addElement", String.class);
            m.setAccessible(true);
            m.invoke(path, part);
        } catch (NoSuchMethodException e) {
            try {
                // Name used in newer Logback releases
                Method m = ElementPath.class.getDeclaredMethod("add", String.class);
                m.setAccessible(true);
                m.invoke(path, part);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to add part to ElementPath via reflection", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to add part to ElementPath via reflection", e);
        }
    }

    @Test
    public void testGetCopyOfPartList() {
        // ------------------------------------------------------------
        // 1. Build an ElementPath with a known sequence of parts.
        // ------------------------------------------------------------
        ElementPath elementPath = new ElementPath();
        addPart(elementPath, "root");
        addPart(elementPath, "child");
        addPart(elementPath, "grandchild");

        // ------------------------------------------------------------
        // 2. Retrieve a copy and verify its contents.
        // ------------------------------------------------------------
        List<String> copy1 = elementPath.getCopyOfPartList();
        assertThat("Copy should contain the three added parts in order",
                copy1, Matchers.contains("root", "child", "grandchild"));

        // ------------------------------------------------------------
        // 3. Verify that the returned list is a defensive copy.
        //    Mutating the copy must not affect the ElementPath's internal list.
        // ------------------------------------------------------------
        copy1.add("tampered");
        // Obtain a fresh copy from the ElementPath after the mutation.
        List<String> copy2 = elementPath.getCopyOfPartList();

        // The new element "tampered" must not be present in the fresh copy.
        assertThat("Modifying the returned list must not affect the ElementPath",
                copy2, Matchers.not(Matchers.hasItem("tampered")));

        // The fresh copy must still contain exactly the original three parts.
        assertThat("ElementPath must still hold the original parts",
                copy2, Matchers.contains("root", "child", "grandchild"));

        // ------------------------------------------------------------
        // 4. Verify behaviour on an empty ElementPath.
        // ------------------------------------------------------------
        ElementPath emptyPath = new ElementPath();
        List<String> emptyCopy = emptyPath.getCopyOfPartList();
        assertTrue("Copy of an empty ElementPath should be empty", emptyCopy.isEmpty());
    }
}
