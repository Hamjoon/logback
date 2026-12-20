package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import java.lang.reflect.Method;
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

    @Test
    public void testGetRelevantMethod() {
        // Arrange: create a PropertySetter for the test bean
        TestBean bean = new TestBean();
        PropertySetter setter = new PropertySetter(bean);

        // Act & Assert: BASIC aggregation should resolve to a "setXxx" method
        Method basicMethod = setter.getRelevantMethod("simple", AggregationType.BASIC);
        assertNotNull("BASIC aggregation should find a method", basicMethod);
        assertEquals("setSimple", basicMethod.getName());

        // Act & Assert: ADDITIVE aggregation should resolve to an "addXxx" method
        Method additiveMethod = setter.getRelevantMethod("item", AggregationType.ADDITIVE);
        assertNotNull("ADDITIVE aggregation should find a method", additiveMethod);
        assertEquals("addItem", additiveMethod.getName());

        // Act & Assert: MAP aggregation should resolve to a "putXxx" method
        Method mapMethod = setter.getRelevantMethod("map", AggregationType.MAP);
        assertNotNull("MAP aggregation should find a method", mapMethod);
        assertEquals("putMap", mapMethod.getName());

        // Act & Assert: unknown property should return null (no matching method)
        Method missingMethod = setter.getRelevantMethod("nonexistent", AggregationType.BASIC);
        assertNull("Non‑existent property should yield null", missingMethod);
    }
}
