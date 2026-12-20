package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BeanDescription_getPropertyNameToAdder_6_SBTest {

    // Simple bean with an adder method that follows Logback's naming convention.
    public static class TestBean {
        // The collection field is not required for the adder detection,
        // but we include it for realism.
        private java.util.List<String> items = new java.util.ArrayList<>();

        public void addItem(String item) {
            items.add(item);
        }

        // A regular setter to ensure it does not interfere with adder detection.
        public void setName(String name) { }
    }

    @Test
    public void testGetPropertyNameToAdder() throws Exception {
        // Prepare the mutable maps that BeanDescription will fill during construction.
        Map<String, Method> propertyNameToSetter = new HashMap<>();
        Map<String, Method> propertyNameToGetter = new HashMap<>();
        Map<String, Method> propertyNameToAdder   = new HashMap<>();

        // Create a BeanDescription for the TestBean class using the constructor
        // that accepts the three maps. The constructor populates the maps.
        BeanDescription beanDescription = new BeanDescription(
                TestBean.class,
                propertyNameToSetter,
                propertyNameToGetter,
                propertyNameToAdder);

        // Retrieve the map that links property names to their adder methods.
        Map<String, Method> adderMap = beanDescription.getPropertyNameToAdder();

        // The expected property name derived from the method name "addItem" is "item".
        String expectedProperty = "item";

        // Verify that the map contains the expected key.
        assertThat("Adder map should contain the property name derived from addItem",
                adderMap, hasKey(expectedProperty));

        // Obtain the actual Method object for addItem via reflection.
        Method expectedMethod = TestBean.class.getMethod("addItem", String.class);

        // Verify that the method stored in the map matches the reflected method.
        assertThat("Method associated with property 'item' should be addItem(String)",
                adderMap.get(expectedProperty), is(expectedMethod));
    }
}
