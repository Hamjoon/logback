package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanDescription_getSetter_5_STest {

    // Simple bean used for the test
    public static class TestBean {
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testGetSetter() {
        BeanDescription bd = new BeanDescription(TestBean.class);

        // Existing property – should return the corresponding setter method
        Method setter = bd.getSetter("name");
        assertNotNull("Setter should not be null for existing property", setter);
        assertEquals("setName", setter.getName());
        assertEquals(1, setter.getParameterTypes().length);
        assertEquals(String.class, setter.getParameterTypes()[0]);

        // Property name lookup should be case‑insensitive (implementation dependent)
        Method setterCase = bd.getSetter("NaMe");
        assertNotNull("Setter should be found irrespective of case", setterCase);
        assertEquals(setter, setterCase);

        // Non‑existent property – should return null
        Method missing = bd.getSetter("nonexistent");
        assertNull("Setter should be null for unknown property", missing);
    }
}
