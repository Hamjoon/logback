package ch.qos.logback.core.joran.util.beans;

// ch.qos.logback.core.joran.util.beans.BeanDescription
// public Map<String, Method> getPropertyNameToAdder()
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class BeanDescription_getPropertyNameToAdder_6_STest {

    // Simple bean with a single adder method
    public static class TestBean {
        public void addItem(String item) {
            // no‑op for testing
        }

        // Not an adder (should be ignored)
        public void setItem(String item) { }

        // Another method that does not follow the "addX" pattern
        public void appendItem(String item) { }
    }

    @Test
    public void testGetPropertyNameToAdder() throws Exception {
        // Build the expected adder map manually (the BeanDescription constructor
        // expects the maps to be supplied by the caller)
        Method expectedMethod = TestBean.class.getMethod("addItem", String.class);
        Map<String, Method> adderMap = new HashMap<>();
        adderMap.put("item", expectedMethod);

        // Create a BeanDescription for the test bean, supplying empty maps for
        // setters and getters and the prepared adder map.
        BeanDescription bd = new BeanDescription(
                TestBean.class,
                Collections.emptyMap(),   // propertyNameToSetter
                Collections.emptyMap(),   // propertyNameToGetter
                adderMap                  // propertyNameToAdder
        );

        // Retrieve the map of property name -> adder method
        Map<String, Method> actualAdderMap = bd.getPropertyNameToAdder();

        // Verify the map contains exactly one entry for the property "item"
        assertEquals("Map should contain exactly one adder entry", 1, actualAdderMap.size());
        assertTrue("Map should contain key 'item'", actualAdderMap.containsKey("item"));
        assertSame("Adder method for 'item' should be addItem(String)",
                expectedMethod, actualAdderMap.get("item"));
    }
}
