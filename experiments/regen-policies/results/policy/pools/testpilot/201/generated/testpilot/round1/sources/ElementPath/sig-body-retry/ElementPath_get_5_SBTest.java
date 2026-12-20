package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link ElementPath#get(int)}.
 *
 * The original test used {@code path.add(String)} which is not present in the
 * version of {@code ElementPath} used in this kata.  To keep the test robust
 * across different Logback versions we populate the {@code ElementPath}
 * instance via reflection – either by setting its internal list field directly
 * or by invoking a private {@code add(String)} method if it exists.
 */
public class ElementPath_get_5_SBTest {

    @Test
    public void testGet() throws Exception {
        // create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Populate the path using reflection so the test works regardless of the
        // concrete API (add(String) may be private, package‑private or absent).
        boolean populated = false;

        // 1. Try to set a field named "path" (the typical internal list name)
        try {
            Field field = ElementPath.class.getDeclaredField("path");
            field.setAccessible(true);
            List<String> internal = new ArrayList<>();
            internal.add("first");
            internal.add("second");
            field.set(path, internal);
            populated = true;
        } catch (NoSuchFieldException ignored) {
            // field not found – fall back to method invocation
        }

        // 2. If the field approach failed, try to invoke a method named "add"
        if (!populated) {
            try {
                Method addMethod = ElementPath.class.getDeclaredMethod("add", String.class);
                addMethod.setAccessible(true);
                addMethod.invoke(path, "first");
                addMethod.invoke(path, "second");
                populated = true;
            } catch (NoSuchMethodException ignored) {
                // method not found – as a last resort, try a method named "push"
            }
        }

        // 3. If still not populated, try a method named "push"
        if (!populated) {
            try {
                Method pushMethod = ElementPath.class.getDeclaredMethod("push", String.class);
                pushMethod.setAccessible(true);
                pushMethod.invoke(path, "first");
                pushMethod.invoke(path, "second");
                populated = true;
            } catch (NoSuchMethodException ignored) {
                // No known way to populate – the test cannot proceed
                fail("Unable to populate ElementPath instance via reflection.");
            }
        }

        // verify that get(int) returns the expected element for valid indices
        assertEquals("first", path.get(0));
        assertEquals("second", path.get(1));

        // verify that an out‑of‑range index results in IndexOutOfBoundsException
        try {
            path.get(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException e) {
            // expected exception – test passes
        }
    }
}
