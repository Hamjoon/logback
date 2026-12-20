package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescriptionFactory_create_1_SBTest {

    // A simple bean used for the test
    public static class SampleBean {
        private String name;
        private String item;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addItem(String item) {
            this.item = item;
        }

        // non‑bean method – should be ignored
        public void doSomething() {
        }
    }

    @Test
    public void testCreate() throws Exception {
        // BeanDescriptionFactory now requires a Context instance
        Context context = new ContextBase();
        BeanDescriptionFactory factory = new BeanDescriptionFactory(context);
        BeanDescription bd = factory.create(SampleBean.class);
        assertNotNull("BeanDescription must not be null", bd);

        // Try to obtain the internal maps via public accessors first.
        // If they are not public, fall back to reflection on the fields.
        Map<String, Method> getters = getMap(bd, "propertyNameToGetter");
        Map<String, Method> setters = getMap(bd, "propertyNameToSetter");
        Map<String, Method> adders  = getMap(bd, "propertyNameToAdder");

        // Verify getter detection
        assertTrue("Getter map must contain 'name'", getters.containsKey("name"));
        assertEquals("Getter method name must be getName",
                "getName", getters.get("name").getName());

        // Verify setter detection
        assertTrue("Setter map must contain 'name'", setters.containsKey("name"));
        assertEquals("Setter method name must be setName",
                "setName", setters.get("name").getName());

        // Verify adder detection
        assertTrue("Adder map must contain 'item'", adders.containsKey("item"));
        assertEquals("Adder method name must be addItem",
                "addItem", adders.get("item").getName());

        // Ensure non‑bean method is not mistakenly added
        assertFalse("Getter map must not contain 'doSomething'",
                getters.containsKey("doSomething"));
        assertFalse("Setter map must not contain 'doSomething'",
                setters.containsKey("doSomething"));
        assertFalse("Adder map must not contain 'doSomething'",
                adders.containsKey("doSomething"));
    }

    /**
     * Helper that tries to obtain a map field from {@link BeanDescription}.
     * First it looks for a public getter named {@code get<Property>()},
     * otherwise it accesses the private field directly via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Method> getMap(BeanDescription bd, String fieldName) throws Exception {
        // 1. Try a public getter (e.g. getPropertyNameToGetter)
        String getterName = "get" + capitalize(fieldName);
        try {
            Method getter = bd.getClass().getMethod(getterName);
            Object result = getter.invoke(bd);
            if (result instanceof Map) {
                return (Map<String, Method>) result;
            }
        } catch (NoSuchMethodException ignored) {
            // fall back to field access
        }

        // 2. Direct field access
        Field field = bd.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(bd);
        return (Map<String, Method>) value;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
