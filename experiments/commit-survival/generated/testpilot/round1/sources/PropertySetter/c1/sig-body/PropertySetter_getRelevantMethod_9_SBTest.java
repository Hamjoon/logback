package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getRelevantMethod_9_SBTest {

    /**
     * Verify that {@link PropertySetter#getRelevantMethod(String, AggregationType)}
     * returns the correct reflective {@link Method} for both supported aggregation
     * types and throws an {@link IllegalStateException} for an unsupported type.
     */
    @Test
    public void testGetRelevantMethod() {
        // Arrange: a simple bean with an adder and a setter for the property "bar"
        TestBean bean = new TestBean();
        PropertySetter setter = new PropertySetter(bean);

        // Act & Assert: AS_COMPLEX_PROPERTY_COLLECTION should resolve to the adder method
        Method adderMethod = setter.getRelevantMethod("bar", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
        assertNotNull("Adder method should not be null", adderMethod);
        assertEquals("addBar", adderMethod.getName());

        // Act & Assert: AS_COMPLEX_PROPERTY should resolve to the setter method
        Method setterMethod = setter.getRelevantMethod("bar", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull("Setter method should not be null", setterMethod);
        assertEquals("setBar", setterMethod.getName());

        // Act & Assert: any other aggregation type must cause IllegalStateException
        try {
            setter.getRelevantMethod("bar", null);
            fail("Expected IllegalStateException for null aggregation type");
        } catch (IllegalStateException e) {
            // expected path
            assertTrue(e.getMessage().contains("null"));
        }
    }

    /**
     * Minimal bean used for the test. It deliberately follows the naming
     * conventions expected by {@link PropertySetter}: an adder prefixed with
     * "add" and a setter prefixed with "set".
     */
    public static class TestBean {
        public void addBar(String value) {
            // no‑op for test
        }

        public void setBar(String value) {
            // no‑op for test
        }
    }
}
