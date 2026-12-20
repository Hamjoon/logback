package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToGetter()}.
 */
public class BeanDescription_getPropertyNameToGetter_2_STest {

    // A simple bean used only for this test.
    public static class TestBean {
        private String name = "test";
        private int value = 42;
        private boolean active = true;

        public String getName() {
            return name;
        }

        public int getValue() {
            return value;
        }

        public boolean isActive() {
            return active;
        }

        // Not a getter (has a parameter) – should be ignored.
        public String getNotAGetter(String ignored) {
            return ignored;
        }

        // Not a getter (void return) – should be ignored.
        public void getVoid() {
        }
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        // Arrange: create a BeanDescription for the test bean class.
        // The public API to obtain a BeanDescription is the static factory method `forClass`.
        BeanDescription beanDescription = BeanDescription.forClass(TestBean.class);

        // Act: retrieve the map of property names to getter methods.
        Map<String, Method> propertyToGetter = beanDescription.getPropertyNameToGetter();

        // Assert: the map contains exactly the expected entries.
        assertNotNull("Map should not be null", propertyToGetter);
        assertEquals("Map should contain three getter entries", 3, propertyToGetter.size());

        // Verify each expected property name is present and maps to the correct Method.
        Method nameGetter = TestBean.class.getMethod("getName");
        Method valueGetter = TestBean.class.getMethod("getValue");
        Method activeGetter = TestBean.class.getMethod("isActive");

        assertThat(propertyToGetter, Matchers.hasEntry("name", nameGetter));
        assertThat(propertyToGetter, Matchers.hasEntry("value", valueGetter));
        assertThat(propertyToGetter, Matchers.hasEntry("active", activeGetter));

        // Verify that non‑getter methods are not present.
        assertFalse("Map should not contain 'notAGetter'", propertyToGetter.containsKey("notAGetter"));
        assertFalse("Map should not contain 'void'", propertyToGetter.containsKey("void"));
    }
}
