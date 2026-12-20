package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Tests for {@link Model#duplicate(Model)}.
 */
public class Model_duplicate_1_STest {

    @Test
    public void testDuplicate() throws Exception {
        // create a fresh Model instance
        Model original = new Model();

        // Populate every *non‑static, non‑final* field with a deterministic value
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
            } else if (Collection.class.isAssignableFrom(type)) {
                // use a simple ArrayList for any collection type
                List<String> list = new ArrayList<>();
                list.add("elem");
                field.set(original, list);
            } else if (Map.class.isAssignableFrom(type)) {
                Map<String, Integer> map = new HashMap<>();
                map.put("key", 99);
                field.set(original, map);
            } else {
                // for any other reference type, just store a new generic Object
                field.set(original, new Object());
            }
        }

        // invoke the method under test
        Model copy = Model.duplicate(original);

        // basic sanity checks
        assertNotNull("duplicate should not return null", copy);
        assertNotSame("duplicate should return a different instance", original, copy);
        assertEquals("duplicate should preserve the runtime class", original.getClass(), copy.getClass());

        // verify that each field has been copied correctly
        for (Field field : Model.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue; // static fields are not part of the instance state
            }
            field.setAccessible(true);
            Object originalValue = field.get(original);
            Object copyValue = field.get(copy);
            Class<?> type = field.getType();

            if (type.isPrimitive()
                    || type == String.class
                    || Number.class.isAssignableFrom(type)
                    || type == Boolean.class
                    || type == Character.class) {
                // immutable / value types – should be equal
                assertEquals("Field '" + field.getName() + "' should be equal after duplication",
                        originalValue, copyValue);
            } else if (Collection.class.isAssignableFrom(type)) {
                // collections – should be equal in content but not the same instance
                assertNotSame("Collection field '" + field.getName() + "' should be a new instance",
                        originalValue, copyValue);
                assertThat("Collection field '" + field.getName() + "' should contain the same elements",
                        (Collection<?>) copyValue, containsInAnyOrder(((Collection<?>) originalValue).toArray()));
            } else if (Map.class.isAssignableFrom(type)) {
                // maps – new instance, same entries
                assertNotSame("Map field '" + field.getName() + "' should be a new instance",
                        originalValue, copyValue);
                assertEquals("Map field '" + field.getName() + "' should contain the same entries",
                        originalValue, copyValue);
            } else {
                // for any other reference type we at least expect the reference not to be the same
                // (deep copy semantics are not guaranteed for arbitrary objects)
                if (originalValue != null) {
                    assertNotSame("Field '" + field.getName() + "' should not be the same reference after duplication",
                            originalValue, copyValue);
                }
            }
        }

        // additionally verify that passing null returns null
        assertNull("duplicate(null) should return null", Model.duplicate(null));
    }
}
