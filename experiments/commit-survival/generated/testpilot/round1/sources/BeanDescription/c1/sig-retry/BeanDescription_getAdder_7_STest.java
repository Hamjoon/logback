package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescription_getAdder_7_STest {

    // Simple bean with an adder method for the property "thing"
    public static class TestBean {
        private java.util.List<String> things = new java.util.ArrayList<>();

        public void addThing(String thing) {
            things.add(thing);
        }

        // a regular setter to ensure it does not interfere
        public void setThing(String thing) {
            // no‑op
        }
    }

    @Test
    public void testGetAdder() {
        // Create a BeanDescription for the TestBean class.
        // BeanDescription requires maps for getters, setters and adders; we provide empty ones.
        Map<String, Method> emptyMap = Collections.emptyMap();
        BeanDescription beanDesc = new BeanDescription(TestBean.class, emptyMap, emptyMap, emptyMap);

        // The adder for property "thing" should be the method addThing(String)
        Method adder = beanDesc.getAdder("thing");
        assertNotNull("Adder method for property 'thing' should not be null", adder);
        assertEquals("addThing", adder.getName());
        assertEquals(void.class, adder.getReturnType());
        assertArrayEquals(new Class<?>[]{String.class}, adder.getParameterTypes());

        // Requesting an adder for a non‑existent property should return null
        Method missingAdder = beanDesc.getAdder("nonexistent");
        assertNull("Adder method for unknown property should be null", missingAdder);
    }
}
