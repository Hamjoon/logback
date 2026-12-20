package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ComponentModel#equals(Object)}.
 * The test creates two distinct {@code ComponentModel} instances,
 * populates their internal state via reflection (to avoid depending on
 * the concrete setter API) and verifies the contract of {@code equals}.
 */
public class ComponentModel_equals_7_STest {

    @Test
    public void testEquals() throws Exception {
        // ----- create first instance and initialise its state -----
        ComponentModel a = new ComponentModel();
        setField(a, "name", "myComponent");
        setField(a, "type", "typeA");
        setField(a, "properties", mapOf("key1", "value1", "key2", "value2"));
        setField(a, "children", listOf(new ComponentModel()));

        // ----- create second instance with identical state -----
        ComponentModel b = new ComponentModel();
        setField(b, "name", "myComponent");
        setField(b, "type", "typeA");
        setField(b, "properties", mapOf("key1", "value1", "key2", "value2"));
        setField(b, "children", listOf(new ComponentModel()));

        // ----- positive equality checks -----
        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));
        // symmetric with another instance having the same logical state
        assertTrue("Objects with identical state must be equal", a.equals(b));
        assertTrue("Symmetry: second object must also consider first equal", b.equals(a));

        // ----- negative equality checks -----
        // compare with null
        assertFalse("Object must not be equal to null", a.equals(null));

        // compare with an object of a different class
        assertFalse("Object must not be equal to an instance of another class", a.equals("some string"));

        // modify a field in the second instance and verify inequality
        setField(b, "name", "differentName");
        assertFalse("Objects with different 'name' must not be equal", a.equals(b));

        // restore name and change another field
        setField(b, "name", "myComponent");
        setField(b, "type", "differentType");
        assertFalse("Objects with different 'type' must not be equal", a.equals(b));

        // restore type and change properties
        setField(b, "type", "typeA");
        setField(b, "properties", mapOf("key1", "value1")); // fewer entries
        assertFalse("Objects with different 'properties' must not be equal", a.equals(b));

        // restore properties and change children list
        setField(b, "properties", mapOf("key1", "value1", "key2", "value2"));
        setField(b, "children", new ArrayList<ComponentModel>()); // empty list
        assertFalse("Objects with different 'children' must not be equal", a.equals(b));
    }

    /** Helper to set a private field via reflection. */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to create a map from var‑args. */
    @SuppressWarnings("unchecked")
    private static Map<String, String> mapOf(Object... kv) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put((String) kv[i], (String) kv[i + 1]);
        }
        return map;
    }

    /** Helper to create a list from var‑args. */
    @SafeVarargs
    private static <T> List<T> listOf(T... elements) {
        List<T> list = new ArrayList<>();
        for (T e : elements) {
            list.add(e);
        }
        return list;
    }
}
