package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#getScopeStr()}.
 *
 * The test verifies two behaviours:
 * <ul>
 *   <li>When the {@code scope} property has not been set, {@code getScopeStr()} returns {@code null}.</li>
 *   <li>After the {@code scope} property is set (via the public setter if present, otherwise via reflection),
 *       {@code getScopeStr()} returns the exact string that was set.</li>
 * </ul>
 */
public class InsertFromJNDIModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh model instance.
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // 1. Default state – no scope has been defined.
        // The contract of InsertFromJNDIModel is that an unset scope yields null.
        assertNull("Scope string should be null before any value is set", model.getScopeStr());

        // 2. Set a concrete scope value.
        // Prefer the public setter if it exists; otherwise fall back to reflection.
        boolean valueSet = false;

        // Try the conventional setter name used by Logback (setScopeStr).
        try {
            model.getClass()
                 .getMethod("setScopeStr", String.class)
                 .invoke(model, "context");
            valueSet = true;
        } catch (NoSuchMethodException ignored) {
            // ignore – try alternative name
        }

        // If the above failed, try a generic "setScope" name.
        if (!valueSet) {
            try {
                model.getClass()
                     .getMethod("setScope", String.class)
                     .invoke(model, "context");
                valueSet = true;
            } catch (NoSuchMethodException ignored) {
                // ignore – will fall back to field access
            }
        }

        // If no public setter is available, manipulate the private field directly.
        if (!valueSet) {
            // The field may be declared in this class or a superclass.
            Field scopeField = findFieldRecursively(model.getClass(), "scope");
            if (scopeField == null) {
                // Some versions use a different field name.
                scopeField = findFieldRecursively(model.getClass(), "scopeStr");
            }
            if (scopeField == null) {
                throw new NoSuchFieldException("Neither 'scope' nor 'scopeStr' field could be found");
            }
            scopeField.setAccessible(true);
            scopeField.set(model, "context");
        }

        // Verify that the getter now returns the value we set.
        assertEquals("Scope string should reflect the value that was set",
                     "context", model.getScopeStr());
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name to look for
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findFieldRecursively(Class<?> clazz, String name) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
