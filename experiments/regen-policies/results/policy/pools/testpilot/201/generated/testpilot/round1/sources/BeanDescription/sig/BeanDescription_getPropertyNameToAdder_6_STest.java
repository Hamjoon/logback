package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToAdder()}.
 */
public class BeanDescription_getPropertyNameToAdder_6_STest {

    // A simple bean with two adder methods following the Logback naming convention.
    public static class TestBean {
        public void addFoo(String foo) { /* no‑op */ }
        public void addBar(int bar) { /* no‑op */ }
        // Not an adder – should be ignored.
        public void setBaz(String baz) { /* no‑op */ }
    }

    @Test
    public void testGetPropertyNameToAdder() {
        // Arrange: create a BeanDescription for the test bean class.
        BeanDescription beanDescription = new BeanDescription(TestBean.class);

        // Act: retrieve the map of property names to adder methods.
        Map<String, Method> propertyNameToAdder = beanDescription.getPropertyNameToAdder();

        // Assert: the map contains exactly the two expected entries.
        assertNotNull("Map should not be null", propertyNameToAdder);
        assertEquals("Map should contain exactly two entries", 2, propertyNameToAdder.size());

        // Verify that the keys are the expected property names.
        assertThat(propertyNameToAdder.keySet(),
                Matchers.containsInAnyOrder("foo", "bar"));

        // Verify that the values are the correct Method objects.
        Method fooAdder = propertyNameToAdder.get("foo");
        Method barAdder = propertyNameToAdder.get("bar");

        assertNotNull("Adder for 'foo' should not be null", fooAdder);
        assertNotNull("Adder for 'bar' should not be null", barAdder);

        assertEquals("Method name for 'foo' adder should be addFoo",
                "addFoo", fooAdder.getName());
        assertEquals("Method name for 'bar' adder should be addBar",
                "addBar", barAdder.getName());

        // Ensure that a non‑adder method (e.g., setBaz) is not present.
        assertFalse("Map should not contain a key for non‑adder 'baz'",
                propertyNameToAdder.containsKey("baz"));
    }
}
