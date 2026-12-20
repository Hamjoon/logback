package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.EnumSet;

import static org.junit.Assert.*;

public class PropertySetter_getRelevantMethod_9_STest {

    // Simple bean used for reflection tests
    public static class TestBean {
        public void setSimple(String value) { /* no‑op */ }
        public void addItem(Object item) { /* no‑op */ }
        public void putMap(String key, Object value) { /* no‑op */ }
        // method that should NOT be matched
        public void setIgnored(int i) { /* no‑op */ }
    }

    /**
     * Helper that invokes {@code PropertySetter#getRelevantMethod} using reflection.
     * This works with both historic signatures that accept an {@code int}
     * and newer signatures that accept an {@code AggregationType} enum.
     */
    private Method invokeGetRelevantMethod(PropertySetter setter,
                                           String property,
                                           String aggregationConstantName) throws Exception {
        // Find the appropriate overload (String, ?)
        Method target = null;
        for (Method m : PropertySetter.class.getMethods()) {
            if (m.getName().equals("getRelevantMethod") && m.getParameterCount() == 2
                    && m.getParameterTypes()[0] == String.class) {
                target = m;
                break;
            }
        }
        assertNotNull("PropertySetter must have a getRelevantMethod(String, ?) method", target);

        Class<?> secondParam = target.getParameterTypes()[1];
        Object aggArg;

        if (secondParam.isEnum()) {
            // Newer versions use the AggregationType enum
            @SuppressWarnings("unchecked")
            Class<? extends Enum<?>> enumClass = (Class<? extends Enum<?>>) secondParam;
            aggArg = Enum.valueOf(enumClass, aggregationConstantName);
        } else if (secondParam == int.class || secondParam == Integer.class) {
            // Older versions use int constants – map the name to the historic int value
            // BASIC = 0, ADDITIVE = 1, MAP = 2 (these are the values used in Logback 0.9‑1.0)
            switch (aggregationConstantName) {
                case "BASIC":    aggArg = 0; break;
                case "ADDITIVE": aggArg = 1; break;
                case "MAP":      aggArg = 2; break;
                default: throw new IllegalArgumentException("Unknown aggregation constant: " + aggregationConstantName);
            }
        } else {
            throw new IllegalStateException("Unsupported aggregation parameter type: " + secondParam);
        }

        // Invoke the method and return the resulting Method (or null)
        return (Method) target.invoke(setter, property, aggArg);
    }

    @Test
    public void testGetRelevantMethod() throws Exception {
        // Arrange: create a PropertySetter for the test bean
        TestBean bean = new TestBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // BASIC aggregation → "setSimple"
        Method basicMethod = invokeGetRelevantMethod(setter, "simple", "BASIC");
        assertNotNull("BASIC aggregation should find a method", basicMethod);
        assertEquals("setSimple", basicMethod.getName());

        // ADDITIVE aggregation → "addItem"
        Method additiveMethod = invokeGetRelevantMethod(setter, "item", "ADDITIVE");
        assertNotNull("ADDITIVE aggregation should find a method", additiveMethod);
        assertEquals("addItem", additiveMethod.getName());

        // MAP aggregation → "putMap"
        Method mapMethod = invokeGetRelevantMethod(setter, "map", "MAP");
        assertNotNull("MAP aggregation should find a method", mapMethod);
        assertEquals("putMap", mapMethod.getName());

        // Unknown property → null
        Method missingMethod = invokeGetRelevantMethod(setter, "nonexistent", "BASIC");
        assertNull("Non‑existent property should yield null", missingMethod);
    }
}
