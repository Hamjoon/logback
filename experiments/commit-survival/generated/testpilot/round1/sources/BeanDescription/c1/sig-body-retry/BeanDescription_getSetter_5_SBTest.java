package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescription_getSetter_5_SBTest {

    // Simple bean used for the test
    public static class SampleBean {
        private String foo;
        private int bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // Not a setter (different signature) – should be ignored
        public void setBaz(String baz, int extra) { }
    }

    @Test
    public void testGetSetter() {
        // Build the setter map expected by BeanDescription's constructor
        Map<String, Method> setterMap = new HashMap<>();
        for (Method m : SampleBean.class.getMethods()) {
            if (m.getName().startsWith("set") && m.getParameterCount() == 1) {
                // derive property name: decapitalize the part after "set"
                String prop = m.getName().substring(3);
                if (prop.isEmpty()) {
                    continue;
                }
                String propertyName = Character.toLowerCase(prop.charAt(0)) + prop.substring(1);
                setterMap.put(propertyName, m);
            }
        }

        // BeanDescription expects three maps: getters, setters, and other methods.
        BeanDescription beanDescription = new BeanDescription(
                SampleBean.class,
                Collections.emptyMap(),   // getters (not needed for this test)
                setterMap,                // setters
                Collections.emptyMap()   // other methods
        );

        // Verify that a valid setter is returned for property "foo"
        Method fooSetter = beanDescription.getSetter("foo");
        assertNotNull("Setter for property 'foo' should not be null", fooSetter);
        assertEquals("setFoo", fooSetter.getName());
        assertArrayEquals(new Class<?>[]{String.class}, fooSetter.getParameterTypes());

        // Verify that a valid setter is returned for property "bar"
        Method barSetter = beanDescription.getSetter("bar");
        assertNotNull("Setter for property 'bar' should not be null", barSetter);
        assertEquals("setBar", barSetter.getName());
        assertArrayEquals(new Class<?>[]{int.class}, barSetter.getParameterTypes());

        // Verify that a non‑existent property returns null
        assertNull("Getter for unknown property should be null", beanDescription.getSetter("unknown"));

        // Verify that a method with an unsupported signature is not considered a setter
        assertNull("Method with wrong signature should not be returned as a setter", beanDescription.getSetter("baz"));
    }
}
