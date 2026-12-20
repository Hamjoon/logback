package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Fixed test for {@link BeanDescription#getSetter(String)}.
 *
 * The original test used a non‑existent constructor of {@link BeanDescription}.
 * The class only provides a constructor that requires three additional {@code Map}
 * arguments (getters, setters and property descriptors).  Supplying {@code null}
 * for those maps lets the implementation build the necessary metadata lazily,
 * preserving the original intent of the test.
 */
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
        // The BeanDescription constructor expects three additional Map arguments.
        // Passing null lets the class compute the maps internally.
        BeanDescription bd = new BeanDescription(TestBean.class, null, null, null);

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
