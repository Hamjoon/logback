package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanDescription#getPropertyNameToAdder()}.
 */
public class BeanDescription_getPropertyNameToAdder_6_SBTest {

    // Simple bean with an adder method that the BeanDescription should detect.
    public static class TestBean {
        public void addItem(String item) {
            // no‑op
        }

        // a method that should NOT be considered an adder (wrong prefix)
        public void setItem(String item) {
            // no‑op
        }
    }

    @Test
    public void testGetPropertyNameToAdder() {
        // Create a BeanDescription for the TestBean class.
        // The BeanDescription constructor in this version requires the three
        // property‑to‑method maps in addition to the bean class.
        BeanDescription bd = new BeanDescription(
                TestBean.class,
                new HashMap<>(), // propertyNameToGetter (unused here)
                new HashMap<>(), // propertyNameToSetter (unused here)
                new HashMap<>()  // propertyNameToAdder (will be populated by the constructor)
        );

        // Retrieve the map that links property names to their adder methods.
        Map<String, Method> adderMap = bd.getPropertyNameToAdder();

        // The map must contain exactly one entry for the "item" property.
        assertNotNull("Adder map should not be null", adderMap);
        assertEquals("Adder map should contain exactly one entry", 1, adderMap.size());

        // Verify that the key is the expected property name.
        assertTrue("Adder map should contain key \"item\"", adderMap.containsKey("item"));

        // Verify that the associated Method is the addItem method of TestBean.
        Method expectedMethod;
        try {
            expectedMethod = TestBean.class.getMethod("addItem", String.class);
        } catch (NoSuchMethodException e) {
            fail("Expected method addItem(String) not found on TestBean");
            return; // unreachable, but keeps the compiler happy
        }

        Method actualMethod = adderMap.get("item");
        assertEquals("The method stored for property \"item\" should be addItem", expectedMethod, actualMethod);
    }
}
