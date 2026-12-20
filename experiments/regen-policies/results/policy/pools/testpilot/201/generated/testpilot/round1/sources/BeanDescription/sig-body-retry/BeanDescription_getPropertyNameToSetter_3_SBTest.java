package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescription_getPropertyNameToSetter_3_SBTest {

    /**
     * Simple bean used for introspection. Only the public setter methods are relevant
     * for the test – the BeanDescription class should expose a map that links the
     * Java‑Bean property name (derived from the setter name) to the actual {@link Method}
     * object.
     */
    public static class TestBean {
        private String name;
        private int age;
        private boolean active;

        public void setName(String name) {
            this.name = name;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        // getters are not required for this test but are typical in a bean
        public String getName() { return name; }
        public int getAge() { return age; }
        public boolean isActive() { return active; }
    }

    @Test
    public void testGetPropertyNameToSetter() throws Exception {
        // Arrange: obtain a BeanDescription for the TestBean class via the
        // provided factory method (the constructor requires additional arguments).
        BeanDescription beanDescription = BeanDescription.getBeanDescription(TestBean.class);

        // Act: retrieve the property‑name‑to‑setter map
        Map<String, Method> propertyNameToSetter = beanDescription.getPropertyNameToSetter();

        // Assert: the map must contain exactly the three setters we defined
        assertEquals("Unexpected number of entries in the property‑name‑to‑setter map",
                3, propertyNameToSetter.size());

        // Expected Method objects obtained via reflection
        Method expectedSetName = TestBean.class.getMethod("setName", String.class);
        Method expectedSetAge = TestBean.class.getMethod("setAge", int.class);
        Method expectedSetActive = TestBean.class.getMethod("setActive", boolean.class);

        // Verify each property name maps to the correct Method instance
        assertSame("Setter for property 'name' is incorrect", expectedSetName,
                propertyNameToSetter.get("name"));
        assertSame("Setter for property 'age' is incorrect", expectedSetAge,
                propertyNameToSetter.get("age"));
        assertSame("Setter for property 'active' is incorrect", expectedSetActive,
                propertyNameToSetter.get("active"));
    }
}
