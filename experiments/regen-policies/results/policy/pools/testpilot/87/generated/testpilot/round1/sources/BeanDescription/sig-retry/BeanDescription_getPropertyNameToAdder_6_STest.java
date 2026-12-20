package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToAdder()}.
 */
public class BeanDescription_getPropertyNameToAdder_6_STest {

    @Test
    public void testGetPropertyNameToAdder() {
        // A simple bean with a couple of valid "adder" methods and some invalid ones.
        class SimpleBean {
            public void addItem(String item) { /* no‑op */ }
            public void addAnotherItem(Integer i) { /* no‑op */ }

            // Not a valid adder: wrong number of parameters
            public void addInvalid(String a, String b) { /* no‑op */ }

            // Not a valid adder: returns a value
            public String addReturn(String s) { return s; }
        }

        // BeanDescription expects three maps (getter, setter, adder) in its constructor.
        // We provide empty maps for getter and setter; the adder map will be populated lazily.
        Map<String, Method> emptyGetterMap = new HashMap<>();
        Map<String, Method> emptySetterMap = new HashMap<>();
        Map<String, Method> emptyAdderMap   = new HashMap<>();

        // Create a BeanDescription for the bean class.
        BeanDescription beanDescription = new BeanDescription(
                SimpleBean.class,
                emptyGetterMap,
                emptySetterMap,
                emptyAdderMap);

        // Retrieve the map of property name → adder method.
        Map<String, Method> propertyNameToAdder = beanDescription.getPropertyNameToAdder();

        // Basic sanity checks.
        assertNotNull("The map should not be null", propertyNameToAdder);
        assertEquals("Exactly two valid adder methods should be discovered", 2, propertyNameToAdder.size());

        // Verify that the expected property names are present and map to the correct methods.
        Method itemAdder = propertyNameToAdder.get("item");
        assertNotNull("Adder for property 'item' should be present", itemAdder);
        assertEquals("Method name for 'item' should be addItem", "addItem", itemAdder.getName());

        Method anotherItemAdder = propertyNameToAdder.get("anotherItem");
        assertNotNull("Adder for property 'anotherItem' should be present", anotherItemAdder);
        assertEquals("Method name for 'anotherItem' should be addAnotherItem", "addAnotherItem", anotherItemAdder.getName());

        // Ensure that methods that do not conform to the adder contract are not included.
        assertFalse("Method addInvalid should not be considered an adder", propertyNameToAdder.containsKey("invalid"));
        assertFalse("Method addReturn should not be considered an adder", propertyNameToAdder.containsKey("return"));
    }
}
