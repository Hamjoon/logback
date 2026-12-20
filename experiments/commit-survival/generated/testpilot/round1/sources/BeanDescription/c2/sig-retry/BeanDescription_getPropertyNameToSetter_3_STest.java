package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link BeanDescription#getPropertyNameToSetter()}.
 */
public class BeanDescription_getPropertyNameToSetter_3_STest {

    // A simple bean used only for this test.
    public static class TestBean {
        private String foo;
        private int bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // Not a setter – should be ignored.
        public void doSomething() { }
    }

    /**
     * Helper that builds a property‑name‑to‑setter map for a given class,
     * mimicking the logic that {@link BeanDescription} uses internally.
     */
    private static Map<String, Method> buildPropertyNameToSetterMap(Class<?> beanClass) {
        Map<String, Method> map = new HashMap<>();
        for (Method m : beanClass.getMethods()) {
            String name = m.getName();
            // a setter must start with "set", have exactly one parameter and be public
            if (name.startsWith("set") && m.getParameterCount() == 1) {
                // derive the property name: setFoo -> foo
                String prop = name.substring(3);
                if (prop.isEmpty()) {
                    continue;
                }
                prop = Character.toLowerCase(prop.charAt(0)) + prop.substring(1);
                map.put(prop, m);
            }
        }
        return map;
    }

    @Test
    public void testGetPropertyNameToSetter() throws Exception {
        // Arrange: create the setter map manually (the new BeanDescription constructor
        // requires the maps to be supplied explicitly).
        Map<String, Method> propertyNameToGetter = new HashMap<>(); // not needed for this test
        Map<String, Method> propertyNameToSetter = buildPropertyNameToSetterMap(TestBean.class);
        Map<String, Method> propertyNameToAdder   = new HashMap<>(); // not needed for this test

        // Act: create a BeanDescription using the constructor that accepts the three maps.
        BeanDescription beanDescription = new BeanDescription(
                TestBean.class,
                propertyNameToGetter,
                propertyNameToSetter,
                propertyNameToAdder
        );

        // Retrieve the property‑name‑to‑setter map from the BeanDescription.
        Map<String, Method> propertyToSetter = beanDescription.getPropertyNameToSetter();

        // Assert: the map contains exactly the two expected entries.
        assertNotNull("Map must not be null", propertyToSetter);
        assertEquals("Map should contain exactly two entries", 2, propertyToSetter.size());

        // Verify the 'foo' property.
        Method expectedFooSetter = TestBean.class.getMethod("setFoo", String.class);
        assertTrue("Map should contain key 'foo'", propertyToSetter.containsKey("foo"));
        assertEquals("Setter for 'foo' should be setFoo(String)", expectedFooSetter,
                propertyToSetter.get("foo"));

        // Verify the 'bar' property.
        Method expectedBarSetter = TestBean.class.getMethod("setBar", int.class);
        assertTrue("Map should contain key 'bar'", propertyToSetter.containsKey("bar"));
        assertEquals("Setter for 'bar' should be setBar(int)", expectedBarSetter,
                propertyToSetter.get("bar"));

        // Ensure non‑setter methods are not present.
        assertFalse("Map should not contain a key for non‑setter method",
                propertyToSetter.containsKey("doSomething"));
    }
}
