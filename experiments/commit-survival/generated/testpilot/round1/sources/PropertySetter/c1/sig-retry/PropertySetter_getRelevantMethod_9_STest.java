package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getRelevantMethod_9_STest {

    // Simple bean with a standard setter and an "add" method for collection‑style aggregation
    public static class TestBean {
        public void setFoo(String value) { /* no‑op */ }
        public void addFoo(String value) { /* no‑op */ }
    }

    // Subclass that makes the protected getRelevantMethod visible for testing
    public static class TestPropertySetter extends PropertySetter {
        public TestPropertySetter(Object o) {
            super(new BeanDescriptionCache(), o);
        }

        public Method getRelevantMethodPublic(String name, AggregationType aggregationType) {
            return super.getRelevantMethod(name, aggregationType);
        }
    }

    @Test
    public void testGetRelevantMethod() {
        TestPropertySetter setter = new TestPropertySetter(new TestBean());

        // 1. Basic property – should resolve to the standard "set" method
        Method basicMethod = setter.getRelevantMethodPublic("foo", AggregationType.BASIC_PROPERTY);
        assertNotNull("Expected a method for basic property aggregation", basicMethod);
        assertEquals("setFoo", basicMethod.getName());

        // 2. Element aggregation – should resolve to the "add" method
        Method elementMethod = setter.getRelevantMethodPublic("foo", AggregationType.ELEMENT);
        assertNotNull("Expected a method for element aggregation", elementMethod);
        assertEquals("addFoo", elementMethod.getName());

        // 3. Non‑existent property – should return null
        Method missingMethod = setter.getRelevantMethodPublic("bar", AggregationType.BASIC_PROPERTY);
        assertNull("Expected null for a property that does not exist", missingMethod);
    }
}
