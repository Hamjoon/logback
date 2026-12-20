package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToSetter()}.
 */
public class BeanDescription_getPropertyNameToSetter_3_SBTest {

    /**
     * Simple bean used for reflection‑based testing.
     */
    public static class SampleBean {
        private String name;
        private int age;
        private boolean active;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }

    @Test
    public void testGetPropertyNameToSetter() throws Exception {
        // Create a BeanDescription for the SampleBean class.
        BeanDescription bd = new BeanDescription(SampleBean.class);

        // Retrieve the map of property names to setter methods.
        Map<String, Method> propToSetter = bd.getPropertyNameToSetter();

        // Verify that the map contains the expected entries.
        assertEquals("Unexpected number of setters discovered", 3, propToSetter.size());

        // Expected setter methods obtained via reflection.
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method setAge = SampleBean.class.getMethod("setAge", int.class);
        Method setActive = SampleBean.class.getMethod("setActive", boolean.class);

        // Assert each property name maps to the correct Method instance.
        assertTrue("Missing setter for property 'name'", propToSetter.containsKey("name"));
        assertEquals(setName, propToSetter.get("name"));

        assertTrue("Missing setter for property 'age'", propToSetter.containsKey("age"));
        assertEquals(setAge, propToSetter.get("age"));

        assertTrue("Missing setter for property 'active'", propToSetter.containsKey("active"));
        assertEquals(setActive, propToSetter.get("active"));
    }
}
