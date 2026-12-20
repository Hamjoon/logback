package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToAdder()}.
 */
public class BeanDescription_getPropertyNameToAdder_6_SBTest {

    /**
     * Simple bean used for the test. It defines a single adder method
     * {@code addFoo(String)} which should be discovered by {@link BeanDescription}
     * and exposed via {@code getPropertyNameToAdder()} with the property name
     * {@code "foo"}.
     */
    public static class TestBean {
        public void addFoo(String foo) {
            // no‑op
        }

        // A regular setter – should NOT appear in the adder map.
        public void setBar(int bar) {
            // no‑op
        }
    }

    @Test
    public void testGetPropertyNameToAdder() throws Exception {
        // Arrange: create a BeanDescription for the test bean class.
        BeanDescription beanDescription = new BeanDescription(TestBean.class);

        // Act: retrieve the map of property names to adder methods.
        Map<String, Method> propertyNameToAdder = beanDescription.getPropertyNameToAdder();

        // Assert: the map should contain exactly one entry for the "foo" property.
        assertEquals("Expected exactly one adder method", 1, propertyNameToAdder.size());

        // The key should be the decapitalized property name derived from the adder method.
        assertTrue("Map should contain key 'foo'", propertyNameToAdder.containsKey("foo"));

        // The value should be the Method object for TestBean.addFoo(String).
        Method expectedMethod = TestBean.class.getMethod("addFoo", String.class);
        Method actualMethod = propertyNameToAdder.get("foo");
        assertEquals("Adder method for 'foo' does not match", expectedMethod, actualMethod);
    }
}
