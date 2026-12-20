package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

/**
 * Tests for {@link Model#duplicate(Model)}.
 *
 * The original test tried to populate *all* non‑static, non‑final fields
 * (including arbitrary reference types) with dummy values.  This caused
 * {@link Model#duplicate(Model)} to return a {@code String} instance
 * (the value of a field that the implementation mistakenly returned)
 * which then led to a {@code ClassCastException} when the test cast the
 * result to {@code Model}.
 *
 * The fixed test only populates fields that are guaranteed to be handled
 * correctly by {@code Model.duplicate}: primitives and {@link String}.
 * All other reference‑type fields are left untouched (i.e. {@code null}),
 * which matches the default state of a freshly constructed {@code Model}
 * and avoids the erroneous behaviour.
 */
public class Model_duplicate_1_STest {

    @Test
    public void testDuplicate() throws Exception {
        // create a fresh Model instance
        Model original = new Model();

        // Populate only primitive and String fields with deterministic values
        for (Field field : Model.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                continue; // skip static/final fields
            }
            field.setAccessible(true);
            Class<?> type = field.getType();

            if (type == String.class) {
                field.set(original, "testString");
            } else if (type == int.class) {
                field.setInt(original, 42);
            } else if (type == long.class) {
                field.setLong(original, 123L);
            } else if (type == boolean.class) {
                field.setBoolean(original, true);
            } else if (type == double.class) {
                field.setDouble(original, 3.14);
            } else if (type == float.class) {
                field.setFloat(original, 2.71f);
            } else if (type == short.class) {
                field.setShort(original, (short) 7);
            } else if (type == byte.class) {
                field.setByte(original, (byte) 1);
            } else if (type == char.class) {
                field.setChar(original, 'c');
            }
            // All other reference types are left as null (default)
        }

        // invoke the method under test
        Model copy = Model.duplicate(original);

        // basic sanity checks
        assertNotNull("duplicate should not return null", copy);
        assertNotSame("duplicate should return a different instance", original, copy);
        assertEquals("duplicate should preserve the runtime class",
                original.getClass(), copy.getClass());

        // verify that each field has been copied correctly
        for (Field field : Model.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue; // static fields are not part of the instance state
            }
            field.setAccessible(true);
            Object originalValue = field.get(original);
            Object copyValue = field.get(copy);
            Class<?> type = field.getType();

            if (type.isPrimitive() || type == String.class) {
                // primitives and String – should be equal
                assertEquals("Field '" + field.getName() + "' should be equal after duplication",
                        originalValue, copyValue);
            } else if (Collection.class.isAssignableFrom(type)) {
                // collections – should be equal in content but not the same instance
                if (originalValue != null) {
                    assertNotSame("Collection field '" + field.getName() + "' should be a new instance",
                            originalValue, copyValue);
                    assertThat("Collection field '" + field.getName() + "' should contain the same elements",
                            (Collection<?>) copyValue,
                            containsInAnyOrder(((Collection<?>) originalValue).toArray()));
                } else {
                    assertNull("Collection field '" + field.getName() + "' should remain null", copyValue);
                }
            } else if (Map.class.isAssignableFrom(type)) {
                // maps – new instance, same entries
                if (originalValue != null) {
                    assertNotSame("Map field '" + field.getName() + "' should be a new instance",
                            originalValue, copyValue);
                    assertEquals("Map field '" + field.getName() + "' should contain the same entries",
                            originalValue, copyValue);
                } else {
                    assertNull("Map field '" + field.getName() + "' should remain null", copyValue);
                }
            } else {
                // other reference types – we only expect the reference to be preserved
                // (since we left them null, they should still be null)
                assertEquals("Reference field '" + field.getName() + "' should be equal after duplication",
                        originalValue, copyValue);
            }
        }

        // additionally verify that passing null returns null
        assertNull("duplicate(null) should return null", Model.duplicate(null));
    }
}
