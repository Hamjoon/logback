package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;

import static org.junit.Assert.*;

public class BeanDescription_getAdder_7_STest {

    /**
     * Verify that {@link BeanDescription#getAdder(String)} correctly discovers an
     * adder method following the Logback naming convention (add + capitalised
     * singular property name) and returns {@code null} for a non‑existent property.
     */
    @Test
    public void testGetAdder() {
        // Arrange – a simple bean with an adder method for the property "items"
        BeanDescription bd = new BeanDescription(
                TestBean.class,
                new HashMap<>(),   // getters cache (can be empty)
                new HashMap<>(),   // setters cache (can be empty)
                new HashMap<>()    // adders cache  (can be empty)
        );

        // Act – request the adder for the existing property
        Method adder = bd.getAdder("items");

        // Assert – the method should be found and have the expected signature
        assertNotNull("Adder method for property 'items' should not be null", adder);
        assertEquals("addItem", adder.getName());
        assertEquals(1, adder.getParameterCount());
        assertEquals(String.class, adder.getParameterTypes()[0]);

        // Act – request the adder for a property that does not exist
        Method missingAdder = bd.getAdder("nonExisting");

        // Assert – the result should be null
        assertNull("Adder method for an unknown property should be null", missingAdder);
    }

    /** Simple bean used only for the purpose of this test. */
    public static class TestBean {
        // The adder method that BeanDescription is expected to locate.
        public void addItem(String item) {
            // no‑op – the body is irrelevant for the reflection test
        }

        // A regular getter to make the class look like a typical bean (optional).
        public java.util.List<String> getItems() {
            return null;
        }
    }
}
