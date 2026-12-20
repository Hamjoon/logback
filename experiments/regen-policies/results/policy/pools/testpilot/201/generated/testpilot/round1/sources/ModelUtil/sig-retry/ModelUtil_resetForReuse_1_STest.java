package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.Test;
import org.mockito.Mockito;               // <-- added import for Mockito
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class ModelUtil_resetForReuse_1_STest {

    @Test
    public void testResetForReuse() throws Exception {
        // Create a real Model instance
        Model model = new Model();

        // ---- Prepare a populated model via reflection (to avoid relying on public setters) ----
        // parent
        Model parent = new Model();
        setField(model, "parent", parent);

        // children list with one child
        List<Model> children = new ArrayList<>();
        Model child = new Model();
        children.add(child);
        setField(model, "children", children);

        // name and value
        setField(model, "name", "someName");
        setField(model, "value", "someValue");

        // attributes map with one entry
        Map<String, String> attrs = new HashMap<>();
        attrs.put("key", "val");
        setField(model, "attributes", attrs);

        // interpretation context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        setField(model, "interpretationContext", mic);

        // property model handler helper
        PropertyModelHandlerHelper pmhh = Mockito.mock(PropertyModelHandlerHelper.class);
        setField(model, "propertyModelHandlerHelper", pmhh);

        // scope
        setField(model, "scope", ActionUtil.Scope.LOCAL);

        // inUse flag
        setField(model, "inUse", true);

        // ---- Invoke the method under test ----
        ModelUtil.resetForReuse(model);

        // ---- Verify that all fields have been cleared / reset ----
        assertNull("parent should be null after reset", getField(model, "parent"));
        assertTrue("children list should be empty after reset", ((List<?>) getField(model, "children")).isEmpty());
        assertNull("name should be null after reset", getField(model, "name"));
        assertNull("value should be null after reset", getField(model, "value"));
        assertTrue("attributes map should be empty after reset", ((Map<?, ?>) getField(model, "attributes")).isEmpty());
        assertNull("interpretationContext should be null after reset", getField(model, "interpretationContext"));
        assertNull("propertyModelHandlerHelper should be null after reset", getField(model, "propertyModelHandlerHelper"));
        assertNull("scope should be null after reset", getField(model, "scope"));
        assertFalse("inUse flag should be false after reset", (Boolean) getField(model, "inUse"));
    }

    // Helper to set a private field via reflection
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    // Helper to get a private field via reflection
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    // Walk the class hierarchy to locate the field (handles inheritance)
    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }
}
