package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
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
        // PropertySetter now requires a BeanDescriptionCache instance as first argument
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);

        // Act & Assert: AS_COMPLEX_PROPERTY_COLLECTION should resolve to the adder method
        Method adderMethod = setter.getRelevantMethod("bar", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
        assertNotNull("Adder method should not be null", adderMethod);
        assertEquals("addBar", adderMethod.getName());

        // Act & Assert: AS_COMPLEX_PROPERTY should resolve to the setter method
        Method setterMethod = setter.getRelevantMethod("bar", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull("Setter method should not be null", setterMethod);
        assertEquals("setBar", setterMethod.getName());

        // Act & Assert: any aggregation type that is not supported must cause IllegalStateException
        try {
            // AS_BASIC_PROPERTY is not handled by PropertySetter for collection‑style properties
            setter.getRelevantMethod("bar", AggregationType.AS_BASIC_PROPERTY);
            fail("Expected IllegalStateException for unsupported aggregation type");
        } catch (IllegalStateException e) {
            // expected path – verify that the message mentions the unsupported type
            assertTrue(e.getMessage().contains("AS_BASIC_PROPERTY"));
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
